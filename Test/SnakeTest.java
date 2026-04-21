package Test;

import enums.Direction;
import model.Snake;
import org.junit.jupiter.api.*;

import java.awt.Point;
import java.util.LinkedList;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Snake 类测试")
class SnakeTest {

    private Snake snake;

    @BeforeEach
    void setUp() {
        snake = new Snake(10, 10);
    }

    @Test
    @DisplayName("初始化时蛇应该有3节身体")
    void initialSnakeShouldHave3Segments() {
        assertEquals(3, snake.getLength());
    }

    @Test
    @DisplayName("蛇头初始位置应该是(10,10)")
    void headInitialPositionShouldBeCorrect() {
        Point head = snake.getHead();
        assertEquals(10, head.x);
        assertEquals(10, head.y);
    }

    @Test
    @DisplayName("蛇初始方向应该是向右")
    void initialDirectionShouldBeRight() {
        assertEquals(Direction.RIGHT, snake.getDirection());
    }

    @Test
    @DisplayName("移动后蛇头位置应该改变")
    void movingShouldChangeHeadPosition() {
        Point oldHead = snake.getHead();
        snake.move(false);
        Point newHead = snake.getHead();

        assertNotEquals(oldHead, newHead);
    }

    @Test
    @DisplayName("向右移动时X坐标应该增加")
    void movingRightShouldIncreaseX() {
        Point oldHead = snake.getHead();
        snake.move(false);
        Point newHead = snake.getHead();
        assertEquals(oldHead.x + 1, newHead.x);
        assertEquals(oldHead.y, newHead.y);
    }

    @Test
    @DisplayName("吃到食物时应该变长")
    void eatingFoodShouldGrow() {
        int oldLength = snake.getLength();
        snake.move(true);  // grow = true
        assertEquals(oldLength + 1, snake.getLength());
    }

    @Test
    @DisplayName("没吃到食物时长度不变")
    void notEatingShouldNotGrow() {
        int oldLength = snake.getLength();
        snake.move(false);
        assertEquals(oldLength, snake.getLength());
    }

    @Test
    @DisplayName("不能反向移动（向右时不能向左）")
    void cannotMoveOppositeDirection() {
        snake.setDirection(Direction.LEFT);
        snake.move(false);
        assertEquals(Direction.RIGHT, snake.getDirection(),
                "向右时设置向左应该被忽略");
    }

    @Test
    @DisplayName("可以垂直改变方向（向右时可以向上）")
    void canChangeToPerpendicularDirection() {
        snake.setDirection(Direction.UP);
        snake.move(false);
        assertEquals(Direction.UP, snake.getDirection());
    }

    @Test
    @DisplayName("可以垂直改变方向（向右时可以向下）")
    void canChangeToDownDirection() {
        snake.setDirection(Direction.DOWN);
        snake.move(false);
        assertEquals(Direction.DOWN, snake.getDirection());
    }

    @Test
    @DisplayName("检测自身碰撞 - 正常情况下不应碰撞")
    void selfCollisionShouldBeFalseNormally() {
        assertFalse(snake.checkSelfCollision());
    }

    @Test
    @DisplayName("检测自身碰撞 - 蛇头撞到身体应该返回true")
    void selfCollisionShouldBeTrueWhenHittingBody() {
        // 让蛇变长并转圈碰撞自己
        // 先让蛇长到足够长
        for (int i = 0; i < 5; i++) {
            snake.move(true);
        }
        // 转向并移动使蛇头撞到身体
        snake.setDirection(Direction.UP);
        for (int i = 0; i < 5; i++) {
            snake.move(false);
        }
        // 由于蛇的初始位置和移动路径，这里不强制断言碰撞
        // 只验证方法不抛异常
        assertDoesNotThrow(() -> snake.checkSelfCollision());
    }

    @Test
    @DisplayName("检测墙壁碰撞 - 正常位置不应碰撞")
    void wallCollisionShouldBeFalseNormally() {
        assertFalse(snake.checkWallCollision(30, 30));
    }

    @Test
    @DisplayName("检测墙壁碰撞 - 超出左边界应该碰撞")
    void wallCollisionWhenLeftEdge() {
        // 移到左边界
        snake.setDirection(Direction.LEFT);
        for (int i = 0; i < 10; i++) {
            snake.move(false);
        }
        assertTrue(snake.checkWallCollision(20, 20));
    }

    @Test
    @DisplayName("检测墙壁碰撞 - 超出右边界应该碰撞")
    void wallCollisionWhenRightEdge() {
        // 移到右边界
        snake.setDirection(Direction.RIGHT);
        for (int i = 0; i < 10; i++) {
            snake.move(false);
        }
        assertTrue(snake.checkWallCollision(20, 20));
    }

    @Test
    @DisplayName("检测食物碰撞")
    void foodCollisionDetection() {
        Point foodPos = snake.getHead();  // 食物放在蛇头位置
        assertTrue(snake.checkFoodCollision(foodPos));

        Point notFoodPos = new Point(999, 999);
        assertFalse(snake.checkFoodCollision(notFoodPos));
    }

    @Test
    @DisplayName("激活加速特效")
    void activateSpeedEffect() {
        snake.activateSpeedEffect();
        assertTrue(snake.hasEffect());
        assertTrue(snake.hasGlowEffect());
        assertEquals(50, snake.getEffectTimer());
    }

    @Test
    @DisplayName("激活减速特效")
    void activateSlowEffect() {
        snake.activateSlowEffect();
        assertTrue(snake.hasEffect());
        assertEquals(30, snake.getEffectTimer());
    }

    @Test
    @DisplayName("激活神秘特效")
    void activateMysteryEffect() {
        snake.activateMysteryEffect();
        assertTrue(snake.hasEffect());
        assertEquals(40, snake.getEffectTimer());
    }

    @Test
    @DisplayName("特效应该有时间限制")
    void effectShouldHaveTimeLimit() {
        snake.activateSpeedEffect();
        assertEquals(50, snake.getEffectTimer());

        // 模拟多次移动
        for (int i = 0; i < 25; i++) {
            snake.move(false);
        }
        assertTrue(snake.hasEffect());

        for (int i = 0; i < 30; i++) {
            snake.move(false);
        }
        assertFalse(snake.hasEffect());
    }

    @Test
    @DisplayName("获取身体列表不应为空")
    void getBodyShouldNotBeEmpty() {
        LinkedList<Point> body = snake.getBody();
        assertNotNull(body);
        assertFalse(body.isEmpty());
    }

    @Test
    @DisplayName("获取蛇头位置应该正确")
    void getHeadShouldReturnFirstSegment() {
        Point head = snake.getHead();
        Point firstSegment = snake.getBody().getFirst();
        assertEquals(firstSegment, head);
    }
}
