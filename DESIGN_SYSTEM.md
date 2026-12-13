# DESIGN_SYSTEM.md — SKG Event Organisers

**Design reference:** Atlassian design system (extracted design tokens)  
**Adapted and documented by:** Shrikanth S Sanagoudar  
**Applies to:** `frontend/` — React + TypeScript + Tailwind CSS

This document defines the visual language of SKG Event Organisers: colour,
typography, spacing, radius, elevation, component specs, states, responsive
behaviour and accessibility rules. All tokens are implemented in
`frontend/tailwind.config.js` and `frontend/src/index.css`.

---

## 1. Design philosophy

The interface follows the reference's enterprise aesthetic:

- **High contrast, light-on-dark foundation.** A deep charcoal canvas (`#101214`)
  carries the product surfaces; white structural bars (navigation, footer) and
  white content cards create strong colour blocking.
- **Function over ornament.** Flat colour, hairline borders and negative space
  build hierarchy; shadows appear only on hover and overlays (layered-micro
  elevation).
- **Geometric and structured.** Compressed display typography for headings,
  relaxed text typography for content, generous whitespace.
- **Approachable professionalism.** Pill-shaped primary actions and rounded
  cards soften the strict grid.

## 2. Colour palette

### 2.1 Core tokens (from the design reference)

| Token | Hex | Usage |
|---|---|---|
| `canvas` | `#101214` | Page background (dark canvas) |
| `surface` | `#4C6B1F` | Accent/feature panels (olive colour blocking: auth panels, booking widget, card headers) |
| `surface-alt` | `#FFFFFF` | Navigation, footer, content cards, forms |
| `surface-raised` | `#5A7731` | Raised state of olive surfaces |
| `ink` | `#FFFFFF` | Headings and text on dark canvas |
| `bodytext` | `#8C8F97` | Body/secondary text on dark canvas |
| `muted` | `#505258` | Secondary text on white surfaces |
| `faint` | `#292A2E` | Primary text on white surfaces |
| `hairline` | `#DDDEE1` | Borders and dividers |
| `accent-1` / `brand` | `#1868DB` | Primary actions, links, active states |
| `accent-3` / `brand-dark` | `#1558BC` | Hover/pressed brand states |
| `accent-2` / `gold` | `#FFC716` | Decorative highlights (eyebrow labels, booking CTA) |
| `accent-4` / `plum` | `#803FA5` | Decorative only |
| `accent-5` / `ember` | `#C75300` | Decorative only |
| `primary` | `#F8F8F8` | Light neutral |
| `on-primary` | `#000000` | Text on light neutral |

### 2.2 Semantic colour ramp (project-defined extension)

> The reference does not define semantic state colours (see its “Known Gaps”).
> The following ramp is defined for this project and contrast-checked against
> their backgrounds. Semantic meaning is **never** taken from the decorative
> accent colours above.

| Role | Hex | Usage |
|---|---|---|
| `success` | `#22A06B` | Confirmations, UPCOMING status, positive metrics (with `#E3FCEF` / `#216E4E` tint pair) |
| `warning` | `#E2B203` | SOLD_OUT status, caution dialogs (with `#FFFAE6` / `#7F5F01` tint pair) |
| `error` | `#C9372C` | Validation errors, destructive actions, CANCELLED status (with `#FFEBE6` / `#AE2E24` tint pair) |
| `info` | `#1868DB` | Informational notices (with `#E9F2FF` / `#0C4A9E` tint pair) |
| focus ring | `#4688EC` | 2px keyboard focus outline |

## 3. Typography

Two-family hierarchy (with fallback stacks, since Charlie fonts are proprietary):

| Family | Stack | Usage |
|---|---|---|
| Display | `"Charlie Display", "Atlassian Sans Display", Inter, system-ui, sans-serif` | Headlines, numbers, wordmark |
| Text | `"Charlie Text", "Atlassian Sans", Inter, system-ui, sans-serif` | Body, UI labels, buttons |
| Mono | `"Atlassian Mono", SFMono-Regular, Menlo, monospace` | Event codes, booking references |

### Type scale (implemented roles)

