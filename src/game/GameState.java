/**
 * 渲染用只读快照
 */

package game;

public final class GameState {
    public final char[][] map;       // 原始地图（只读使用）
    public final boolean[][] visible;// 可见性
    public final int rows, cols;
    public final int playerR, playerC;
    public final int lives, moves;
    public final boolean win, lose;
    public final int vision;

    public GameState(char[][] map, boolean[][] visible,
                     int rows, int cols,
                     int playerR, int playerC,
                     int lives, int moves, boolean win, boolean lose, int vision) {
        this.map = map;
        this.visible = visible;
        this.rows = rows;
        this.cols = cols;
        this.playerR = playerR;
        this.playerC = playerC;
        this.lives = lives;
        this.moves = moves;
        this.win = win;
        this.lose = lose;
        this.vision = vision;
    }
}
