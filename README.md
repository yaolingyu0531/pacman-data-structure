# 数据结构吃豆人（Java Swing）

> 26-27-1 数据结构课程设计大作业 · 作业二「数据结构吃豆人」
>
> 基于课程提供的 Java 吃豆人框架，补全全部数据结构实现，并完善游戏流程、排行榜与可升级技能树。
>
> [操作手册（Word）](doc/操作手册.docx) ｜ [操作手册 Markdown](doc/操作手册.md)
>
> 答辩材料：[答辩 PPT（简洁版）](doc/答辩PPT-简洁版.pptx) ｜ [3 分钟演讲稿](doc/答辩演讲稿-3分钟.docx) ｜ [PPT PDF](doc/答辩PPT-简洁版.pdf) ｜ [演讲稿 PDF](doc/答辩演讲稿-3分钟.pdf)
>
> GitHub 仓库：https://github.com/yaolingyu0531/pacman-data-structure （代码在 `master` 分支）｜ [课程设计报告](doc/数据结构课程设计报告.docx) ｜ [报告 PDF](doc/数据结构课程设计报告.pdf)

![Pac-Man 游戏运行画面](doc/screenshots/game-screen.png)

## 功能概览

- 22 × 20 网格地图，初始有 **211 颗豆子**；基础每颗豆子 10 分
- Pac-Man 支持方向键 / WASD 移动，每按一次走一格
- 初始 **3 条生命**；被幽灵抓到扣 1 条生命并回到起点，生命耗尽才结束
- 4 只幽灵各有不同的追踪目标，全部使用 **图 + BFS 最短路** 自动追击 Pac-Man
- 豆子用**单链表**管理，支持插入、删除、遍历和数量统计，底部实时显示 `Dots left`
- 按 **Z** 可撤销上一步移动（基于**栈**）；**P** 暂停/继续
- 右上角 **Leaderboard** 用**顺序表 + 排序 + 二分查找**展示玩家排名
- 右侧 **Skill Tree** 是 **7 节点满二叉树**（节点 7 / 深度 3 / 叶子 4）：每 50 分获得 1 技能点，按 **1–6** 升级，等级立即生效
- 吃完所有豆子通关；生命耗尽则游戏结束。两种结局都会记录本局成绩并显示名次
- 游戏结束后可重新开始，排行榜、技能树等级与剩余技能点会保留
- 项目只依赖 JDK，测试是纯 Java 编写的普通 main 程序，无需 JUnit
- 可选背景音乐（`sounds/bgm.wav`）

## 数据结构对应关系

| 题目要求 | 本仓库实现 | 关键操作 / 算法 |
| --- | --- | --- |
| 豆子的管理 | `src/model/Map.java`、`src/ds/MyLinkedList.java` | 单链表初始化、尾插、按值删除、遍历、`size()` 统计 |
| 幽灵自动追踪（循环队列） | `src/ds/MyQueue.java`、`src/model/Ghost.java` | 动态循环数组队列：`offer` / `poll` / `isEmpty`，取模回绕、自动扩容 |
| 幽灵自动追踪（图） | `src/ds/MyGraph.java`、`src/model/Map.java` | 邻接表存地图；BFS 使用 `visited` + `parent` 数组记录最短路并回溯 |
| 排行榜（顺序表） | `src/model/Leaderboard.java`、`src/model/LeaderboardEntry.java` | 顺序表保存 name + score，分数降序排序，分数查找 |
| 排序算法 | `src/ds/MySort.java` | 整数数组原地快速排序（降序）；对象记录使用稳定的比较器插入排序 |
| 查找 | `src/ds/MySearch.java` | 降序有序数组上的二分查找，`O(log n)` |
| 技能树（二叉树） | `src/ds/MyTree.java`、`src/ds/SkillTree.java` | 7 节点满二叉树；先序遍历、节点数 / 深度 / 叶子数递归统计；快捷键升级、前置条件、技能点 |
| 撤销（栈） | `src/ds/MyStack.java`、`src/model/UndoStack.java` | 链式栈 push / pop / isEmpty；保存上一步坐标 |

### 结构设计说明