| Role | Size / weight / line-height | Tracking | Notes |
|---|---|---|---|
| display-xl | 64px / 500 / 1.04 | −1.28px | Hero headline (desktop) |
| display-lg | 48px / 500 / 1.08 | −0.96px | Auth panel headline, page heroes |
| display-md | 40px / 500 / 1.2 | −0.4px | Page titles |
| heading-lg | 32px / 700 / 1.2 | 0 | Section stat numbers |
| heading-md | 24px / 700 / 1.25 | 0 | Card/section titles |
| heading-xs | 12px / 400–500 / 1.3 | 0.8px | Uppercase eyebrow labels |
| body-lg | 18–20px / 400 / 1.5 | 0 | Hero supporting copy |
| body-md | 14–16px / 400 / 1.5 | 0 | Default UI text |
| label-sm | 13–14px / 500 / 1.43 | 0 | Form labels |
| caption | 12px / 400 / 1.56 | 0 | Helper text |
| code-md | 12px / 500 / 1.2 | 1.28px | Uppercase mono codes |

Rules:
- Display headings compress letter-spacing (−0.4px to −1.28px by size); body text keeps 0px.
- Uppercase transform is limited to eyebrows, code references and small labels.
- Emphasis uses family + weight (Display bold) before size changes.

## 4. Spacing, radius, borders

**Spacing scale** (multiples of 4px; base unit 16px):  
`xxs 4 · xs 8 · sm 12 · md 16 · lg 24 · xl 32 · xxl 40 · xxxl 80`

**Radius scale** (only these values):
| Token | Value | Usage |
|---|---|---|
| none | 0px | Structural containers (navigation, footer) |
| `rounded-card` (xs) | 20px | Cards, inputs, dialogs, panels |
| full | 9999px | Buttons, chips, badges, pills |

**Borders:** thin `1px` hairline (`#DDDEE1`) by default; medium `2px` for focus
and outline buttons.

## 5. Elevation — layered-micro strategy

Three levels only; never invent more:

| Level | Treatment | Where |
|---|---|---|
| Flat | No shadow — colour blocking + hairline border | Default cards, panels, forms |
| Micro hover | `box-shadow: shadow-overlay` + `scale(1.02)` | Interactive cards (`.card-hover`) |
| Overlay | `shadow-overlay` (`rgba(9,30,66,.15) 0 8px 12px` + 1px rim) | Modals, toasts, dropdowns |

Shadow tokens:
- `shadow-micro`: `rgb(204,204,204) 0 0 1px, rgba(0,0,0,.1) 0 5px 20px -5px`
- `shadow-overlay`: `rgba(9,30,66,.31) 0 0 1px, rgba(9,30,66,.15) 0 8px 12px`

> Tuning note: the reference measures card-hover at `scale(1.06)`; dense event
> grids in this product use `scale(1.02)` to avoid neighbour overlap while keeping
> the same feedback character.

## 6. Components

### 6.1 Buttons

| Variant | Spec |
|---|---|
| `.btn-primary` | Pill (9999px), height 48px, padding 10px 26px, bg `#1868DB`, text `#FFFFFF`, hover opacity 90% |
| `.btn-outline` | Pill, 2px white border on dark surfaces, transparent bg |
| `.btn-light` | Pill, 2px `#DDDEE1` border, white bg, `#292A2E` text (on white surfaces) |
| `.btn-danger` | Pill, bg `#C9372C`, white text (destructive actions only) |
| `.btn-sm` | Height 44px, padding 10px 20px, 14px label (contextual size) |
| Icon buttons | 40–44px circle, hairline border, hover opacity 70% |

- Minimum touch target: 48 × 48 px (44px allowed for compact `btn-sm` on dense rows).
- Disabled: opacity 40%, `not-allowed` cursor — never colour alone.
- Label sentence-case (`button-md` reference: capitalize).

### 6.2 Cards

- White `surface-alt` background, 20px radius, 1px hairline border, **no shadow by default**.
- Feature/hero variants use the olive `surface` for colour blocking (auth panels,
  booking widget, event-card header band) with `ink` text.
- Content padding: 24–32px. Hover: `.card-hover` (micro elevation level).

### 6.3 Navigation & footer

