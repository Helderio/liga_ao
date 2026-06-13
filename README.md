# Liga AO Backend

Backend Spring Boot 3 para a migração Supabase -> PostgreSQL "raiz" do Liga AO.

## Requisitos

- Java 21+
- Maven 3.9+
- PostgreSQL 16+

## Configuração

Variáveis principais:

- `DB_URL=jdbc:postgresql://localhost:5432/liga_ao`
- `DB_USER=postgres`
- `DB_PASSWORD=postgres`
- `JWT_SECRET=uma-chave-com-pelo-menos-32-caracteres`
- `CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173`
- `ADMIN_EMAIL=admin@ligaao.ao` e `ADMIN_PASSWORD=...` para criar/promover o primeiro admin no arranque

`CORS_ALLOWED_ORIGINS` deve ser uma lista explícita de origens. Não use `*`, porque a API permite credenciais e o Spring rejeita wildcard nesse modo.

`points` e `email_verified` existem no schema como campos reservados para a próxima fase. No MVP atual, o login não exige verificação de email e a gamificação ainda não incrementa pontos automaticamente.

## Executar

```bash
mvn spring-boot:run
```

Swagger:

```text
http://localhost:8080/swagger-ui.html
```

As migrations Flyway ficam em `src/main/resources/db/migration`.

## Docker

Build local:

```bash
docker build -t liga-ao-api .
```

Executar usando o Postgres do `docker-compose.yml`:

```bash
docker compose up -d postgres
docker run --rm -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5432/liga_ao \
  -e DB_USER=postgres \
  -e DB_PASSWORD=postgres \
  -e JWT_SECRET=uma-chave-com-pelo-menos-32-caracteres \
  liga-ao-api
```

## Deploy no Render

O arquivo `render.yaml` cria:

- Web service Docker `liga-ao-api`
- PostgreSQL `liga-ao-db`
- `DATABASE_URL` vindo do banco Render
- `JWT_SECRET` gerado automaticamente
- `ADMIN_EMAIL` / `ADMIN_PASSWORD` pedidos no primeiro Blueprint para bootstrap do admin
- health check em `/health`

No primeiro deploy pelo Blueprint, informe `CORS_ALLOWED_ORIGINS` quando o Render pedir. Exemplo:

```text
https://seu-frontend.vercel.app,http://localhost:5173
```

A aplicação aceita tanto `DB_URL` no formato JDBC quanto `DATABASE_URL` no formato do Render (`postgresql://user:password@host:port/database`).
# liga_ao
