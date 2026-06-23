import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Random;

public class Minesweeper extends JFrame {
    private JPanel gamePanel;
    private JLabel statusLabel;
    private JLabel minesLeftLabel;
    private JButton resetButton;

    private CellButton[][] cells;
    private boolean[][] mines;
    private boolean[][] revealed;
    private boolean[][] flagged;
    private int[][] neighborMines;

    private int rows, cols, totalMines;
    private int flaggedMines;
    private boolean gameActive;
    private boolean firstMove;

    private final int CELL_SIZE = 40;

    private ImageIcon mineIcon;
    private ImageIcon flagIcon;
    private ImageIcon restartIcon;
    private ImageIcon mineCounterIcon;

    private enum Difficulty {
        EASY("8x8", 8, 8, 10),
        MEDIUM("10x10", 10, 10, 20),
        HARD("16x16", 16, 16, 50);

        String name;
        int rows, cols, mines;

        Difficulty(String name, int rows, int cols, int mines) {
            this.name = name;
            this.rows = rows;
            this.cols = cols;
            this.mines = mines;
        }
    }

    private Difficulty currentDifficulty = Difficulty.EASY;

    public Minesweeper() {
        loadImages();
        setupUI();
    }

    private void loadImages() {
        try {
            String imagePath = "C:\\Users\\world\\OneDrive\\Рабочий стол\\инфа\\ОАИП Основы алгоритмизации и программирования\\java\\Практическая работа №10\\work_10\\images\\";

            File mineFile = new File(imagePath + "mineIcon.png");
            File flagFile = new File(imagePath + "flagIcon.png");
            File restartFile = new File(imagePath + "restartIcon.png");

            if (mineFile.exists() && flagFile.exists()) {
                mineIcon = scaleImage(imagePath + "mineIcon.png", CELL_SIZE - 8, CELL_SIZE - 8);
                flagIcon = scaleImage(imagePath + "flagIcon.png", CELL_SIZE - 8, CELL_SIZE - 8);
                restartIcon = scaleImage(imagePath + "restartIcon.png", 35, 35);
                mineCounterIcon = scaleImage(imagePath + "mineIcon.png", 20, 20);
                System.out.println("Изображения загружены!");
            } else {
                System.out.println("Изображения не найдены, создаю графические иконки...");
                createGraphicIcons();
            }
        } catch (Exception e) {
            System.out.println("Ошибка загрузки: " + e.getMessage());
            createGraphicIcons();
        }
    }

