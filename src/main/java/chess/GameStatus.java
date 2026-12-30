package chess.service;

public enum GameStatus {
    ACTIVE(false), CHECK(false), CHECKMATE(true), STALEMATE(true),
    DRAW_FIFTY_MOVES(true), DRAW_REPETITION(true), DRAW_MATERIAL(true);

    private final boolean over;

    GameStatus(boolean over) {
        this.over = over;
    }

    public boolean isOver() {
        return over;
    }
}
