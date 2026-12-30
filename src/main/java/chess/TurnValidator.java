package chess.rules;

import chess.model.*;

/** Sırası gelen oyuncu kendi taşını oynatmalı; şah hiçbir zaman alınamaz. */
public class TurnValidator implements MoveValidator {
    @Override
    public boolean isValid(Board board, Move move, Side side) {
        Piece piece = board.get(move.from());
        Piece target = board.get(move.to());
        return piece != null && piece.getSide() == side
                && (target == null || target.getType() != PieceType.KING);
    }
}
