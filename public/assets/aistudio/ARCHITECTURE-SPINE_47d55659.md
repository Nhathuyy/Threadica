---
name: Threadica Platform
type: architecture-spine
purpose: build-substrate
altitude: initiative
paradigm: modular-monolith-with-ports-and-adapters
scope: Responsive discovery, research, workspace, search, ingestion and Inkica handoff
status: draft
created: 2026-12-02
updated: 2026-12-02
binds:
  - FR-001..FR-069
sources:
  - ../../prds/prd-dev_threadica-2026-12-02/prd.md
  - ../../ba/ba-threadica-2026-12-02/BA-SPEC.md
companions:
  - ./DEV-HANDOFF.md
---

# Architecture Spine — Threadica Platform

## Design Paradigm

Start as a **modular monolith with ports and adapters**, plus independently scalable ingestion/processing workers. Product modules own behavior and write paths. UI, crawlers, search indexes, object storage, cache and Inkica are adapters behind typed ports. Split a module into a service only when measured scaling or ownership requires it.

```mermaid
flowchart LR
  UI[Web UI / Extension] --> API[Application API]
  API --> ID[Identity & Entitlement]
  API --> DISC[Discovery]
  API --> RES[Research & Search]
  API --> WORK[Saved & Workspace]
  API --> HAND[Inkica Handoff]
  DISC --> PORTS[Domain Ports]
  RES --> PORTS
  WORK --> PORTS
  HAND --> PORTS
  PORTS --> PG[(PostgreSQL)]
  PORTS --> SEARCH[Search Adapter]
  PORTS --> OBJ[Object Storage]
  PORTS --> CACHE[Cache / Job Adapter]
  COL[Collectors] --> PIPE[Normalize / Deduplicate / Derive]
  PIPE --> PG
  PIPE --> SEARCH
  PIPE --> OBJ
```

## Invariants & Rules

### AD-1 — PostgreSQL is the system of record

- **Binds:** all product and ingestion modules
- **Prevents:** vector/search indexes becoming an unauditable primary database
- **Rule:** canonical entities, source identities, snapshots, user/workspace state, lineage and mutations persist in PostgreSQL. Search indexes, vector indexes, caches, and object storage hold derived or raw representations referenced by stable IDs.

### AD-2 — Raw capture is immutable; normalized state is replayable

- **Binds:** collectors, processing, data health
- **Prevents:** inability to reproduce a metric or repair parser changes
- **Rule:** every crawl/API payload receives `source`, `source_record_id`, `captured_at`, `ingestion_run_id`, checksum and object-store reference. Normalization and derivation are versioned and idempotent.

### AD-3 — Snapshots are append-only facts

- **Binds:** marketplace metrics, history, scoring
- **Prevents:** retroactive mutation of historical evidence and false zeroes
- **Rule:** observations append with source time and ingestion time. Corrections append a superseding record/reference; null remains distinct from zero.

### AD-4 — Structured filters precede semantic ranking

- **Binds:** search, similar items, discovery candidate generation
- **Prevents:** vector similarity bypassing market, entitlement, safety or business filters
- **Rule:** apply authorization, market, entity type, marketplace and required structured predicates before final ranking. Semantic/visual similarity is one candidate signal; final output is reranked with lexical, business, freshness and safety signals.

### AD-5 — One canonical entity, many source listings

- **Binds:** products, listings, deduplication, Saved and analytics
- **Prevents:** loss of marketplace identity or duplicate product experiences
- **Rule:** canonical products may link to multiple immutable source listing IDs. Deduplication stores confidence and method; uncertain matches remain separate.

### AD-6 — Domain modules own mutation

- **Binds:** Saved, Workspace, Follow, Entitlement, Discovery, Handoff
- **Prevents:** two modules updating the same shared table with incompatible rules
- **Rule:** only the owning module writes its aggregate. Other modules call an application command or consume a versioned event/outbox record.

### AD-7 — Workspace is the tenant boundary

- **Binds:** shared collections, notes, members, alerts, handoffs and usage
- **Prevents:** cross-workspace data exposure
- **Rule:** shared records carry `workspace_id`; server-side authorization is mandatory for every read/mutation. Personal preferences/actions remain `user_id` scoped. Search indexes carry tenant metadata but never replace authorization.

### AD-8 — Entitlements are policy, not presentation

- **Binds:** Trial/Paid/Admin and quota
- **Prevents:** page-specific access rules drifting across mobile/desktop/admin
- **Rule:** a central entitlement port returns capability and quota policy; UI renders it and application commands enforce it again.

### AD-9 — User actions are idempotent typed events

- **Binds:** Save, Skip, feedback, Follow, alerts, handoff and analytics
- **Prevents:** double actions, ambiguous negative feedback and inconsistent retries
- **Rule:** every mutation accepts `client_action_id`; action types are distinct; transactional state and outbox event commit together.

### AD-10 — Metrics, labels and scores carry lineage

- **Binds:** research, discovery, exports and alerts
- **Prevents:** unexplained or irreproducible recommendations
- **Rule:** each derived value stores definition/version, inputs or input snapshot reference, computed time and source class. API responses include reason codes and freshness.

### AD-11 — Mock and production adapters implement the same contracts

- **Binds:** AI Studio demo and production UI
- **Prevents:** throwaway demo pages whose behavior cannot connect to real APIs
- **Rule:** UI depends on typed repository/service interfaces. Demo uses deterministic local adapters with simulated latency/errors; production swaps adapters without page-level branching.

