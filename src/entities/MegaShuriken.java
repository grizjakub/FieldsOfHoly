package entities;

import engine.Game;

public class MegaShuriken extends Weapon {

    public MegaShuriken(Game game, Player player) {
        // Vystřelí jeden obří shuriken každé 2.5 vteřiny
        super(game, player, 2.5);
    }

    @Override
    public void attack(Enemy target) {
        // Vytvoří střelu s poškozením 40 a rychlostí 7.0
        Projectile shuriken = new Projectile(game, player.getX(), player.getY(), target.getX(), target.getY(), 7.0, 40);

        // Přidá ji do hry
        game.addEntity(shuriken);
    }
}