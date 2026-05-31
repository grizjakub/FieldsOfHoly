package entities;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

public class Enemy extends Entity {

    private static final int SPRITE_H = 130;
    private static final int SPRITE_W = 130;

    private double  speed;
    private Player  target;
    private Color   color;
    private boolean facingLeft = false;

    private static final BufferedImage sprite = loadSprite();

    private static BufferedImage loadSprite() {
        String[] paths = { "grim.png", "/entities/grim.png", "/grim.png" };
        for (String path : paths) {
            try {
                InputStream is = Enemy.class.getResourceAsStream(path);
                if (is != null) return ImageIO.read(is);
            } catch (IOException ignored) {}
        }
        return null;
    }

    public Enemy(double x, double y, Player target, double speed, int health, Color color) {
        super(x, y, 25, health);
        this.target = target;
        this.speed  = speed;
        this.color  = color;
    }

    @Override
    public void update(double dt) {
        double dx       = target.getX() - this.x;
        double dy       = target.getY() - this.y;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance > 0) {
            double moveX = (dx / distance) * speed * dt;
            x += moveX;
            y += (dy / distance) * speed * dt;

            // Determine facing direction for mirroring
            if (moveX < 0) facingLeft = true;
            if (moveX > 0) facingLeft = false;
        }
    }

    @Override
    public boolean takeDamage(int amount) {
        hp = Math.max(0, hp - amount);
        if (hp == 0) destroy();
        return true;
    }

    @Override
    public void render(Graphics2D g2d) {
        drawShadow(g2d);

        int sx = (int) x - SPRITE_W / 2;
        int sy = (int) y - SPRITE_H / 2;

        if (sprite != null) {
            // Draw normal or mirrored sprite
            if (facingLeft) {
                g2d.drawImage(sprite, sx + SPRITE_W, sy, -SPRITE_W, SPRITE_H, null);
            } else {
                g2d.drawImage(sprite, sx, sy, SPRITE_W, SPRITE_H, null);
            }
        } else {
            // Fallback rectangle
            g2d.setColor(color);
            g2d.fillRect(sx, sy, width, height);
        }
    }

    @Override
    public void drawShadow(Graphics2D g) {
        int sw = SPRITE_W / 2;
        int sh = SPRITE_H / 8;
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval((int) x - sw / 2, (int) y + SPRITE_H / 2 - sh / 2, sw, sh);
    }
}