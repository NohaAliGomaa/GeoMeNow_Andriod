# GeoMeNow Android

Real-estate discovery app: onboarding, auth, preferences, Home / Explore / AR / Messages / Profile, property details, save, schedule, map navigation, and AR navigation.

**Package / applicationId:** `com.noha.geoarlearning`  
**Modules:** `app` (Compose product) · `geoar-core` (ARCore Geospatial + navigation rendering)

iOS sibling project: `GeoMeNow_iOS4.0` (not in this repo).

---

## Documentation map (canonical)

| Need | File |
|------|------|
| This overview, Android setup, mock credentials, mock → real API | **`README.md`** (this file) |
| API contract, envelopes, endpoint catalog | **`docs/MOCK_API.md`** |
| OpenAPI 3 | `docs/openapi/geomenow-mock.yaml` |
| Postman | `docs/postman/GeoMeNow-Mock.postman_collection.json` |
| Figma vs implemented screens | `docs/FIGMA_QA_CHECKLIST.md` |
| Historical AR arrow notes | `ARROW_FIX.md` (not required for setup) |

Do not treat leftover restaurant / “GeoAR Learning” comments in older notes as the current product flow.

---

## Requirements

- Android Studio (current stable) with JDK 17+ (Android Studio JBR is fine)
- Android SDK: `compileSdk 37`, `targetSdk 36`, `minSdk 24`
- Physical device recommended for ARCore Geospatial (maps work on emulator if a Maps key is set)

---

## How to build and run

1. Open this folder in Android Studio.
2. Add keys to `local.properties` (do not commit this file):

```properties
MAPS_API_KEY=YOUR_GOOGLE_MAPS_SDK_KEY
ORS_API_KEY=YOUR_OPENROUTESERVICE_KEY
```

- `MAPS_API_KEY` — Google Maps **tiles** (Maps SDK for Android). Empty key → beige / blank map.
- `ORS_API_KEY` — walking geometry (optional). If omitted, routing falls back to public OSRM.
- Enable **Maps SDK for Android** (and **ARCore API** for outdoor Geospatial) on the Cloud project that owns the key. Restrict the key to package `com.noha.geoarlearning` + your debug SHA-1.

3. Run `:app` on a device/emulator:

```bash
./gradlew :app:assembleDebug
./gradlew :app:compileDebugKotlin
```

Grant **precise location** and **camera** when prompted.

---

## Mock API (what the app actually uses)

Android does **not** start a Node server. Product screens talk to an in-process mock:

```
UI → ViewModel → UseCase → Repository
  → GeoMeNowDataSource
  → MockDataSource → MockApiService
  → app/src/main/assets/mock/**.json
  → MockCredentialStore + GeoMeNowSession
```

Latency is simulated (about 500–1500 ms). Success / empty / error fixtures are selected by `MockScenarioConfig` (`MockResponseMode`).

The same HTTP contract is documented for backend/iOS in `docs/MOCK_API.md`. The iOS repo also has a Node `MockServer/` for Postman — **this Android app does not call it**.

### Demo credentials

| Field | Value |
|-------|--------|
| Email | `nohagomaa@gmail.com` |
| Full name (also accepted as identifier) | `Noha Ali` |
| Password | `test@123` |

Register creates a local mock account (email + password) and forces setup again. Apple/Google buttons use mock OAuth fixtures, not real IdP.

---

## Architecture

```
Presentation (Compose + Hilt ViewModels)
  → Domain use cases + repository interfaces
  → Repository implementations
  → GeoMeNowDataSource
  → MockApiService (today)  |  Retrofit GeoMeNowApi (later)
```

Session flags (onboarding, login, setup, locale, last GPS) live in `GeoMeNowSession` (`geomenow_session` SharedPreferences).  
Mock backend mutations (tokens, saved IDs, prefs, registered password) live in `MockCredentialStore` (`geomenow_mock_backend`).

Main tabs: **Home · Explore · AR · Messages · Profile**.

---

## How to switch Mock API → real API

There is **no Retrofit client yet**. Swap the data source; keep repositories and UI.

1. Implement `GeoMeNowApi` / `GeoMeNowDataSource` with Retrofit against `docs/openapi/geomenow-mock.yaml`  
   Production base URL (documented, unused today): `https://api.geomenow.com/v1`
2. Send `Authorization: Bearer <access_token>` from login/register.
3. **Primary bind (most screens):**  
   `app/src/main/java/com/noha/geomenow/data/di/DataModule.kt`  
   replace `MockDataSource(context, scenario)` with the Retrofit implementation.
4. **Also bind AR / map nav:**  
   `app/src/main/java/com/noha/geoarlearning/data/geomenow/di/GeoMeNowContainer.kt`  
   (`val dataSource = mockDataSource`). If you only change Hilt, AR/nav will still use the in-app mock.
5. Keep envelopes, cursor pagination, and empty-list **HTTP 200**.

Not replaced by this swap: Google Maps tiles, ORS/OSRM walking geometry, ARCore camera.

---

## Important features (verified in code)

| Area | Status |
|------|--------|
| Onboarding, Sign in, Register, Forgot password | Implemented (reset-password **screen** not built; API method exists) |
| Preference + Camera / Location / VPS / AR Ready | Implemented |
| Session persists until logout | Implemented |
| Home, Explore, Saved, Details, Messages, Agent chat, GeoChat | Implemented |
| Save / unsave (shared mock store) | Implemented |
| Profile + language EN/AR + RTL | Implemented |
| Schedule viewing 1–3 + confirmation | Implemented |
| Map navigation (Google Maps + ORS/OSRM) | Implemented if `MAPS_API_KEY` is set |
| AR discovery + walk HUD (ARCore Geospatial) | Implemented on supported devices |
| Profile Help / Privacy / Contact / avatar editor | Stub rows |
| Explore filters / AR-not-available | In-app dialogs, not dedicated Figma sheets |

---

## Localization

- `app/src/main/res/values/strings.xml` (EN)
- `app/src/main/res/values-ar/strings.xml` (AR)
- `android:supportsRtl="true"`
- Language is chosen on Profile and stored in `GeoMeNowSession`

Listing titles/addresses in mock JSON stay English.

---

## Known limitations

- Device visual Figma pass (EN + AR) is still **NEEDS REVIEW** — see `docs/FIGMA_QA_CHECKLIST.md`.
- Dual DI graphs (Hilt `DataModule` + `GeoMeNowContainer`) must both be swapped for a real backend.
- Live walking routes use ORS/OSRM, not `POST /routing/directions` fixtures.
- WebSocket / FCM are specified in the contract and **not** implemented.
- Leftover `geoar-core` restaurant types are adapters for AR/nav, not the launcher UI.
