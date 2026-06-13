# Liga AO — Migração Supabase → PostgreSQL "raiz" + Spring Boot

**Documento técnico de planeamento para implementação (uso interno / prompt de execução para Codex)**

Repositório frontend de referência: `Helderio/liga_AO` (React + TanStack Start, atualmente sobre Supabase: Postgres gerido + Supabase Auth + RLS + Edge/server functions).

Objetivo deste documento: especificar, de forma exaustiva, tudo o que precisa de ser construído num novo backend **Java 21 + Spring Boot 3.x + PostgreSQL** (sem Supabase), seguindo o mesmo padrão arquitetural já usado noutros projetos do autor (Estudar Hub, Zela, LACUNA): API REST stateless, JWT próprio, PostgreSQL "raiz" com migrations Flyway, lógica de autorização movida de RLS/triggers para a camada de serviço.

---

## 1. Estado atual (Supabase) — o que existe e tem de ser substituído

### 1.1 Autenticação
- Supabase Auth (`auth.users`), tokens JWT emitidos pelo Supabase, validados via `supabaseAdmin.auth.getClaims(token)`.
- Trigger `handle_new_user` cria automaticamente uma linha em `profiles` quando um utilizador se regista.

### 1.2 Base de dados (schema `public`)
Tabelas existentes (ver `supabase/migrations/*.sql`):
- `profiles` (id, display_name, points, created_at) — 1:1 com o utilizador autenticado.
- `stations` (id, name, brand, address, province, lat, lng, status[pending/approved/rejected], confirmations_count, submitted_by_user_id, submitted_by_device_id, created_at).
- `reports` (id, station_id, user_id?, device_id?, fuel_type[gasolina/gasoleo], status[disponivel/pouco/sem_stock], price_kz?, queue_minutes?, note?, source[community/official], created_at).
- `proximity_alerts` (id, user_id, station_id, fuel_type, active, created_at, UNIQUE(user_id, station_id, fuel_type)).
- `user_roles` (id, user_id, role[admin/moderator/user/station_owner], created_at, UNIQUE(user_id, role)).
- `station_managers` (id, user_id, station_id, role[owner/staff], verified_at, created_at, UNIQUE(user_id, station_id)).
- `station_manager_requests` (id, user_id, station_id?, station_name_hint?, full_name, phone, proof?, status[pending/approved/rejected], created_at).
- `server_error_logs` (id, function_name, error_message, error_code?, user_id?, device_id_hash?, context jsonb?, created_at).
- View `station_status_latest` — última leitura por (station_id, fuel_type) nas últimas 6h, dando prioridade a `source = official`.

### 1.3 Lógica de negócio hoje em RLS/triggers/funções Postgres (tem de migrar para Java)
- `has_role(user_id, role)` e `is_station_manager(user_id, station_id)` — funções `SECURITY DEFINER` usadas em policies.
- `validate_report` — valida `price_kz` (0–100000), `queue_minutes` (0–600), e exige `device_id` (≥6 chars) quando `user_id IS NULL`.
- `prevent_self_role_change` — impede que um admin altere a própria entrada em `user_roles`.
- Policies RLS que determinam: leitura pública de `stations` apenas se `status = approved` (ou se for o submissor, ou admin); inserção de `stations` só com `status = pending`; leitura pública de `reports` sem a coluna `device_id`; `proximity_alerts`/`user_roles`/`station_managers` restritos ao próprio utilizador ou admin.

