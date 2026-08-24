package com.example.checkers.game;

import java.util.List;

public record Move(List<Position> path) {
    public Move {
        path = List.copyOf(path);
        if (path.size() < 2) {
            throw new IllegalArgumentException("Move path must contain at least two positions");
        }
    }

    public Position from() {
        return path.getFirst();
    }

    public Position to() {
        return path.getLast();
    }
}
