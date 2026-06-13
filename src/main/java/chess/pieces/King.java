package chess.pieces;

import chess.Board;
import chess.Color;
import chess.Position;

public class King extends Piece {

    public King(Color color) {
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

        // Castling
        if (rowDiff == 0 && colDiff == 2)
            return true;

        return rowDiff <= 1 && colDiff <= 1;
    }

    @Override
    public char getDisplaySymbol() {
        return color == Color.WHITE ? 'K' : 'k';
    }
}