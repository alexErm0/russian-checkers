import { useMemo, useState } from "react";
import Board from "./components/Board";
import { createGame, makeAiMove, makeMove } from "./api";
import type { Difficulty, Game, Move, Position } from "./types";

type Screen = "intro" | "setup" | "game";

const same = (a: Position, b: Position) => a.row === b.row && a.col === b.col;
const sleep = (ms: number) => new Promise(resolve => setTimeout(resolve, ms));

export default function App() {
  const [screen, setScreen] = useState<Screen>("intro");
  const [difficulty, setDifficulty] = useState<Difficulty>("EASY");
  const [game, setGame] = useState<Game | null>(null);
  const [path, setPath] = useState<Position[]>([]);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [aiHighlights, setAiHighlights] = useState<Position[]>([]);

  const candidateMoves = useMemo(() => {
    if (!game || path.length === 0) return [];
    return game.legalMoves.filter(m =>
      path.every((p, i) => m.path[i] && same(m.path[i], p))
    );
  }, [game, path]);

  const nextTargets = useMemo(() => {
    const idx = path.length;
    return candidateMoves
      .filter(m => m.path.length > idx)
      .map(m => m.path[idx]);
  }, [candidateMoves, path.length]);

  async function startGame(selectedDifficulty: Difficulty) {
    setBusy(true);
    setError("");
    setDifficulty(selectedDifficulty);
    try {
      const created = await createGame();
      setGame(created);
      setPath([]);
      setAiHighlights([]);
      setScreen("game");
    } catch (e) {
      setError(String(e));
    } finally {
      setBusy(false);
    }
  }

  async function clickCell(p: Position) {
    if (!game || busy || game.status !== "ACTIVE" || game.turn !== "WHITE") return;

    if (path.length === 0) {
      const starts = game.legalMoves.filter(m => same(m.path[0], p));
      if (starts.length) setPath([p]);
      return;
    }

    if (same(path[0], p)) {
      setPath([]);
      return;
    }

    const extended = [...path, p];
    const matching = game.legalMoves.filter(m =>
      extended.every((q, i) => m.path[i] && same(m.path[i], q))
    );

    if (!matching.length) {
      const starts = game.legalMoves.filter(m => same(m.path[0], p));
      setPath(starts.length ? [p] : []);
      return;
    }

    const exact = matching.find(m => m.path.length === extended.length);
    const hasLonger = matching.some(m => m.path.length > extended.length);

    if (exact && !hasLonger) {
      await submit(exact);
    } else {
      setPath(extended);
    }
  }

  async function submit(move: Move) {
    if (!game) return;
    setBusy(true);
    setError("");

    try {
      let next = await makeMove(game.id, move.path);
      setGame(next);
      setPath([]);

      if (next.status === "ACTIVE" && next.turn === "BLACK") {
        await sleep(850);
        const beforeAi = next;
        const afterAi = await makeAiMove(next.id, difficulty);
        const changed = changedSquares(beforeAi, afterAi);
        setGame(afterAi);
        setAiHighlights(changed);
        await sleep(1100);
        setAiHighlights([]);
      }
    } catch (e) {
      setError(String(e));
    } finally {
      setBusy(false);
    }
  }


  const statusText = !game
    ? "Loading..."
    : game.status === "WHITE_WON"
      ? "You won!"
      : game.status === "BLACK_WON"
        ? "Computer won"
        : game.turn === "WHITE"
          ? "Your turn"
          : "Computer is thinking...";

  if (screen === "intro") {
    return (
      <main className="screen-shell intro-screen">
        <section className="intro-card">
          <h1>Russian Checkers</h1>
          <p className="intro-copy">
            Play Russian Checkers against the computer.
          </p>
          <button className="primary-button" onClick={() => setScreen("setup")}>Start a Game</button>
        </section>
      </main>
    );
  }

  if (screen === "setup") {
    return (
      <main className="screen-shell setup-screen">
        <section className="setup-card">
          <button className="back-button" onClick={() => setScreen("intro")}>← Back</button>
          <p className="eyebrow">CHOOSE YOUR OPPONENT</p>
          <h2>Play against AI</h2>
          <p className="setup-copy">Choose a difficulty. You will play as White and move first.</p>

          <div className="difficulty-grid">
            <button className="difficulty-card" onClick={() => startGame("EASY")} disabled={busy}>
              <span className="difficulty-name">Easy</span>
              <span>Random legal moves. Good for learning the rules.</span>
            </button>
            <button className="difficulty-card" onClick={() => startGame("MEDIUM")} disabled={busy}>
              <span className="difficulty-name">Medium</span>
              <span>Intermediate strategy with some tactical awareness.</span>
            </button>
            <button className="difficulty-card" onClick={() => startGame("HARD")} disabled={busy}>
              <span className="difficulty-name">Hard</span>
              <span>Minimax with alpha-beta pruning and positional evaluation.</span>
            </button>
          </div>
          {error && <div className="error">{error}</div>}
        </section>
      </main>
    );
  }

  return (
    <>
    <main className="game-page">
      <section className="game-header">
        <div>
          <p className="eyebrow">AI OPPONENT · {difficulty}</p>
          <h2>Russian Checkers</h2>
        </div>
        <div className="header-actions">
          <button className="secondary-button" onClick={() => setScreen("setup")} disabled={busy}>Change Opponent</button>
          <button className="primary-button compact" onClick={() => startGame(difficulty)} disabled={busy}>New Game</button>
        </div>
      </section>

      <section className="game-layout">
        <div className="board-card">
          {game && (
            <Board
              game={game}
              selected={path[0] ?? null}
              nextTargets={nextTargets}
              aiHighlights={aiHighlights}
              onCellClick={clickCell}
            />
          )}
        </div>

        <aside className="panel">
          <div className="status">{statusText}</div>
          <div className="rule">
            <strong>Game Rules</strong>
            <span>Captures are mandatory</span>
            <span>Men can capture backward</span>
            <span>Flying kings</span>
            <span>Multiple captures</span>
            <span>Promotion during a capture sequence</span>
          </div>
          <div className="hint">
            Select a white piece. Available destinations are highlighted. The AI move is intentionally delayed and highlighted so it is easier to follow.
          </div>
          {error && <div className="error">{error}</div>}
        </aside>
      </section>
    </main>

    {game && game.status !== "ACTIVE" && (
      <div className="game-over-overlay">
        <div className="game-over-modal">
          <h2>
            {game.status === "WHITE_WON" ? "You won!" : "You lost"}
          </h2>

          <p>
            {game.status === "WHITE_WON"
              ? "Nice game. Want to play again?"
              : "The computer won this round."}
          </p>

          <div className="game-over-actions">
            <button
              className="primary-button"
              onClick={() => startGame(difficulty)}
            >
              Play again
            </button>

            <button
              className="secondary-button"
              onClick={() => {
                setGame(null);
                setScreen("intro");
              }}
            >
              Main menu
            </button>
          </div>
        </div>
      </div>
    )}
  </>
  );
}

function changedSquares(before: Game, after: Game): Position[] {
  const changed: Position[] = [];
  for (let r = 0; r < 8; r++) {
    for (let c = 0; c < 8; c++) {
      const a = before.board[r][c];
      const b = after.board[r][c];
      if (JSON.stringify(a) !== JSON.stringify(b)) changed.push({ row: r, col: c });
    }
  }
  return changed;
}
