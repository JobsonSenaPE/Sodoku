package com.jobsonsena.sudoku.domain;

import java.util.List;

public record CheckResult(
        boolean valid,
        boolean complete,
        boolean won,
        int emptyCells,
        List<CellPosition> errors) {
}