### 1.4 Lógica de negócio hoje em `src/lib/*.functions.ts` (server functions, tem de migrar para Java)
- `listStations` — lista postos aprovados + último estado de gasolina/gasóleo (join com `station_status_latest`).
- `getStationDetail` — detalhe do posto + últimos 30 reportes; visibilidade controlada (aprovado, ou dono, ou admin).
- `submitReport` — rate limit 5 reportes / 10 min por `deviceId`; grava reporte `source=community`; se o posto estiver `pending`, incrementa `confirmations_count` e auto-aprova ao chegar a 3.
- `submitStation` — rate limit 1 submissão / hora por `deviceId`; cria posto com `status=pending`, `confirmations_count=0`.
- `listMySubmittedStations` — postos submetidos pelo utilizador (por `user_id` ou `device_id`).
- `toggleProximityAlert` / `listMyAlerts` — upsert/delete de alertas; listagem com join no posto.
- `listMyManagedStations` / `iAmManager` — postos geridos pelo utilizador + estado atual.
- `submitOfficialReport` — exige que o utilizador seja `station_manager` do posto; grava reporte `source=official`.
- `requestManagerAccess` / `listMyManagerRequests` — pedido de acesso a gestão de posto.
- `getErrorMonitoring` (admin only) — agrega `server_error_logs`: últimos 50, total na última hora/24h, contagem por função na última hora, alertas (>=10 = high, >=30 = critical), top 5 devices por hash.

---

## 2. Stack alvo

- **Java 21**, **Spring Boot 3.x**.
- **Spring Web** (REST API stateless).
- **Spring Security + JWT** (access token + refresh token, sem dependência de Supabase Auth).
- **Spring Data JPA + Hibernate**.
- **PostgreSQL** (instância própria — Render/Railway/VPS, não Supabase).
- **Flyway** para migrations versionadas (`V1__...sql`, `V2__...sql`, ...).
- **Bucket4j** (ou tabela própria) para rate limiting partilhado entre instâncias.
- **Bean Validation (Jakarta Validation)** para DTOs de entrada.
- **springdoc-openapi** para documentação Swagger.
- **Testcontainers + JUnit 5** para testes de integração com Postgres real.
- **BCrypt** (`PasswordEncoder`) para hashing de passwords.

---

## 3. Estrutura de pacotes

```
com.helderio.ligaao
├── config/            (SecurityConfig, CorsConfig, OpenApiConfig, JwtConfig)
├── auth/              (AuthController, AuthService, JwtService, RefreshToken)
├── user/              (User entity, UserRole entity, UserService, ProfileController)
├── station/           (Station entity, StationService, StationController, StationRepository)
├── report/            (Report entity, ReportService, ReportController, StationStatusLatest)
├── alert/             (ProximityAlert entity, AlertService, AlertController)
├── manager/           (StationManager, StationManagerRequest, ManagerService, ManagerController)
├── admin/             (AdminController — gestão de roles, aprovação de postos/pedidos)
├── monitoring/        (ServerErrorLog entity, ErrorLogService, MonitoringController)
├── ratelimit/         (RateLimitService, DeviceRateLimit entity)
├── common/            (exceptions, ApiError, base DTOs, GeoUtils para Haversine + bounding box Angola)
└── LigaAoApplication.java
```

---

## 4. Modelo de dados — migrations Flyway

> O schema relacional pode ser praticamente o mesmo do Supabase, removendo tudo o que é específico do Supabase (RLS, `auth.users`, `auth.uid()`, `security definer`, grants `anon`/`authenticated`/`service_role`). A tabela `auth.users` é substituída por `app_users`, gerida inteiramente pela aplicação.

