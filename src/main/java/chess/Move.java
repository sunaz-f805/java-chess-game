package chess;

public class Move {
    private final Position from;
    private final Position to;
    private final Character promotionChoice;

    public Move(Position from, Position to) {
        this(from, to, null);
    }

    public Move(Position from, Position to, Character promotionChoice) {
        this.from = from;
        this.to = to;
        this.promotionChoice = promotionChoice == null ? null : Character.toUpperCase(promotionChoice);
    }

    public Position getFrom() {
        return from;
    }

    public Position getTo() {
        return to;
    }

    public Character getPromotionChoice() {
        return promotionChoice;
    }

    public boolean hasPromotionChoice() {
        return promotionChoice != null;
    }
}
