package app;
import javax.swing.JFrame;
import view.GamePanel;

import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;

public class Game {
    public static void main(String[] args) {
        JFrame frame = new JFrame("Pacman Data Structure Edition");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);
        GamePanel panel = new GamePanel();
        frame.add(panel);
        // 按屏幕可用区域自适应窗口大小，避免小屏上底部信息被裁掉。
        Rectangle usable = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int width = Math.min(1100, usable.width);
        int height = Math.min(1000, usable.height);
        frame.setSize(width, height);
        frame.setLocation(usable.x + (usable.width - width) / 2,
                usable.y + Math.max(0, (usable.height - height) / 2));
        frame.setVisible(true);
        panel.requestFocusInWindow();
    }
}
