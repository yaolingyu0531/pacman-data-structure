package ds;

/**
 * 技能树数据结构，管理所有技能节点的插入、查找与遍历。
 *
 * 本版本把技能树组织成 7 个节点的满二叉树（深度 3、叶子 4）：
 *                 技能树根
 *              /          \
 *            加速          无敌
 *          /     \        /     \
 *      分数加成  磁铁    穿墙   额外生命
 *
 * MyTree 仍保留按 compareTo 插入的二叉搜索树实现；技能树本身采用固定
 * 的满二叉树骨架，方便对技能分支、前置条件与升级顺序进行组织。
 */
public class SkillTree {
    public static final String SPEED = "加速";
    public static final String SCORE_BONUS = "分数加成";
    public static final String MAGNET = "磁铁";
    public static final String INVINCIBLE = "无敌";
    public static final String WALL_PASS = "穿墙";
    public static final String EXTRA_LIFE = "额外生命";

    public static class Skill implements Comparable<Skill> {
        public String name;
        public String iconPath;
        public int level = 0;
        public int maxLevel = 1;
        public boolean unlocked = false;
        /** 按 1~6 累计技能点时可使用的快捷键编号（根节点为 0）。 */
        public int hotkey = 0;
        /** 界面下方显示的一行技能效果说明。 */
        public String description = "";
        /** 升级前置技能；为 null 表示只依赖根节点或无需前置。 */
        public Skill prerequisite = null;

        public Skill(String name, String iconPath, int maxLevel) {
            this.name = name;
            this.iconPath = iconPath;
            this.maxLevel = maxLevel;
        }

        @Override
        public int compareTo(Skill o) {
            return this.name.compareTo(o.name); // 按名称排序，保证二叉搜索树插入
        }
    }

    private MyTree tree;
    private Skill rootSkill;
    private final Skill[] hotkeySkills = new Skill[7];

    public SkillTree() {
        tree = new MyTree();

        // 7 个节点构成一棵满二叉树：A(根) 的左右子树各有 2 个孩子、4 个叶子。
        Skill root = new Skill("技能树根", "images/skill_root.png", 1);
        root.level = 1;
        root.unlocked = true;
        root.description = "已掌握的基础能力";

        Skill speed = new Skill(SPEED, "images/skill_speed.png", 3);
        speed.hotkey = 1;
        speed.prerequisite = root;
        speed.description = "每级幽灵行动间隔 +1 帧";

        Skill score = new Skill(SCORE_BONUS, "images/skill_score.png", 2);
        score.hotkey = 2;
        score.prerequisite = speed;
        score.description = "每颗豆得分 +5 分/级";

        Skill magnet = new Skill(MAGNET, "images/skill_magnet.png", 2);
        magnet.hotkey = 3;
        magnet.prerequisite = speed;
        magnet.description = "自动吃四周豆（2级加斜角）";

        Skill invincible = new Skill(INVINCIBLE, "images/skill_invincible.png", 2);
        invincible.hotkey = 4;
        invincible.prerequisite = root;
        invincible.description = "每级多挡一次碰撞";

        Skill wall = new Skill(WALL_PASS, "images/skill_wall.png", 1);
        wall.hotkey = 5;
        wall.prerequisite = invincible;
        wall.description = "撞墙时可穿过一次";

        Skill extraLife = new Skill(EXTRA_LIFE, "images/skill_life.png", 1);
        extraLife.hotkey = 6;
        extraLife.prerequisite = invincible;
        extraLife.description = "本局生命 +1";

        // 先用 MyTree 的插入操作安放根节点，再手工挂好满二叉树的左右孩子。
        tree.insert(root);
        MyTree.Node rootNode = tree.getRoot();
        MyTree.Node speedNode = new MyTree.Node(speed);
        MyTree.Node invincibleNode = new MyTree.Node(invincible);
        rootNode.left = speedNode;
        rootNode.right = invincibleNode;
        speedNode.left = new MyTree.Node(score);
        speedNode.right = new MyTree.Node(magnet);
        invincibleNode.left = new MyTree.Node(wall);
        invincibleNode.right = new MyTree.Node(extraLife);

        rootSkill = root;
        hotkeySkills[1] = speed;
        hotkeySkills[2] = score;
        hotkeySkills[3] = magnet;
        hotkeySkills[4] = invincible;
        hotkeySkills[5] = wall;
        hotkeySkills[6] = extraLife;
    }

    public MyTree getTree() { return tree; }
    public Skill getRootSkill() { return rootSkill; }

    /** @return 快捷键 1..6 对应的技能，编号无效返回 null */
    public Skill getHotkeySkill(int hotkey) {
        if (hotkey < 1 || hotkey >= hotkeySkills.length) return null;
        return hotkeySkills[hotkey];
    }

    /** @return 某技能当前等级，找不到返回 0 */
    public int getLevel(String name) {
        for (int i = 1; i < hotkeySkills.length; i++) {
            Skill s = hotkeySkills[i];
            if (s != null && s.name.equals(name)) return s.level;
        }
        return 0;
    }

    /** @return 6 个可升级技能的当前等级之和 */
    public int getTotalLevels() {
        int total = 0;
        for (int i = 1; i < hotkeySkills.length; i++) total += hotkeySkills[i].level;
        return total;
    }

    /**
     * 技能能否继续升级：未满级，且前置技能已经解锁。
     */
    public boolean canUpgrade(Skill skill) {
        if (skill == null || skill == rootSkill || skill.level >= skill.maxLevel) return false;
        return skill.prerequisite == null || skill.prerequisite.level > 0;
    }

    /** 消耗已由调用方扣除的技能点后，将指定快捷键的技能升一级。 */
    public boolean upgrade(int hotkey) {
        Skill skill = getHotkeySkill(hotkey);
        if (!canUpgrade(skill)) return false;
        skill.level++;
        skill.unlocked = true;
        return true;
    }
}