### V1 — Schema base
```sql
CREATE TYPE fuel_type AS ENUM ('gasolina', 'gasoleo');
CREATE TYPE station_status AS ENUM ('disponivel', 'pouco', 'sem_stock');
CREATE TYPE station_approval AS ENUM ('pending', 'approved', 'rejected');
CREATE TYPE report_source AS ENUM ('community', 'official');
CREATE TYPE app_role AS ENUM ('admin', 'moderator', 'user', 'station_owner');
CREATE TYPE manager_role AS ENUM ('owner', 'staff');
CREATE TYPE request_status AS ENUM ('pending', 'approved', 'rejected');

CREATE TABLE app_users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  email TEXT NOT NULL UNIQUE,
  password_hash TEXT NOT NULL,
  display_name TEXT,
  points INTEGER NOT NULL DEFAULT 0,
  email_verified BOOLEAN NOT NULL DEFAULT false,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE user_roles (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  role app_role NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE(user_id, role)
);

CREATE TABLE stations (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name TEXT NOT NULL,
  brand TEXT,
  address TEXT,
  province TEXT NOT NULL DEFAULT 'Luanda',
  lat DOUBLE PRECISION NOT NULL,
  lng DOUBLE PRECISION NOT NULL,
  status station_approval NOT NULL DEFAULT 'pending',
  confirmations_count INTEGER NOT NULL DEFAULT 0,
  submitted_by_user_id UUID REFERENCES app_users(id),
  submitted_by_device_id TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX stations_province_idx ON stations(province);
CREATE INDEX stations_status_idx ON stations(status);

CREATE TABLE reports (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  station_id UUID NOT NULL REFERENCES stations(id) ON DELETE CASCADE,
  user_id UUID REFERENCES app_users(id),
  device_id TEXT,
  fuel_type fuel_type NOT NULL,
  status station_status NOT NULL,
  price_kz INTEGER,
  queue_minutes INTEGER,
  note TEXT,
  source report_source NOT NULL DEFAULT 'community',
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX reports_station_fuel_created_idx ON reports(station_id, fuel_type, created_at DESC);
CREATE INDEX reports_created_idx ON reports(created_at DESC);
CREATE INDEX reports_source_idx ON reports(station_id, fuel_type, source, created_at DESC);

CREATE TABLE proximity_alerts (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  station_id UUID NOT NULL REFERENCES stations(id) ON DELETE CASCADE,
  fuel_type fuel_type NOT NULL,
  active BOOLEAN NOT NULL DEFAULT true,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE(user_id, station_id, fuel_type)
);
CREATE INDEX proximity_alerts_user_idx ON proximity_alerts(user_id);

CREATE TABLE station_managers (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  station_id UUID NOT NULL REFERENCES stations(id) ON DELETE CASCADE,
  role manager_role NOT NULL DEFAULT 'staff',
  verified_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  UNIQUE(user_id, station_id)
);
CREATE INDEX station_managers_user_idx ON station_managers(user_id);
CREATE INDEX station_managers_station_idx ON station_managers(station_id);

CREATE TABLE station_manager_requests (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  station_id UUID REFERENCES stations(id) ON DELETE CASCADE,
  station_name_hint TEXT,
  full_name TEXT NOT NULL,
  phone TEXT NOT NULL,
  proof TEXT,
  status request_status NOT NULL DEFAULT 'pending',
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX station_manager_requests_user_idx ON station_manager_requests(user_id);
CREATE INDEX station_manager_requests_status_idx ON station_manager_requests(status);

CREATE TABLE server_error_logs (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  function_name TEXT NOT NULL,
  error_message TEXT NOT NULL,
  error_code TEXT,
  user_id UUID,
  device_id_hash TEXT,
  context JSONB,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX server_error_logs_created_at_idx ON server_error_logs(created_at DESC);
CREATE INDEX server_error_logs_function_name_idx ON server_error_logs(function_name, created_at DESC);
```

### V2 — Refresh tokens (necessário para JWT próprio)
```sql
CREATE TABLE refresh_tokens (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
  token_hash TEXT NOT NULL UNIQUE,
  expires_at TIMESTAMPTZ NOT NULL,
  revoked_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX refresh_tokens_user_idx ON refresh_tokens(user_id);
```

### V3 — Rate limiting persistente (substitui os `Map` em memória)
```sql
CREATE TABLE device_rate_limits (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  device_id TEXT NOT NULL,
  action TEXT NOT NULL,           -- 'report' | 'station_submit'
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX device_rate_limits_lookup_idx ON device_rate_limits(device_id, action, created_at DESC);
```

