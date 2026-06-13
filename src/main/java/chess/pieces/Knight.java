package chess.pieces;

import chess.Board;
import chess.Color;
import chess.Position;

public class Knight extends Piece {

    public Knight(Color color) {
        super(color);
    }

    @Override
    public boolean isValidMove(Board board,
                               Position from,
                               Position to) {

        if (from.equals(to))
            return false;

        if (board.hasOwnPiece(to, color))
            return false;

        int rowDiff =
                Math.abs(to.getRow() - from.getRow());

        int colDiff =
                Math.abs(to.getCol() - from.getCol());

        return (rowDiff == 2 && colDiff == 1)
                || (rowDiff == 1 && colDiff == 2);
    }

    @Override
    public char getDisplaySymbol() {
        return color == Color.WHITE ? 'N' : 'n';
    }
}