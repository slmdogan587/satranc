package chess.persistence;

public class GameFileException extends Exception {
    public GameFileException(String message) {
        super(message);
    }

    public GameFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
