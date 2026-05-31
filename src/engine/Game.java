package engine;

import entities.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Game {
    public enum State { MENU, PLAYING, UPGRADE, GAME_OVER }
    public State currentState = State.MENU;

    private Player player;
    private List<Entity> entities;

    private InputHandler input;
    private Camera camera;
    private UpgradeScreen upgradeScreen;

    public int    score         = 0;
    public double survivalTimer = 0;
    public int    wave          = 1;
    private double spawnTimer   = 0;

    public Game(InputHandler input, Camera camera) {
        this.input         = input;
        this.camera        = camera;
        this.upgradeScreen = new UpgradeScreen();
        initGame();
    }

    public void initGame() {
        entities = new CopyOnWriteArrayList<>();
        player = new Player(0, 0, input, this);
        entities.add(player);
        score         = 0;
        survivalTimer = 0;
        wave          = 1;
        spawnTimer    = 0;
    }

    // ---- Called by Player when it levels up ----
    public void triggerLevelUp() {
        upgradeScreen.refresh();
        currentState = State.UPGRADE;
    }

    // ---- Apply selected upgrade ----
    public void applyUpgrade(int index) {
        List<Item> choices = upgradeScreen.getChoices();
        if (choices == null || index < 0 || index >= choices.size()) return;

        Item chosen = choices.get(index);
        player.applyItem(chosen);
        currentState = State.PLAYING;
    }

    private void applyItemEffect(Item item) {
        System.out.println("[Game] Picked: " + item);

        // Passive tomes apply stat bonuses immediately
        if ("Passive".equals(item.type)) {
            switch (item.id) {
                case "tome_swiftness"  -> player.increaseSpeed();
                case "tome_frenzy",
                     "tome_cooldown"   -> player.increaseFireRate();
                case "tome_vitality"   -> player.heal();
                // Other passives: implement later
                default -> System.out.println("  → Passive effect for " + item.id + " not yet implemented.");
            }
        } else {
            // Active weapons / tomes: implement later
            System.out.println("  → Active item " + item.id + " not yet implemented.");
        }
    }

    // ---- Main update ----
    public void update(double dt) {
        switch (currentState) {
            case MENU     -> { if (input.enter) { initGame(); currentState = State.PLAYING; } }
            case PLAYING  -> { survivalTimer += dt; updatePlayingState(dt); }
            case UPGRADE  -> handleUpgradeInput();
            case GAME_OVER-> { if (input.enter) currentState = State.MENU; }
        }
    }

    private void updatePlayingState(double dt) {
        camera.update(player, dt);
        handleSpawning(dt);

        for (int i = entities.size() - 1; i >= 0; i--) {
            Entity e = entities.get(i);
            e.update(dt);
            if (!e.isAlive()) {
                if (e instanceof Enemy) {
                    score += 10;
                    spawnXP(e.getX(), e.getY());
                    spawnParticles(e.getX(), e.getY());
                }
                entities.remove(i);
            }
        }

        checkCollisions();
        if (!player.isAlive()) currentState = State.GAME_OVER;
    }

    private void handleSpawning(double dt) {
        spawnTimer += dt;
        double spawnRate = Math.max(0.2, 1.5 - survivalTimer * 0.01);
        if (spawnTimer >= spawnRate) {
            spawnTimer = 0;
            double angle = Math.random() * Math.PI * 2;
            double x = player.getX() + Math.cos(angle) * 700;
            double y = player.getY() + Math.sin(angle) * 700;
            if (Math.random() < 0.3)
                entities.add(new Enemy(x, y, player, 150, 15, Color.ORANGE));
            else
                entities.add(new Enemy(x, y, player, 80, 40, new Color(180, 50, 50)));
        }
    }

    private void checkCollisions() {
        List<Projectile> projs = new ArrayList<>();
        List<Enemy>      enems = new ArrayList<>();
        List<XPOrb>      orbs  = new ArrayList<>();

        for (Entity e : entities) {
            if (e instanceof Projectile) projs.add((Projectile) e);
            if (e instanceof Enemy)      enems.add((Enemy) e);
            if (e instanceof XPOrb)      orbs.add((XPOrb) e);
        }

        for (Projectile p : projs)
            for (Enemy e : enems)
                if (p.getBounds().intersects(e.getBounds())) {
                    e.takeDamage(15);
                    p.destroy();
                    break;
                }

        for (Enemy e : enems)
            if (e.getBounds().intersects(player.getBounds()))
                if (player.takeDamage(10)) camera.shake(0.2, 5.0);

        for (XPOrb orb : orbs)
            if (orb.getBounds().intersects(player.getBounds())) {
                player.addXP(10);
                orb.destroy();
            }
    }

    public Enemy getNearestEnemy(Entity source) {
        Enemy nearest = null;
        double minDistance = Double.MAX_VALUE;

        for (Entity e : entities) {
            if (e instanceof Enemy) {
                double dist = Math.hypot(e.getX() - source.getX(), e.getY() - source.getY());
                if (dist < minDistance) {
                    minDistance = dist;
                    nearest = (Enemy) e;
                }
            }
        }
        return nearest;
    }

    private void handleUpgradeInput() {
        if (input.key1) { input.key1 = false; applyUpgrade(0); }
        if (input.key2) { input.key2 = false; applyUpgrade(1); }
        if (input.key3) { input.key3 = false; applyUpgrade(2); }
    }

    public void addEntity(Entity e) { entities.add(e); }

    private void spawnXP(double x, double y) { entities.add(new XPOrb(x, y, 10)); }
    private void spawnParticles(double x, double y) {
        for (int i = 0; i < 5; i++) entities.add(new Particle(x, y));
    }

    public List<Entity>   getEntities()     { return entities; }
    public Player         getPlayer()       { return player; }
    public Camera         getCamera()       { return camera; }
    public UpgradeScreen  getUpgradeScreen(){ return upgradeScreen; }
}