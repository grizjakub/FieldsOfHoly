package engine;

import entities.Player;

public class Camera {
    private double x, y;
    private final int screenWidth, screenHeight;

    // Screen shake variables
    private double shakeTimer = 0;
    private double shakeIntensity = 0;

    public Camera(int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
    }

    public void update(Player player, double dt) {
        double targetX = player.getX() - (screenWidth / 2.0);
        double targetY = player.getY() - (screenHeight / 2.0);

        x += (targetX - x) * 0.1;
        y += (targetY - y) * 0.1;

        if (shakeTimer > 0) {
            shakeTimer -= dt;
            x += (Math.random() - 0.5) * shakeIntensity;
            y += (Math.random() - 0.5) * shakeIntensity;
        }
    }

    public void shake(double duration, double intensity) {
        this.shakeTimer = duration;
        this.shakeIntensity = intensity;
    }

    public double getX() { return x; }
    public double getY() { return y; }
}