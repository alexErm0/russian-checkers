import type { Game, Position } from "../types";

type Props = {
  game: Game;
  selected: Position | null;
  nextTargets: Position[];
  aiHighlights: Position[];
  onCellClick: (p: Position) => void;
};

const same = (a: Position | null, b: Position) =>
  !!a && a.row === b.row && a.col === b.col;

export default function Board({ game, selected, nextTargets, aiHighlights, onCellClick }: Props) {
  const target = (p: Position) => nextTargets.some(t => same(t, p));
  const aiHighlight = (p: Position) => aiHighlights.some(t => same(t, p));

  return (
    <div className="board">
      {game.board.map((row, r) =>
        row.map((piece, c) => {
          const p = { row: r, col: c };
          const dark = (r + c) % 2 === 1;
          return (
            <button
              key={`${r}-${c}`}
              className={[
                "square",
                dark ? "dark" : "light",
                same(selected, p) ? "selected" : "",
                target(p) ? "target" : "",
                aiHighlight(p) ? "ai-highlight" : ""
              ].join(" ")}
              onClick={() => onCellClick(p)}
              disabled={!dark}
              aria-label={`cell-${r}-${c}`}
            >
              {piece && (
                <span className={`piece ${piece.color.toLowerCase()}`}>
                  {piece.type === "KING" && <span className="king">★</span>}
                </span>
              )}
            </button>
          );
        })
      )}
    </div>
  );
}
