# Russian Checkers

A full-stack web MVP of Russian draughts (8×8), built with:

- React + TypeScript
- Java 21 + Spring Boot
- Simple server-side AI
- JUnit tests
- Docker / Docker Compose

## Implemented Russian draughts rules

- White moves first.
- Men move one square diagonally forward.
- Men capture both forward and backward.
- Captures are mandatory.
- Multiple captures are mandatory once a capture sequence starts.
- A man that reaches the back rank during a capture is promoted immediately and continues as a flying king.
- Kings are flying kings: they move any number of empty squares diagonally.
- Kings capture an opponent piece from distance and may land on any empty square beyond it.
- When several capture choices exist, the player may choose any legal sequence; maximum capture count is not required.
- A player loses when they have no pieces or no legal moves.

## Run with Docker

```bash
docker compose up --build
```

Then open:

- Frontend: http://localhost:5173
- Backend: http://localhost:8080

## Local development

Backend:

```bash
cd backend
mvn spring-boot:run
```

Frontend:

```bash
cd frontend
npm install
npm run dev
```

## API

- `POST /api/games` — create game
- `GET /api/games/{id}` — get state
- `POST /api/games/{id}/moves` — make a player move
- `POST /api/games/{id}/ai` — ask AI to make one move

Moves are sent as a full path. Example:

```json
{
  "path": [
    {"row": 5, "col": 0},
    {"row": 4, "col": 1}
  ]
}
```

For multiple capture:

```json
{
  "path": [
    {"row": 5, "col": 0},
    {"row": 3, "col": 2},
    {"row": 1, "col": 4}
  ]
}
```

## Notes

This is an MVP designed for a student portfolio. Authentication, persistent PostgreSQL storage, matchmaking and WebSocket multiplayer are intentionally left as follow-up milestones.

## Current UI flow

1. Intro page
2. Opponent/difficulty selection
3. Game screen

AI difficulty:
- Easy: random legal moves
- Hard: depth-limited minimax with alpha-beta pruning

The frontend intentionally pauses before the AI turn and highlights changed squares after the move so the opponent's action is easier to follow.
