package chess.pieces;

import chess.Board;
import chess.Color;
import chess.Position;

public class Rook extends Piece {

    public Rook(Color color) {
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

        boolean sameRow =
                from.getRow() == to.getRow();

        boolean sameCol =
                from.getCol() == to.getCol();

        if (!sameRow && !sameCol)
            return false;

        return board.isPathClear(from, to);
    }

    @Override
    public char getDisplaySymbol() {
        return color == Color.WHITE ? 'R' : 'r';
    }
}