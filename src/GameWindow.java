import engine.GamePanel;

import javax.swing.*;
import java.awt.*;

public class GameWindow extends JFrame {

    public GameWindow() {
        // 1. Get actual screen resolution BEFORE creating GamePanel
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        GamePanel.WIDTH  = screen.width;
        GamePanel.HEIGHT = screen.height;

        // 2. Create panel (uses the updated WIDTH/HEIGHT)
        GamePanel gamePanel = new GamePanel();

        // 3. Fullscreen borderless window
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);                          // Remove title bar & borders
        setExtendedState(JFrame.MAXIMIZED_BOTH);       // Fill entire screen

        add(gamePanel);
        pack();
        setVisible(true);

        gamePanel.requestFocusInWindow();
        gamePanel.startGameThread();
    }
}