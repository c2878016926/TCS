package model;

import enums.Direction;
import java.util.Random;
import java.awt.*;
import java.util.LinkedList;

public class Snake {

    private LinkedList<Point> body;      // 蛇的身体
    private Direction direction;         // 当前方向
    private Direction nextDirection;     // 下一个方向

    // ========== 蛇的特效属性 ==========
    private Color headColor;             // 蛇头颜色
    private Color bodyColor;             // 身体颜色
    private boolean hasGlowEffect;       // 是否有发光效果
    private boolean hasTrailEffect;      // 是否有拖尾效果
    private int effectTimer;             // 特效计时器

    // 拖尾效果记录（上一次尾巴的位置）
    private Point lastTailPosition;

    public Snake(int startX, int startY) {
        body = new LinkedList<>();
        body.add(new Point(startX, startY));         // 头
        body.add(new Point(startX - 1, startY));     // 身体1
        body.add(new Point(startX - 2, startY));     // 身体2

        direction = Direction.RIGHT;
        nextDirection = Direction.RIGHT;

        // 默认外观
        headColor = new Color(0, 200, 0);      // 亮绿色
        bodyColor = new Color(0, 150, 0);      // 暗绿色
        hasGlowEffect = false;
        hasTrailEffect = false;
        effectTimer = 0;
        lastTailPosition = null;
    }

    /**
     * 移动蛇
     * @param grow 是否变长
     */
    public void move(boolean grow) {
        // 保存移动前的尾巴位置（用于拖尾特效）
        if (hasTrailEffect && !body.isEmpty()) {
            lastTailPosition = new Point(body.getLast());
        }

        direction = nextDirection;

        Point head = body.getFirst();
        Point newHead = new Point(head);

        switch (direction) {
            case Direction.UP:    newHead.y--; break;
            case Direction.DOWN:  newHead.y++; break;
            case Direction.LEFT:  newHead.x--; break;
            case Direction.RIGHT: newHead.x++; break;
        }

        body.addFirst(newHead);
        if (!grow) {
            body.removeLast();
        }

        // 更新特效计时器
        if (effectTimer > 0) {
            effectTimer--;
            if (effectTimer == 0) {
                // 特效结束，恢复默认
                resetEffects();
            }
        }
    }

    /**
     * 设置方向（不能反向）
     */
    public void setDirection(Direction newDir) {
        if ((direction == Direction.UP && newDir != Direction.DOWN) ||
                (direction == Direction.DOWN && newDir != Direction.UP) ||
                (direction == Direction.LEFT && newDir != Direction.RIGHT) ||
                (direction == Direction.RIGHT && newDir != Direction.LEFT)) {
            this.nextDirection = newDir;
        }
    }

    // ========== 碰撞检测 ==========

    public boolean checkSelfCollision() {
        Point head = body.getFirst();
        for (int i = 1; i < body.size(); i++) {
            if (head.equals(body.get(i))) {
                return true;
            }
        }
        return false;
    }

    public boolean checkWallCollision(int maxX, int maxY) {
        Point head = body.getFirst();
        return head.x < 0 || head.x >= maxX || head.y < 0 || head.y >= maxY;
    }

    public boolean checkFoodCollision(Point foodPos) {
        return body.getFirst().equals(foodPos);
    }

    // ========== 特效方法 ==========

    /**
     * 激活加速特效（蛇变成橙色，有发光效果）
     */
    public void activateSpeedEffect() {
        headColor = new Color(255, 165, 0);    // 橙色蛇头
        bodyColor = new Color(255, 140, 0);    // 橙色身体
        hasGlowEffect = true;
        effectTimer = 50;  // 持续50次移动
    }

    /**
     * 激活减速特效（蛇变成蓝色）
     */
    public void activateSlowEffect() {
        headColor = new Color(100, 150, 255);  // 浅蓝蛇头
        bodyColor = new Color(50, 100, 200);   // 深蓝身体
        hasGlowEffect = false;
        effectTimer = 30;  // 持续30次移动
    }

    /**
     * 激活神秘效果（随机特效）
     */
    public void activateMysteryEffect() {
        Random rand = new Random();
        int effect = rand.nextInt(4);

        switch (effect) {
            case 0:
                // 彩虹色
                headColor = randomBrightColor();
                bodyColor = randomBrightColor();
                hasGlowEffect = true;
                break;
            case 1:
                // 金色
                headColor = new Color(255, 215, 0);
                bodyColor = new Color(218, 165, 32);
                hasGlowEffect = true;
                break;
            case 2:
                // 紫色
                headColor = new Color(180, 0, 255);
                bodyColor = new Color(128, 0, 128);
                hasGlowEffect = true;
                break;
            case 3:
                // 白色幽灵
                headColor = new Color(220, 220, 220);
                bodyColor = new Color(180, 180, 180);
                hasGlowEffect = true;
                break;
        }
        effectTimer = 40;
    }

    /**
     * 激活拖尾特效
     */
    public void activateTrailEffect() {
        hasTrailEffect = true;
        effectTimer = 60;
    }

    /**
     * 重置特效
     */
    private void resetEffects() {
        headColor = new Color(0, 200, 0);
        bodyColor = new Color(0, 150, 0);
        hasGlowEffect = false;
        hasTrailEffect = false;
    }

