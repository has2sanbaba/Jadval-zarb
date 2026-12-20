# Zarbiqo brand system

## Brand

- **Name:** Zarbiqo
- **Pronunciation:** Zar-bee-koh
- **Persian display:** زربی‌کو
- **Category:** Multiplication & Math Games
- **English tagline:** Play. Practice. Master.
- **Persian tagline:** بازی کن، تمرین کن، مسلط شو.

Use **Zarbiqo** as one word with this capitalization. In Persian UI, use the Persian display form. Keep the product descriptor and tagline localized; do not transliterate the Persian brand into a different spelling.

## Visual identity

The identity is friendly, clear, and educational without relying on characters or stock artwork. The original geometric mark combines two rounded diagonal tiles into a multiplication sign and adds four small math-color dots. The wordmark is rendered as live text, so Android's system typeface can select an appropriate Persian/Arabic-script fallback.

- `app/src/main/res/drawable/zarbiqo_mark.xml` — in-app mark.
- `app/src/main/res/drawable/ic_launcher_foreground.xml` and `mipmap-anydpi-v26/ic_launcher.xml` — adaptive launcher icon.
- `app/src/main/res/drawable/ic_launcher_monochrome.xml` and `mipmap-anydpi-v33/ic_launcher.xml` — themed monochrome icon for Android 13+.
- `app/src/main/res/mipmap-anydpi/ic_launcher.xml` — legacy launcher icon.
- `app/src/main/res/drawable/splash_mark.xml` and `zarbiqo_splash_background.xml` — splash branding.
- `WelcomeScreen` — localized in-app wordmark, descriptor, and tagline.

All artwork is original vector XML. No external fonts, stock art, or third-party characters are bundled.

## Color palette

| Role | Hex | Use |
| --- | --- | --- |
| Primary teal | `#16A394` | Brand mark, highlights, decorative elements |
| Deep navy | `#17324D` | Wordmark contrast, icon background, dark text |
| Bright yellow | `#FFC857` | Accent tiles and celebratory detail |
| Warm coral | `#F47765` | Accent tiles and supportive emphasis |
| Light background | `#F6FAFB` | Main light-theme canvas |

The Material theme uses darker teal/coral/gold text tones and paired foreground colors where needed to meet readable contrast. Dark mode uses deep navy-derived surfaces and lighter brand tones. The bright palette values remain available for non-text marks and decorative elements.

## Name and identifier due diligence

Checked on **2026-12-20**:

- GitHub repository search for the exact query `Zarbiqo` returned no matching repositories. This is a limited project-identity check, not a trademark search.
- The repository has no existing version tags or GitHub releases, so no prior public app release or established package update path was found in this repository.
- Google Play, Apple App Store, general public-web search, WIPO, and EUIPO were not reachable from the restricted authoring environment. The name and package identifier have **not** been legally cleared or confirmed available in those systems.
- `com.zarbiqo.app` is adopted for this unreleased first Android distribution. Availability in Google Play Console remains unverified and must be checked by the publisher before store submission.

No claim of trademark, domain, app-store, or legal availability is made. If a directly competing app or relevant mark is discovered, stop public release and review the conflict before proceeding.
