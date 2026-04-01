import java.awt.Point;
import java.util.Random;

public class Food {
    private Point position;
    private final int gridWidth;
    private final int gridHeight;
    private final Random random;

    public Food(int gridWidth, int gridHeight) {
        this.gridWidth = gridWidth;
        this.gridHeight = gridHeight;
        this.random = new Random();
        this.position = new Point(0, 0);
    }

    // 随机生成食物，避开蛇身
    public void generate(Snake snake) {
        int maxAttempts = 1000;
        for (int i = 0; i < maxAttempts; i++) {
            int x = random.nextInt(gridWidth);
            int y = random.nextInt(gridHeight);
            Point candidate = new Point(x, y);
            if (!snake.getBody().contains(candidate)) {
                position = candidate;
                return;
            }
        }
        // 如果几乎占满，遍历所有格子
        for (int x = 0; x < gridWidth; x++) {
            for (int y = 0; y < gridHeight; y++) {
                Point p = new Point(x, y);
                if (!snake.getBody().contains(p)) {
                    position = p;
                    return;
                }
            }
        }
        // 全满时，胜利条件由外部处理
        position = new Point(0, 0);
    }

    public Point getPosition() {
        return position;
    }
}