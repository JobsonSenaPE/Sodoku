package com.jobsonsena.sudoku.web;

import com.jobsonsena.sudoku.domain.Difficulty;

public record GameResponse(Difficulty difficulty, int[][] puzzle, int clues) {
}