- **单链表（豆子）**：`MyLinkedList` 维护 `head`、`tail`、`size`。尾插 `O(1)`，按值查找/删除 `O(n)`，删除头尾节点时会同步更新指针；`Map.getDotCount()` 直接返回链表节点数，避免额外计数不一致。
- **循环队列（BFS）**：`MyQueue` 使用 `Object[]` 环形数组，`front` 指队首，`rear` 指下一个入队位置。队满时按原顺序展开到新数组，然后继续取模循环；出队后清空槽位便于 GC。
- **图（地图）**：`Map.buildGraph()` 把每个非墙格子看成顶点（编号 `row * COLS + col`），只向右、向下添加无向边避免重复。`MyGraph.bfs()` 用循环队列按层扩展，`visited` 防止环，`parent` 回溯得到最短路径节点编号列表；`Ghost.moveBFS()` 取路径中的第 2 个节点作为下一格。
- **排序与查找（排行榜）**：`Leaderboard` 是顺序表（可扩容数组）；每次插入 `LeaderboardEntry` 后调用 `MySort.sort(entries, size, comparator)` 按分数降序稳定排序；`contains(score)` 会取出当前分数数组交给 `MySearch.contains` 做二分查找。名次定义为「严格高于该分数的记录数 + 1」。
- **二叉树（技能树）**：`MyTree.insert()` 仍实现按 `Skill.compareTo` 的二叉搜索树（通用测试用它验证遍历和统计）。`SkillTree` 则把 7 个技能组织成一棵**满二叉树**：根「技能树根」，左分支「加速」→「分数加成 / 磁铁」，右分支「无敌」→「穿墙 / 额外生命」。`getNodeCount()` / `getDepth()` / `getLeafCount()` 得到 7 / 3 / 4。
- **栈（撤销）**：`MyStack` 是带链式节点的栈，节点保存 `int[]`。只有真正发生移动时才把旧坐标压栈；按 Z 弹出并恢复。撞墙不会错误吃豆，也不会写入撤销栈。

### 技能树与技能系统

- 每 50 分获得 1 个**技能点**（分数含「分数加成」），按 **1–6** 消耗 1 点升级对应技能。技能有前置条件，前一个节点没解锁时数字键会提示「需要先升级前置技能」。
- 技能树初始等级都为 0（根节点为 1）；「重新开始」会保留技能树等级和剩余技能点，但会把地图/生命/分数等本局状态重置。
- 升级结果会立即显示在右侧「技能点 / 已解锁 / 总等级」以及节点边框上：黄色边框表示当前点数足够、前置满足，可升级；青色表示已解锁。

| 快捷键 | 技能 | 最高等级 | 前置 | 实际效果 |
| --- | --- | --- | --- | --- |
| 1 | 加速 | 3 | 无 | 每级让幽灵的行动间隔 +1 帧（基础 3 帧） |
| 2 | 分数加成 | 2 | 1 级「加速」 | 每颗豆得分 +5 分/级（基础 10 → 15 → 20） |
| 3 | 磁铁 | 2 | 1 级「加速」 | 1 级自动吃掉上下左右相邻的豆子；2 级再加四个斜角 |
| 4 | 无敌 | 2 | 无 | 每级 +1 次护盾；被幽灵撞到时先消耗护盾并回到起点，不扣生命 |
| 5 | 穿墙 | 1 | 1 级「无敌」 | 每局一次：撞墙时自动进入墙内一格（消耗后消失） |
| 6 | 额外生命 | 1 | 1 级「无敌」 | 本局生命 +1（重新开始后为 3 + 该技能等级） |

## 游戏规则与操作

| 按键 | 作用 |
| --- | --- |
| ↑ ↓ ← → 或 W A S D | 移动一格（Pac-Man 不会穿墙） |
| Z | 撤销上一步移动（恢复上一个位置） |
| P | 暂停 / 继续游戏（暂停时方向键无效） |
| 1–6 | 升级技能树对应技能（消耗 1 技能点，需满足前置） |

- 每吃一颗豆子：基础 +10 分；若「分数加成」等级为 L，则每颗 +10+5L 分（磁铁吸到的相邻豆子同样计分、从链表和地图中删除）。
- 幽灵基础每 3 个计时帧（约 300 ms）移动一次；「加速」等级为 L 时每 3+L 帧移动一次。四只幽灵的 BFS 目标分别是：
  - 幽灵 1：直接追 Pac-Man
  - 幽灵 2：追 Pac-Man 前方最多 4 格
  - 幽灵 3：追 Pac-Man 与红色幽灵的中点
  - 幽灵 4：距离远时追 Pac-Man，靠近时前往左下角
- 若目标格是墙或不可达，则回退到直接追 Pac-Man 所在格，避免幽灵卡住。
- 被幽灵抓到时：有「无敌」护盾先消耗 1 次护盾，否则生命 -1 并回到起点（幽灵、撤销栈、豆子、分数保持/按规则重置）；生命为 0 才结束。豆子数为 0 则判定通关。结算对话框会显示得分和排行榜名次，同时成绩自动写入排行榜。
- 默认排行榜有三条示例记录：Bob 200、Carol 150、Alice 120；点击「重新开始」后排行榜、技能树等级和剩余技能点保留。

