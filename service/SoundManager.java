package service;

import javax.sound.sampled.*;
import java.io.*;

/**
 * 声音管理类 - 使用系统蜂鸣声（保证能出声）
 */
public class SoundManager {

    private boolean isMuted = false;           // 是否静音
    private Thread bgmThread;                  // 播放背景音乐的线程
    private volatile boolean bgmRunning = false;  // 背景音乐是否在播放

    public SoundManager() {
        // 构造函数，什么都不用做
    }

    /**
     * 播放背景音乐（循环的节奏）
     */
    public void playBackgroundMusic() {
        if (isMuted) return;           // 如果静音，直接返回
        if (bgmRunning) return;        // 如果已经在播放，不重复播放

        bgmRunning = true;
        bgmThread = new Thread(() -> {
            while (bgmRunning && !isMuted) {
                try {
                    // 发出一声系统蜂鸣
                    java.awt.Toolkit.getDefaultToolkit().beep();
                    Thread.sleep(400);   // 等0.4秒

                    java.awt.Toolkit.getDefaultToolkit().beep();
                    Thread.sleep(400);

                    java.awt.Toolkit.getDefaultToolkit().beep();
                    Thread.sleep(200);

                    java.awt.Toolkit.getDefaultToolkit().beep();
                    Thread.sleep(200);

                    java.awt.Toolkit.getDefaultToolkit().beep();
                    Thread.sleep(800);   // 等0.8秒，形成一个节奏
                } catch (InterruptedException e) {
                    break;  // 线程被中断就退出
                }
            }
        });
        bgmThread.start();  // 启动线程
    }

    /**
     * 停止背景音乐
     */
    public void stopBackgroundMusic() {
        bgmRunning = false;
        if (bgmThread != null) {
            bgmThread.interrupt();  // 中断线程
            bgmThread = null;
        }
    }

    /**
     * 播放吃食物音效（一声短蜂鸣）
     */
    public void playEatSound() {
        if (isMuted) return;
        new Thread(() -> {
            java.awt.Toolkit.getDefaultToolkit().beep();
        }).start();
    }

    /**
     * 播放特殊食物音效（快速两声）
     */
    public void playSpecialSound() {
        if (isMuted) return;
        new Thread(() -> {
            try {
                java.awt.Toolkit.getDefaultToolkit().beep();
                Thread.sleep(80);  // 间隔很短
                java.awt.Toolkit.getDefaultToolkit().beep();
            } catch (InterruptedException e) {}
        }).start();
    }

    /**
     * 播放游戏结束音效（三声）
     */
    public void playGameOverSound() {
        if (isMuted) return;
        new Thread(() -> {
            try {
                java.awt.Toolkit.getDefaultToolkit().beep();
                Thread.sleep(300);
                java.awt.Toolkit.getDefaultToolkit().beep();
                Thread.sleep(300);
                java.awt.Toolkit.getDefaultToolkit().beep();
            } catch (InterruptedException e) {}
        }).start();
    }

    /**
     * 切换静音状态
     */
    public void toggleMute() {
        isMuted = !isMuted;
        if (isMuted) {
            stopBackgroundMusic();
        } else {
            playBackgroundMusic();
        }
    }

    /**
     * 关闭音效系统（程序退出时调用）
     */
    public void shutdown() {
        stopBackgroundMusic();
    }

    public boolean isMuted() {
        return isMuted;
    }
}