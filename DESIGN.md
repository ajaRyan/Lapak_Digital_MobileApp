# NuSify Design System

> Visual guidelines and UI token documentation for NuSify.
> Agents and developers must consult this document when building or editing UI components.

## Dials
- **ENERGY**: 2 (Balanced, clear focus, refined modern e-commerce)
- **RHYTHM**: 2 (Consistent cards with deliberate hero and detail focal breaks)
- **MOTION**: 1 (Subtle animated visibility, transitions, and loading feedback)

---

## Brand Palette & Semantic Role Mapping

NuSify uses a unified Material 3 theme architecture. UI components must **never** reference raw color hex values directly; instead, always consume `MaterialTheme.colorScheme.*`.

### Primitive Colors
| Primitive Token | Value | Primary Intent |
|---|---|---|
| `BrandNavy` | `#2D5D83` | Brand anchor tone. Used for Primary in Light Theme. |
| `BrandCyan` | `#25C5DF` | Vibrant action tone. Used for Secondary in both themes. |
| `BrandLightBlue` | `#4F9BD9` | High-contrast accessible primary for Dark Theme. |
| `StatusRed` | `#EF4444` | Status & destructive action tone. |
| `NeutralWhite` | `#FFFFFF` | Pure white for surfaces and high-contrast text. |
| `NeutralSlate` | `#8B888E` | Subtle borders and outlines. |

---

## Action & Button Color Conventions

For actions across the application, map intents to the following variants using `NusifyButton(variant = ...)`:

| User Intent | Button Variant | Color Role | Visual Result |
|---|---|---|---|
| **Update / Submit / Login** | `NusifyButtonVariant.Primary` | `primary` / `onPrimary` | Navy in Light Theme, Light Blue in Dark Theme |
| **Add / Create / New** | `NusifyButtonVariant.Secondary` | `secondary` / `onSecondary` | Cyan (`#25C5DF`) in both Light & Dark Theme |
| **Delete / Remove / Destructive**| `NusifyButtonVariant.Destructive`| `error` / `onError` | Red (`#EF4444`) in both Light & Dark Theme |

---

## Element & Component Mapping Guidelines

### Text Hierarchy
- **Headings & Titles**: `MaterialTheme.colorScheme.onSurface`
- **Body & Secondary Info**: `MaterialTheme.colorScheme.onSurface`
- **Captions, Subtitles, Placeholders**: `MaterialTheme.colorScheme.onSurfaceVariant`
- **Text on Primary/Action Containers**: `MaterialTheme.colorScheme.onPrimary`, `onSecondary`, or `onError`

### Cards & Surfaces
- **Card Background**: `MaterialTheme.colorScheme.surface` with `2.dp` elevation.
- **Image Backdrops & Badges**: `MaterialTheme.colorScheme.surfaceVariant` or `primaryContainer`.
- **Screen Background**: `MaterialTheme.colorScheme.background` (Light: `#F8FAFC`, Dark: `#0A0F1D`).
- **Dividers & Outlines**: `MaterialTheme.colorScheme.outline`.
