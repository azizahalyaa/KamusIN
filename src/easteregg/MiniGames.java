package easteregg;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.Random;
import javax.swing.*;

final class MiniGames {
    private MiniGames() {
    }

    static JPanel snake() {
        return new SnakePanel();
    }

    static JPanel ticTacToe() {
        return new TicTacToePanel();
    }

    static JPanel memory() {
        return new MemoryPanel();
    }

    static JPanel suit() {
        String[] choices = {"Batu", "Gunting", "Kertas"};
        Random random = new Random();
        JLabel outcome = new JLabel("Pilih Batu, Gunting, atau Kertas.", SwingConstants.CENTER);
        JPanel buttons = new JPanel(new GridLayout(1, 3, 6, 6));
        for (int i = 0; i < choices.length; i++) {
            int player = i;
            buttons.add(MiniTools.button(choices[i], () -> {
                int computer = random.nextInt(choices.length);
                boolean wins = (player == 0 && computer == 1) || (player == 1 && computer == 2)
                        || (player == 2 && computer == 0);
                String result = player == computer ? "Seri." : wins ? "Kamu menang!" : "Komputer menang!";
                outcome.setText("Komputer: " + choices[computer] + ". " + result);
            }));
        }
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        outcome.setPreferredSize(new Dimension(310, 35));
        panel.add(outcome, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private static final class TicTacToePanel extends JPanel {
        private static final int[][] LINES = {
                {0, 1, 2}, {3, 4, 5}, {6, 7, 8}, {0, 3, 6}, {1, 4, 7}, {2, 5, 8}, {0, 4, 8}, {2, 4, 6}
        };
        private final JButton[] cells = new JButton[9];
        private final JLabel status = new JLabel("Giliran X", SwingConstants.CENTER);
        private String turn = "X";
        private int moves;

        private TicTacToePanel() {
            super(new BorderLayout(6, 6));
            JPanel grid = new JPanel(new GridLayout(3, 3, 5, 5));
            grid.setPreferredSize(new Dimension(225, 225));
            for (int i = 0; i < cells.length; i++) {
                int index = i;
                cells[i] = MiniTools.button("", () -> play(index));
                cells[i].getAccessibleContext().setAccessibleName("Kotak " + (i + 1));
                cells[i].setFont(cells[i].getFont().deriveFont(Font.BOLD, 24f));
                grid.add(cells[i]);
            }
            add(status, BorderLayout.NORTH);
            add(grid, BorderLayout.CENTER);
            add(MiniTools.button("Main lagi", this::reset), BorderLayout.SOUTH);
        }

        private void play(int index) {
            cells[index].setText(turn);
            cells[index].setEnabled(false);
            moves++;
            for (int[] line : LINES) {
                if (turn.equals(cells[line[0]].getText()) && turn.equals(cells[line[1]].getText())
                        && turn.equals(cells[line[2]].getText())) {
                    status.setText(turn + " menang!");
                    for (JButton cell : cells) {
                        cell.setEnabled(false);
                    }
                    return;
                }
            }
            if (moves == cells.length) {
                status.setText("Seri!");
            } else {
                turn = "X".equals(turn) ? "O" : "X";
                status.setText("Giliran " + turn);
            }
        }

        private void reset() {
            moves = 0;
            turn = "X";
            status.setText("Giliran X");
            for (JButton cell : cells) {
                cell.setText("");
                cell.setEnabled(true);
            }
        }
    }

    private static final class MemoryPanel extends JPanel {
        private final String[] cards = {"Apel", "Apel", "Buku", "Buku", "Kopi", "Kopi", "Bunga", "Bunga"};
        private final JButton[] buttons = new JButton[cards.length];
        private final JLabel status = new JLabel("Buka dua kartu untuk mencari pasangan.", SwingConstants.CENTER);
        private final Timer hide = new Timer(650, event -> hidePair());
        private int first = -1;
        private int second = -1;
        private int pairs;
        private int attempts;

        private MemoryPanel() {
            super(new BorderLayout(6, 6));
            hide.setRepeats(false);
            JPanel grid = new JPanel(new GridLayout(2, 4, 5, 5));
            grid.setPreferredSize(new Dimension(360, 130));
            for (int i = 0; i < cards.length; i++) {
                int index = i;
                buttons[i] = MiniTools.button("?", () -> flip(index));
                buttons[i].getAccessibleContext().setAccessibleName("Kartu " + (index + 1));
                grid.add(buttons[i]);
            }
            add(status, BorderLayout.NORTH);
            add(grid, BorderLayout.CENTER);
            add(MiniTools.button("Acak ulang", this::reset), BorderLayout.SOUTH);
            reset();
        }

        private void flip(int index) {
            if (second >= 0) {
                return;
            }
            buttons[index].setText(cards[index]);
            buttons[index].setEnabled(false);
            if (first < 0) {
                first = index;
                return;
            }
            attempts++;
            if (cards[first].equals(cards[index])) {
                pairs++;
                first = -1;
                status.setText(pairs == cards.length / 2
                        ? "Semua pasangan ditemukan dalam " + attempts + " percobaan."
                        : "Pasangan ditemukan: " + pairs + " / " + cards.length / 2);
            } else {
                second = index;
                status.setText("Belum cocok. Coba pasangan lain.");
                hide.start();
            }
        }

        private void hidePair() {
            for (int index : new int[]{first, second}) {
                buttons[index].setText("?");
                buttons[index].setEnabled(true);
            }
            first = second = -1;
        }

        private void reset() {
            hide.stop();
            first = second = -1;
            attempts = pairs = 0;
            Collections.shuffle(Arrays.asList(cards));
            status.setText("Buka dua kartu untuk mencari pasangan.");
            for (JButton button : buttons) {
                button.setText("?");
                button.setEnabled(true);
            }
        }

        @Override
        public void removeNotify() {
            hide.stop();
            super.removeNotify();
        }
    }

    private static final class SnakePanel extends JPanel {
        private static final int COLUMNS = 16;
        private static final int ROWS = 13;
        private static final int CELL = 20;
        private final Deque<Point> snake = new ArrayDeque<>();
        private final Random random = new Random();
        private final JLabel status = new JLabel("Gunakan tombol panah untuk bergerak.");
        private final JPanel board = new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                graphics.setColor(new Color(234, 238, 233));
                for (int x = 0; x < COLUMNS * CELL; x += CELL) {
                    graphics.drawLine(x, 0, x, ROWS * CELL);
                }
                for (int y = 0; y < ROWS * CELL; y += CELL) {
                    graphics.drawLine(0, y, COLUMNS * CELL, y);
                }
                if (food != null) {
                    graphics.setColor(new Color(178, 54, 58));
                    graphics.fillOval(food.x * CELL + 3, food.y * CELL + 3, CELL - 6, CELL - 6);
                }
                graphics.setColor(new Color(42, 104, 65));
                for (Point segment : snake) {
                    graphics.fillRoundRect(segment.x * CELL + 1, segment.y * CELL + 1, CELL - 2, CELL - 2, 5, 5);
                }
            }
        };
        private final Timer timer = new Timer(135, event -> step());
        private int dx;
        private int dy;
        private int nextX;
        private int nextY;
        private int score;
        private Point food;

        private SnakePanel() {
            super(new BorderLayout(6, 6));
            board.setBackground(Color.WHITE);
            board.setPreferredSize(new Dimension(COLUMNS * CELL, ROWS * CELL));
            add(status, BorderLayout.NORTH);
            add(board, BorderLayout.CENTER);
            add(MiniTools.button("Mulai / Ulang", () -> {
                reset();
                status.setText("Skor: 0");
                timer.restart();
            }), BorderLayout.SOUTH);
            bind(KeyEvent.VK_UP, "up", 0, -1);
            bind(KeyEvent.VK_DOWN, "down", 0, 1);
            bind(KeyEvent.VK_LEFT, "left", -1, 0);
            bind(KeyEvent.VK_RIGHT, "right", 1, 0);
            reset();
        }

        private void bind(int key, String action, int x, int y) {
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key, 0), action);
            getActionMap().put(action, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent event) {
                    if (x != -dx || y != -dy) {
                        nextX = x;
                        nextY = y;
                    }
                }
            });
        }

        private void reset() {
            snake.clear();
            for (int x = 4; x >= 2; x--) {
                snake.addLast(new Point(x, 6));
            }
            dx = nextX = 1;
            dy = nextY = 0;
            score = 0;
            placeFood();
            board.repaint();
        }

        private void placeFood() {
            Point candidate;
            do {
                candidate = new Point(random.nextInt(COLUMNS), random.nextInt(ROWS));
            } while (snake.contains(candidate));
            food = candidate;
        }

        private void step() {
            dx = nextX;
            dy = nextY;
            Point head = snake.getFirst();
            Point next = new Point(head.x + dx, head.y + dy);
            boolean grows = next.equals(food);
            boolean hitsBody = snake.contains(next) && (grows || !next.equals(snake.getLast()));
            if (next.x < 0 || next.x >= COLUMNS || next.y < 0 || next.y >= ROWS || hitsBody) {
                timer.stop();
                status.setText("Permainan selesai. Skor: " + score);
                return;
            }
            if (!grows) {
                snake.removeLast();
            }
            snake.addFirst(next);
            if (grows) {
                score++;
                if (snake.size() == COLUMNS * ROWS) {
                    timer.stop();
                    food = null;
                    status.setText("Papan penuh. Skor: " + score);
                } else {
                    placeFood();
                    status.setText("Skor: " + score);
                }
            }
            board.repaint();
        }

        @Override
        public void removeNotify() {
            timer.stop();
            super.removeNotify();
        }
    }
}
