package com.example.checkers.game;

import java.util.*;

public class RulesEngine {
    private static final int[][] DIRS = {{-1,-1},{-1,1},{1,-1},{1,1}};

    public List<Move> legalMoves(Board board, Color turn) {
        List<Move> captures = new ArrayList<>();
        for (Position p : board.pieces(turn)) {
            captures.addAll(capturesFrom(board, p));
        }
        if (!captures.isEmpty()) return captures;

        List<Move> normal = new ArrayList<>();
        for (Position p : board.pieces(turn)) {
            Piece piece = board.get(p);
            if (piece.type() == PieceType.MAN) {
                int dr = piece.color() == Color.WHITE ? -1 : 1;
                for (int dc : new int[]{-1, 1}) {
                    int nr = p.row() + dr, nc = p.col() + dc;
                    if (Board.inside(nr, nc) && board.get(new Position(nr, nc)) == null) {
                        normal.add(new Move(List.of(p, new Position(nr, nc))));
                    }
                }
            } else {
                for (int[] d : DIRS) {
                    int r = p.row() + d[0], c = p.col() + d[1];
                    while (Board.inside(r, c) && board.get(new Position(r, c)) == null) {
                        normal.add(new Move(List.of(p, new Position(r, c))));
                        r += d[0]; c += d[1];
                    }
                }
            }
        }
        return normal;
    }

    private List<Move> capturesFrom(Board board, Position start) {
        Piece piece = board.get(start);
        if (piece == null) return List.of();

        List<Move> result = new ArrayList<>();
        List<Position> path = new ArrayList<>();
        path.add(start);
        searchCaptures(board.copy(), start, piece, path, new HashSet<>(), result);
        return result;
    }

    private void searchCaptures(
            Board board,
            Position pos,
            Piece piece,
            List<Position> path,
            Set<Position> captured,
            List<Move> result
    ) {
        List<CaptureStep> steps = piece.type() == PieceType.MAN
                ? manCaptureSteps(board, pos, piece.color(), captured)
                : kingCaptureSteps(board, pos, piece.color(), captured);

        if (steps.isEmpty()) {
            if (path.size() > 1) result.add(new Move(path));
            return;
        }

        for (CaptureStep step : steps) {
            Board next = board.copy();
            next.clear(pos);

            Piece moving = piece;
            Position landing = step.landing();

            // Captured pieces remain unavailable for re-capture during the sequence.
            // We physically clear them in the branch board and also remember them for safety.
            next.clear(step.captured());

            if (moving.type() == PieceType.MAN && reachesKingRow(moving.color(), landing.row())) {
                moving = moving.promote();
            }

            next.set(landing, moving);

            List<Position> nextPath = new ArrayList<>(path);
            nextPath.add(landing);

            Set<Position> nextCaptured = new HashSet<>(captured);
            nextCaptured.add(step.captured());

            searchCaptures(next, landing, moving, nextPath, nextCaptured, result);
        }
    }

    private List<CaptureStep> manCaptureSteps(Board board, Position p, Color color, Set<Position> captured) {
        List<CaptureStep> out = new ArrayList<>();
        for (int[] d : DIRS) {
            int mr = p.row() + d[0], mc = p.col() + d[1];
            int lr = p.row() + 2*d[0], lc = p.col() + 2*d[1];
            if (!Board.inside(lr, lc) || !Board.inside(mr, mc)) continue;

            Position middle = new Position(mr, mc);
            Position landing = new Position(lr, lc);
            Piece target = board.get(middle);

            if (target != null && target.color() != color
                    && board.get(landing) == null && !captured.contains(middle)) {
                out.add(new CaptureStep(landing, middle));
            }
        }
        return out;
    }

    private List<CaptureStep> kingCaptureSteps(Board board, Position p, Color color, Set<Position> captured) {
        List<CaptureStep> out = new ArrayList<>();
        for (int[] d : DIRS) {
            int r = p.row() + d[0], c = p.col() + d[1];
            Position enemy = null;

            while (Board.inside(r, c)) {
                Position cur = new Position(r, c);
                Piece here = board.get(cur);

                if (here == null) {
                    if (enemy != null) out.add(new CaptureStep(cur, enemy));
                } else {
                    if (here.color() == color) break;
                    if (enemy != null) break;
                    if (captured.contains(cur)) break;
                    enemy = cur;
                }

                r += d[0]; c += d[1];
            }
        }
        return out;
    }

    public Board apply(Board board, Color turn, Move chosen) {
        Move legal = legalMoves(board, turn).stream()
                .filter(m -> m.path().equals(chosen.path()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Illegal move"));

        Board next = board.copy();
        Position current = legal.path().getFirst();
        Piece piece = next.get(current);
        next.clear(current);

        for (int i = 1; i < legal.path().size(); i++) {
            Position landing = legal.path().get(i);
            Position captured = findCaptured(next, current, landing, piece.color());
            if (captured != null) next.clear(captured);

            if (piece.type() == PieceType.MAN && reachesKingRow(piece.color(), landing.row())) {
                piece = piece.promote();
            }

            current = landing;
        }

        next.set(current, piece);
        return next;
    }

    private Position findCaptured(Board board, Position from, Position to, Color mover) {
        int dr = Integer.signum(to.row() - from.row());
        int dc = Integer.signum(to.col() - from.col());

        int r = from.row() + dr, c = from.col() + dc;
        Position found = null;
        while (r != to.row() && c != to.col()) {
            Position p = new Position(r, c);
            Piece candidate = board.get(p);
            if (candidate != null && candidate.color() != mover) {
                if (found != null) throw new IllegalStateException("More than one piece crossed");
                found = p;
            }
            r += dr; c += dc;
        }
        return found;
    }

    private boolean reachesKingRow(Color color, int row) {
        return color == Color.WHITE ? row == 0 : row == 7;
    }

    private record CaptureStep(Position landing, Position captured) {}
}
