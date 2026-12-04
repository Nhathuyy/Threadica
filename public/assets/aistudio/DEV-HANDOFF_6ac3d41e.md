# Threadica Developer Handoff

## Demo boundary

The AI Studio demo is a front-end application with deterministic mock data. It must exercise real UI contracts—loading, pagination, filters, mutations, role gates and failures—through a mock adapter. It must not call Threadica production, marketplaces or Inkica.

## Recommended demo modules

```text
src/
  app/                 routes, responsive shell, providers
  features/
    onboarding/
    discovery/
    search/
    research/
    details/
    saved/
    workspace/
    alerts/
    inkica/
    admin/
  components/          shared presentation components
  contracts/           domain DTOs, filters, events, errors
  services/
    repositories.ts    interfaces consumed by features
    mock/              deterministic fixtures and adapters
  i18n/                vi/en strings and formatters
  demo/                role/state/network simulator
```

Feature folders own their UI and state orchestration. Shared `components/` contains only primitives used by more than one feature. No page imports a raw fixture directly.

## Core DTO shape

```ts
type SourceClass = 'published' | 'observed' | 'estimated' | 'derived';
type DataState = 'available' | 'missing' | 'insufficient_history' | 'stale';

interface MetricValue {
  key: string;
  label: string;
  value: number | string | null;
  unit?: 'count' | 'percent' | 'money' | 'rank' | 'days';
  currency?: string;
  sourceClass: SourceClass;
  state: DataState;
  asOf: string;
  definitionId: string;
}

interface DiscoveryCard {
  id: string;
  entityType: 'product' | 'niche' | 'trend' | 'news' | 'shop' | 'season';
  entityId: string;
  title: string;
  subtitle?: string;
  marketplace?: 'etsy' | 'tiktok' | 'ebay' | 'amazon';
  market: string;
  media: Array<{ id: string; url: string; alt: string }>;
  labels: Array<{ key: string; text: string; tone: 'opportunity'|'momentum'|'risk'|'neutral' }>;
  metrics: MetricValue[];
  reasonCodes: string[];
  freshness: { asOf: string; state: 'fresh'|'stale'|'partial' };
  saved: boolean;
  followed: boolean;
}
```

## Repository contracts

```ts
interface DiscoveryRepository {
  getFeed(input: DiscoveryQuery): Promise<CursorPage<DiscoveryCard>>;
  act(input: DiscoveryAction): Promise<ActionReceipt>;
}

interface ResearchRepository {
  search(input: ResearchQuery): Promise<CursorPage<SearchResult>>;
  getDetail(ref: EntityRef): Promise<EntityDetail>;
  getCompare(refs: EntityRef[]): Promise<Comparison>;
}

interface WorkspaceRepository {
  listCollections(workspaceId: string): Promise<Collection[]>;
  saveItem(command: SaveItemCommand): Promise<SavedItem>;
  updateResearchItem(command: UpdateResearchItemCommand): Promise<ResearchItem>;
}

interface InkicaHandoffRepository {
  preview(input: HandoffDraft): Promise<HandoffPreview>;
  send(input: SendHandoffCommand): Promise<HandoffReceipt>;
}
```

All demo methods simulate 250-700ms latency. A demo panel can force `success`, `empty`, `partial`, `restricted`, `offline`, or `error`. Mutations update an in-memory store and can be reset.

## Part A — UI Demo

The preceding boundary, module, DTO and repository sections define the UI demo.

### Definition of done for demo code

- Type-check and build pass with no network dependency.
- All required routes work at mobile and desktop breakpoints.
- Keyboard and visible gesture alternatives work.
- Demo role/state toggles visibly affect the same contracts used by screens.
- No credentials, production URLs, analytics keys or copyrighted marketplace assets are bundled.
- Mock records include missing, stale and insufficient-history examples.
- A developer can replace mock repositories with HTTP adapters without rewriting feature components.

## Part B — Production Transition

### Production data layout

Use typed relational columns for fields involved in authorization, joins, filters, sorting, grouping or uniqueness. Use JSONB for source-specific payload fragments that are displayed or reprocessed but not central to hot queries. Store raw payload/media in object storage.

High-growth tables:

- `listing_snapshot`: partition by `captured_at`, optionally subpartition after measurement; index `(listing_id, captured_at desc)`.
- `rank_snapshot`: partition by time; index category/entity/time.
- `user_action`: partition by time; index user/workspace/session/entity/action.
- `feed_impression`: append-only analytics with retention policy.
- `product_embedding`: separate by model/version/modality; HNSW index per active model and distance.

Do not store a whole marketplace record only as JSONB. Do not create separate databases per country. Do not embed changing numeric metrics into semantic vectors; keep them as reranking/filter features.

### Hybrid query sequence

1. Authorize user/workspace and resolve entitlement.
2. Normalize query language/marketplace/market.
3. Apply hard eligibility and structured predicates.
4. Generate lexical and semantic/visual candidate sets.
5. Join current metric/label/freshness features.
6. Rerank using explicit weights/version and diversity rules.
7. Remove seen/skipped/duplicate candidates according to policy.
8. Return cursor, reason codes and freshness.

### API resource sketch

```text
GET    /api/v1/discovery/feed
POST   /api/v1/discovery/actions
GET    /api/v1/search
GET    /api/v1/entities/{type}/{id}
POST   /api/v1/compare
GET    /api/v1/saved
POST   /api/v1/saved
PATCH  /api/v1/research-items/{id}
GET    /api/v1/workspaces/{id}/collections
POST   /api/v1/workspaces/{id}/members
GET    /api/v1/follows
POST   /api/v1/alert-rules
POST   /api/v1/inkica/handoffs/preview
POST   /api/v1/inkica/handoffs
GET    /api/v1/admin/runs
GET    /api/v1/admin/data-health
```

