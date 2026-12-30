# Chess (CS2001 Term Project)

Students: Tuana Aydemir, 240201042 / Ali Selim Doğan, 240201001
          

## Requirements
- JDK 21
- JUnit 4.13.2 (tests only; downloaded by Maven)

## Build and run
IntelliJ IDEA: File > Open > select `pom.xml` > Open as Project, then run `chess.Main`.
Command line: `mvn package` then `java -jar target/chess-1.0.jar`.
Tests: `mvn test`, or right-click `ChessTest` > Run.

## Sample workflow
1. New Game, enter two different player names.
2. Click a piece, then a highlighted square.
3. Save (`.chess` file), close, reopen, Load.

## Storage
Files are saved wherever the user chooses in the file dialog. Format (UTF-8):

    CHESS;1
    white=<name>
    black=<name>
    moves=<count>
    e2e4          one move per line; promotion adds q, r, b or n

Names are 1-20 characters without control characters. Everything after the first `=` is the name.

## Sample data (`sample-data/`)
- checkmate.chess: finished game (fool's mate)
- castling-ready.chess: White can castle
- broken.chess: illegal move, loading must be rejected

## Known limitations
No clock, no computer opponent, no resign or draw offer. Automatic draw detection covers
stalemate, threefold repetition, fifty moves and lone king with at most one minor piece.
