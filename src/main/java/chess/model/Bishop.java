package chess.model;

public class Bishop extends SlidingPiece {
    private static final int[][] DIRECTIONS = {{1,1},{1,-1},{-1,1},{-1,-1}};

    public Bishop(Side side) {
        super(side);
    }

    @Override
    protected int[][] directions() {
        return DIRECTIONS;
    }

    @Override
    public PieceType getType() {
        return PieceType.BISHOP;
    }

    @Override
    public String getSymbol() {
        return "\u265D";
    }
}
