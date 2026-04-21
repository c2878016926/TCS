package service;

import javax.sound.sampled.*;
import java.io.InputStream;

/**
 * 声音管理类 - 播放 WAV 文件（支持 JAR 内资源）
 */
public class SoundManager {

    private Clip eatClip;
    private Clip specialClip;
    private Clip gameOverClip;
    private Clip bgmClip;

    private boolean isMuted = false;
    private boolean isBgmPlaying = false;

    // 资源路径（以 / 开头，表示从 JAR 根目录查找）
    private static final String EAT_FILE = "/sounds/eat.wav";
    private static final String SPECIAL_FILE = "/sounds/special.wav";
    private static final String GAMEOVER_FILE = "/sounds/gameover.wav";
    private static final String BGM_FILE = "/sounds/bgm.wav";

    public SoundManager() {
        loadSounds();
    }

    private void loadSounds() {
        eatClip = loadClip(EAT_FILE);
        specialClip = loadClip(SPECIAL_FILE);
        gameOverClip = loadClip(GAMEOVER_FILE);
        bgmClip = loadClip(BGM_FILE);

        if (eatClip == null) System.out.println("⚠️ 普通食物音效加载失败");
        if (specialClip == null) System.out.println("⚠️ 特殊食物音效加载失败");
        if (gameOverClip == null) System.out.println("⚠️ 结束音效加载失败");
        if (bgmClip == null) System.out.println("⚠️ 未找到背景音乐，将静音运行");
    }

    private Clip loadClip(String resourcePath) {
        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            if (is == null) {
                System.err.println("❌ 资源不存在: " + resourcePath);
                return null;
            }
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(is);
            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            System.out.println("  ✅ 加载成功: " + resourcePath);
            return clip;
        } catch (Exception e) {
            System.err.println("❌ 加载失败: " + resourcePath + " - " + e.getMessage());
            return null;
        }
    }

    // ========== 背景音乐 ==========

    public void playBackgroundMusic() {
        if (isMuted) return;
        if (isBgmPlaying) return;
        if (bgmClip == null) return;

        bgmClip.setFramePosition(0);
        bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
        bgmClip.start();
        isBgmPlaying = true;
        System.out.println("🎵 背景音乐开始播放");
    }

    public void stopBackgroundMusic() {
        if (bgmClip != null && bgmClip.isRunning()) {
            bgmClip.stop();
        }
        isBgmPlaying = false;
    }

    public void pauseBackgroundMusic() {
        if (bgmClip != null && bgmClip.isRunning()) {
            bgmClip.stop();
            isBgmPlaying = false;
        }
    }

    public void resumeBackgroundMusic() {
        if (isMuted) return;
        if (bgmClip != null && !isBgmPlaying) {
            bgmClip.start();
            isBgmPlaying = true;
        }
    }

    // ========== 音效 ==========

    public void playEatSound() {
        if (isMuted) return;
        if (eatClip != null) {
            eatClip.setFramePosition(0);
            eatClip.start();
        } else {
            java.awt.Toolkit.getDefaultToolkit().beep();
        }
    }

    public void playSpecialSound() {
        if (isMuted) return;
        if (specialClip != null) {
            specialClip.setFramePosition(0);
            specialClip.start();
        } else {
            new Thread(() -> {
                java.awt.Toolkit.getDefaultToolkit().beep();
                try { Thread.sleep(80); } catch (InterruptedException ignored) {}
                java.awt.Toolkit.getDefaultToolkit().beep();
            }).start();
        }
    }

    public void playGameOverSound() {
        if (isMuted) return;
        stopBackgroundMusic();
        if (gameOverClip != null) {
            gameOverClip.setFramePosition(0);
            gameOverClip.start();
        } else {
            new Thread(() -> {
                for (int i = 0; i < 3; i++) {
                    java.awt.Toolkit.getDefaultToolkit().beep();
                    try { Thread.sleep(300); } catch (InterruptedException ignored) {}
                }
            }).start();
        }
    }

    // ========== 控制 ==========

    public void toggleMute() {
        isMuted = !isMuted;
        if (isMuted) {
            pauseBackgroundMusic();
        } else {
            resumeBackgroundMusic();
        }
    }

    public void setMuted(boolean muted) {
        isMuted = muted;
        if (muted) {
            pauseBackgroundMusic();
        } else {
            resumeBackgroundMusic();
        }
    }

    public boolean isMuted() {
        return isMuted;
    }

    public void shutdown() {
        stopBackgroundMusic();
        try { if (eatClip != null) eatClip.close(); } catch (Exception ignored) {}
        try { if (specialClip != null) specialClip.close(); } catch (Exception ignored) {}
        try { if (gameOverClip != null) gameOverClip.close(); } catch (Exception ignored) {}
        try { if (bgmClip != null) bgmClip.close(); } catch (Exception ignored) {}
    }
}