# API de Gerenciamento de Produtos

API REST em Java com Spring Boot para cadastro e consulta de produtos. O projeto usa arquitetura em camadas
(controller, service, repository), validação de entrada, DTOs, tratamento centralizado de erros e testes automatizados.

## Tecnologias

- Java 17
- Spring Boot 3 (Web, Data JPA, Validation)
- PostgreSQL (execução padrão) e H2 em memória (perfil `h2` e testes)
- Maven (com Maven Wrapper)
- JUnit 5, Mockito e MockMvc

## Arquitetura

```text
controllers/   ProductControllers        rotas HTTP e códigos de status
services/      ProductService            regras de negócio
repositories/  ProductRepository         acesso ao banco (Spring Data JPA)
models/        ProductModel              entidade JPA (tabela tb_products)
dtos/          ProductRecordDto          entrada (validada com Bean Validation)
               ProductResponseDto        saída
exceptions/    GlobalExceptionHandler    erros HTTP no formato ProblemDetail
               ProductNotFoundException
```

## Como executar

1. Crie o banco no PostgreSQL:

   ```sql
   CREATE DATABASE products;
   ```

2. Defina as variáveis de ambiente (a senha não fica no código):

   ```bash
   export DB_PASSWORD=sua_senha          # PowerShell: $env:DB_PASSWORD="sua_senha"
   # opcionais: DB_URL (padrão jdbc:postgresql://localhost:5432/products) e DB_USER (padrão postgres)
   ```

3. Suba a aplicação:

   ```bash
   ./mvnw spring-boot:run
   ```

A API fica em `http://localhost:8080`. As tabelas são criadas automaticamente na primeira execução.

### Rodar sem PostgreSQL (H2 em memória)

Para testar rapidamente, sem instalar banco, use o perfil `h2`. Os dados somem ao encerrar a aplicação.

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

O console do H2 fica em `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:products`, usuário `sa`, senha vazia).

## Endpoints

| Método | Rota | Descrição | Respostas |
| --- | --- | --- | --- |
| POST | `/products` | Cria um produto | 201 (com `Location`), 400 |
| GET | `/products` | Lista os produtos; `?name=texto` filtra pelo nome | 200 |
| GET | `/products/{id}` | Busca um produto pelo ID (UUID) | 200, 400, 404 |
| PUT | `/products/{id}` | Atualiza nome e valor | 200, 400, 404 |
| DELETE | `/products/{id}` | Remove o produto | 204, 400, 404 |

Corpo de POST e PUT:

```json
{ "name": "Mouse sem fio", "value": 89.90 }
```

Resposta de sucesso:

```json
{ "id": "3f2a9c1e-5b7d-4e8a-9c21-7d4e5f6a8b90", "name": "Mouse sem fio", "value": 89.90 }
```

Resposta de erro de validação (400):

```json
{
  "title": "Erro de validação",
  "status": 400,
  "detail": "Dados inválidos.",
  "errors": { "value": "O valor deve ser maior que zero" }
}
```

Exemplo com curl:

```bash
curl -X POST localhost:8080/products -H 'Content-Type: application/json' \
  -d '{"name":"Mouse sem fio","value":89.90}'
curl 'localhost:8080/products?name=mouse'
```

## Validações

- `name`: obrigatório, não pode ser vazio e tem no máximo 120 caracteres.
- `value`: obrigatório e maior que zero.

## Testes

```bash
./mvnw test
```

Os testes não precisam do PostgreSQL: usam o perfil `test` com H2 em memória.

- `ProductServiceTest`: regras do serviço com repository falso (Mockito).
- `ProductControllersTest`: rotas, status HTTP e validações com MockMvc.
- `ProductApiIntegrationTest`: aplicação completa com H2, do POST ao DELETE.

## Autor

Desenvolvido por Eilton Neto ([@eiltonneto](https://github.com/eiltonneto)).
