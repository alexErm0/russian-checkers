package com.example.checkers.game;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RulesEngineTest {
    private final RulesEngine rules = new RulesEngine();

    @Test
    void initialBoardHasTwelvePiecesPerSideAndWhiteMovesAvailable() {
        Board board = Board.initial();
        assertEquals(12, board.count(Color.WHITE));
        assertEquals(12, board.count(Color.BLACK));
        assertFalse(rules.legalMoves(board, Color.WHITE).isEmpty());
    }

    @Test
    void manCanCaptureBackwardAndCaptureIsMandatory() {
        Board board = new Board();
        board.set(new Position(3, 2), new Piece(Color.WHITE, PieceType.MAN));
        board.set(new Position(4, 3), new Piece(Color.BLACK, PieceType.MAN));

        List<Move> moves = rules.legalMoves(board, Color.WHITE);

        assertEquals(1, moves.size());
        assertEquals(List.of(new Position(3,2), new Position(5,4)), moves.getFirst().path());
    }

    @Test
    void kingCanMoveAcrossDiagonal() {
        Board board = new Board();
        board.set(new Position(4, 3), new Piece(Color.WHITE, PieceType.KING));

        List<Move> moves = rules.legalMoves(board, Color.WHITE);

        assertTrue(moves.stream().anyMatch(m -> m.to().equals(new Position(0,7))));
        assertTrue(moves.stream().anyMatch(m -> m.to().equals(new Position(7,0))));
    }

    @Test
    void manPromotesDuringCaptureAndContinuesAsKing() {
        Board board = new Board();
        board.set(new Position(2, 1), new Piece(Color.WHITE, PieceType.MAN));
        board.set(new Position(1, 2), new Piece(Color.BLACK, PieceType.MAN));
        board.set(new Position(2, 5), new Piece(Color.BLACK, PieceType.MAN));

        List<Move> moves = rules.legalMoves(board, Color.WHITE);

        assertTrue(moves.stream().anyMatch(m ->
                m.path().size() >= 3
                && m.path().get(1).equals(new Position(0,3))
        ));
    }
}
