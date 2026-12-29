import view.GamePanel;

import javax.imageio.ImageIO;
import javax.swing.Timer;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;

/**
 * 在无窗口环境下把 GamePanel 绘制成 PNG，用来检查 UI 是否可正常渲染。
 * 用法：java -Djava.awt.headless=true -Dpacman.noSound=true -cp out UiRenderTest [输出PNG]
 */
public class UiRenderTest {
    public static void main(String[] args) throws Exception {
        System.setProperty("pacman.noSound", "true");
        GamePanel panel = new GamePanel();

        Field timerField = GamePanel.class.getDeclaredField("timer");
        timerField.setAccessible(true);
        ((Timer) timerField.get(panel)).stop();

        panel.setSize(1100, 960);
        BufferedImage image = new BufferedImage(1100, 960, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        panel.paintComponent(g);
        g.dispose();

        String path = args.length > 0 ? args[0] : "doc/screenshots/game-screen.png";
        File out = new File(path);
        if (out.getParentFile() != null) out.getParentFile().mkdirs();
        ImageIO.write(image, "png", out);
        System.out.println("Rendered " + out.getAbsolutePath());
        System.exit(0);
    }
}
