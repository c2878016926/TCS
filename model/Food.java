package model;

import java.awt.*;
import java.util.Random;

public class Food {

    // 食物类型
    public enum FoodType {
        NORMAL(10, Color.RED),           // 普通食物：10分，红色
        GOLDEN(50, Color.YELLOW),        // 金色食物：50分，黄色
        SPEED(20, Color.ORANGE),         // 加速食物：20分，橙色
        SLOW(15, Color.BLUE),            // 减速食物：15分，蓝色
        MYSTERY(30, Color.MAGENTA);      // 神秘食物：30分，紫色（随机效果）

        private final int score;
        private final Color color;

        FoodType(int score, Color color) {
            this.score = score;
            this.color = color;
        }

        public int getScore() { return score; }
        public Color getColor() { return color; }
    }

    private Point position;           // 食物位置
    private FoodType type;            // 食物类型
    private Random random;            // 随机数生成器
    private long spawnTime;           // 生成时间（特殊食物会消失）
    private boolean isSpecial;        // 是否特殊食物

    public Food() {
        random = new Random();
        position = new Point();
        type = FoodType.NORMAL;
        isSpecial = false;
    }

    /**
     * 生成新食物
     * @param snakeBody 蛇的身体（确保食物不生成在蛇身上）
     * @param maxX 最大X坐标
     * @param maxY 最大Y坐标
     */
    public void generateNewFood(java.util.List<Point> snakeBody, int maxX, int maxY) {
        int x, y;
        boolean validPosition;

        do {
            validPosition = true;
            x = random.nextInt(maxX);
            y = random.nextInt(maxY);

            // 检查是否在蛇身上
            for (Point p : snakeBody) {
                if (p.x == x && p.y == y) {
                    validPosition = false;
                    break;
                }
            }
        } while (!validPosition);

        position.setLocation(x, y);
        spawnTime = System.currentTimeMillis();

        // 30% 概率生成特殊食物
        if (random.nextInt(100) < 30) {
            int typeIndex = random.nextInt(FoodType.values().length);
            type = FoodType.values()[typeIndex];
            isSpecial = (type != FoodType.NORMAL);
        } else {
            type = FoodType.NORMAL;
            isSpecial = false;
        }
    }

    /**
     * 检查特殊食物是否过期（超过5秒消失）
     */
    public boolean isExpired() {
        return isSpecial && (System.currentTimeMillis() - spawnTime > 5000);
    }

    /**
     * 吃到食物后获得的分数
     */
    public int getScoreValue() {
        return type.getScore();
    }

    /**
     * 是否是加速食物
     */
    public boolean isSpeedUp() {
        return type == FoodType.SPEED;
    }

    /**
     * 是否是减速食物
     */
    public boolean isSlowDown() {
        return type == FoodType.SLOW;
    }

    /**
     * 是否是神秘食物
     */
    public boolean isMystery() {
        return type == FoodType.MYSTERY;
    }

    // ========== Getters ==========
    public Point getPosition() { return position; }
    public FoodType getType() { return type; }
    public Color getColor() { return type.getColor(); }
    public String getTypeName() { return type.name(); }
}