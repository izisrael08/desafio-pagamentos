# Desafio Técnico - API de Pagamentos FADESP

API RESTful desenvolvida em Java com Spring Boot para o desafio técnico da FADESP. 
A aplicação gerencia o ciclo de vida de pagamentos, permitindo criar, consultar, atualizar e excluir (logicamente) registros de pagamento.

## 🛠️ Tecnologias Utilizadas
- **Java 17** & **Spring Boot 3**
- **Spring Data JPA** para persistência de dados.
- **H2 Database** como banco de dados em memória.
- **Maven** para gerenciamento de dependências.
- **Lombok** para reduzir código boilerplate.
- **Spring Validation** para validação dos dados de entrada.
- **SpringDoc OpenAPI (Swagger)** para documentação interativa da API.

## 🚀 Como Executar

Existem duas maneiras de executar a aplicação: localmente com Maven ou via Docker.

### 1. Executando Localmente

**Pré-requisitos:**
- JDK 17 ou superior.
- Apache Maven.

**Passos:**
1. Clone este repositório.
2. Navegue até a pasta do projeto e execute o comando abaixo:
   ```bash
   ./mvnw spring-boot:run
   ```
3. A API estará disponível em `http://localhost:8080/swagger-ui/index.html#/`.

### 2. 🐳 Executando com Docker

**Pré-requisitos:**
- Docker instalado e em execução.

**Passos:**
1. Na raiz do projeto, construa a imagem Docker:
   ```bash
   docker build -t desafio-pagamentos-api .
   ```
2. Após a construção da imagem, inicie um contêiner:
   ```bash
   docker run -p 8080:8080 desafio-pagamentos-api
   ```
3. A API estará disponível em `http://localhost:8080/swagger-ui/index.html#/`.

## ✅ Testes Unitários
O projeto possui uma suíte de testes unitários para a camada de serviço (`PaymentService`), garantindo a confiabilidade das principais regras de negócio, como a transição de status, exclusão lógica e listagem de pagamentos.

Para executar os testes, utilize o seguinte comando na raiz do projeto:
```bash
./mvnw test
```

## 📄 Documentação da API (Swagger)
A API é autodocumentada usando SpringDoc OpenAPI. Após iniciar a aplicação, você pode acessar a interface do Swagger para visualizar todos os endpoints e testá-los de forma interativa.

- **URL da UI do Swagger:** [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)

## 📊 Banco de Dados (H2 Console)
O projeto utiliza um banco de dados H2 em memória. O console para consulta direta ao banco pode ser acessado enquanto a aplicação está em execução.

- **URL do H2 Console:** [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
- **JDBC URL:** `jdbc:h2:mem:pagamentosdb`
- **Username:** `sa`
- **Password:** (deixe em branco)

---

## Endpoints da API

A seguir estão detalhados os endpoints disponíveis na aplicação.

### 1. Criar um Pagamento
Cria um novo registro de pagamento. O status inicial será sempre `PENDENTE`.

- **Método:** `POST`
- **URL:** `/api/pagamentos`

**Exemplo de corpo da requisição (Boleto/Pix):**
```json
{
  "debitoCodigo": 12345,
  "pagadorDocumento": "123.456.789-00",
  "metodoPagamento": "PIX",
  "valor": 150.75
}
```

**Exemplo de corpo da requisição (Cartão):**
```json
{
  "debitoCodigo": 54321,
  "pagadorDocumento": "11.222.333/0001-44",
  "metodoPagamento": "CARTAO_CREDITO",
  "cartaoNumero": "1234-5678-9012-3456",
  "valor": 500.00
}
```

**Exemplo de resposta (Sucesso `200 OK`):**
```json
{
  "id": 1,
  "debitoCodigo": 12345,
  "pagadorDocumento": "123.456.789-00",
  "metodoPagamento": "PIX",
  "cartaoNumero": null,
  "valor": 150.75,
  "status": "PENDENTE"
}
```

### 2. Listar Pagamentos (com Filtros)
Lista todos os pagamentos ou filtra a lista com base nos parâmetros fornecidos. Os filtros podem ser combinados.

- **Método:** `GET`
- **URL:** `/api/pagamentos`
- **Parâmetros de Query (Opcionais):**
    - `debito` (Integer): Filtra por código do débito.
    - `documento` (String): Filtra por CPF/CNPJ do pagador.
    - `status` (String): Filtra por status do pagamento (`PENDENTE`, `PROCESSADO_SUCESSO`, `PROCESSADO_FALHA`, `INATIVO`).

**Exemplos de uso:**
- **Listar todos:** `GET /api/pagamentos`
- **Filtrar por documento:** `GET /api/pagamentos?documento=123.456.789-00`
- **Filtrar por status e código do débito:** `GET /api/pagamentos?status=PENDENTE&debito=12345`

**Exemplo de resposta (Sucesso `200 OK`):**
```json
[
  {
    "id": 1,
    "debitoCodigo": 12345,
    "pagadorDocumento": "123.456.789-00",
    "metodoPagamento": "PIX",
    "cartaoNumero": null,
    "valor": 150.75,
    "status": "PENDENTE"
  }
]
```

### 3. Atualizar Status de um Pagamento
Atualiza o status de um pagamento existente, respeitando as regras de transição.

- **Método:** `PATCH`
- **URL:** `/api/pagamentos/{id}/status`
- **Parâmetro de Path:**
    - `{id}` (Long): ID do pagamento a ser atualizado.
- **Parâmetro de Query:**
    - `novoStatus` (String): O novo status para o pagamento (`PROCESSADO_SUCESSO`, `PROCESSADO_FALHA`, `PENDENTE`).

**Exemplo de requisição `curl`:**
```bash
curl -X PATCH "http://localhost:8080/api/pagamentos/1/status?novoStatus=PROCESSADO_SUCESSO"
```

**Exemplo de resposta (Sucesso `200 OK`):**
```json
{
  "id": 1,
  "debitoCodigo": 12345,
  "pagadorDocumento": "123.456.789-00",
  "metodoPagamento": "PIX",
  "cartaoNumero": null,
  "valor": 150.75,
  "status": "PROCESSADO_SUCESSO"
}
```

### 4. Excluir um Pagamento (Exclusão Lógica)
Realiza a exclusão lógica de um pagamento, alterando seu status para `INATIVO`. Esta operação só é permitida se o pagamento estiver com o status `PENDENTE`.

- **Método:** `DELETE`
- **URL:** `/api/pagamentos/{id}`
- **Parâmetro de Path:**
    - `{id}` (Long): ID do pagamento a ser excluído.

**Exemplo de requisição `curl`:**
```bash
curl -X DELETE "http://localhost:8080/api/pagamentos/1"
```

**Resposta (Sucesso):** `204 No Content`

---
Desenvolvido por **Israel Guedes**
