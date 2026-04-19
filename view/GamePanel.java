package view;

import enums.Direction;
import enums.GameState;
import model.Food;
import model.Particle;
import model.Snake;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import service.SoundManager;

public class GamePanel extends JPanel implements ActionListener, KeyListener {

    // 游戏常量
    private static final int TILE_SIZE = 25;
    private static final int GRID_WIDTH = 30;
    private static final int GRID_HEIGHT = 20;
    private static final int PANEL_WIDTH = 900;
    private static final int PANEL_HEIGHT = 650;
    private static final String HIGH_SCORE_FILE = "snake_highscore.txt";


    // 游戏对象
    private Snake snake;
    private Food food;
    private Particle.ParticleSystem particleSystem;
    private Timer timer;

    // 游戏状态
    private GameState gameState;
    private int score;
    private int highScore;

    // 难度和速度
    private int currentDifficulty;      // 0=简单, 1=中等, 2=困难
    private int[] difficultySpeeds = {150, 100, 60};
    private int currentSpeed;
    private int speedEffectTimer;

    // UI组件
    private JButton startBtn, pauseBtn, restartBtn;
    private JComboBox<String> difficultyCombo;
    private JLabel scoreLabel, highScoreLabel, effectLabel;
    private JPanel controlPanel, infoPanel;

    private SoundManager soundManager;   // 声音管理器
    private boolean soundEnabled = true; // 声音开关，默认开启

    public GamePanel() {
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(new Color(30, 30, 30));
        setFocusable(true);
        addKeyListener(this);
        setLayout(new BorderLayout());

        // 初始化
        particleSystem = new Particle.ParticleSystem();
        loadHighScore();
        initGame();
        initUI();
        createControlPanel();

        timer = new Timer(difficultySpeeds[1], this);
        gameState = GameState.MENU;
        soundManager = new SoundManager();
    }

    private void initGame() {
        snake = new Snake(GRID_WIDTH / 2, GRID_HEIGHT / 2);
        food = new Food();
        food.generateNewFood(snake.getBody(), GRID_WIDTH, GRID_HEIGHT);
        score = 0;
        currentDifficulty = 1;
        currentSpeed = difficultySpeeds[1];
        speedEffectTimer = 0;
    }

