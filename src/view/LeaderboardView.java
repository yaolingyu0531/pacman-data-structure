package view;

import java.awt.*;
import model.Leaderboard;
import model.LeaderboardEntry;

public class LeaderboardView {
    private Leaderboard leaderboard;

    public LeaderboardView(Leaderboard leaderboard) {
        this.leaderboard = leaderboard;
    }

    public void draw(Graphics g, int x, int y, int score) {
        LeaderboardEntry[] entries = leaderboard.getEntries();

        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.BOLD, 22));
        g.drawString("Leaderboard", x, y);

        g.setFont(new Font("微软雅黑", Font.PLAIN, 17));
        g.drawString("得分: " + score, x, y + 28);
        g.drawString("当前名次: 第 " + leaderboard.getRank(score) + " 名", x, y + 50);

        g.setFont(new Font("微软雅黑", Font.BOLD, 15));
        g.setColor(new Color(255, 215, 0));
        g.drawString("No.  Player      Score", x, y + 80);

        g.setColor(Color.WHITE);
        g.setFont(new Font("微软雅黑", Font.PLAIN, 15));
        int maxRows = Math.min(entries.length, 5);
        for (int i = 0; i < maxRows; i++) {
            String line = String.format("%-4d %-10s %5d", i + 1, entries[i].name, entries[i].score);
            g.drawString(line, x, y + 102 + i * 20);
        }
        if (entries.length > maxRows) {
            g.drawString("... 共 " + entries.length + " 条记录", x, y + 102 + maxRows * 20);
        }
    }
}
