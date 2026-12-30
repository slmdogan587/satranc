# Test cases

## Automated (src/test/java/chess/ChessTest.java)
Run on JDK 21 with JUnit 4.13.2: 17 tests, 17 passed. Re-run on your own machine and record your result.

| # | Method | Checks |
|---|---|---|
| 1 | eachSubclassMovesDifferentlyThroughPieceReference | every subclass's override |
| 2 | openingPositionHasTwentyMoves | 20 legal opening moves |
| 3 | illegalMoveChangesNothing | rejected move leaves state unchanged |
| 4 | bothValidatorsRejectTheirOwnViolations | both interface implementations |
| 5 | detectsCheckmate | mate, notation, no moves afterwards |
| 6 | detectsStalemate | stalemate |
| 7 | detectsInsufficientMaterial | king against king |
| 8 | detectsThreefoldRepetition | repetition |
| 9 | castlingMovesTheRook | castling |
| 10 | cannotCastleThroughCheck | castling restriction |
| 11 | enPassantOnlyImmediately | en passant timing |
| 12 | promotionCreatesChosenPiece | promotion |
| 13 | undoRestoresPreviousPosition | undo |
| 14 | undoOnEmptyHistoryIsRejected | invalid sequence |
| 15 | rejectsInvalidPlayerNames | empty, duplicate, too long |
| 16 | saveAndLoadKeepsNamesAndMoves | persistence, Unicode |
| 17 | rejectsMissingAndMalformedFiles | recovery |

## GUI tests (perform manually and fill in)
| # | Steps | Expected | Actual | Pass/Fail |
|---|---|---|---|---|
| G1 | Click e2, then e4 | Pawn moves, table shows e2-e4 |Pawn moved from e2 to e4 and the move appeared in the move history. |PASS |
| G2 | Click a black piece on White's turn | Warning message, nothing moves |A warning message was displayed and the black piece did not move.  |PASS |
| G3 | Undo with no moves | Error dialog |An error dioalog was displayed becuse there were no moves to undo. |PASS |
| G4 | Make a move, close window, Cancel | Window stays open, game unchanged |The window remained open and the game state was unchanged. |PASS |
| G5 | New Game with identical names | Error, form reappears |The application rejected identical player names and displayed the form again.  |PASS |
| G6 | Load sample-data/broken.chess | Error, current game unchanged |An error message was displayed and the current game remained unchanged. |PASS |
| G7 | Load castling-ready.chess, click e1, g1 | King and rook both move |The king and rook both moved correctly during castling.  |PASS |
| G8 | Save, restart, Load | Same position and names |The saved game was restored with the same position and player names.  |PASS |
| G9 | Resize the window | Board and buttons stay visible |The board and buttons remained visible after resizing the window.  |PASS |
