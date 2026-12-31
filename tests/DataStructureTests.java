import ds.MyGraph;
import ds.MyLinkedList;
import ds.MyQueue;
import ds.MySearch;
import ds.MySort;
import ds.MyStack;
import ds.MyTree;
import ds.SkillTree;
import model.Leaderboard;
import model.LeaderboardEntry;
import model.Map;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * 数据结构单元测试（不依赖 JUnit）。
 * 运行：javac -encoding UTF-8 -d out <所有源文件 + 本文件>，然后 java -cp out DataStructureTests
 */
public class DataStructureTests {
    private static int passed = 0;

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        passed++;
    }

    private static void testLinkedList() {
        MyLinkedList list = new MyLinkedList();
        check(list.getHead() == null && list.isEmpty() && list.size() == 0, "空链表状态不正确");
        list.add("a");
        list.add("b");
        list.add("c");
        check(list.size() == 3, "链表 add 后大小不正确");
        check(list.getHead().value.equals("a"), "链表头节点不正确");
        check(list.remove("b"), "链表删除中间节点失败");
        check(list.size() == 2 && list.getHead().next.value.equals("c"), "链表删除中间节点后连接不正确");
        check(list.remove("a"), "链表删除头节点失败");
        check(list.getHead().value.equals("c"), "删除头节点后新头节点不正确");
        check(!list.remove("not-exist"), "删除不存在的元素应返回 false");
        check(list.remove("c") && list.isEmpty() && list.size() == 0, "链表删除最后一个节点失败");
        list.add(null);
        check(list.remove(null) && list.isEmpty(), "链表不能处理 null 元素");
        System.out.println("PASS LinkedList");
    }

    private static void testQueue() {
        MyQueue q = new MyQueue();
        check(q.isEmpty() && q.poll() == null, "空队列状态不正确");
        for (int i = 0; i < 10; i++) q.offer(i);
        for (int i = 0; i < 5; i++) {
            check(q.poll().equals(i), "循环队列 FIFO 出队错误");
        }
        for (int i = 10; i < 60; i++) q.offer(i);
        for (int i = 5; i < 60; i++) {
            check(q.poll().equals(i), "循环队列扩容/绕回后出队错误");
        }
        check(q.isEmpty() && q.poll() == null, "队列排空后状态不正确");
        System.out.println("PASS MyQueue");
    }

    private static void testStack() {
        MyStack s = new MyStack();
        check(s.isEmpty() && s.pop() == null, "空栈状态不正确");
        s.push(new int[]{1, 2});
        s.push(new int[]{3, 4});
        check(s.size() == 2 && !s.isEmpty(), "栈大小不正确");
        int[] top = s.pop();
        check(top[0] == 3 && top[1] == 4, "栈 LIFO 出栈错误");
        check(s.pop()[0] == 1 && s.isEmpty() && s.pop() == null, "栈排空后状态错误");
        System.out.println("PASS MyStack");
    }

    private static void testSearch() {
        int[] arr = {90, 80, 70, 60, 50, 40, 30, 20, 10, 1};
        for (int i = 0; i < arr.length; i++) {
            check(MySearch.contains(arr, arr.length, arr[i]), "二分查找未找到存在的值 " + arr[i]);
        }
        check(!MySearch.contains(arr, arr.length, 55), "二分查找误报");
        check(!MySearch.contains(arr, 0, 90), "空数组二分查找错误");
        check(MySearch.contains(arr, 5, 50) && !MySearch.contains(arr, 5, 40), "二分查找未遵守有效长度");
        check(!MySearch.contains(null, 5, 1), "null 数组查找应返回 false");
        System.out.println("PASS MySearch");
    }

    private static boolean sameArray(int[] a, int[] b) {
        return Arrays.equals(a, b);
    }

    private static int[] descendingCopy(int[] arr) {
        int[] copy = Arrays.copyOf(arr, arr.length);
        Arrays.sort(copy);
        for (int i = 0; i < copy.length / 2; i++) {
            int t = copy[i];
            copy[i] = copy[copy.length - 1 - i];
            copy[copy.length - 1 - i] = t;
        }
        return copy;
    }

    private static void testSort() {
        int[] arr = {3, 1, 4, 1, 5, 9, 2, 6, 5, 3, 5};
        int[] expected = descendingCopy(arr);
        MySort.sort(arr, arr.length);
        check(sameArray(arr, expected), "快速排序结果不正确");
        int[] partial = {1, 5, 3, 2, 4, 99};
        MySort.sort(partial, 5);
        check(sameArray(partial, new int[]{5, 4, 3, 2, 1, 99}), "排序不应修改有效范围之外的元素");
        MySort.sort(partial, 0); // 不应抛异常

        Random random = new Random(20261229);
        for (int round = 0; round < 30; round++) {
            int n = 1 + random.nextInt(200);
            int[] values = new int[n];
            for (int i = 0; i < n; i++) values[i] = random.nextInt(201) - 100;
            int[] want = descendingCopy(values);
            MySort.sort(values, n);
            check(sameArray(values, want), "随机快速排序用例 %d 不正确".replace("%d", String.valueOf(round)));
        }
        Integer[] boxed = {3, 1, 4, 1, 5};
        MySort.sort(boxed, boxed.length, Integer::compare);
        check(Arrays.equals(boxed, new Integer[]{1, 1, 3, 4, 5}), "比较器版本的插入排序结果不正确");
        System.out.println("PASS MySort");
    }

    private static void testTree() {
        MyTree tree = new MyTree();
        check(tree.isEmpty() && tree.getDepth() == 0 && tree.getNodeCount() == 0 && tree.getLeafCount() == 0, "空树状态不正确");
        String[] names = {"M", "F", "T", "D", "H", "Q", "U"};
        for (String name : names) tree.insert(new SkillTree.Skill(name, null, 1));
        check(tree.getNodeCount() == 7, "二叉树节点数不正确");
        check(tree.getDepth() == 3, "二叉树深度不正确");
        check(tree.getLeafCount() == 4, "二叉树叶子数不正确");
        StringBuilder sb = new StringBuilder();
        for (SkillTree.Skill s : tree.traverse()) sb.append(s.name);
        check(sb.toString().equals("MFDHTQU"), "二叉树先序遍历顺序不正确: " + sb);
        System.out.println("PASS MyTree");

        SkillTree skillTree = new SkillTree();
        check(skillTree.getTree().getNodeCount() == 7, "技能树节点数不正确");
        check(skillTree.getTree().getDepth() == 3, "技能树深度不正确");
        check(skillTree.getTree().getLeafCount() == 4, "技能树叶子数不正确");
        check(skillTree.getHotkeySkill(1).name.equals(SkillTree.SPEED), "技能树快捷键1不正确");
        check(skillTree.getLevel(SkillTree.SPEED) == 0 && skillTree.getLevel(SkillTree.SCORE_BONUS) == 0, "初始技能等级不正确");
        check(!skillTree.canUpgrade(skillTree.getHotkeySkill(2)), "前置技能未解锁时分数加成不应可升级");
        check(skillTree.canUpgrade(skillTree.getHotkeySkill(1)), "加速应可升级");
        check(skillTree.upgrade(1) && skillTree.getLevel(SkillTree.SPEED) == 1, "升级加速失败");
        check(skillTree.getTotalLevels() == 1, "总等级统计不正确");
        check(skillTree.canUpgrade(skillTree.getHotkeySkill(2)), "前置解锁后分数加成应可升级");
        check(!skillTree.upgrade(7), "无效快捷键不应有效");
        System.out.println("PASS SkillTree (nodes=" + skillTree.getTree().getNodeCount() + ", depth=" + skillTree.getTree().getDepth() + ", leaves=" + skillTree.getTree().getLeafCount() + ")");
    }

    private static void testGraph() {
        MyGraph g = new MyGraph(5);
        g.addEdge(0, 1);
        g.addEdge(1, 2);
        g.addEdge(2, 3);
        g.addEdge(0, 4);
        g.addEdge(4, 3);
        List<Integer> path = g.bfs(0, 3);
        check(path != null && path.size() == 3 && path.get(0) == 0 && path.get(2) == 3, "BFS 最短路径长度或端点不正确");
        check(g.bfs(0, 0).equals(Arrays.asList(0)), "BFS 起点等于终点时结果不正确");
        check(g.bfs(1, 4) != null && g.bfs(1, 4).size() == 3, "BFS 路径应尽可能短");
        MyGraph disconnected = new MyGraph(3);
        check(disconnected.bfs(0, 2) == null, "不可达节点应返回 null");
        check(g.bfs(-1, 2) == null && g.bfs(0, 9) == null, "越界节点应返回 null");
        check(g.getNeighbors(0).size() == 2, "邻接表邻居数不正确");
        System.out.println("PASS MyGraph.bfs");
    }

    private static void testLeaderboard() {
        Leaderboard lb = new Leaderboard();
        check(lb.size() == 0 && lb.getScores().length == 0, "空排行榜状态不正确");
        lb.addScore(100);
        lb.addScore(50);
        lb.addScore(75);
        lb.addScore("Alice", 75);
        check(Arrays.equals(lb.getScores(), new int[]{100, 75, 75, 50}), "排行榜降序排序不正确");
        check(lb.contains(100) && lb.contains(50) && !lb.contains(1), "排行榜二分查找不正确");
        check(lb.getEntries()[0].name.equals("You") && lb.getEntries()[0].score == 100, "排行榜条目不同步");
        check(lb.getEntries()[1].name.equals("You") && lb.getEntries()[2].name.equals("Alice"), "排行榜被排序后的名字对应错误");
        check(lb.getRank(75) == 2 && lb.getRank(101) == 1 && lb.getRank(0) == 5, "排行榜名次计算错误");
        System.out.println("PASS Leaderboard");
    }

    private static void testMap() {
        Map map = new Map();
        int initial = map.getDotCount();
        check(initial > 0, "地图应有豆子");
        check(map.eatDot(1, 1), "起点应有一个可吃的豆子");
        check(map.getDotCount() == initial - 1, "吃豆后链表统计数未减一");
        check(!map.eatDot(1, 1), "已经吃掉的位置不应重复计算");
        check(map.isWall(0, 0) && !map.isWall(1, 1), "墙判断不正确");
        List<Integer> path = map.getGraph().bfs(1 * Map.COLS + 1, 9 * Map.COLS + 9);
        check(path != null && path.size() > 1, "地图图上 BFS 应有从起点到中心的路径");
        System.out.println("PASS Map + MyGraph + MyLinkedList, initial dots=" + initial);
    }

    public static void main(String[] args) {
        testLinkedList();
        testQueue();
        testStack();
        testSearch();
        testSort();
        testTree();
        testGraph();
        testLeaderboard();
        testMap();
        System.out.println("ALL DATA STRUCTURE TESTS PASSED: " + passed + " checks");
    }
}
