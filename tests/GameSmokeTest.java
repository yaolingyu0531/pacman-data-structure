import model.Map;
import model.Pacman;
import view.GamePanel;

import java.awt.event.KeyEvent;
import java.lang.reflect.Field;
import javax.swing.Timer;

/**
 * 通过调用 GamePanel 的键盘回调，检查移动、吃豆、撤销以及初始排行榜状态。
 */
public class GameSmokeTest {
    private static int checks = 0;

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
        checks++;
    }

    private static Object field(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static void key(GamePanel panel, int code) {
        panel.keyPressed(new KeyEvent(panel, KeyEvent.KEY_PRESSED,
                System.currentTimeMillis(), 0, code, KeyEvent.CHAR_UNDEFINED));
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("pacman.noSound", "true");
        GamePanel panel = new GamePanel();
        ((Timer) field(panel, "timer")).stop();

        Map map = (Map) field(panel, "map");
        Pacman pacman = (Pacman) field(panel, "pacman");
        int dots = map.getDotCount();

        // 撞墙不应移动、不应吃到脚下的豆子、不应产生撤销记录。
        key(panel, KeyEvent.VK_UP);
        check(pacman.getRow() == 1 && pacman.getCol() == 1, "撞墙后 Pacman 位置被改变");
        check(map.getDotCount() == dots, "撞墙不应吃豆");
        check(((Integer) field(panel, "score")).intValue() == 0, "撞墙不应得分");

        // 向右走一格应移动、吃豆并得分。
        key(panel, KeyEvent.VK_RIGHT);
        check(pacman.getRow() == 1 && pacman.getCol() == 2, "向右移动结果不正确");
        check(((Integer) field(panel, "score")).intValue() == 10, "吃豆后得分应为10");
        check(map.getDotCount() == dots - 1, "吃豆后链表计数未减少");

        // Z 应撤销上一次位置。
        key(panel, KeyEvent.VK_Z);
        check(pacman.getRow() == 1 && pacman.getCol() == 1, "撤销没有恢复上一次位置");

        // WASD 方向键也应有效（从这里向下走一格，若可行）。
        int r = pacman.getRow(), c = pacman.getCol();
        key(panel, KeyEvent.VK_S);
        check(pacman.getRow() != r || pacman.getCol() != c, "WASD 的 S 键没有响应");

        // 非法键不应改变位置。
        r = pacman.getRow(); c = pacman.getCol();
        key(panel, KeyEvent.VK_SPACE);
        check(pacman.getRow() == r && pacman.getCol() == c, "非法键改变了位置");

        check(((model.Leaderboard) field(panel, "leaderboard")).size() == 3, "初始排行榜应有3条示例记录");
        System.out.println("ALL GAME SMOKE TESTS PASSED: " + checks + " checks");
        System.exit(0);
    }
}
