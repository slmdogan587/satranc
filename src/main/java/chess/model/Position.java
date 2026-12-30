package chess.model;

/** Tahtadaki bir kare. row 0 = 1. yatay, col 0 = a sütunu. */
public record Position(int row, int col) {

    public boolean isOnBoard() {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    public Position offset(int dRow, int dCol) {
        return new Position(row + dRow, col + dCol);
    }

    public static Position of(String text) {
        if (text == null || !text.matches("[a-h][1-8]")) {
            throw new IllegalArgumentException("Invalid square: " + text);
        }
        return new Position(text.charAt(1) - '1', text.charAt(0) - 'a');
    }

    @Override
    public String toString() {
        return "" + (char) ('a' + col) + (row + 1);
    }
}
