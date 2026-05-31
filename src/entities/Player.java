package entities;

import engine.Game;
import engine.InputHandler;
import engine.Item;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class Player extends Entity {



    private static final int BASE_SHOOT_CD = 18;
    private static final int I_FRAME_COUNT = 60;
    private static final int XP_PER_LEVEL  = 50;

    public  static final int MAX_WEAPONS   = 4;
    public  static final int MAX_TOMES     = 4;

    private static final int SPRITE_W = 100;
    private static final int SPRITE_H = 130;

    private final InputHandler input;
    private final Game         game;
    private double cooldownMultiplier = 1.0;

    // Stats (upgradeable)
    private double speed   = 3.5;
    private int    shootCD = BASE_SHOOT_CD;

    private int     iFrames    = 0;
    private boolean facingLeft = false;

    // Progression
    private int xp    = 0;
    private int level = 1;

    // ADD THIS NEW LIST for the actual firing logic
    private List<Weapon> activeWeapons = new ArrayList<>();
    // Inventory
    private final List<Item> weapons = new ArrayList<>();
    private final List<Item> tomes   = new ArrayList<>();

    private static final BufferedImage sprite = loadSprite();

    private static BufferedImage loadSprite() {
        String[] paths = { "dante.png", "/entities/dante.png", "/dante.png" };
        for (String path : paths) {
            try {
                InputStream is = Player.class.getResourceAsStream(path);
                if (is != null) return ImageIO.read(is);
            } catch (IOException ignored) {}
        }
        return null;
    }

    // A takto by měl končit tvůj konstruktor:
    public Player(double x, double y, InputHandler input, Game game) {
        super(x, y, 15, 100);
        this.input = input;
        this.game = game;

        // Přidání základní zbraně hned na startu
        this.activeWeapons.add(new Scythe(game, this));
    }

    // =========================================================
    //  Inventory
    // =========================================================

    public boolean canPickWeapon() { return weapons.size() < MAX_WEAPONS; }
    public boolean canPickTome()   { return tomes.size()   < MAX_TOMES; }
    public int weaponSlotsLeft()   { return MAX_WEAPONS - weapons.size(); }
    public int tomeSlotsLeft()     { return MAX_TOMES   - tomes.size(); }

    /** Called by Game when the player selects an item in the upgrade screen. */
    public void applyItem(engine.Item item) {
        if ("weapon".equals(item.category) && canPickWeapon()) {
            weapons.add(item);

            // Activate the specific weapon based on the JSON id
            if (item.id.equals("iron_sword")) {
                activeWeapons.add(new IronSword(game, this));
            }
            if (item.id.equals("mega_shuriken")) {
                activeWeapons.add(new MegaShuriken(game, this));
            }

        } else if ("tome".equals(item.category) && canPickTome()) {
            tomes.add(item);
            applyPassiveEffect(item);
        }
    }
    // Zjistí, jestli už hráč tuto zbraň má v inventáři
    public boolean hasWeapon(String itemId) {
        for (engine.Item w : weapons) {
            if (w.id.equals(itemId)) {
                return true;
            }
        }
        return false;
    }

    /** Immediately applies the effect of passive tomes. Active tomes do nothing yet. */
    private void applyPassiveEffect(Item tome) {
        switch (tome.id) {
            case "tome_swiftness"  -> increaseSpeed();
            case "tome_frenzy",
                 "tome_cooldown"   -> increaseFireRate();
            case "tome_vitality"   -> { maxHp += 25; hp = Math.min(hp + 25, maxHp); }
            // Additional passive effects will be implemented later
        }
    }

    // =========================================================
    //  Upgrades
    // =========================================================

    public void addXP(int amount) {
        xp += amount;
        if (xp >= XP_PER_LEVEL) {
            xp -= XP_PER_LEVEL;
            level++;
            game.triggerLevelUp();
        }
    }

    public void increaseSpeed()    { speed   = Math.min(7.0, speed + 0.5); }
    public void increaseFireRate() { shootCD = Math.max(6, shootCD - 3); }
    public void heal()             { hp      = Math.min(maxHp, hp + 30); }

    // =========================================================
    //  Update
    // =========================================================

    @Override
    public void update(double dt) {
        // 1. Tick down invincibility frames
        if (iFrames > 0) {
            iFrames--;
        }

        // 2. Process player movement
        move();

        // 3. Update all active weapons and fire if ready
        for (Weapon w : activeWeapons) {
            w.update(dt);
            if (w.isReady()) {
                Enemy target = game.getNearestEnemy(this);
                if (target != null) {
                    w.attack(target);
                    w.resetCooldown();
                }
            }
        }
    }

    private void move() {
        double dx = 0, dy = 0;
        if (input.left)  dx -= 1;
        if (input.right) dx += 1;
        if (input.up)    dy -= 1;
        if (input.down)  dy += 1;

        if (dx != 0 && dy != 0) {
            double len = Math.sqrt(dx * dx + dy * dy);
            dx /= len; dy /= len;
        }

        if (dx < 0) facingLeft = true;
        if (dx > 0) facingLeft = false;

        x += dx * speed;
        y += dy * speed;
    }

    private void autoShoot() {
        Enemy nearest  = null;
        double minDist = Double.MAX_VALUE;
        for (Entity e : game.getEntities()) {
            if (!(e instanceof Enemy)) continue;
            double d = distanceTo(e);
            if (d < minDist) { minDist = d; nearest = (Enemy) e; }
        }
        if (nearest == null) return;

        double dx = nearest.getX() - x, dy = nearest.getY() - y;
        double len = Math.sqrt(dx * dx + dy * dy);
        if (len < 1) return;

        if (dx < 0) facingLeft = true;
        if (dx > 0) facingLeft = false;
    }

    // =========================================================
    //  Combat
    // =========================================================

    @Override
    public boolean takeDamage(int amount) {
        // If we recently took damage, ignore new attacks (invincibility frames)
        if (iFrames > 0) return false;

        hp -= amount;
        iFrames = 30; // Gives roughly 0.5 seconds of invincibility at 60 FPS

        if (hp <= 0) {
            hp = 0;
            // DO NOT call destroy() here! Instead, trigger the Game Over screen.
            game.currentState = Game.State.GAME_OVER;
        }
        return true;
    }

    // =========================================================
    //  Rendering
    // =========================================================

    @Override
    public void drawShadow(Graphics2D g) {
        int sw = SPRITE_W + 6, sh = sw / 3;
        g.setColor(new Color(0, 0, 0, 75));
        g.fillOval((int) x - sw / 2, (int) y - sh / 2, sw, sh);
    }

    @Override
    public void render(Graphics2D g2d) {
        // 1. Stín pod postavou
        g2d.setColor(new Color(0, 0, 0, 75));
        int shadowW = SPRITE_W / 2;
        int shadowH = 15;
        int shadowY = (int) y + SPRITE_H / 2 - shadowH / 2 - 20;

        g2d.fillOval((int) x - shadowW / 2, shadowY, shadowW, shadowH);

        // 2. Samotný skin (Dante)
        if (sprite != null) {
            int sx = (int) x - SPRITE_W / 2;
            int sy = (int) y - SPRITE_H / 2;

            // Zrcadlení postavy podle toho, kam zrovna jde (pokud máš proměnnou facingLeft)
            if (facingLeft) {
                g2d.drawImage(sprite, sx + SPRITE_W, sy, -SPRITE_W, SPRITE_H, null);
            } else {
                g2d.drawImage(sprite, sx, sy, SPRITE_W, SPRITE_H, null);
            }
        } else {
            // Modrý kruh se ukáže POUZE tehdy, pokud hra nenajde obrázek
            g2d.setColor(new Color(70, 150, 240));
            g2d.fillOval((int) x - radius, (int) y - radius, width, height);
        }

        // 3. Efekty zbraní (ty bílé oblouky Kosy)
        for (Weapon w : activeWeapons) {
            w.render(g2d);
        }

        // 4. Healthbar
        drawHpBar(g2d);
    }

    private void drawHpBar(Graphics2D g) {
        int bw = 30; // Zde doplň zpět své SPRITE_W, pokud ho máš nahoře definované
        int bh = 5;
        int bx = (int) x - bw / 2;
        int by = (int) y - 25; // Zde doplň zpět své SPRITE_H - 10

        // Pozadí HP baru (tmavě červená)
        g.setColor(new Color(50, 0, 0, 200));
        g.fillRoundRect(bx, by, bw, bh, 4, 4);

        // Aktuální stav HP (světle zelená)
        int filled = (int) (bw * ((double) hp / maxHp));
        if (filled > 0) {
            g.setColor(new Color(50, 220, 50));
            g.fillRoundRect(bx, by, filled, bh, 4, 4);
        }
    }

    // =========================================================
    //  Getters
    // =========================================================

    public int    getXp()            { return xp; }
    public int    getXpToNextLevel() { return XP_PER_LEVEL; }
    public int    getLevel()         { return level; }
    public double getSpeed()         { return speed; }
    public int    getShootCD()       { return shootCD; }


    public List<Item> getWeapons() { return weapons; }
    public List<Item> getTomes()   { return tomes; }
}