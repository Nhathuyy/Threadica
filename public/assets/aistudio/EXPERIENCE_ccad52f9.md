---
name: Threadica Responsive Experience
status: draft
created: 2026-12-02
updated: 2026-12-02
sources:
  - ../../prds/prd-dev_threadica-2026-12-02/prd.md
  - ../../ba/ba-threadica-2026-12-02/BA-SPEC.md
visual-identity: ./DESIGN.md
---

# Threadica — Experience Contract

## Foundation

Responsive web with two intentional modes:

- **Mobile discovery mode:** fast, image-led, one decision at a time.
- **Desktop research mode:** information-dense, filterable, comparable and repeatable.

The same entities and actions appear on both modes. Mobile is not a reduced unrelated product. Visual tokens come from `DESIGN.md`; shadcn-compatible primitives are proposed for implementation.

## Information Architecture

### Seller navigation

| Surface | Mobile entry | Desktop entry | Purpose |
|---|---|---|---|
| Discovery | Default tab | Sidebar | Unified Today/Reels/Matching feed |
| Research | Bottom tab | Sidebar | Search and marketplace exploration |
| Trends | Research subtab/shortcut | Sidebar | Trends, news and seasons |
| Saved | Bottom tab | Sidebar | Saved items, collections and views |
| Alerts | Profile/shortcut | Sidebar | Followed entities and delivery rules |
| Workspace | Profile switcher | Sidebar switcher | Members, activity and shared research |
| Account | Profile | Avatar menu | Preferences, plan, quota and integration |

### Research routes

`/research` → marketplace tabs → list/grid → quick detail → full detail. Etsy additionally exposes Shops and Tags/Niches. Trends exposes Google, X, News and Seasons. Profit remains a utility route accessible from Research.

### Admin navigation

Admin group is visually separated: Runs, Keywords by source, Users, Usage and Data Health. Seller navigation remains available to Admin for verification.

## Voice and Tone

Threadica speaks like a careful research partner: direct, evidence-aware and concise.

| Do | Don't |
|---|---|
| “Đang lên vì người mua 7 ngày tăng; dữ liệu tới 26/11.” | “Sản phẩm chắc chắn thắng.” |
| “Chưa đủ 2 lần chụp để tính tăng trưởng.” | “0% tăng trưởng.” |
| “Có tín hiệu nhãn hiệu — hãy tự kiểm tra trước khi sử dụng.” | “Vi phạm bản quyền.” |
| “Đã lưu vào Nghiên cứu mùa lễ.” | “Success!” |
| “12 kết quả sau bộ lọc.” | “We found amazing opportunities for you!” |

UI supports Vietnamese and English. Marketplace-native names remain unchanged when translation would alter meaning.

## Responsive & Platform

| Width | Navigation | Discovery | Research |
|---|---|---|---|
| `<768px` | Bottom bar + profile sheet | Single full-height card; swipe/buttons | Stacked cards; filters in full-height sheet |
| `768-1199px` | Compact rail/sheet | Bounded card + context | A responsive transition from one column to two; filter sheet |
| `≥1200px` | Persistent sidebar | Card deck + evidence/context panel | Persistent filter column + table/grid + quick-detail panel |

Mobile browser safe-area insets are honored. Swipe gestures have buttons and keyboard equivalents. Browser Back returns to preserved feed/list state.

## Component Patterns

| Pattern | Behavior |
|---|---|
| Discovery card | Drag threshold previews Save/Skip direction; commit only after threshold/release. Buttons perform identical actions. |
| Action receipt | Optimistic state plus short Undo bar for reversible actions; retry retains intent on failure. |
| Evidence drawer | Explains reason codes, metric class, source and freshness without leaving current context. |
| Filter sheet | Apply is explicit on mobile; desktop updates with a short debounce. Reset shows affected result count before commit where available. |
| Active-filter bar | Shows removable chips, result count, Save view and Clear all. |
| Quick detail | Desktop side panel; closes without losing selection/scroll. “Full details” opens route. |
| Compare tray | Appears after first selection; supports only compatible entity type/marketplace comparisons. |
| Collection picker | Personal and workspace sections; quick create; remembers last valid target. |
| Workspace switcher | Changing workspace updates shared state but not personal preferences. Unsaved mutations must resolve first. |
| Role simulator | Demo-only control switches Trial/Paid/Admin and labels itself “Demo role”. |

## State Patterns

