package model;

import java.awt.event.KeyEvent;

public class Pacman {
    private int row, col;
    private int dirRow = 0, dirCol = 0;
    private int nextDirRow = 0, nextDirCol = 0;

    public Pacman(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public void setDirection(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                nextDirRow = 0; nextDirCol = -1; break;
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                nextDirRow = -1; nextDirCol = 0; break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                nextDirRow = 0; nextDirCol = 1; break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                nextDirRow = 1; nextDirCol = 0; break;
            default:
                break;
        }
    }

    /** @return 该键是否是有效的移动方向键（方向键或 WASD） */
    public static boolean isDirectionKey(int keyCode) {
        return keyCode == KeyEvent.VK_LEFT || keyCode == KeyEvent.VK_RIGHT ||
               keyCode == KeyEvent.VK_UP || keyCode == KeyEvent.VK_DOWN ||
               keyCode == KeyEvent.VK_A || keyCode == KeyEvent.VK_D ||
               keyCode == KeyEvent.VK_W || keyCode == KeyEvent.VK_S;
    }

    public boolean move(model.Map map) {
        int newRow = row + nextDirRow;
        int newCol = col + nextDirCol;
        if (!map.isWall(newRow, newCol)) {
            dirRow = nextDirRow;
            dirCol = nextDirCol;
        }
        newRow = row + dirRow;
        newCol = col + dirCol;
        if (newRow == row && newCol == col) {
            return false;
        }
        if (!map.isWall(newRow, newCol)) {
            row = newRow;
            col = newCol;
            return map.eatDot(row, col);
        }
        return false;
    }

    /**
     * 穿墙技能专用：朝 nextDir 方向跨进一格墙内，忽略普通 move 的墙检查。
     * 只有目标在界内且是墙时才成功；步进后 dir 也会更新。
     * @return 若真的移动了返回 true
     */
    public boolean forceMove(model.Map map) {
        if (map == null) return false;
        int nr = row + nextDirRow;
        int nc = col + nextDirCol;
        if (nr == row && nc == col) return false;
        if (nr < 0 || nr >= map.getRows() || nc < 0 || nc >= map.getCols()) return false;
        if (!map.isWall(nr, nc)) return false;
        row = nr;
        col = nc;
        dirRow = nextDirRow;
        dirCol = nextDirCol;
        return true;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public void setPosition(int row, int col) { this.row = row; this.col = col; }
    public int[] getFront(int n, model.Map map) {
        int r = row, c = col;
        for (int i = 0; i < n; i++) {
            int nr = r + dirRow;
            int nc = c + dirCol;
            if (map.isWall(nr, nc)) break;
            r = nr;
            c = nc;
        }
        return new int[]{r, c};
    }
}
