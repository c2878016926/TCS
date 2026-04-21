package Test;

import enums.Direction;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Direction 枚举测试")
class DirectionTest {

    @Test
    @DisplayName("应该有4个方向")
    void shouldHaveFourDirections() {
        Direction[] values = Direction.values();
        assertEquals(4, values.length);
    }

    @Test
    @DisplayName("方向值应该正确")
    void directionValuesShouldBeCorrect() {
        assertNotNull(Direction.UP);
        assertNotNull(Direction.DOWN);
        assertNotNull(Direction.LEFT);
        assertNotNull(Direction.RIGHT);
    }

    @Test
    @DisplayName("方向名称应该正确")
    void directionNamesShouldBeCorrect() {
        assertEquals("UP", Direction.UP.name());
        assertEquals("DOWN", Direction.DOWN.name());
        assertEquals("LEFT", Direction.LEFT.name());
        assertEquals("RIGHT", Direction.RIGHT.name());
    }
}