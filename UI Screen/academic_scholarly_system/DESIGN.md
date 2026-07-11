---
name: Academic Scholarly System
colors:
  surface: '#fbf8fc'
  surface-dim: '#dbd9dc'
  surface-bright: '#fbf8fc'
  surface-container-lowest: '#ffffff'
  surface-container-low: '#f5f3f6'
  surface-container: '#efedf0'
  surface-container-high: '#e9e7eb'
  surface-container-highest: '#e4e2e5'
  on-surface: '#1b1b1e'
  on-surface-variant: '#44474e'
  inverse-surface: '#303033'
  inverse-on-surface: '#f2f0f3'
  outline: '#75777f'
  outline-variant: '#c5c6cf'
  surface-tint: '#4e5e81'
  primary: '#031635'
  on-primary: '#ffffff'
  primary-container: '#1a2b4b'
  on-primary-container: '#8293b8'
  inverse-primary: '#b6c6ef'
  secondary: '#415f8d'
  on-secondary: '#ffffff'
  secondary-container: '#accaff'
  on-secondary-container: '#375582'
  tertiary: '#001c06'
  on-tertiary: '#ffffff'
  tertiary-container: '#123217'
  on-tertiary-container: '#789c78'
  error: '#ba1a1a'
  on-error: '#ffffff'
  error-container: '#ffdad6'
  on-error-container: '#93000a'
  primary-fixed: '#d8e2ff'
  primary-fixed-dim: '#b6c6ef'
  on-primary-fixed: '#081b3a'
  on-primary-fixed-variant: '#364768'
  secondary-fixed: '#d5e3ff'
  secondary-fixed-dim: '#aac8fc'
  on-secondary-fixed: '#001b3c'
  on-secondary-fixed-variant: '#284774'
  tertiary-fixed: '#c6edc4'
  tertiary-fixed-dim: '#abd0a9'
  on-tertiary-fixed: '#012108'
  on-tertiary-fixed-variant: '#2e4e30'
  background: '#fbf8fc'
  on-background: '#1b1b1e'
  surface-variant: '#e4e2e5'
typography:
  display:
    fontFamily: Inter
    fontSize: 36px
    fontWeight: '700'
    lineHeight: 44px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Inter
    fontSize: 28px
    fontWeight: '600'
    lineHeight: 36px
  headline-md:
    fontFamily: Inter
    fontSize: 20px
    fontWeight: '600'
    lineHeight: 28px
  body-lg:
    fontFamily: Inter
    fontSize: 16px
    fontWeight: '400'
    lineHeight: 24px
  body-md:
    fontFamily: Inter
    fontSize: 14px
    fontWeight: '400'
    lineHeight: 20px
  label-bold:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '600'
    lineHeight: 16px
    letterSpacing: 0.05em
  label-md:
    fontFamily: Inter
    fontSize: 12px
    fontWeight: '400'
    lineHeight: 16px
  headline-lg-mobile:
    fontFamily: Inter
    fontSize: 24px
    fontWeight: '600'
    lineHeight: 32px
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  unit: 4px
  container-padding: 24px
  gutter: 16px
  stack-sm: 8px
  stack-md: 16px
  stack-lg: 32px
---

## Brand & Style
The brand personality is authoritative yet accessible—modeled after the quiet efficiency of a modern university library. It prioritizes clarity, organization, and the intellectual pursuit of knowledge. The design style follows a **Corporate / Modern** aesthetic with a strong emphasis on functional minimalism. 

The UI must evoke a sense of calm and focus, using generous whitespace to reduce the cognitive load inherent in data-heavy inventory management. Visual clutter is minimized through a disciplined application of the grid and a "content-first" hierarchy that ensures the information—book titles, authors, and statuses—remains the primary focus.

## Colors
The palette is grounded in "Academic Blue" tones to establish trust and institutional reliability. 
- **Primary (#1A2B4B):** A deep navy used for core navigation, primary headings, and high-emphasis interaction states.
- **Secondary (#3E5C8A):** A lighter academic blue for supporting UI elements and secondary actions.
- **Sage Green (#6B8E6B):** Specifically reserved for "Available" statuses and success states, providing a calming, organic contrast to the blues.
- **Soft Amber (#D99D4B):** Used for "Overdue" or "Attention Required" alerts, designed to be noticeable without inducing panic.
- **Neutral:** A crisp off-white background keeps the interface feeling airy and modern.

## Typography
Inter is utilized across all levels to maintain a systematic and utilitarian feel. Its high x-height ensures legibility when browsing dense book lists or fine-print metadata. 
- **Headlines:** Use a tighter letter-spacing and heavier weight to provide clear section anchoring.
- **Body:** Standardized at 16px for optimal readability in long-form descriptions, with a 14px variant for metadata and sidebars.
- **Labels:** Uppercase styles with increased letter-spacing should be used for status badges and table headers to differentiate them from interactive text.

## Layout & Spacing
This design system utilizes a **Fixed Grid** for desktop (12 columns, 1200px max-width) and a **Fluid Grid** for mobile devices. 
- **The 4px Rule:** All spacing increments must be multiples of 4px to ensure visual rhythm. 
- **Vertical Spacing:** Use `stack-lg` to separate major content blocks (e.g., Search Bar from Results List) and `stack-sm` for internal card elements.
- **Responsive Reflow:** On mobile, sidebars collapse into a bottom navigation bar or a hamburger menu, and 3-column book grids reflow into a single-column list view to preserve vertical scanability.

## Elevation & Depth
Depth is created using **Tonal Layers** combined with **Ambient Shadows**. 
- **Level 0 (Background):** The base off-white surface (#F9FAFB).
- **Level 1 (Cards/Search):** Pure white (#FFFFFF) with a very soft, diffused shadow (0px 4px 12px, 5% opacity black). This makes elements appear slightly lifted and interactive.
- **Level 2 (Modals/Popovers):** Higher contrast shadow (0px 8px 24px, 10% opacity black) to pull the element forward from the background.
Avoid heavy borders; use subtle 1px strokes in a light neutral gray (#E5E7EB) only when necessary to define boundaries on white surfaces.

## Shapes
A **Rounded** (8px to 12px) shape language is applied to humanize the academic aesthetic. 
- **Standard UI (Buttons, Inputs):** 0.5rem (8px) for a crisp, modern feel.
- **Large Containers (Cards):** 1rem (16px) to soften the large surface areas.
- **Status Badges:** Use a "Pill-shaped" (Full Round) approach to distinguish these meta-elements from clickable buttons.

## Components
- **Primary Buttons:** Solid Primary Blue background with white text. High-contrast and clear.
- **Secondary Action:** Ghost style—transparent background with a Primary Blue 1px border.
- **Search Bars:** Level 1 elevation, full width, featuring a leading magnifying glass icon in a muted neutral.
- **Status Badges:** 
    - *Available:* Sage Green background (20% opacity) with dark green text.
    - *Issued:* Secondary Blue background (20% opacity) with secondary blue text.
    - *Overdue:* Soft Amber background (20% opacity) with dark amber text.
- **Book Cards:** White background, 16px padding, subtle shadow. Title in `headline-md`, author in `body-md` (muted color), and status badge positioned in the top-right corner.
- **Input Fields:** 8px rounded corners, 1px neutral border that thickens and changes to Primary Blue on focus.