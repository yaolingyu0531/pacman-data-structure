package view;

import ds.SkillTree;
import ds.MyTree;
import java.awt.*;

public class SkillTreeView {
    private SkillTree skillTree;
    private static final Color UNLOCKED_FILL = new Color(30, 95, 125);
    private static final Color LOCKED_FILL = new Color(48, 53, 66);
    private static final Color UPGRADEABLE_BORDER = new Color(255, 209, 102);
    private static final Color UNLOCKED_BORDER = new Color(120, 220, 220);
    private static final Color LOCKED_BORDER = new Color(115, 125, 145);

    public SkillTreeView(SkillTree skillTree) {
        this.skillTree = skillTree;
    }

    /** 兼容旧调用：不显示技能点数时的画法。 */
    public void draw(Graphics g, int panelWidth, int mapWidth) {
        draw(g, panelWidth, mapWidth, 0);
    }

    public void draw(Graphics g, int panelWidth, int mapWidth, int skillPoints) {
        Graphics2D g2 = (Graphics2D) g;
        int rightPanelWidth = panelWidth - mapWidth;
        int nodeSize = 40;
        int minGap = 28;
        MyTree.Node root = skillTree.getTree().getRoot();
        int treeWidth = getSubtreeWidth(root, nodeSize, minGap);
        int startX = mapWidth + (rightPanelWidth - treeWidth) / 2;
        int startY = 310;

        g2.setFont(new Font("微软雅黑", Font.BOLD, 18));
        g2.setColor(Color.WHITE);
        g2.drawString("技能树", startX + treeWidth / 2 - 30, startY - 40);
        drawSkillTreeNodeSmart(g2, root, startX + treeWidth / 2, startY, nodeSize, minGap, skillPoints);

        // 二叉树统计：节点总数、树深度、叶子节点数
        MyTree tree = skillTree.getTree();
        int statsY = startY + tree.getDepth() * 60 + 20;
        g2.setFont(new Font("微软雅黑", Font.BOLD, 15));
        g2.setColor(Color.WHITE);
        g2.drawString("Total Skills: " + tree.getNodeCount(), mapWidth + 20, statsY);
        g2.drawString("Skills Level: " + tree.getDepth(), mapWidth + 20, statsY + 22);
        g2.drawString("Real Powerful Skills: " + tree.getLeafCount(), mapWidth + 20, statsY + 44);

        // 技能点与技能列表
        int infoY = statsY + 78;
        g2.setFont(new Font("微软雅黑", Font.BOLD, 16));
        g2.setColor(new Color(255, 209, 102));
        g2.drawString("技能点: " + skillPoints, mapWidth + 20, infoY);
        g2.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        g2.setColor(new Color(140, 180, 200));
        g2.drawString("按 1-6 升级 · 每 50 分 +1 点", mapWidth + 20, infoY + 19);

        int unlocked = 0;
        for (int i = 1; i <= 6; i++) {
            SkillTree.Skill skill = skillTree.getHotkeySkill(i);
            boolean learned = skill.level > 0;
            boolean canUpgrade = skillPoints > 0 && skillTree.canUpgrade(skill);
            if (learned) unlocked++;
            if (learned) g2.setColor(new Color(130, 230, 170));
            else if (canUpgrade) g2.setColor(UPGRADEABLE_BORDER);
            else g2.setColor(new Color(155, 170, 190));
            g2.setFont(new Font("微软雅黑", learned ? Font.BOLD : Font.PLAIN, 12));
            g2.drawString(i + " " + skill.name + " · " + skill.description,
                    mapWidth + 20, infoY + 42 + (i - 1) * 19);
        }
        g2.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        g2.setColor(new Color(140, 180, 200));
        g2.drawString("已解锁 " + unlocked + "/6 · 总等级 " + skillTree.getTotalLevels(),
                mapWidth + 20, infoY + 42 + 6 * 19 + 6);
    }

    private int getSubtreeWidth(MyTree.Node node, int nodeSize, int minGap) {
        if (node == null) return 0;
        if (node.left == null && node.right == null) return nodeSize;
        int leftWidth = getSubtreeWidth(node.left, nodeSize, minGap);
        int rightWidth = getSubtreeWidth(node.right, nodeSize, minGap);
        if (leftWidth == 0) leftWidth = nodeSize;
        if (rightWidth == 0) rightWidth = nodeSize;
        return leftWidth + rightWidth + minGap;
    }

    private void drawSkillTreeNodeSmart(Graphics2D g, MyTree.Node node, int x, int y,
                                        int nodeSize, int minGap, int skillPoints) {
        if (node == null) return;
        int leftWidth = getSubtreeWidth(node.left, nodeSize, minGap);
        int rightWidth = getSubtreeWidth(node.right, nodeSize, minGap);
        // 画连线和递归画子节点
        if (node.left != null) {
            int childX = x - (rightWidth + minGap) / 2;
            g.setColor(node.left.val.level > 0 ? new Color(120, 220, 220) : new Color(90, 150, 160));
            g.setStroke(new java.awt.BasicStroke(3));
            g.drawLine(x + nodeSize / 2, y + nodeSize, childX + nodeSize / 2, y + 60);
            drawSkillTreeNodeSmart(g, node.left, childX, y + 60, nodeSize, minGap, skillPoints);
        }
        if (node.right != null) {
            int childX = x + (leftWidth + minGap) / 2;
            g.setColor(node.right.val.level > 0 ? new Color(120, 220, 220) : new Color(90, 150, 160));
            g.setStroke(new java.awt.BasicStroke(3));
            g.drawLine(x + nodeSize / 2, y + nodeSize, childX + nodeSize / 2, y + 60);
            drawSkillTreeNodeSmart(g, node.right, childX, y + 60, nodeSize, minGap, skillPoints);
        }
        // 画节点
        drawSkillNode(g, node.val, x, y, nodeSize, skillPoints);
    }

    private void drawSkillNode(Graphics2D g, SkillTree.Skill skill, int x, int y,
                               int size, int skillPoints) {
        boolean learned = skill.level > 0;
        boolean canUpgrade = skillPoints > 0 && skillTree.canUpgrade(skill);
        g.setColor(learned ? UNLOCKED_FILL : LOCKED_FILL);
        g.fillRoundRect(x, y, size, size, 20, 20);
        g.setColor(canUpgrade ? UPGRADEABLE_BORDER : learned ? UNLOCKED_BORDER : LOCKED_BORDER);
        g.setStroke(new java.awt.BasicStroke(3));
        g.drawRoundRect(x, y, size, size, 20, 20);
        if (skill.iconPath != null) {
            java.awt.Image img = java.awt.Toolkit.getDefaultToolkit().getImage(skill.iconPath);
            g.drawImage(img, x + 8, y + 8, size - 16, size - 16, null);
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 14));
        java.awt.FontMetrics fm = g.getFontMetrics();
        int textWidth = fm.stringWidth(skill.name);
        g.drawString(skill.name, x + (size - textWidth) / 2, y + size + 18);
        if (skill.hotkey > 0) {
            g.setFont(new Font("Arial", Font.PLAIN, 11));
            String levelText = "Lv " + skill.level + "/" + skill.maxLevel;
            g.drawString(levelText, x + size - g.getFontMetrics().stringWidth(levelText) - 2, y + size - 4);
        }
    }
}
