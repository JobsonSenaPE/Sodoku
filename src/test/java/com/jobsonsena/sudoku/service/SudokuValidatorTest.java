package com.jobsonsena.sudoku.service;

import com.jobsonsena.sudoku.domain.CheckResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SudokuValidatorTest {

    private final SudokuValidator validator = new SudokuValidator();

    @Test
    void recognizesWinningBoard() {
        int[][] solution = {
                {5, 3, 4, 6, 7, 8, 9, 1, 2},
                {6, 7, 2, 1, 9, 5, 3, 4, 8},
                {1, 9, 8, 3, 4, 2, 5, 6, 7},
                {8, 5, 9, 7, 6, 1, 4, 2, 3},
                {4, 2, 6, 8, 5, 3, 7, 9, 1},
                {7, 1, 3, 9, 2, 4, 8, 5, 6},
                {9, 6, 1, 5, 3, 7, 2, 8, 4},
                {2, 8, 7, 4, 1, 9, 6, 3, 5},
                {3, 4, 5, 2, 8, 6, 1, 7, 9}
        };
        int[][] puzzle = copy(solution);
        puzzle[0][2] = 0;

        CheckResult result = validator.check(puzzle, solution);

        assertTrue(result.valid());
        assertTrue(result.complete());
        assertTrue(result.won());
        assertEquals(0, result.emptyCells());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void reportsConflictsAndChangedGiven() {
        int[][] puzzle = new int[9][9];
        puzzle[0][0] = 5;
        int[][] board = new int[9][9];
        board[0][0] = 6;
        board[0][1] = 6;
        board[1][0] = 6;

        CheckResult result = validator.check(puzzle, board);

        assertFalse(result.valid());
        assertFalse(result.won());
        assertEquals(78, result.emptyCells());
        assertEquals(3, result.errors().size());
    }

    @Test
    void reportsIncompleteValidBoard() {
        int[][] puzzle = new int[9][9];
        puzzle[0][0] = 5;
        int[][] board = copy(puzzle);
        board[0][1] = 3;

        CheckResult result = validator.check(puzzle, board);

        assertTrue(result.valid());
        assertFalse(result.complete());
        assertFalse(result.won());
        assertEquals(79, result.emptyCells());
    }

    private int[][] copy(int[][] board) {
        int[][] copy = new int[9][9];
        for (int row = 0; row < 9; row++) {
            System.arraycopy(board[row], 0, copy[row], 0, 9);
        }
        return copy;
    }
}
