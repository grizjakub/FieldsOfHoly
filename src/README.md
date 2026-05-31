# Bullet Haven — Milestone 1

A roguelike bullet-heaven auto-shooter built with pure Java + Swing/Java2D.
No external dependencies. Requires Java 11+.

## Controls
| Key        | Action     |
|------------|------------|
| W / ↑      | Move up    |
| S / ↓      | Move down  |
| A / ←      | Move left  |
| D / →      | Move right |

The player shoots **automatically** toward the nearest enemy.

## Compile & Run

```bash
# From the BulletHaven/ directory:
mkdir -p out
javac -d out src/*.java
java  -cp out Main
```

Or with a single command:
```bash
javac src/*.java -d out && java -cp out Main
```

## Project structure

```
BulletHaven/
├── src/
│   ├── Main.java          Entry point
│   ├── GameWindow.java    JFrame host
│   ├── GamePanel.java     Fixed-timestep game loop + double buffer
│   ├── Game.java          All game state, update, render, collision
│   ├── Camera.java        Smooth follow + world→screen transform
│   ├── InputHandler.java  Thread-safe key state (KeyAdapter)
│   ├── Entity.java        Abstract base (position, AABB, alive flag)
│   ├── Player.java        WASD movement, shoot cooldown, contact damage
│   ├── Enemy.java         Chase AI, hit-flash, HP
│   ├── Projectile.java    Velocity, lifetime, damage
│   └── SpawnSystem.java   Escalating wave spawner
└── README.md
```

## What's in Milestone 1

- Fixed-timestep game loop (60 FPS target, no frame-rate-dependent physics)
- Double-buffered rendering (no flicker)
- Smooth camera follow with lerp
- WASD player movement with diagonal normalisation
- Auto-shooting toward nearest enemy (0.45 s cooldown)
- Enemy chase AI
- AABB collision (bullet vs enemy, enemy vs player)
- Contact damage over time
- Score, survival timer, wave counter HUD
- Scrolling dark-grid background
- **Painter's algorithm** for 2.5D depth sorting (entities sorted by world Y)
- Ground shadows under every entity

## Milestone 2 preview (next steps)

- XP orbs + level-up system
- Upgrade picker screen (choose 1 of 3 upgrades)
- Enemy variety (faster runner, tanky brute, ranged shooter)
- Particle effects on enemy death
- Screen shake on hit