export type Color = "WHITE" | "BLACK";
export type PieceType = "MAN" | "KING";
export type GameStatus = "ACTIVE" | "WHITE_WON" | "BLACK_WON";
export type Difficulty = "EASY" | "MEDIUM" | "HARD";

export type Position = { row: number; col: number };
export type Move = { path: Position[] };
export type Cell = { color: Color; type: PieceType } | null;

export type Game = {
  id: string;
  turn: Color;
  status: GameStatus;
  board: Cell[][];
  legalMoves: Move[];
};
