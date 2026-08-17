# GeoMeNow Mock API contract

**Audience:** backend + Android + iOS  
**Canonical for this repo:** this file + OpenAPI + Postman below  
**iOS copy of the same contract:** sibling `GeoMeNow_iOS4.0/docs/MOCK_API.md`  
**Figma:** https://www.figma.com/design/cZeAhZsZVnd1bXwlxiTfCh/GeoMeNow?node-id=0-1  
**Machine interface:** [`openapi/geomenow-mock.yaml`](openapi/geomenow-mock.yaml)  
**Postman:** [`postman/GeoMeNow-Mock.postman_collection.json`](postman/GeoMeNow-Mock.postman_collection.json)  
**Source of truth in Android code:** `GeoMeNowApi` + `MockApiService` + `app/src/main/assets/mock/`

Android does **not** run a separate Node/Mockoon process. The mock is an in-app `GeoMeNowApi` that reads JSON fixtures, applies 500–1500 ms latency, and mutates a local session store. A future Retrofit (or iOS URLSession) client should implement the same paths and envelopes.

---

## Conventions

| Item | Rule |
|------|------|
| Production base URL | `https://api.geomenow.com/v1` (not used by the mock) |
| Format | JSON, `Content-Type: application/json` |
| Auth | `Authorization: Bearer <access_token>` unless noted |
| Timestamps | ISO-8601 |
| Location | WGS84 `lat`, `lng` |
| Money | `{ "amount": number, "currency": "USD" \| "AED", "period"?: "month" }` |
| Distances | meters in API |
| Success envelope | `{ "data": ..., "meta"?: { ... } }` |
| Error envelope | `{ "error": { "code": string, "message": string, "details"?: object } }` |
| Empty lists | HTTP **200** + empty `data` — never 404 for “no results” |
| Pagination | `?cursor=&limit=` → `meta.next_cursor`, `meta.has_more` |

Fixture files also include `_endpoint` and `_http_status` for humans; the parser ignores those keys.

### Error codes

| HTTP | `error.code` |
|------|----------------|
| 400 | `validation_error` |
| 401 | `unauthorized`, `invalid_credentials`, `invalid_refresh_token` |
| 403 | `forbidden` |
| 404 | `not_found` |
| 409 | `conflict`, `email_already_exists` |
| 422 | `business_rule`, `terms_required`, slot taken |
| 429 | `rate_limited` |
| 500 | `internal_error` |
| 503 | `service_unavailable` |

---

## How the Android mock works

```
UI → ViewModel → UseCase → Repository → MockDataSource → MockApiService
                                                      → assets/mock/**.json
                                                      → MockCredentialStore (session)
```

| Knob | Behavior |
|------|----------|
| `MockResponseMode.SUCCESS` | `*.success.json` / `*.success.page1.json` |
| `MockResponseMode.EMPTY` | `*.empty.json` when present |
| `MockResponseMode.ERROR` | `*.error.json` |
| Cursor present | prefers `*.success.page2.json` |
| `MockScenarioConfig.arOutOfRange` | `ar/eligibility.success.out_of_range.json` |
| Latency | 500–1500 ms (`MockAssetReader`) |

Session mutations (login, save/unsave, preferences, new viewings) live in `MockCredentialStore` so Profile saved-count and Saved list stay consistent.

**Not mocked as HTTP:** Google Maps tiles (`MAPS_API_KEY`), live walking geometry (ORS/OSRM via `RouteRepository`), ARCore camera.

### Demo credentials

| Field | Value |
|-------|--------|
| Email | `nohagomaa@gmail.com` |
| Name (also accepted as login identifier) | `Noha Ali` |
| Password | `test@123` |

Seeded in `MockCredentialStore` and `assets/mock/auth/login.success.json`.

### Swap mock → real API

There is no Retrofit client in this tree yet.

1. Implement `GeoMeNowApi` / `GeoMeNowDataSource` with Retrofit (same methods / DTOs). Base URL: `https://api.geomenow.com/v1`.
2. **Most screens (Hilt):** `com.noha.geomenow.data.di.DataModule` — replace `MockDataSource(...)`.
3. **AR + map navigation:** `GeoMeNowContainer` — replace `val dataSource = mockDataSource`. Both graphs must change.
4. Repositories, use cases, and UI stay unchanged.
5. Keep envelopes, cursor pagination, and empty-list 200s identical.
6. Attach `Authorization: Bearer` from login/register. The in-app mock does not send tokens over HTTP.

The iOS `MockServer/` Node process is a **contract/Postman sidecar**. This Android app never calls `localhost:8080`.

---

## Screen → endpoint map