    private void initUI() {
        infoPanel = new JPanel();
        infoPanel.setBackground(new Color(20, 20, 20));
        infoPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 5));

        scoreLabel = new JLabel("得分: 0");
        scoreLabel.setForeground(Color.WHITE);
        scoreLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));

        highScoreLabel = new JLabel("最高分: " + highScore);
        highScoreLabel.setForeground(new Color(255, 215, 0));
        highScoreLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));

        effectLabel = new JLabel("");
        effectLabel.setForeground(Color.CYAN);
        effectLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        infoPanel.add(scoreLabel);
        infoPanel.add(highScoreLabel);
        infoPanel.add(effectLabel);

        add(infoPanel, BorderLayout.NORTH);
    }

    private void createControlPanel() {
        controlPanel = new JPanel();
        controlPanel.setBackground(new Color(40, 40, 40));

        startBtn = new JButton("开始游戏");
        pauseBtn = new JButton("暂停");
        restartBtn = new JButton("重新开始");

        startBtn.addActionListener(e -> startGame());
        pauseBtn.addActionListener(e -> togglePause());
        restartBtn.addActionListener(e -> restartGame());

        difficultyCombo = new JComboBox<>(new String[]{"简单", "中等", "困难"});
        difficultyCombo.setSelectedIndex(1);
        difficultyCombo.addActionListener(e -> {
            currentDifficulty = difficultyCombo.getSelectedIndex();
            if (gameState != GameState.PLAYING) {
                currentSpeed = difficultySpeeds[currentDifficulty];
            }
        });

        controlPanel.add(startBtn);
        controlPanel.add(pauseBtn);
        controlPanel.add(restartBtn);
        controlPanel.add(new JLabel("  难度:"));
        controlPanel.add(difficultyCombo);

        add(controlPanel, BorderLayout.SOUTH);
    }

    private void startGame() {
        gameState = GameState.PLAYING;
        currentSpeed = difficultySpeeds[currentDifficulty];
        timer.setDelay(currentSpeed);
        timer.start();
        // 播放背景音乐
        if (soundEnabled) {
            soundManager.playBackgroundMusic();
        }
        requestFocusInWindow();
        repaint();
    }

    private void togglePause() {
        if (gameState == GameState.PLAYING) {
            gameState = GameState.PAUSED;
            timer.stop();
            pauseBtn.setText("继续");
        } else if (gameState == GameState.PAUSED) {
            gameState = GameState.PLAYING;
            timer.start();
            pauseBtn.setText("暂停");
        }
        repaint();
    }

    private void restartGame() {
        snake = new Snake(GRID_WIDTH / 2, GRID_HEIGHT / 2);
        food.generateNewFood(snake.getBody(), GRID_WIDTH, GRID_HEIGHT);
        score = 0;
        speedEffectTimer = 0;
        currentSpeed = difficultySpeeds[currentDifficulty];
        timer.setDelay(currentSpeed);
        particleSystem.clear();
        updateScoreDisplay();
        effectLabel.setText("");

        gameState = GameState.PLAYING;
        timer.start();
        requestFocusInWindow();
        repaint();
    }

    private void gameOver() {
        gameState = GameState.GAME_OVER;
        timer.stop();

        if (score > highScore) {
            highScore = score;
            saveHighScore();
            highScoreLabel.setText("最高分: " + highScore);
        }
        repaint();
    }

    private void updateScoreDisplay() {
        scoreLabel.setText("得分: " + score);
        if (score > highScore) {
            highScore = score;
            highScoreLabel.setText("最高分: " + highScore);
        }
    }

    private void loadHighScore() {
        try (BufferedReader reader = new BufferedReader(new FileReader(HIGH_SCORE_FILE))) {
            highScore = Integer.parseInt(reader.readLine());
        } catch (Exception e) {
            highScore = 0;
        }
    }

    private void saveHighScore() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HIGH_SCORE_FILE))) {
            writer.write(String.valueOf(highScore));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameState != GameState.PLAYING) return;

        // 更新粒子系统
        particleSystem.update();

        // 更新特效计时器
        if (speedEffectTimer > 0) {
            speedEffectTimer--;
            if (speedEffectTimer == 0) {
                currentSpeed = difficultySpeeds[currentDifficulty];
                timer.setDelay(currentSpeed);
                effectLabel.setText("");
            }
        }

        // 检查特殊食物是否过期
        if (food.isExpired()) {
            food.generateNewFood(snake.getBody(), GRID_WIDTH, GRID_HEIGHT);
        }

        // 检查是否吃到食物
        boolean willEat = snake.checkFoodCollision(food.getPosition());

        // 移动蛇
        snake.move(willEat);

        // 碰撞检测
        if (snake.checkSelfCollision() || snake.checkWallCollision(GRID_WIDTH, GRID_HEIGHT)) {
            gameOver();
            return;
        }

        // 吃到食物的处理
        if (willEat) {
            // 添加粒子特效
            Point head = snake.getHead();
            particleSystem.addExplosion(
                    head.x * TILE_SIZE + TILE_SIZE/2,
                    head.y * TILE_SIZE + TILE_SIZE/2,
                    food.getColor(),
                    15  // 粒子数量
            );

            // 加分
            score += food.getScoreValue();
            updateScoreDisplay();

            // 应用食物特效
            applyFoodEffect();

            // 生成新食物
            food.generateNewFood(snake.getBody(), GRID_WIDTH, GRID_HEIGHT);
        }

        repaint();
    }

    /**
     * 应用食物特效
     */
    private void applyFoodEffect() {
        if (food.isSpeedUp()) {
            // 加速效果
            currentSpeed = Math.max(30, currentSpeed - 40);
            timer.setDelay(currentSpeed);
            speedEffectTimer = 50;
            effectLabel.setText("⚡ 加速中！⚡");
            snake.activateSpeedEffect();
        } else if (food.isSlowDown()) {
            // 减速效果
            currentSpeed = currentSpeed + 40;
            timer.setDelay(currentSpeed);
            speedEffectTimer = 30;
            effectLabel.setText("🐢 减速中... 🐢");
            snake.activateSlowEffect();
        } else if (food.isMystery()) {
            // 神秘效果
            snake.activateMysteryEffect();
            effectLabel.setText("✨ 神秘效果！✨");
            speedEffectTimer = 40;
        }

        // 如果吃的是特殊食物，激活拖尾特效
        if (food.getType() != Food.FoodType.NORMAL) {
            snake.activateTrailEffect();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int gameAreaX = (getWidth() - GRID_WIDTH * TILE_SIZE) / 2;
        int gameAreaY = 60;

        // 画游戏区域背景
        g2d.setColor(new Color(20, 20, 20));
        g2d.fillRect(gameAreaX - 2, gameAreaY - 2,
                GRID_WIDTH * TILE_SIZE + 4, GRID_HEIGHT * TILE_SIZE + 4);
        g2d.setColor(new Color(50, 50, 50));
        g2d.drawRect(gameAreaX - 2, gameAreaY - 2,
                GRID_WIDTH * TILE_SIZE + 4, GRID_HEIGHT * TILE_SIZE + 4);

        // 画网格
        g2d.setColor(new Color(60, 60, 60));
        for (int i = 0; i <= GRID_WIDTH; i++) {
            g2d.drawLine(gameAreaX + i * TILE_SIZE, gameAreaY,
                    gameAreaX + i * TILE_SIZE, gameAreaY + GRID_HEIGHT * TILE_SIZE);
        }
        for (int i = 0; i <= GRID_HEIGHT; i++) {
            g2d.drawLine(gameAreaX, gameAreaY + i * TILE_SIZE,
                    gameAreaX + GRID_WIDTH * TILE_SIZE, gameAreaY + i * TILE_SIZE);
        }

        // 画食物
        Point foodPos = food.getPosition();
        g2d.setColor(food.getColor());
        int foodX = gameAreaX + foodPos.x * TILE_SIZE;
        int foodY = gameAreaY + foodPos.y * TILE_SIZE;

        // 特殊食物画大一点
        if (food.getType() != Food.FoodType.NORMAL) {
            g2d.fillOval(foodX + 2, foodY + 2, TILE_SIZE - 4, TILE_SIZE - 4);
            g2d.setColor(Color.WHITE);
            g2d.drawOval(foodX + 6, foodY + 6, TILE_SIZE - 12, TILE_SIZE - 12);
        } else {
            g2d.fillOval(foodX + 4, foodY + 4, TILE_SIZE - 8, TILE_SIZE - 8);
        }

        // 画蛇
        snake.draw(g2d, TILE_SIZE, gameAreaX, gameAreaY);

        // 画粒子
        particleSystem.draw(g2d);

        // 画状态文字
        if (gameState == GameState.MENU) {
            drawCenteredText(g2d, "贪吃蛇", 48, Color.WHITE, -30);
            drawCenteredText(g2d, "点击「开始游戏」", 20, Color.GRAY, 30);
        } else if (gameState == GameState.PAUSED) {
            drawCenteredText(g2d, "游戏暂停", 36, Color.YELLOW, 0);
        } else if (gameState == GameState.GAME_OVER) {
            drawCenteredText(g2d, "游戏结束", 36, Color.RED, -20);
            drawCenteredText(g2d, "得分: " + score, 20, Color.WHITE, 20);
        }

        // 显示蛇的特效状态
        if (snake.hasEffect()) {
            g2d.setColor(Color.CYAN);
            g2d.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            g2d.drawString("特效剩余: " + snake.getEffectTimer(),
                    gameAreaX + 10, gameAreaY + GRID_HEIGHT * TILE_SIZE + 20);
        }
    }

    private void drawCenteredText(Graphics2D g, String text, int fontSize, Color color, int yOffset) {
        g.setFont(new Font("微软雅黑", Font.BOLD, fontSize));
        g.setColor(color);
        FontMetrics fm = g.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(text)) / 2;
        int y = getHeight() / 2 + yOffset;
        g.drawString(text, x, y);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (gameState != GameState.PLAYING) return;

        switch (e.getKeyCode()) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                snake.setDirection(Direction.UP);
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                snake.setDirection(Direction.DOWN);
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                snake.setDirection(Direction.LEFT);
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                snake.setDirection(Direction.RIGHT);
                break;
            case KeyEvent.VK_SPACE:
                togglePause();
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}
    @Override
    public void keyTyped(KeyEvent e) {}
}