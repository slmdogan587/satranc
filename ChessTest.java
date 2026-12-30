package chess;

import static org.junit.Assert.*;

import chess.model.*;
import chess.persistence.*;
import chess.rules.*;
import chess.service.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class ChessTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private static Position at(String square) {
        return Position.of(square);
    }

    private static Game newGame() {
        return new Game("Ada", "Bora");
    }

    private static void play(Game game, String... moves) throws IllegalMoveException {
        for (String m : moves) {
            game.makeMove(Move.of(m.substring(0, 2), m.substring(2)));
        }
    }

    private static Board kings(String white, String black) {
        Board board = new Board();
        board.put(at(white), new King(Side.WHITE));
        board.put(at(black), new King(Side.BLACK));
        return board;
    }

    private static int movesOf(Piece piece, String square) {
        Board board = new Board();
        board.put(at(square), piece);
        return piece.pseudoMoves(board, at(square)).size();
    }

    @Test
    public void eachSubclassMovesDifferentlyThroughPieceReference() {
        assertEquals(14, movesOf(new Rook(Side.WHITE), "d4"));
        assertEquals(13, movesOf(new Bishop(Side.WHITE), "d4"));
        assertEquals(27, movesOf(new Queen(Side.WHITE), "d4"));
        assertEquals(8, movesOf(new Knight(Side.WHITE), "d4"));
        assertEquals(2, movesOf(new Knight(Side.WHITE), "a1"));
        assertEquals(8, movesOf(new King(Side.WHITE), "d4"));
        assertEquals(2, movesOf(new Pawn(Side.WHITE), "d2"));
    }

    @Test
    public void openingPositionHasTwentyMoves() {
        Game game = newGame();
        int total = 0;
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 8; col++) {
                total += game.legalMoves(new Position(row, col)).size();
            }
        }
        assertEquals(20, total);
    }

    @Test
    public void illegalMoveChangesNothing() {
        Game game = newGame();
        assertThrows(IllegalMoveException.class, () -> play(game, "e2e5"));
        assertThrows(IllegalMoveException.class, () -> play(game, "e7e5"));
        assertTrue(game.getHistory().isEmpty());
        assertEquals(Side.WHITE, game.getTurn());
    }

    @Test
    public void bothValidatorsRejectTheirOwnViolations() {
        Board board = kings("e1", "a8");
        board.put(at("e2"), new Rook(Side.WHITE));
        board.put(at("e8"), new Rook(Side.BLACK));
        MoveValidator turn = new TurnValidator();
        MoveValidator safety = new KingSafetyValidator();
        Move pinned = Move.of("e2", "a2");
        assertTrue(turn.isValid(board, pinned, Side.WHITE));
        assertFalse(turn.isValid(board, pinned, Side.BLACK));
        assertFalse(safety.isValid(board, pinned, Side.WHITE));
        assertTrue(safety.isValid(board, Move.of("e2", "e8"), Side.WHITE));
    }

    @Test
    public void detectsCheckmate() throws Exception {
        Game game = newGame();
        play(game, "f2f3", "e7e5", "g2g4", "d8h4");
        assertEquals(GameStatus.CHECKMATE, game.getStatus());
        assertEquals("Qd8-h4#", game.getNotation().get(3));
        assertThrows(IllegalMoveException.class, () -> play(game, "a2a3"));
    }

    @Test
    public void detectsStalemate() {
        Board board = kings("f7", "h8");
        board.put(at("g6"), new Queen(Side.WHITE));
        assertEquals(GameStatus.STALEMATE, new Game("A", "B", board, Side.BLACK).getStatus());
    }

    @Test
    public void detectsInsufficientMaterial() {
        assertEquals(GameStatus.DRAW_MATERIAL,
                new Game("A", "B", kings("e1", "e8"), Side.WHITE).getStatus());
    }

    @Test
    public void detectsThreefoldRepetition() throws Exception {
        Game game = newGame();
        for (int i = 0; i < 2; i++) {
            play(game, "g1f3", "g8f6", "f3g1", "f6g8");
        }
        assertEquals(GameStatus.DRAW_REPETITION, game.getStatus());
    }

    @Test
    public void castlingMovesTheRook() throws Exception {
        Game game = newGame();
        play(game, "e2e4", "e7e5", "g1f3", "b8c6", "f1c4", "g8f6", "e1g1");
        assertEquals(PieceType.ROOK, game.getBoard().get(at("f1")).getType());
        assertNull(game.getBoard().get(at("h1")));
        assertEquals("O-O", game.getNotation().get(6));
    }

    @Test
    public void cannotCastleThroughCheck() {
        Board board = kings("e1", "a8");
        board.put(at("h1"), new Rook(Side.WHITE));
        board.put(at("f8"), new Rook(Side.BLACK));
        Game game = new Game("A", "B", board, Side.WHITE);
        assertFalse(game.legalMoves(at("e1")).contains(Move.of("e1", "g1")));
    }

    @Test
    public void enPassantOnlyImmediately() throws Exception {
        Game game = newGame();
        play(game, "e2e4", "a7a6", "e4e5", "d7d5");
        assertTrue(game.legalMoves(at("e5")).contains(Move.of("e5", "d6")));
        play(game, "e5d6");
        assertNull(game.getBoard().get(at("d5")));

        Game late = newGame();
        play(late, "e2e4", "a7a6", "e4e5", "d7d5", "h2h3", "a6a5");
        assertFalse(late.legalMoves(at("e5")).contains(Move.of("e5", "d6")));
    }

    @Test
    public void promotionCreatesChosenPiece() throws Exception {
        Board board = kings("e1", "h7");
        board.put(at("a7"), new Pawn(Side.WHITE));
        Game game = new Game("A", "B", board, Side.WHITE);
        assertEquals(4, game.legalMoves(at("a7")).size());
        game.makeMove(new Move(at("a7"), at("a8"), PieceType.KNIGHT));
        assertEquals(PieceType.KNIGHT, game.getBoard().get(at("a8")).getType());
    }

    @Test
    public void undoRestoresPreviousPosition() throws Exception {
        Game game = newGame();
        play(game, "e2e4", "d7d5", "e4d5");
        game.undo();
        assertEquals(PieceType.PAWN, game.getBoard().get(at("d5")).getType());
        assertEquals(Side.BLACK, game.getBoard().get(at("d5")).getSide());
        assertEquals(Side.WHITE, game.getTurn());
        assertEquals(2, game.getHistory().size());
    }

    @Test
    public void undoOnEmptyHistoryIsRejected() {
        assertThrows(IllegalMoveException.class, () -> newGame().undo());
    }

    @Test
    public void rejectsInvalidPlayerNames() {
        assertThrows(IllegalArgumentException.class, () -> new Game("", "B"));
        assertThrows(IllegalArgumentException.class, () -> new Game("Ali", "ali"));
        assertThrows(IllegalArgumentException.class, () -> new Game("A".repeat(21), "B"));
    }

    @Test
    public void saveAndLoadKeepsNamesAndMoves() throws Exception {
        Game game = new Game("Çağrı", "Şule=1");
        play(game, "e2e4", "e7e5");
        Path file = folder.getRoot().toPath().resolve("game.chess");
        GameStorage storage = new TextGameStorage();
        storage.save(game, file);
        storage.save(game, file);
        Game loaded = storage.load(file);
        assertEquals("Çağrı", loaded.getName(Side.WHITE));
        assertEquals("Şule=1", loaded.getName(Side.BLACK));
        assertEquals(game.getHistory(), loaded.getHistory());
    }

    @Test
    public void rejectsMissingAndMalformedFiles() throws Exception {
        GameStorage storage = new TextGameStorage();
        Path file = folder.getRoot().toPath().resolve("bad.chess");
        assertThrows(GameFileException.class, () -> storage.load(file));
        for (String content : new String[]{
                "", "hello", "CHESS;1\nwhite=A\nblack=B\nmoves=1\n",
                "CHESS;1\nwhite=A\nblack=B\nmoves=1\ne2e5\n",
                "CHESS;1\nwhite=A\nblack=B\nmoves=x\n"}) {
            Files.writeString(file, content, StandardCharsets.UTF_8);
            assertThrows(content, GameFileException.class, () -> storage.load(file));
        }
    }
}
