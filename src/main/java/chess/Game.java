package chess;

import java.util.Scanner;

public class Game {
    private final Board board;
    private Color currentTurn;
    private boolean gameOver;

    public Game() {
        this.board = new Board();
        this.currentTurn = Color.WHITE;
        this.gameOver = false;
    }

    public void start() {
        Scanner scanner = new Scanner(System.in);

        while (!gameOver) {
            board.printBoard();
            System.out.println(currentTurn + "'s turn. Enter move (e.g., e2 e4 or e7 e8 Q):");

            String input = scanner.nextLine().trim();

            if (input.equalsIgnoreCase("exit") || input.equalsIgnoreCase("quit")) {
                gameOver = true;
                break;
            }

            Move move = parseMove(input);

            if (move != null && makeMove(move)) {
                currentTurn = currentTurn.opposite();
            } else {
                System.out.println("Invalid move! Try again.");
            }
        }

        scanner.close();
    }

    private Move parseMove(String input) {
        try {
            String[] parts = input.trim().split("\\s+");

            if (parts.length < 2 || parts.length > 3) {
                return null;
            }

            Position from = Position.fromChessNotation(parts[0]);
            Position to = Position.fromChessNotation(parts[1]);

            Character promotionChoice = null;

            if (parts.length == 3 && !parts[2].isEmpty()) {
                char choice = Character.toUpperCase(parts[2].charAt(0));

                if (choice != 'Q' && choice != 'R' && choice != 'B' && choice != 'N') {
                    return null;
                }

                promotionChoice = choice;
            }

            return new Move(from, to, promotionChoice);
        } catch (Exception exception) {
            return null;
        }
    }

    private boolean makeMove(Move move) {
        if (!board.isLegalMove(currentTurn, move)) {
            return false;
        }

        board.movePiece(move);
        updateGameState();

        return true;
    }

    private void updateGameState() {
        Color opponent = currentTurn.opposite();

        if (board.isInCheck(opponent)) {
            if (!board.hasAnyLegalMove(opponent)) {
                board.printBoard();
                System.out.println("Checkmate! " + currentTurn + " wins!");
                gameOver = true;
            } else {
                System.out.println("Check!");
            }

            return;
        }

        if (!board.hasAnyLegalMove(opponent)) {
            board.printBoard();
            System.out.println("Stalemate! Draw!");
            gameOver = true;
        }
    }
}
