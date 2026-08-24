package com.example.checkers.game;

import java.util.ArrayList;
import java.util.List;

public class Board {
    private final Piece[][] cells = new Piece[8][8];

    public static Board initial() {
        Board board = new Board();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 8; col++) {
                if (isDark(row, col)) {
                    board.set(new Position(row, col), new Piece(Color.BLACK, PieceType.MAN));
                }
            }
        }
        for (int row = 5; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if (isDark(row, col)) {
                    board.set(new Position(row, col), new Piece(Color.WHITE, PieceType.MAN));
                }
            }
        }
        return board;
    }

    public Board copy() {
        Board copy = new Board();
        for (int r = 0; r < 8; r++) {
            System.arraycopy(cells[r], 0, copy.cells[r], 0, 8);
        }
        return copy;
    }

    public Piece get(Position p) {
        return cells[p.row()][p.col()];
    }

    public void set(Position p, Piece piece) {
        cells[p.row()][p.col()] = piece;
    }

    public void clear(Position p) {
        set(p, null);
    }

    public List<Position> pieces(Color color) {
        List<Position> out = new ArrayList<>();
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = cells[r][c];
                if (p != null && p.color() == color) out.add(new Position(r, c));
            }
        }
        return out;
    }

    public int count(Color color) {
        return pieces(color).size();
    }

    public Piece[][] snapshot() {
        Piece[][] result = new Piece[8][8];
        for (int r = 0; r < 8; r++) {
            System.arraycopy(cells[r], 0, result[r], 0, 8);
        }
        return result;
    }

    public static boolean inside(int r, int c) {
        return r >= 0 && r < 8 && c >= 0 && c < 8;
    }

    public static boolean isDark(int r, int c) {
        return (r + c) % 2 == 1;
    }
}
