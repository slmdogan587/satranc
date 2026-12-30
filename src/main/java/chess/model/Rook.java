package chess.model;

public class Rook extends SlidingPiece {
    private static final int[][] DIRECTIONS = {{1,0},{-1,0},{0,1},{0,-1}};

    public Rook(Side side) {
        super(side);
    }

    @Override
    protected int[][] directions() {
        return DIRECTIONS;
    }

    @Override
    public PieceType getType() {
        return PieceType.ROOK;
    }

    @Override
    public String getSymbol() {
        return "\u265C";
    }
}
