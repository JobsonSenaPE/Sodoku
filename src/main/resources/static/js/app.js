import {boardFromValues, clearAnswers, countEmptyCells, errorKey, normalizeCellValue} from './sudoku.js';

const boardElement = document.querySelector('#board');
const statusElement = document.querySelector('#status');
const difficultyElement = document.querySelector('#difficulty');
const newGameButton = document.querySelector('#new-game');
const checkButton = document.querySelector('#check');
const clearButton = document.querySelector('#clear');
const restartButton = document.querySelector('#restart');

let puzzle = null;
let inputs = [];

function setStatus(message, type = '') {
    statusElement.textContent = message;
    statusElement.className = `status ${type}`.trim();
}

function setBusy(isBusy) {
    [difficultyElement, newGameButton, checkButton, clearButton, restartButton]
        .forEach((element) => {
            element.disabled = isBusy;
        });
}

function renderBoard() {
    boardElement.replaceChildren();
    inputs = [];

    puzzle.forEach((row, rowIndex) => {
        row.forEach((given, columnIndex) => {
            const input = document.createElement('input');
            input.className = 'cell';
            input.type = 'text';
            input.inputMode = 'numeric';
            input.pattern = '[1-9]';
            input.maxLength = 1;
            input.autocomplete = 'off';
            input.dataset.row = String(rowIndex);
            input.dataset.column = String(columnIndex);
            input.setAttribute('role', 'gridcell');
            input.setAttribute(
                'aria-label',
                `Linha ${rowIndex + 1}, coluna ${columnIndex + 1}${given ? `, número fixo ${given}` : ''}`);

            if (given !== 0) {
                input.value = String(given);
                input.readOnly = true;
                input.classList.add('given');
            }
            if (columnIndex === 2 || columnIndex === 5) {
                input.classList.add('box-right');
            }
            if (rowIndex === 2 || rowIndex === 5) {
                input.classList.add('box-bottom');
            }

            input.addEventListener('input', () => {
                input.value = normalizeCellValue(input.value);
                input.classList.remove('error');
                input.removeAttribute('aria-invalid');
            });
            input.addEventListener('keydown', handleArrowNavigation);

            inputs.push(input);
            boardElement.append(input);
        });
    });
}

function handleArrowNavigation(event) {
    const directions = {
        ArrowUp: [-1, 0],
        ArrowDown: [1, 0],
        ArrowLeft: [0, -1],
        ArrowRight: [0, 1],
    };
    const direction = directions[event.key];
    if (!direction) {
        return;
    }

    event.preventDefault();
    const row = Number(event.currentTarget.dataset.row);
    const column = Number(event.currentTarget.dataset.column);
    const nextRow = Math.min(8, Math.max(0, row + direction[0]));
    const nextColumn = Math.min(8, Math.max(0, column + direction[1]));
    inputs[nextRow * 9 + nextColumn]?.focus();
}

function currentBoard() {
    return boardFromValues(inputs.map((input) => input.value));
}

function applyBoard(board) {
    board.flat().forEach((value, index) => {
        inputs[index].value = value === 0 ? '' : String(value);
        inputs[index].classList.remove('error');
        inputs[index].removeAttribute('aria-invalid');
    });
}

async function loadNewGame() {
    setBusy(true);
    setStatus('Gerando um novo jogo com solução única…');

    try {
        const difficulty = difficultyElement.value;
        const response = await fetch(`/api/games/new?difficulty=${encodeURIComponent(difficulty)}`);
        if (!response.ok) {
            throw new Error('Não foi possível gerar o jogo.');
        }
        const game = await response.json();
        puzzle = game.puzzle;
        renderBoard();
        const difficultyName = difficultyElement.selectedOptions[0].textContent.toLowerCase();
        setStatus(`Novo jogo ${difficultyName} pronto, com ${game.clues} números fixos. Boa sorte!`);
        inputs.find((input) => !input.readOnly)?.focus();
    } catch (error) {
        setStatus(error.message || 'Erro inesperado ao gerar o jogo.', 'error');
    } finally {
        setBusy(false);
    }
}

async function checkGame() {
    if (!puzzle) {
        return;
    }

    setBusy(true);
    try {
        const board = currentBoard();
        const response = await fetch('/api/games/check', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({puzzle, board}),
        });
        const result = await response.json();
        if (!response.ok) {
            throw new Error(result.message || 'Não foi possível verificar o tabuleiro.');
        }

        const errors = new Set(result.errors.map(({row, column}) => errorKey(row, column)));
        inputs.forEach((input) => {
            const key = errorKey(Number(input.dataset.row), Number(input.dataset.column));
            const hasError = errors.has(key);
            input.classList.toggle('error', hasError);
            if (hasError) {
                input.setAttribute('aria-invalid', 'true');
            } else {
                input.removeAttribute('aria-invalid');
            }
        });

        if (result.won) {
            setStatus('Parabéns! Você completou o Sudoku corretamente. 🎉', 'success');
        } else if (!result.valid) {
            const count = result.errors.length;
            setStatus(`Há ${count} célula${count === 1 ? '' : 's'} em conflito. Revise as destacadas em vermelho.`, 'error');
        } else {
            const empty = result.emptyCells ?? countEmptyCells(board);
            setStatus(`Até aqui está tudo certo. Faltam ${empty} célula${empty === 1 ? '' : 's'}.`, 'success');
        }
    } catch (error) {
        setStatus(error.message || 'Erro inesperado ao verificar o jogo.', 'error');
    } finally {
        setBusy(false);
    }
}

function clearGame() {
    if (!puzzle) {
        return;
    }
    applyBoard(clearAnswers(puzzle));
    setStatus('Respostas limpas. Os números fixos foram mantidos.');
}

function restartGame() {
    if (!puzzle) {
        return;
    }
    applyBoard(puzzle);
    setStatus('Jogo reiniciado com o mesmo tabuleiro.');
    inputs.find((input) => !input.readOnly)?.focus();
}

newGameButton.addEventListener('click', loadNewGame);
checkButton.addEventListener('click', checkGame);
clearButton.addEventListener('click', clearGame);
restartButton.addEventListener('click', restartGame);
difficultyElement.addEventListener('change', loadNewGame);

loadNewGame();
