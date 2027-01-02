# MeeTube logo proposal

A proposal for discussion. It changes no existing asset and no app code.

![The proposal board](meetube-logo-proposal.png)

## Idea

The MeeTube wordmark keeps its two "e"s in coral. The icon is a frosted charcoal glass tile
with a coral play lit from inside, and two dots to its left echoing that "ee" (and reading as
rewind and forward). It takes the two colours the project already uses, the charcoal of the
TV banner and the coral of its glow, so it fits the current look without copying it.

- Charcoal glass: `#16161A`, gradient `#26262E` to `#101014`
- Coral glow: `#FF453A`, light edge `#FF8A7A`
- Text: `#F5F5F7`
- Wordmark: Montserrat Bold

## Files

| File | Use |
| :-- | :-- |
| `meetube-logo-proposal.png` | The board: icon, lockup, small sizes, palette |
| `meetube-logo-proposal.svg` | Source of the board |
| `meetube-icon.svg` / `.png` | App icon, 512 px, dark, transparent corners |
| `meetube-icon-light.svg` / `.png` | The same icon for light backgrounds |
| `meetube-lockup.svg` / `.png` | Horizontal lockup (icon + wordmark) for banners and READMEs |
| `meetube-icon-96.png`, `meetube-icon-48.png`, `meetube-icon-24.png` | Launcher, list and favicon sizes |

The SVG files are the masters; the PNGs are rendered from them (`rsvg-convert`).
The wordmark is live text in Montserrat, so install the font before re-rendering.

## Notes

- At 24 px the play and the two dots still read.
- The dark icon is the primary one. A light background gets the light variant; both keep the
  coral play.
- Licence: GPL-3.0, like the rest of the project.

Happy to change anything: colours, the dots, the wordmark weight, or drop the dots for a cleaner
look at very small sizes.
