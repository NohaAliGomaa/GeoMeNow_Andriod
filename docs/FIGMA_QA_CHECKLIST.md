# GeoMeNow — Android Figma QA checklist

**Figma:** https://www.figma.com/design/cZeAhZsZVnd1bXwlxiTfCh/GeoMeNow?node-id=0-1  
**Android:** debug build against in-app mock (`MockApiService`)  
**iOS:** sibling `GeoMeNow_iOS4.0` — see that repo’s `DESIGN_QA_CHECKLIST.md`  
**Locales:** English LTR + Arabic RTL

Statuses are from **code inspection**, not a signed-off device screenshot pass.

| Mark | Meaning |
|------|---------|
| **DONE** | Implemented in code and wired in navigation |
| **NEEDS REVIEW** | Implemented; device / Figma pixel / EN+AR visual pass not verified here |
| **MISSING** | Not built, stub, or wrong interaction vs Figma |

For each screen: UI · Figma match · Navigation · Interaction · Loading · Empty · Error · Permissions · Safe areas · Accessibility · iOS parity.

---

## Screens

| Screen | UI | Figma | Nav | Interaction | Loading | Empty | Error | Perms | Safe area | A11y | iOS parity |
|--------|----|-------|-----|-------------|---------|-------|-------|-------|-----------|------|------------|
| Onboarding 1–4 | DONE | NEEDS REVIEW | DONE | DONE | N/A | N/A | N/A | N/A | NEEDS REVIEW | NEEDS REVIEW | DONE (same 4 pages) |
| Sign In | DONE | NEEDS REVIEW | DONE | DONE | DONE | N/A | DONE | N/A | NEEDS REVIEW | NEEDS REVIEW | DONE |
| Create Account | DONE | NEEDS REVIEW | DONE | DONE | DONE | N/A | DONE | N/A | NEEDS REVIEW | NEEDS REVIEW | DONE |
| Forgot Password | DONE | NEEDS REVIEW | DONE | DONE | DONE | N/A | DONE | N/A | NEEDS REVIEW | NEEDS REVIEW | DONE |
| Preferences (mode / budget / areas) | DONE | NEEDS REVIEW | DONE | DONE | DONE | N/A | NEEDS REVIEW | N/A | NEEDS REVIEW | NEEDS REVIEW | NEEDS REVIEW (setup prefs not always persisted on iOS) |
| Camera / Location / VPS / AR Ready | DONE | NEEDS REVIEW | DONE | DONE | N/A | N/A | NEEDS REVIEW | DONE | NEEDS REVIEW | NEEDS REVIEW | DONE (same 4-step first-run) |
| Home | DONE | NEEDS REVIEW | DONE | NEEDS REVIEW | DONE | DONE | DONE | N/A | NEEDS REVIEW | NEEDS REVIEW | NEEDS REVIEW (iOS Home hides VM error) |
| Explore / Search | DONE | NEEDS REVIEW | DONE | DONE | DONE | DONE | DONE | N/A | NEEDS REVIEW | NEEDS REVIEW | DONE |
| Saved Properties | DONE | NEEDS REVIEW | DONE | DONE | DONE | DONE | DONE | N/A | NEEDS REVIEW | NEEDS REVIEW | DONE |
| Property Details | DONE | NEEDS REVIEW | DONE | NEEDS REVIEW | DONE | N/A | DONE | N/A | NEEDS REVIEW | NEEDS REVIEW | NEEDS REVIEW (iOS Message always `c_lumina`) |
| AR View + sheet | DONE | NEEDS REVIEW | DONE | DONE | DONE | NEEDS REVIEW | NEEDS REVIEW | DONE | NEEDS REVIEW | NEEDS REVIEW | NEEDS REVIEW (iOS is HUD placeholder) |
| Map navigation | DONE | NEEDS REVIEW | DONE | DONE | DONE | N/A | DONE | DONE | NEEDS REVIEW | NEEDS REVIEW | NEEDS REVIEW (Apple Maps vs Google Maps) |
| Messages + Agent + GeoChat | DONE | NEEDS REVIEW | DONE | DONE | DONE | DONE | DONE | N/A | NEEDS REVIEW | NEEDS REVIEW | DONE |
| Profile | DONE | NEEDS REVIEW | DONE | NEEDS REVIEW | DONE | N/A | DONE | NEEDS REVIEW | NEEDS REVIEW | NEEDS REVIEW | NEEDS REVIEW (iOS Help/Privacy stubs; AR History stub) |
| Profile edit (budget / areas / interests) | DONE | NEEDS REVIEW | DONE | DONE | N/A | N/A | NEEDS REVIEW | N/A | NEEDS REVIEW | NEEDS REVIEW | DONE |
| Schedule 1–3 + confirmation | DONE | NEEDS REVIEW | DONE | DONE | DONE | N/A | DONE | N/A | NEEDS REVIEW | NEEDS REVIEW | NEEDS REVIEW (iOS combined into one scroll) |
| Bottom nav | DONE | NEEDS REVIEW | DONE | DONE | N/A | N/A | N/A | N/A | NEEDS REVIEW | NEEDS REVIEW | DONE |
| Explore filters sheet | NEEDS REVIEW | NEEDS REVIEW | DONE | DONE | N/A | N/A | N/A | N/A | NEEDS REVIEW | NEEDS REVIEW | DONE (sheet) |
| AR not available / AR preview | NEEDS REVIEW | MISSING | DONE | NEEDS REVIEW | N/A | N/A | N/A | N/A | NEEDS REVIEW | NEEDS REVIEW | MISSING as default iOS AR tab |
| Profile help / privacy / contact / avatar | MISSING | MISSING | NEEDS REVIEW | MISSING | MISSING | MISSING | MISSING | N/A | N/A | N/A | MISSING (same stubs) |
| Password reset screen | MISSING | MISSING | MISSING | MISSING | N/A | N/A | N/A | N/A | N/A | N/A | MISSING |

---

## Interaction (code-backed)

- [x] Save / unsave updates Saved list and Profile count (`MockCredentialStore`)
- [x] Explore in AR / Navigate open the selected property
- [x] Messages rows open agent chat (`c_lumina`, `c_riverside`)
- [x] Search + filters update results; empty + reset exist
- [x] Schedule confirm creates a viewing and shows confirmation
- [x] Profile language → Arabic recreates RTL
- [ ] Device screenshot pass EN + AR vs Figma — **NEEDS REVIEW**
- [ ] Home search field drives Explore query — **NEEDS REVIEW** (Home query is local state)

## Localization

- [x] `values/` + `values-ar/` present for product strings
- [x] Amenities / AR HUD / schedule weekdays use string resources
- [ ] Listing titles/addresses remain English (mock JSON)
- [ ] A few UI leftovers: Explore filter “Any”, location-gate fallback English, some GeoChat English

## States

Toggle via `MockScenarioConfig` / `MockResponseMode` (`SUCCESS` / `EMPTY` / `ERROR`). Home, Explore, Saved, Messages, Details use shared loading / empty / error components. Profile is spinner + error only.

## Known gaps (honest)

- Device visual PASS columns are empty — do not claim pixel-match.
- Explore filters / AR preview / AR-not-available are dialogs, not dedicated Figma sheets.
- Profile help / privacy / contact / avatar editor are stubs.
- Agent call + some attachments are UI-only.
- Map tiles require `MAPS_API_KEY` in `local.properties`.
- Live routes use ORS/OSRM, not mock `/routing/directions`.
- Nearby POIs on details are hardcoded rows, not `GET /properties/{id}/nearby-pois`.
