import ds.SkillTree;
import model.Map;
import model.Pacman;
import view.GamePanel;

import java.awt.event.KeyEvent;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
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

        // 新技能树：7 个节点、快捷键升级、前置条件、技能点扣除。
        SkillTree skillTree = (SkillTree) field(panel, "skillTree");
        int livesBefore = ((Integer) field(panel, "lives")).intValue();
        check(livesBefore == 3, "初始生命应为3");
        check(((Integer) field(panel, "skillPoints")).intValue() == 0, "初始技能点应为0");
        check(skillTree.getHotkeySkill(1).name.equals(SkillTree.SPEED), "技能树快捷键1不正确");
        Field sp = GamePanel.class.getDeclaredField("skillPoints");
        sp.setAccessible(true);
        sp.setInt(panel, 1);
        key(panel, KeyEvent.VK_2);
        check(skillTree.getLevel(SkillTree.SCORE_BONUS) == 0, "前置技能未解锁时不应升级成功");
        check(sp.getInt(panel) == 1, "升级失败不应消耗技能点");
        key(panel, KeyEvent.VK_1);
        check(skillTree.getLevel(SkillTree.SPEED) == 1, "按1应升级加速");
        check(sp.getInt(panel) == 0, "升级成功后应扣除1个技能点");
        sp.setInt(panel, 1);
        key(panel, KeyEvent.VK_2);
        check(skillTree.getLevel(SkillTree.SCORE_BONUS) == 1, "前置解锁后按2应升级分数加成");
        Method dotScore = GamePanel.class.getDeclaredMethod("getDotScore");
        dotScore.setAccessible(true);
        check(((Integer) dotScore.invoke(panel)).intValue() == 15, "分数加成后单豆得分应为15");

        // 生命与暂停：碰撞扣1条命并回起点；暂停时方向键无效。
        pacman.setPosition(10, 10);
        Method hitMethod = GamePanel.class.getDeclaredMethod("handleGhostContact");
        hitMethod.setAccessible(true);
        Object hit = hitMethod.invoke(panel);
        check(Boolean.TRUE.equals(hit), "碰撞未被检测到");
        check(((Integer) field(panel, "lives")).intValue() == livesBefore - 1, "被幽灵抓到应扣1条生命");
        check(pacman.getRow() == 1 && pacman.getCol() == 1, "被抓后应回到起点");
        key(panel, KeyEvent.VK_P);
        key(panel, KeyEvent.VK_RIGHT);
        check(pacman.getRow() == 1 && pacman.getCol() == 1, "暂停时方向键不应移动");
        key(panel, KeyEvent.VK_P);
        System.out.println("ALL GAME SMOKE TESTS PASSED: " + checks + " checks");
        System.exit(0);
    }
}
