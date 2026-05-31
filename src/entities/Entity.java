package entities;

import java.awt.*;

/**
 * Base class for everything in the game world.
 *
 * width / height are derived from radius — Projectile uses them directly in render().
 * takeDamage() returns boolean so Game can trigger camera shake only on real hits.
 */
public abstract class Entity {

    protected double x, y;
    protected int radius;
    protected int width, height;   // = radius * 2, used by subclasses in render()
    protected int hp, maxHp;
    protected boolean alive = true;

    public Entity(double x, double y, int radius, int hp) {
        this.x      = x;
        this.y      = y;
        this.radius = radius;
        this.width  = radius * 2;
        this.height = radius * 2;
        this.hp     = hp;
        this.maxHp  = hp;
    }

    public abstract void update(double dt);
    public abstract void render(Graphics2D g2d);

    /** Override in subclasses that want a shadow (Player, Enemy). */
    public void drawShadow(Graphics2D g) {
        int sw = width + 8, sh = radius;
        g.setColor(new Color(0, 0, 0, 70));
        g.fillOval((int) x - sw / 2, (int) y + radius / 2, sw, sh);
    }

    /**
     * Returns true if damage landed (not blocked).
     * Base always hits — Player overrides to check i-frames.
     */
    public boolean takeDamage(int amount) {
        hp = Math.max(0, hp - amount);
        if (hp == 0) alive = false;
        return true;
    }

    /** Mark for removal — used by Projectile on collision, XPOrb on pickup. */
    public void destroy() { alive = false; }

    public Rectangle getBounds() {
        return new Rectangle((int) x - radius, (int) y - radius, width, height);
    }

    public double distanceTo(Entity other) {
        double dx = x - other.x, dy = y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public boolean isAlive()  { return alive; }
    public double  getX()     { return x; }
    public double  getY()     { return y; }
    public int     getHp()    { return hp; }
    public int     getMaxHp() { return maxHp; }
}