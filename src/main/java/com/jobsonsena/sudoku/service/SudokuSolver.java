package com.jobsonsena.sudoku.service;

import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SudokuSolver {

    public Optional<int[][]> solve(int[][] puzzle) {
        BoardUtils.requireValidBoard(puzzle, "O tabuleiro");
        if (hasConflictingGivens(puzzle)) {
            return Optional.empty();
        }
        int[][] board = BoardUtils.copy(puzzle);
        return solveInPlace(board) ? Optional.of(board) : Optional.empty();
    }

    public int countSolutions(int[][] puzzle, int limit) {
        BoardUtils.requireValidBoard(puzzle, "O tabuleiro");
        if (limit < 1) {
            throw new IllegalArgumentException("O limite de soluções deve ser positivo.");
        }
        if (hasConflictingGivens(puzzle)) {
            return 0;
        }
        return countSolutionsInternal(BoardUtils.copy(puzzle), limit);
    }

    private boolean hasConflictingGivens(int[][] board) {
        for (int row = 0; row < BoardUtils.SIZE; row++) {
            for (int column = 0; column < BoardUtils.SIZE; column++) {
                int value = board[row][column];
                if (value != 0 && !BoardUtils.canPlace(board, row, column, value)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean solveInPlace(int[][] board) {
        int[] empty = findEmptyWithFewestCandidates(board);
        if (empty == null) {
            return isCompleteAndValid(board);
        }

        int row = empty[0];
        int column = empty[1];
        for (int value = 1; value <= 9; value++) {
            if (BoardUtils.canPlace(board, row, column, value)) {
                board[row][column] = value;
                if (solveInPlace(board)) {
                    return true;
                }
                board[row][column] = 0;
            }
        }
        return false;
    }

    private int countSolutionsInternal(int[][] board, int limit) {
        int[] empty = findEmptyWithFewestCandidates(board);
        if (empty == null) {
            return isCompleteAndValid(board) ? 1 : 0;
        }

        int total = 0;
        int row = empty[0];
        int column = empty[1];
        for (int value = 1; value <= 9 && total < limit; value++) {
            if (BoardUtils.canPlace(board, row, column, value)) {
                board[row][column] = value;
                total += countSolutionsInternal(board, limit - total);
                board[row][column] = 0;
            }
        }
        return total;
    }

    private int[] findEmptyWithFewestCandidates(int[][] board) {
        int[] best = null;
        int bestCandidates = Integer.MAX_VALUE;

        for (int row = 0; row < BoardUtils.SIZE; row++) {
            for (int column = 0; column < BoardUtils.SIZE; column++) {
                if (board[row][column] != 0) {
                    continue;
                }
                int candidates = 0;
                for (int value = 1; value <= 9; value++) {
                    if (BoardUtils.canPlace(board, row, column, value)) {
                        candidates++;
                    }
                }
                if (candidates < bestCandidates) {
                    bestCandidates = candidates;
                    best = new int[]{row, column};
                    if (candidates <= 1) {
                        return best;
                    }
                }
            }
        }
        return best;
    }

    private boolean isCompleteAndValid(int[][] board) {
        for (int row = 0; row < BoardUtils.SIZE; row++) {
            for (int column = 0; column < BoardUtils.SIZE; column++) {
                int value = board[row][column];
                if (value == 0 || !BoardUtils.canPlace(board, row, column, value)) {
                    return false;
                }
            }
        }
        return true;
    }
}
