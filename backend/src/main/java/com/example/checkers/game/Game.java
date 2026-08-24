package com.example.checkers.game;

import java.util.List;
import java.util.UUID;

public class Game {
    private final UUID id;
    private Board board;
    private Color turn;
    private GameStatus status;
    private final RulesEngine rules = new RulesEngine();

    public Game() {
        this.id = UUID.randomUUID();
        this.board = Board.initial();
        this.turn = Color.WHITE;
        this.status = GameStatus.ACTIVE;
    }

    public UUID id() { return id; }
    public Board board() { return board; }
    public Color turn() { return turn; }
    public GameStatus status() { return status; }

    public List<Move> legalMoves() {
        return status == GameStatus.ACTIVE ? rules.legalMoves(board, turn) : List.of();
    }

    public void move(Move move) {
        if (status != GameStatus.ACTIVE) throw new IllegalStateException("Game is finished");
        board = rules.apply(board, turn, move);
        turn = turn.opposite();
        updateStatus();
    }

    private void updateStatus() {
        if (board.count(turn) == 0 || rules.legalMoves(board, turn).isEmpty()) {
            status = turn == Color.WHITE ? GameStatus.BLACK_WON : GameStatus.WHITE_WON;
        }
    }
}
