package chess;

public class Position {

    private final int row;
    private final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public static Position fromChessNotation(String square) {

        if(square.length() != 2)
            throw new IllegalArgumentException();

        char file = square.charAt(0);
        char rank = square.charAt(1);

        int col = file - 'a';
        int row = 8 - (rank - '0');

        return new Position(row, col);
    }

    @Override
    public boolean equals(Object obj) {

        if(this == obj)
            return true;

        if(!(obj instanceof Position))
            return false;

        Position other = (Position)obj;

        return row == other.row &&
               col == other.col;
    }

    @Override
    public int hashCode() {
        return row * 31 + col;
    }
}