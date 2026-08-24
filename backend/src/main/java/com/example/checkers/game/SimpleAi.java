package com.example.checkers.game;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class SimpleAi {
    private final RulesEngine rules = new RulesEngine();
    private static final int HARD_DEPTH = 5;

    public Move choose(Game game, AiDifficulty difficulty) {
        List<Move> legal = game.legalMoves();
        if (legal.isEmpty()) throw new IllegalStateException("No legal moves");

        return switch (difficulty) {
            case EASY -> chooseEasy(game);
            case MEDIUM -> chooseMedium(game);
            case HARD -> chooseHard(game);
        };
    }

    private Move chooseEasy(Game game) {
        List<Move> legal = game.legalMoves();
        return legal.get(ThreadLocalRandom.current().nextInt(legal.size()));
    }

    private Move chooseMedium(Game game) {
    List<Move> legalMoves = game.legalMoves();

    if (legalMoves.isEmpty()) {
        throw new IllegalStateException("No legal moves");
    }

    Color aiColor = game.turn();

    return legalMoves.stream()
            .max(Comparator.comparingInt(move -> {
                Board simulated = rules.apply(
                        game.board(),
                        aiColor,
                        move
                );

                return evaluateBoard(simulated, aiColor);
            }))
            .orElseThrow();
}

    private Move chooseHard(Game game) {
        List<Move> legal = game.legalMoves();
        Color aiColor = game.turn();

        return legal.stream()
                .max(Comparator.comparingInt(move -> {
                    Board next = rules.apply(game.board(), aiColor, move);
                    return minimax(next, aiColor.opposite(), aiColor, HARD_DEPTH - 1,
                            Integer.MIN_VALUE / 2, Integer.MAX_VALUE / 2);
                }))
                .orElseThrow();
    }

    private int evaluateBoard(Board board, Color aiColor) {
        int score = 0;

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position position = new Position(row, col);
                Piece piece = board.get(position);

                if (piece == null) {
                    continue;
                }

                int value = evaluatePiece(piece, position);

                if (piece.color() == aiColor) {
                    score += value;
                } else {
                    score -= value;
                }
            }
        }

        return score;
    }

    private int evaluatePiece(Piece piece, Position position) {
        int score;

        if (piece.type() == PieceType.KING) {
            score = 300;
        } else {
            score = 100;

            // Reward men for moving closer to promotion.
            int advancement = piece.color() == Color.BLACK
                    ? position.row()
                    : 7 - position.row();

            score += advancement * 5;
        }

        // Slight preference for central squares.
        if (position.row() >= 2 && position.row() <= 5
                && position.col() >= 2 && position.col() <= 5) {
            score += 15;
        }

        return score;
    }

    private int minimax(Board board, Color turn, Color aiColor, int depth, int alpha, int beta) {
        List<Move> legal = rules.legalMoves(board, turn);

        if (board.count(turn) == 0 || legal.isEmpty()) {
            return turn == aiColor ? -100_000 - depth : 100_000 + depth;
        }
        if (depth == 0) return evaluate(board, aiColor);

        boolean maximizing = turn == aiColor;
        int best = maximizing ? Integer.MIN_VALUE / 2 : Integer.MAX_VALUE / 2;

        for (Move move : legal) {
            Board next = rules.apply(board, turn, move);
            int score = minimax(next, turn.opposite(), aiColor, depth - 1, alpha, beta);

            if (maximizing) {
                best = Math.max(best, score);
                alpha = Math.max(alpha, best);
            } else {
                best = Math.min(best, score);
                beta = Math.min(beta, best);
            }

            if (beta <= alpha) break;
        }

        return best;
    }

    private int evaluate(Board board, Color aiColor) {
        int score = 0;

        for (Position p : board.pieces(aiColor)) {
            Piece piece = board.get(p);
            score += pieceValue(piece);
            if (piece.type() == PieceType.MAN) {
                score += advancement(piece.color(), p.row());
            }
            if (p.row() >= 2 && p.row() <= 5 && p.col() >= 2 && p.col() <= 5) score += 3;
        }

        Color enemy = aiColor.opposite();
        for (Position p : board.pieces(enemy)) {
            Piece piece = board.get(p);
            score -= pieceValue(piece);
            if (piece.type() == PieceType.MAN) {
                score -= advancement(piece.color(), p.row());
            }
            if (p.row() >= 2 && p.row() <= 5 && p.col() >= 2 && p.col() <= 5) score -= 3;
        }

        score += rules.legalMoves(board, aiColor).size() * 2;
        score -= rules.legalMoves(board, enemy).size() * 2;
        return score;
    }

    private int pieceValue(Piece piece) {
        return piece.type() == PieceType.KING ? 300 : 100;
    }

    private int advancement(Color color, int row) {
        return color == Color.WHITE ? (7 - row) * 2 : row * 2;
    }
}
