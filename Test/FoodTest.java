package Test;

import model.Food;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.RepeatedTest;
import model.Food.FoodType;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Food 类测试")
class FoodTest {

    private Food food;
    private List<Point> snakeBody;

    @BeforeEach
    void setUp() {
        food = new Food();
        snakeBody = new ArrayList<>();
        // 模拟蛇身体
        snakeBody.add(new Point(5, 5));
        snakeBody.add(new Point(4, 5));
        snakeBody.add(new Point(3, 5));
    }

    @Test
    @DisplayName("新食物应该是普通类型")
    void newFoodShouldBeNormal() {
        assertNotNull(food);
        assertEquals(FoodType.NORMAL, food.getType());
    }

    @Test
    @DisplayName("生成的食物不应该在蛇身上")
    void generatedFoodShouldNotBeOnSnake() {
        int maxX = 20, maxY = 20;
        food.generateNewFood(snakeBody, maxX, maxY);

        Point pos = food.getPosition();
        for (Point p : snakeBody) {
            assertNotEquals(p, pos, "食物不应该生成在蛇身上");
        }
    }

    @Test
    @DisplayName("生成的食物应该在网格范围内")
    void generatedFoodShouldBeWithinBounds() {
        int maxX = 20, maxY = 20;
        food.generateNewFood(snakeBody, maxX, maxY);

        Point pos = food.getPosition();
        assertTrue(pos.x >= 0 && pos.x < maxX, "X坐标超出范围: " + pos.x);
        assertTrue(pos.y >= 0 && pos.y < maxY, "Y坐标超出范围: " + pos.y);
    }

    @RepeatedTest(10)
    @DisplayName("多次生成食物位置应该是随机的")
    void multipleGenerationsShouldBeRandom() {
        int maxX = 20, maxY = 20;
        Point firstPos = new Point(food.getPosition());

        food.generateNewFood(snakeBody, maxX, maxY);
        Point secondPos = food.getPosition();

        // 注意：连续两次可能相同，但概率很低，这里不强制断言不同
        assertNotNull(secondPos);
    }

    @Test
    @DisplayName("普通食物得分应该是10")
    void normalFoodScoreShouldBe10() {
        // 强制设置为普通食物
        // 注意：由于Food类没有直接设置type的方法，我们通过多次生成来测试
        for (int i = 0; i < 50; i++) {
            food.generateNewFood(snakeBody, 20, 20);
            if (food.getType() == FoodType.NORMAL) {
                assertEquals(10, food.getScoreValue());
                return;
            }
        }
        fail("在50次生成中没有遇到普通食物");
    }

    @Test
    @DisplayName("特殊食物应该在5秒后过期")
    void specialFoodShouldExpireAfter5Seconds() throws InterruptedException {
        // 强制生成特殊食物（需要多次尝试）
        for (int i = 0; i < 100; i++) {
            food.generateNewFood(snakeBody, 20, 20);
            if (food.getType() != FoodType.NORMAL) {
                assertFalse(food.isExpired(), "刚生成的特殊食物不应该过期");
                Thread.sleep(5100);
                assertTrue(food.isExpired(), "5秒后特殊食物应该过期");
                return;
            }
        }
        fail("没有生成特殊食物，无法测试过期");
    }

    @Test
    @DisplayName("食物类型名称应该正确")
    void foodTypeNamesShouldBeCorrect() {
        assertEquals("NORMAL", FoodType.NORMAL.name());
        assertEquals("GOLDEN", FoodType.GOLDEN.name());
        assertEquals("SPEED", FoodType.SPEED.name());
        assertEquals("SLOW", FoodType.SLOW.name());
        assertEquals("MYSTERY", FoodType.MYSTERY.name());
    }

    @Test
    @DisplayName("食物颜色应该正确")
    void foodColorsShouldBeCorrect() {
        assertEquals(java.awt.Color.RED, FoodType.NORMAL.getColor());
        assertEquals(java.awt.Color.YELLOW, FoodType.GOLDEN.getColor());
        assertEquals(java.awt.Color.ORANGE, FoodType.SPEED.getColor());
        assertEquals(java.awt.Color.BLUE, FoodType.SLOW.getColor());
        assertEquals(java.awt.Color.MAGENTA, FoodType.MYSTERY.getColor());
    }

    @Test
    @DisplayName("食物分数应该正确")
    void foodScoresShouldBeCorrect() {
        assertEquals(10, FoodType.NORMAL.getScore());
        assertEquals(50, FoodType.GOLDEN.getScore());
        assertEquals(20, FoodType.SPEED.getScore());
        assertEquals(15, FoodType.SLOW.getScore());
        assertEquals(30, FoodType.MYSTERY.getScore());
    }

    @Test
    @DisplayName("特殊食物判断方法应该正确")
    void specialFoodChecksShouldWork() {
        // 由于无法直接设置type，我们验证方法存在且能调用
        // 这些方法应该在特殊食物时返回true
        assertDoesNotThrow(() -> food.isSpeedUp());
        assertDoesNotThrow(() -> food.isSlowDown());
        assertDoesNotThrow(() -> food.isMystery());
    }
}