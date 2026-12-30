package chess.model;

import java.util.Objects;

/** promotion yalnızca piyon son sıraya ulaştığında doludur, diğer hamlelerde null. */
public record Move(Position from, Position to, PieceType promotion) {

    public Move {
        Objects.requireNonNull(from);
        Objects.requireNonNull(to);
        if (promotion == PieceType.KING || promotion == PieceType.PAWN) {
            throw new IllegalArgumentException("A pawn cannot be promoted to " + promotion);
        }
    }

    public Move(Position from, Position to) {
        this(from, to, null);
    }

    public static Move of(String from, String to) {
        return new Move(Position.of(from), Position.of(to));
    }
}