### Seed inicial (provinces, marcas) — opcional como `V4__seed.sql`
Carregar `PROVINCES` e `BRANDS` (Sonangol, Pumangol, TotalEnergies) como dados de referência se forem usados em validação no backend (atualmente são constantes no frontend, em `src/lib/schemas.ts`).

---

## 5. Entidades JPA (resumo por tabela)

- `AppUser` — id, email, passwordHash, displayName, points, emailVerified, createdAt; `@OneToMany` para `UserRole`.
- `UserRole` — id, user (ManyToOne), role (enum `Role { ADMIN, MODERATOR, USER, STATION_OWNER }`), createdAt.
- `Station` — id, name, brand, address, province, lat, lng, status (enum `StationApproval { PENDING, APPROVED, REJECTED }`), confirmationsCount, submittedByUser (nullable), submittedByDeviceId (nullable), createdAt.
- `Report` — id, station (ManyToOne), user (nullable), deviceId (nullable), fuelType (enum `FuelType { GASOLINA, GASOLEO }`), status (enum `StationStatus { DISPONIVEL, POUCO, SEM_STOCK }`), priceKz, queueMinutes, note, source (enum `ReportSource { COMMUNITY, OFFICIAL }`), createdAt.
- `ProximityAlert` — id, user, station, fuelType, active, createdAt; constraint única (user, station, fuelType).
- `StationManager` — id, user, station, role (enum `ManagerRole { OWNER, STAFF }`), verifiedAt, createdAt; constraint única (user, station).
- `StationManagerRequest` — id, user, station (nullable), stationNameHint, fullName, phone, proof, status (enum `RequestStatus { PENDING, APPROVED, REJECTED }`), createdAt.
- `ServerErrorLog` — id, functionName, errorMessage, errorCode, userId, deviceIdHash, context (JSONB, `@JdbcTypeCode(SqlTypes.JSON)` ou `Map<String,Object>`), createdAt.
- `RefreshToken` — id, user, tokenHash, expiresAt, revokedAt, createdAt.
- `DeviceRateLimit` — id, deviceId, action (enum), createdAt.

### `station_status_latest` — implementação no Java
Em vez de uma `VIEW` do Postgres (que também é uma opção válida e mais simples de manter), recomenda-se implementar como query nativa repetível, encapsulada em `ReportRepository`:

```sql
SELECT DISTINCT ON (station_id, fuel_type)
  station_id, fuel_type, status, price_kz, queue_minutes, source, created_at AS reported_at
FROM reports
WHERE created_at > now() - INTERVAL '6 hours'
ORDER BY station_id, fuel_type, (source = 'official') DESC, created_at DESC;
```
Mapeado para um DTO `LatestStatusDto(stationId, fuelType, status, priceKz, queueMinutes, source, reportedAt)`. Se preferires manter a `VIEW` (mais próximo do estado atual), cria-a na V1 como `CREATE VIEW station_status_latest AS ...` e mapeia com `@Subselect` (Hibernate) ou entidade read-only.

---

## 6. Autenticação e autorização (substitui Supabase Auth + RLS)

### 6.1 Endpoints de auth
- `POST /api/auth/register` — `{email, password, displayName}` → cria `AppUser`, role `USER` por defeito, retorna tokens.
- `POST /api/auth/login` — `{email, password}` → valida BCrypt, retorna `{accessToken, refreshToken}`.
- `POST /api/auth/refresh` — `{refreshToken}` → valida hash em `refresh_tokens`, emite novo par (rotação de refresh token).
- `POST /api/auth/logout` — revoga o refresh token.
- `GET /api/auth/me` — retorna perfil + roles do utilizador autenticado.

### 6.2 JWT
- Access token de curta duração (15–30 min), claims: `sub` (userId), `email`, `roles` (lista).
- Refresh token de longa duração (7–30 dias), armazenado como hash em `refresh_tokens`, rotacionado a cada uso.
- `SecurityConfig`: `SecurityFilterChain` stateless, `JwtAuthenticationFilter` que valida o `Authorization: Bearer <token>` e popula o `SecurityContext` com `Authentication` (authorities = roles).

