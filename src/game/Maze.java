package game;

public class Maze {
    public char[][] grid;
    public int rows, cols;
    public int startR, startC;
    public int vision; // 视野半径（来自关卡文件）

    public Maze(char[][] g, int r, int c, int sr, int sc, int vision) {
        this.grid = g;
        this.rows = r;
        this.cols = c;
        this.startR = sr;
        this.startC = sc;
        this.vision = vision;
    }

    public boolean inBounds(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    public char tileAt(int r, int c) {
        return grid[r][c];
    }
}
