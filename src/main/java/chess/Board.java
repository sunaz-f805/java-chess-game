package chess;

import chess.pieces.Bishop;
import chess.pieces.King;
import chess.pieces.Knight;
import chess.pieces.Pawn;
import chess.pieces.Piece;
import chess.pieces.Queen;
import chess.pieces.Rook;

public class Board {
    private final Piece[][] grid;
    private Move lastMove;

    public Board() {
        this.grid = new Piece[8][8];
        setupInitialPosition();
    }

    private void setupInitialPosition() {
        setupBlackPieces();
        setupWhitePieces();
    }

    private void setupBlackPieces() {
        grid[0][0] = new Rook(Color.BLACK);
        grid[0][1] = new Knight(Color.BLACK);
        grid[0][2] = new Bishop(Color.BLACK);
        grid[0][3] = new Queen(Color.BLACK);
        grid[0][4] = new King(Color.BLACK);
        grid[0][5] = new Bishop(Color.BLACK);
        grid[0][6] = new Knight(Color.BLACK);
        grid[0][7] = new Rook(Color.BLACK);

        for (int col = 0; col < 8; col++) {
            grid[1][col] = new Pawn(Color.BLACK);
        }
    }

    private void setupWhitePieces() {
        grid[7][0] = new Rook(Color.WHITE);
        grid[7][1] = new Knight(Color.WHITE);
        grid[7][2] = new Bishop(Color.WHITE);
        grid[7][3] = new Queen(Color.WHITE);
        grid[7][4] = new King(Color.WHITE);
        grid[7][5] = new Bishop(Color.WHITE);
        grid[7][6] = new Knight(Color.WHITE);
        grid[7][7] = new Rook(Color.WHITE);

        for (int col = 0; col < 8; col++) {
            grid[6][col] = new Pawn(Color.WHITE);
        }
    }

    public Piece getPiece(Position position) {
        if (!isInsideBoard(position)) {
            return null;
        }
        return grid[position.getRow()][position.getCol()];
    }

    public void setPiece(Position position, Piece piece) {
        if (isInsideBoard(position)) {
            grid[position.getRow()][position.getCol()] = piece;
        }
    }

    public Move getLastMove() {
        return lastMove;
    }

    public boolean isEmpty(Position position) {
        return isInsideBoard(position) && getPiece(position) == null;
    }

    public boolean hasEnemyPiece(Position position, Color color) {
        Piece piece = getPiece(position);
        return piece != null && piece.getColor() != color;
    }

    public boolean hasOwnPiece(Position position, Color color) {
        Piece piece = getPiece(position);
        return piece != null && piece.getColor() == color;
    }

    public boolean isInsideBoard(Position position) {
        return position != null
                && position.getRow() >= 0
                && position.getRow() < 8
                && position.getCol() >= 0
                && position.getCol() < 8;
    }

    public boolean isPathClear(Position from, Position to) {
        int rowStep = Integer.compare(to.getRow(), from.getRow());
        int colStep = Integer.compare(to.getCol(), from.getCol());

        int currentRow = from.getRow() + rowStep;
        int currentCol = from.getCol() + colStep;

        while (currentRow != to.getRow() || currentCol != to.getCol()) {
            if (grid[currentRow][currentCol] != null) {
                return false;
            }

            currentRow += rowStep;
            currentCol += colStep;
        }

        return true;
    }

    public boolean isLegalMove(Color color, Move move) {
        if (move == null || !isInsideBoard(move.getFrom()) || !isInsideBoard(move.getTo())) {
            return false;
        }

        Position from = move.getFrom();
        Position to = move.getTo();
        Piece piece = getPiece(from);

        if (piece == null || piece.getColor() != color) {
            return false;
        }

        if (from.getRow() == to.getRow() && from.getCol() == to.getCol()) {
            return false;
        }

        if (hasOwnPiece(to, color)) {
            return false;
        }

        if (!isPseudoLegalMove(piece, from, to)) {
            return false;
        }

        return canMoveSafely(color, move);
    }

