import javax.swing.*;

public class SnakeGameMain {
    public static void main(String[] args) {
        JFrame frame = new JFrame("贪吃蛇游戏 - 难度选择版");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);

        GamePanel gamePanel = new GamePanel(frame);
        frame.add(gamePanel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // 确保游戏面板获得焦点
        gamePanel.requestFocusInWindow();
    }
}