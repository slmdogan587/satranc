package chess.model;

public enum PieceType {
    KING("K", 'k'), QUEEN("Q", 'q'), ROOK("R", 'r'), BISHOP("B", 'b'), KNIGHT("N", 'n'), PAWN("", 'p');

    private final String notation;
    private final char code;

    PieceType(String notation, char code) {
        this.notation = notation;
        this.code = code;
    }

    public String notation() {
        return notation;
    }

    public char code() {
        return code;
    }
}
