package chess.gui;

import chess.model.*;
import chess.service.Game;
import chess.service.GameStatus;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.GlyphVector;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.*;

public class BoardPanel extends JPanel {
    private static final java.awt.Color LIGHT = new java.awt.Color(240, 217, 181);
    private static final java.awt.Color DARK = new java.awt.Color(181, 136, 99);
    private static final java.awt.Color SELECTED = new java.awt.Color(100, 170, 80, 170);
    private static final java.awt.Color LAST_MOVE = new java.awt.Color(240, 220, 60, 110);
    private static final java.awt.Color CHECK = new java.awt.Color(220, 40, 40, 160);
    private static final java.awt.Color HINT = new java.awt.Color(30, 90, 30, 150);

    private final Consumer<Move> moveListener;
    private final Consumer<String> messageListener;
    private Game game;
    private Position selected;
    private List<Move> targets = List.of();

    public BoardPanel(Game game, Consumer<Move> moveListener, Consumer<String> messageListener) {
        this.game = game;
        this.moveListener = moveListener;
        this.messageListener = messageListener;
        setPreferredSize(new Dimension(560, 560));
        setMinimumSize(new Dimension(320, 320));
        addMouseListener(new ClickHandler());
    }

    public void setGame(Game game) {
        this.game = game;
        clearSelection();
    }

    public void clearSelection() {
        selected = null;
        targets = List.of();
        repaint();
    }

    private int squareSize() {
        return Math.max(1, (Math.min(getWidth(), getHeight()) - 24) / 8);
    }

    private int left() {
        return (getWidth() - 8 * squareSize()) / 2;
    }

    private int top() {
        return (getHeight() - 8 * squareSize()) / 2;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int size = squareSize();
        Board board = game.getBoard();
        GameStatus status = game.getStatus();
        List<Move> history = game.getHistory();
        Move last = history.isEmpty() ? null : history.get(history.size() - 1);
        Position checked = status == GameStatus.CHECK || status == GameStatus.CHECKMATE
                ? board.findKing(game.getTurn()) : null;

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position p = new Position(row, col);
                int x = left() + col * size;
                int y = top() + (7 - row) * size;
                fill(g, (row + col) % 2 == 0 ? DARK : LIGHT, x, y, size);
                if (last != null && (p.equals(last.from()) || p.equals(last.to()))) {
                    fill(g, LAST_MOVE, x, y, size);
                }
                if (p.equals(selected)) {
                    fill(g, SELECTED, x, y, size);
                }
                if (p.equals(checked)) {
                    fill(g, CHECK, x, y, size);
                }
                Piece piece = board.get(p);
                if (piece != null) {
                    drawPiece(g, piece, x, y, size);
                }
                if (targets.stream().anyMatch(m -> m.to().equals(p))) {
                    g.setColor(HINT);
                    if (piece == null) {
                        g.fillOval(x + size * 3 / 8, y + size * 3 / 8, size / 4, size / 4);
                    } else {
                        g.setStroke(new BasicStroke(4));
                        g.drawOval(x + 3, y + 3, size - 6, size - 6);
                    }
                }
            }
        }
        g.setColor(getForeground());
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        for (int i = 0; i < 8; i++) {
            g.drawString(String.valueOf((char) ('a' + i)), left() + i * size + size / 2 - 3, top() + 8 * size + 11);
            g.drawString(String.valueOf(8 - i), left() - 10, top() + i * size + size / 2 + 4);
        }
        g.dispose();
    }

    private static void fill(Graphics2D g, java.awt.Color color, int x, int y, int size) {
        g.setColor(color);
        g.fillRect(x, y, size, size);
    }

    private void drawPiece(Graphics2D g, Piece piece, int x, int y, int size) {
        Font font = new Font(Font.DIALOG, Font.PLAIN, size * 4 / 5);
        GlyphVector glyphs = font.createGlyphVector(g.getFontRenderContext(), piece.getSymbol());
        Rectangle bounds = glyphs.getVisualBounds().getBounds();
        Shape shape = glyphs.getOutline(x + (size - bounds.width) / 2f - bounds.x,
                y + (size - bounds.height) / 2f - bounds.y);
        boolean white = piece.getSide() == Side.WHITE;
        g.setColor(white ? java.awt.Color.WHITE : new java.awt.Color(30, 30, 30));
        g.fill(shape);
        g.setStroke(new BasicStroke(1.3f));
        g.setColor(white ? java.awt.Color.BLACK : new java.awt.Color(200, 200, 200));
        g.draw(shape);
    }

    private void handleClick(int x, int y) {
        int size = squareSize();
        if (x < left() || y < top() || x >= left() + 8 * size || y >= top() + 8 * size) {
            return;
        }
        if (game.getStatus().isOver()) {
            messageListener.accept("The game is over. Start a new game or undo.");
            return;
        }
        Position clicked = new Position(7 - (y - top()) / size, (x - left()) / size);
        List<Move> chosen = targets.stream().filter(m -> m.to().equals(clicked)).toList();
        if (!chosen.isEmpty()) {
            Move move = chosen.size() == 1 ? chosen.get(0) : askPromotion(chosen);
            clearSelection();
            if (move != null) {
                moveListener.accept(move);
            }
            return;
        }
        Piece piece = game.getBoard().get(clicked);
        if (piece != null && piece.getSide() == game.getTurn()) {
            selected = clicked;
            targets = game.legalMoves(clicked);
            messageListener.accept(targets.isEmpty() ? "This piece has no legal move." : " ");
            repaint();
        } else {
            messageListener.accept(selected == null ? "Select one of your own pieces first."
                    : "That is not a legal move.");
            clearSelection();
        }
    }

    private Move askPromotion(List<Move> options) {
        Object[] names = options.stream().map(m -> m.promotion().name()).toArray();
        int answer = JOptionPane.showOptionDialog(this, "Promote the pawn to:", "Promotion",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, names, names[0]);
        return answer < 0 ? null : options.get(answer);
    }

    private class ClickHandler extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            if (SwingUtilities.isLeftMouseButton(e)) {
                handleClick(e.getX(), e.getY());
            }
        }
    }
}
