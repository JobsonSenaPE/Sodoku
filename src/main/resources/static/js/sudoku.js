export function normalizeCellValue(value) {
    const digits = String(value ?? '').replace(/\D/g, '');
    if (!digits) {
        return '';
    }
    const lastDigit = digits.at(-1);
    return lastDigit === '0' ? '' : lastDigit;
}

export function boardFromValues(values) {
    if (!Array.isArray(values) || values.length !== 81) {
        throw new Error('O tabuleiro deve ter 81 células.');
    }

    return Array.from({length: 9}, (_, row) =>
        Array.from({length: 9}, (_, column) => {
            const value = values[row * 9 + column];
            const normalized = normalizeCellValue(value);
            return normalized ? Number(normalized) : 0;
        }));
}

export function clearAnswers(puzzle) {
    return puzzle.map((row) => row.map((given) => given !== 0 ? given : 0));
}

export function countEmptyCells(board) {
    return board.flat().filter((value) => value === 0).length;
}

export function errorKey(row, column) {
    return `${row}:${column}`;
}
