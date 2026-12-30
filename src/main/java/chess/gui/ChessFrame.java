package chess.gui;

import chess.model.Move;
import chess.model.Side;
import chess.persistence.*;
import chess.service.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.List;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

public class ChessFrame extends JFrame {
    private static final String RULES = """
            CHESS - rules used in this application

            - White moves first. Click a piece, then click a highlighted square.
            - A move may never leave your own king in check.
            - Castling: king and rook have not moved, squares between are empty,
              and the king is not in, through or into check.
            - En passant is allowed only immediately after the two-square pawn move.
            - A pawn reaching the last rank is promoted to Q, R, B or N.
            - Checkmate wins. Stalemate is a draw.
            - Automatic draws: threefold repetition, fifty moves by each side without
              a capture or pawn move, king (+ one bishop/knight) against king.
            - Simplification: other dead positions are not detected; no clock.
            """;

    private final GameStorage storage = new TextGameStorage();
    private final JLabel statusLabel = new JLabel();
    private final JLabel messageLabel = new JLabel(" ");
    private final DefaultTableModel moves = new DefaultTableModel(new String[]{"#", "White", "Black"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final BoardPanel boardPanel;
    private Game game = new Game("White", "Black");
    private boolean unsaved;

    public ChessFrame() {
        super("Chess - CS2001");
        boardPanel = new BoardPanel(game, this::playMove, messageLabel::setText);

        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);
        addButton(toolBar, "New Game", e -> newGame());
        addButton(toolBar, "Undo", e -> undo());
        addButton(toolBar, "Save", e -> save());
        addButton(toolBar, "Load", e -> load());

        JTable table = new JTable(moves);
        table.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(240, 400));

        JPanel south = new JPanel(new GridLayout(2, 1));
        south.setBorder(BorderFactory.createEmptyBorder(4, 8, 6, 8));
        south.add(statusLabel);
        south.add(messageLabel);

        JPanel play = new JPanel(new BorderLayout());
        play.add(boardPanel, BorderLayout.CENTER);
        play.add(scroll, BorderLayout.EAST);
        play.add(south, BorderLayout.SOUTH);

        JTextArea rules = new JTextArea(RULES);
        rules.setEditable(false);
        rules.setMargin(new Insets(12, 12, 12, 12));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Game", play);
        tabs.addTab("Rules", new JScrollPane(rules));

        add(toolBar, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new CloseHandler());
        refresh();
        pack();
        setMinimumSize(new Dimension(640, 500));
        setLocationRelativeTo(null);
    }

    private static void addButton(JToolBar bar, String text, ActionListener action) {
        JButton button = new JButton(text);
        button.addActionListener(action);
        bar.add(button);
    }

    private void playMove(Move move) {
        try {
            game.makeMove(move);
            unsaved = true;
            messageLabel.setText(" ");
            refresh();
            if (game.getStatus().isOver()) {
                JOptionPane.showMessageDialog(this, statusLabel.getText(), "Result",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IllegalMoveException e) {
            showError(e.getMessage());
        }
    }

    private void newGame() {
        if (!confirmDiscard()) {
            return;
        }
        JTextField white = new JTextField(game.getName(Side.WHITE), 20);
        JTextField black = new JTextField(game.getName(Side.BLACK), 20);
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 3, 3, 3);
        c.gridx = 0;
        form.add(new JLabel("White player:"), c);
        form.add(new JLabel("Black player:"), c);
        c.gridx = 1;
        form.add(white, c);
        form.add(black, c);
        while (JOptionPane.showConfirmDialog(this, form, "New Game",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                replaceGame(new Game(white.getText(), black.getText()));
                messageLabel.setText("New game started.");
                return;
            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }
        }
    }

    private void undo() {
        if (game.getHistory().isEmpty()) {
            showError("There is no move to undo.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Undo the last move?", "Undo",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            game.undo();
            unsaved = true;
            boardPanel.clearSelection();
            refresh();
            messageLabel.setText("Last move undone.");
        } catch (IllegalMoveException e) {
            showError(e.getMessage());
        }
    }

    private boolean save() {
        JFileChooser chooser = fileChooser();
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return false;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".chess")) {
            file = new File(file.getPath() + ".chess");
        }
        if (file.exists() && JOptionPane.showConfirmDialog(this, "Overwrite " + file.getName() + "?",
                "Save", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return false;
        }
        try {
            storage.save(game, file.toPath());
            unsaved = false;
            messageLabel.setText("Saved to " + file.getName());
            return true;
        } catch (GameFileException e) {
            showError(e.getMessage());
            return false;
        }
    }

    private void load() {
        if (!confirmDiscard()) {
            return;
        }
        JFileChooser chooser = fileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            replaceGame(storage.load(chooser.getSelectedFile().toPath()));
            messageLabel.setText("Game loaded.");
        } catch (GameFileException e) {
            showError(e.getMessage());
        }
    }

    private static JFileChooser fileChooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Chess games (*.chess)", "chess"));
        return chooser;
    }

    private void replaceGame(Game newGame) {
        game = newGame;
        unsaved = false;
        boardPanel.setGame(game);
        refresh();
    }

    private boolean confirmDiscard() {
        if (!unsaved) {
            return true;
        }
        Object[] options = {"Save", "Discard", "Cancel"};
        int answer = JOptionPane.showOptionDialog(this, "The current game has unsaved changes.",
                "Unsaved changes", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE,
                null, options, options[0]);
        return answer == 0 ? save() : answer == 1;
    }

    private void refresh() {
        moves.setRowCount(0);
        List<String> notation = game.getNotation();
        for (int i = 0; i < notation.size(); i += 2) {
            moves.addRow(new Object[]{i / 2 + 1, notation.get(i),
                    i + 1 < notation.size() ? notation.get(i + 1) : ""});
        }
        statusLabel.setText(describeStatus());
        boardPanel.repaint();
    }

    private String describeStatus() {
        String player = game.getName(game.getTurn()) + " (" + game.getTurn().name().toLowerCase() + ")";
        return switch (game.getStatus()) {
            case ACTIVE -> "Turn: " + player;
            case CHECK -> "Check! Turn: " + player;
            case CHECKMATE -> "Checkmate! " + game.getName(game.getTurn().opposite()) + " wins.";
            case STALEMATE -> "Draw by stalemate.";
            case DRAW_FIFTY_MOVES -> "Draw by the fifty-move rule.";
            case DRAW_REPETITION -> "Draw by threefold repetition.";
            case DRAW_MATERIAL -> "Draw: insufficient material.";
        };
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private class CloseHandler extends WindowAdapter {
        @Override
        public void windowClosing(WindowEvent e) {
            if (confirmDiscard()) {
                dispose();
            }
        }
    }
}
