import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GamePanel extends JPanel implements ActionListener {
    private static final int WIDTH = 400;
    private static final int HEIGHT = 400;
    private static final int UNIT_SIZE = 20;
    private static final int GRID_WIDTH = WIDTH / UNIT_SIZE;
    private static final int GRID_HEIGHT = HEIGHT / UNIT_SIZE;

    // 难度对应的速度（毫秒）
    private static final int EASY_DELAY = 200;
    private static final int NORMAL_DELAY = 150;
    private static final int HARD_DELAY = 100;

    private Snake snake;
    private Food food;
    private GameState state;
    private int score;
    private Timer timer;
    private Toolkit toolkit;

    // 难度相关
    private int currentDelay;
    private String currentDifficulty;
    private JComboBox<String> difficultySelector;
    private JButton startButton;
    private boolean gameStarted;
    private JFrame parentFrame;

    public GamePanel(JFrame frame) {
        this.parentFrame = frame;
        setPreferredSize(new Dimension(WIDTH, HEIGHT + 60)); // 增加高度容纳控制面板
        setBackground(Color.BLACK);
        setLayout(null); // 使用绝对布局，避免复杂布局问题
        setFocusable(true);
        toolkit = Toolkit.getDefaultToolkit();

        // 初始化游戏状态
        gameStarted = false;
        currentDifficulty = "普通";
        currentDelay = NORMAL_DELAY;

        // 创建控制面板组件
        setupControls();

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }
        });

        initGame();
    }

    private void setupControls() {
        // 难度选择标签
        JLabel difficultyLabel = new JLabel("选择难度:");
        difficultyLabel.setForeground(Color.WHITE);
        difficultyLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        difficultyLabel.setBounds(20, 410, 80, 30);
        add(difficultyLabel);

        // 难度下拉框
        String[] difficulties = {"简单", "普通", "困难"};
        difficultySelector = new JComboBox<>(difficulties);
        difficultySelector.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        difficultySelector.setBounds(100, 410, 80, 30);
        difficultySelector.addActionListener(e -> changeDifficulty());
        add(difficultySelector);

        // 开始按钮
        startButton = new JButton("开始游戏");
        startButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        startButton.setBackground(new Color(80, 180, 80));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.setBounds(200, 410, 100, 30);
        startButton.addActionListener(e -> startNewGame());
        add(startButton);

        // 重置按钮
        JButton resetButton = new JButton("重置");
        resetButton.setFont(new Font("微软雅黑", Font.BOLD, 12));
        resetButton.setBackground(new Color(200, 100, 100));
        resetButton.setForeground(Color.WHITE);
        resetButton.setFocusPainted(false);
        resetButton.setBounds(310, 410, 70, 30);
        resetButton.addActionListener(e -> resetToMenu());
        add(resetButton);
    }

    private void changeDifficulty() {
        if (!gameStarted) {
            String selected = (String) difficultySelector.getSelectedItem();
            switch (selected) {
                case "简单":
                    currentDelay = EASY_DELAY;
                    currentDifficulty = "简单";
                    break;
                case "普通":
                    currentDelay = NORMAL_DELAY;
                    currentDifficulty = "普通";
                    break;
                case "困难":
                    currentDelay = HARD_DELAY;
                    currentDifficulty = "困难";
                    break;
            }
        }
    }

    private void startNewGame() {
        if (timer != null) {
            timer.stop();
        }
        gameStarted = true;
        difficultySelector.setEnabled(false);
        startButton.setText("游戏中...");
        startButton.setBackground(new Color(100, 100, 100));
        startButton.setEnabled(false);
        initGame();
        requestFocusInWindow(); // 确保游戏面板获得键盘焦点
        repaint();
    }

    private void resetToMenu() {
        if (timer != null) {
            timer.stop();
        }
        gameStarted = false;
        difficultySelector.setEnabled(true);
        startButton.setText("开始游戏");
        startButton.setBackground(new Color(80, 180, 80));
        startButton.setEnabled(true);
        initGame();
        repaint();
    }

    private void initGame() {
        int startX = GRID_WIDTH / 2;
        int startY = GRID_HEIGHT / 2;
        snake = new Snake(startX, startY);
        food = new Food(GRID_WIDTH, GRID_HEIGHT);
        food.generate(snake);
        score = 0;
        state = GameState.RUNNING;

        if (gameStarted) {
            if (timer != null) timer.stop();
            timer = new Timer(currentDelay, this);
            timer.start();
        }
    }

    private void handleKeyPress(KeyEvent e) {
        int key = e.getKeyCode();

        // 按 R 键重置
        if (key == KeyEvent.VK_R) {
            resetToMenu();
            return;
        }

        // 只有游戏开始后才响应方向键
        if (!gameStarted || state != GameState.RUNNING) return;

        Direction dir = null;
        switch (key) {
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                dir = Direction.LEFT;
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                dir = Direction.RIGHT;
                break;
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                dir = Direction.UP;
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                dir = Direction.DOWN;
                break;
        }
        if (dir != null) {
            snake.setNextDirection(dir);
        }
    }

    private void playEatSound() {
        toolkit.beep();
    }

    private void playGameOverSound() {
        toolkit.beep();
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        toolkit.beep();
    }

    private void playWinSound() {
        for (int i = 0; i < 3; i++) {
            toolkit.beep();
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private void gameTick() {
        if (!gameStarted || state != GameState.RUNNING) return;

        Point nextHead = snake.getNextHead();
        boolean willEat = nextHead.equals(food.getPosition());
        Point actualNewHead = snake.move(willEat);

        // 边界碰撞
        if (actualNewHead.x < 0 || actualNewHead.x >= GRID_WIDTH ||
                actualNewHead.y < 0 || actualNewHead.y >= GRID_HEIGHT) {
            gameOver();
            return;
        }

        // 自身碰撞
        if (snake.isSelfCollision(actualNewHead)) {
            gameOver();
            return;
        }

        // 吃到食物
        if (willEat) {
            score++;
            playEatSound();
            food.generate(snake);
            if (snake.size() == GRID_WIDTH * GRID_HEIGHT) {
                winGame();
                return;
            }
        }

        repaint();
    }

    private void gameOver() {
        state = GameState.GAME_OVER;
        playGameOverSound();
        timer.stop();
        gameStarted = false;
        difficultySelector.setEnabled(true);
        startButton.setText("开始游戏");
        startButton.setBackground(new Color(80, 180, 80));
        startButton.setEnabled(true);
        repaint();
    }

    private void winGame() {
        state = GameState.WIN;
        playWinSound();
        timer.stop();
        gameStarted = false;
        difficultySelector.setEnabled(true);
        startButton.setText("开始游戏");
        startButton.setBackground(new Color(80, 180, 80));
        startButton.setEnabled(true);
        repaint();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        gameTick();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // 绘制游戏区域背景
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        drawGrid(g);
        drawFood(g);
        drawSnake(g);
        drawInfo(g);

        // 显示提示信息
        if (!gameStarted) {
            drawStartPrompt(g);
        }

        if ((state == GameState.GAME_OVER || state == GameState.WIN) && !gameStarted) {
            drawGameOver(g);
        }
    }

    private void drawInfo(Graphics g) {
        // 得分
        g.setColor(Color.WHITE);
        g.setFont(new Font("Monospaced", Font.BOLD, 16));
        g.drawString("得分: " + score, WIDTH - 80, 25);

        // 难度信息
        g.setFont(new Font("Monospaced", Font.PLAIN, 12));
        g.drawString("难度: " + currentDifficulty, 10, 20);

        if (gameStarted) {
            g.drawString("速度: " + currentDelay + "ms", 10, 38);
        }

        // 操作提示
        g.setFont(new Font("Monospaced", Font.PLAIN, 10));
        g.drawString("方向键/WASD 移动 | R 重置", WIDTH - 180, HEIGHT - 8);
    }

    private void drawStartPrompt(Graphics g) {
        g.setColor(new Color(255, 255, 100));
        g.setFont(new Font("Monospaced", Font.BOLD, 18));
        String msg = "点击「开始游戏」";
        FontMetrics fm = g.getFontMetrics();
        int x = (WIDTH - fm.stringWidth(msg)) / 2;
        int y = HEIGHT / 2;
        g.drawString(msg, x, y);

        g.setFont(new Font("Monospaced", Font.PLAIN, 12));
        String msg2 = "选择难度后开始挑战";
        FontMetrics fm2 = g.getFontMetrics();
        int x2 = (WIDTH - fm2.stringWidth(msg2)) / 2;
        g.drawString(msg2, x2, y + 25);
    }

    private void drawGameOver(Graphics g) {
        g.setColor(state == GameState.WIN ? new Color(255, 215, 0) : new Color(255, 80, 80));
        g.setFont(new Font("Monospaced", Font.BOLD, 28));
        String msg = state == GameState.WIN ? "胜利！" : "游戏结束";
        FontMetrics fm = g.getFontMetrics();
        int x = (WIDTH - fm.stringWidth(msg)) / 2;
        int y = HEIGHT / 2 + 40;
        g.drawString(msg, x, y);

        g.setFont(new Font("Monospaced", Font.PLAIN, 12));
        String msg2 = "点击「开始游戏」重新挑战";
        FontMetrics fm2 = g.getFontMetrics();
        int x2 = (WIDTH - fm2.stringWidth(msg2)) / 2;
        g.drawString(msg2, x2, y + 30);
    }

    private void drawGrid(Graphics g) {
        g.setColor(Color.DARK_GRAY);
        for (int i = 0; i <= GRID_WIDTH; i++) {
            g.drawLine(i * UNIT_SIZE, 0, i * UNIT_SIZE, HEIGHT);
            g.drawLine(0, i * UNIT_SIZE, WIDTH, i * UNIT_SIZE);
        }
    }

    private void drawFood(Graphics g) {
        Point p = food.getPosition();
        g.setColor(Color.RED);
        g.fillOval(p.x * UNIT_SIZE, p.y * UNIT_SIZE, UNIT_SIZE, UNIT_SIZE);
        // 添加高光效果
        g.setColor(new Color(255, 100, 100));
        g.fillOval(p.x * UNIT_SIZE + 4, p.y * UNIT_SIZE + 4, 6, 6);
    }

    private void drawSnake(Graphics g) {
        for (int i = 0; i < snake.size(); i++) {
            Point p = snake.getBody().get(i);
            if (i == 0) {
                // 蛇头
                g.setColor(new Color(80, 200, 80));
                g.fillRect(p.x * UNIT_SIZE, p.y * UNIT_SIZE, UNIT_SIZE, UNIT_SIZE);
                // 蛇头眼睛
                g.setColor(Color.WHITE);
                g.fillOval(p.x * UNIT_SIZE + 14, p.y * UNIT_SIZE + 5, 3, 3);
                g.fillOval(p.x * UNIT_SIZE + 14, p.y * UNIT_SIZE + 12, 3, 3);
                g.setColor(Color.BLACK);
                g.fillOval(p.x * UNIT_SIZE + 15, p.y * UNIT_SIZE + 5, 1, 1);
                g.fillOval(p.x * UNIT_SIZE + 15, p.y * UNIT_SIZE + 12, 1, 1);
            } else {
                // 蛇身渐变效果
                g.setColor(new Color(50, 150, 50));
                g.fillRect(p.x * UNIT_SIZE, p.y * UNIT_SIZE, UNIT_SIZE, UNIT_SIZE);
            }
            g.setColor(Color.BLACK);
            g.drawRect(p.x * UNIT_SIZE, p.y * UNIT_SIZE, UNIT_SIZE, UNIT_SIZE);
        }
    }
}