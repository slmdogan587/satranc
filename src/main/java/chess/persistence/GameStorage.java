package chess.persistence;

import chess.service.Game;
import java.nio.file.Path;

public interface GameStorage {
    void save(Game game, Path file) throws GameFileException;

    Game load(Path file) throws GameFileException;
}
