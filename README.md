# poc_agent_memory

Proof of concept de **Arquitetura de Memória para AI Agents** com Spring Boot e Spring AI.

O objetivo é demonstrar como construir um agente conversacional que aprende e lembra informações sobre o usuário entre conversas — reproduzindo, em escala menor, o tipo de memória que sistemas como o ChatGPT com memória ativa usam internamente.

---

## O problema que este projeto resolve

LLMs são stateless por natureza: cada chamada à API é independente e o modelo não sabe nada sobre interações anteriores. Para construir um agente que "conhece" o usuário, precisamos de uma camada de memória externa que:

1. Persiste dados entre sessões
2. Recupera apenas o contexto relevante para a conversa atual (sem sobrecarregar o prompt)
3. Atualiza essa memória de forma assíncrona, sem bloquear a resposta ao usuário

---

## Tipos de memória implementados

### Persona Memory
Armazena características fixas do usuário como pares chave/valor (ex: `language=pt-BR`, `tone=formal`, `expertise=backend`). É extraída pelo LLM a partir das mensagens do usuário e injetada em toda conversa via advisor.

### Episodic Memory
Resumos gerados pelo LLM de cada conversa completa, armazenados com embedding vetorial. Na próxima conversa, os resumos mais semanticamente similares à mensagem atual são recuperados via busca por similaridade (pgvector).

### Semantic Memory
Fatos pontuais extraídos das mensagens do usuário (ex: "Usa IntelliJ", "Prefere Kotlin a Java"). Também armazenados com embedding e recuperados por similaridade. Diferente da memória episódica, captura conhecimento atômico, não narrativo.

---

## Fluxo de uma mensagem

```
POST /api/chat
    │
    ▼
ChatService
    │
    ├─ PersonaAdvisor      → lê persona do banco, coloca no contexto do advisor
    ├─ SummaryAdvisor      → busca resumos episódicos relevantes (pgvector), coloca no contexto
    ├─ SemanticFactAdvisor → busca fatos semânticos relevantes (pgvector), coloca no contexto
    └─ FinalPromptAdvisor  → lê os 3 contextos e monta o system prompt unificado
    │
    ▼
DeepSeek API (deepseek-chat)
    │
    ▼
Salva resposta + publica ChatCompletedEvent (assíncrono)
    │
    ▼
MemoryWorker (@Async @EventListener)
    ├─ PersonaExtractionService  → LLM extrai pares chave/valor → salva em user_persona
    ├─ SummaryExtractionService  → LLM resume a conversa → salva em conversation_summary + embedding
    └─ SemanticExtractionService → LLM extrai fatos → salva em semantic_memory + embedding
```

A atualização de memória é **assíncrona**: o usuário recebe a resposta imediatamente, e o processamento de memória acontece em background.

---

## Stack de tecnologia

| Componente | Escolha | Motivo |
|---|---|---|
| Framework | Spring Boot 3.3.5 | Ecossistema maduro, Spring AI nativo |
| AI Client | Spring AI 1.0.0 | Abstração sobre múltiplos LLMs, advisor pipeline |
| LLM (chat) | DeepSeek (`deepseek-chat`) | API OpenAI-compatível, custo baixo, ótima qualidade |
| LLM (embeddings) | Ollama (`nomic-embed-text`) | **Gratuito e local** — DeepSeek não oferece embedding |
| Banco de dados | PostgreSQL 16 + pgvector | Busca vetorial nativa, sem serviço externo extra |
| Migrations | Flyway | Schema versionado e reproduzível |
| Build | Maven | Padrão Spring Boot |

### Por que Ollama para embeddings?

O DeepSeek não oferece endpoint de embeddings. As alternativas avaliadas foram:
- **OpenAI** (`text-embedding-ada-002`): pago, requer outra API key
- **Ollama local** (`nomic-embed-text`): gratuito, roda localmente, compatível com a API OpenAI — apenas uma mudança de `base-url` no `application.yaml`

O modelo `nomic-embed-text` gera vetores de **768 dimensões** (vs 1536 do ada-002), com qualidade equivalente para recuperação em português e inglês.

### Por que o advisor pipeline?

