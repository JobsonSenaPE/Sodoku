package com.jobsonsena.sudoku.service;

import com.jobsonsena.sudoku.domain.Difficulty;
import com.jobsonsena.sudoku.domain.GeneratedGame;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SudokuGeneratorTest {

    private final SudokuSolver solver = new SudokuSolver();
    private final SudokuGenerator generator = new SudokuGenerator(solver, new Random(42));

    @Test
    void generatesEasyGameWithUniqueSolution() {
        GeneratedGame game = generator.generate(Difficulty.EASY);

        assertEquals(Difficulty.EASY, game.difficulty());
        assertTrue(game.clues() >= Difficulty.EASY.targetClues());
        assertEquals(game.clues(), countClues(game.puzzle()));
        assertEquals(1, solver.countSolutions(game.puzzle(), 2));
        assertTrue(solver.solve(game.puzzle()).isPresent());
    }

    @Test
    void generatesHarderGameWithFewerOrEqualCluesThanEasyTarget() {
        GeneratedGame game = generator.generate(Difficulty.HARD);

        assertTrue(game.clues() <= Difficulty.EASY.targetClues());
        assertEquals(1, solver.countSolutions(game.puzzle(), 2));
    }

    private int countClues(int[][] puzzle) {
        int clues = 0;
        for (int[] row : puzzle) {
            for (int value : row) {
                if (value != 0) {
                    clues++;
                }
            }
        }
        return clues;
    }
}
