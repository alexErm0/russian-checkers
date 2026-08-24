package com.example.checkers.game;

public record Piece(Color color, PieceType type) {
    public Piece promote() {
        return type == PieceType.KING ? this : new Piece(color, PieceType.KING);
    }
}
