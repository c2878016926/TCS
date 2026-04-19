package model;

import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * 粒子类 - 用于吃食物时的爆炸特效
 */
public class Particle {

    private double x, y;        // 位置
    private double vx, vy;      // 速度
    private int life;           // 生命值
    private Color color;        // 颜色
    private int size;           // 大小

    public Particle(double x, double y, Color color) {
        this.x = x;
        this.y = y;
        this.color = color;

        Random rand = new Random();
        this.vx = (rand.nextDouble() - 0.5) * 5;   // -2.5 ~ 2.5
        this.vy = (rand.nextDouble() - 0.5) * 5;
        this.life = 30;                            // 存活30帧
        this.size = rand.nextInt(6) + 2;           // 2~7像素
    }

    /**
     * 更新粒子状态
     */
    public void update() {
        x += vx;
        y += vy;
        vy += 0.1;  // 重力效果
        life--;
    }

    /**
     * 绘制粒子
     */
    public void draw(Graphics g) {
        int alpha = Math.min(255, life * 8);
        g.setColor(new Color(color.getRed(), color.getGreen(),
                color.getBlue(), alpha));
        g.fillOval((int)x, (int)y, size, size);
    }

    public boolean isAlive() {
        return life > 0;
    }

    // ========== 粒子系统（管理所有粒子） ==========
    public static class ParticleSystem {
        private List<Particle> particles = new ArrayList<>();

        /**
         * 添加爆炸粒子
         * @param x 爆炸中心X
         * @param y 爆炸中心Y
         * @param color 粒子颜色
         * @param count 粒子数量
         */
        public void addExplosion(double x, double y, Color color, int count) {
            for (int i = 0; i < count; i++) {
                particles.add(new Particle(x, y, color));
            }
        }

        /**
         * 更新所有粒子
         */
        public void update() {
            Iterator<Particle> it = particles.iterator();
            while (it.hasNext()) {
                Particle p = it.next();
                p.update();
                if (!p.isAlive()) {
                    it.remove();
                }
            }
        }

        /**
         * 绘制所有粒子
         */
        public void draw(Graphics g) {
            for (Particle p : particles) {
                p.draw(g);
            }
        }

        /**
         * 清空所有粒子
         */
        public void clear() {
            particles.clear();
        }

        public int getCount() {
            return particles.size();
        }
    }
}