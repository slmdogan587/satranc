package chess.service;

import chess.model.*;
import chess.rules.*;
import java.util.*;

/** Oyunun durumu ve iş kuralları. Swing'den tamamen bağımsızdır. */
public class Game {
    private static final int MAX_NAME_LENGTH = 20;

    private final String whiteName;
    private final String blackName;
    private final Board startBoard;
    private final Side startSide;
    private final List<MoveValidator> validators = List.of(new TurnValidator(), new KingSafetyValidator());

    private final List<Move> history = new ArrayList<>();
    private final List<String> notation = new ArrayList<>();
    private final Map<String, Integer> positionCounts = new HashMap<>();
    private Board board;
    private Side turn;
    private int halfMoveClock;

    public Game(String whiteName, String blackName) {
        this(whiteName, blackName, Board.standard(), Side.WHITE);
    }

    /** Özel bir konumdan başlatır (testler için). */
    public Game(String whiteName, String blackName, Board start, Side firstTurn) {
        this.whiteName = checkName(whiteName);
        this.blackName = checkName(blackName);
        if (this.whiteName.equalsIgnoreCase(this.blackName)) {
            throw new IllegalArgumentException("Players must have different names");
        }
        this.startBoard = start.copy();
        this.startSide = firstTurn;
        reset();
    }

    private static String checkName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be empty");
        }
        String trimmed = name.strip();
        if (trimmed.length() > MAX_NAME_LENGTH || trimmed.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Player name must be 1-20 printable characters");
        }
        return trimmed;
    }

    private void reset() {
        board = startBoard.copy();
        turn = startSide;
        halfMoveClock = 0;
        history.clear();
        notation.clear();
        positionCounts.clear();
        positionCounts.put(positionKey(), 1);
    }

    public List<Move> legalMoves(Position from) {
        Piece piece = board.get(from);
        if (piece == null || getStatus().isOver()) {
            return List.of();
        }
        return validMoves(from, piece);
    }

    private List<Move> validMoves(Position from, Piece piece) {
        return piece.pseudoMoves(board, from).stream()
                .filter(m -> validators.stream().allMatch(v -> v.isValid(board, m, turn)))
                .toList();
    }

    private boolean hasAnyLegalMove() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position p = new Position(row, col);
                Piece piece = board.get(p);
                if (piece != null && piece.getSide() == turn && !validMoves(p, piece).isEmpty()) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Geçersiz hamlede istisna fırlatır ve hiçbir veriyi değiştirmez. */
    public void makeMove(Move move) throws IllegalMoveException {
        if (getStatus().isOver()) {
            throw new IllegalMoveException("The game is already over");
        }
        if (!legalMoves(move.from()).contains(move)) {
            throw new IllegalMoveException("Illegal move: " + move.from() + " to " + move.to());
        }
        Piece piece = board.get(move.from());
        boolean pawn = piece.getType() == PieceType.PAWN;
        boolean capture = board.get(move.to()) != null || (pawn && move.from().col() != move.to().col());
        String text = describe(piece, move, capture);

        board.apply(move);
        turn = turn.opposite();
        halfMoveClock = pawn || capture ? 0 : halfMoveClock + 1;
        history.add(move);
        positionCounts.merge(positionKey(), 1, Integer::sum);

        GameStatus status = getStatus();
        if (status == GameStatus.CHECKMATE) {
            text += "#";
        } else if (board.isInCheck(turn)) {
            text += "+";
        }
        notation.add(text);
    }

    private static String describe(Piece piece, Move move, boolean capture) {
        if (piece.getType() == PieceType.KING && Math.abs(move.to().col() - move.from().col()) == 2) {
            return move.to().col() == 6 ? "O-O" : "O-O-O";
        }
        String text = piece.getType().notation() + move.from() + (capture ? "x" : "-") + move.to();
        return move.promotion() == null ? text : text + "=" + move.promotion().notation();
    }

    /** Son hamleyi, baştan yeniden oynatarak geri alır. */
    public void undo() throws IllegalMoveException {
        if (history.isEmpty()) {
            throw new IllegalMoveException("There is no move to undo");
        }
        List<Move> previous = new ArrayList<>(history.subList(0, history.size() - 1));
        reset();
        for (Move move : previous) {
            makeMove(move);
        }
    }

    public GameStatus getStatus() {
        boolean check = board.isInCheck(turn);
        if (!hasAnyLegalMove()) {
            return check ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
        }
        if (insufficientMaterial()) {
            return GameStatus.DRAW_MATERIAL;
        }
        if (halfMoveClock >= 100) {
            return GameStatus.DRAW_FIFTY_MOVES;
        }
        if (positionCounts.getOrDefault(positionKey(), 0) >= 3) {
            return GameStatus.DRAW_REPETITION;
        }
        return check ? GameStatus.CHECK : GameStatus.ACTIVE;
    }

    /** Yalnız iki şah, ya da iki şah ve tek bir fil/at. */
    private boolean insufficientMaterial() {
        int minor = 0;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board.get(new Position(row, col));
                if (piece == null || piece.getType() == PieceType.KING) {
                    continue;
                }
                if (piece.getType() != PieceType.BISHOP && piece.getType() != PieceType.KNIGHT) {
                    return false;
                }
                minor++;
            }
        }
        return minor <= 1;
    }

    /** Tekrar kontrolü için konumun metin özeti: taşlar, sıra, rok ve geçerken alma hakları. */
    private String positionKey() {
        StringBuilder key = new StringBuilder(turn.name());
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position p = new Position(row, col);
                Piece piece = board.get(p);
                if (piece == null) {
                    key.append('.');
                    continue;
                }
                char code = piece.getType().code();
                key.append(piece.getSide() == Side.WHITE ? Character.toUpperCase(code) : code);
                if (piece.getSide() == turn) {
                    piece.pseudoMoves(board, p).stream()
                            .filter(m -> piece.getType() == PieceType.KING
                                    && Math.abs(m.to().col() - p.col()) == 2
                                    || m.to().equals(board.getEnPassantTarget())
                                    && piece.getType() == PieceType.PAWN)
                            .filter(m -> validators.stream().allMatch(v -> v.isValid(board, m, turn)))
                            .forEach(m -> key.append('[').append(m.to()).append(']'));
                }
            }
        }
        // Şu an kullanılamayan ama ileride geçerli olabilecek rok hakları
        for (Side side : Side.values()) {
            for (int col : new int[]{0, 7}) {
                boolean right = !board.isDisturbed(new Position(side.homeRow(), 4))
                        && !board.isDisturbed(new Position(side.homeRow(), col));
                key.append(right ? '1' : '0');
            }
        }
        return key.toString();
    }

    /** Dışarıya kopya verilir; asıl tahta değiştirilemez. */
    public Board getBoard() {
        return board.copy();
    }

    public Side getTurn() {
        return turn;
    }

    public List<Move> getHistory() {
        return List.copyOf(history);
    }

    public List<String> getNotation() {
        return List.copyOf(notation);
    }

    public String getName(Side side) {
        return side == Side.WHITE ? whiteName : blackName;
    }
}
