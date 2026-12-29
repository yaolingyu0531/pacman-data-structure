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
        mapView.draw(g);
        pacmanView.draw(g, Map.TILE_SIZE);
        for (GhostView gv : ghostViews) {
            gv.draw(g, Map.TILE_SIZE);
        }
        leaderboardView.draw(g, Map.COLS * Map.TILE_SIZE + 30, 50, score);
        skillTreeView.draw(g, getWidth(), Map.COLS * Map.TILE_SIZE);

        // 通过链表 size() 统计剩余豆子数
        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 18));
        g.drawString("Dots left: " + map.getDotCount(), 20, Map.ROWS * Map.TILE_SIZE + 28);
        g.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        g.drawString("方向键 / WASD 移动，Z 撤销上一步", 20, Map.ROWS * Map.TILE_SIZE + 52);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameOver) return;
        // 幽灵每ghostMoveInterval帧才移动一次
        ghostMoveCounter++;
        if (ghostMoveCounter >= ghostMoveInterval) {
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
        // 检查Pacman是否被幽灵吃掉
        for (Ghost ghost : ghosts) {
            if (ghost.row == pacman.getRow() && ghost.col == pacman.getCol()) {
                triggerGameOver(false);
                break;
            }
        }
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (gameOver) return;

        int key = e.getKeyCode();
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

        if (pacman.getRow() == oldRow && pacman.getCol() == oldCol) {
            return; // 撞墙：本次按键没有产生移动，不压入撤销栈
        }

        undoStack.push(oldRow, oldCol);
        if (ateDot) {
            score += 10;
            playEatSound();
        }

        // 检查Pacman是否被幽灵吃掉
        for (Ghost ghost : ghosts) {
            if (ghost.row == pacman.getRow() && ghost.col == pacman.getCol()) {
                triggerGameOver(false);
                return;
            }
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
            String message = (playerWon ? "恭喜通关！所有豆子都被吃掉了。" : "游戏结束！你被幽灵吃掉了。")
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
        skillTree = new SkillTree();
        skillTreeView = new SkillTreeView(skillTree);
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