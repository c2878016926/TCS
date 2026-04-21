package Test;

import enums.GameState;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("GameState 枚举测试")
class GameStateTest {

    @Test
    @DisplayName("应该有4个游戏状态")
    void shouldHaveFourGameStates() {
        GameState[] values = GameState.values();
        assertEquals(4, values.length);
    }

    @Test
    @DisplayName("所有游戏状态都应该存在")
    void allGameStatesShouldExist() {
        assertAll("游戏状态",
                () -> assertNotNull(GameState.MENU),
                () -> assertNotNull(GameState.PLAYING),
                () -> assertNotNull(GameState.PAUSED),
                () -> assertNotNull(GameState.GAME_OVER)
        );
    }

    @Test
    @DisplayName("状态名称应该正确")
    void stateNamesShouldBeCorrect() {
        assertEquals("MENU", GameState.MENU.name());
        assertEquals("PLAYING", GameState.PLAYING.name());
        assertEquals("PAUSED", GameState.PAUSED.name());
        assertEquals("GAME_OVER", GameState.GAME_OVER.name());
    }
}
