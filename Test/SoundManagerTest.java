package Test;
import org.junit.jupiter.api.*;
import service.SoundManager;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SoundManager 测试（使用 Mock）")
class SoundManagerTest {

    private SoundManager soundManager;

    @BeforeEach
    void setUp() {
        soundManager = new SoundManager();
    }

    @AfterEach
    void tearDown() {
        soundManager.shutdown();
    }

    @Test
    @DisplayName("静音开关应该能切换状态")
    void muteToggleShouldWork() {
        assertFalse(soundManager.isMuted());

        soundManager.toggleMute();
        assertTrue(soundManager.isMuted());

        soundManager.toggleMute();
        assertFalse(soundManager.isMuted());
    }

    @Test
    @DisplayName("设置静音应该生效")
    void setMutedShouldWork() {
        soundManager.setMuted(true);
        assertTrue(soundManager.isMuted());

        soundManager.setMuted(false);
        assertFalse(soundManager.isMuted());
    }

    @Test
    @DisplayName("播放音效方法不应该抛出异常")
    void playSoundMethodsShouldNotThrow() {
        assertDoesNotThrow(() -> {
            soundManager.playEatSound();
            soundManager.playSpecialSound();
            soundManager.playGameOverSound();
        });
    }

    @Test
    @DisplayName("背景音乐控制方法不应该抛出异常")
    void backgroundMusicControlShouldNotThrow() {
        assertDoesNotThrow(() -> {
            soundManager.playBackgroundMusic();
            soundManager.pauseBackgroundMusic();
            soundManager.resumeBackgroundMusic();
            soundManager.stopBackgroundMusic();
        });
    }

    @Test
    @DisplayName("静音时播放音效不应该抛异常")
    void mutedPlayShouldNotThrow() {
        soundManager.setMuted(true);

        assertDoesNotThrow(() -> {
            soundManager.playEatSound();
            soundManager.playSpecialSound();
            soundManager.playGameOverSound();
            soundManager.playBackgroundMusic();
        });
    }
}