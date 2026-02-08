# Google Maps Integration – Interview Notes

This document describes how we integrated **Google Maps JavaScript API** into the Car Service project so users can see **nearby vendor locations as pins** on a map. Use it to explain the feature in an interview.

---

## 1. What We Built

- **Feature:** A “Find Nearby” page where users (guests and customers) see a map with **vendor service centres** marked as **pins (markers)**.
- **User flow:** User opens “Find Nearby” → map loads → pins show vendor locations → clicking a pin opens an **info window** with name, address, and contact.
- **Tech:** Backend (Spring Boot) exposes vendor locations; frontend (React) loads Google Maps, fetches vendors, and renders markers.

---

## 2. Why This Approach

- **Backend stores coordinates:** We added `latitude` and `longitude` to the Vendor entity so we can place pins without calling Geocoding on every page load.
- **Public API for map:** Map data is served from a **public** endpoint (no login) so the “Find Nearby” page works for everyone.
- **Frontend loads Maps once:** We load the Google Maps script **dynamically** in the React component using the API key from environment variables, so the key is not hardcoded and works with Create React App’s env handling.

---

## 3. Backend Changes

### 3.1 Data Model

- **Vendor entity** (`Vendor.java`): Added nullable `latitude` and `longitude` (Double).
- **Database:** `vendor` table has `latitude` and `longitude` columns (in `schema.sql`); existing DBs can use the migration script in `db/migration/add_vendor_lat_lng.sql`.
- **VendorDTO:** Added `latitude` and `longitude` so the API can return coordinates to the frontend.

### 3.2 API Endpoint

- **URL:** `GET /api/home/vendors/map`
- **Controller:** `HomeController` (under `/home`, which is permitted for all users in Spring Security).
- **Response:** List of vendors with `id`, `name`, `address`, `contact`, `latitude`, `longitude` (wrapped in the existing `ApiResponse` format).
- **Why under `/home`:** So the map works without authentication; customers and guests can see nearby vendors before logging in.

### 3.3 Sample Data

- In `data.sql`, the seed vendor is given Mumbai coordinates (e.g. 19.076, 72.8777) so at least one pin appears on the map by default.

---

## 4. Frontend Changes

### 4.1 Google Maps Script Loading

- We **do not** add the script in `index.html`. We load it **inside the map component** so:
  - The script is only requested when the user opens the Find Nearby page.
  - The API key comes from `process.env.REACT_APP_GOOGLE_MAPS_API_KEY` (set in `.env`), so it is not committed and can differ per environment.
- **How:** A small helper creates a `<script>` tag with  
  `https://maps.googleapis.com/maps/api/js?key=${apiKey}&libraries=places`, appends it to `document.head`, and returns a Promise that resolves on `onload`. We use this Promise before initialising the map.

### 4.2 Map Component (`VendorMap.js`)

- **State:** `vendors` (from API), `loading`, `error`, `mapReady` (true once the map instance is created).
- **Refs:** One ref for the map container `<div>`, one for the map instance, one for the list of markers (so we can clear them when data changes).
- **Effects:**
  1. **Fetch vendors:** On mount, `fetch(API_URL + "/home/vendors/map")`, parse JSON, read `data.data` (list of vendors), and set `vendors`. Handle errors and loading.
  2. **Load Maps and create map:** When the API key exists and the container ref is set, load the Google Maps script, then create `new window.google.maps.Map(containerRef.current, { center, zoom, ... })` and set `mapReady`.
  3. **Markers:** When `mapReady` is true and `vendors` is set, filter vendors that have valid `latitude` and `longitude`, create a `google.maps.Marker` for each, add a click listener that opens an `InfoWindow` with name, address, and contact (HTML escaped). Use `LatLngBounds` and `fitBounds` so all pins are visible; if only one vendor, set a fixed zoom.
- **Security:** User-supplied text in the info window is escaped to avoid XSS (we use a small `escapeHtml` helper).
- **Edge cases:** If no API key, show a clear message. If no vendors or no coordinates, show an empty state or keep default centre/zoom.

### 4.3 Routing and Navigation

- Route: `/find-nearby` → `VendorMap` component.
- “Find Nearby” link added to the main nav for **guests** (common board) and **customers** (customer board).

---

## 5. Configuration (API Key)

- **Getting the key:** Google Cloud Console → APIs & Services → Credentials → Create API key; enable **Maps JavaScript API** (and optionally Geocoding if we add address→coordinates later).
- **Frontend:** In the project root, `.env` contains  
  `REACT_APP_GOOGLE_MAPS_API_KEY=your_key_here`  
  and is in `.gitignore` so the key is not committed.
- **Restrictions (recommended):** In the Cloud Console, restrict the key by **HTTP referrer** (e.g. `localhost:*` for dev, production domain for prod) to avoid misuse if the key is ever exposed.

---

## 6. Flow Summary (Interview Talking Points)

1. **User** opens “Find Nearby” → React renders `VendorMap`.
2. **VendorMap** requests vendor list from `GET /api/home/vendors/map` (no auth).
3. **Backend** reads vendors from DB, maps to DTOs with `id`, `name`, `address`, `contact`, `latitude`, `longitude`, returns JSON.
4. **Frontend** loads the Google Maps script with the key from env, then creates the map in the container ref.
5. When **map is ready** and **vendors** are loaded, frontend creates one **Marker** per vendor with valid lat/lng, and **InfoWindow** on click.
6. Map **bounds** are adjusted so all markers are visible (or default centre/zoom if none).

---

## 7. Possible Extensions (If Asked)

- **Vendor profile:** Let vendors set their location (lat/lng or “pick on map”) and save via existing vendor update API.
- **Geocoding:** If we only have address, use Google Geocoding API (backend or frontend) to get lat/lng and store in DB.
- **“Near me”:** Use browser geolocation (`navigator.geolocation`), pass user’s lat/lng to backend, filter vendors by radius (e.g. Haversine in SQL or in memory) and return only nearby ones.
- **Clustering:** For many vendors, use a library (e.g. `@googlemaps/markerclusterer`) to cluster pins at low zoom levels.

---

## 8. Files Touched (Quick Reference)

| Layer    | File / Location |
|----------|------------------|
| Backend  | `Vendor.java` (lat/lng fields), `VendorDTO.java`, `schema.sql`, `data.sql`, `HomeController.java` (`GET /home/vendors/map`), `db/migration/add_vendor_lat_lng.sql` |
| Frontend | `VendorMap.js`, `VendorMap.css`, `App.js` (route + nav), `.env` / `.env.example`, `README` (setup note) |

You can say: *“We added latitude and longitude to the Vendor entity and a public REST endpoint that returns vendors with coordinates. On the frontend, we load the Google Maps script dynamically with an env-based API key, fetch that endpoint, and render a map with markers and info windows for each vendor. The API key is kept in `.env` and not committed.”*
