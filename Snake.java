import java.awt.Point;
import java.util.LinkedList;

public class Snake {
    private LinkedList<Point> body;      // 蛇身坐标，头部在索引0
    private Direction currentDir;        // 当前移动方向
    private Direction nextDir;           // 下一次移动将要使用的方向

    public Snake(int startX, int startY) {
        body = new LinkedList<>();
        // 初始长度为3，水平放置
        body.add(new Point(startX, startY));      // 头
        body.add(new Point(startX - 1, startY));  // 身体
        body.add(new Point(startX - 2, startY));  // 尾
        currentDir = Direction.RIGHT;
        nextDir = Direction.RIGHT;
    }

    public Point getHead() {
        return body.getFirst();
    }

    public LinkedList<Point> getBody() {
        return body;
    }

    // 设置下一次移动的方向（由键盘控制）
    public void setNextDirection(Direction dir) {
        if (!dir.isOpposite(currentDir)) {
            nextDir = dir;
        }
    }

    // 获取下一步将要移动到的蛇头位置（考虑方向更新，不改变蛇本身）
    public Point getNextHead() {
        Direction moveDir = nextDir.isOpposite(currentDir) ? currentDir : nextDir;
        Point head = getHead();
        return new Point(head.x + moveDir.dx, head.y + moveDir.dy);
    }

    // 执行移动，ateFood 表示本次移动是否吃到食物
    public Point move(boolean ateFood) {
        // 确定实际移动方向（不能反向）
        if (!nextDir.isOpposite(currentDir)) {
            currentDir = nextDir;
        }
        Point head = getHead();
        Point newHead = new Point(head.x + currentDir.dx, head.y + currentDir.dy);
        body.addFirst(newHead);
        if (!ateFood) {
            body.removeLast();
        }
        return newHead;
    }

    // 检查新蛇头是否与身体碰撞（新头已经加入身体时使用）
    public boolean isSelfCollision(Point newHead) {
        int index = body.indexOf(newHead);
        return index != -1 && index != 0;
    }

    public int size() {
        return body.size();
    }

    public Direction getCurrentDirection() {
        return currentDir;
    }
}







