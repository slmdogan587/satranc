package chess.model;

import java.util.ArrayList;
import java.util.List;

/** Tüm taşların soyut üst sınıfı. Taşlar değişmez (immutable) nesnelerdir. */
public abstract class Piece {
    private final Side side;

    protected Piece(Side side) {
        this.side = side;
    }

    public Side getSide() {
        return side;
    }

    public abstract PieceType getType();

    /** Unicode satranç sembolü. */
    public abstract String getSymbol();

    /** Şah güvenliği dikkate alınmadan taşın hareket kuralına uyan hamleler. */
    public abstract List<Move> pseudoMoves(Board board, Position from);

    /** Bu taş verilen kareyi tehdit ediyor mu? Piyon ve şah bunu değiştirir. */
    public boolean attacks(Board board, Position from, Position target) {
        return pseudoMoves(board, from).stream().anyMatch(m -> m.to().equals(target));
    }

    /** Kare tahtadaysa ve boşsa ya da rakip taş varsa hamleyi ekler. */
    protected void addIfAvailable(Board board, Position from, Position to, List<Move> moves) {
        if (to.isOnBoard() && (board.get(to) == null || board.get(to).getSide() != side)) {
            moves.add(new Move(from, to));
        }
    }

    protected List<Move> stepMoves(Board board, Position from, int[][] offsets) {
        List<Move> moves = new ArrayList<>();
        for (int[] o : offsets) {
            addIfAvailable(board, from, from.offset(o[0], o[1]), moves);
        }
        return moves;
    }
}
