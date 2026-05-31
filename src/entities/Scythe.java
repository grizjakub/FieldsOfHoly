package entities;

import engine.Game;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

public class Scythe extends Weapon {

    // Výrazně zvětšený dosah
    private double rangeX = 250.0;
    // Výška musí být velká, protože smrťák má 130 pixelů!
    private double rangeY = 120.0;
    private int damage = 20;

    private double slashTimer = 0;

    public Scythe(Game game, Player player) {
        super(game, player, 1.5);
    }

    @Override
    public void update(double dt) {
        super.update(dt);
        if (slashTimer > 0) slashTimer -= dt;
    }

    @Override
    public void attack(Enemy target) {
        List<Entity> allEntities = new ArrayList<>(game.getEntities());

        for (Entity e : allEntities) {
            if (e instanceof Enemy) {
                Enemy enemy = (Enemy) e;

                double dx = Math.abs(enemy.getX() - player.getX());
                double dy = Math.abs(enemy.getY() - player.getY());

                // Přesný a spolehlivější výpočet elipsy
                if ((dx * dx) / (rangeX * rangeX) + (dy * dy) / (rangeY * rangeY) <= 1.0) {
                    enemy.takeDamage(damage);
                }
            }
        }

        slashTimer = 0.15;
    }

    @Override
    public void render(Graphics2D g2d) {
        if (slashTimer > 0) {
            int px = (int) player.getX();
            int py = (int) player.getY();
            int rx = (int) rangeX;
            int ry = (int) rangeY;

            // Vykreslíme poloprůhlednou bílou výplň
            g2d.setColor(new Color(255, 255, 255, 80));
            g2d.fillOval(px - rx, py - ry, rx * 2, ry * 2);

            // Jasnější okraje
            g2d.setColor(new Color(255, 255, 255, 200));
            g2d.setStroke(new BasicStroke(4));
            g2d.drawOval(px - rx, py - ry, rx * 2, ry * 2);

            g2d.setStroke(new BasicStroke(1));
        }
    }
}