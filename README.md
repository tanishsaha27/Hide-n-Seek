# Hide n Seek

> A real-world, location-based multiplayer hide-and-seek game with live GPS updates, dynamic safe zones, and real-time gameplay.

**Project status:** Phase 1 complete; Phase 2 game-engine implementation in progress.  
**Initial platform:** Android / iOS  
**Backend:** Java + Spring Boot  
**Architecture:** Modular monolith

---

## Table of Contents

- [Overview](#overview)
- [How the Game Works](#how-the-game-works)
- [MVP Scope](#mvp-scope)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Backend Modules](#backend-modules)
- [Game Rules and Match Lifecycle](#game-rules-and-match-lifecycle)
- [Safe-Zone System](#safe-zone-system)
- [Location and Real-Time Communication](#location-and-real-time-communication)
- [Data Model](#data-model)
- [API Overview](#api-overview)
- [Security, Privacy, and Physical Safety](#security-privacy-and-physical-safety)
- [Repository Structure](#repository-structure)
- [Development Roadmap](#development-roadmap)
- [Team Responsibilities](#team-responsibilities)
- [Non-Functional Requirements](#non-functional-requirements)
- [Contributing](#contributing)
- [Project Status](#project-status)

---

## Overview

**Hide n Seek** is a location-based multiplayer game that brings the classic game of hide-and-seek into the real world.

Players join a private game room, receive randomly assigned roles, and compete inside a geographically defined play area. One player becomes the **Seeker**, while the remaining players become **Hiders**. Hiders try to survive without being caught; the Seeker tries to find and eliminate them.

The playable area gradually shrinks and can shift to a new position within the existing boundary. This forces players to move and prevents them from staying in one place for the entire match.

The application combines:

- Mobile map rendering and GPS location services.
- A Java-based server-authoritative game engine.
- Real-time communication using WebSockets.
- Geospatial calculations for safe-zone and location validation.
- Multiplayer room and match management.

> **Important:** Authentication, JWT authorization, database migrations, private-room lobby APIs, the initial match lifecycle, authenticated WebSocket location ingestion, and QR-token catch validation are implemented in the backend. Physical-device testing, map integration, and reliability hardening remain in progress.

## How the Game Works

1. A player creates a private room and shares its invite code with friends.
2. At least four players join the room and mark themselves ready.
3. The host starts the match.
4. The server randomly selects one player as the Seeker. Everyone else becomes a Hider.
5. The game creates an approved play area and an initial safe zone.
6. Hiders receive a preparation period to find hiding places.
7. The seeking phase begins. Players share location updates with the game server.
8. The safe zone shrinks at configured intervals and may move within the previous zone.
9. Players who remain outside the safe zone after the configured validation and grace period are eliminated.
10. The Seeker wins by eliminating every Hider. The surviving Hider or Hiders win if the match timer expires first.

### Player Roles

| Role | Objective | Information available |
|---|---|---|
| **Seeker** | Find and tag all Hiders before time expires. | Own location, Seeker location, and server-generated proximity hints. Exact Hider coordinates are hidden. |
| **Hider** | Avoid being tagged and survive inside the safe zone. | Own location, Seeker location, and permitted teammate location updates. |

The server controls role assignment and applies recipient-specific location visibility rules. A mobile client cannot choose its own role or decide the result of a match.

## MVP Scope

### Included in the initial release

- User registration and login.
- Private rooms with unique invite codes.
- Configurable room capacity, initially 4–8 players.
- Ready-up system and host-controlled match start.
- Random Seeker assignment.
- Hider and Seeker gameplay interfaces.
- GPS collection during an active match, subject to permission.
- Live location updates through WebSockets.
- Map display with player markers and safe-zone overlays.
- Circular safe-zone generation, shrinking, and constrained movement.
- Server-side location and zone validation.
- Tag request and confirmation flow.
- Player elimination and match results.
- Basic disconnect and reconnect handling.

### Not included in the first release

- Public matchmaking.
- Voice chat.
- In-game purchases or monetization.
- Global leaderboards.
- Spectator mode.
- AI-based cheating detection.
- Multiple backend microservices.
- Photorealistic 3D map rendering.
- Complex terrain-aware or polygon-based gameplay zones.

These may be considered after the core game is playable and tested.

## Technology Stack

| Area | Proposed technology | Responsibility |
|---|---|---|
| Mobile application | Flutter | Cross-platform player experience |
| Backend language | Java 21 | Game and application logic |
| Backend framework | Spring Boot 3.x | REST APIs, dependency injection, security, and application services |
| API communication | REST | Authentication, rooms, match snapshots, and results |
| Real-time communication | Spring WebSocket | Live game events and location updates |
| Authentication | Spring Security + JWT | Authentication and endpoint authorization |
| Primary database | PostgreSQL | Users, rooms, matches, results, and durable game data |
| Geospatial database | PostGIS | Geographic queries and approved play-area validation |
| Live-state storage | In-memory implementation initially; Redis later | Current match state, presence, and latest player positions |
| Map rendering | Mapbox Maps SDK for Flutter (proposed) | Base map, markers, camera, and safe-zone visualization |
| Device location | Flutter Geolocator (proposed) | GPS position and accuracy information |
| Build tool | Maven | Backend dependency and build management |
| Containerization | Docker | Reproducible local and deployment environments |
| Version control | Git + GitHub | Source control and collaboration |

**Mapping provider decision:** Mapbox is the proposed starting point because of its styling and 3D building capabilities. Before committing to it, the team should test map and building coverage in the intended play areas, review current pricing and terms, and compare it with Google Maps and MapLibre. The map SDK renders the map; it does not own or enforce the game's rules.

## System Architecture

Hide n Seek will begin as a **modular monolith**: one Spring Boot deployment containing distinct application modules with clear responsibilities. This keeps the initial system manageable while preserving boundaries that can be maintained as the project grows.

```text
                 MOBILE CLIENTS
        ┌──────────┬──────────┬──────────┐
        │ Player 1 │ Player 2 │ Player N │
        └──────────┴──────────┴──────────┘
                     │
              HTTPS REST + WSS
                     │
        ┌──────────────────────────────┐
        │       SPRING BOOT API        │
        │                              │
        │ Authentication               │
        │ User Management              │
        │ Room Management              │
        │ Match Management             │
        │ Game Engine                  │
        │ Location Management          │
        │ Zone Management              │
        │ Elimination                  │
        │ Real-Time Messaging          │
        └──────────────────────────────┘
                 │             │
                 │             │
        ┌────────▼──────┐  ┌───▼────────────────┐
        │ PostgreSQL    │  │ Live State Store   │
        │ + PostGIS     │  │ In-memory initially│
        │ Durable data  │  │ Redis later        │
        └───────────────┘  └────────────────────┘

        Flutter client integrates with the map SDK
        and the device's location services.
```

### Architectural principles

- **Server-authoritative gameplay:** The backend validates roles, state transitions, tags, safe zones, and eliminations.
- **Client-side presentation:** The mobile client renders the map and game UI but cannot determine authoritative game outcomes.
- **Module boundaries:** Each backend module owns a defined part of the domain.
- **Durable versus ephemeral state:** PostgreSQL stores durable records; the live-state store holds rapidly changing match data.
- **Privacy by design:** Location information is filtered for each recipient before being sent.
- **Start simple:** One backend instance and an in-memory live-state implementation are sufficient for the first prototype. Redis and distributed coordination can be introduced when needed.

## Backend Modules

| Module | Main responsibility | Example components |
|---|---|---|
| `auth` | Registration, login, token handling, and authentication | `AuthController`, `AuthService`, `JwtService` |
| `user` | Player profile management | `UserController`, `UserService`, `UserRepository` |
| `room` | Lobby creation, joining, leaving, readiness, and invite codes | `RoomController`, `RoomService`, `InviteCodeGenerator` |
| `match` | Match creation, lifecycle, participant snapshots, and results | `MatchService`, `MatchCoordinator`, `RoleAssignmentService` |
| `game` | Game rules and coordination of gameplay actions | `GameEngine`, `GameRuleValidator`, `MatchStateManager` |
| `location` | Incoming GPS processing and validation | `LocationService`, `LocationValidator` |
| `zone` | Initial zone creation, shrinking, and movement | `ZoneService`, `ZoneGenerator`, `ZoneValidator` |
| `elimination` | Tag processing and zone-based eliminations | `EliminationService`, `EliminationValidator` |
| `realtime` | WebSocket connections, event routing, and recipient filtering | `WebSocketConfig`, `GameEventPublisher`, `PlayerVisibilityPolicy` |
| `common` | Shared configuration, errors, and utilities | Exception handlers, common DTOs, configuration |

## Game Rules and Match Lifecycle

### Initial configuration

| Setting | Initial proposal |
|---|---:|
| Minimum players | 4 |
| Maximum players | 8 |
| Seekers per match | 1 |
| Hiding phase | 120 seconds |
| First zone activation | 180 seconds after seeking begins |
| Later zone phases | Every 180 seconds (configurable) |
| Hider reconnect window | 60 seconds |
| Seeker reconnect window | 60 seconds |
| Outside-zone grace period | 30 seconds |
| GPS update interval | Approximately every 3 seconds while actively playing |
| Suggested tag proximity | 15 metres, subject to device accuracy and playtesting |

These values are starting defaults for testing, not final balancing decisions. They should be configurable rather than embedded throughout the codebase.

### Match states

```text
COUNTDOWN
    │
    ▼
  HIDING
    │
    ▼
  SEEKING ───────────────┐
    │                    │
    │ zone phases        │ valid game events
    │ and eliminations   │ continue
    │                    │
    └────────────────────┘
    │
    ├── All Hiders eliminated ──► FINISHED (Seeker wins)
    │
    └── Match timer expires ────► FINISHED (Hiders win)

An active match may enter PAUSED for supported interruptions.
A match may enter CANCELLED if it cannot safely resume.
```

Suggested enums:

```java
public enum MatchStatus {
    COUNTDOWN,
    HIDING,
    SEEKING,
    PAUSED,
    FINISHED,
    CANCELLED
}

public enum PlayerRole {
    SEEKER,
    HIDER
}

public enum PlayerStatus {
    ACTIVE,
    DISCONNECTED,
    ELIMINATED,
    LEFT
}
```

Zone shrinking is a timed activity during the `SEEKING` state; it is not a separate match state. All state transitions must be validated by the backend.

### Winning conditions

- **Seeker victory:** Every Hider has been eliminated before the match timer expires.
- **Hider victory:** At least one Hider remains active when the match timer expires.
- **Cancellation:** The server cancels a match that cannot safely continue, such as when the Seeker does not reconnect within the configured window.

The exact policy for voluntary exits, host disconnects, and insufficient players should be finalized before implementation.

## Safe-Zone System

### Zone representation

The initial MVP uses a circular zone represented by:

```java
public record ZoneCircle(
    double centerLatitude,
    double centerLongitude,
    double radiusMeters,
    int phaseNumber
) {}
```

The backend stores and validates the authoritative center and radius. The mobile client draws the zone on the map.

### Shrinking and movement

For a previous circle with radius `R_old` and a new circle with radius `R_new`, the new circle must be fully contained inside the previous circle:

```text
distance(oldCenter, newCenter) + R_new <= R_old
```

Therefore, the maximum permitted center displacement is:

```text
maximumDisplacement = R_old - R_new
```

A random candidate can be generated using a random direction and a uniformly distributed distance within the permitted disk:

```java
double angle = random.nextDouble() * 2.0 * Math.PI;
double distance = maximumDisplacement * Math.sqrt(random.nextDouble());
```

A geodesic destination-point calculation must convert the distance and angle into a new latitude/longitude. Each candidate must then be checked against the previous zone and the approved play-area boundary. Candidate generation must have a retry limit. If no valid candidate is found, the system should use a safe fallback, such as keeping the previous center while reducing the radius.

### Illustrative zone schedule

| Phase | Radius | Activation |
|---|---:|---|
| 1 | 600 m | Match zone created |
| 2 | 400 m | 3 minutes after seeking starts |
| 3 | 200 m | 6 minutes after seeking starts |
| 4 | 80 m | 9 minutes after seeking starts |

The host-selected play area must be validated against an approved geographic boundary. A generated zone must not extend beyond that boundary.

### Player-in-zone validation

For a circular zone, the backend calculates the geodesic distance between the player's latest valid position and the zone center. A simple geometric check is:

```text
distance(playerPosition, zoneCenter) <= zoneRadius
```

GPS is noisy, so one reading must not immediately eliminate a player. The implementation should:

1. Reject malformed, stale, or out-of-order location updates.
2. Consider the reported GPS accuracy.
3. Apply the configured transition grace period after a zone change.
4. Require multiple reliable outside observations over a minimum time window.
5. Treat uncertain readings as uncertain, not automatically outside.
6. Eliminate only after the server's configured validation conditions are met.

One conservative outside test is:

```text
distance(playerPosition, zoneCenter) - reportedAccuracy > zoneRadius
```

PostGIS can be used for geographic and approved-area operations. Boundary semantics must be explicit and tested.

## Location and Real-Time Communication

### Location update flow

```text
Device GPS
    │
    ▼
Flutter location service
    │
    ▼
Authenticated WebSocket message
    │
    ▼
Spring Boot authentication and membership checks
    │
    ▼
Location validation
    │
    ▼
Live-state store
    │
    ├── Safe-zone evaluation
    ├── Proximity calculation
    └── Recipient-specific visibility filtering
             │
             ▼
      Authorized game events
```

### Location payload

An illustrative client message:

```json
{
  "type": "LOCATION_UPDATE",
  "matchId": "<match-uuid>",
  "payload": {
    "latitude": 22.975,
    "longitude": 88.434,
    "accuracyMeters": 8.5,
    "capturedAt": "2026-11-29T12:00:00Z",
    "sequence": 108
  }
}
```

The authenticated user ID must be derived from the server's security context, not trusted from a client-supplied field. The server must verify that the sender belongs to the match and is allowed to send the event.

### WebSocket events

**Client to server**

| Event | Purpose |
|---|---|
| `JOIN_MATCH` | Join the real-time match session |
| `LOCATION_UPDATE` | Submit a GPS update |
| `HEARTBEAT` | Maintain connection presence |
| `TAG_ATTEMPT` | Request a tag |
| `TAG_RESPONSE` | Accept or reject a tag request |
| `RECONNECT` | Resume an existing match session |

**Server to client**

| Event | Purpose |
|---|---|
| `MATCH_STATE_SNAPSHOT` | Current authorized match snapshot |
| `ROLE_ASSIGNED` | Notify the assigned role |
| `MATCH_STARTED` | Notify that gameplay has started |
| `PLAYER_LOCATION_UPDATED` | Send an authorized position update |
| `ZONE_UPDATED` | Publish the next safe-zone definition and activation time |
| `ZONE_WARNING` | Warn a player about zone status |
| `PROXIMITY_HINT` | Send a Seeker-facing proximity clue |
| `TAG_REQUESTED` | Notify a Hider of a tag request |
| `PLAYER_ELIMINATED` | Publish an elimination event |
| `MATCH_PAUSED` | Notify participants of a pause |
| `MATCH_RESUMED` | Notify participants that gameplay resumed |
| `MATCH_ENDED` | Publish the final match result |

Every message should use a consistent envelope containing an event ID, event type, match ID, server timestamp, and payload. Message delivery must be recipient-aware. Exact Hider coordinates must never be published to the Seeker.

### Tagging flow

For the MVP, a tag is a Seeker-initiated request followed by Hider confirmation:

1. The Seeker selects a Hider and sends `TAG_ATTEMPT`.
2. The server verifies that both players are active in the same match.
3. The server checks recent location validity and configured proximity requirements.
4. The target receives a confirmation request.
5. The target accepts or rejects the request.
6. The server validates the response and applies the result exactly once.

GPS proximity alone is not reliable proof of physical contact. A future version may add a short-lived QR-based tagging mechanism.

## Data Model

The initial persistent domain model contains the following entities:

| Entity | Important fields | Purpose |
|---|---|---|
| `User` | `id`, `username`, `email`, `passwordHash`, `createdAt` | Account and player identity |
| `GameRoom` | `id`, `inviteCode`, `hostId`, `status`, `maxPlayers`, `createdAt` | Lobby and room configuration |
| `RoomMember` | `id`, `roomId`, `userId`, `ready`, `joinedAt` | Room membership and readiness |
| `Match` | `id`, `roomId`, `status`, `startedAt`, `endedAt`, `winnerRole` | One game session |
| `MatchPlayer` | `id`, `matchId`, `userId`, `role`, `status`, `eliminatedAt` | Match-specific player role and status |
| `ZonePhase` | `id`, `matchId`, `phaseNumber`, `center`, `radiusMeters`, `scheduledAt`, `activatedAt` | Safe-zone history and schedule |
| `MatchResult` | `id`, `matchId`, `winnerUserId`, `winnerRole`, `duration`, `completedAt` | Final match result |

### Relationships

- A `User` can belong to many rooms through `RoomMember`.
- A `GameRoom` has many `RoomMember` records.
- A `GameRoom` can have multiple matches over time.
- A `Match` has many `MatchPlayer` records.
- A `Match` has multiple `ZonePhase` records.
- A completed `Match` has one `MatchResult`.

### Important constraints

- `User.email` and `User.username` must be unique.
- `GameRoom.inviteCode` must be unique.
- `(roomId, userId)` must be unique in `RoomMember`.
- `(matchId, userId)` must be unique in `MatchPlayer`.
- `(matchId, phaseNumber)` must be unique in `ZonePhase`.
- A started match has exactly one Seeker.
- A player has exactly one role within a match.
- Only one match may be active in a room at a time.

### Live player location

Latest player positions are ephemeral live state in the initial design, not permanent GPS history. A location value can be represented as:

```java
public record PlayerLocation(
    UUID playerId,
    UUID matchId,
    double latitude,
    double longitude,
    double accuracyMeters,
    Instant capturedAt,
    long sequence
) {}
```

The live-state abstraction should support saving, retrieving, and removing the latest position. A Redis-backed implementation can replace the initial in-memory implementation later.

## API Overview

All REST endpoints use the `/api/v1` prefix.

### Authentication

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/auth/register` | Register a user |
| `POST` | `/auth/login` | Authenticate a user |
| `GET` | `/users/me` | Get the authenticated user's profile |

### Rooms

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/rooms` | Create a room |
| `POST` | `/rooms/join` | Join using an invite code |
| `GET` | `/rooms/{roomId}` | Get room information |
| `POST` | `/rooms/{roomId}/ready` | Set readiness |
| `POST` | `/rooms/{roomId}/start` | Start a match |
| `POST` | `/rooms/{roomId}/leave` | Leave a room |

### Matches

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/matches/{matchId}` | Get an authorized match snapshot |
| `POST` | `/matches/{matchId}/leave` | Leave an active match |
| `GET` | `/matches/{matchId}/players` | Get authorized participant information |
| `GET` | `/matches/{matchId}/results` | Get the match result |

Location updates and live gameplay commands are delivered over the authenticated WebSocket connection rather than frequent REST polling.

### REST response convention

Successful responses should use a consistent shape:

```json
{
  "success": true,
  "message": "Room created successfully",
  "data": {
    "roomId": "<room-uuid>",
    "inviteCode": "<invite-code>"
  },
  "timestamp": "2026-11-29T12:00:00Z"
}
```

Errors should use appropriate HTTP status codes and a consistent error structure. The exact DTO schemas and validation rules will be finalized in the API contract before implementation.

## Security, Privacy, and Physical Safety

Hide n Seek uses real-world location data. Location privacy and participant safety are core product requirements, not optional enhancements.

### Security requirements

- Require authentication for protected REST endpoints and WebSocket connections.
- Derive player identity from the authenticated session.
- Verify room membership, match membership, role, and match state for every relevant action.
- Never trust client-supplied role, player identity, or elimination decisions.
- Filter location updates for each recipient.
- Use password hashing; never store plain-text passwords.
- Keep secret credentials out of source control and mobile client code.
- Make state-changing operations idempotent where duplicate delivery is possible.

### Location privacy

- Explain why location is needed and request permission before collecting it.
- Collect game location only during an explicitly joined, active match.
- Show a clear tracking indicator and provide an immediate leave/stop option.
- Stop game-related tracking when a player leaves or the match ends.
- Avoid retaining detailed location trails unnecessarily.
- Remove temporary live location data when it is no longer needed.
- Never reveal exact Hider coordinates to the Seeker.

### Physical safety

- Use approved play areas, preferably venues where players have permission to play.
- Validate the playable boundary before generating a match zone.
- Do not allow play areas to include roads, railway tracks, restricted property, construction sites, or other hazardous locations.
- Provide an obvious emergency exit or pause/leave control.
- Do not encourage trespassing, running into traffic, or entering unsafe locations.
- Test the game in a controlled environment before public release.

The eventual public release must be reviewed against applicable privacy, location-permission, platform-store, and data-protection requirements in the regions where it is offered.

## Repository Structure

The project is expected to use two repositories: one for the backend and one for the mobile application.

### Backend — `hide-n-seek-backend`

```text
hide-n-seek-backend/
├── src/
│   ├── main/
│   │   ├── java/com/example/hidenseek/
│   │   │   ├── auth/
│   │   │   ├── user/
│   │   │   ├── room/
│   │   │   ├── match/
│   │   │   ├── game/
│   │   │   ├── location/
│   │   │   ├── zone/
│   │   │   ├── elimination/
│   │   │   ├── realtime/
│   │   │   └── common/
│   │   └── resources/
│   └── test/
├── pom.xml
├── Dockerfile
└── README.md
```

Use a valid Java package such as `com.example.hidenseek` when creating the backend project.

### Mobile — `hide-n-seek-mobile`

```text
hide-n-seek-mobile/
├── lib/
│   ├── core/
│   ├── auth/
│   ├── room/
│   ├── match/
│   ├── game/
│   ├── location/
│   ├── maps/
│   ├── realtime/
│   └── main.dart
├── assets/
├── test/
└── pubspec.yaml
```

## Development Roadmap

Development is divided into milestones so that each stage produces a testable result.

### Phase 0 — Requirements and Design

- [x] Define the product concept and initial MVP scope.
- [x] Propose the technology stack and architecture style.
- [x] Define initial game rules and match lifecycle.
- [x] Identify backend modules and domain entities.
- [x] Outline REST and WebSocket contracts.
- [x] Define initial safe-zone and location-validation approach.
- [ ] Finalize ER diagram, class diagram, and sequence diagrams.
- [ ] Finalize API schemas and unresolved game-rule decisions.
- [ ] Validate mapping provider coverage and pricing in target play areas.

### Phase 1 — Backend Foundation and Lobby

- [ ] Create the backend repository and Spring Boot project.
- [ ] Configure Maven and PostgreSQL.
- [ ] Implement user registration and authentication.
- [ ] Implement room and room-member entities.
- [ ] Implement room creation and invite-code generation.
- [ ] Implement joining, leaving, and readiness.
- [ ] Enforce minimum and maximum player counts.
- [ ] Test the lobby lifecycle with Postman.

**Milestone:** Four or more authenticated users can join a private room and reach a ready lobby.

### Phase 2 — Match and Game Engine

- [ ] Implement match creation and lifecycle states.
- [ ] Implement server-side random role assignment.
- [ ] Implement the hiding and seeking phases.
- [ ] Implement match timers and server timestamps.
- [ ] Implement initial match snapshots and result handling.

**Milestone:** A complete match can start, assign roles, and finish using simulated game events.

### Phase 3 — Maps and GPS

- [ ] Create the Flutter mobile project.
- [ ] Integrate the selected map SDK.
- [ ] Request and display device location.
- [ ] Add map camera controls and player markers.
- [ ] Allow the host to select an approved play area.
- [ ] Generate and render the initial circular zone.

**Milestone:** The app can show a player on a map and render the server-provided game boundary.

### Phase 4 — Real-Time Communication

- [ ] Configure authenticated WebSocket connections.
- [ ] Implement the shared event envelope.
- [ ] Send and validate location updates.
- [ ] Implement player presence and reconnection snapshots.
- [ ] Implement recipient-specific location visibility.
- [ ] Broadcast match and player events.

**Milestone:** Multiple devices receive authorized, near-real-time match updates.

### Phase 5 — Safe Zone and Elimination

- [ ] Implement geodesic zone generation.
- [ ] Implement constrained random zone movement.
- [ ] Implement timed shrinking phases.
- [ ] Implement location accuracy and freshness checks.
- [ ] Implement outside-zone warnings and grace periods.
- [ ] Implement validated eliminations.

**Milestone:** Players can be eliminated through server-validated safe-zone rules.

### Phase 6 — Complete Gameplay

- [ ] Build the Seeker and Hider interfaces.
- [ ] Implement proximity hints.
- [ ] Implement tag request and confirmation.
- [ ] Implement match-end conditions and result screens.
- [ ] Test complete matches with multiple physical devices.

**Milestone:** A complete end-to-end multiplayer match is playable.

### Phase 7 — Hardening and Deployment

- [ ] Test network interruptions and reconnection.
- [ ] Test battery use and GPS behaviour on real devices.
- [ ] Add security and abuse-case tests.
- [ ] Run concurrent-match and WebSocket load tests.
- [ ] Add Docker-based deployment configuration.
- [ ] Add monitoring, logging, and operational safeguards.
- [ ] Prepare for a controlled pilot release.

**Milestone:** A stable pilot build is ready for controlled real-world testing.

## Team Responsibilities

The initial team consists of two developers.

| Backend developer | Mobile developer |
|---|---|
| Spring Boot application and modules | Flutter application and UI |
| Authentication and authorization | Map integration and camera controls |
| Database and persistence | GPS collection and permission flow |
| Game engine and match lifecycle | WebSocket client and event handling |
| Zone and elimination algorithms | Hider and Seeker gameplay screens |
| WebSocket server and event filtering | Map markers and safe-zone visualization |
| Backend tests and API documentation | Mobile tests and device testing |

Both developers are responsible for agreeing on API contracts, reviewing integration changes, testing complete matches, and reviewing privacy and safety requirements.

## Non-Functional Requirements

Initial engineering targets to validate during testing:

| Requirement | Initial target |
|---|---|
| Players per match | 4–8 |
| Concurrent matches | 20 for initial load testing |
| Location update interval | Approximately 3 seconds during active gameplay |
| Match authority | Backend server |
| Persistence | Transactional PostgreSQL storage |
| Real-time transport | Authenticated WebSocket |
| Zone calculations | Geographic distances in metres |
| Live-state recovery | Reconnect from an authorized server snapshot |
| Deployment | Docker-based |

These are design targets, not claims of measured performance or production capacity.

## Contributing

This project is initially developed by a two-person team.

Before changing shared behaviour:

1. Discuss changes to game rules and API contracts with the other developer.
2. Keep backend and mobile event definitions synchronized.
3. Add or update tests for game rules and validation logic.
4. Avoid committing API keys, JWT secrets, database passwords, or other credentials.
5. Use small, focused commits and descriptive pull requests.

Suggested branch naming:

```text
feature/room-management
feature/match-engine
feature/map-integration
feature/location-tracking
fix/zone-boundary-validation
```

## Project Status

**Current stage: Phase 0 — Planning and Low-Level Design.**

The architecture and feature descriptions in this README are the agreed starting proposal. Implementation details, API schemas, map-provider selection, game balancing values, and deployment configuration may be refined as the team validates the design through prototypes and testing.

---

**Hide n Seek** — Find your friends. Stay inside the zone. Be the last one hiding.
