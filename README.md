# Salamisim: Pinoy Memories

A storytelling web app for Filipino nostalgia. Users pin personal memories to real places in the
Philippines on a map, attach old photos, and read other people's memories near a location.
The places may or may not still exist.

School project for IT317/CSIT321, Cebu Institute of Technology - University.
By Levi Ray T. Caaway.

## Features

- Login with a Google account
- Story map (Philippines only): click the map to pin a memory, click a marker to read the stories there
- "Use my location" to find memories within 5 km
- Dashboard with nearby memories, my pinned stories, saved pins and recently pinned memories
- Profile page: change username, see my contributions and saved pins
- Save other people's memories as pins
- Photo upload (JPG, PNG, WEBP, max 5 MB, up to 5 photos per memory)
- Filter that blocks ads and promotional posts

## Tech stack

- Backend: Spring Boot (Java 17, Maven), Spring Data JPA, MySQL 8
- Frontend: React + Vite, Leaflet with OpenStreetMap tiles, Google Sign-In
- Tests: JUnit 5, MockMvc, H2 in-memory database

## How to run

### 1. Database

Create the database in MySQL:

```sql
CREATE DATABASE salamisim_db;
```

The tables are created automatically when the backend starts (`ddl-auto=update`).

The MySQL password is read from an environment variable so it is not saved in the code.
On Windows (PowerShell):

```
setx DB_PASSWORD "your mysql password"
```

Then open a new terminal (or restart IntelliJ) so it picks up the variable.

### 2. Google login

In Google Cloud Console, under APIs & Services > Credentials, the OAuth client must have these
Authorized JavaScript origins:

- http://localhost:5173
- http://localhost:5174

The client ID is in `src/main/resources/application.properties` (`google.client-id`) and in
`frontend/.env` (`VITE_GOOGLE_CLIENT_ID`). If you use your own client ID, change it in both places.

### 3. Backend

```
./mvnw spring-boot:run
```

Runs on http://localhost:8080. Uploaded photos are saved in the `uploads/` folder.

### 4. Frontend

```
cd frontend
npm install
npm run dev
```

Open http://localhost:5173 (Vite uses 5174 if 5173 is taken).

## Running the tests

```
./mvnw test
```

The tests use an H2 in-memory database, so MySQL does not need to be running. Google login is
faked in the tests, so no internet is needed either.

## API overview

| Method | URL | What it does |
|---|---|---|
| POST | /api/auth/google | Log in with the Google id token |
| GET | /api/auth/me | Current logged in user |
| POST | /api/auth/logout | Log out |
| GET | /api/users/{id} | Public user info (no email) |
| PUT | /api/users/me/username | Change my username |
| GET | /api/locations | All places, or `?search=name` |
| GET | /api/locations/nearby | Places near `lat`, `lng` (`radiusKm`, default 5) |
| POST | /api/locations | Add a place |
| GET | /api/memories | All memories, or `?authorId=` / `?locationId=` |
| GET | /api/memories/nearby | Memories near `lat`, `lng` |
| GET | /api/memories/mine | My memories |
| GET | /api/memories/saved | My saved pins |
| GET | /api/memories/recent | 10 newest memories |
| POST | /api/memories | Add a memory to an existing place |
| POST | /api/memories/pin | Add a new place and memory together |
| PUT / DELETE | /api/memories/{id} | Edit or delete my memory |
| POST / DELETE | /api/memories/{id}/save | Save or unsave a pin |
| POST | /api/photos | Upload a photo (`memoryId`, `file`) |
| DELETE | /api/photos/{id} | Delete a photo |

Adding, editing and deleting need a login. Only the author can edit or delete a memory and its photos.

## How the ad filter works

`PromoFilterService` gives points for things that look like ads: selling phrases in English and
Tagalog ("for sale", "order now", "PM for price", "pabili", ...) are 2 points each, a link is 3,
a phone number is 3, a price is 2, "!!!" is 1 and mostly capital letters is 1. A memory with
4 points or more is rejected. One word alone, like "sale" in a real story, is not enough to block it.

## Not done yet

- Automatic face blurring on uploaded photos (the `facesBlurred` field is ready but always false for now)
- Facebook sharing of stories
- Mobile app
- Loading only the markers that are on screen (right now the map loads all memories)
