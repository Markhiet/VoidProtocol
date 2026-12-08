# Void Protocol

A text-based sci-fi RPG written in Java. Station Erebus-7 has gone dark and you are the only survivor. Explore the station's sectors, fight whatever is left aboard, collect gear, and clear every sector to reach the escape pod.

Built as my final project for CS 160.

## Features

- **Turn-based combat** – you and each enemy trade random-damage attacks until one side falls. Tougher enemies hit harder, since their damage scales with their health.
- **Items with different effects** – healing, permanent damage boosts, and shields that absorb incoming damage.
- **Free movement between sectors** – travel to any room, with cleared and unexplored rooms marked on the map.
- **Data-driven levels** – the station layout is loaded from `station.txt`, so rooms, enemies and items can be changed without touching the code.
- **Run log** – each game's outcome, score, rooms explored, enemies defeated and items collected are appended to `log.txt`.
- **Input validation** – invalid menu choices and bad entries in the station file are handled without crashing.

## How to run

Requires Java 11 or newer.

```bash
javac *.java
java VoidProtocol
```

Run it from the folder that contains `station.txt`.

## How to play

Each turn you can:

1. Fight the enemy in the current sector
2. Pick up the sector's item
3. Move to another sector
4. View your inventory and stats
5. Abandon the mission

Clear every sector to escape. Defeated enemies are worth twice their max health in points, and each item picked up is worth 50.

## Customizing the station

Each line of `station.txt` defines one room:

```
ROOM_NAME|ENEMY_NAME|ENEMY_HEALTH|ITEM_NAME|ITEM_EFFECT|ITEM_VALUE
```

`ITEM_EFFECT` is `HEAL`, `DAMAGE_BOOST`, or `SHIELD`. Lines starting with `#` are comments.

## Project structure

| File | Purpose |
| --- | --- |
| `VoidProtocol.java` | Main game: loading the station, game loop, combat, movement, saving the log |
| `Player.java` | Health, shield, damage bonus, score and inventory |
| `Enemy.java` | Enemy health and damage range |
| `Room.java` | A sector with its enemy, item and visited status |
| `Item.java` | Collectible items and their effects |
| `station.txt` | Station layout data |
