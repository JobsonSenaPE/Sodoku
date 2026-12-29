package com.jobsonsena.sudoku.domain;

public enum Difficulty {
    EASY(40),
    MEDIUM(32),
    HARD(27);

    private final int targetClues;

    Difficulty(int targetClues) {
        this.targetClues = targetClues;
    }

    public int targetClues() {
        return targetClues;
    }
}
