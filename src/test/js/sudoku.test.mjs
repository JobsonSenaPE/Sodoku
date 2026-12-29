import assert from 'node:assert/strict';
import test from 'node:test';

import {
    boardFromValues,
    clearAnswers,
    countEmptyCells,
    normalizeCellValue,
} from '../../main/resources/static/js/sudoku.js';

test('normaliza valores digitados nas células', () => {
    assert.equal(normalizeCellValue(''), '');
    assert.equal(normalizeCellValue('0'), '');
    assert.equal(normalizeCellValue('a'), '');
    assert.equal(normalizeCellValue('7'), '7');
    assert.equal(normalizeCellValue('12'), '2');
});

test('converte 81 valores em matriz 9x9', () => {
    const values = Array(81).fill('');
    values[0] = '5';
    values[80] = '9';

    const board = boardFromValues(values);

    assert.equal(board.length, 9);
    assert.equal(board[0][0], 5);
    assert.equal(board[8][8], 9);
    assert.equal(countEmptyCells(board), 79);
});

test('limpar respostas preserva apenas os números fixos', () => {
    const puzzle = Array.from({length: 9}, () => Array(9).fill(0));
    puzzle[0][0] = 5;

    const cleared = clearAnswers(puzzle);

    assert.equal(cleared[0][0], 5);
    assert.equal(countEmptyCells(cleared), 80);
});

test('rejeita tabuleiro com quantidade errada de células', () => {
    assert.throws(() => boardFromValues(['1']), /81 células/);
});
