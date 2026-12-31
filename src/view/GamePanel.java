package view;

import javax.swing.*;
import javax.sound.sampled.*;

import ds.SkillTree;
import model.Map;
import model.Pacman;
import model.Ghost;
import model.UndoStack;
import model.Leaderboard;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings({"serial", "this-escape"})
public class GamePanel extends JPanel implements ActionListener, KeyListener {
    private static final long serialVersionUID = 12345L;
    private static final int DESIGN_WIDTH = 1100;
    private static final int DESIGN_HEIGHT = 960;
	private Timer timer;
    private Map map;
    private Pacman pacman;
    private PacmanView pacmanView;
    private MapView mapView;
    private List<Ghost> ghosts = new ArrayList<>();
    private List<GhostView> ghostViews = new ArrayList<>();
    private LeaderboardView leaderboardView;
    private SkillTreeView skillTreeView;
    private UndoStack undoStack;
    private Leaderboard leaderboard;
    private SkillTree skillTree;
    private int ghostMoveCounter = 0;
    private int ghostMoveInterval = 3; // 幽灵每3帧移动一次
    private static final int SKILL_POINT_STEP = 50;
    private static final int START_LIVES = 3;
    private int lives = START_LIVES;
    private int skillPoints = 0;
    private int nextSkillPointAt = SKILL_POINT_STEP;
    private int shieldCharges = 0;
    private int wallPassCharges = 0;
    private boolean paused = false;
    private String statusMessage = "";
    private long statusMessageUntil = 0L;
    private boolean gameOver = false;
    private boolean playerWon = false;
    private boolean scoreRecorded = false;
    private int score = 0;
    private static final String PLAYER_NAME = "You";
    private Clip eatClip; // 用于控制吃豆子音效
    private Clip bgmClip; // 背景音乐

    public GamePanel() {
        setFocusable(true);
        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(1100, 960));
        addKeyListener(this);
        map = new Map();
        pacman = new Pacman(1, 1);
        pacmanView = new PacmanView(pacman);
        mapView = new MapView(map);
        ghosts.add(new Ghost(10, 10, "images/ghost1.png"));
        ghosts.add(new Ghost(10, 9, "images/ghost2.png"));
        ghosts.add(new Ghost(11, 10, "images/ghost3.png"));
        ghosts.add(new Ghost(11, 9, "images/ghost4.png"));
        for (Ghost ghost : ghosts) {
            ghostViews.add(new GhostView(ghost));
        }
        leaderboard = new Leaderboard();
        leaderboard.addScore("Bob", 200);
        leaderboard.addScore("Carol", 150);
        leaderboard.addScore("Alice", 120);
        leaderboardView = new LeaderboardView(leaderboard);
        skillTree = new SkillTree();
        skillTreeView = new SkillTreeView(skillTree);
        undoStack = new UndoStack();
        // 遍历MyTree并打印所有技能名（示例）
        java.util.List<SkillTree.Skill> allSkills = skillTree.getTree().traverse();
        for (SkillTree.Skill skill : allSkills) {
            System.out.println("技能树节点: " + skill.name);
        }
        timer = new Timer(100, this);
        timer.start();
        playBgm(); // 启动时播放背景音乐
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        // 以设计尺寸为逻辑画布，按当前窗口等比缩放，小屏也能显示完整地图与提示。
        double scale = Math.min(getWidth() / (double) DESIGN_WIDTH, getHeight() / (double) DESIGN_HEIGHT);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate((getWidth() - DESIGN_WIDTH * scale) / 2.0, (getHeight() - DESIGN_HEIGHT * scale) / 2.0);
        g2.scale(scale, scale);
        mapView.draw(g2);
        pacmanView.draw(g2, Map.TILE_SIZE);
        for (GhostView gv : ghostViews) {
            gv.draw(g2, Map.TILE_SIZE);
        }
        leaderboardView.draw(g2, Map.COLS * Map.TILE_SIZE + 30, 50, score);
        skillTreeView.draw(g2, DESIGN_WIDTH, Map.COLS * Map.TILE_SIZE, skillPoints);

