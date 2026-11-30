# Baozi Store - API REST

Atividade prática de Desenvolvimento Web Back-End (UNINTER).
API REST para controle de clientes, produtos e pedidos de uma loja de pão chinês.

**Tecnologias:** Java 17+, Spring Boot, Spring Data JPA, MySQL e Postman.

## Como executar

Requisitos: JDK 17 ou superior e Docker.

```bash
docker compose up -d --wait
./mvnw spring-boot:run
```

No Windows, use `.\mvnw.cmd spring-boot:run`. A API fica em `http://localhost:8080`.

Para usar um MySQL já instalado, crie o banco e defina as variáveis `DB_URL`, `DB_USER` e `DB_PASSWORD`.

Testes (com o banco em execução): `./mvnw test`

## Endpoints

| Método | Cliente | Produto | Pedido | Resposta |
|---|---|---|---|---|
| POST | `/clientes` | `/produtos` | `/pedidos` | 201 |
| GET | `/clientes` | `/produtos` | `/pedidos` | 200 |
| GET | `/clientes/{id}` | `/produtos/{id}` | `/pedidos/{id}` | 200 ou 404 |
| DELETE | `/clientes/{id}` | `/produtos/{id}` | `/pedidos/{id}` | 204 ou 404 |

Dados inválidos retornam 400. Apagar um cliente ou produto que possui pedidos retorna 409.

Exemplos de corpo (JSON):

```json
{ "nome": "Marcos5200962", "clienteDesde": "2026-11-30" }
{ "nome": "Baozi", "preco": 6.50, "estoque": true }
{ "clienteId": 1, "produtoId": 1, "quantidade": 3 }
```

## Estrutura

```
src/main/java/br/com/uninter/baozi
├── model        # entidades JPA
├── repository   # acesso ao banco
└── controller   # endpoints REST
```

A coleção do Postman está em `postman/` e o diagrama de caso de uso em `docs/`.
