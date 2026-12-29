package com.jobsonsena.sudoku.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SudokuSolverTest {

    private final SudokuSolver solver = new SudokuSolver();

    @Test
    void solvesKnownPuzzle() {
        int[][] puzzle = {
                {5, 3, 0, 0, 7, 0, 0, 0, 0},
                {6, 0, 0, 1, 9, 5, 0, 0, 0},
                {0, 9, 8, 0, 0, 0, 0, 6, 0},
                {8, 0, 0, 0, 6, 0, 0, 0, 3},
                {4, 0, 0, 8, 0, 3, 0, 0, 1},
                {7, 0, 0, 0, 2, 0, 0, 0, 6},
                {0, 6, 0, 0, 0, 0, 2, 8, 0},
                {0, 0, 0, 4, 1, 9, 0, 0, 5},
                {0, 0, 0, 0, 8, 0, 0, 7, 9}
        };

        int[][] solution = solver.solve(puzzle).orElseThrow();

        assertEquals(4, solution[0][2]);
        assertEquals(1, solver.countSolutions(puzzle, 2));
    }

    @Test
    void detectsPuzzleWithoutSolution() {
        int[][] puzzle = new int[9][9];
        puzzle[0][0] = 1;
        puzzle[0][1] = 1;

        assertTrue(solver.solve(puzzle).isEmpty());
        assertEquals(0, solver.countSolutions(puzzle, 2));
    }

    @Test
    void rejectsInvalidBoardShape() {
        assertThrows(IllegalArgumentException.class, () -> solver.solve(new int[8][9]));
    }
}
