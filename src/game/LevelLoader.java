package game;

import java.io.*;
import java.util.*;

public class LevelLoader {
    public static Maze load(String filename) throws IOException {
        Scanner sc = new Scanner(new File(filename));
        int rows = sc.nextInt();
        int cols = sc.nextInt();
        int vision = sc.nextInt(); // 读取视野
        sc.nextLine();

        char[][] grid = new char[rows][cols];
        int startR = -1, startC = -1;

        for (int r = 0; r < rows; r++) {
            String line = sc.nextLine();
            if (line.length() != cols) {
                sc.close();
                throw new IOException("Invalid map width at row " + r);
            }
            for (int c = 0; c < cols; c++) {
                char ch = line.charAt(c);
                if ("# .STX".indexOf(ch) == -1) {
                    sc.close();
                    throw new IOException("Invalid char '" + ch + "' at (" + r + "," + c + ")");
                }
                grid[r][c] = ch;
                if (ch == 'S') { startR = r; startC = c; }
            }
        }
        sc.close();
        if (startR < 0) throw new IOException("Start 'S' not found");
        return new Maze(grid, rows, cols, startR, startC, vision);
    }
}
