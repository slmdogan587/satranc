package chess.model;

import java.util.List;

public class Knight extends Piece {
    private static final int[][] JUMPS = {{2,1},{2,-1},{-2,1},{-2,-1},{1,2},{1,-2},{-1,2},{-1,-2}};

    public Knight(Side side) {
        super(side);
    }

    @Override
    public List<Move> pseudoMoves(Board board, Position from) {
        return stepMoves(board, from, JUMPS);
    }

    @Override
    public PieceType getType() {
        return PieceType.KNIGHT;
    }

    @Override
    public String getSymbol() {
        return "\u265E";
    }
}