### AD-12 — Inkica integration is replaceable

- **Binds:** handoff UI, workspace and identity
- **Prevents:** coupling Threadica domain state to an undecided SSO/order transport
- **Rule:** `InkicaHandoffPort` accepts a versioned context payload and returns a receipt/status. Deep link, API project creation or shared identity remain adapter choices.

## Consistency Conventions

| Concern | Convention |
|---|---|
| IDs | UUIDv7 for internal records; source IDs preserved as strings under `(source, source_id)` unique keys |
| Time | UTC ISO-8601 in API/storage; source timezone retained; UI localizes explicitly |
| Money | Integer minor units + ISO currency; never floating point |
| Markets | ISO country/region code, locale and currency are separate fields |
| API | `/api/v1`; JSON; cursor pagination; typed error envelope `{code,message,field?,retryable,trace_id}` |
| Mutations | Command endpoint + `Idempotency-Key`/`client_action_id`; optimistic UI only for reversible actions |
| Events | Past-tense names, versioned payloads, transactional outbox |
| Nulls | Null means unavailable/unknown; zero is a measured value |
| Logging | Structured; trace ID, actor/workspace, operation and safe entity IDs; no credentials/raw private payloads |
| Config | Environment-injected secrets; feature flags/entitlements server-owned |

## Stack Seed

Verified against primary sources on 02/12/2026. Patch upgrades remain engineering-owned.

| Name | Seed version |
|---|---|
| Next.js | 16.4 |
| React | 19.3 |
| Tailwind CSS | 4.3 |
| PostgreSQL | 18.7 |
| pgvector | 0.8.7 |

Component primitives are shadcn-compatible but copied/owned in the codebase; no shadcn runtime version is an architectural invariant.

Version sources: [Next.js releases](https://nextjs.org/blog), [React versions](https://react.dev/versions), [Tailwind CSS releases](https://tailwindcss.com/blog), [PostgreSQL version policy](https://www.postgresql.org/support/versioning/), and [pgvector releases/documentation](https://github.com/pgvector/pgvector). PostgreSQL 18.7 is the conservative seed while PostgreSQL 19 is newly released; engineering should re-evaluate before production bootstrap.

## Structural Seed

```text
apps/
  web/                  # responsive seller/admin UI
  workers/              # collector and processing entry points
packages/
  contracts/            # request/response/event schemas
  ui/                   # design tokens and reusable primitives
  domain/               # entities, value objects, policies
  application/          # commands, queries, ports
  adapters/             # postgres, search, object store, Inkica, mock
  observability/        # logging, tracing, metrics
```

```mermaid
flowchart TB
  Raw[(Raw payload/media)] --> Norm[Normalize]
  Norm --> Canon[Canonical match + source identity]
  Canon --> Snap[(Append-only snapshots)]
  Snap --> Derive[Metrics / scores / labels]
  Canon --> Embed[Text / image embeddings]
  Derive --> Index[Hybrid search index]
  Embed --> Index
  Index --> Query[Search / Discovery queries]
  Query --> API[Typed API]
```

```mermaid
erDiagram
  WORKSPACE ||--o{ WORKSPACE_MEMBER : has
  USER ||--o{ WORKSPACE_MEMBER : joins
  PRODUCT ||--o{ LISTING : represented_by
  SHOP ||--o{ LISTING : publishes
  LISTING ||--o{ LISTING_SNAPSHOT : observed_as
  PRODUCT ||--o{ PRODUCT_EMBEDDING : described_by
  USER ||--o{ USER_ACTION : performs
  WORKSPACE ||--o{ COLLECTION : owns
  COLLECTION ||--o{ COLLECTION_ITEM : contains
  SAVED_ITEM ||--o{ COLLECTION_ITEM : referenced_by
  PRODUCT ||--o{ SAVED_ITEM : may_reference
  SHOP ||--o{ FOLLOW : may_reference
  WORKSPACE ||--o{ HANDOFF : produces
```

## Capability → Architecture Map

| Area | Owning module | Primary persistence/index |
|---|---|---|
| Identity, role, plan, quota | Identity & Entitlement | PostgreSQL + cache counters |
| Discovery | Discovery | PostgreSQL actions + hybrid query adapter |
| Marketplace research | Catalog & Research | PostgreSQL snapshots + search index |
| Trends/news/seasons | Signals | PostgreSQL + raw object store + search index |
| Saved/collections/workspace | Workspace Research | PostgreSQL |
| Follow/alerts | Alerts | PostgreSQL + durable jobs |
| Inkica handoff | Integrations | PostgreSQL receipt + Inkica adapter |
| Collectors/data health | Ingestion | Object store + PostgreSQL run/lineage |

## Deferred

- Production cloud/vendor, deployment topology and regions: decide with budget, existing operations and data residency.
- Redis/job technology: choose when concurrency and scheduling requirements are measured.
- OpenSearch/ClickHouse: add only after PostgreSQL query/analytics benchmarks fail agreed SLOs.
- Embedding providers/models and image retention: require multilingual quality, cost, privacy and rights evaluation.
- Inkica SSO/API/deep-link transport: requires an Inkica capability contract.
- Final API schemas and database migrations: derive from approved PRD/UX and production source audit.

