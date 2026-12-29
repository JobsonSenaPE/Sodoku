# Sudoku Spring

Jogo de **Sudoku** web construído com **Java 17**, **Spring Boot** e JavaScript sem framework. O backend gera tabuleiros com **solução única**, valida as respostas e serve a interface do jogo.

## Funcionalidades

- Três dificuldades: fácil, médio e difícil.
- Geração de tabuleiro completo com backtracking.
- Remoção de números apenas quando o quebra-cabeça continua tendo uma única solução.
- Verificação no servidor, com destaque para células em conflito.
- Mensagem de vitória ao completar corretamente.
- Limpar respostas mantendo os números fixos.
- Reiniciar o mesmo tabuleiro.
- Interface responsiva, com rótulos acessíveis, navegação por Tab e setas do teclado.
- Testes automatizados em Java e JavaScript.
- CI com GitHub Actions.

## Como rodar

Pré-requisito: **JDK 17** ou superior.

No Linux/macOS:

```bash
./mvnw spring-boot:run
```

Se o arquivo `mvnw` perder a permissão de execução ao ser baixado, rode uma vez:

```bash
chmod +x mvnw
```

No Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Depois, abra <http://localhost:8080>.

Para usar outra porta:

```bash
PORT=8081 ./mvnw spring-boot:run
```

## Testes

Testes Java:

```bash
./mvnw test
```

Testes JavaScript, com Node.js 22 ou superior:

```bash
node --test src/test/js/*.test.mjs
```

## API

### Criar um jogo

```http
GET /api/games/new?difficulty=EASY
```

Valores aceitos: `EASY`, `MEDIUM` e `HARD`.

Exemplo de resposta resumida:

```json
{
  "difficulty": "EASY",
  "puzzle": [[5, 3, 0], [6, 0, 0]],
  "clues": 40
}
```

Na resposta real, `puzzle` é uma matriz 9×9. O valor `0` representa uma célula vazia.

### Verificar o tabuleiro

```http
POST /api/games/check
Content-Type: application/json
```

```json
{
  "puzzle": [[5, 0, 0, 0, 0, 0, 0, 0, 0]],
  "board": [[5, 3, 0, 0, 0, 0, 0, 0, 0]]
}
```

Os dois campos devem ser matrizes 9×9 com valores de `0` a `9`. A resposta informa se o tabuleiro é válido, se está completo, se o jogador venceu, quantas células faltam e quais posições estão em conflito.

## Regras do jogo

Preencha as células vazias com números de 1 a 9 de forma que cada número apareça uma única vez em cada:

- linha;
- coluna;
- quadrante 3×3.

Os números exibidos no início são fixos e não podem ser alterados.

## Como o tabuleiro é gerado

1. O gerador preenche um tabuleiro vazio usando **backtracking**: tenta um número válido, avança recursivamente e volta atrás quando encontra um beco sem saída.
2. Os números de 1 a 9 são embaralhados em cada tentativa, produzindo tabuleiros completos diferentes.
3. As posições são embaralhadas e os números são removidos um a um.
4. Depois de cada remoção, o solucionador conta soluções até o limite de duas. A remoção só é mantida se restar exatamente uma solução.
5. O processo para ao atingir a quantidade-alvo de números fixos da dificuldade ou quando nenhuma outra remoção preserva a unicidade.

Quantidades-alvo de números fixos:

| Dificuldade | Números fixos |
|---|---:|
| Fácil | 40 |
| Médio | 32 |
| Difícil | 27 |

A quantidade final pode ficar acima do alvo se remover outro número criasse múltiplas soluções. A dificuldade é baseada principalmente na quantidade de pistas; o projeto não classifica técnicas humanas de resolução, como pares ocultos ou X-Wing.

## Estrutura

```text
src/main/java/com/jobsonsena/sudoku/
├── SudokuApplication.java
├── domain/          # dificuldade, jogo gerado e resultado da verificação
├── service/         # gerador, solucionador e validador
└── web/             # API REST
src/main/resources/static/
├── index.html
├── css/style.css
└── js/
    ├── app.js       # interação com a interface e com a API
    └── sudoku.js    # funções puras testáveis
src/test/
├── java/            # JUnit, Mockito/Spring Test e MockMvc
└── js/              # Node test runner
```

## Limitações atuais

- Não há contas de usuário, ranking ou salvamento de progresso.
- Não há dicas, anotações de candidatos, cronômetro ou desfazer.
- A verificação é feita sob demanda pelo botão **Verificar**; o jogo não bloqueia automaticamente uma jogada errada.
- A API é stateless: o navegador envia o quebra-cabeça e o tabuleiro atual para verificação. Para um produto com competição/ranking, seria necessário persistir o jogo no servidor e impedir adulteração do quebra-cabeça enviado pelo cliente.
- A geração do nível difícil pode levar um pouco mais de tempo porque cada remoção exige confirmar a unicidade da solução.

## Tecnologias

- Java 17
- Spring Boot 3.5
- Maven Wrapper
- HTML, CSS e JavaScript
- JUnit 5 e MockMvc
- Node.js test runner
- GitHub Actions

## Licença

Distribuído sob a licença MIT. Veja [LICENSE](LICENSE).
