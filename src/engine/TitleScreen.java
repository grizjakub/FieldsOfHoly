package engine;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class TitleScreen {

    // Proportions measured from pixel scan of the 2752x1536 source image
    // ← Adjust BTN_OFFSET_X to shift Play/Settings buttons left or right
    private static final double BTN_OFFSET_X = 0.05;
    private static final double PLAY_X1 = 0.018 + BTN_OFFSET_X, PLAY_Y1 = 0.540, PLAY_X2 = 0.254 + BTN_OFFSET_X, PLAY_Y2 = 0.700;
    private static final double SETT_X1 = 0.018 + BTN_OFFSET_X, SETT_Y1 = 0.760, SETT_X2 = 0.254 + BTN_OFFSET_X, SETT_Y2 = 0.890;
    private static final double EXIT_X1 = 0.870, EXIT_Y1 = 0.730, EXIT_X2 = 0.970, EXIT_Y2 = 0.930;

    private final TitleListener listener;
    private Rectangle playRect, settRect, exitRect;
    private boolean showSettings = false;

    private static final BufferedImage bg = loadBg();

    private static BufferedImage loadBg() {
        String[] paths = { "title_clean.png", "title.png", "/engine/title_clean.png", "/engine/title.png", "/title_clean.png", "/title.png" };
        for (String path : paths) {
            try {
                InputStream is = TitleScreen.class.getResourceAsStream(path);
                if (is != null) return ImageIO.read(is);
            } catch (IOException ignored) {}
        }
        return null;
    }

    public TitleScreen(TitleListener listener) {
        this.listener = listener;
    }

    public MouseAdapter createMouseAdapter() {
        return new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { handleClick(e.getPoint()); }
        };
    }

    private void handleClick(Point p) {
        if (showSettings) { showSettings = false; return; }
        if (playRect != null && playRect.contains(p)) listener.onPlay();
        if (settRect != null && settRect.contains(p)) showSettings = true;
        if (exitRect != null && exitRect.contains(p)) listener.onExit();
    }

    public void update(InputHandler input) {
        if (showSettings && input.escape) showSettings = false;
    }

    public void draw(Graphics2D g, int W, int H) {
        playRect = rect(W, H, PLAY_X1, PLAY_Y1, PLAY_X2, PLAY_Y2);
        settRect = rect(W, H, SETT_X1, SETT_Y1, SETT_X2, SETT_Y2);
        exitRect = rect(W, H, EXIT_X1, EXIT_Y1, EXIT_X2, EXIT_Y2);

        // Draw background — no hover effects at all
        if (bg != null) {
            g.drawImage(bg, 0, 0, W, H, null);
        } else {
            drawFallback(g, W, H);
        }

        if (showSettings) drawSettings(g, W, H);
    }

    private void drawSettings(Graphics2D g, int W, int H) {
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRect(0, 0, W, H);

        int bw = W / 2, bh = H / 2;
        int bx = (W - bw) / 2, by = (H - bh) / 2;

        g.setColor(new Color(30, 20, 10, 230));
        g.fillRoundRect(bx, by, bw, bh, 20, 20);
        g.setColor(new Color(160, 120, 60));
        g.setStroke(new BasicStroke(3f));
        g.drawRoundRect(bx, by, bw, bh, 20, 20);
        g.setStroke(new BasicStroke(1f));

        g.setFont(new Font("Serif", Font.BOLD, H / 18));
        g.setColor(new Color(220, 180, 80));
        drawCentered(g, "Settings", by + H / 12, W);

        g.setFont(new Font("Serif", Font.PLAIN, H / 28));
        g.setColor(Color.WHITE);
        drawCentered(g, "More options coming soon...", by + bh / 2, W);

        g.setFont(new Font("Serif", Font.ITALIC, H / 36));
        g.setColor(new Color(180, 150, 100));
        drawCentered(g, "Press ESC or click to close", by + bh - H / 20, W);
    }

    private void drawFallback(Graphics2D g, int W, int H) {
        g.setColor(new Color(20, 10, 30));
        g.fillRect(0, 0, W, H);
        g.setFont(new Font("Serif", Font.BOLD, H / 10));
        g.setColor(new Color(200, 160, 60));
        drawCentered(g, "Fields of Holy", H / 3, W);
        g.setFont(new Font("Serif", Font.PLAIN, H / 20));
        g.setColor(Color.WHITE);
        drawCentered(g, "[ Play ]", H / 2, W);
        drawCentered(g, "[ Settings ]", H * 2 / 3, W);
    }

    private Rectangle rect(int W, int H, double x1, double y1, double x2, double y2) {
        return new Rectangle((int)(W*x1), (int)(H*y1), (int)(W*(x2-x1)), (int)(H*(y2-y1)));
    }

    private void drawCentered(Graphics2D g, String text, int y, int W) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, (W - fm.stringWidth(text)) / 2, y);
    }
}