package entities;

import engine.Game;

public abstract class Weapon {
    protected Game game;
    protected Player player;
    protected double baseCooldown;
    protected double cooldownTimer;

    public Weapon(Game game, Player player, double baseCooldown) {
        this.game = game;
        this.player = player;
        this.baseCooldown = baseCooldown;
        this.cooldownTimer = baseCooldown; // Start fully charged or empty, depending on preference
    }

    public void update(double dt) {
        if (cooldownTimer > 0) {
            cooldownTimer -= dt;
        }
    }

    public boolean isReady() {
        return cooldownTimer <= 0;
    }

    public void resetCooldown() {
        // In the future, we will multiply this by the player's attack speed stat
        cooldownTimer = baseCooldown;
    }

    // Every specific weapon (Sword, Shuriken) will have its own version of this method
    public abstract void attack(Enemy target);

    public void render(java.awt.Graphics2D g2d) {
    }
}