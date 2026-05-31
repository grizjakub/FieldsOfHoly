package engine;

import entities.Enemy;
import java.awt.Color;

public class SpawnSystem {
    private double spawnTimer = 0;
    private double spawnInterval = 2.0;
    private Game game;

    public SpawnSystem(Game game) {
        this.game = game;
    }

    public void update(double dt) {
        spawnTimer += dt;
        if (spawnTimer >= spawnInterval) {
            spawnTimer = 0;
            spawnEnemy();
            spawnInterval = Math.max(0.2, spawnInterval - 0.05);
        }
    }

    private void spawnEnemy() {
        double angle = Math.random() * Math.PI * 2;
        double radius = 600;
        double spawnX = game.getPlayer().getX() + Math.cos(angle) * radius;
        double spawnY = game.getPlayer().getY() + Math.sin(angle) * radius;

        // We now use game.addEntity() and pass the new required Enemy stats:
        // Speed (100.0), Health (30), and Color (RED)
        game.addEntity(new Enemy(spawnX, spawnY, game.getPlayer(), 100.0, 30, Color.RED));
    }
}