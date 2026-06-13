package chess.pieces;

import chess.Board;
import chess.Color;
import chess.Position;

public class Bishop extends Piece {

    public Bishop(Color color) {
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

        if (rowDiff != colDiff)
            return false;

        return board.isPathClear(from, to);
    }

    @Override
    public char getDisplaySymbol() {
        return color == Color.WHITE ? 'B' : 'b';
    }
}