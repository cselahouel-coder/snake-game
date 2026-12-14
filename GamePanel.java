import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.Timer;

public class GamePanel extends JPanel implements ActionListener, KeyListener {

    private static final int TILE_SIZE = 24;
    private static final int COLS = 25;
    private static final int ROWS = 25;
    private static final int BOARD_WIDTH = COLS * TILE_SIZE;
    private static final int BOARD_HEIGHT = ROWS * TILE_SIZE;
    private static final int HUD_HEIGHT = 56;
    private static final int FOOTER_HEIGHT = 34;
    private static final int PANEL_WIDTH = BOARD_WIDTH;
    private static final int PANEL_HEIGHT = HUD_HEIGHT + BOARD_HEIGHT + FOOTER_HEIGHT;

    private static final Color BACKGROUND_COLOR = new Color(0x181825);
    private static final Color HUD_COLOR = new Color(0x11111B);
    private static final Color BOARD_LIGHT = new Color(0x1E1E2E);
    private static final Color BOARD_DARK = new Color(0x1B1B29);
    private static final Color GRID_COLOR = new Color(0x262640);
    private static final Color BORDER_COLOR = new Color(0x313244);
    private static final Color TEXT_COLOR = new Color(0xF8FAFC);
    private static final Color MUTED_COLOR = new Color(0x94A3B8);
    private static final Color SNAKE_HEAD_COLOR = new Color(0x4ADE80);
    private static final Color SNAKE_BODY_COLOR = new Color(0x22C55E);
    private static final Color SNAKE_BODY_ALT_COLOR = new Color(0x16A34A);
    private static final Color FOOD_COLOR = new Color(0xEF4444);
    private static final Color FOOD_GOLD_COLOR = new Color(0xFBBF24);
    private static final Color OBSTACLE_COLOR = new Color(0x64748B);
    private static final Color OBSTACLE_HIGHLIGHT = new Color(0x94A3B8);
    private static final Color OVERLAY_COLOR = new Color(0, 0, 0, 175);

    private enum GameState {
        READY, PLAYING, PAUSED, GAME_OVER
    }

    private final Snake snake;
    private final Food food;
    private final Obstacle obstacle;
    private final SoundManager soundManager;
    private final Timer timer;

    private GameState state;
    private int score;
    private int highScore;
    private int level;
    private int animationTick;
    private boolean newHighScore;

