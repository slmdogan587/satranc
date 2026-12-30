package chess.model;

import java.util.ArrayList;
import java.util.List;

/** Bir yönde engele kadar kayan taşlar (kale, fil, vezir). */
public abstract class SlidingPiece extends Piece {

    protected SlidingPiece(Side side) {
        super(side);
    }

    protected abstract int[][] directions();

    @Override
    public List<Move> pseudoMoves(Board board, Position from) {
        List<Move> moves = new ArrayList<>();
        for (int[] d : directions()) {
            Position to = from.offset(d[0], d[1]);
            while (to.isOnBoard()) {
                addIfAvailable(board, from, to, moves);
                if (board.get(to) != null) {
                    break;
                }
                to = to.offset(d[0], d[1]);
            }
        }
        return moves;
    }
}
