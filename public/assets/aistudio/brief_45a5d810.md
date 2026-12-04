---
title: Threadica Product Brief
status: draft
created: 2026-12-02
updated: 2026-12-02
sources:
  - ../../threadica-current-system-2026-11-25/current-system-audit.html
  - ../../threadica-current-system-2026-11-25/requirements-discovery-checklist.md
  - C:/Users/Vonha/Videos/threadica-data.pdf
---

# Product Brief: Threadica Discovery & Research Platform

## Executive Summary

Threadica helps new and experienced POD sellers discover promising designs, trends, news, niches, products, shops, and keywords across Etsy, TikTok Shop, eBay, Amazon, Google, and X. The product already collects substantial marketplace data, stores historical snapshots, derives growth and opportunity signals, and exposes research tools. The next product step is to turn those capabilities into a coherent daily workflow that is easy on mobile and powerful on desktop.

The unified experience combines Today, Reels, and matching into **Discovery**. A seller can scan evidence-backed cards, save useful ideas, suppress irrelevant ones, open detailed research, collaborate in a workspace, and carry an actionable research package into Inkica. Desktop provides dense search, filters, comparisons, and history; mobile web provides a focused discovery loop.

The near-term business objective is to generate qualified traffic and project intent for Inkica. Paid Threadica plans remain a later monetization path once usage and recurring value are proven.

## Problem

POD sellers must connect fragmented signals: marketplace performance, trend velocity, seasonality, competition, design fit, seller quality, and trademark risk. Existing Threadica data is useful but distributed across marketplace-specific tables and operational modules. New sellers can be overwhelmed; experienced sellers lose time moving between sources and manually organizing evidence.

The current product also contains overlapping entry points—Today and Reels—while the proposed matching experience adds a third discovery concept. Without one behavioral contract, Save, Skip, vote, preference, follow, and alert actions risk becoming inconsistent.

## Solution

Threadica becomes one connected loop:

1. Discover daily opportunities through a personalized, evidence-backed feed.
2. Move from a card into marketplace, niche, shop, trend, and historical research.
3. Save and organize findings in a shared workspace.
4. Follow entities and receive useful changes or alerts.
5. Transfer selected research context to Inkica for the next commercial action.

Search combines structured filters, lexical search, and semantic or visual similarity. Vector search supports discovery; it does not replace marketplace metrics, business rules, or relational data.

## Users

- **New POD seller:** needs guided discovery, clear explanations, safe defaults, and a short path from idea to action.
- **Experienced POD seller:** needs dense filters, history, comparison, fast search, export, and repeatable research workflows.
- **Workspace collaborator:** reviews collections, adds notes, follows entities, and shares decisions.
- **Admin/operator:** manages sources, keywords, collector runs, users, usage, scoring visibility, and data quality.

## Product Principles

- Evidence before hype: each recommendation states why it appears and how fresh the data is.
- Missing is not zero: absent and insufficient data are visible states.
- Marketplace-aware: metrics are not treated as directly equivalent across platforms.
- Progressive depth: mobile starts simple; desktop reveals more power without putting every control on screen.
- One action vocabulary: Save, Skip, Not relevant, Follow, Compare, and Send to Inkica mean the same everywhere.
- Human-verifiable risk: trademark signals are warnings, not legal conclusions.

## Scope for the UI Demo and First Product Contract

### Included

- Responsive shell for mobile and desktop.
- Unified Discovery feed with swipe and button alternatives.
- Global search and marketplace research surfaces.
- Product, niche, trend, and shop detail patterns.
- Saved collections, notes, workspace membership, and activity.
- Follow and alert configuration.
- Trial, Paid, and Admin visibility states.
- Inkica handoff preview with a structured context summary.
- Admin operation screens represented at workflow level.

### Excluded from the UI Demo

- Live crawlers, marketplace APIs, billing, Telegram delivery, legal verification, and real Inkica order creation.
- Production authentication, production embeddings, and real-time collaboration.
- Final score formulas and commercial quota values.

## Success Signals

- Sellers reach a useful product, niche, shop, or trend from Discovery or Search.
- Discovery cards lead to detail views, saves, follows, comparisons, or Inkica handoffs.
- Saved research retains source, evidence, notes, and workspace context.
- Mobile users can complete the daily loop without opening desktop.
- Experienced users can reproduce research with filters and saved views.
- Inkica receives qualified context rather than an unstructured outbound click.

Counter-metrics: repetitive feed rate, irrelevant-card feedback, insufficient-data impressions, abandoned searches, alert opt-out, and handoffs without enough evidence.

## Assumptions and Open Decisions

- [ASSUMPTION] Discovery Skip suppresses an item for 30 days; “Not relevant” is the explicit learning signal.
- [ASSUMPTION] Workspace roles are Owner, Manager, Researcher, and Viewer.
- [ASSUMPTION] The initial Inkica handoff sends a structured context package and opens Inkica; shared identity and project creation are deferred.
- [TBD] Final visual brand direction after the user supplies mobile references.
- [TBD] Subscription prices, quotas, and feature gates.
- [TBD] Production ranking formula, multilingual embedding model, and Inkica integration contract.

## Vision

Threadica becomes the seller’s daily POD intelligence workspace: discover what matters, understand why, collaborate on decisions, and turn research into execution through Inkica. International expansion is expressed through market, language, currency, and timezone dimensions rather than separate products per country.
