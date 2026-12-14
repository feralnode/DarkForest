import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class DarkForest {

    static Scanner input = new Scanner(System.in);
    static Random random = new Random();

    static int health = 100;
    static List<String> inventory = new ArrayList<>();

    static boolean alive = true;
    static boolean playing = true;
    static boolean skullEncountered = false;
    static boolean rubySkullInInventory = false;

    public static void main(String[] args) {
        while (playing) {
            resetGame();
            printTitle();

            System.out.println("You wake up in the Dark Forest. You have no memory of how you got here.\n");
            System.out.println("You see a path in front of you.");
            System.out.println("Do you want to walk forward or turn back? (forward/back)");

            String choice = getChoice("forward", "back");

            if (choice.equals("forward")) {
                System.out.println("\nYou walk forward... it is very dark and you hear strange noises.");
                System.out.println("Suddenly, you see a cabin in the distance.");
                System.out.println("Do you want to go inside or keep walking? (inside/walk)");

                choice = getChoice("inside", "walk");
                if (choice.equals("inside")) {
                    cabin();
                } else {
                    forestEncounter();
                }
            } else {
                System.out.println("\nYou turn back and find yourself at the entrance of the Dark Forest.");
                System.out.println("You walk toward the entrance, but the path seems to repeat itself.");
                System.out.println("Eventually, you realize you've passed the same tree three times.");
                System.out.println("You turn around. The path you came from is gone.");
                System.out.println("You are now deeper in the forest than before.\n");
                exploreForest();
            }

            // Keep the existing end-of-run / respawn flow.
            alive al = new alive();
        }

        System.out.println("\nGame over.");
        input.close();
    }

    private static void resetGame() {
        health = 100;
        inventory.clear();
        alive = true;
        skullEncountered = false;
        rubySkullInInventory = false;
    }

    private static void printTitle() {
        System.out.println("""

         .     *       .
    *       .   .   *       .
.       .     /\\       .        *
   *       /\\        /  \\   .       .
          /  \\  /\\  /    \\       *
     /\\  /    \\/  \\/      \\  /\\       .
    /          THE DARK FOREST       \\
  /__________________________________\\
             You are not alone.

          SSSSS    M   M
         S         M M M
          SSSSS    M M M
              S    M   M
          SSSSS    M   M
        """);
    }

    // Handles player input and validates choices.
    public static String getChoice(String... options) {
        while (true) {
            String choice = input.nextLine().trim().toLowerCase();
            for (String option : options) {
                if (choice.equals(option)) return choice;
            }
            System.out.println("Invalid choice. Please try again.");
        }
    }

    // Inventory helpers.
    public static void addItem(String item) {
        inventory.add(item);
        System.out.println("\nYou obtained: " + item + "!");
    }

    public static boolean hasItem(String item) {
        return inventory.contains(item);
    }

    public static void showInventory() {
        System.out.println("\n========== INVENTORY ==========");
        if (inventory.isEmpty()) {
            System.out.println("Your inventory is empty.");
        } else {
            for (int i = 0; i < inventory.size(); i++) {
                System.out.println((i + 1) + ". " + inventory.get(i));
            }
        }
        System.out.println("===============================");
    }

    // Random loot can be found during exploration.
    private static void randomLootEncounter() {
        // 35% chance of finding something after an exploration step.
        if (random.nextInt(100) >= 35) return;

        String[] commonLoot = {"Wild berries", "Old coin", "Healing herbs", "Small flask of water", "Rusty key"};
        String[] rareLoot = {"Silver pendant", "Strange black feather", "Ancient talisman"};

        int roll = random.nextInt(100);
        String found;
        if (roll < 85) {
            found = commonLoot[random.nextInt(commonLoot.length)];
        } else {
            found = rareLoot[random.nextInt(rareLoot.length)];
        }

        System.out.println("\nYou notice something half-buried beneath the leaves...");
        addItem(found);
        if (found.equals("Healing herbs")) {
            System.out.println("The herbs smell sharp and medicinal. They might be useful later.");
        } else if (found.equals("Rusty key")) {
            System.out.println("A small key, worn by time. Somewhere, it may still fit a lock.");
        } else if (found.equals("Ancient talisman")) {
            System.out.println("It feels strangely warm against your skin.");
        }
    }

    // This encounter is unavoidable: it happens the first time the player enters the forest exploration loop.
    private static void occultEncounter() {
        if (skullEncountered) return;
        skullEncountered = true;

        System.out.println("\nThe trees grow unnaturally still.");
        System.out.println("Even the insects fall silent. A faint red light pulses between the roots of an old tree.");
        System.out.println("You kneel and uncover a human skull. A deep crimson ruby is embedded in its forehead.");
        System.out.println("The stone seems to move, although you know it cannot.");
        System.out.println("\nFor a moment, you hear a voice inside your head:");
        System.out.println("\"At last. You have found your way back.\"");
        System.out.println("\nYou try to leave the skull where it is. Your hand closes around it anyway.");
        addItem("The Ruby Skull");
        rubySkullInInventory = true;
        System.out.println("A cold sensation spreads through your palm. Somewhere far away, a bell rings once.");
        System.out.println("You get the unsettling feeling that something in the forest has noticed you.");
    }

    // Reduces health.
    public static void damage(int amount) {
        health -= amount;
        if (health < 0) health = 0;
        System.out.println("\nYou lost " + amount + " health.");
        System.out.println("Current health: " + health);
        if (health <= 0) die();
    }

    public static void heal(int amount) {
        health += amount;
        if (health > 100) health = 100;
        System.out.println("\nYou recover " + amount + " health. Current health: " + health);
    }

    public static void die() {
        health = 0;
        alive = false;
        System.out.println("\nYou have died.");
    }

    // Cabin storyline.
    public static void cabin() {
        System.out.println("\nYou enter the cabin and find a friendly old man who offers you food and shelter.");
        System.out.println("You have survived the night.");
        System.out.println("\nThe next morning, the old man gives you a map of the forest.");
        addItem("Map");
        addItem("Bread");
        exploreForest();
    }

    // Bear encounter storyline.
    public static void forestEncounter() {
        System.out.println("\nYou keep walking and hear something moving in the bushes.");
        System.out.println("Do you want to investigate or run away? (investigate/run)");
        String choice = getChoice("investigate", "run");

        if (choice.equals("investigate")) {
            System.out.println("\nYou investigate the bushes. A small bear emerges, startled by your presence.");
            System.out.println("You back away slowly and survive the encounter.");
            System.out.println("Do you want to build a fire or rest in the open? (fire/rest)");
            choice = getChoice("fire", "rest");
            if (choice.equals("fire")) {
                System.out.println("\nYou build a fire and keep warm through the night.");
                System.out.println("You wake up feeling refreshed.");
            } else {
                System.out.println("\nYou rest in the open. The cold night leaves you weak.");
                damage(20);
            }
        } else {
            System.out.println("\nYou run away, trip over a root and injure yourself.");
            damage(30);
        }

        if (alive) exploreForest();
    }

    // Main exploration loop.
    public static void exploreForest() {
        occultEncounter();
        boolean exploring = true;

        while (alive && exploring) {
            System.out.println("\n================================");
            System.out.println("          DARK FOREST");
            System.out.println("================================");
            System.out.println("Health: " + health);
            showInventory();
            System.out.println("\nWhich direction do you want to go? (north/south/east/west)");
            String direction = getChoice("north", "south", "east", "west");
            exploreDirection(direction);

            if (alive) {
                randomLootEncounter();
                if (!alive) break;
                System.out.println("\nDo you want to continue exploring? (yes/no)");
                if (getChoice("yes", "no").equals("no")) exploring = false;
            }
        }
    }

    public static void exploreDirection(String direction) {
        if (direction.equals("north")) {
            System.out.println("\nYou head north and find a beautiful waterfall.");
            System.out.println("You dive into the water and discover a locked chest beneath the surface.");
            if (!hasItem("Locked Chest")) addItem("Locked Chest");
            else System.out.println("You have already taken the chest.");

        } else if (direction.equals("south")) {
            System.out.println("\nYou head south and find a hidden cave.");
            System.out.println("Ancient drawings cover the walls. One depicts a skull crowned with a red stone.");
            if (rubySkullInInventory) {
                System.out.println("The ruby in your skull begins to glow. The drawing shows the same object.");
            }

        } else if (direction.equals("east")) {
            System.out.println("\nYou head east and come across a field of wildflowers.");
            System.out.println("For a moment, the forest seems almost peaceful.");

        } else if (direction.equals("west")) {
            village();
        }
    }

    // Village hub.
    public static void village() {
        System.out.println("\nYou follow a narrow trail west and reach a small village surrounded by a crooked wooden fence.");
        System.out.println("Smoke rises from a few chimneys, but nobody seems surprised to see you.");
        System.out.println("An old sign reads: GREYHAVEN.");

        boolean inVillage = true;
        while (alive && inVillage) {
            System.out.println("\n========== GREYHAVEN ==========");
            System.out.println("1. Visit the inn (rest)");
            System.out.println("2. Speak to the villagers");
            System.out.println("3. Visit the trader");
            System.out.println("4. Check inventory");
            System.out.println("5. Leave the village");
            System.out.println("What do you want to do? (1-5)");
            String choice = getChoice("1", "2", "3", "4", "5");

            switch (choice) {
                case "1" -> {
                    System.out.println("\nThe innkeeper offers you a room. You wake later, feeling somewhat restored.");
                    heal(25);
                }
                case "2" -> {
                    System.out.println("\nA woman watches the ruby skull at your side.");
                    if (rubySkullInInventory) {
                        System.out.println("\"Cover that thing,\" she whispers. \"Greyhaven was built to keep what is in the forest out.\"");
                        System.out.println("An old man adds: \"If it has started calling to you, the old boundary is broken.\"");
                    } else {
                        System.out.println("\"Don't follow red lights between the trees,\" she says. \"And never answer a voice that knows your name.\"");
                    }
                }
                case "3" -> trader();
                case "4" -> showInventory();
                case "5" -> {
                    System.out.println("\nYou leave Greyhaven and return to the forest.");
                    inVillage = false;
                }
            }
        }
    }

    private static void trader() {
        System.out.println("\nThe trader lays out a few supplies.");
        System.out.println("1. Buy a small healing tonic (requires Old coin)");
        System.out.println("2. Return");
        String choice = getChoice("1", "2");
        if (choice.equals("1")) {
            if (hasItem("Old coin")) {
                inventory.remove("Old coin");
                addItem("Healing tonic");
                System.out.println("The trader refuses to meet your eyes as he takes the coin.");
            } else {
                System.out.println("\"No coin, no trade,\" the trader says.");
            }
        }
    }
}