    private ImageIcon scaleImage(String path, int width, int height) {
        ImageIcon icon = new ImageIcon(path);
        Image scaledImage = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaledImage);
    }

    private void createGraphicIcons() {
        mineIcon = createColoredIcon(CELL_SIZE - 8, CELL_SIZE - 8, Color.BLACK, "●");
        flagIcon = createColoredIcon(CELL_SIZE - 8, CELL_SIZE - 8, Color.RED, "⚑");
        restartIcon = createColoredIcon(35, 35, Color.BLUE, "⟳");
        mineCounterIcon = createColoredIcon(20, 20, Color.BLACK, "●");
    }

    private ImageIcon createColoredIcon(int width, int height, Color color, String text) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(color);
        g2d.setFont(new Font("Arial", Font.BOLD, width - 4));
        FontMetrics fm = g2d.getFontMetrics();
        int x = (width - fm.stringWidth(text)) / 2;
        int y = (height + fm.getAscent() - fm.getDescent()) / 2;
        g2d.drawString(text, x, y);
        g2d.dispose();
        return new ImageIcon(image);
    }

    private void setupUI() {
        setTitle("Сапёр");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(192, 192, 192));
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JPanel counterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        counterPanel.setBackground(Color.BLACK);
        counterPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        JLabel counterIconLabel = new JLabel(mineCounterIcon);
        counterPanel.add(counterIconLabel);

        minesLeftLabel = new JLabel(String.valueOf(totalMines));
        minesLeftLabel.setFont(new Font("Monospaced", Font.BOLD, 24));
        minesLeftLabel.setForeground(Color.RED);
        minesLeftLabel.setBackground(Color.BLACK);
        minesLeftLabel.setOpaque(true);
        counterPanel.add(minesLeftLabel);

        statusLabel = new JLabel("ИГРА", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        resetButton = new JButton(restartIcon);
        resetButton.setPreferredSize(new Dimension(45, 45));
        resetButton.addActionListener(e -> resetGame());

        JPanel difficultyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        difficultyPanel.setBackground(new Color(192, 192, 192));
        for (Difficulty d : Difficulty.values()) {
            JButton btn = new JButton(d.name);
            btn.setFont(new Font("Arial", Font.BOLD, 12));
            btn.setBackground(new Color(220, 220, 220));
            btn.addActionListener(e -> {
                currentDifficulty = d;
                resetGame();
            });
            difficultyPanel.add(btn);
        }

        topPanel.add(counterPanel, BorderLayout.WEST);
        topPanel.add(statusLabel, BorderLayout.CENTER);
        topPanel.add(resetButton, BorderLayout.EAST);
        topPanel.add(difficultyPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        initializeGame();

        setResizable(false);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initializeGame() {
        rows = currentDifficulty.rows;
        cols = currentDifficulty.cols;
        totalMines = currentDifficulty.mines;

        mines = new boolean[rows][cols];
        revealed = new boolean[rows][cols];
        flagged = new boolean[rows][cols];
        neighborMines = new int[rows][cols];

        gameActive = true;
        firstMove = true;
        flaggedMines = 0;

        updateMinesLeft();
        statusLabel.setText("ИГРА");
        statusLabel.setForeground(Color.BLACK);
        resetButton.setIcon(restartIcon);

        if (gamePanel != null) {
            remove(gamePanel);
        }

        gamePanel = new JPanel(new GridLayout(rows, cols));
        gamePanel.setBackground(Color.LIGHT_GRAY);
        cells = new CellButton[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                cells[i][j] = new CellButton(i, j);
                cells[i][j].setPreferredSize(new Dimension(CELL_SIZE, CELL_SIZE));
                cells[i][j].setFont(new Font("Arial", Font.BOLD, 16));
                gamePanel.add(cells[i][j]);
            }
        }

        add(gamePanel, BorderLayout.CENTER);
        pack();
        revalidate();
        repaint();
    }

    private void placeMines(int firstRow, int firstCol) {
        Random rand = new Random();
        int placed = 0;

        while (placed < totalMines) {
            int row = rand.nextInt(rows);
            int col = rand.nextInt(cols);

            boolean isNearFirst = Math.abs(row - firstRow) <= 1 && Math.abs(col - firstCol) <= 1;

            if (!mines[row][col] && !(row == firstRow && col == firstCol) && !isNearFirst) {
                mines[row][col] = true;
                placed++;
            }
        }

        calculateNeighborMines();
    }

    private void calculateNeighborMines() {
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (mines[i][j]) {
                    neighborMines[i][j] = -1;
                    continue;
                }
                int count = 0;
                for (int di = -1; di <= 1; di++) {
                    for (int dj = -1; dj <= 1; dj++) {
                        int ni = i + di, nj = j + dj;
                        if (ni >= 0 && ni < rows && nj >= 0 && nj < cols && mines[ni][nj]) {
                            count++;
                        }
                    }
                }
                neighborMines[i][j] = count;
            }
        }
    }

    private void revealCell(int row, int col) {
        if (!gameActive || revealed[row][col] || flagged[row][col]) return;

        revealed[row][col] = true;

        if (mines[row][col]) {
            gameOver(false);
            return;
        }

        cells[row][col].setText(getCellDisplay(row, col));
        cells[row][col].setIcon(null);
        cells[row][col].setBackground(new Color(220, 220, 220));
        cells[row][col].setEnabled(false);

        if (neighborMines[row][col] == 0) {
            for (int di = -1; di <= 1; di++) {
                for (int dj = -1; dj <= 1; dj++) {
                    int ni = row + di, nj = col + dj;
                    if (ni >= 0 && ni < rows && nj >= 0 && nj < cols && !revealed[ni][nj]) {
                        revealCell(ni, nj);
                    }
                }
            }
        }

        checkWin();
    }

    private String getCellDisplay(int row, int col) {
        int count = neighborMines[row][col];
        if (count == 0) return "";

        switch(count) {
            case 1: cells[row][col].setForeground(Color.BLUE); break;
            case 2: cells[row][col].setForeground(new Color(0, 100, 0)); break;
            case 3: cells[row][col].setForeground(Color.RED); break;
            case 4: cells[row][col].setForeground(new Color(0, 0, 128)); break;
            case 5: cells[row][col].setForeground(new Color(128, 0, 0)); break;
            case 6: cells[row][col].setForeground(new Color(0, 128, 128)); break;
            default: cells[row][col].setForeground(Color.BLACK);
        }
        return String.valueOf(count);
    }

    private void toggleFlag(int row, int col) {
        if (!gameActive || revealed[row][col]) return;

        if (!flagged[row][col]) {
            if (flaggedMines >= totalMines) {
                return;
            }

            flagged[row][col] = true;
            cells[row][col].setText("");
            cells[row][col].setIcon(flagIcon);
            cells[row][col].setBackground(new Color(200, 200, 200));
            flaggedMines++;
        } else {
            flagged[row][col] = false;
            cells[row][col].setText("");
            cells[row][col].setIcon(null);
            cells[row][col].setBackground(new Color(200, 200, 200));
            flaggedMines--;
        }

        updateMinesLeft();
        checkWin();
    }

    private void updateMinesLeft() {
        int left = totalMines - flaggedMines;
        minesLeftLabel.setText(String.format("%03d", left));
        if (left < 0) minesLeftLabel.setForeground(Color.YELLOW);
        else minesLeftLabel.setForeground(Color.RED);
    }

    private void gameOver(boolean won) {
        gameActive = false;

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                cells[i][j].setEnabled(false);

                if (mines[i][j]) {
                    cells[i][j].setText("");
                    cells[i][j].setIcon(mineIcon);

                    if (flagged[i][j]) {
                        cells[i][j].setBackground(new Color(144, 238, 144));
                    } else {
                        cells[i][j].setBackground(Color.RED);
                    }
                } else if (flagged[i][j] && !mines[i][j]) {
                    cells[i][j].setBackground(Color.YELLOW);
                    cells[i][j].setIcon(flagIcon);
                    cells[i][j].setText("");
                }
            }
        }

        if (won) {
            statusLabel.setText("ПОБЕДА!");
            statusLabel.setForeground(new Color(0, 150, 0));
            JOptionPane.showMessageDialog(this, "Поздравляю! Вы выиграли!", "Победа", JOptionPane.INFORMATION_MESSAGE);
        } else {
            statusLabel.setText("ПРОИГРЫШ");
            statusLabel.setForeground(Color.RED);
            JOptionPane.showMessageDialog(this, "Вы подорвались на мине!", "Игра окончена", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void checkWin() {
        boolean allMinesFlagged = true;
        boolean allSafeRevealed = true;

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (mines[i][j] && !flagged[i][j]) {
                    allMinesFlagged = false;
                }
                if (!mines[i][j] && !revealed[i][j]) {
                    allSafeRevealed = false;
                }
            }
        }

        if (allMinesFlagged && allSafeRevealed) {
            gameOver(true);
        }
    }

    private void resetGame() {
        initializeGame();
    }

    private class CellButton extends JButton {
        private final int row, col;

        public CellButton(int row, int col) {
            this.row = row;
            this.col = col;
            setBackground(new Color(200, 200, 200));
            Border border = BorderFactory.createRaisedBevelBorder();
            setBorder(border);
            setFocusPainted(false);
            setMargin(new Insets(0, 0, 0, 0));
            setHorizontalTextPosition(SwingConstants.CENTER);
            setVerticalTextPosition(SwingConstants.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (!gameActive) return;

                    if (SwingUtilities.isLeftMouseButton(e)) {
                        if (firstMove) {
                            firstMove = false;
                            placeMines(row, col);
                        }
                        if (!flagged[row][col]) {
                            revealCell(row, col);
                        }
                    } else if (SwingUtilities.isRightMouseButton(e)) {
                        toggleFlag(row, col);
                    }
                }
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Minesweeper());
    }
}