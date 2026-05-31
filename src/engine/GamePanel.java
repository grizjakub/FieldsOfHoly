package engine;

import entities.Entity;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GamePanel extends JPanel implements Runnable {

    public static int WIDTH  = 1280;
    public static int HEIGHT = 720;

    private static final int TILE = 25;

    // Pre-scaled floor tile — scaled ONCE at startup, drawn in ONE call via TexturePaint
    private static final BufferedImage floorTile = loadFloor();

    private static BufferedImage loadFloor() {
        String[] paths = { "floor.png", "/engine/floor.png", "/floor.png" };
        for (String path : paths) {
            try {
                InputStream is = GamePanel.class.getResourceAsStream(path);
                if (is != null) return ImageIO.read(is);
            } catch (IOException ignored) {}
        }
        return null;
    }

    private boolean running = false;
    private InputHandler inputHandler;
    private Game game;
    private TitleScreen titleScreen;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setFocusable(true);
        setBackground(Color.BLACK);

        inputHandler = new InputHandler();
        addKeyListener(inputHandler);

        Camera camera = new Camera(WIDTH, HEIGHT);
        game = new Game(inputHandler, camera);

        titleScreen = new TitleScreen(new TitleListener() {
            @Override public void onPlay() {
                game.initGame();
                game.currentState = Game.State.PLAYING;
            }
            @Override public void onExit() { System.exit(0); }
        });

        MouseAdapter ma = titleScreen.createMouseAdapter();
        addMouseListener(ma);
        addMouseMotionListener(ma);

        // Upgrade screen mouse support
        MouseAdapter upgradeMA = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                if (game.currentState == Game.State.UPGRADE)
                    game.getUpgradeScreen().updateHover(e.getPoint(), WIDTH, HEIGHT);
            }

            @Override public void mouseClicked(MouseEvent e) {
                // Ensure clicks only register when in UPGRADE state
                if (game.currentState == Game.State.UPGRADE) {
                    // Only process Left Click (Button 1) to avoid weird behavior
                    if (e.getButton() == MouseEvent.BUTTON1) {
                        int idx = game.getUpgradeScreen().getClickedIndex(e.getPoint(), WIDTH, HEIGHT);
                        if (idx >= 0) {
                            game.applyUpgrade(idx);
                        }
                    }
                }
            }
        };
        addMouseListener(upgradeMA);
        addMouseMotionListener(upgradeMA);
    }

    public void startGameThread() {
        running = true;
        new Thread(this).start();
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();
        double nsPerTick = 1_000_000_000.0 / 60.0;
        double delta = 0;

        while (running) {
            long now = System.nanoTime();
            delta += (now - lastTime) / nsPerTick;
            lastTime = now;

            while (delta >= 1) {
                game.update(1.0 / 60.0);
                delta--;
            }
            repaint();

            try { Thread.sleep(1); } catch (InterruptedException ignored) {}
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (inputHandler.escape) System.exit(0);

        // ---- MENU ----
        if (game.currentState == Game.State.MENU) {
            titleScreen.update(inputHandler);
            titleScreen.draw(g2d, WIDTH, HEIGHT);
            return;
        }

        // ---- GAME WORLD ----
        Camera cam = game.getCamera();
        g2d.translate(-cam.getX(), -cam.getY());

        drawFloor(g2d, cam);

        // Y-sorted render
        List<Entity> renderList = new ArrayList<>(game.getEntities());
        Collections.sort(renderList, (a, b) -> Double.compare(a.getY(), b.getY()));
        for (Entity e : renderList) e.render(g2d);

        g2d.translate(cam.getX(), cam.getY());

        // ---- HUD ----
        if (game.currentState == Game.State.PLAYING) {
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 20));
            g2d.drawString("Time: " + (int) game.survivalTimer + "s", 20, 30);
            g2d.drawString("Score: " + game.score, 20, 60);

            g2d.setColor(Color.RED);
            g2d.fillRect(20, HEIGHT - 60, game.getPlayer().getHp() * 2, 20);
            g2d.setColor(Color.CYAN);
            int xpWidth = (int)((game.getPlayer().getXp() / (double) game.getPlayer().getXpToNextLevel()) * 200);
            g2d.fillRect(20, HEIGHT - 30, xpWidth, 10);
        }
        else if (game.currentState == Game.State.UPGRADE) {
            game.getUpgradeScreen().draw(g2d, WIDTH, HEIGHT);
        }
        else if (game.currentState == Game.State.GAME_OVER) {
            drawCenteredText(g2d, "GAME OVER", HEIGHT / 2 - 60, 60, Color.RED);
            drawCenteredText(g2d, "Score: " + game.score + " | Time: " + (int) game.survivalTimer + "s", HEIGHT / 2 + 20, 30, Color.WHITE);
            drawCenteredText(g2d, "Press ENTER to Menu", HEIGHT / 2 + 70, 20, Color.GRAY);
        }
    }

    private void drawFloor(Graphics2D g, Camera cam) {
        int camX = (int) cam.getX();
        int camY = (int) cam.getY();

        if (floorTile != null) {
            java.awt.TexturePaint paint = new java.awt.TexturePaint(
                    floorTile, new java.awt.Rectangle(0, 0, TILE, TILE));
            g.setPaint(paint);
            g.fillRect(camX - TILE, camY - TILE, WIDTH + TILE * 2, HEIGHT + TILE * 2);
            g.setPaint(null);
        } else {
            g.setColor(new Color(30, 30, 30));
            int startX = (camX / TILE) * TILE - TILE;
            int startY = (camY / TILE) * TILE - TILE;
            for (int tx = startX; tx < camX + WIDTH + TILE; tx += TILE)
                for (int ty = startY; ty < camY + HEIGHT + TILE; ty += TILE) {
                    g.fillRect(tx, ty, TILE, TILE);
                    g.setColor(new Color(50, 50, 50));
                    g.drawRect(tx, ty, TILE, TILE);
                    g.setColor(new Color(30, 30, 30));
                }
        }
    }

    private void drawCenteredText(Graphics2D g, String text, int y, int size, Color c) {
        g.setFont(new Font("Arial", Font.BOLD, size));
        g.setColor(c);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, (WIDTH - fm.stringWidth(text)) / 2, y);
    }
}