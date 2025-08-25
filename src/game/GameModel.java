/**
 * 核心规则：移动、陷阱、宝藏、雾更新、胜负。
 */

package game;

public class GameModel {
    public enum EffectType { NONE, TRAP }

    private final Maze maze;
    private final Player player;
    private final boolean[][] visible; // 探索记忆（雾）
    private int lives = 3;
    private int moves = 0;
    private boolean win = false, lose = false;

    // --- 新增：特效相关状态 ---
    private EffectType pendingEffect = EffectType.NONE;
    private int effectR = -1, effectC = -1;  // 特效中心（陷阱位置）
    private boolean effectResolving = false; // 渲染器正在播放动画

    public GameModel(Maze maze) {
        this.maze = maze;
        this.player = new Player(maze.startR, maze.startC);
        this.visible = new boolean[maze.rows][maze.cols];
        updateVisibility();
    }

    public void move(Direction d) {
        if (win || lose) return;
        if (pendingEffect != EffectType.NONE) return; // 动画期间禁止移动

        int dr = 0, dc = 0;
        switch (d) {
            case UP -> dr = -1;
            case DOWN -> dr = 1;
            case LEFT -> dc = -1;
            case RIGHT -> dc = 1;
        }
        int nr = player.row + dr;
        int nc = player.col + dc;

        if (!maze.inBounds(nr, nc)) return;      // 越界
        if (maze.tileAt(nr, nc) == '#') return;  // 撞墙

        // 合法移动
        player.row = nr;
        player.col = nc;
        moves++;

        char tile = maze.tileAt(nr, nc);
        if (tile == 'T') {
            win = true;
        } else if (tile == 'X') {
            // 触发陷阱：标记待播放的爆炸特效，暂不扣命/回S
            pendingEffect = EffectType.TRAP;
            effectR = nr;
            effectC = nc;
            effectResolving = true;
        }

        updateVisibility();
    }

    private void updateVisibility() {
        int V = maze.vision;
        for (int r = 0; r < maze.rows; r++) {
            for (int c = 0; c < maze.cols; c++) {
                int dist = Math.abs(r - player.row) + Math.abs(c - player.col);
                if (dist <= V) visible[r][c] = true;
            }
        }
        if (lose) {
            for (int r = 0; r < maze.rows; r++)
                for (int c = 0; c < maze.cols; c++)
                    visible[r][c] = true;
        }
    }

    public void resolvePendingEffect() {
        // 被渲染器在动画结束时调用
        if (pendingEffect == EffectType.TRAP && effectResolving) {
            lives--;
            // 回到 S
            player.row = maze.startR;
            player.col = maze.startC;
            if (lives <= 0) {
                lose = true;
            }
            // 清理状态
            pendingEffect = EffectType.NONE;
            effectResolving = false;
            effectR = effectC = -1;
            updateVisibility();
        }
    }

    public GameState snapshot() {
        return new GameState(
            maze.grid, visible, maze.rows, maze.cols,
            player.row, player.col, lives, moves, win, lose, maze.vision
        );
    }

    // --- 提供给渲染器/控制器的只读访问器 ---
    public EffectType getPendingEffect() { return pendingEffect; }
    public boolean isEffectResolving() { return effectResolving; }
    public int getEffectR() { return effectR; }
    public int getEffectC() { return effectC; }
}