| State | Required treatment |
|---|---|
| Initial loading | Skeleton matches final layout; do not mix fake values with loading state |
| Background refresh | Keep content; small freshness indicator |
| Partial source failure | Show usable results and identify unavailable source/fields |
| Missing value | `—` plus tooltip “Chưa có dữ liệu”; never zero |
| Insufficient history | Replace trend with explanation and required snapshots |
| Empty feed | Preference controls, Trends, Saved and Research routes |
| Empty search | Query/filter summary, remove-filter suggestions, no invented results |
| Restricted | Locked action with plan/role reason; preserve query/selection |
| Offline | Keep cached content; queue safe personal actions; shared mutations require reconnect `[PROPOSED]` |
| Mutation error | Inline/receipt error with Retry; preserve note/query/action intent |
| Stale | As-of timestamp and caution; do not silently remove |

## Interaction Primitives

- Tap/click opens; checkboxes select for compare; visible icons carry accessible labels.
- Swipe right = Save; swipe left = Skip only within Discovery card stack.
- Horizontal page navigation must not compete with card swipe gestures.
- `/` focuses search on desktop; `Esc` closes topmost panel; `Enter` applies focused command; arrow keys navigate table/result list when focus is inside it.
- Long press is not a required primary action.
- Infinite feed is allowed only for Discovery with cursor pagination; research lists use pagination or explicit Load more.
- Modal stacks never exceed one dialog plus one lightweight popover.

## Accessibility Floor

- WCAG 2.2 AA, semantic headings, landmarks, visible focus and logical tab order.
- Touch targets at least 44×44 CSS px; adjacent destructive/positive actions separated.
- Swipe alternatives are always visible; motion follows `prefers-reduced-motion`.
- Charts provide table/summary equivalents; direction is not indicated by color alone.
- Screen readers announce card position, entity, reason, freshness and action outcome.
- Vietnamese diacritics, 200% text zoom and narrow mobile layouts cannot clip primary actions.

## Key Flows

### Flow 1 — Lan’s mobile daily discovery

1. Lan opens Threadica and lands on Discovery.
2. Header shows market, workspace and a compact preference shortcut.
3. She reads a niche card: image, “Đang lên”, reason, two metrics and freshness.
4. She opens evidence, then closes it without losing position.
5. She swipes right; Undo appears.
6. Collection picker offers personal and workspace collections.
7. She adds a note and opens the Inkica preview.
8. **Climax:** one screen summarizes the idea, evidence, risk and intended product before handoff.

### Flow 2 — Minh’s desktop research

1. Minh opens Research and types `flight attendant`.
2. Exact query remains visible; Etsy tab is active.
3. He selects 7 days, minimum buyer activity, Rising/Winning and excludes risk signals.
4. Results update; active chips show the filter contract.
5. He selects three rows and opens Compare.
6. Quick detail shows history without destroying comparison state.
7. He saves the view and shortlisted products into a shared collection.
8. **Climax:** returning to the saved view reproduces the same query, filters, sort and columns with new data clearly marked.

### Flow 3 — Bình’s workspace review

1. Bình switches workspace from the header.
2. Saved opens to the shared collection assigned to him.
3. He reviews evidence snapshots and notes, archives one item and shortlists two.
4. Activity records meaningful changes.
5. **Climax:** the collection is ready for Inkica with assignee, notes and decision trail.

### Flow 4 — Operator’s partial collector run

1. Admin opens Runs and filters to Etsy.
2. A run is marked Partial, not Failed.
3. Stage detail identifies rate/error counts and the last usable snapshot.
4. Data Health shows impacted fields/entities.
5. **Climax:** operator understands seller-visible impact without changing data from the demo.

## Inspiration and Anti-patterns

- Tinder contributes one-at-a-time mobile decision mechanics, not its visual identity or gamification.
- Modern research tools contribute saved views, persistent filters, compare trays and quick details.
- Avoid unexplained “AI picks”, feed streaks, confetti, auto-playing media, hidden swipe-only controls and dashboards made entirely of disconnected cards.

## Mock coverage for AI Studio

Required coded surfaces: Onboarding, Discovery mobile, Discovery desktop, Research desktop, mobile filter sheet, product detail, niche detail, Saved/collection, workspace members/activity, alerts, Inkica handoff, plans/quota, Admin Runs and Keyword management. Empty/error/restricted states must be switchable from a demo panel.

[TBD] Final brand assets and mobile UI references may replace the proposed visual tokens; this experience contract remains authoritative for behavior.
