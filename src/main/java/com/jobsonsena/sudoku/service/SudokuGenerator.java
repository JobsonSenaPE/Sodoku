package com.jobsonsena.sudoku.service;

import com.jobsonsena.sudoku.domain.Difficulty;
import com.jobsonsena.sudoku.domain.GeneratedGame;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Service
public class SudokuGenerator {

    private final SudokuSolver solver;
    private final Random random;

    @Autowired
    public SudokuGenerator(SudokuSolver solver) {
        this(solver, new Random());
    }

    SudokuGenerator(SudokuSolver solver, Random random) {
        this.solver = solver;
        this.random = random;
    }

    public GeneratedGame generate(Difficulty difficulty) {
        int[][] puzzle = generateCompleteBoard();
        List<int[]> positions = allPositions();
        Collections.shuffle(positions, random);

        int clues = BoardUtils.SIZE * BoardUtils.SIZE;
        for (int[] position : positions) {
            if (clues <= difficulty.targetClues()) {
                break;
            }
            int row = position[0];
            int column = position[1];
            int removed = puzzle[row][column];
            puzzle[row][column] = 0;

            // Só mantém a remoção se o quebra-cabeça continuar com solução única.
            if (solver.countSolutions(puzzle, 2) != 1) {
                puzzle[row][column] = removed;
            } else {
                clues--;
            }
        }

        return new GeneratedGame(difficulty, puzzle, clues);
    }

    private int[][] generateCompleteBoard() {
        int[][] board = new int[BoardUtils.SIZE][BoardUtils.SIZE];
        if (!fill(board)) {
            throw new IllegalStateException("Não foi possível gerar um tabuleiro completo.");
        }
        return board;
    }

    private boolean fill(int[][] board) {
        int[] empty = firstEmpty(board);
        if (empty == null) {
            return true;
        }

        List<Integer> values = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9));
        Collections.shuffle(values, random);
        int row = empty[0];
        int column = empty[1];

        for (int value : values) {
            if (BoardUtils.canPlace(board, row, column, value)) {
                board[row][column] = value;
                if (fill(board)) {
                    return true;
                }
                board[row][column] = 0;
            }
        }
        return false;
    }

    private int[] firstEmpty(int[][] board) {
        for (int row = 0; row < BoardUtils.SIZE; row++) {
            for (int column = 0; column < BoardUtils.SIZE; column++) {
                if (board[row][column] == 0) {
                    return new int[]{row, column};
                }
            }
        }
        return null;
    }

    private List<int[]> allPositions() {
        List<int[]> positions = new ArrayList<>(81);
        for (int row = 0; row < BoardUtils.SIZE; row++) {
            for (int column = 0; column < BoardUtils.SIZE; column++) {
                positions.add(new int[]{row, column});
            }
        }
        return positions;
    }
}
