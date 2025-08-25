


import game.*;
import javax.swing.*;
import java.awt.event.*;
import java.io.*;

public class MainSwing {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Usage: java MainSwing <level-file>");
            return;
        }
        Maze maze = LevelLoader.load(args[0]);
        GameModel model = new GameModel(maze);
        SwingRenderer panel = new SwingRenderer(model);

        JFrame frame = new JFrame("Maze Treasure (Swing)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // 关键：用 Key Bindings 实现“按键即动”（不用回车）
        setupKeyBindings(panel, model);
        panel.requestFocusInWindow();
    }

    private static void setupKeyBindings(JComponent comp, GameModel model) {
        int WHEN = JComponent.WHEN_IN_FOCUSED_WINDOW;
        InputMap im = comp.getInputMap(WHEN);
        ActionMap am = comp.getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_W, 0), "UP");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_A, 0), "LEFT");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_S, 0), "DOWN");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_D, 0), "RIGHT");

        // 方向键也支持
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "UP");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "LEFT");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "DOWN");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "RIGHT");

        am.put("UP", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                model.move(Direction.UP);
                comp.repaint();
            }
        });
        am.put("LEFT", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                model.move(Direction.LEFT);
                comp.repaint();
            }
        });
        am.put("DOWN", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                model.move(Direction.DOWN);
                comp.repaint();
            }
        });
        am.put("RIGHT", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                model.move(Direction.RIGHT);
                comp.repaint();
            }
        });
    }
}
