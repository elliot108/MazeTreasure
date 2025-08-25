package game;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

import java.awt.geom.AffineTransform;

public class SwingRenderer extends JPanel {
    private final GameModel model;
    private int tileSize = 32;

    private static final Color COLOR_WALL     = new Color(40, 40, 40);
    private static final Color COLOR_FLOOR    = new Color(220, 220, 220);
    private static final Color COLOR_PLAYER   = new Color(66, 135, 245);
    private static final Color COLOR_TREASURE = new Color(255, 185, 0);
    private static final Color COLOR_FOG      = new Color(0, 0, 0, 140);

    // --- 动画相关 ---
    private final Timer timer;
    private int effectFrame = 0;        // 当前帧
    private final int effectMaxFrames = 15; // 动画帧数（约0.5秒@30FPS）
    private final Random rand = new Random();

    public SwingRenderer(GameModel model) {
        this.model = model;
        GameState s = model.snapshot();
        int w = s.cols * tileSize;
        int h = s.rows * tileSize + 40;
        setPreferredSize(new Dimension(w, h));
        setFocusable(true);

        // 30FPS 刷新
        timer = new Timer(1000 / 30, e -> {
            // 如果在播放效果，每帧推进；否则仅在需要时刷新
            if (model.isEffectResolving()) {
                effectFrame++;
                if (effectFrame >= effectMaxFrames) {
                    effectFrame = 0;
                    // 动画结束：通知模型扣命并回到S
                    model.resolvePendingEffect();
                }
                repaint();
            }
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        GameState s = model.snapshot();

        // 屏幕抖动（仅在特效期间）
        int shakeX = 0, shakeY = 0;
        if (model.isEffectResolving()) {
            int intensity = 2; // 抖动幅度像素
            shakeX = rand.nextInt(intensity * 2 + 1) - intensity;
            shakeY = rand.nextInt(intensity * 2 + 1) - intensity;
        }
        g.translate(shakeX, shakeY);

        // 背景
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, getWidth(), getHeight());

        // 地图
        for (int r = 0; r < s.rows; r++) {
            for (int c = 0; c < s.cols; c++) {
                int x = c * tileSize;
                int y = r * tileSize;

                char ch = s.map[r][c];
                if (ch == '#') g.setColor(COLOR_WALL);
                else g.setColor(COLOR_FLOOR);
                g.fillRect(x, y, tileSize, tileSize);

                if (s.visible[r][c] && ch == 'T') {
                    g.setColor(COLOR_TREASURE);
                    int m = tileSize / 6;
                    g.fillOval(x + m*2, y + m*2, tileSize - m*4, tileSize - m*4);
                }

                g.setColor(new Color(200, 200, 200));
                g.drawRect(x, y, tileSize, tileSize);

                if (!s.visible[r][c]) {
                    g.setColor(COLOR_FOG);
                    g.fillRect(x, y, tileSize, tileSize);
                }
            }
        }

        // 玩家（注意：如果踩到陷阱，玩家此刻仍在陷阱格上，直到动画结束才回S）
        int px = s.playerC * tileSize;
        int py = s.playerR * tileSize;
        g.setColor(COLOR_PLAYER);
        int pad = tileSize / 8;
        g.fillRoundRect(px + pad, py + pad, tileSize - 2*pad, tileSize - 2*pad, 8, 8);

        // 特效：TRAP 爆炸动画
        if (model.isEffectResolving() && model.getPendingEffect() == GameModel.EffectType.TRAP) {
            drawExplosion(g, model.getEffectR(), model.getEffectC());
        }

        // HUD
        g.setTransform(new AffineTransform()); // 取消抖动的 translate
        int hudY = s.rows * tileSize + 20;
        g.setColor(Color.DARK_GRAY);
        g.drawString("Lives: " + s.lives + "   Moves: " + s.moves + "   Vision: " + s.vision, 10, hudY);

        if (s.win)  drawBanner(g, "YOU WIN!");
        if (s.lose) drawBanner(g, "GAME OVER!");
    }

    private void drawExplosion(Graphics2D g, int r, int c) {
        int cx = c * tileSize + tileSize / 2;
        int cy = r * tileSize + tileSize / 2;

        // 爆炸半径（随帧扩大）
        float t = effectFrame / (float) Math.max(1, effectMaxFrames - 1);
        int maxRadius = tileSize * 2; // 扩散至 2 格面积
        int radius = (int) (maxRadius * t);

        // 爆闪底色
        Color flash = new Color(255, 80, 0, (int)(200 * (1.0 - t)));
        g.setColor(flash);
        g.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);

        // 外圈高亮
        g.setStroke(new BasicStroke(3f));
        g.setColor(new Color(255, 220, 0, (int)(220 * (1.0 - t))));
        g.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);

        // 碎片/火花（简单画几条放射线）
        g.setColor(new Color(255, 0, 0, (int)(180 * (1.0 - t))));
        for (int i = 0; i < 8; i++) {
            double ang = (Math.PI * 2 / 8) * i + t * 3; // 稍微旋转
            int len = (int)(tileSize * (0.5 + t * 1.2));
            int x2 = cx + (int)(Math.cos(ang) * len);
            int y2 = cy + (int)(Math.sin(ang) * len);
            g.drawLine(cx, cy, x2, y2);
        }
    }

    private void drawBanner(Graphics2D g, String text) {
        Font old = g.getFont();
        g.setFont(old.deriveFont(Font.BOLD, 28f));
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(text);
        int h = fm.getAscent();
        int cx = getWidth()/2 - w/2;
        int cy = getHeight()/2 + h/2;
        g.setColor(new Color(0,0,0,150));
        g.fillRoundRect(cx - 16, cy - h, w + 32, h + 16, 12, 12);
        g.setColor(Color.WHITE);
        g.drawString(text, cx, cy);
        g.setFont(old);
    }
}
