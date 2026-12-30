package chess.rules;

import chess.model.Board;
import chess.model.Move;
import chess.model.Side;
import chess.model.*;

/** Varyant kural: rok yapılamaz. */
public class NoCastlingValidator implements MoveValidator {
    @Override
    public boolean isValid(Board board, Move move, Side side) {
        Piece piece = board.get(move.from());
        return piece == null || piece.getType() != PieceType.KING
                || Math.abs(move.to().col() - move.from().col()) != 2;
    }
}
/** Bir hamlenin uyması gereken tek bir kural. */
public interface MoveValidator {
    boolean isValid(Board board, Move move, Side side);
}