### 6.3 Mapeamento das policies RLS para regras de serviço
| Regra RLS/trigger atual | Onde fica no Spring |
|---|---|
| `stations_approved_read` | `StationService.findVisible(stationId, currentUserId)` — visível se `APPROVED`, ou `submittedByUser == currentUser`, ou `hasRole(ADMIN)` |
| `stations_anyone_submit` | `StationService.submit(...)` força `status = PENDING`; exige `submittedByUser` (autenticado) **ou** `submittedByDeviceId` válido (≥6 chars) |
| `stations_admin_update/delete` | `@PreAuthorize("hasRole('ADMIN')")` em `AdminStationController` |
| `reports_anyone_insert` / `validate_report` | `ReportService.submit(...)`: valida `priceKz` (0–100000), `queueMinutes` (0–600); exige `deviceId` quando anónimo |
| `reports_owner_update/delete` | `ReportService.delete(reportId, currentUser)` — só dono ou admin |
| coluna `device_id` oculta de `anon`/`authenticated` | DTO de resposta `ReportPublicDto` simplesmente não inclui `deviceId` |
| `alerts_self_all` | `AlertController` sempre filtra por `userId` do JWT |
| `roles_self_read` / `roles_admin_write` | `GET /api/users/me/roles` (próprio ou admin); `POST/DELETE /api/admin/users/{id}/roles` apenas `ADMIN` |
| `prevent_self_role_change` | `AdminUserService.assignRole(...)` lança 403 se `targetUserId == currentAdminId` |
| `managers_self_read` / `managers_admin_write` | `ManagerService` filtra por `userId`; escrita restrita a `ADMIN` |
| `manager_req_self_*` / `manager_req_admin_update` | `ManagerRequestService` — criação pelo próprio; aprovação/rejeição apenas `ADMIN` |
| `error_logs_admin_read` | `@PreAuthorize("hasRole('ADMIN')")` em `MonitoringController` |
| `has_role`, `is_station_manager` (funções SQL) | Métodos Java `UserService.hasRole(userId, role)` e `ManagerService.isManager(userId, stationId)`, usados nos services/`@PreAuthorize` |

---

## 7. Endpoints REST (contrato da API)

### 7.1 Stations
- `GET /api/stations` — lista postos `APPROVED` com `gasolina`/`gasoleo` (último estado, ≤6h). Público.
- `GET /api/stations/{id}` — detalhe + últimos 30 reportes. Público se `APPROVED`; senão exige ser submissor ou admin.
- `POST /api/stations` — submeter novo posto (`status=PENDING`). Body: `{name, brand?, address?, province, lat, lng, deviceId?}`. Valida bounding box de Angola (lat −18.5..−4, lng 11..24.5). Rate limit: 1/hora por `deviceId` (ou por utilizador autenticado).
- `GET /api/stations/mine?deviceId=...` — postos submetidos pelo utilizador atual (por `userId` se autenticado, senão por `deviceId`).

### 7.2 Reports
- `POST /api/reports` — reporte comunitário. Body: `{stationId, fuelType, status, priceKz?, queueMinutes?, note?, deviceId}`. Rate limit: 5/10min por `deviceId`. Se posto `PENDING`, incrementa `confirmationsCount`; ao atingir 3, `status → APPROVED`.
- `POST /api/reports/official` — requer JWT + ser `station_manager` do posto. Body sem `deviceId`; grava `source=OFFICIAL`.

### 7.3 Alerts
- `GET /api/alerts` — alertas do utilizador autenticado (com nome/endereço do posto).
- `PUT /api/alerts` — `{stationId, fuelType, active}`: upsert se `active=true`, delete se `active=false`. Único por (user, station, fuelType).

