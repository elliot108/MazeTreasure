/**
 * 在游戏结束后计算并打印分数：
公式：score = 1000 - 10*moves - 100*(3 - lives) （三条命为基准）
 */

import game.*;
import java.io.*;

public class MainConsole {
    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.out.println("Usage: java MainConsole <level-file>");
            return;
        }
        Maze maze = LevelLoader.load(args[0]);
        GameModel model = new GameModel(maze);
        Renderer renderer = new ConsoleRenderer();
        ConsoleController controller = new ConsoleController(model, renderer);
        controller.runLoop();

        // 结算分数
        GameState end = model.snapshot();
        int base = 1000 - 10 * end.moves;
        int lifePenalty = 100 * (3 - end.lives); // 以3条命为基准
        int score = Math.max(0, base - lifePenalty); // 不低于0

        System.out.println("--------------------------------");
        if (end.win)  System.out.println("Result : WIN");
        if (end.lose) System.out.println("Result : LOSE");
        System.out.println("Moves  : " + end.moves);
        System.out.println("Lives  : " + end.lives);
        System.out.println("Score  : " + score);
        System.out.println("--------------------------------");
    }
}
