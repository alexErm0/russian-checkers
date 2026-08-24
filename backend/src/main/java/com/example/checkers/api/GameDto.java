package com.example.checkers.api;

import com.example.checkers.game.*;

import java.util.List;
import java.util.UUID;

public record GameDto(
        UUID id,
        Color turn,
        GameStatus status,
        CellDto[][] board,
        List<Move> legalMoves
) {
    public static GameDto from(Game game) {
        Piece[][] pieces = game.board().snapshot();
        CellDto[][] cells = new CellDto[8][8];

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = pieces[r][c];
                cells[r][c] = p == null ? null : new CellDto(p.color(), p.type());
            }
        }

        return new GameDto(game.id(), game.turn(), game.status(), cells, game.legalMoves());
    }

    public record CellDto(Color color, PieceType type) {}
}
