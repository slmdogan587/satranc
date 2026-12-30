package chess.model;

import java.util.List;

public class King extends Piece {
    private static final int[][] STEPS = {{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}};

    public King(Side side) {
        super(side);
    }

    @Override
    public List<Move> pseudoMoves(Board board, Position from) {
        List<Move> moves = stepMoves(board, from, STEPS);
        addCastling(board, from, moves, 7, 6, 5);     // kısa rok
        addCastling(board, from, moves, 0, 2, 3, 1);  // uzun rok
        return moves;
    }

    /** Rok sadece komşu kareleri tehdit etmez; bu yüzden ayrı tanımlanır (özyinelemeyi de önler). */
    @Override
    public boolean attacks(Board board, Position from, Position target) {
        int dr = Math.abs(from.row() - target.row());
        int dc = Math.abs(from.col() - target.col());
        return Math.max(dr, dc) == 1;
    }

    private void addCastling(Board board, Position from, List<Move> moves,
                             int rookCol, int kingTarget, int passCol, int... extraEmpty) {
        int row = getSide().homeRow();
        Position home = new Position(row, 4);
        Position rookHome = new Position(row, rookCol);
        Piece rook = board.get(rookHome);
        if (!from.equals(home) || board.isDisturbed(home) || board.isDisturbed(rookHome)
                || rook == null || rook.getType() != PieceType.ROOK || rook.getSide() != getSide()) {
            return;
        }
        Position pass = new Position(row, passCol);
        Position to = new Position(row, kingTarget);
        if (board.get(pass) != null || board.get(to) != null) {
            return;
        }
        for (int col : extraEmpty) {
            if (board.get(new Position(row, col)) != null) {
                return;
            }
        }
        Side enemy = getSide().opposite();
        // Şah çekiliyken veya tehdit edilen kareden geçerek rok yapılamaz
        if (!board.isAttacked(home, enemy) && !board.isAttacked(pass, enemy) && !board.isAttacked(to, enemy)) {
            moves.add(new Move(from, to));
        }
    }

    @Override
    public PieceType getType() {
        return PieceType.KING;
    }

    @Override
    public String getSymbol() {
        return "\u265A";
    }
}