    /**
     * 生成随机亮色
     */
    private Color randomBrightColor() {
        Random rand = new Random();
        return new Color(
                rand.nextInt(156) + 100,  // 100-255
                rand.nextInt(156) + 100,
                rand.nextInt(156) + 100
        );
    }

    /**
     * 获取特效剩余时间
     */
    public int getEffectTimer() {
        return effectTimer;
    }

    /**
     * 当前是否有特效
     */
    public boolean hasEffect() {
        return effectTimer > 0;
    }

    // ========== 绘制方法 ==========

    /**
     * 绘制蛇（带特效）
     */
    public void draw(Graphics g, int tileSize, int offsetX, int offsetY) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 绘制拖尾效果
        if (hasTrailEffect && lastTailPosition != null) {
            drawTrail(g2d, tileSize, offsetX, offsetY);
        }

        // 绘制蛇身
        for (int i = 0; i < body.size(); i++) {
            Point p = body.get(i);
            int x = offsetX + p.x * tileSize;
            int y = offsetY + p.y * tileSize;

            if (i == 0) {
                drawHead(g2d, x, y, tileSize);
            } else {
                drawBodySegment(g2d, x, y, tileSize, i);
            }
        }
    }

    /**
     * 绘制蛇头
     */
    private void drawHead(Graphics2D g2d, int x, int y, int tileSize) {
        // 发光效果
        if (hasGlowEffect) {
            g2d.setColor(new Color(headColor.getRed(), headColor.getGreen(),
                    headColor.getBlue(), 100));
            g2d.fillRoundRect(x - 2, y - 2, tileSize + 4, tileSize + 4, 10, 10);
        }

        // 蛇头主体
        g2d.setColor(headColor);
        g2d.fillRoundRect(x + 1, y + 1, tileSize - 2, tileSize - 2, 8, 8);

        // 眼睛
        g2d.setColor(Color.WHITE);
        int eyeSize = tileSize / 4;
        int eyeOffset = tileSize / 4;

        switch (direction) {
            case Direction.UP:
                g2d.fillOval(x + eyeOffset, y + eyeOffset, eyeSize, eyeSize);
                g2d.fillOval(x + tileSize - eyeOffset - eyeSize, y + eyeOffset, eyeSize, eyeSize);
                break;
            case Direction.DOWN:
                g2d.fillOval(x + eyeOffset, y + tileSize - eyeOffset - eyeSize, eyeSize, eyeSize);
                g2d.fillOval(x + tileSize - eyeOffset - eyeSize, y + tileSize - eyeOffset - eyeSize, eyeSize, eyeSize);
                break;
            case Direction.LEFT:
                g2d.fillOval(x + eyeOffset, y + eyeOffset, eyeSize, eyeSize);
                g2d.fillOval(x + eyeOffset, y + tileSize - eyeOffset - eyeSize, eyeSize, eyeSize);
                break;
            case Direction.RIGHT:
                g2d.fillOval(x + tileSize - eyeOffset - eyeSize, y + eyeOffset, eyeSize, eyeSize);
                g2d.fillOval(x + tileSize - eyeOffset - eyeSize, y + tileSize - eyeOffset - eyeSize, eyeSize, eyeSize);
                break;
        }

        // 瞳孔
        g2d.setColor(Color.BLACK);
        int pupilSize = eyeSize - 4;
        g2d.fillOval(x + eyeOffset + 2, y + eyeOffset + 2, pupilSize, pupilSize);
        g2d.fillOval(x + tileSize - eyeOffset - eyeSize + 2, y + eyeOffset + 2, pupilSize, pupilSize);
    }

    /**
     * 绘制身体节
     */
    private void drawBodySegment(Graphics2D g2d, int x, int y, int tileSize, int index) {
        // 渐变效果：越靠近头部越亮
        int alpha = Math.max(80, 255 - index * 6);

        // 发光效果
        if (hasGlowEffect) {
            g2d.setColor(new Color(bodyColor.getRed(), bodyColor.getGreen(),
                    bodyColor.getBlue(), alpha / 2));
            g2d.fillRoundRect(x - 1, y - 1, tileSize + 2, tileSize + 2, 6, 6);
        }

        g2d.setColor(new Color(bodyColor.getRed(), bodyColor.getGreen(),
                bodyColor.getBlue(), alpha));
        g2d.fillRoundRect(x + 2, y + 2, tileSize - 4, tileSize - 4, 5, 5);
    }

    /**
     * 绘制拖尾效果
     */
    private void drawTrail(Graphics2D g2d, int tileSize, int offsetX, int offsetY) {
        if (lastTailPosition == null) return;

        int x = offsetX + lastTailPosition.x * tileSize;
        int y = offsetY + lastTailPosition.y * tileSize;

        // 半透明的拖尾
        g2d.setColor(new Color(bodyColor.getRed(), bodyColor.getGreen(),
                bodyColor.getBlue(), 60));
        g2d.fillRoundRect(x + 4, y + 4, tileSize - 8, tileSize - 8, 4, 4);
    }

    // ========== Getters ==========
    public LinkedList<Point> getBody() { return body; }
    public Direction getDirection() { return direction; }
    public int getLength() { return body.size(); }
    public Point getHead() { return body.getFirst(); }
    public boolean hasGlowEffect() { return hasGlowEffect; }
}