O `CallAdvisor` do Spring AI permite interceptar a chamada ao LLM antes e depois. Cada tipo de memória é um advisor independente que injeta seu contexto sem saber dos outros. O `FinalPromptAdvisor` (ordem 999, último a executar) consolida tudo em um único system prompt. Isso mantém cada advisor coeso e facilita adicionar novos tipos de memória sem modificar código existente.

---

## Pré-requisitos

- **Java 17+**
- **Docker Desktop** (para o PostgreSQL)
- **Maven 3.9+**
- **Ollama** instalado e rodando localmente
- **DeepSeek API Key** — obtenha em [platform.deepseek.com](https://platform.deepseek.com)

### Instalação do Ollama

```bash
# macOS / Linux
curl -fsSL https://ollama.com/install.sh | sh

# Windows: baixe o instalador em https://ollama.com/download
```

Após instalar, baixe o modelo de embedding:

```bash
ollama pull nomic-embed-text
```

O servidor Ollama deve estar rodando em `http://localhost:11434`.

---

## Como rodar

### 1. Variável de ambiente

Crie um arquivo `.env` na raiz do projeto (use `.env.example` como base):

```bash
cp .env.example .env
# edite .env e coloque sua DEEPSEEK_API_KEY
```

Ou exporte diretamente:

```bash
export DEEPSEEK_API_KEY=sk-...
```

### 2. Banco de dados (Docker)

```bash
docker compose up -d
```

Isso sobe o PostgreSQL 16 com pgvector na porta **5433**. O Flyway aplica as migrations automaticamente na primeira execução.

### 3. Aplicação

```bash
mvn spring-boot:run
```

---

## Endpoints da API

### Enviar mensagem

```http
POST /api/chat
Content-Type: application/json

{
  "message": "Olá! Prefiro respostas em português e uso IntelliJ IDEA.",
  "conversationId": null
}
```

Resposta:
```json
{
  "conversationId": "550e8400-e29b-41d4-a716-446655440000",
  "message": "Olá! Claro, posso te ajudar em português..."
}
```

Para continuar a conversa, passe o `conversationId` retornado:

```json
{
  "message": "Quais são boas práticas para Clean Architecture?",
  "conversationId": "550e8400-e29b-41d4-a716-446655440000"
}
```

### Listar conversas

```http
GET /api/conversations
```

### Mensagens de uma conversa

```http
GET /api/conversations/{conversationId}/messages
```

---

## Estrutura do projeto

```
src/main/java/com/poc/ai/memory/
├── AiAgentMemoryApplication.java
├── chat/                          # Entidades e serviços de chat
│   ├── Conversation.java
│   ├── ChatMessage.java
│   ├── ConversationService.java
│   └── ChatService.java           # Orquestra advisors e publica evento
├── config/
│   ├── AppConfig.java             # Bean do ChatClient
│   └── AsyncConfig.java           # Habilita @Async
├── controller/
│   ├── ChatController.java
│   └── ConversationController.java
├── dto/                           # ChatRequest, ChatResponse, MessageDto
├── event/
│   └── ChatCompletedEvent.java    # Dispara atualização de memória
└── memory/
    ├── MemoryWorker.java          # @Async listener — atualiza os 3 tipos de memória
    ├── persona/                   # Memória de perfil (chave/valor)
    ├── episodic/                  # Memória de resumos de conversas (vetorial)
    ├── semantic/                  # Memória de fatos aprendidos (vetorial)
    └── pipeline/
        └── FinalPromptAdvisor.java  # Consolida memória no system prompt
```

---

## Schema do banco

| Tabela | Conteúdo |
|---|---|
| `conversations` | Registro de cada sessão de chat |
| `chat_messages` | Histórico de mensagens (role + content) |
| `user_persona` | Pares chave/valor do perfil do usuário |
| `conversation_summary` | Resumos de conversas + vetor 768d |
| `semantic_memory` | Fatos aprendidos + vetor 768d |

---

## Comandos Maven úteis

```bash
# Build
mvn clean package

# Build sem testes
mvn clean package -DskipTests

# Rodar testes
mvn test

# Rodar a aplicação
mvn spring-boot:run
```
