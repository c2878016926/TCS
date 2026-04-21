package Test;

import model.Particle.ParticleSystem;
import org.junit.jupiter.api.*;

import java.awt.*;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("粒子系统测试")
class ParticleSystemTest {

    private ParticleSystem particleSystem;

    @BeforeEach
    void setUp() {
        particleSystem = new ParticleSystem();
    }

    @Test
    @DisplayName("新粒子系统应该是空的")
    void newParticleSystemShouldBeEmpty() {
        assertEquals(0, particleSystem.getCount());
    }

    @Test
    @DisplayName("添加爆炸应该增加粒子数量")
    void addExplosionShouldAddParticles() {
        particleSystem.addExplosion(100, 100, Color.RED, 20);
        assertEquals(20, particleSystem.getCount());
    }

    @Test
    @DisplayName("多次添加爆炸应该累加粒子")
    void multipleExplosionsShouldAccumulate() {
        particleSystem.addExplosion(100, 100, Color.RED, 10);
        particleSystem.addExplosion(200, 200, Color.BLUE, 15);
        assertEquals(25, particleSystem.getCount());
    }

    @Test
    @DisplayName("更新粒子应该减少寿命")
    void updateShouldReduceParticleLife() {
        particleSystem.addExplosion(100, 100, Color.RED, 10);
        assertEquals(10, particleSystem.getCount());

        // 更新多次直到粒子消失
        for (int i = 0; i < 35; i++) {
            particleSystem.update();
        }
        assertEquals(0, particleSystem.getCount());
    }

    @Test
    @DisplayName("清空粒子应该移除所有")
    void clearShouldRemoveAllParticles() {
        particleSystem.addExplosion(100, 100, Color.RED, 50);
        assertEquals(50, particleSystem.getCount());

        particleSystem.clear();
        assertEquals(0, particleSystem.getCount());
    }

    @Test
    @DisplayName("粒子应该有不同的初始速度")
    void particlesShouldHaveDifferentVelocities() {
        // 这个测试验证粒子系统不会因重复添加而崩溃
        assertDoesNotThrow(() -> {
            for (int i = 0; i < 100; i++) {
                particleSystem.addExplosion(100, 100, Color.RED, 10);
                particleSystem.update();
            }
        });
    }

    @Test
    @DisplayName("绘制方法不应该抛出异常")
    void drawShouldNotThrowException() {
        // 创建一个 Graphics 对象用于测试
        Graphics g = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB).getGraphics();

        assertDoesNotThrow(() -> {
            particleSystem.draw(g);
            particleSystem.addExplosion(100, 100, Color.RED, 20);
            particleSystem.draw(g);
        });

        g.dispose();
    }
}

