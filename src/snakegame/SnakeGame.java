package snakegame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.swing.Timer;


public class SnakeGame extends JFrame {
    
    // Game constants
    private static final int BOARD_WIDTH = 600;
    private static final int BOARD_HEIGHT = 600;
    private static final int CELL_SIZE = 25;
    private static final int GAME_SPEED = 100;
    
    // Game components
    private GamePanel gamePanel;
    private Timer gameTimer;
    private JLabel scoreLabel;
    private JLabel highScoreLabel;
    private JButton startButton;
    private JButton pauseButton;
    private JButton restartButton;
    
    // Game state
    private boolean isRunning = false;
    private boolean isPaused = false;
    private int score = 0;
    private int highScore = 0;
    
    public SnakeGame() {
        initUI();
        initGame();
    }
    
    private void initUI() {
        setTitle("Modern Snake Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        // Main container with gradient background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(30, 30, 46);  // Dark navy
                Color color2 = new Color(88, 69, 99);  // Purple
                GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header panel with title and scores
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        // Title label with gradient text
        JLabel titleLabel = new JLabel("SNAKE GAME", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(new Color(138, 180, 248));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Score panel
        JPanel scorePanel = new JPanel(new GridLayout(1, 2, 20, 0));
        scorePanel.setOpaque(false);
        
        scoreLabel = createScoreLabel("SCORE: 0", new Color(166, 227, 161));
        highScoreLabel = createScoreLabel("HIGH SCORE: 0", new Color(245, 194, 231));
        
        scorePanel.add(scoreLabel);
        scorePanel.add(highScoreLabel);
        
        headerPanel.add(titleLabel, BorderLayout.NORTH);
        headerPanel.add(scorePanel, BorderLayout.CENTER);
        
        // Game panel
        gamePanel = new GamePanel();
        
        // Control panel
        JPanel controlPanel = createControlPanel();
        
        // Add components to main panel
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(gamePanel, BorderLayout.CENTER);
        mainPanel.add(controlPanel, BorderLayout.SOUTH);
        
        // Add main panel to frame
        add(mainPanel);
        
        pack();
        setLocationRelativeTo(null);
    }
    
    private JLabel createScoreLabel(String text, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 20));
        label.setForeground(color);
        label.setOpaque(true);
        label.setBackground(new Color(40, 40, 60, 200));
        label.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 90), 2),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        label.setPreferredSize(new Dimension(250, 60));
        return label;
    }
    
    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        controlPanel.setOpaque(false);
        
        // Create modern styled buttons
        startButton = createStyledButton("START", new Color(138, 180, 248));
        pauseButton = createStyledButton("PAUSE", new Color(245, 194, 231));
        restartButton = createStyledButton("RESTART", new Color(166, 227, 161));
        
        // Set button actions
        startButton.addActionListener(e -> startGame());
        pauseButton.addActionListener(e -> togglePause());
        restartButton.addActionListener(e -> restartGame());
        
        // Disable pause button initially
        pauseButton.setEnabled(false);
        
        controlPanel.add(startButton);
        controlPanel.add(pauseButton);
        controlPanel.add(restartButton);
        
        return controlPanel;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw gradient background
                GradientPaint gp = new GradientPaint(
                    0, 0, bgColor.brighter(),
                    0, getHeight(), bgColor.darker()
                );
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                // Draw text
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(getText(), x, y);
            }
        };
        
        button.setPreferredSize(new Dimension(150, 50));
        button.setBorder(BorderFactory.createEmptyBorder(5, 20, 5, 20));
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });
        
        return button;
    }
    
    private void initGame() {
        // Initialize game timer
        gameTimer = new Timer(GAME_SPEED, e -> {
            if (isRunning && !isPaused) {
                gamePanel.move();
                gamePanel.checkCollision();
                gamePanel.checkApple();
                gamePanel.repaint();
            }
        });
        
        // Add keyboard controls
        gamePanel.setFocusable(true);
        gamePanel.requestFocusInWindow();
        
        // Load high score
        loadHighScore();
    }
    
    private void startGame() {
        if (!isRunning) {
            isRunning = true;
            isPaused = false;
            gameTimer.start();
            startButton.setText("PLAYING");
            startButton.setEnabled(false);
            pauseButton.setText("PAUSE");
            pauseButton.setEnabled(true);
            gamePanel.requestFocusInWindow();
        }
    }
    
    private void togglePause() {
        if (isRunning) {
            isPaused = !isPaused;
            pauseButton.setText(isPaused ? "RESUME" : "PAUSE");
            if (isPaused) {
                gameTimer.stop();
            } else {
                gameTimer.start();
                gamePanel.requestFocusInWindow();
            }
        }
    }
    
    private void restartGame() {
        gameTimer.stop();
        isRunning = false;
        isPaused = false;
        score = 0;
        updateScore();
        
        gamePanel.resetGame();
        startButton.setText("START");
        startButton.setEnabled(true);
        pauseButton.setText("PAUSE");
        pauseButton.setEnabled(false);
        
        gamePanel.requestFocusInWindow();
    }
    
    public void increaseScore(int points) {
        score += points;
        updateScore();
        
        // Update high score if needed
        if (score > highScore) {
            highScore = score;
            updateHighScore();
        }
    }
    
    private void updateScore() {
        scoreLabel.setText("SCORE: " + score);
    }
    
    private void updateHighScore() {
        highScoreLabel.setText("HIGH SCORE: " + highScore);
        saveHighScore();
    }
    
    private void loadHighScore() {
        // In a real app, you would load from a file
        // For now, we'll use a simple approach
        highScore = 0;
        updateHighScore();
    }
    
    private void saveHighScore() {
        // In a real app, you would save to a file
    }
    
    public void gameOver() {
        gameTimer.stop();
        isRunning = false;
        startButton.setText("START");
        startButton.setEnabled(true);
        pauseButton.setEnabled(false);
        
        // Show game over dialog
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this,
                "Game Over!\nYour Score: " + score + "\nHigh Score: " + highScore,
                "Game Over",
                JOptionPane.INFORMATION_MESSAGE);
        });
    }
    
    // Inner class for the game panel
    class GamePanel extends JPanel implements KeyListener {
        private List<Point> snake;
        private Point apple;
        private Direction direction;
        private Direction nextDirection;
        private boolean gameOver = false;
        
        enum Direction {
            UP, DOWN, LEFT, RIGHT
        }
        
        public GamePanel() {
            setPreferredSize(new Dimension(BOARD_WIDTH, BOARD_HEIGHT));
            setBackground(new Color(20, 20, 30));
            setBorder(BorderFactory.createLineBorder(new Color(70, 70, 90), 3));
            
            addKeyListener(this);
            
            resetGame();
        }
        
        private void resetGame() {
            snake = new ArrayList<>();
            snake.add(new Point(5, 10));
            snake.add(new Point(4, 10));
            snake.add(new Point(3, 10));
            
            direction = Direction.RIGHT;
            nextDirection = Direction.RIGHT;
            gameOver = false;
            
            generateApple();
        }
        
        private void generateApple() {
            Random random = new Random();
            int maxX = BOARD_WIDTH / CELL_SIZE;
            int maxY = BOARD_HEIGHT / CELL_SIZE;
            
            boolean onSnake;
            do {
                onSnake = false;
                apple = new Point(
                    random.nextInt(maxX),
                    random.nextInt(maxY)
                );
                
                for (Point segment : snake) {
                    if (segment.equals(apple)) {
                        onSnake = true;
                        break;
                    }
                }
            } while (onSnake);
        }
        
        public void move() {
            if (gameOver) return;
            
            direction = nextDirection;
            
            Point head = snake.get(0);
            Point newHead = (Point) head.clone();
            
            switch (direction) {
                case UP: newHead.y--; break;
                case DOWN: newHead.y++; break;
                case LEFT: newHead.x--; break;
                case RIGHT: newHead.x++; break;
            }
            
            snake.add(0, newHead);
            snake.remove(snake.size() - 1);
        }
        
        public void checkCollision() {
            Point head = snake.get(0);
            
            // Wall collision
            if (head.x < 0 || head.x >= BOARD_WIDTH / CELL_SIZE ||
                head.y < 0 || head.y >= BOARD_HEIGHT / CELL_SIZE) {
                gameOver = true;
                SnakeGame.this.gameOver();
                return;
            }
            
            // Self collision
            for (int i = 1; i < snake.size(); i++) {
                if (head.equals(snake.get(i))) {
                    gameOver = true;
                    SnakeGame.this.gameOver();
                    return;
                }
            }
        }
        
        public void checkApple() {
            Point head = snake.get(0);
            
            if (head.equals(apple)) {
                // Grow snake
                Point tail = snake.get(snake.size() - 1);
                snake.add(new Point(tail.x, tail.y));
                
                // Generate new apple
                generateApple();
                
                // Increase score
                SnakeGame.this.increaseScore(10);
            }
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Draw grid background
            drawGrid(g2d);
            
            // Draw snake
            drawSnake(g2d);
            
            // Draw apple
            drawApple(g2d);
            
            // Draw game over message
            if (gameOver) {
                drawGameOver(g2d);
            }
        }
        
        private void drawGrid(Graphics2D g2d) {
            g2d.setColor(new Color(40, 40, 50));
            
            // Draw vertical lines
            for (int x = 0; x <= BOARD_WIDTH; x += CELL_SIZE) {
                g2d.drawLine(x, 0, x, BOARD_HEIGHT);
            }
            
            // Draw horizontal lines
            for (int y = 0; y <= BOARD_HEIGHT; y += CELL_SIZE) {
                g2d.drawLine(0, y, BOARD_WIDTH, y);
            }
        }
        
        private void drawSnake(Graphics2D g2d) {
            for (int i = 0; i < snake.size(); i++) {
                Point segment = snake.get(i);
                
                // Draw snake body with gradient
                if (i == 0) {
                    // Head with different color
                    GradientPaint gp = new GradientPaint(
                        segment.x * CELL_SIZE, segment.y * CELL_SIZE,
                        new Color(138, 180, 248),
                        segment.x * CELL_SIZE + CELL_SIZE, segment.y * CELL_SIZE + CELL_SIZE,
                        new Color(98, 140, 208)
                    );
                    g2d.setPaint(gp);
                } else {
                    // Body with gradient
                    float ratio = (float) i / snake.size();
                    Color startColor = new Color(166, 227, 161);
                    Color endColor = new Color(126, 187, 121);
                    
                    if (i % 2 == 0) {
                        startColor = new Color(245, 194, 231);
                        endColor = new Color(205, 154, 191);
                    }
                    
                    GradientPaint gp = new GradientPaint(
                        segment.x * CELL_SIZE, segment.y * CELL_SIZE,
                        startColor,
                        segment.x * CELL_SIZE + CELL_SIZE, segment.y * CELL_SIZE + CELL_SIZE,
                        endColor
                    );
                    g2d.setPaint(gp);
                }
                
                // Draw rounded rectangle for snake segment
                g2d.fillRoundRect(
                    segment.x * CELL_SIZE + 2,
                    segment.y * CELL_SIZE + 2,
                    CELL_SIZE - 4,
                    CELL_SIZE - 4,
                    8, 8
                );
                
                // Draw border for snake segment
                g2d.setColor(new Color(30, 30, 40));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(
                    segment.x * CELL_SIZE + 2,
                    segment.y * CELL_SIZE + 2,
                    CELL_SIZE - 4,
                    CELL_SIZE - 4,
                    8, 8
                );
            }
        }
        
        private void drawApple(Graphics2D g2d) {
            // Draw apple with gradient and shine effect
            GradientPaint gp = new GradientPaint(
                apple.x * CELL_SIZE, apple.y * CELL_SIZE,
                new Color(255, 89, 94),
                apple.x * CELL_SIZE + CELL_SIZE, apple.y * CELL_SIZE + CELL_SIZE,
                new Color(205, 39, 44)
            );
            g2d.setPaint(gp);
            g2d.fillOval(
                apple.x * CELL_SIZE + 4,
                apple.y * CELL_SIZE + 4,
                CELL_SIZE - 8,
                CELL_SIZE - 8
            );
            
            // Draw apple shine
            g2d.setColor(new Color(255, 220, 220, 100));
            g2d.fillOval(
                apple.x * CELL_SIZE + 8,
                apple.y * CELL_SIZE + 8,
                8, 8
            );
            
            // Draw apple stem
            g2d.setColor(new Color(139, 69, 19));
            g2d.setStroke(new BasicStroke(3));
            g2d.drawLine(
                apple.x * CELL_SIZE + CELL_SIZE / 2,
                apple.y * CELL_SIZE + 4,
                apple.x * CELL_SIZE + CELL_SIZE / 2,
                apple.y * CELL_SIZE
            );
            
            // Draw apple leaf
            g2d.setColor(new Color(34, 139, 34));
            g2d.fillArc(
                apple.x * CELL_SIZE + CELL_SIZE / 2 - 5,
                apple.y * CELL_SIZE - 5,
                10, 10, 45, 180
            );
        }
        
        private void drawGameOver(Graphics2D g2d) {
            g2d.setColor(new Color(0, 0, 0, 180));
            g2d.fillRect(0, 0, getWidth(), getHeight());
            
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 48));
            g2d.setColor(new Color(255, 89, 94));
            
            String gameOverText = "GAME OVER";
            FontMetrics fm = g2d.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(gameOverText)) / 2;
            int y = getHeight() / 2 - 50;
            
            // Draw text shadow
            g2d.setColor(Color.BLACK);
            g2d.drawString(gameOverText, x + 3, y + 3);
            
            // Draw main text
            g2d.setColor(new Color(255, 89, 94));
            g2d.drawString(gameOverText, x, y);
            
            // Draw score
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 24));
            String scoreText = "Score: " + score + " | High Score: " + highScore;
            fm = g2d.getFontMetrics();
            x = (getWidth() - fm.stringWidth(scoreText)) / 2;
            y = getHeight() / 2 + 20;
            
            g2d.setColor(Color.WHITE);
            g2d.drawString(scoreText, x, y);
            
            // Draw restart instruction
            g2d.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            String restartText = "Press 'R' to restart or click Restart button";
            fm = g2d.getFontMetrics();
            x = (getWidth() - fm.stringWidth(restartText)) / 2;
            y = getHeight() / 2 + 60;
            
            g2d.setColor(new Color(200, 200, 200));
            g2d.drawString(restartText, x, y);
        }
        
        @Override
        public void keyPressed(KeyEvent e) {
            int keyCode = e.getKeyCode();
            
            switch (keyCode) {
                case KeyEvent.VK_UP:
                    if (direction != Direction.DOWN) {
                        nextDirection = Direction.UP;
                    }
                    break;
                case KeyEvent.VK_DOWN:
                    if (direction != Direction.UP) {
                        nextDirection = Direction.DOWN;
                    }
                    break;
                case KeyEvent.VK_LEFT:
                    if (direction != Direction.RIGHT) {
                        nextDirection = Direction.LEFT;
                    }
                    break;
                case KeyEvent.VK_RIGHT:
                    if (direction != Direction.LEFT) {
                        nextDirection = Direction.RIGHT;
                    }
                    break;
                case KeyEvent.VK_SPACE:
                    togglePause();
                    break;
                case KeyEvent.VK_R:
                    restartGame();
                    break;
                case KeyEvent.VK_ESCAPE:
                    System.exit(0);
                    break;
            }
        }
        
        @Override
        public void keyReleased(KeyEvent e) {}
        
        @Override
        public void keyTyped(KeyEvent e) {}
    }
    
    public static void main(String[] args) {
        // Set modern look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            SnakeGame game = new SnakeGame();
            game.setVisible(true);
        });
    }
}

