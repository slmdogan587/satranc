package chess.rules;

import chess.model.Board;
import chess.model.Move;
import chess.model.Side;

/** Hamle sonrasında kendi şahı tehdit altında kalmamalı. */
public class KingSafetyValidator implements MoveValidator {
    @Override
    public boolean isValid(Board board, Move move, Side side) {
        Board copy = board.copy();
        copy.apply(move);
        return !copy.isInCheck(side);
    }
}
