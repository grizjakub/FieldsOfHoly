package entities;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;
import engine.Game;

public class Projectile extends Entity {
    private double vx, vy;
    private int damage;
    private double angle = 0;
    private Game game;
    // Seznam nepřátel, které už shuriken seknul, aby jim nedával damage každý frame
    private List<Enemy> hitEnemies = new ArrayList<>();

    public Projectile(Game game, double x, double y, double targetX, double targetY, double speed, int damage) {
        super(x, y, 25, 1); // Obří hitbox (poloměr 25)
        this.game = game;
        this.damage = damage;

        // Výpočet směru letu k nepříteli
        double dx = targetX - x;
        double dy = targetY - y;
        double length = Math.sqrt(dx * dx + dy * dy);
        if (length == 0) {
            vx = speed; vy = 0;
        } else {
            vx = (dx / length) * speed;
            vy = (dy / length) * speed;
        }
    }

    @Override
    public void update(double dt) {
        // Pohyb
        x += vx * dt * 60;
        y += vy * dt * 60;

        // Rychlá rotace
        angle += 0.3 * dt * 60;

        // Detekce kolizí (prolétává skrz!)
        for (Entity e : new ArrayList<>(game.getEntities())) {
            if (e instanceof Enemy && !hitEnemies.contains(e)) {
                double dist = Math.hypot(e.getX() - x, e.getY() - y);
                if (dist < radius + e.radius) {
                    ((Enemy) e).takeDamage(damage);
                    hitEnemies.add((Enemy) e); // Zaznamenáme si, že tohoto už jsme fikli
                }
            }
        }

        // Zničení projektilu, pokud odletí moc daleko (aby nezahltil paměť)
        Player p = game.getPlayer();
        if (Math.hypot(p.getX() - x, p.getY() - y) > 2000) {
            this.hp = 0;
        }
    }

    @Override
    public void render(Graphics2D g2d) {
        // Uložení staré pozice vykreslování
        AffineTransform old = g2d.getTransform();

        // Přesuneme se na pozici projektilu a otočíme plátno
        g2d.translate(x, y);
        g2d.rotate(angle);

        // Vykreslení obřího ocelového shurikenu
        g2d.setColor(new Color(200, 200, 200));
        g2d.fillRect(-20, -6, 40, 12);
        g2d.fillRect(-6, -20, 12, 40);
        g2d.setColor(new Color(100, 100, 100));
        g2d.drawRect(-20, -6, 40, 12);
        g2d.drawRect(-6, -20, 12, 40);

        // Návrat plátna do normálu
        g2d.setTransform(old);
    }
}