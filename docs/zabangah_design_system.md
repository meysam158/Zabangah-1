---
name: "Zabangah — Bilingual Scholarly Studio"
description: "Modern RTL-first bilingual Persian, English, and Arabic language learning design system combining warm ivory scholarly surfaces with emerald teal, royal indigo, and saffron gold."
---

## Overview

Zabangah is a multilingual language-learning platform (CEFR A1–C2) supporting five target languages—British English, Modern Standard Arabic, French, German, and Korean—with a Persian RTL interface. The visual language pairs a clean white/ivory reading surface with deep emerald green for primary actions, deep indigo for scholarly depth, and vibrant orange accents for streaks, rewards, and VIP highlights (with zero purple). Every screen uses Vazirmatn for Persian/Arabic and Plus Jakarta Sans for Latin scripts.

## Colors

The palette preserves Zabangah's signature Deep Emerald Green (`#096E63`), Clean White/Ivory (`#FFFFFF` / `#FBF9F4`), and Vibrant Orange accents (`#EA580C` / `#C2410C`) while ensuring every foreground/background pair clears WCAG AA 4.5:1 contrast.

- **Primary (Deep Emerald Green):** Primary learning CTAs, active tabs, and mastery progress.
- **Secondary (Deep Indigo):** Scholarly headers, grammar highlights, and league badges.
- **Tertiary & VIP (Orange / Saffron):** XP counters, daily streaks, and VIP highlights.
- **Gamification Accents:** Streak flame, diamond cyan, VIP orange, and success emerald are reserved strictly for their semantic meanings.

```yaml
colors:
  streak-flame: "#EA580C"
  streak-container: "#FFEDD5"
  on-streak-container: "#7C2D12"
  diamond-cyan: "#0284C7"
  diamond-container: "#E0F2FE"
  on-diamond-container: "#0C4A6E"
  vip-accent: "#C2410C"
  vip-container: "#FFEDD5"
  on-vip-container: "#7C2D12"
  success-emerald: "#059669"
  success-container: "#D1FAE5"
  on-success-container: "#064E3B"
  light:
    primary: "#096E63"
    on-primary: "#FFFFFF"
    primary-container: "#CCFBF1"
    on-primary-container: "#042F2E"
    secondary: "#282568"
    on-secondary: "#FFFFFF"
    secondary-container: "#E0E7FF"
    on-secondary-container: "#1E1B4B"
    tertiary: "#B45309"
    on-tertiary: "#FFFFFF"
    tertiary-container: "#FEF3C7"
    on-tertiary-container: "#451A03"
    background: "#FBF9F4"
    on-background: "#141B22"
    surface: "#FFFFFF"
    on-surface: "#141B22"
    surface-variant: "#F1EDE4"
    on-surface-variant: "#4B5563"
    outline: "#D6CFC2"
    outline-variant: "#E9E3D7"
    error: "#DC2626"
    on-error: "#FFFFFF"
    error-container: "#FEE2E2"
    on-error-container: "#7F1D1D"
  dark:
    primary: "#4FD1C5"
    on-primary: "#003731"
    primary-container: "#0F4C46"
    on-primary-container: "#A7F3D0"
    secondary: "#B8B5FF"
    on-secondary: "#1C1954"
    secondary-container: "#2B2870"
    on-secondary-container: "#E0E7FF"
    tertiary: "#FBBF24"
    on-tertiary: "#451A03"
    tertiary-container: "#59380C"
    on-tertiary-container: "#FEF3C7"
    background: "#0E141B"
    on-background: "#F3F4F6"
    surface: "#17202A"
    on-surface: "#F3F4F6"
    surface-variant: "#212D3B"
    on-surface-variant: "#B6C2CF"
    outline: "#334155"
    outline-variant: "#263241"
    error: "#FCA5A5"
    on-error: "#7F1D1D"
    error-container: "#5C1919"
    on-error-container: "#FEE2E2"
```

## Typography

Zabangah uses **Vazirmatn** for all Persian/Arabic UI copy, headings, and metrics, paired with **Plus Jakarta Sans** for English vocabulary, IPA, and Latin examples. Every display/headline level above 32px includes a `-mobile` token for 390px phone screens.

