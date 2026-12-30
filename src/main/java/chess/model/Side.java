package chess.model;

public enum Side {
    WHITE, BLACK;

    public Side opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    /** Piyonların ilerleme yönü (satır artışı). */
    public int forward() {
        return this == WHITE ? 1 : -1;
    }

    /** Şah ve kalelerin başlangıç satırı. */
    public int homeRow() {
        return this == WHITE ? 0 : 7;
    }
}