## 运行

### 环境

- JDK 17 及以上（本项目用 OpenJDK 21.0.13 编译与测试）
- 无第三方依赖，只需要标准库
- 请在仓库根目录运行（图片、声音路径是相对路径）

### Windows：一键脚本

```bat
scripts\build.cmd
scripts\run.cmd
```

也可以用 PowerShell 手动编译：

```powershell
$files = Get-ChildItem -Recurse -Filter *.java src
javac -encoding UTF-8 -d out $files.FullName
java -cp out app.Game
```

> 若 `javac` 不在 PATH，可先安装 JDK，或把 `JAVA_HOME` 设置为 JDK 安装目录。

### Linux / macOS

```bash
bash scripts/build.sh
bash scripts/run.sh
```

### 静音运行

```bash
java -Dpacman.noSound=true -cp out app.Game
```

## 测试

当前测试结果：

- `DataStructureTests`：**157 checks** 全部通过（覆盖 7 个数据结构类、技能树 7/3/4、前置条件与升级、排行榜、地图 + 图 + 链表联合逻辑）
- `GameSmokeTest`：**23 checks** 全部通过（GamePanel 撞墙、移动吃豆、撤销、WASD、非法键、初始排行榜、技能点升级、分数加成、生命/护盾与暂停）
- `UiRenderTest`：无窗口渲染 `GamePanel` 并生成截图，验证 UI 可绘制
- `javac -Xlint:all` 编译无警告

Windows 下一键运行：

```bat
scripts\test.cmd
```

手动运行：

```bash
# 编译全部源代码 + 测试
find src tests -name '*.java' > tests-sources.txt
javac -encoding UTF-8 -d out @tests-sources.txt

java -Dfile.encoding=UTF-8 -cp out DataStructureTests
java -Djava.awt.headless=true -Dpacman.noSound=true -cp out GameSmokeTest
# 可选：生成一张无窗口渲染的截图
java -Djava.awt.headless=true -Dpacman.noSound=true -cp out UiRenderTest doc/screenshots/game-screen.png
```

## 答辩材料

当前推荐（约 3 分钟）：

- [答辩 PPT（简洁版）](doc/答辩PPT-简洁版.pptx)：7 页 16:9，一页一个重点，备注栏自带逐页讲稿
- [3 分钟答辩演讲稿](doc/答辩演讲稿-3分钟.docx)：时间分配、逐字稿、1 分钟极速版与上台前检查
- PDF 预览：[答辩 PPT](doc/答辩PPT-简洁版.pdf)、[答辩演讲稿](doc/答辩演讲稿-3分钟.pdf)
- 文字速览：[答辩演讲稿 Markdown](doc/答辩演讲稿-3分钟.md)

更早的 5 分 30 秒长版仍保留在 `doc/`，作为历史参考：[答辩视频模板（Word）](doc/答辩视频模板.docx)、[答辩视频 PPT 模板](doc/答辩视频PPT模板.pptx)。

## 目录结构

```text
.
├── start-game.cmd    # 自动查找 ../_tools 的便携 JDK、编译并启动（本机可用）
├── src/
│   ├── app/          # Game.java：程序入口，创建窗口
│   ├── controller/   # 课程框架自带的 GameController（主程序使用 GamePanel 的游戏循环）
│   ├── ds/           # 数据结构：链表、队列、栈、图、树、排序、查找、技能树
│   ├── model/        # 地图、豆子、Pacman、Ghost、排行榜、撤销栈
│   └── view/         # Swing 界面：地图、角色、排行榜、技能树
├── tests/            # DataStructureTests / GameSmokeTest / UiRenderTest
├── doc/              # 课程设计报告 + 答辩 PPT / 演讲稿 + 操作手册 + 运行截图
├── images/           # Pac-Man、幽灵与技能图标
├── sounds/           # 背景音乐
├── scripts/          # Windows、Linux / macOS 的编译 / 运行 / 测试脚本
├── .gitignore
└── README.md
```

## 课程原始框架

Java 项目骨架及图片 / 音乐素材来自课程提供的：
`cjpwanglei11/students-java-pacman-data-structure`（Gitee）。
本仓库在框架上完成了 `ds/` 目录的全部 TODO，并额外完善了游戏结束、计分、排行榜、生命/暂停、自适应界面，以及可升级的 7 节点满二叉树技能系统。
