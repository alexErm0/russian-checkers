package com.example.checkers.api;

import com.example.checkers.game.Position;
import java.util.List;

public record MoveRequest(List<Position> path) {}