    private boolean isPseudoLegalMove(Piece piece, Position from, Position to) {
        if (piece instanceof Pawn) {
            return isLegalPawnMove(piece, from, to);
        }

        if (piece instanceof Knight) {
            return isLegalKnightMove(from, to);
        }

        if (piece instanceof Bishop) {
            return isLegalBishopMove(from, to);
        }

        if (piece instanceof Rook) {
            return isLegalRookMove(from, to);
        }

        if (piece instanceof Queen) {
            return isLegalQueenMove(from, to);
        }

        if (piece instanceof King) {
            return isLegalKingMove(piece, from, to);
        }

        return false;
    }

    private boolean isLegalPawnMove(Piece pawn, Position from, Position to) {
        int direction = pawn.getColor() == Color.WHITE ? -1 : 1;
        int startRow = pawn.getColor() == Color.WHITE ? 6 : 1;
        int rowDiff = to.getRow() - from.getRow();
        int colDiff = to.getCol() - from.getCol();

        if (colDiff == 0 && rowDiff == direction && isEmpty(to)) {
            return true;
        }

        if (colDiff == 0
                && rowDiff == 2 * direction
                && from.getRow() == startRow
                && !pawn.hasMoved()
                && isEmpty(to)
                && isEmpty(new Position(from.getRow() + direction, from.getCol()))) {
            return true;
        }

        if (Math.abs(colDiff) == 1 && rowDiff == direction && hasEnemyPiece(to, pawn.getColor())) {
            return true;
        }

        return isEnPassantMove(pawn, from, to);
    }

    private boolean isEnPassantMove(Piece pawn, Position from, Position to) {
        if (!(pawn instanceof Pawn) || lastMove == null) {
            return false;
        }

        int direction = pawn.getColor() == Color.WHITE ? -1 : 1;
        int enPassantRow = pawn.getColor() == Color.WHITE ? 3 : 4;

        if (from.getRow() != enPassantRow) {
            return false;
        }

        if (to.getRow() - from.getRow() != direction || Math.abs(to.getCol() - from.getCol()) != 1) {
            return false;
        }

        if (!isEmpty(to)) {
            return false;
        }

        Position lastFrom = lastMove.getFrom();
        Position lastTo = lastMove.getTo();
        Piece lastMovedPiece = getPiece(lastTo);

        if (!(lastMovedPiece instanceof Pawn) || lastMovedPiece.getColor() == pawn.getColor()) {
            return false;
        }

        if (lastTo.getRow() != from.getRow() || lastTo.getCol() != to.getCol()) {
            return false;
        }

        return Math.abs(lastTo.getRow() - lastFrom.getRow()) == 2;
    }

    private boolean isLegalKnightMove(Position from, Position to) {
        int rowDiff = Math.abs(to.getRow() - from.getRow());
        int colDiff = Math.abs(to.getCol() - from.getCol());

        return (rowDiff == 2 && colDiff == 1) || (rowDiff == 1 && colDiff == 2);
    }

    private boolean isLegalBishopMove(Position from, Position to) {
        return Math.abs(to.getRow() - from.getRow()) == Math.abs(to.getCol() - from.getCol())
                && isPathClear(from, to);
    }

    private boolean isLegalRookMove(Position from, Position to) {
        return (from.getRow() == to.getRow() || from.getCol() == to.getCol())
                && isPathClear(from, to);
    }

    private boolean isLegalQueenMove(Position from, Position to) {
        return isLegalRookMove(from, to) || isLegalBishopMove(from, to);
    }

    private boolean isLegalKingMove(Piece king, Position from, Position to) {
        int rowDiff = Math.abs(to.getRow() - from.getRow());
        int colDiff = Math.abs(to.getCol() - from.getCol());

        if (rowDiff <= 1 && colDiff <= 1) {
            return !isSquareAttacked(to, king.getColor().opposite());
        }

        return isCastlingMove(king, from, to);
    }

