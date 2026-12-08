import java.util.Scanner;
import java.util.ArrayList;
import java.io.*;

/**
 * VoidProtocol.java
 * CS 160 Final Project — Void Protocol
 *
 * A text-based sci-fi RPG. The player is a lone astronaut stranded
 * on a derelict space station overrun by alien threats. Explore rooms,
 * fight enemies, collect items, and try to reach the escape pod.
 *
 * File I/O:
 *   - Reads station layout from station.txt at startup
 *   - Appends run results to log.txt at game over
 *
 * CS 160 Requirements:
 *   A. File input (station.txt) and file output (log.txt)
 *   B. User-defined methods, loops, conditionals — all present
 *   C. Arrays (rooms[] stores all Room objects)
 */
public class VoidProtocol {

    static Scanner scanner = new Scanner(System.in);

    // ---------------------------------------------------------------
    // MAIN
    // ---------------------------------------------------------------
    public static void main(String[] args) {
        printIntro();

        System.out.print("Enter your name, Commander: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = "Unknown";

        Player player = new Player(name);

        // Load station from file into an array of Room objects
        Room[] rooms = loadStation("station.txt");
        if (rooms == null) {
            System.out.println("CRITICAL ERROR: Could not load station.txt. Aborting.");
            return;
        }

        System.out.println("\nWelcome, Commander " + player.getName()
            + ". The station has " + rooms.length + " sectors. Good luck.\n");

        // Run the main game loop
        boolean escaped = gameLoop(player, rooms);

        // Print ending
        if (escaped) {
            System.out.println("\n*** MISSION COMPLETE ***");
            System.out.println("You fought your way out, Commander. The evac pod launches.");
        } else {
            System.out.println("\n*** SIGNAL LOST ***");
            System.out.println("Command never heard from you again.");
        }

        System.out.println("\nFINAL SCORE: " + player.getScore());
        System.out.println("Rooms Explored : " + player.getRoomsExplored());
        System.out.println("Enemies Defeated: " + player.getEnemiesDefeated());

        // Save run to log file
        saveGameLog(player, escaped, "log.txt");
        System.out.println("\nRun saved to log.txt. Goodbye, Commander.");
    }

    // ---------------------------------------------------------------
    // LOAD STATION FROM FILE
    // Reads station.txt and returns an array of Room objects.
    // ---------------------------------------------------------------
    public static Room[] loadStation(String filename) {
        ArrayList<Room> roomList = new ArrayList<>();

        try {
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            String line;

            while ((line = reader.readLine()) != null) {
                // Skip comments and blank lines
                if (line.trim().isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split("\\|");
                if (parts.length < 6) continue;

                String roomName   = parts[0].trim();
                String enemyName  = parts[1].trim();
                int enemyHP       = Integer.parseInt(parts[2].trim());
                String itemName   = parts[3].trim();
                String effectStr  = parts[4].trim();
                int itemVal       = Integer.parseInt(parts[5].trim());

                Item.Effect effect = Item.Effect.valueOf(effectStr);
                Enemy enemy = new Enemy(enemyName, enemyHP);
                Item  item  = new Item(itemName, effect, itemVal);
                roomList.add(new Room(roomName, enemy, item));
            }

            reader.close();

        } catch (IOException e) {
            System.out.println("Error reading station file: " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.out.println("Error parsing station file: " + e.getMessage());
            return null;
        }

        // Convert ArrayList to array (satisfies array requirement)
        Room[] rooms = new Room[roomList.size()];
        for (int i = 0; i < roomList.size(); i++) {
            rooms[i] = roomList.get(i);
        }
        return rooms;
    }

    // ---------------------------------------------------------------
    // MAIN GAME LOOP
    // Returns true if player escapes, false if player dies or quits.
    // ---------------------------------------------------------------
    public static boolean gameLoop(Player player, Room[] rooms) {
        int currentIndex = 0;
        rooms[0].markVisited();
        player.incrementRooms();

        while (player.isAlive()) {
            Room current = rooms[currentIndex];

            System.out.println("\n" + "─".repeat(60));
            System.out.println(current);
            System.out.println(player.getStatusBar());
            System.out.println("─".repeat(60));

            // Win condition: all rooms cleared
            if (allRoomsCleared(rooms)) {
                return true;
            }

            // Print menu
            System.out.println("\nWhat do you do?");
            if (!current.isCleared()) {
                System.out.println("  [1] Fight " + current.getEnemy().getName());
            }
            if (current.getItem() != null) {
                System.out.println("  [2] Pick up " + current.getItem().getName());
            }
            System.out.println("  [3] Move to another sector");
            System.out.println("  [4] View inventory");
            System.out.println("  [5] Quit / Abandon mission");
            System.out.print("> ");

            String input = scanner.nextLine().trim();

            switch (input) {
                case "1":
                    if (!current.isCleared()) {
                        boolean survived = attackEnemy(player, current.getEnemy());
                        if (!survived) return false;       // player died in combat
                        if (current.getEnemy().isDefeated()) {
                            player.addScore(current.getEnemy().getMaxHealth() * 2);
                            player.incrementEnemies();
                            System.out.println("  >> Sector threat neutralized. +" 
                                + current.getEnemy().getMaxHealth() * 2 + " score.");
                        }
                    } else {
                        System.out.println("  >> No threats in this sector.");
                    }
                    break;

                case "2":
                    if (current.getItem() != null) {
                        pickUpItem(player, current);
                    } else {
                        System.out.println("  >> No items here.");
                    }
                    break;

                case "3":
                    int newIndex = moveRoom(currentIndex, rooms);
                    if (newIndex != currentIndex) {
                        currentIndex = newIndex;
                        if (!rooms[currentIndex].isVisited()) {
                            rooms[currentIndex].markVisited();
                            player.incrementRooms();
                        }
                    }
                    break;

                case "4":
                    displayInventory(player);
                    break;

                case "5":
                    System.out.println("  >> Abandoning mission...");
                    return false;

                default:
                    System.out.println("  >> Unknown command. Try again.");
            }
        }

        return false; // player died
    }

    // ---------------------------------------------------------------
    // COMBAT — turn-based loop until one side is defeated
    // Returns true if player survives, false if player dies.
    // ---------------------------------------------------------------
    public static boolean attackEnemy(Player player, Enemy enemy) {
        System.out.println("\n  !! COMBAT: " + player.getName() 
            + " vs. " + enemy.getName() + " !!");

        while (player.isAlive() && !enemy.isDefeated()) {
            // Player attacks
            int playerDmg = player.attack();
            enemy.takeDamage(playerDmg);
            System.out.println("  You fire — dealt " + playerDmg 
                + " dmg. " + enemy.getName() + " HP: " + enemy.getHealth());

            if (enemy.isDefeated()) break;

            // Enemy attacks back
            int enemyDmg = enemy.attack();
            player.takeDamage(enemyDmg);
            System.out.println("  " + enemy.getName() + " strikes — dealt " 
                + enemyDmg + " dmg. Your HP: " + player.getHealth());
        }

        if (!player.isAlive()) {
            System.out.println("  >> You have been defeated.");
            return false;
        }

        System.out.println("  >> " + enemy.getName() + " is down!");
        return true;
    }

    // ---------------------------------------------------------------
    // PICK UP ITEM from current room
    // ---------------------------------------------------------------
    public static void pickUpItem(Player player, Room room) {
        Item item = room.getItem();
        System.out.println("  >> Picked up: " + item);
        player.applyItem(item);
        room.removeItem();
    }

    // ---------------------------------------------------------------
    // MOVE ROOM — shows available sectors, returns new room index
    // ---------------------------------------------------------------
    public static int moveRoom(int currentIndex, Room[] rooms) {
        System.out.println("\n  Available sectors:");

        // Loop through all rooms and display options
        for (int i = 0; i < rooms.length; i++) {
            if (i == currentIndex) continue;
            String status = rooms[i].isCleared() ? "[CLEARED]" : "[ACTIVE]";
            String visited = rooms[i].isVisited() ? "" : " *NEW*";
            System.out.println("    [" + i + "] " + rooms[i].getName() 
                + " " + status + visited);
        }

        System.out.print("  Enter sector number (or press Enter to cancel): ");
        String input = scanner.nextLine().trim();

        // Validate input
        if (input.isEmpty()) return currentIndex;

        try {
            int choice = Integer.parseInt(input);
            if (choice >= 0 && choice < rooms.length && choice != currentIndex) {
                System.out.println("  >> Moving to " + rooms[choice].getName() + "...");
                return choice;
            } else {
                System.out.println("  >> Invalid sector.");
            }
        } catch (NumberFormatException e) {
            System.out.println("  >> Invalid input.");
        }

        return currentIndex;
    }

    // ---------------------------------------------------------------
    // DISPLAY INVENTORY
    // ---------------------------------------------------------------
    public static void displayInventory(Player player) {
        System.out.println("\n  -- INVENTORY --");
        if (player.getInventory().isEmpty()) {
            System.out.println("  (empty)");
        } else {
            for (int i = 0; i < player.getInventory().size(); i++) {
                System.out.println("  " + (i + 1) + ". " + player.getInventory().get(i));
            }
        }
        System.out.println("  Current stats: HP=" + player.getHealth() 
            + "  Shield=" + player.getShield()
            + "  DMG Bonus=+" + player.getDamageBonus());
    }

    // ---------------------------------------------------------------
    // CHECK WIN — returns true if every room is cleared
    // ---------------------------------------------------------------
    public static boolean allRoomsCleared(Room[] rooms) {
        for (int i = 0; i < rooms.length; i++) {
            if (!rooms[i].isCleared()) return false;
        }
        return true;
    }

    // ---------------------------------------------------------------
    // SAVE GAME LOG — appends run summary to log.txt
    // ---------------------------------------------------------------
    public static void saveGameLog(Player player, boolean escaped, String filename) {
        try {
            BufferedWriter writer = new BufferedWriter(
                new FileWriter(filename, true));  // true = append mode

            writer.write("=".repeat(50));
            writer.newLine();
            writer.write("Commander : " + player.getName());
            writer.newLine();
            writer.write("Outcome   : " + (escaped ? "ESCAPED" : "KIA / ABANDONED"));
            writer.newLine();
            writer.write("Score     : " + player.getScore());
            writer.newLine();
            writer.write("Rooms     : " + player.getRoomsExplored());
            writer.newLine();
            writer.write("Enemies   : " + player.getEnemiesDefeated());
            writer.newLine();

            // Write inventory list
            writer.write("Items     : ");
            if (player.getInventory().isEmpty()) {
                writer.write("None");
            } else {
                for (int i = 0; i < player.getInventory().size(); i++) {
                    writer.write(player.getInventory().get(i).getName());
                    if (i < player.getInventory().size() - 1) writer.write(", ");
                }
            }
            writer.newLine();
            writer.write("=".repeat(50));
            writer.newLine();

            writer.close();
            System.out.println("  >> Log saved to " + filename);

        } catch (IOException e) {
            System.out.println("  >> Warning: Could not save log. " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // PRINT INTRO — ASCII art title screen
    // ---------------------------------------------------------------
    public static void printIntro() {
        System.out.println();
        System.out.println("  ██╗   ██╗ ██████╗ ██╗██████╗     ██████╗ ██████╗  ██████╗ ████████╗ ██████╗  ██████╗ ██████╗ ██╗     ");
        System.out.println("  ██║   ██║██╔═══██╗██║██╔══██╗    ██╔══██╗██╔══██╗██╔═══██╗╚══██╔══╝██╔═══██╗██╔════╝██╔═══██╗██║     ");
        System.out.println("  ██║   ██║██║   ██║██║██║  ██║    ██████╔╝██████╔╝██║   ██║   ██║   ██║   ██║██║     ██║   ██║██║     ");
        System.out.println("  ╚██╗ ██╔╝██║   ██║██║██║  ██║    ██╔═══╝ ██╔══██╗██║   ██║   ██║   ██║   ██║██║     ██║   ██║██║     ");
        System.out.println("   ╚████╔╝ ╚██████╔╝██║██████╔╝    ██║     ██║  ██║╚██████╔╝   ██║   ╚██████╔╝╚██████╗╚██████╔╝███████╗");
        System.out.println("    ╚═══╝   ╚═════╝ ╚═╝╚═════╝     ╚═╝     ╚═╝  ╚═╝ ╚═════╝    ╚═╝    ╚═════╝  ╚═════╝ ╚═════╝ ╚══════╝");
        System.out.println();
        System.out.println("  >> Station Erebus-7 has gone dark. You are the only survivor.");
        System.out.println("  >> Clear all sectors and reach the escape pod. Or die trying.");
        System.out.println();
    }
}
