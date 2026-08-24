package com.example.checkers.api;

import com.example.checkers.game.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/games")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"})
public class GameController {
    private final Map<UUID, Game> games = new ConcurrentHashMap<>();
    private final SimpleAi ai = new SimpleAi();

    @PostMapping
    public GameDto create() {
        Game game = new Game();
        games.put(game.id(), game);
        return GameDto.from(game);
    }

    @GetMapping("/{id}")
    public GameDto get(@PathVariable UUID id) {
        return GameDto.from(require(id));
    }

    @PostMapping("/{id}/moves")
    public GameDto move(@PathVariable UUID id, @RequestBody MoveRequest request) {
        Game game = require(id);
        try {
            game.move(new Move(request.path()));
            return GameDto.from(game);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PostMapping("/{id}/ai")
    public GameDto aiMove(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "EASY") AiDifficulty difficulty
    ) {
        Game game = require(id);
        try {
            game.move(ai.choose(game, difficulty));
            return GameDto.from(game);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    private Game require(UUID id) {
        Game game = games.get(id);
        if (game == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Game not found");
        return game;
    }
}