    private boolean isCastlingMove(Piece king, Position from, Position to) {
        if (!(king instanceof King) || king.hasMoved()) {
            return false;
        }

        if (from.getRow() != to.getRow() || Math.abs(to.getCol() - from.getCol()) != 2) {
            return false;
        }

        if (isInCheck(king.getColor())) {
            return false;
        }

        int rookCol = to.getCol() > from.getCol() ? 7 : 0;
        int rookTargetCol = to.getCol() > from.getCol() ? 5 : 3;
        int kingStepCol = to.getCol() > from.getCol() ? 1 : -1;

        Position rookPosition = new Position(from.getRow(), rookCol);
        Piece rook = getPiece(rookPosition);

        if (!(rook instanceof Rook) || rook.getColor() != king.getColor() || rook.hasMoved()) {
            return false;
        }

        if (!isPathClear(from, rookPosition)) {
            return false;
        }

        Position passingSquare = new Position(from.getRow(), from.getCol() + kingStepCol);
        Position destinationSquare = to;

        if (isSquareAttacked(passingSquare, king.getColor().opposite())) {
            return false;
        }

        if (isSquareAttacked(destinationSquare, king.getColor().opposite())) {
            return false;
        }

        return getPiece(new Position(from.getRow(), rookTargetCol)) == null;
    }

    public void movePiece(Move move) {
        Position from = move.getFrom();
        Position to = move.getTo();
        Piece piece = getPiece(from);

        boolean enPassant = piece instanceof Pawn && from.getCol() != to.getCol() && isEmpty(to);
        boolean castling = piece instanceof King && Math.abs(to.getCol() - from.getCol()) == 2;

        if (enPassant) {
            grid[from.getRow()][to.getCol()] = null;
        }

        if (castling) {
            int rookCol = to.getCol() > from.getCol() ? 7 : 0;
            int rookTargetCol = to.getCol() > from.getCol() ? 5 : 3;
            Piece rook = grid[from.getRow()][rookCol];

            grid[from.getRow()][rookTargetCol] = rook;
            grid[from.getRow()][rookCol] = null;

            if (rook != null) {
                rook.setHasMoved(true);
            }
        }

        grid[to.getRow()][to.getCol()] = piece;
        grid[from.getRow()][from.getCol()] = null;

        piece.setHasMoved(true);

        if (piece instanceof Pawn && (to.getRow() == 0 || to.getRow() == 7)) {
            grid[to.getRow()][to.getCol()] = createPromotionPiece(piece.getColor(), move.getPromotionChoice());
        }

        lastMove = new Move(from, to, move.getPromotionChoice());
    }

    public void movePiece(Position from, Position to) {
        movePiece(new Move(from, to));
    }

    private Piece createPromotionPiece(Color color, Character promotionChoice) {
        char choice = promotionChoice == null ? 'Q' : Character.toUpperCase(promotionChoice);

        switch (choice) {
            case 'R':
                return new Rook(color);
            case 'B':
                return new Bishop(color);
            case 'N':
                return new Knight(color);
            case 'Q':
            default:
                return new Queen(color);
        }
    }

    public boolean isInCheck(Color color) {
        Position kingPosition = findKing(color);

        if (kingPosition == null) {
            return false;
        }

        return isSquareAttacked(kingPosition, color.opposite());
    }

    private Position findKing(Color color) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = grid[row][col];

