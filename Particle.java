import java.awt.*;

public class Particle {
    int x, y;
    int vx, vy;
    int life;
    int maxLife;
    Color color;

    public Particle(int x, int y, Color color) {
        this.x = x;
        this.y = y;
        this.vx = (int)(Math.random() * 8 - 4);
        this.vy = (int)(Math.random() * 8 - 4);
        this.life = 20;
        this.maxLife = 20;
        this.color = color;
    }

    public boolean update() {
        x += vx;
        y += vy;
        life--;
        return life > 0;
    }

    public void draw(Graphics g) {
        int alpha = 255 * life / maxLife;
        Color c = new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
        g.setColor(c);
        g.fillRect(x, y, 3, 3);
    }
}
