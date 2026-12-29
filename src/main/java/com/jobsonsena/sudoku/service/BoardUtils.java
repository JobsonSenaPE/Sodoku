package com.jobsonsena.sudoku.service;

final class BoardUtils {

    static final int SIZE = 9;
    static final int BOX_SIZE = 3;

    private BoardUtils() {
    }

    static void requireValidBoard(int[][] board, String name) {
        if (board == null || board.length != SIZE) {
            throw new IllegalArgumentException(name + " deve ter 9 linhas.");
        }
        for (int row = 0; row < SIZE; row++) {
            if (board[row] == null || board[row].length != SIZE) {
                throw new IllegalArgumentException(name + " deve ter 9 colunas em todas as linhas.");
            }
            for (int column = 0; column < SIZE; column++) {
                int value = board[row][column];
                if (value < 0 || value > 9) {
                    throw new IllegalArgumentException(name + " só pode conter valores de 0 a 9.");
                }
            }
        }
    }

    static int[][] copy(int[][] board) {
        int[][] copy = new int[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            System.arraycopy(board[row], 0, copy[row], 0, SIZE);
        }
        return copy;
    }

    static boolean canPlace(int[][] board, int row, int column, int value) {
        for (int i = 0; i < SIZE; i++) {
            if (i != column && board[row][i] == value) {
                return false;
            }
            if (i != row && board[i][column] == value) {
                return false;
            }
        }

        int boxRow = row - row % BOX_SIZE;
        int boxColumn = column - column % BOX_SIZE;
        for (int r = boxRow; r < boxRow + BOX_SIZE; r++) {
            for (int c = boxColumn; c < boxColumn + BOX_SIZE; c++) {
                if ((r != row || c != column) && board[r][c] == value) {
                    return false;
                }
            }
        }
        return true;
    }

    static int countClues(int[][] board) {
        int clues = 0;
        for (int[] row : board) {
            for (int value : row) {
                if (value != 0) {
                    clues++;
                }
            }
        }
        return clues;
    }
}
