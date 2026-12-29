package com.jobsonsena.sudoku.web;

import com.jobsonsena.sudoku.domain.CheckResult;
import com.jobsonsena.sudoku.domain.Difficulty;
import com.jobsonsena.sudoku.domain.GeneratedGame;
import com.jobsonsena.sudoku.service.SudokuGenerator;
import com.jobsonsena.sudoku.service.SudokuValidator;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final SudokuGenerator generator;
    private final SudokuValidator validator;

    public GameController(SudokuGenerator generator, SudokuValidator validator) {
        this.generator = generator;
        this.validator = validator;
    }

    @GetMapping("/new")
    public GameResponse newGame(@RequestParam(defaultValue = "EASY") Difficulty difficulty) {
        GeneratedGame game = generator.generate(difficulty);
        return new GameResponse(game.difficulty(), game.puzzle(), game.clues());
    }

    @PostMapping("/check")
    public CheckResult check(@RequestBody CheckRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Informe o quebra-cabeça e o tabuleiro.");
        }
        return validator.check(request.puzzle(), request.board());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleInvalidRequest(IllegalArgumentException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", exception.getMessage()));
    }
}
