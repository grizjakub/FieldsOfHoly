package entities;

import java.awt.Color;
import java.awt.Graphics2D;

public class Particle extends Entity {
    private double vx, vy;
    private double lifeTime = 0.5;

    public Particle(double x, double y) {
        super(x, y, 6, 6);
        double angle = Math.random() * Math.PI * 2;
        double speed = Math.random() * 200 + 50;
        this.vx = Math.cos(angle) * speed;
        this.vy = Math.sin(angle) * speed;
    }

    @Override
    public void update(double dt) {
        x += vx * dt;
        y += vy * dt;
        lifeTime -= dt;
        if (lifeTime <= 0) destroy();
    }

    @Override
    public void render(Graphics2D g2d) {
        g2d.setColor(new Color(180, 50, 50, (int)(Math.max(0, lifeTime) * 500))); // fade out
        g2d.fillRect((int)x, (int)y, width, height);
    }
}