| Screen | Endpoints |
|--------|-----------|
| Onboarding 1–4 | `GET /content/onboarding` (optional; UI can be static) |
| Sign In | `POST /auth/login`, `POST /auth/oauth/{provider}` |
| Create Account | `POST /auth/register`, `POST /auth/oauth/{provider}` |
| Forgot Password | `POST /auth/password/forgot`, `POST /auth/password/reset` |
| Personalization / budget | `PUT /me/preferences`, `GET /properties/match-count` |
| Camera / VPS / AR Ready | `GET /ar/readiness`, `POST /ar/sessions`, `POST /devices/permissions` |
| Home | `GET /home/feed`, `GET /properties/nearby`, `GET /me/history` |
| Explore | `GET /properties/search`, `GET /searches/recent`, `GET /searches/saved` |
| Saved | `GET /me/saved-properties`, `PUT /me/saved-properties/{id}`, `DELETE /me/saved-properties/{id}` |
| Property Details | `GET /properties/{id}`, `GET /properties/{id}/nearby-pois`, `GET /properties/{id}/related` |
| AR View + sheet | `GET /ar/properties`, `GET /properties/{id}/preview`, `GET /ar/properties/{id}/eligibility` |
| AR not available | `GET /ar/properties/{id}/eligibility`, `GET /routing/estimate` |
| Map navigation | `POST /routing/directions`, `GET /properties/{id}/preview` |
| Messages | `GET /conversations`, `GET /viewings/upcoming`, `GET /ai/geochat/summary` |
| Agent chat | `GET /conversations/{id}`, `GET/POST /conversations/{id}/messages` |
| GeoChat AI | `POST /ai/geochat/sessions`, `POST/GET /ai/geochat/sessions/{id}/messages` |
| Schedule 1–3 | `GET /properties/{id}/viewing-availability`, `POST /viewings`, `GET /agents/{id}` |
| Confirmation | `GET /viewings/{id}` |
| Profile | `GET /me`, `PATCH /me`, `GET/PUT /me/preferences`, `POST /auth/logout` |

---

## Endpoint catalog

Auth required = Bearer unless **No**.

### Auth

| Method | Path | Auth | Notes |
|--------|------|------|-------|
| POST | `/auth/register` | No | 201 user+tokens. Errors: `validation_error`, `email_already_exists`, `terms_required` |
| POST | `/auth/login` | No | Body `{ identifier, password }`. 401 `invalid_credentials` |
| POST | `/auth/oauth/{provider}` | No | `apple` \| `google`. Body `{ id_token, nonce? }` |
| POST | `/auth/token/refresh` | No | Body `{ refresh_token }` |
| POST | `/auth/logout` | Yes | Body `{ refresh_token? }` → 204 |
| POST | `/auth/password/forgot` | No | 202 generic message |
| POST | `/auth/password/reset` | No | `{ token, new_password }` |

### Current user

| Method | Path | Notes |
|--------|------|-------|
| GET | `/me` | Profile + membership + locale |
| PATCH | `/me` | `{ full_name?, locale?, avatar_media_id? }` |
| POST | `/me/avatar` | `multipart/form-data` field `file` |
| GET / PUT | `/me/preferences` | modes, budget, areas, types, beds/baths |
| POST | `/devices/permissions` | `{ device_id, camera, location, notifications }` |
| GET / POST | `/me/history` | Paginated viewed listings; POST records a view |
| GET | `/me/ar-history` | Paginated AR sessions |
| GET | `/me/saved-properties` | Paginated. Empty = 200 `[]` |
| PUT | `/me/saved-properties/{id}` | Save |
| DELETE | `/me/saved-properties/{id}` | Unsave |

### Home & properties

| Method | Path | Query / body |
|--------|------|----------------|
| GET | `/home/feed` | `lat`, `lng`, `mode?` |
| GET | `/properties/search` | `q`, `mode`, `min_price`, `max_price`, `beds`, `radius_m`, `sort`, `cursor`, `limit` |
| GET | `/properties/nearby` | `lat`, `lng`, `radius_m=3000`, `limit` |
| GET | `/properties/match-count` | `lat?`, `lng?` |
| GET | `/properties/{id}` | `lat?`, `lng?` — full details |
| GET | `/properties/{id}/preview` | Compact card for AR/map sheets |
| GET | `/properties/{id}/nearby-pois` | Neighborhood POIs |
| GET | `/properties/{id}/related` | Paginated |
| POST | `/properties/{id}/share-link` | Share URL |
| GET | `/properties/{id}/viewing-availability` | `from?`, `to?` |

### Saved searches

| Method | Path |
|--------|------|
| GET | `/searches/recent` |
| GET | `/searches/saved` |
| POST | `/searches/saved` |
| DELETE | `/searches/saved/{id}` |

### AR

| Method | Path | Notes |
|--------|------|-------|
| GET | `/ar/readiness` | `lat`, `lng` |
| POST | `/ar/sessions` | Creates discovery session |
| GET | `/ar/properties` | `session_id`, `lat`, `lng`, `radius_m=500` |
| GET | `/ar/properties/{id}/eligibility` | Gate before property-scoped AR |
| POST | `/ar/vps/scans` | VPS progress |

### Routing (contract)

Live Android navigation uses ORS/OSRM for geometry. Fixtures exist for demos/errors.

