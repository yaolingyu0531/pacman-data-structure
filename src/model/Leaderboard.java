package model;

import ds.MySort;
import ds.MySearch;

import java.util.Arrays;

/**
 * 排行榜：使用顺序表（数组）保存玩家记录。
 * 每次插入新记录后调用 MySort 按分数从高到低排序；查找分数时使用 MySearch 二分查找。
 */
public class Leaderboard {
    private LeaderboardEntry[] entries = new LeaderboardEntry[100];
    private int size = 0;

    /** 添加默认玩家 You 的一条分数记录 */
    public void addScore(int score) {
        addScore("You", score);
    }

    /**
     * 添加一条带玩家名称的分数记录，并按分数降序（降序）排序。
     */
    public void addScore(String name, int score) {
        if (size >= entries.length) {
            entries = Arrays.copyOf(entries, entries.length * 2);
        }
        String playerName = (name == null || name.trim().isEmpty()) ? "You" : name.trim();
        entries[size++] = new LeaderboardEntry(playerName, score);
        MySort.sort(entries, size, (a, b) -> Integer.compare(b.score, a.score));
    }

    /** @return 按分数降序排列的分数数组 */
    public int[] getScores() {
        int[] result = new int[size];
        for (int i = 0; i < size; i++) {
            result[i] = entries[i].score;
        }
        return result;
    }

    /** @return 按分数降序排列的玩家名称数组 */
    public String[] getNames() {
        String[] result = new String[size];
        for (int i = 0; i < size; i++) {
            result[i] = entries[i].name;
        }
        return result;
    }

    /** @return 当前排行榜中的所有记录（按分数降序） */
    public LeaderboardEntry[] getEntries() {
        return Arrays.copyOf(entries, size);
    }

    /** 使用二分查找判断排行榜中是否含有该分数 */
    public boolean contains(int score) {
        int[] scores = getScores();
        return MySearch.contains(scores, scores.length, score);
    }

    /**
     * 根据分数计算名次：分数高于该分数的记录数量加一。
     */
    public int getRank(int score) {
        int higher = 0;
        for (int i = 0; i < size; i++) {
            if (entries[i].score > score) {
                higher++;
            }
        }
        return higher + 1;
    }

    /** @return 排行榜记录数 */
    public int size() {
        return size;
    }
}
