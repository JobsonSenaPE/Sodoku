package com.jobsonsena.sudoku.service;

import com.jobsonsena.sudoku.domain.CellPosition;
import com.jobsonsena.sudoku.domain.CheckResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class SudokuValidator {

    public CheckResult check(int[][] puzzle, int[][] board) {
        BoardUtils.requireValidBoard(puzzle, "O quebra-cabeça");
        BoardUtils.requireValidBoard(board, "O tabuleiro");

        Set<CellPosition> errors = new LinkedHashSet<>();
        int emptyCells = 0;

        for (int row = 0; row < BoardUtils.SIZE; row++) {
            for (int column = 0; column < BoardUtils.SIZE; column++) {
                int given = puzzle[row][column];
                int value = board[row][column];

                if (value == 0) {
                    emptyCells++;
                }
                if (given != 0 && value != given) {
                    errors.add(new CellPosition(row, column));
                }
                if (value != 0 && !BoardUtils.canPlace(board, row, column, value)) {
                    errors.add(new CellPosition(row, column));
                }
            }
        }

        boolean valid = errors.isEmpty();
        boolean complete = emptyCells == 0;
        return new CheckResult(valid, complete, valid && complete, emptyCells, List.copyOf(new ArrayList<>(errors)));
    }
}
