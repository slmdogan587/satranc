package chess.persistence;

import chess.model.*;
import chess.service.Game;
import chess.service.IllegalMoveException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * UTF-8 metin biçimi:
 *   CHESS;1
 *   white=Ad
 *   black=Ad
 *   moves=N
 *   e2e4        (her satırda bir hamle; terfi için e7e8q)
 * Yükleme sırasında hamleler yeni bir oyunda tek tek oynatılarak doğrulanır.
 */
public class TextGameStorage implements GameStorage {
    private static final String HEADER = "CHESS;1";

    @Override
    public void save(Game game, Path file) throws GameFileException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        lines.add("white=" + game.getName(Side.WHITE));
        lines.add("black=" + game.getName(Side.BLACK));
        lines.add("moves=" + game.getHistory().size());
        for (Move m : game.getHistory()) {
            String promotion = m.promotion() == null ? "" : String.valueOf(m.promotion().code());
            lines.add(m.from().toString() + m.to() + promotion);
        }
        Path target = file.toAbsolutePath();
        Path temp = null;
        try {
            // Önce geçici dosyaya yaz: hata olursa eski kayıt bozulmaz
            temp = Files.createTempFile(target.getParent(), "chess", ".tmp");
            Files.write(temp, lines, StandardCharsets.UTF_8);
            try {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            deleteQuietly(temp, e);
            throw new GameFileException("Could not save the file: " + file.getFileName(), e);
        }
    }

    private static void deleteQuietly(Path temp, IOException original) {
        if (temp != null) {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException e) {
                original.addSuppressed(e);
            }
        }
    }

    @Override
    public Game load(Path file) throws GameFileException {
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            throw new GameFileException("File not found: " + file.getFileName(), e);
        } catch (IOException e) {
            throw new GameFileException("Could not read the file (is it a text save file?)", e);
        }
        if (lines.size() < 4 || !lines.get(0).equals(HEADER)) {
            throw new GameFileException("Unsupported or damaged save file");
        }
        try {
            Game game = new Game(value(lines.get(1), "white"), value(lines.get(2), "black"));
            int count = Integer.parseInt(value(lines.get(3), "moves"));
            if (count != lines.size() - 4) {
                throw new GameFileException("The save file is incomplete");
            }
            for (String line : lines.subList(4, lines.size())) {
                game.makeMove(parseMove(line));
            }
            return game;
        } catch (IllegalArgumentException | IllegalMoveException e) {
            throw new GameFileException("Damaged save file: " + e.getMessage(), e);
        }
    }

    private static String value(String line, String key) throws GameFileException {
        if (!line.startsWith(key + "=")) {
            throw new GameFileException("Missing field: " + key);
        }
        return line.substring(key.length() + 1);
    }

    private static Move parseMove(String text) throws GameFileException {
        if (!text.matches("[a-h][1-8][a-h][1-8][qrbn]?")) {
            throw new GameFileException("Invalid move line: " + text);
        }
        PieceType promotion = null;
        if (text.length() == 5) {
            for (PieceType type : PieceType.values()) {
                if (type.code() == text.charAt(4)) {
                    promotion = type;
                }
            }
        }
        return new Move(Position.of(text.substring(0, 2)), Position.of(text.substring(2, 4)), promotion);
    }
}