| Method | Path |
|--------|------|
| GET | `/routing/estimate?origin_lat=&origin_lng=&property_id=` |
| POST | `/routing/directions` body `{ origin, destination \| property_id, mode: "walk" }` |

### Messaging & AI

| Method | Path |
|--------|------|
| GET | `/conversations` | `cursor?`, `q?` |
| POST | `/conversations` | `{ property_id, agent_id? }` |
| GET | `/conversations/{id}` | |
| GET / POST | `/conversations/{id}/messages` | POST `{ text?, client_message_id, attachment_ids? }` |
| POST | `/conversations/{id}/attachments` | multipart |
| POST | `/conversations/{id}/read` | `{ last_read_message_id }` |
| GET | `/ai/geochat/summary` | Inbox promo |
| POST | `/ai/geochat/sessions` | |
| POST / GET | `/ai/geochat/sessions/{id}/messages` | |
| POST | `/ai/geochat/sessions/{id}/actions` | Structured actions (open property, schedule) |
| POST | `/ai/suggestions/viewing-notes` | Schedule step 2 chips |

### Viewings & agents

| Method | Path |
|--------|------|
| POST | `/viewings` | Idempotency-Key recommended. 201 appointment |
| GET | `/viewings/upcoming` | Messages home cards |
| GET | `/viewings/{id}` | Confirmation dialog |
| POST | `/viewings/{id}/reschedule` | |
| POST | `/viewings/{id}/cancel` | |
| GET | `/agents/{id}` | |

### Content, support, notifications

| Method | Path | Auth |
|--------|------|------|
| GET | `/content/onboarding` | No |
| GET | `/content/faqs` | Optional |
| GET | `/content/legal/{doc}` | No — `terms` \| `privacy` |
| POST | `/support/tickets` | Yes |
| GET | `/notifications` | Yes, paginated |

### Realtime (specified, not implemented in Android mock)

| Channel | Purpose |
|---------|---------|
| `WSS /realtime?token=` | Chat + viewing status |
| `WSS /ai/geochat/sessions/{id}/stream` | Token stream |
| FCM / APNs | Viewing confirmed, new message |

---

## Shared models

### PropertySummary

```json
{
  "id": "p_riverside_apartment",
  "title": "Riverside Apartment",
  "address": "124 Water St, Downtown",
  "lat": 30.01487,
  "lng": 31.20964,
  "distance_m": 210,
  "price": { "amount": 2400, "currency": "USD", "period": "month" },
  "beds": 2,
  "baths": 1,
  "sqft": 860,
  "floor": 14,
  "property_type": "apartment",
  "badges": ["ar_ready", "verified"],
  "ai_match_percent": 92,
  "thumbnail_url": "https://cdn.geomenow.com/properties/riverside/hero.jpg",
  "is_saved": true
}
```

`badges`: `ar_ready` | `verified` | `new` | `open_house`  
`property_type`: `apartment` | `condo` | `townhouse` | `house` | `loft` | `commercial`

### Preferences

```json
{
  "transaction_modes": ["rent"],
  "budget": { "min": 1500, "max": 4500, "currency": "USD", "period": "month" },
  "preferred_areas": ["Downtown", "Near me"],
  "property_types": ["apartment"],
  "interests": ["Family friendly"],
  "beds_min": 1,
  "baths_min": 1
}
```

### Create viewing

```json
{
  "property_id": "p_marina_tower",
  "slot_start": "2026-07-22T10:00:00+04:00",
  "duration_minutes": 45,
  "type": "in_person",
  "note": "Please show parking and amenities."
}
```

`type`: `in_person` | `virtual`  
`status`: `requested` | `confirmed` | `cancelled` | `completed`

---

## Fixture layout

All files live under `app/src/main/assets/mock/`:

```
auth/  me/  home/  properties/  searches/  ar/  routing/
conversations/  ai/  viewings/  agents/  content/
support/  devices/  notifications/
```

Naming: `{resource}.success.json`, `.empty.json`, `.error.json`, `.success.page1.json`, `.success.page2.json`.

---

## Seed data (debug)

| ID | What |
|----|------|
| `p_riverside_apartment` | Riverside Apartment — default listing |
| `p_marina_tower` | Marina Tower — schedule flow |
| `p_maple` / `p_garden` | Nearby / related |
| `c_lumina` | Sarah · Lumina conversation |
| `c_riverside` | James · Riverside conversation |
| `a_james_hartwell` | Assigned agent |
| `v_marina_001` | Sample requested viewing |

Login uses credentials stored by register, or the seeded demo account in `MockCredentialStore`.

---

## Platform status

| Platform | Mock layer |
|----------|------------|
| Android (this repo) | In-app `MockApiService` + `assets/mock/` |
| iOS (`GeoMeNow_iOS4.0`) | In-app `MockNetworkLayer` + `Resources/Mock/` (same fixture names). Node `MockServer/` is for Postman only. |
