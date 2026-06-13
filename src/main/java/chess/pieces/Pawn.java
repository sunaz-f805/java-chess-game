package chess.pieces;

import chess.*;

public class Pawn extends Piece {
    public Pawn(Color color) { super(color); }

    @Override
    public boolean isValidMove(Board board, Position from, Position to) {
        int dir = (color == Color.WHITE) ? -1 : 1;
        int rowDiff = to.getRow() - from.getRow();
        int colDiff = Math.abs(to.getCol() - from.getCol());

        // حرکت مستقیم
        if (colDiff == 0) {
            if (rowDiff == dir && board.isEmpty(to)) return true;
            if (!hasMoved && rowDiff == 2 * dir && board.isEmpty(to) && board.isEmpty(new Position(from.getRow() + dir, from.getCol()))) return true;
        } 
        // زدن مهره
        else if (colDiff == 1 && rowDiff == dir) {
            if (board.getPiece(to) != null && board.getPiece(to).getColor() != color) return true;
            
            // En Passant
            Move last = board.getLastMove();
            if (last != null && board.getPiece(last.getTo()) instanceof Pawn && 
                Math.abs(last.getTo().getRow() - last.getFrom().getRow()) == 2 &&
                last.getTo().getRow() == from.getRow() && last.getTo().getCol() == to.getCol()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public char getDisplaySymbol() { return color == Color.WHITE ? 'P' : 'p'; }
}