                if (piece instanceof King && piece.getColor() == color) {
                    return new Position(row, col);
                }
            }
        }

        return null;
    }

    public boolean isSquareAttacked(Position square, Color attackingColor) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece attacker = grid[row][col];

                if (attacker != null && attacker.getColor() == attackingColor) {
                    Position attackerPosition = new Position(row, col);

                    if (attacksSquare(attacker, attackerPosition, square)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private boolean attacksSquare(Piece attacker, Position from, Position target) {
        int rowDiff = target.getRow() - from.getRow();
        int colDiff = target.getCol() - from.getCol();

        if (attacker instanceof Pawn) {
            int direction = attacker.getColor() == Color.WHITE ? -1 : 1;
            return rowDiff == direction && Math.abs(colDiff) == 1;
        }

        if (attacker instanceof Knight) {
            return isLegalKnightMove(from, target);
        }

        if (attacker instanceof Bishop) {
            return Math.abs(rowDiff) == Math.abs(colDiff) && isPathClear(from, target);
        }

        if (attacker instanceof Rook) {
            return (rowDiff == 0 || colDiff == 0) && isPathClear(from, target);
        }

        if (attacker instanceof Queen) {
            return ((rowDiff == 0 || colDiff == 0)
                    || Math.abs(rowDiff) == Math.abs(colDiff))
                    && isPathClear(from, target);
        }

        if (attacker instanceof King) {
            return Math.abs(rowDiff) <= 1 && Math.abs(colDiff) <= 1;
        }

        return false;
    }

    public boolean canMoveSafely(Color color, Position from, Position to) {
        return canMoveSafely(color, new Move(from, to));
    }

    public boolean canMoveSafely(Color color, Move move) {
        Position from = move.getFrom();
        Position to = move.getTo();

        Piece movingPiece = getPiece(from);
        Piece capturedPiece = getPiece(to);
        Move originalLastMove = lastMove;

        boolean movingPieceHadMoved = movingPiece != null && movingPiece.hasMoved();

        Position enPassantCapturedPosition = null;
        Piece enPassantCapturedPiece = null;

        Position rookFrom = null;
        Position rookTo = null;
        Piece rookPiece = null;
        boolean rookHadMoved = false;

        if (movingPiece instanceof Pawn && from.getCol() != to.getCol() && isEmpty(to)) {
            enPassantCapturedPosition = new Position(from.getRow(), to.getCol());
            enPassantCapturedPiece = getPiece(enPassantCapturedPosition);
        }

        if (movingPiece instanceof King && Math.abs(to.getCol() - from.getCol()) == 2) {
            int rookCol = to.getCol() > from.getCol() ? 7 : 0;
            int rookTargetCol = to.getCol() > from.getCol() ? 5 : 3;

            rookFrom = new Position(from.getRow(), rookCol);
            rookTo = new Position(from.getRow(), rookTargetCol);
            rookPiece = getPiece(rookFrom);
            rookHadMoved = rookPiece != null && rookPiece.hasMoved();
        }

        if (enPassantCapturedPosition != null) {
            setPiece(enPassantCapturedPosition, null);
        }

        if (rookFrom != null && rookTo != null) {
            setPiece(rookTo, rookPiece);
            setPiece(rookFrom, null);
        }

        setPiece(to, movingPiece);
        setPiece(from, null);

        boolean safe = !isInCheck(color);

        setPiece(from, movingPiece);
        setPiece(to, capturedPiece);

        if (movingPiece != null) {
            movingPiece.setHasMoved(movingPieceHadMoved);
        }

        if (enPassantCapturedPosition != null) {
            setPiece(enPassantCapturedPosition, enPassantCapturedPiece);
        }

        if (rookFrom != null && rookTo != null) {
            setPiece(rookFrom, rookPiece);
            setPiece(rookTo, null);

            if (rookPiece != null) {
                rookPiece.setHasMoved(rookHadMoved);
            }
        }

        lastMove = originalLastMove;

        return safe;
    }

    public boolean hasAnyLegalMove(Color color) {
        for (int fromRow = 0; fromRow < 8; fromRow++) {
            for (int fromCol = 0; fromCol < 8; fromCol++) {
                Piece piece = grid[fromRow][fromCol];

                if (piece != null && piece.getColor() == color) {
                    Position from = new Position(fromRow, fromCol);

                    for (int toRow = 0; toRow < 8; toRow++) {
                        for (int toCol = 0; toCol < 8; toCol++) {
                            Position to = new Position(toRow, toCol);

                            if (isLegalMove(color, new Move(from, to))) {
                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public void printBoard() {
        System.out.println();
        System.out.println("    a b c d e f g h");
        System.out.println("  +-----------------+");

        for (int row = 0; row < 8; row++) {
            int rank = 8 - row;

            System.out.print(rank + " | ");

            for (int col = 0; col < 8; col++) {
                Piece piece = grid[row][col];

                if (piece == null) {
                    System.out.print(". ");
                } else {
                    System.out.print(piece.getDisplaySymbol() + " ");
                }
            }

            System.out.println("| " + rank);
        }

        System.out.println("  +-----------------+");
        System.out.println("    a b c d e f g h");
        System.out.println();
    }
}
