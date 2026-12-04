---
name: Threadica Signal
description: Responsive POD intelligence interface; visual direction is proposed pending owner references.
status: draft
created: 2026-12-02
updated: 2026-12-02
colors:
  background: '#F7F8FA'
  surface: '#FFFFFF'
  surface-subtle: '#F0F2F5'
  ink: '#172033'
  ink-muted: '#667085'
  border: '#DDE2EA'
  primary: '#3157D5'
  primary-foreground: '#FFFFFF'
  opportunity: '#0F9D76'
  opportunity-subtle: '#E7F7F1'
  momentum: '#D97706'
  momentum-subtle: '#FFF4E5'
  risk: '#C83B4D'
  risk-subtle: '#FDECEF'
  info: '#2563EB'
  focus: '#6D5CE7'
typography:
  display:
    fontFamily: 'Inter, system-ui, sans-serif'
    fontSize: 32px
    fontWeight: '700'
    lineHeight: '1.2'
    letterSpacing: -0.02em
  heading:
    fontFamily: 'Inter, system-ui, sans-serif'
    fontSize: 22px
    fontWeight: '650'
    lineHeight: '1.3'
  body:
    fontFamily: 'Inter, system-ui, sans-serif'
    fontSize: 15px
    fontWeight: '400'
    lineHeight: '1.55'
  label:
    fontFamily: 'Inter, system-ui, sans-serif'
    fontSize: 13px
    fontWeight: '600'
    lineHeight: '1.35'
  metric:
    fontFamily: 'Inter, system-ui, sans-serif'
    fontSize: 20px
    fontWeight: '700'
    lineHeight: '1.2'
rounded:
  sm: 6px
  md: 10px
  lg: 16px
  xl: 24px
  full: 9999px
spacing:
  '1': 4px
  '2': 8px
  '3': 12px
  '4': 16px
  '5': 20px
  '6': 24px
  '8': 32px
  '10': 40px
  mobile-margin: 16px
  desktop-gutter: 24px
components:
  primary-button:
    background: '{colors.primary}'
    foreground: '{colors.primary-foreground}'
    radius: '{rounded.md}'
    min-height: 44px
  discovery-card:
    background: '{colors.surface}'
    foreground: '{colors.ink}'
    radius: '{rounded.xl}'
    border: '{colors.border}'
  metric-chip:
    background: '{colors.surface-subtle}'
    foreground: '{colors.ink}'
    radius: '{rounded.full}'
  opportunity-badge:
    background: '{colors.opportunity-subtle}'
    foreground: '{colors.opportunity}'
    radius: '{rounded.full}'
  risk-badge:
    background: '{colors.risk-subtle}'
    foreground: '{colors.risk}'
    radius: '{rounded.full}'
  filter-drawer:
    background: '{colors.surface}'
    radius: '{rounded.lg}'
---

# Threadica Signal — Visual Design Contract

## Brand & Style

[ASSUMPTION] Until mobile references and final brand assets arrive, the demo uses **clear intelligence**: calm neutral surfaces, high-quality marketplace imagery, concise evidence, and a single blue action color. It should feel like a capable research tool that happens to be pleasant to browse, not a game or a social network clone.

The Tinder reference applies to interaction economy—one decision at a time—not to dating-app decoration. Cards are immersive on mobile; desktop becomes a structured research workspace. Data density increases with viewport and intent.

## Colors

- `{colors.primary}` drives navigation selection, primary actions, links and focus-related emphasis.
- `{colors.opportunity}` means positive opportunity evidence. It never guarantees success.
- `{colors.momentum}` means movement, freshness or an emerging signal.
- `{colors.risk}` is reserved for caution, destructive actions and risk signals. Trademark warnings use text and source context in addition to color.
- Neutral surfaces carry most of the interface. Avoid large saturated panels behind tables or charts.

All status colors require text/icon labels and WCAG AA contrast. Do not encode marketplace identity only with color; use name and icon.

## Typography

Inter, with the system sans-serif stack as fallback, is proposed for the demo because it remains legible in Vietnamese and dense numeric layouts. Metrics use tabular numerals where available. Titles use sentence case. Avoid all-caps except compact marketplace abbreviations where required by the source brand.

## Layout & Spacing

- Mobile: single primary column, 16px margins, bottom navigation, controls reachable near the bottom, full-height Discovery card.
- Tablet: single/two-column transition; filters in a sheet.
- Desktop: persistent sidebar, content canvas and optional context panel. Research tables may be wide; Discovery remains visually bounded rather than stretched edge-to-edge.
- 4px base rhythm. Related evidence clusters use 8-12px; major sections use 24-40px.

## Elevation & Depth

Use borders and tonal layering before shadows. Discovery card may use one soft shadow to separate it from the background. Drawers/dialogs use backdrop and modest elevation. Tables and metric panels remain flat.

## Shapes

Discovery media and hero cards use `{rounded.xl}`. Standard cards/dialogs use `{rounded.lg}`. Inputs and buttons use `{rounded.md}`. Pills are reserved for filters, labels and compact states.

## Components

- **Discovery card:** image 55-65% of mobile viewport; entity and source overlay; evidence rail below; Save/Skip visible below card; secondary menu for Not relevant, Follow and Share.
- **Evidence chip:** label + formatted value + optional direction; never value alone. Tooltip explains definition and source class.
- **Opportunity/risk badge:** short text plus icon; tapping opens the evidence explanation.
- **Search bar:** large entry state; collapses to sticky compact control after results load.
- **Filter chip:** selected value visible; clear affordance; count only when meaningful.
- **Research table:** sticky header, configurable columns, explicit null state `—`, selection and compare controls.
- **Detail panel:** desktop side panel for quick review; full route for deep history. Mobile always uses a full-screen route/sheet.
- **Inkica CTA:** primary only after minimum context is present; otherwise an explanatory disabled state.

## Do's and Don'ts

| Do | Don't |
|---|---|
| Put one main decision on a mobile screen | Place a full desktop filter dashboard above every mobile result |
| State why an item is recommended | Show an unexplained AI score |
| Use native marketplace metrics and limitations | Present all platforms as exact comparable sales |
| Pair status color with text and source | Use green/red as the entire explanation |
| Keep research dense but grouped | Turn every metric into a separate card |
| Use realistic Vietnamese and English sample content | Use lorem ipsum or unexplained placeholder numbers |
| Preserve user position and filter state | Reset the feed/list after opening detail |

