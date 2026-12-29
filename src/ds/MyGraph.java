package ds;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MyGraph {
    /**
     * 邻接表，adj[u]存储节点u的所有邻居节点编号
     */
    private List<Integer>[] adj;

    /**
     * 构造一个有n个节点的图
     * @param n 节点总数
     */
    public MyGraph(int n) {
        @SuppressWarnings({"unchecked", "rawtypes"})
        List<Integer>[] graph = new List[n];
        adj = graph;
        for (int i = 0; i < n; i++) adj[i] = new ArrayList<>();
    }

    /**
     * 添加一条无向边
     * @param u 节点u编号
     * @param v 节点v编号
     */
    public void addEdge(int u, int v) {
        if (u < 0 || u >= adj.length || v < 0 || v >= adj.length) {
            return;
        }
        if (!adj[u].contains(v)) {
            adj[u].add(v);
        }
        if (!adj[v].contains(u)) {
            adj[v].add(u);
        }
    }

    /**
     * 获取节点u的所有邻居节点编号
     * @param u 节点编号
     * @return 邻居节点编号列表
     */
    public List<Integer> getNeighbors(int u) {
        return adj[u];
    }

    /**
     * 广度优先搜索，返回从startId到targetId的最短路径
     * 使用循环队列保存待扩展的节点，用 visited 避免重复访问，
     * 用 parent 记录每个节点的前驱以回溯路径。
     * @param startId 起点编号
     * @param targetId 终点编号
     * @return 最短路径上的节点编号列表，若不可达返回null
     */
    public List<Integer> bfs(int startId, int targetId) {
        if (startId < 0 || startId >= adj.length ||
            targetId < 0 || targetId >= adj.length) {
            return null;
        }
        if (startId == targetId) {
            List<Integer> single = new ArrayList<>();
            single.add(startId);
            return single;
        }

        boolean[] visited = new boolean[adj.length];
        int[] parent = new int[adj.length];
        Arrays.fill(parent, -1);

        MyQueue queue = new MyQueue();
        queue.offer(startId);
        visited[startId] = true;

        while (!queue.isEmpty()) {
            int u = (Integer) queue.poll();
            for (int v : adj[u]) {
                if (!visited[v]) {
                    visited[v] = true;
                    parent[v] = u;
                    queue.offer(v);
                }
            }
        }

        if (!visited[targetId]) {
            return null;
        }

        java.util.LinkedList<Integer> reversed = new java.util.LinkedList<>();
        for (int cur = targetId; cur != -1; cur = parent[cur]) {
            reversed.addFirst(cur);
            if (cur == startId) {
                break;
            }
        }
        return new ArrayList<>(reversed);
    }
}
