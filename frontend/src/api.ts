import type { Difficulty, Game, Position } from "./types";

const BASE = "/api/games";

async function json<T>(r: Response): Promise<T> {
  if (!r.ok) throw new Error(await r.text());
  return r.json();
}

export function createGame(): Promise<Game> {
  return fetch(BASE, { method: "POST" }).then(json<Game>);
}

export function makeMove(id: string, path: Position[]): Promise<Game> {
  return fetch(`${BASE}/${id}/moves`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ path })
  }).then(json<Game>);
}

export function makeAiMove(id: string, difficulty: Difficulty): Promise<Game> {
  return fetch(`${BASE}/${id}/ai?difficulty=${difficulty}`, { method: "POST" }).then(json<Game>);
}
