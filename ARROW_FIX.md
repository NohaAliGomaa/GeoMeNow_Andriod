# GeoMeNow navigation arrow fix

The navigation arrow was rendering as a thin cyan streak because the camera-space fallback was using a flat world-oriented 3D mesh and then applying perspective/tilt. GeoMeNow now uses a stable camera-facing billboard for the active navigation cue.

## What changed
- Replaced the camera-space navigation mesh with a clean, explicitly triangulated arrow silhouette.
- Removed X/Y tilt and roll from the camera-space marker.
- Positive relative bearing rotates the arrow clockwise on screen (right = right, left = left).
- Added a restrained outline and glow.
- Fixed triangle winding/triangulation so the inset shaft cannot collapse into a broken polygon.
- Kept the marker at a stable camera depth and bounded visual size.
- The active navigation path now uses `config.arrowBaseScaleMeters` instead of the previous oversized 2.45m override.
- Existing Arabic localization remains in `app/src/main/res/values-ar/strings.xml`.

## Build note
Historical. `:app:compileDebugKotlin` has since succeeded on this tree (Android Studio JBR). This file is **not** the product README — use root `README.md`.
