package chess.pieces;

import chess.Board;
import chess.Color;
import chess.Position;

public class Queen extends Piece {

    public Queen(Color color) {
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

        boolean rookMove =
                from.getRow() == to.getRow()
                || from.getCol() == to.getCol();

        boolean bishopMove =
                rowDiff == colDiff;

        if (!rookMove && !bishopMove)
            return false;

        return board.isPathClear(from, to);
    }

    @Override
    public char getDisplaySymbol() {
        return color == Color.WHITE ? 'Q' : 'q';
    }
}