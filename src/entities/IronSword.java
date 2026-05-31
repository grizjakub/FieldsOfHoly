package entities;

import engine.Game;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

public class IronSword extends Weapon {

    // Dosah meče a šířka kuželu
    private double range = 180.0;
    // Úhel 140 stupňů převedený na radiány (matematika pro úhly)
    private double coneAngle = Math.toRadians(140);
    private int damage = 35;

    private double slashTimer = 0;
    private double lastAimAngle = 0; // Ukládáme si směr, abychom věděli, kam nakreslit grafiku

    public IronSword(Game game, Player player) {
        // Útočí o něco rychleji než kosa, každou 1.2 sekundu
        super(game, player, 1.2);
    }

    @Override
    public void update(double dt) {
        super.update(dt);
        if (slashTimer > 0) slashTimer -= dt;
    }

    @Override
    public void attack(Enemy target) {
        // 1. Zjistíme, pod jakým úhlem se nachází náš nejbližší cíl
        double aimDx = target.getX() - player.getX();
        double aimDy = target.getY() - player.getY();
        lastAimAngle = Math.atan2(aimDy, aimDx);

        // 2. Projdeme všechny nepřátele a zjistíme, kdo je uvnitř kuželu
        List<Entity> allEntities = new ArrayList<>(game.getEntities());
        for (Entity e : allEntities) {
            if (e instanceof Enemy) {
                Enemy enemy = (Enemy) e;

                double dx = enemy.getX() - player.getX();
                double dy = enemy.getY() - player.getY();
                double dist = Math.hypot(dx, dy);

                // Je nepřítel dostatečně blízko?
                if (dist <= range) {
                    double enemyAngle = Math.atan2(dy, dx);
                    double angleDiff = enemyAngle - lastAimAngle;

                    // Srovnání úhlového rozdílu, aby správně přecházel přes 360 stupňů
                    while (angleDiff > Math.PI) angleDiff -= 2 * Math.PI;
                    while (angleDiff < -Math.PI) angleDiff += 2 * Math.PI;

                    // Je nepřítel uvnitř našeho 140° širokého kuželu?
                    if (Math.abs(angleDiff) <= coneAngle / 2.0) {
                        enemy.takeDamage(damage);
                    }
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
            int r = (int) range;

            // Java vykresluje úhly obráceně, musíme to překlopit
            int awtCenterAngle = (int) Math.toDegrees(-lastAimAngle);
            int arcAngle = (int) Math.toDegrees(coneAngle);
            int startArc = awtCenterAngle - (arcAngle / 2);

            // Výplň kuželu (světle modro-stříbrná barva meče)
            g2d.setColor(new Color(200, 220, 255, 100));
            g2d.fillArc(px - r, py - r, r * 2, r * 2, startArc, arcAngle);

            // Ostré okraje výseče
            g2d.setColor(new Color(255, 255, 255, 200));
            g2d.setStroke(new BasicStroke(3));
            g2d.drawArc(px - r, py - r, r * 2, r * 2, startArc, arcAngle);

            // Čáry spojující střed a okraje (aby to udělalo plátek "pizzy")
            g2d.drawLine(px, py,
                    px + (int)(r * Math.cos(lastAimAngle - coneAngle/2)),
                    py + (int)(r * Math.sin(lastAimAngle - coneAngle/2)));
            g2d.drawLine(px, py,
                    px + (int)(r * Math.cos(lastAimAngle + coneAngle/2)),
                    py + (int)(r * Math.sin(lastAimAngle + coneAngle/2)));

            g2d.setStroke(new BasicStroke(1));
        }
    }
}