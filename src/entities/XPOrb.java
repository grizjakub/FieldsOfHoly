package entities;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

public class XPOrb extends Entity {

    // Velikost orbu na obrazovce (můžeš si libovolně zvětšit/zmenšit)
    private static final int SPRITE_SIZE = 24;

    private int xpValue;

    private static final BufferedImage sprite = loadSprite();

    private static BufferedImage loadSprite() {
        String[] paths = { "orb.png", "/entities/orb.png", "/orb.png" };
        for (String path : paths) {
            try {
                InputStream is = XPOrb.class.getResourceAsStream(path);
                if (is != null) return ImageIO.read(is);
            } catch (IOException ignored) {}
        }
        return null;
    }

    public XPOrb(double x, double y, int xpValue) {
        // Poloměr kolize je 10, HP nepotřebujeme, takže dáváme 1
        super(x, y, 10, 1);
        this.xpValue = xpValue;
    }

    public int getXpValue() {
        return xpValue;
    }

    @Override
    public void update(double dt) {
        // Zde budeme později programovat přitahování k hráči!
        // Zatím tu orb jen leží.
    }

    @Override
    public void render(Graphics2D g2d) {
        drawShadow(g2d);

        int sx = (int) x - SPRITE_SIZE / 2;
        int sy = (int) y - SPRITE_SIZE / 2;

        if (sprite != null) {
            // Vykreslení tvého nového pixel artu
            g2d.drawImage(sprite, sx, sy, SPRITE_SIZE, SPRITE_SIZE, null);
        } else {
            // Záložní tyrkysový čtvereček, kdyby se obrázek nenačetl
            g2d.setColor(Color.CYAN);
            g2d.fillRect(sx, sy, width, height);
        }
    }

    @Override
    public void drawShadow(Graphics2D g) {
        // Malinký stín pod orbem, ať nevypadá, že levituje moc vysoko
        int sw = SPRITE_SIZE / 2;
        int sh = 6;
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval((int) x - sw / 2, (int) y + SPRITE_SIZE / 2 - sh / 2, sw, sh);
    }
}