### 7.4 Managers
- `GET /api/managers/me` — postos geridos pelo utilizador + estado atual de combustível.
- `GET /api/managers/am-i-manager` — `{isManager: boolean}`.
- `POST /api/manager-requests` — `{stationId?, stationNameHint?, fullName, phone, proof?}`.
- `GET /api/manager-requests/mine` — últimos 10 pedidos do utilizador.

### 7.5 Admin
- `GET /api/admin/stations?status=pending` — fila de aprovação.
- `PATCH /api/admin/stations/{id}` — aprovar/rejeitar.
- `GET /api/admin/manager-requests?status=pending`
- `PATCH /api/admin/manager-requests/{id}` — aprovar (cria `StationManager`) / rejeitar.
- `POST /api/admin/users/{id}/roles` / `DELETE /api/admin/users/{id}/roles/{role}` — gestão de roles (bloqueado para auto-edição).
- `GET /api/admin/monitoring/errors` — réplica de `getErrorMonitoring`: `recent[50]`, `lastHourTotal`, `last24hTotal`, `perFunctionLastHour[]`, `alerts[]` (≥10 = HIGH, ≥30 = CRITICAL), `topDevices[5]`.

### 7.6 Profile
- `GET /api/users/me` — perfil (displayName, points, roles).
- `PATCH /api/users/me` — atualizar `displayName`.

---

## 8. Regras de negócio críticas (checklist de implementação)

1. **Bounding box de Angola** — validar `lat ∈ [-18.5, -4]` e `lng ∈ [11, 24.5]` em `StationService.submit`, replicando `isAngolaLat`/`isAngolaLng` do frontend.
2. **Auto-aprovação de posto** — em `ReportService.submit`, se `station.status == PENDING`: `confirmationsCount++`; se `>= 3` → `status = APPROVED`.
3. **Validação de reporte** — `priceKz` opcional, 0–100000; `queueMinutes` opcional, 0–600; `note` ≤ 280 chars; se `userId == null`, `deviceId` obrigatório (6–80 chars).
4. **Rate limiting**:
   - Reportes: 5 por `deviceId` em janelas de 10 minutos.
   - Submissão de posto: 1 por `deviceId` por hora.
   - Implementar via tabela `device_rate_limits` (contar linhas na janela) ou Bucket4j com `ProxyManager` baseado em Postgres/Redis — preferir solução partilhada entre instâncias (o `Map` em memória do código atual não escala horizontalmente).
5. **`station_status_latest`** — só considerar reportes com `created_at > now() - 6h`; em caso de empate, preferir `source = OFFICIAL`.
6. **Visibilidade de postos não aprovados** — apenas `submittedByUser` ou `ADMIN`.
7. **Reporte oficial** — exige linha em `station_managers` para `(userId, stationId)`.
8. **Auto-bloqueio de role** — admin não pode alterar/remover as próprias roles.
9. **Pontos/gamificação (`profiles.points`)** — atualmente não há lógica visível de atribuição de pontos no código revisado; confirmar com o autor se deve ser implementada agora (ex.: +N pontos por reporte) ou deixada para uma fase posterior.
10. **Logs de erro** — qualquer exceção de negócio relevante (ex.: rate limit, validação falhada, posto não encontrado) deve gravar em `server_error_logs` com `functionName`, `errorMessage`, `errorCode`, `userId`/`deviceIdHash` e `context` (JSON), tal como hoje em `logServerError`.
11. **Hash de device id** — `deviceIdHash` em `server_error_logs` deve ser um hash (ex.: SHA-256) do `deviceId`, nunca o valor em claro.

---

## 9. Configuração e infraestrutura

