# Servico Auditor DLQ

Servico independente para consumir mensagens de uma Dead Letter Queue (DLQ), classificar a severidade do erro e persistir o payload em um banco de auditoria.

## Objetivo

Quando uma mensagem vai para uma DLQ, ela deixa de ser apenas um evento de negocio e passa a ser uma evidencia de falha. Este servico atua como um ponto de auditoria: ele escuta a fila DLQ, registra o conteudo bruto da mensagem, calcula uma prioridade de analise e salva tudo no banco para consulta posterior.

## Arquitetura escolhida

A arquitetura escolhida foi **Layered Architecture (arquitetura em camadas)**.

Escolhi esse modelo porque o servico tem uma responsabilidade pequena e muito bem delimitada: consumir uma mensagem da DLQ, aplicar uma regra de negocio simples e persistir o registro de auditoria. Para esse tipo de servico de apoio, uma arquitetura hexagonal completa tambem funcionaria, mas adicionaria mais contratos e classes do que o problema exige. A arquitetura em camadas deixa o fluxo claro, direto e facil de explicar:

- `messaging`: camada de entrada. Contem o consumer SQS, que conhece a tecnologia AWS SQS e recebe as mensagens da DLQ.
- `application`: camada de caso de uso. Orquestra o processamento da mensagem, chama a regra de negocio e salva o registro.
- `domain`: camada de regra de negocio. Contem o contrato do evento, os enums de status/severidade e o classificador de severidade.
- `persistence`: camada de saida para banco de dados. Contem a entidade JPA e o repository.

Essa separacao evita que o listener SQS tenha regra de negocio dentro dele. O listener apenas recebe a mensagem e delega. A regra de severidade fica no dominio, onde pode ser testada sem Spring, sem AWS e sem banco. A persistencia fica isolada na camada `persistence`, facilitando troca futura do H2 por PostgreSQL, MySQL ou outro banco.

## Fluxo de processamento

1. A mensagem chega na fila DLQ configurada.
2. `DlqConsumer` recebe o payload bruto via `@SqsListener`.
3. `DlqAuditService` interpreta o JSON do pedido.
4. `SeverityClassifier` soma as quantidades de `orderItems`.
5. A severidade e definida:
   - total maior que 100: `HIGH`
   - total entre 50 e 100, inclusive: `MEDIUM`
   - total menor que 50: `LOW`
6. Um registro e salvo na tabela `dlq_audit_records`.
7. A mensagem so e removida da DLQ se o metodo terminar com sucesso. Se o salvamento falhar, a excecao interrompe o listener e a mensagem permanece disponivel para nova tentativa, respeitando o comportamento do SQS.

## Contrato da mensagem esperada

```json
{
  "zipCode": "80010000",
  "customerId": 1,
  "orderItems": [
    {
      "sku": 1,
      "amount": 5
    },
    {
      "sku": 2,
      "amount": 3
    }
  ],
  "origin": "SQS_QUEUE",
  "occurredAt": "2024-05-20T14:30:00Z"
}
```

O consumer tambem aceita mensagens envelopadas por SNS. Se o JSON recebido possuir o campo `Message`, o servico usa o conteudo desse campo como payload real do pedido.

## Registro salvo no banco

A tabela `dlq_audit_records` guarda os principais campos pedidos na atividade:

```json
{
  "errorId": "uuid-gerado-pelo-servico",
  "queueName": "T04N_PAULO_HENRIQUE_ESTOPILHA.fifo",
  "payload": "{ ... conteudo bruto da mensagem ... }",
  "timestamp": "2026-05-07T14:30:00Z",
  "status": "PENDING_ANALYSIS",
  "severity": "LOW"
}
```

Tambem sao salvos campos auxiliares:

- `dlqMessageId`: identificador da mensagem no SQS.
- `failureReason`: motivo generico `MESSAGE_REDIRECTED_TO_DLQ`.

Observacao: a DLQ normalmente preserva o payload original e metadados da mensagem, mas nao carrega automaticamente a stacktrace ou excecao Java que causou a falha. Por isso, este servico persiste a evidencia disponivel: payload bruto, fila original, id da mensagem, status e severidade.

## Configuracao

As credenciais AWS devem ser configuradas por variaveis de ambiente. Nunca coloque chaves reais no Git.

```cmd
set "AWS_ACCESS_KEY_ID=SUA_ACCESS_KEY"
set "AWS_SECRET_ACCESS_KEY=SUA_SECRET_KEY"
set "AWS_SESSION_TOKEN=SEU_SESSION_TOKEN_TEMPORARIO"
set "AWS_REGION=us-east-1"
set "DLQ_QUEUE_NAME=T04N_PAULO_HENRIQUE_ESTOPILHA-DLQ.fifo"
set "ORIGINAL_QUEUE_NAME=T04N_PAULO_HENRIQUE_ESTOPILHA.fifo"
```

O `AWS_SESSION_TOKEN` so e necessario quando as credenciais forem temporarias, como em AWS Academy, AWS STS ou ambientes com credenciais de sessao. O `application.properties` usa a cadeia padrao de credenciais da AWS SDK, entao tambem e possivel usar perfis configurados em `~/.aws/credentials`.

Para validar as credenciais antes de iniciar a aplicacao:

```cmd
aws sts get-caller-identity
```

Se esse comando retornar erro de token invalido, gere/copiei novamente as credenciais no ambiente da AWS antes de rodar o servico.

## H2 Console

Com a aplicacao rodando, acesse:

```text
http://localhost:8081/h2-console
```

Dados de conexao:

```text
JDBC URL: jdbc:h2:mem:auditor_dlq
User Name: sa
Password: deixe em branco
```

Consulta para evidencia:

```sql
SELECT * FROM DLQ_AUDIT_RECORDS;
```

## Como executar

```cmd
.\mvnw.cmd spring-boot:run
```

## Como testar

```cmd
.\mvnw.cmd clean test
```

## Seguranca

O projeto possui `.gitignore` configurado para evitar envio de credenciais locais:

```gitignore
.vscode/
.env
.env.*
*.env
*.pem
*.key
*accessKeys*.csv
*credentials*.csv
application-local.properties
application-secrets.properties
```

Antes de fazer push, confira:

```cmd
git status --short
```

Nao use `git add -f` em arquivos de credenciais.