- Full-width `surface-alt` (white), height 68px, padding 0 32px, 0px radius, hairline separator.
- Brand: 40px rounded-square mark (`#1868DB`) + display wordmark “SKG EVENT ORGANISERS”.
- Nav links: text pills; active state = `#E9F2FF` background + `#1868DB` label.
- Mobile (<768px): menu toggle button; links collapse into a stacked panel.
- Footer: white, 32px padding, brand + author credit.

### 6.4 Forms

- Inputs: height 44px (min 40px), radius 20px, 1px `#DDDEE1` border, 16px text.
- Focus: **2px `#4688EC` border** with inset emphasis; global `:focus-visible`
  outline 2px `#4688EC`, offset 2px.
- Labels: 14px medium, `#292A2E`, 6px gap to control.
- Validation messages: 12px `#C9372C` beneath the field; summary alerts use the
  error tint pair with a 4px left border.

### 6.5 Chips, badges, tables

- Chips/badges: pill, 12px medium, 4px 12px padding; status tones from §2.2.
- Tables: white card container, header row `#F7F9FC` with 12px uppercase muted
  labels; row separators hairline; row hover `#F7F9FC`.

### 6.6 Dialogs & toasts

- Dialogs: overlay `rgba(0,0,0,.5)`, panel white / 20px radius / `shadow-overlay`,
  max-width 448px, 32px padding; destructive confirmations use `btn-danger`.
- Toasts: fixed top-right stack (z-index 9999), 5s auto-dismiss, semantic tint pairs.

## 7. States

| Target | State | Treatment |
|---|---|---|
| Button | hover | opacity 90% (filled) / 80% (outline) |
| Button | disabled | opacity 40%, cursor not-allowed |
| Card | hover | `scale(1.02)` + `shadow-overlay` |
| Input | focus | 2px `#4688EC` border |
| Anything | focus-visible | 2px `#4688EC` outline, 2px offset |
| Interactive | disabled | opacity reduction (30–50% bg / 40% text) — never colour alone |

## 8. Responsive behaviour

| Viewport | Layout | Nav | Grid | Section padding |
|---|---|---|---|---|
| 375px | 1 column | Hamburger (2 links visible) | 1 col | 32px |
| 768px | 2 columns | Hamburger (3 links) | 2 cols | 32px |
| 1024px | Content ~1200px max | Full link row | 2–3 cols | 40px |
| 1280–1440px | Content 1200px max | Full link row | 3 cols | 40px |

- Hero display type scales 44px (mobile) → 64px (1440px+).
- Touch targets ≥ 48px; form inputs ≥ 40px; link hit areas padded ≥ 16px.
- Tables scroll horizontally inside their card rather than compressing columns.

## 9. Z-index hierarchy

`base content (auto) < sticky navigation (999) < toasts & modals (9999)`

## 10. Do / Don't

**Do**
- Use `#1868DB` pill buttons (48px) for every primary action.
- Build hierarchy with colour blocking (dark canvas ↔ white surfaces ↔ olive features).
- Keep 16px as the default spacing unit; derive everything from the 4px scale.
- Compress display letter-spacing; keep body tracking at 0.
- Show validation and status through the semantic ramp (§2.2) with tint pairs.
- Maintain WCAG AA contrast: white/`#216E4E`/`#AE2E24`/`#7F5F01` text on their tint
  backgrounds; `#8C8F97` or lighter on the dark canvas.

**Don't**
- Don't use sharp corners on interactive elements (0px is reserved for nav/footer).
- Don't assign meaning to decorative accent colours (`gold`, `plum`, `ember`).
- Don't add shadows to default card states or invent new elevation levels.
- Don't use arbitrary radii outside {0, 20px, 9999px} or arbitrary spacing values.
- Don't disable elements without an opacity reduction.
- Don't use the dark canvas colour as text on light surfaces.

## 11. Known gaps (documented decisions)

- **Semantic ramp** — defined by this project (§2.2), not present in the reference.
- **Motion** — the reference extracts no animation tokens; this product uses 150ms
  opacity/transform transitions only.
- **Dark/light themes** — the canonical measured palette is implemented; a separate
  light theme is out of scope.
- **Charlie fonts** — proprietary; fallback stacks render Inter/system fonts while
  preserving the two-family hierarchy.

---

*Design system adapted for SKG Event Organisers by Shrikanth S Sanagoudar.*