- `application.yml` com perfis `dev`/`prod`; datasource Postgres via variáveis de ambiente (`DB_URL` no formato `jdbc:postgresql://...`, `DB_USER`, `DB_PASSWORD`).
- CORS configurado para o domínio do frontend (Vercel) + `localhost` em dev.
- `flyway.locations=classpath:db/migration`, `flyway.baseline-on-migrate=true` se for migrar uma BD já populada.
- Segredos JWT (`JWT_SECRET`, `JWT_ACCESS_EXPIRATION`, `JWT_REFRESH_EXPIRATION`) via variáveis de ambiente.
- Se for fazer deploy em Render (como noutros projetos do autor), seguir o mesmo padrão já resolvido: converter `postgresql://` → `jdbc:postgresql://` na URL de ligação, e usar o host remoto do Render Postgres (não `localhost`).

---

## 10. Testes

- `@SpringBootTest` + Testcontainers (`postgres:16`) para testes de integração de cada módulo.
- Testes unitários de `ReportService` cobrindo: rate limit atingido, validação de preço/fila inválidos, auto-aprovação ao chegar a 3 confirmações, reporte oficial sem ser gestor (403).
- Testes de `StationService` cobrindo: bounding box inválido, visibilidade de posto `PENDING` para não-submissor (404/403), rate limit de submissão.
- Testes de `AuthService`: registo duplicado (email já existe), login com password errada, rotação de refresh token.
- Testes de `MonitoringController`: acesso negado para não-admin (403).

---

## 11. Plano de execução (ordem sugerida para o Codex)

1. **Setup**: projeto Spring Boot (Java 21), dependências (Web, Security, Data JPA, Validation, Flyway, springdoc, Bucket4j, Testcontainers), `application.yml`, conexão Postgres.
2. **Migrations V1–V3** (schema completo descrito na secção 4).
3. **Entidades JPA + Repositórios** (secção 5), incluindo a query nativa de `station_status_latest`.
4. **Módulo `auth`**: registo, login, JWT, refresh tokens, `SecurityConfig`, `JwtAuthenticationFilter`.
5. **Módulo `user`**: perfil, roles, `GET/PATCH /api/users/me`.
6. **Módulo `station`**: listagem, detalhe, submissão (com validação Angola + rate limit), "meus postos".
7. **Módulo `report`**: reporte comunitário (rate limit + auto-aprovação) e oficial (gate por `station_managers`).
8. **Módulo `alert`**: alertas de proximidade (upsert/delete, listagem com join).
9. **Módulo `manager`**: postos geridos, `am-i-manager`, pedidos de acesso.
10. **Módulo `admin`**: aprovação de postos e pedidos de gestor, gestão de roles (com bloqueio de auto-edição).
11. **Módulo `monitoring`**: `server_error_logs` + endpoint de dashboard admin com agregações (última hora/24h, alertas por função, top devices).
12. **`ratelimit`**: serviço genérico baseado em `device_rate_limits` (ou Bucket4j), usado pelos módulos `station` e `report`.
13. **Documentação OpenAPI** (springdoc) e testes de integração (secção 10).
14. **(Fase seguinte, fora deste documento)**: adaptar o frontend — substituir `src/integrations/supabase/*` e `src/lib/*.functions.ts` por chamadas ao novo backend REST via `fetch`/cliente HTTP, mantendo os mesmos schemas Zod em `src/lib/schemas.ts` como contrato de validação partilhado.

---

## 12. Notas finais / decisões a confirmar com o Helderio

- **Pontos/gamificação**: implementar lógica de atribuição de pontos agora ou deixar `points` apenas como campo persistido para uso futuro?
- **`station_status_latest`**: manter como `VIEW` SQL (mais simples de espelhar o atual) ou como query nativa no repositório (mais "Spring idiomático")?
- **Rate limiting**: tabela própria (`device_rate_limits`) vs. Bucket4j com backend Redis — depende se já há Redis disponível na infraestrutura de deploy.
- **Verificação de email**: o Supabase Auth tratava disto automaticamente; com auth própria é preciso decidir se entra já nesta fase (envio de email, token de verificação) ou fica para depois.