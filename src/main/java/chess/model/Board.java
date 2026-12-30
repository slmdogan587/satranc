package chess.model;

import java.util.HashSet;
import java.util.Set;

public class Board {
    private final Piece[][] squares = new Piece[8][8];
    private final Set<Position> disturbed = new HashSet<>();
    private Position enPassantTarget;

    public static Board standard() {
        Board board = new Board();
        for (Side side : Side.values()) {
            int row = side.homeRow();
            Piece[] back = {new Rook(side), new Knight(side), new Bishop(side), new Queen(side),
                    new King(side), new Bishop(side), new Knight(side), new Rook(side)};
            for (int col = 0; col < 8; col++) {
                board.squares[row][col] = back[col];
                board.squares[row + side.forward()][col] = new Pawn(side);
            }
        }
        return board;
    }

    public Board copy() {
        Board copy = new Board();
        for (int row = 0; row < 8; row++) {
            copy.squares[row] = squares[row].clone();
        }
        copy.disturbed.addAll(disturbed);
        copy.enPassantTarget = enPassantTarget;
        return copy;
    }

    public Piece get(Position p) {
        return squares[p.row()][p.col()];
    }

    public void put(Position p, Piece piece) {
        if (!p.isOnBoard()) {
            throw new IllegalArgumentException("Square is outside the board");
        }
        squares[p.row()][p.col()] = piece;
    }

    public Position getEnPassantTarget() {
        return enPassantTarget;
    }

    public boolean isDisturbed(Position p) {
        return disturbed.contains(p);
    }

    public Position findKing(Side side) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = squares[row][col];
                if (piece != null && piece.getSide() == side && piece.getType() == PieceType.KING) {
                    return new Position(row, col);
                }
            }
        }
        throw new IllegalStateException("No king on the board for " + side);
    }

    public boolean isAttacked(Position target, Side attacker) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = squares[row][col];
                if (piece != null && piece.getSide() == attacker
                        && piece.attacks(this, new Position(row, col), target)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isInCheck(Side side) {
        return isAttacked(findKing(side), side.opposite());
    }

    public void apply(Move move) {
        Position from = move.from();
        Position to = move.to();
        Piece piece = get(from);
        if (piece == null) {
            throw new IllegalStateException("No piece on " + from);
        }
        if (piece.getType() == PieceType.PAWN && from.col() != to.col() && get(to) == null) {
            put(new Position(from.row(), to.col()), null);
        }
        if (piece.getType() == PieceType.KING && Math.abs(to.col() - from.col()) == 2) {
            Position rookFrom = new Position(from.row(), to.col() == 6 ? 7 : 0);
            Position rookTo = new Position(from.row(), to.col() == 6 ? 5 : 3);
            put(rookTo, get(rookFrom));
            put(rookFrom, null);
        }
        put(to, move.promotion() == null ? piece : promote(move.promotion(), piece.getSide()));
        put(from, null);
        disturbed.add(from);
        disturbed.add(to);
        enPassantTarget = piece.getType() == PieceType.PAWN && Math.abs(to.row() - from.row()) == 2
                ? new Position((from.row() + to.row()) / 2, from.col())
                : null;
    }

    private static Piece promote(PieceType type, Side side) {
        return switch (type) {
            case QUEEN -> new Queen(side);
            case ROOK -> new Rook(side);
            case BISHOP -> new Bishop(side);
            case KNIGHT -> new Knight(side);
            default -> throw new IllegalArgumentException("Cannot promote to " + type);
        };
    }
}