    public GamePanel() {
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(BACKGROUND_COLOR);
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                requestFocusInWindow();
            }
        });

        snake = new Snake(COLS, ROWS);
        food = new Food();
        obstacle = new Obstacle();
        soundManager = new SoundManager();
        highScore = loadHighScore();
        level = 1;
        timer = new Timer(getDelayForLevel(level), this);
        resetGame();
        state = GameState.READY;
    }

    private void resetGame() {
        snake.reset();
        obstacle.clear();
        score = 0;
        level = 1;
        animationTick = 0;
        newHighScore = false;
        food.spawn(COLS, ROWS, snake.getBody(), obstacle.getObstacles());
        timer.setDelay(getDelayForLevel(level));
    }

    private void startGame() {
        resetGame();
        state = GameState.PLAYING;
        timer.setDelay(getDelayForLevel(level));
        timer.start();
        requestFocusInWindow();
        repaint();
    }

    private void togglePause() {
        if (state == GameState.PLAYING) {
            state = GameState.PAUSED;
            timer.stop();
        } else if (state == GameState.PAUSED) {
            state = GameState.PLAYING;
            timer.start();
        }
        repaint();
    }

    private int getDelayForLevel(int currentLevel) {
        return Math.max(60, 150 - (currentLevel - 1) * 15);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (state != GameState.PLAYING) {
            return;
        }
        animationTick++;
        stepGame();
        repaint();
    }

    private void stepGame() {
        Point nextHead = snake.getNextHead();
        boolean eatsFood = food.isAt(nextHead);
        snake.move(eatsFood);

        if (snake.collidesWithWall(COLS, ROWS)
                || snake.collidesWithSelf()
                || snake.collidesWithObstacle(obstacle.getObstacles())) {
            endGame();
            return;
        }

        if (eatsFood) {
            score += 10;
            soundManager.playEat();

            if (score > highScore) {
                highScore = score;
                newHighScore = true;
                saveHighScore();
            }

            int newLevel = score / 50 + 1;
            if (newLevel > level) {
                level = newLevel;
                timer.setDelay(getDelayForLevel(level));
                obstacle.addForLevel(level, COLS, ROWS, snake.getBody(), food.getPosition());
                soundManager.playLevelUp();
            }

            food.spawn(COLS, ROWS, snake.getBody(), obstacle.getObstacles());
            if (food.getPosition() == null) {
                endGame();
            }
        }
    }

    private void endGame() {
        state = GameState.GAME_OVER;
        timer.stop();
        soundManager.playGameOver();
        if (score > highScore) {
            highScore = score;
            newHighScore = true;
            saveHighScore();
        }
        repaint();
    }

    private int loadHighScore() {
        Path path = Paths.get("highscore.txt");
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line = reader.readLine();
            if (line != null) {
                return Math.max(0, Integer.parseInt(line.trim()));
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    private void saveHighScore() {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get("highscore.txt"))) {
            writer.write(Integer.toString(highScore));
        } catch (Exception ignored) {
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();
        switch (keyCode) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                snake.changeDirection(Snake.Direction.UP);
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                snake.changeDirection(Snake.Direction.DOWN);
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                snake.changeDirection(Snake.Direction.LEFT);
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                snake.changeDirection(Snake.Direction.RIGHT);
                break;
            case KeyEvent.VK_SPACE:
            case KeyEvent.VK_ENTER:
                if (state == GameState.READY || state == GameState.GAME_OVER) {
                    startGame();
                } else if (state == GameState.PAUSED) {
                    togglePause();
                }
                break;
            case KeyEvent.VK_P:
                if (state == GameState.PLAYING || state == GameState.PAUSED) {
                    togglePause();
                }
                break;
            case KeyEvent.VK_R:
                startGame();
                break;
            default:
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setColor(BACKGROUND_COLOR);
        g2.fillRect(0, 0, getWidth(), getHeight());

        drawHud(g2);
        drawBoard(g2);
        drawObstacles(g2);
        drawFood(g2);
        drawSnake(g2);
        drawFooter(g2);

        if (state == GameState.READY) {
            drawReadyOverlay(g2);
        } else if (state == GameState.PAUSED) {
            drawPausedOverlay(g2);
        } else if (state == GameState.GAME_OVER) {
            drawGameOverOverlay(g2);
        }
    }

    private void drawHud(Graphics2D g2) {
        g2.setColor(HUD_COLOR);
        g2.fillRect(0, 0, PANEL_WIDTH, HUD_HEIGHT);
        g2.setColor(BORDER_COLOR);
        g2.fillRect(0, HUD_HEIGHT - 2, PANEL_WIDTH, 2);

        g2.setFont(new Font("SansSerif", Font.BOLD, 18));

        g2.setColor(SNAKE_HEAD_COLOR);
        g2.drawString("Score: " + score, 18, HUD_HEIGHT / 2 + 7);

        g2.setColor(TEXT_COLOR);
        drawCenteredText(g2, "Level: " + level, HUD_HEIGHT / 2 + 7);

        g2.setColor(FOOD_GOLD_COLOR);
        String highScoreText = "High Score: " + highScore;
        int highScoreWidth = g2.getFontMetrics().stringWidth(highScoreText);
        g2.drawString(highScoreText, PANEL_WIDTH - 18 - highScoreWidth, HUD_HEIGHT / 2 + 7);
    }

    private void drawBoard(Graphics2D g2) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                g2.setColor((row + col) % 2 == 0 ? BOARD_LIGHT : BOARD_DARK);
                g2.fillRect(col * TILE_SIZE, HUD_HEIGHT + row * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }

        g2.setColor(GRID_COLOR);
        for (int col = 1; col < COLS; col++) {
            int x = col * TILE_SIZE;
            g2.drawLine(x, HUD_HEIGHT, x, HUD_HEIGHT + BOARD_HEIGHT);
        }
        for (int row = 1; row < ROWS; row++) {
            int y = HUD_HEIGHT + row * TILE_SIZE;
            g2.drawLine(0, y, BOARD_WIDTH, y);
        }

        g2.setColor(BORDER_COLOR);
        g2.drawRect(0, HUD_HEIGHT, BOARD_WIDTH - 1, BOARD_HEIGHT - 1);
    }

    private void drawObstacles(Graphics2D g2) {
        for (Point point : obstacle.getObstacles()) {
            int x = point.x * TILE_SIZE;
            int y = HUD_HEIGHT + point.y * TILE_SIZE;
            g2.setColor(OBSTACLE_COLOR);
            g2.fillRoundRect(x + 3, y + 3, TILE_SIZE - 6, TILE_SIZE - 6, 6, 6);
            g2.setColor(OBSTACLE_HIGHLIGHT);
            g2.fillRoundRect(x + 6, y + 5, TILE_SIZE - 12, 5, 3, 3);
        }
    }

    private void drawFood(Graphics2D g2) {
        Point position = food.getPosition();
        if (position == null) {
            return;
        }

        int centerX = position.x * TILE_SIZE + TILE_SIZE / 2;
        int centerY = HUD_HEIGHT + position.y * TILE_SIZE + TILE_SIZE / 2;
        double pulse = 1.0 + 0.08 * Math.sin(animationTick * 0.35);
        int radius = (int) Math.round(9 * pulse);

        g2.setColor(new Color(251, 191, 36, 55));
        g2.fillOval(centerX - radius - 4, centerY - radius - 4, (radius + 4) * 2, (radius + 4) * 2);

        g2.setColor(FOOD_COLOR);
        g2.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);

        g2.setColor(new Color(255, 255, 255, 170));
        g2.fillOval(centerX - 5, centerY - 6, 6, 4);

        g2.setColor(FOOD_GOLD_COLOR);
        g2.fillOval(centerX + 3, centerY - radius - 5, 8, 5);

        g2.setStroke(new BasicStroke(2));
        g2.setColor(new Color(0xB45309));
        g2.drawLine(centerX, centerY - radius + 2, centerX + 3, centerY - radius - 3);
        g2.setStroke(new BasicStroke(1));
    }

    private void drawSnake(Graphics2D g2) {
        List<Point> body = snake.getBody();

        for (int i = body.size() - 1; i >= 1; i--) {
            Point segment = body.get(i);
            int x = segment.x * TILE_SIZE;
            int y = HUD_HEIGHT + segment.y * TILE_SIZE;
            int inset = i == body.size() - 1 ? 4 : 2;
            g2.setColor(i % 2 == 0 ? SNAKE_BODY_COLOR : SNAKE_BODY_ALT_COLOR);
            g2.fillRoundRect(x + inset, y + inset, TILE_SIZE - inset * 2, TILE_SIZE - inset * 2, 8, 8);
        }

        Point head = body.get(0);
        int headX = head.x * TILE_SIZE;
        int headY = HUD_HEIGHT + head.y * TILE_SIZE;
        g2.setColor(SNAKE_HEAD_COLOR);
        g2.fillRoundRect(headX + 1, headY + 1, TILE_SIZE - 2, TILE_SIZE - 2, 10, 10);

        Snake.Direction direction = snake.getDirection();
        int centerX = headX + TILE_SIZE / 2;
        int centerY = headY + TILE_SIZE / 2;

        if (state == GameState.PLAYING || state == GameState.PAUSED) {
            int tongueBaseX = centerX + direction.getDx() * (TILE_SIZE / 2);
            int tongueBaseY = centerY + direction.getDy() * (TILE_SIZE / 2);
            int tongueTipX = tongueBaseX + direction.getDx() * 6;
            int tongueTipY = tongueBaseY + direction.getDy() * 6;
            int perpendicularX = -direction.getDy();
            int perpendicularY = direction.getDx();
            g2.setColor(FOOD_COLOR);
            g2.setStroke(new BasicStroke(2));
            g2.drawLine(tongueBaseX, tongueBaseY, tongueTipX, tongueTipY);
            g2.drawLine(tongueTipX, tongueTipY,
                    tongueTipX + perpendicularX * 3 + direction.getDx() * 3,
                    tongueTipY + perpendicularY * 3 + direction.getDy() * 3);
            g2.drawLine(tongueTipX, tongueTipY,
                    tongueTipX - perpendicularX * 3 + direction.getDx() * 3,
                    tongueTipY - perpendicularY * 3 + direction.getDy() * 3);
            g2.setStroke(new BasicStroke(1));
        }

        int perpendicularX = -direction.getDy();
        int perpendicularY = direction.getDx();
        for (int side = -1; side <= 1; side += 2) {
            int eyeX = centerX + direction.getDx() * 4 + perpendicularX * side * 6;
            int eyeY = centerY + direction.getDy() * 4 + perpendicularY * side * 6;
            g2.setColor(Color.WHITE);
            g2.fillOval(eyeX - 4, eyeY - 4, 8, 8);
            g2.setColor(new Color(0x111827));
            g2.fillOval(eyeX + direction.getDx() * 2 - 2, eyeY + direction.getDy() * 2 - 2, 4, 4);
        }
    }

    private void drawFooter(Graphics2D g2) {
        int footerY = PANEL_HEIGHT - FOOTER_HEIGHT;
        g2.setColor(HUD_COLOR);
        g2.fillRect(0, footerY, PANEL_WIDTH, FOOTER_HEIGHT);
        g2.setColor(BORDER_COLOR);
        g2.fillRect(0, footerY, PANEL_WIDTH, 2);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g2.setColor(MUTED_COLOR);
        drawCenteredText(g2, "Arrow Keys / WASD: Move   |   P: Pause   |   R: Restart   |   SPACE: Start", footerY + 22);
    }

    private void drawOverlayBackground(Graphics2D g2) {
        g2.setColor(OVERLAY_COLOR);
        g2.fillRect(0, HUD_HEIGHT, BOARD_WIDTH, BOARD_HEIGHT);
    }

    private void drawReadyOverlay(Graphics2D g2) {
        drawOverlayBackground(g2);
        int centerY = HUD_HEIGHT + BOARD_HEIGHT / 2;

        g2.setFont(new Font("SansSerif", Font.BOLD, 48));
        g2.setColor(SNAKE_HEAD_COLOR);
        drawCenteredText(g2, "SNAKE", centerY - 55);

        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2.setColor(TEXT_COLOR);
        drawCenteredText(g2, "Press SPACE or ENTER to Start", centerY - 10);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g2.setColor(MUTED_COLOR);
        drawCenteredText(g2, "Use Arrow Keys or WASD to move", centerY + 28);
        drawCenteredText(g2, "Eat food for +10 points. Every 50 points increases speed and adds obstacles.", centerY + 54);
    }

    private void drawPausedOverlay(Graphics2D g2) {
        drawOverlayBackground(g2);
        int centerY = HUD_HEIGHT + BOARD_HEIGHT / 2;

        g2.setFont(new Font("SansSerif", Font.BOLD, 44));
        g2.setColor(FOOD_GOLD_COLOR);
        drawCenteredText(g2, "PAUSED", centerY - 25);

        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2.setColor(TEXT_COLOR);
        drawCenteredText(g2, "Press P or SPACE to resume", centerY + 18);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g2.setColor(MUTED_COLOR);
        drawCenteredText(g2, "Press R to restart", centerY + 48);
    }

    private void drawGameOverOverlay(Graphics2D g2) {
        drawOverlayBackground(g2);
        int centerY = HUD_HEIGHT + BOARD_HEIGHT / 2;

        g2.setFont(new Font("SansSerif", Font.BOLD, 44));
        g2.setColor(new Color(0xF87171));
        drawCenteredText(g2, "GAME OVER", centerY - 55);

        if (newHighScore && score > 0) {
            g2.setFont(new Font("SansSerif", Font.BOLD, 18));
            g2.setColor(FOOD_GOLD_COLOR);
            drawCenteredText(g2, "New High Score!", centerY - 18);
        }

        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2.setColor(TEXT_COLOR);
        drawCenteredText(g2, "Score: " + score + "    High Score: " + highScore, centerY + 18);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        g2.setColor(MUTED_COLOR);
        drawCenteredText(g2, "Press SPACE, ENTER or R to play again", centerY + 52);
    }

    private void drawCenteredText(Graphics2D g2, String text, int y) {
        FontMetrics metrics = g2.getFontMetrics();
        int x = (PANEL_WIDTH - metrics.stringWidth(text)) / 2;
        g2.drawString(text, x, y);
    }
}
