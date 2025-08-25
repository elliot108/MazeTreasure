
/**
 * 读取 W/A/S/D/Q，驱动模型。
 */

package game;

import java.util.Scanner;

public class ConsoleController {
    private final GameModel model;
    private final Renderer renderer;
    private final Scanner in = new Scanner(System.in);

    public ConsoleController(GameModel model, Renderer renderer) {
        this.model = model;
        this.renderer = renderer;
    }

    public void runLoop() {
        while (true) {
            renderer.render(model.snapshot());
            var s = model.snapshot();
            if (s.win || s.lose) break;

            System.out.print("Move (W/A/S/D), Q=quit: ");
            String line = in.nextLine().trim().toUpperCase();
            if (line.equals("Q")) break;
            Direction d = switch (line) {
                case "W" -> Direction.UP;
                case "A" -> Direction.LEFT;
                case "S" -> Direction.DOWN;
                case "D" -> Direction.RIGHT;
                default  -> null;
            };
            if (d == null) {
                System.out.println("Invalid command.");
            } else {
                model.move(d);
            }
            System.out.println();
        }
    }
}