        // 通过链表 size() 统计剩余豆子数，并显示生命与操作提示
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("微软雅黑", Font.BOLD, 18));
        g2.drawString("Dots left: " + map.getDotCount() + "    Lives: " + lives,
                20, Map.ROWS * Map.TILE_SIZE + 26);
        g2.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        g2.drawString("方向键 / WASD 移动 · Z 撤销 · P 暂停 · 1-6 升级技能",
                20, Map.ROWS * Map.TILE_SIZE + 48);
        if (statusMessage != null && !statusMessage.isEmpty()
                && System.currentTimeMillis() < statusMessageUntil) {
            g2.setColor(new Color(255, 209, 102));
            g2.setFont(new Font("微软雅黑", Font.BOLD, 15));
            g2.drawString(statusMessage, 20, Map.ROWS * Map.TILE_SIZE + 70);
        }
        if (paused) {
            g2.setColor(new Color(0, 0, 0, 175));
            g2.fillRect(0, 0, DESIGN_WIDTH, DESIGN_HEIGHT);
            g2.setColor(new Color(255, 209, 102));
            g2.setFont(new Font("微软雅黑", Font.BOLD, 46));
            String pauseText = "已暂停 · 按 P 继续";
            int tw = g2.getFontMetrics().stringWidth(pauseText);
            g2.drawString(pauseText, (DESIGN_WIDTH - tw) / 2, 480);
        }
        g2.dispose();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameOver || paused) return;
        // 幽灵每 ghostMoveInterval 帧才移动一次；“加速”每级让它晚 1 帧行动
        ghostMoveCounter++;
        if (ghostMoveCounter >= ghostMoveInterval + skillTree.getLevel(SkillTree.SPEED)) {
            for (int i = 0; i < ghosts.size(); i++) {
                Ghost ghost = ghosts.get(i);
                int targetRow = pacman.getRow();
                int targetCol = pacman.getCol();
                if (i == 1) { // 粉色，追Pacman前方4格
                    int[] front = pacman.getFront(4, map);
                    targetRow = front[0];
                    targetCol = front[1];
                } else if (i == 2) { // 蓝色，追Pacman和红幽灵的中点
                    Ghost red = ghosts.get(0);
                    targetRow = (pacman.getRow() + red.row) / 2;
                    targetCol = (pacman.getCol() + red.col) / 2;
                } else if (i == 3) { // 橙色，远追Pacman，近追左下角
                    int dist = Math.abs(ghost.row - pacman.getRow()) + Math.abs(ghost.col - pacman.getCol());
                    if (dist > 8) {
                        targetRow = pacman.getRow();
                        targetCol = pacman.getCol();
                    } else {
                        targetRow = map.getRows() - 2;
                        targetCol = 1;
                    }
                }
                if (map.isWall(targetRow, targetCol)) {
                    targetRow = pacman.getRow();
                    targetCol = pacman.getCol();
                }
                ghost.moveBFS(map, targetRow, targetCol);
            }
            ghostMoveCounter = 0;
        }
        // 检查Pacman是否被幽灵抓到：护盾/生命在这里扣除并传送回起点
        handleGhostContact();
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (gameOver) return;

        int key = e.getKeyCode();
        if (key == KeyEvent.VK_P) {
            paused = !paused;
            repaint();
            return;
        }
        if (paused) return;

        if (key >= KeyEvent.VK_1 && key <= KeyEvent.VK_6) {
            tryUpgradeSkill(key - KeyEvent.VK_0);
            return;
        }

        if (key == KeyEvent.VK_Z) {
            int[] pos = undoStack.pop();
            if (pos != null) {
                pacman.setPosition(pos[0], pos[1]);
                repaint();
            }
            return;
        }

        if (!Pacman.isDirectionKey(key)) {
            return;
        }

        int oldRow = pacman.getRow();
        int oldCol = pacman.getCol();
        pacman.setDirection(key);
        boolean ateDot = pacman.move(map);
        boolean moved = pacman.getRow() != oldRow || pacman.getCol() != oldCol;

        // 没有 穿墙 次数的人被墙挡住；有技能时自动消耗一次穿过墙
        if (!moved && wallPassCharges > 0 && pacman.forceMove(map)) {
            moved = true;
            wallPassCharges--;
            setStatusMessage("穿墙成功！剩余穿墙次数：" + wallPassCharges);
        }
        if (!moved) {
            return; // 撞墙：本次按键没有产生移动，不压入撤销栈
        }

        undoStack.push(oldRow, oldCol);
        if (ateDot) {
            addScore(getDotScore());
            playEatSound();
        }
        if (eatMagnetDots() > 0) {
            playEatSound();
        }

        if (handleGhostContact()) {
            if (!gameOver && map.getDotCount() == 0) {
                triggerGameOver(true);
            } else {
                repaint();
            }
            return;
        }

        // 当豆子全部被吃完时通关
        if (map.getDotCount() == 0) {
            triggerGameOver(true);
            return;
        }

        repaint();
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}

    /** @return 当前吃掉一颗豆子的得分（含「分数加成」等级加成）。 */
    private int getDotScore() {
        return 10 + 5 * skillTree.getLevel(SkillTree.SCORE_BONUS);
    }

    /** 加分，并按照每 50 分一个的节奏发放技能点。 */
    private void addScore(int points) {
        score += points;
        while (score >= nextSkillPointAt) {
            skillPoints++;
            nextSkillPointAt += SKILL_POINT_STEP;
            setStatusMessage("获得 1 个技能点！按 1-6 升级技能");
        }
    }

    /** 磁铁：1 级吸上下左右，2 级再多吸四个斜角，返回本次吸走的豆子数。 */
    private int eatMagnetDots() {
        int level = skillTree.getLevel(SkillTree.MAGNET);
        if (level <= 0) return 0;
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1},
                {-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
        int count = level >= 2 ? 8 : 4;
        int eaten = 0;
        for (int i = 0; i < count; i++) {
            int nr = pacman.getRow() + dirs[i][0];
            int nc = pacman.getCol() + dirs[i][1];
            if (!map.isWall(nr, nc) && map.eatDot(nr, nc)) {
                eaten++;
                addScore(getDotScore());
            }
        }
        return eaten;
    }

    /** 花 1 个技能点升级快捷键 1..6 对应的技能，并应用立即生效的效果。 */
    private void tryUpgradeSkill(int hotkey) {
        SkillTree.Skill skill = skillTree.getHotkeySkill(hotkey);
        if (skill == null) return;
        if (skill.level >= skill.maxLevel) {
            setStatusMessage(skill.name + " 已满级");
            repaint();
            return;
        }
        if (skill.prerequisite != null && skill.prerequisite.level <= 0) {
            setStatusMessage("需要先升级前置技能：" + skill.prerequisite.name);
            repaint();
            return;
        }
        if (skillPoints <= 0) {
            setStatusMessage("技能点不足：每获得 50 分 +1 点");
            repaint();
            return;
        }
        if (!skillTree.upgrade(hotkey)) return;
        skillPoints--;
        if (SkillTree.INVINCIBLE.equals(skill.name)) shieldCharges++;
        if (SkillTree.WALL_PASS.equals(skill.name)) wallPassCharges++;
        if (SkillTree.EXTRA_LIFE.equals(skill.name)) lives++;
        setStatusMessage("已升级：" + skill.name + " Lv." + skill.level);
        repaint();
    }

    /**
     * 检测幽灵碰撞：先消耗「无敌」护盾，再消耗一条生命；没有保护则本局结束。
     * @return 是否发生了碰撞
     */
    private boolean handleGhostContact() {
        boolean hit = false;
        for (Ghost ghost : ghosts) {
            if (ghost.row == pacman.getRow() && ghost.col == pacman.getCol()) {
                hit = true;
                break;
            }
        }
        if (!hit) return false;
        if (shieldCharges > 0) {
            shieldCharges--;
            setStatusMessage("无敌护盾挡下碰撞！剩余：" + shieldCharges);
            resetPositionsAfterHit();
            return true;
        }
        if (lives > 1) {
            lives--;
            setStatusMessage("被幽灵抓到！剩余生命：" + lives);
            resetPositionsAfterHit();
            return true;
        }
        lives = 0;
        triggerGameOver(false);
        return true;
    }

    /** 被抓后回到起点，幽灵回到初始位置，撤销栈清空；不改分数和豆子。 */
    private void resetPositionsAfterHit() {
        pacman.setPosition(1, 1);
        ghosts.get(0).row = 10; ghosts.get(0).col = 10;
        ghosts.get(1).row = 10; ghosts.get(1).col = 9;
        ghosts.get(2).row = 11; ghosts.get(2).col = 10;
        ghosts.get(3).row = 11; ghosts.get(3).col = 9;
        undoStack = new UndoStack();
        ghostMoveCounter = 0;
    }

    private void setStatusMessage(String message) {
        statusMessage = message;
        statusMessageUntil = System.currentTimeMillis() + 2600L;
    }

    public int getLives() { return lives; }
    public int getSkillPoints() { return skillPoints; }

    /** 结束本局：记录分数、停止计时器并展示结算/排行榜。 */
    private void triggerGameOver(boolean won) {
        if (gameOver) return;
        gameOver = true;
        playerWon = won;
        timer.stop();
        if (!scoreRecorded) {
            leaderboard.addScore(PLAYER_NAME, score);
            scoreRecorded = true;
        }
        repaint();
        showGameOverDialog();
    }

    public void showGameOverDialog() {
        if (bgmClip != null && bgmClip.isRunning()) {
            bgmClip.stop();
            bgmClip.close();
        }
        SwingUtilities.invokeLater(() -> {
            String title = playerWon ? "恭喜通关" : "游戏结束";
            String message = (playerWon ? "恭喜通关！所有豆子都被吃掉了。" : "游戏结束！生命耗尽，你被幽灵抓到了。")
                    + "\n本局得分：" + score
                    + "\n当前排名：第 " + leaderboard.getRank(score) + " 名"
                    + (scoreRecorded ? "（成绩已记入排行榜）" : "");
            int option = JOptionPane.showOptionDialog(this,
                    message,
                    title,
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    new Object[]{"重新开始", "退出"},
                    "重新开始");
            if (option == 0) {
                restartGame();
            } else {
                System.exit(0);
            }
        });
    }

    private void restartGame() {
        // 重新初始化游戏状态（本局分数已在 triggerGameOver 中记入排行榜）
        score = 0;
        playerWon = false;
        scoreRecorded = false;
        nextSkillPointAt = SKILL_POINT_STEP;
        lives = START_LIVES + skillTree.getLevel(SkillTree.EXTRA_LIFE);
        shieldCharges = skillTree.getLevel(SkillTree.INVINCIBLE);
        wallPassCharges = skillTree.getLevel(SkillTree.WALL_PASS);
        paused = false;
        statusMessage = "";
        statusMessageUntil = 0L;
        map = new Map();
        pacman = new Pacman(1, 1);
        pacmanView = new PacmanView(pacman);
        mapView = new MapView(map);
        ghosts.clear();
        ghostViews.clear();
        ghosts.add(new Ghost(10, 10, "images/ghost1.png"));
        ghosts.add(new Ghost(10, 9, "images/ghost2.png"));
        ghosts.add(new Ghost(11, 10, "images/ghost3.png"));
        ghosts.add(new Ghost(11, 9, "images/ghost4.png"));
        for (Ghost ghost : ghosts) {
            ghostViews.add(new GhostView(ghost));
        }
        undoStack = new UndoStack();
        ghostMoveCounter = 0;
        gameOver = false;
        timer.start();
        if (bgmClip != null && bgmClip.isRunning()) {
            bgmClip.stop();
            bgmClip.close();
        }
        playBgm(); // 重新开始时重新播放背景音乐
        repaint();
    }

    private void playBgm() {
        if (Boolean.getBoolean("pacman.noSound")) {
            return;
        }
        try {
            if (bgmClip != null && bgmClip.isRunning()) {
                bgmClip.stop();
                bgmClip.close();
            }
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(new java.io.File("sounds/bgm.wav"));
            bgmClip = AudioSystem.getClip();
            bgmClip.open(audioIn);
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY); // 循环播放
            bgmClip.start();
        } catch (Exception e) {
            System.out.println("背景音乐加载失败（游戏仍可继续运行）：" + e.getMessage());
        }
    }

    public void playEatSound() {
        // 可选：使用系统提示音作为吃豆音效。
        Toolkit.getDefaultToolkit().beep();
    }
} 