```yaml
typography:
  display-lg:
    fontFamily: "Vazirmatn"
    fontSize: 36px
    fontWeight: 800
    lineHeight: 48px
    letterSpacing: -0.25px
  display-lg-mobile:
    fontFamily: "Vazirmatn"
    fontSize: 28px
    fontWeight: 800
    lineHeight: 38px
    letterSpacing: 0px
  headline-lg:
    fontFamily: "Vazirmatn"
    fontWeight: 800
    fontSize: 24px
    lineHeight: 34px
    letterSpacing: 0px
  headline-md:
    fontFamily: "Vazirmatn"
    fontWeight: 700
    fontSize: 20px
    lineHeight: 28px
    letterSpacing: 0px
  title-lg:
    fontFamily: "Vazirmatn"
    fontWeight: 700
    fontSize: 18px
    lineHeight: 26px
    letterSpacing: 0px
  title-md:
    fontFamily: "Vazirmatn"
    fontWeight: 700
    fontSize: 16px
    lineHeight: 24px
    letterSpacing: 0px
  title-sm:
    fontFamily: "Vazirmatn"
    fontWeight: 600
    fontSize: 14px
    lineHeight: 22px
    letterSpacing: 0px
  body-lg:
    fontFamily: "Vazirmatn"
    fontWeight: 500
    fontSize: 15px
    lineHeight: 26px
    letterSpacing: 0px
  body-md:
    fontFamily: "Vazirmatn"
    fontWeight: 400
    fontSize: 14px
    lineHeight: 24px
    letterSpacing: 0px
  body-sm:
    fontFamily: "Vazirmatn"
    fontWeight: 400
    fontSize: 12px
    lineHeight: 20px
    letterSpacing: 0px
  label-lg:
    fontFamily: "Vazirmatn"
    fontWeight: 700
    fontSize: 14px
    lineHeight: 20px
    letterSpacing: 0px
  label-md:
    fontFamily: "Vazirmatn"
    fontWeight: 600
    fontSize: 12px
    lineHeight: 18px
    letterSpacing: 0px
  label-sm:
    fontFamily: "Vazirmatn"
    fontWeight: 500
    fontSize: 11px
    lineHeight: 16px
    letterSpacing: 0px
  latin-title:
    fontFamily: "Plus Jakarta Sans"
    fontWeight: 700
    fontSize: 16px
    lineHeight: 24px
    letterSpacing: 0px
  latin-body:
    fontFamily: "Plus Jakarta Sans"
    fontWeight: 500
    fontSize: 14px
    lineHeight: 22px
    letterSpacing: 0px
```

## Layout & Spacing

Mobile-first 390px single-column fluid grid with 16px horizontal page margins, 12px–16px vertical card gaps, and a persistent top stats bar + bottom 5-tab navigation dock on main destinations.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 16px
  gutter-lg: 24px
  gutter-xl: 32px
  section: 40px
  page-margin: 16px
```

## Elevation & Depth

Tonal layering separates the Warm Ivory canvas (`#FBF9F4`) from crisp White cards (`#FFFFFF`) bordered by subtle `1px` `outline-variant` (`#E9E3D7`) hairlines and soft, low-opacity ambient elevation on primary hero cards and sticky navigation bars.

## Shapes

Friendly, scholarly geometry with generous rounded corners: `16px–24px` for cards and hero banners, `12px` for inputs and interactive tiles, and `full` (`9999px`) pills for stat chips, badges, and primary action buttons.

```yaml
rounded:
  sm: 8px
  DEFAULT: 12px
  md: 16px
  lg: 20px
  xl: 24px
  full: 9999px
```

## Motion & Micro-interaction

Responsive, understated transitions: interactive state changes land in `100ms`, while cards, drawers, and lesson step transitions decelerate smoothly over `250ms`.

```yaml
motion:
  state-change:
    duration: 100ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 250ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

- **Tone of voice:** Warm, encouraging, and clear — like a knowledgeable tutor speaking natural Persian.
- **RTL & Bilingual Rules:** All primary screens use `dir="rtl"` with Persian labels and Persian numerals (`۰-۹`), while English words, IPA phonetics, and code-like terms sit cleanly inside `dir="ltr"` spans with `font-latin-body` or `font-latin-title`.
- **Action labels:** Clear Persian verb phrases («ادامه درس»، «شروع تمرین»، «ارسال پاسخ»، «ارتقا به اشتراک ویژه»).

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Badge** → `@components/badge.html` — `badge-numeric`, `badge-dot`
- **Button** → `@components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `@components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Tabs** → `@components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
