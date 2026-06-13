package chess.pieces;

import chess.Board;
import chess.Color;
import chess.Position;

public abstract class Piece {
    protected Color color;
    protected boolean hasMoved = false;

    public Piece(Color color) {
        this.color = color;
    }

    public Color getColor() { return color; }
    public boolean hasMoved() { return hasMoved; }
    public void setHasMoved(boolean hasMoved) { this.hasMoved = hasMoved; }

    public abstract boolean isValidMove(Board board, Position from, Position to);
    public abstract char getDisplaySymbol();
}
