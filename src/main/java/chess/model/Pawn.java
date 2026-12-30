package chess.model;

import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece {

    public Pawn(Side side) {
        super(side);
    }

    @Override
    public List<Move> pseudoMoves(Board board, Position from) {
        List<Move> moves = new ArrayList<>();
        int dir = getSide().forward();
        Position one = from.offset(dir, 0);
        if (one.isOnBoard() && board.get(one) == null) {
            add(from, one, moves);
            Position two = from.offset(2 * dir, 0);
            if (from.row() == getSide().homeRow() + dir && board.get(two) == null) {
                add(from, two, moves);
            }
        }
        for (int dc : new int[]{-1, 1}) {
            Position to = from.offset(dir, dc);
            if (!to.isOnBoard()) {
                continue;
            }
            Piece target = board.get(to);
            boolean capture = target != null && target.getSide() != getSide();
            boolean enPassant = to.equals(board.getEnPassantTarget())
                    && to.row() == (getSide() == Side.WHITE ? 5 : 2);
            if (capture || enPassant) {
                add(from, to, moves);
            }
        }
        return moves;
    }

    @Override
    public boolean attacks(Board board, Position from, Position target) {
        return target.row() - from.row() == getSide().forward() && Math.abs(target.col() - from.col()) == 1;
    }

    /** Son sıraya varan hamle dört terfi seçeneğine dönüşür. */
    private void add(Position from, Position to, List<Move> moves) {
        if (to.row() == getSide().opposite().homeRow()) {
            for (PieceType type : new PieceType[]{PieceType.QUEEN, PieceType.ROOK,
                    PieceType.BISHOP, PieceType.KNIGHT}) {
                moves.add(new Move(from, to, type));
            }
        } else {
            moves.add(new Move(from, to));
        }
    }

    @Override
    public PieceType getType() {
        return PieceType.PAWN;
    }

    @Override
    public String getSymbol() {
        return "\u265F";
    }
}
