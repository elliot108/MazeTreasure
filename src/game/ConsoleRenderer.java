/**
 * 把地图按雾规则打印；玩家 P，未知 ?，宝藏仅在可见范围显示，陷阱永远不显示（MVP）。
 */

package game;

public class ConsoleRenderer implements Renderer {

    // 美化用的字符
    private static final char WALL      = '█';  // 墙
    private static final char FLOOR     = '·';  // 地面
    private static final char PLAYER    = 'P';  // 玩家
    private static final char TREASURE  = '★';  // 宝藏（可见时）
    private static final char UNKNOWN   = '？'; // 未探索（也可用 '?'）

    @Override
    public void render(GameState s) {
        for (int r = 0; r < s.rows; r++) {
            StringBuilder line = new StringBuilder();
            for (int c = 0; c < s.cols; c++) {

                if (!s.visible[r][c]) {
                    line.append(UNKNOWN);
                    continue;
                }

                if (r == s.playerR && c == s.playerC) {
                    line.append(PLAYER);
                    continue;
                }

                char ch = s.map[r][c];
                switch (ch) {
                    case '#':
                        line.append(WALL);
                        break;
                    case '.':
                        line.append(FLOOR);
                        break;
                    case 'S':
                        // 起点当作地面显示
                        line.append(FLOOR);
                        break;
                    case 'T':
                        // 宝藏在可见范围内显示
                        line.append(TREASURE);
                        break;
                    case 'X':
                        // MVP：陷阱保持隐藏（显示为地面）
                        line.append(FLOOR);
                        break;
                    default:
                        line.append(ch);
                }
            }
            System.out.println(line);
        }
        // HUD
        System.out.println("Lives: " + s.lives + "  Moves: " + s.moves + "  Vision: " + s.vision);
        if (s.win)  System.out.println("YOU WIN!");
        if (s.lose) System.out.println("GAME OVER!");
    }
}
