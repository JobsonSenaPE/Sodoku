let board = [];
let solution = [];
const statusText = document.getElementById("status");
const boardDiv = document.getElementById("board");

/* =========================
   INICIALIZAÇÃO
========================= */
function novoJogo() {
    board = Array.from({ length: 9 }, () => Array(9).fill(0));
    gerarSudokuCompleto(board);
    solution = board.map(r => [...r]);
    removerNumeros(board, 40); 
    render();
    if(statusText) statusText.innerText = "Status: Jogo Iniciado";
}

/* =========================
   REGRAS DE VALIDAÇÃO (O Coração do Jogo)
========================= */
function valido(b, r, c, n) {
    // Linha e Coluna
    for (let i = 0; i < 9; i++) {
        if (b[r][i] === n || b[i][c] === n) return false;
    }
    // Quadrante 3x3
    let sRow = Math.floor(r / 3) * 3;
    let sCol = Math.floor(c / 3) * 3;
    for (let i = 0; i < 3; i++) {
        for (let j = 0; j < 3; j++) {
            if (b[sRow + i][sCol + j] === n) return false;
        }
    }
    return true;
}

function gerarSudokuCompleto(b) {
    for (let r = 0; r < 9; r++) {
        for (let c = 0; c < 9; c++) {
            if (b[r][c] === 0) {
                let numeros = embaralhar([1, 2, 3, 4, 5, 6, 7, 8, 9]);
                for (let n of numeros) {
                    if (valido(b, r, c, n)) {
                        b[r][c] = n;
                        if (gerarSudokuCompleto(b)) return true;
                        b[r][c] = 0;
                    }
                }
                return false;
            }
        }
    }
    return true;
}

/* =========================
   FUNÇÕES AUXILIARES
========================= */
function removerNumeros(b, qtd) {
    let tentativas = qtd;
    while (tentativas > 0) {
        let r = Math.floor(Math.random() * 9);
        let c = Math.floor(Math.random() * 9);
        if (b[r][c] !== 0) {
            b[r][c] = 0;
            tentativas--;
        }
    }
}

function embaralhar(array) {
    for (let i = array.length - 1; i > 0; i--) {
        const j = Math.floor(Math.random() * (i + 1));
        [array[i], array[j]] = [array[j], array[i]];
    }
    return array;
}

/* =========================
   RENDERIZAÇÃO (Ajustado para seu CSS Grid)
========================= */
function render() {
    if (!boardDiv) return;
    boardDiv.innerHTML = ""; 

    for (let r = 0; r < 9; r++) {
        for (let c = 0; c < 9; c++) {
            let input = document.createElement("input");
            input.type = "text"; // Usar text evita as setas do type number
            input.maxLength = 1;
            
            let valor = board[r][c];
            if (valor !== 0) {
                input.value = valor;
                input.classList.add("fixed");
                input.readOnly = true; // Impede o usuário de mudar os números iniciais
                input.style.backgroundColor = "#eee"; // Destaque visual para fixos
            } else {
                input.value = "";
                // Adiciona evento para validar o que o usuário digita
                input.oninput = function() {
                    this.value = this.value.replace(/[^1-9]/g, ''); // Aceita só 1-9
                };
            }
            boardDiv.appendChild(input);
        }
    }
}

// Inicia ao carregar
novoJogo();