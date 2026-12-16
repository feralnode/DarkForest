import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class DarkForest {

    static Scanner input = new Scanner(System.in);
    static Random random = new Random();

    // ANSI palette. Set COLORS to false if your terminal does not support ANSI colors.
    public static final boolean COLORS = true;

    // Typewriter effect: milliseconds between visible characters.
    // Set to 0 to disable the animation.
    public static final int TYPEWRITER_DELAY_MS = 18;
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String DIM = "\u001B[2m";
    public static final String GREEN = "\u001B[32m";
    public static final String BRIGHT_GREEN = "\u001B[92m";
    public static final String RED = "\u001B[31m";
    public static final String BRIGHT_RED = "\u001B[91m";
    public static final String PURPLE = "\u001B[35m";
    public static final String BRIGHT_PURPLE = "\u001B[95m";
    public static final String GOLD = "\u001B[33m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[97m";
    public static final String GRAY = "\u001B[90m";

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
            showInstructions();

            story("You wake up in the Dark Forest. You have no memory of how you got here.");
            story("You see a path in front of you.");
            prompt("Do you want to walk forward or turn back? (forward/back)");

            String choice = getChoice("forward", "back");

            if (choice.equals("forward")) {
                story("You walk forward... it is very dark and you hear strange noises.");
                story("Suddenly, you see a cabin in the distance.");
                prompt("Do you want to go inside or keep walking? (inside/walk)");

                choice = getChoice("inside", "walk");
                if (choice.equals("inside")) {
                    cabin();
                } else {
                    forestEncounter();
                }
            } else {
                story("You turn back and find yourself at the entrance of the Dark Forest.");
                story("You walk toward the entrance, but the path seems to repeat itself.");
                story("Eventually, you realize you've passed the same tree three times.");
                occult("You turn around. The path you came from is gone.");
                story("You are now deeper in the forest than before.");
                exploreForest();
            }

            alive al = new alive();
        }

        typeLine("\n" + color(BOLD + GRAY, "GAME OVER"));
        input.close();
    }

    private static void resetGame() {
        health = 100;
        inventory.clear();
        alive = true;
        skullEncountered = false;
        rubySkullInInventory = false;
    }

    // ---------- Typewriter output ----------

    // Prints text one visible character at a time. ANSI color codes are sent
    // immediately, so they do not appear as strange characters or add delays.
    public static void typePrint(String text) {
        if (TYPEWRITER_DELAY_MS <= 0) {
            System.out.print(text);
            System.out.flush();
            return;
        }

        for (int i = 0; i < text.length();) {
            // Pass ANSI escape sequences through instantly.
            if (text.charAt(i) == '\u001B' && i + 1 < text.length() && text.charAt(i + 1) == '[') {
                int end = i + 2;
                while (end < text.length() && text.charAt(end) != 'm') end++;
                if (end < text.length()) end++;
                System.out.print(text.substring(i, end));
                i = end;
                continue;
            }

            int codePoint = text.codePointAt(i);
            System.out.print(Character.toChars(codePoint));
            System.out.flush();
            i += Character.charCount(codePoint);

            // Newlines and carriage returns should not create an awkward pause.
            if (codePoint != '\n' && codePoint != '\r') {
                try {
                    Thread.sleep(TYPEWRITER_DELAY_MS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
        System.out.flush();
    }

    public static void typeLine(String text) {
        typePrint(text + System.lineSeparator());
    }

    public static void typeLine() {
        System.out.print(System.lineSeparator());
    }

    // ---------- Terminal styling helpers ----------

    public static String color(String ansi, String text) {
        return COLORS ? ansi + text + RESET : text;
    }

    public static void story(String text) {
        typeLine(color(WHITE, text));
    }

    public static void info(String text) {
        typeLine(color(CYAN, text));
    }

    public static void success(String text) {
        typeLine(color(BRIGHT_GREEN, text));
    }

    public static void warning(String text) {
        typeLine(color(GOLD, text));
    }

    public static void danger(String text) {
        typeLine(color(BRIGHT_RED + BOLD, text));
    }

    public static void occult(String text) {
        typeLine(color(BRIGHT_PURPLE, text));
    }

    public static void prompt(String text) {
        typeLine("\n" + color(BOLD + CYAN, "> " + text));
        typePrint(color(GOLD, "Your choice: "));
    }

    public static void section(String title) {
        String line = "────────────────────────────────────────";
        typeLine("\n" + color(GREEN, line));
        typeLine(color(BOLD + BRIGHT_GREEN, "  " + title.toUpperCase()));
        typeLine(color(GREEN, line));
    }

    private static void printTitle() {
        String art = """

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
        """;
        typeLine(color(BRIGHT_GREEN + BOLD, art));
        typeLine(color(PURPLE, "                 A TEXT-BASED SURVIVAL RPG"));
    }

    // ---------- Input and player status ----------

    private static void showInstructions() {
        section("How to play");
        story("Explore the forest, discover locations and collect useful items.");
        story("Your health starts at 100 HP. Some choices can hurt or heal you.");
        story("Your inventory shows the items you have collected.");
        info("You can type the full option or just its first letter.");
        info("For example: type 'west' or simply 'w'.");
        info("Choose carefully. The forest is not always friendly.");
    }

    public static String getChoice(String... options) {
        while (true) {
            String choice = input.nextLine().trim().toLowerCase();

            // Accept a one-letter shortcut only when it matches one option.
            String matchingOption = null;
            for (String option : options) {
                if (choice.equals(option)) return option;
                if (choice.length() == 1 && option.startsWith(choice)) {
                    if (matchingOption != null) {
                        matchingOption = null;
                        break;
                    }
                    matchingOption = option;
                }
            }
            if (matchingOption != null) return matchingOption;

            warning("Invalid choice. Try one of: " + String.join(", ", options));
            typePrint(color(GOLD, "Your choice: "));
        }
    }

    private static String healthColor() {
        if (health > 60) return BRIGHT_GREEN;
        if (health > 30) return GOLD;
        return BRIGHT_RED + BOLD;
    }

    public static void showStatus() {
        section("Player status");
        typeLine("  Health: " + color(healthColor(), health + "/100 HP"));
        typeLine("  Location: " + color(GREEN, "The Dark Forest"));
    }

    // ---------- Inventory ----------

    public static void addItem(String item) {
        inventory.add(item);
        success("[+] Item acquired: " + item);
    }

    public static boolean hasItem(String item) {
        return inventory.contains(item);
    }

    public static void showInventory() {
        typeLine("\n" + color(GOLD + BOLD, "  INVENTORY"));
        typeLine(color(GRAY, "  ┌──────────────────────────────────────┐"));
        if (inventory.isEmpty()) {
            typeLine(color(GRAY, "  │ ") + color(DIM, "Your inventory is empty.") + color(GRAY, "                 │"));
        } else {
            for (int i = 0; i < inventory.size(); i++) {
                String item = inventory.get(i);
                String itemColor = item.equals("The Ruby Skull") ? BRIGHT_PURPLE
                        : (item.contains("tonic") || item.contains("herbs") ? BRIGHT_GREEN : GOLD);
                typeLine(color(GRAY, "  │ ") + color(itemColor, (i + 1) + ". " + item));
            }
        }
        typeLine(color(GRAY, "  └──────────────────────────────────────┘"));
    }

    // ---------- Random loot ----------

    private static void randomLootEncounter() {
        if (random.nextInt(100) >= 35) return;

        String[] commonLoot = {"Wild berries", "Old coin", "Healing herbs", "Small flask of water", "Rusty key"};
        String[] rareLoot = {"Silver pendant", "Strange black feather", "Ancient talisman"};

        int roll = random.nextInt(100);
        String found = roll < 85
                ? commonLoot[random.nextInt(commonLoot.length)]
                : rareLoot[random.nextInt(rareLoot.length)];

        warning("\nYou notice something half-buried beneath the leaves...");
        addItem(found);
        if (found.equals("Healing herbs")) {
            info("The herbs smell sharp and medicinal. They might be useful later.");
        } else if (found.equals("Rusty key")) {
            info("A small key, worn by time. Somewhere, it may still fit a lock.");
        } else if (found.equals("Ancient talisman")) {
            occult("It feels strangely warm against your skin.");
        }
    }

    // ---------- Occult storyline ----------

    private static void occultEncounter() {
        if (skullEncountered) return;
        skullEncountered = true;

        section("Something stirs in the forest");
        occult("The trees grow unnaturally still.");
        occult("Even the insects fall silent. A faint red light pulses between the roots of an old tree.");
        story("You kneel and uncover a human skull. A deep crimson ruby is embedded in its forehead.");
        occult("The stone seems to move, although you know it cannot.");
        occult("\nFor a moment, you hear a voice inside your head:");
        typeLine(color(BRIGHT_PURPLE + BOLD, "  \"At last. You have found your way back.\""));
        story("You try to leave the skull where it is. Your hand closes around it anyway.");
        addItem("The Ruby Skull");
        rubySkullInInventory = true;
        danger("A cold sensation spreads through your palm. Somewhere far away, a bell rings once.");
        occult("You get the unsettling feeling that something in the forest has noticed you.");
    }

    // ---------- Health and survival ----------

    public static void damage(int amount) {
        health -= amount;
        if (health < 0) health = 0;
        danger("You lost " + amount + " health.");
        typeLine("Health: " + color(healthColor(), health + "/100 HP"));
        if (health <= 0) die();
    }

    public static void heal(int amount) {
        int oldHealth = health;
        health = Math.min(100, health + amount);
        success("You recover " + (health - oldHealth) + " health. Current health: " + health + "/100 HP");
    }

    public static void die() {
        health = 0;
        alive = false;
        danger("You have died.");
    }

    // ---------- Story encounters ----------

    public static void cabin() {
        section("The cabin");
        story("You enter the cabin and find a friendly old man who offers you food and shelter.");
        success("You have survived the night.");
        story("The next morning, the old man gives you a map of the forest.");
        addItem("Map");
        addItem("Bread");
        exploreForest();
    }

    public static void forestEncounter() {
        section("Something in the bushes");
        story("You keep walking and hear something moving in the bushes.");
        prompt("Do you want to investigate or run away? (investigate/run)");
        String choice = getChoice("investigate", "run");

        if (choice.equals("investigate")) {
            story("You investigate the bushes. A small bear emerges, startled by your presence.");
            success("You back away slowly and survive the encounter.");
            prompt("Do you want to build a fire or rest in the open? (fire/rest)");
            choice = getChoice("fire", "rest");
            if (choice.equals("fire")) {
                success("You build a fire and keep warm through the night.");
                story("You wake up feeling refreshed.");
            } else {
                warning("You rest in the open. The cold night leaves you weak.");
                damage(20);
            }
        } else {
            danger("You run away, trip over a root and injure yourself.");
            damage(30);
        }

        if (alive) exploreForest();
    }

    // ---------- Exploration ----------

    public static void exploreForest() {
        occultEncounter();
        boolean exploring = true;

        while (alive && exploring) {
            section("The Dark Forest");
            showStatus();
            showInventory();
            prompt("Which direction do you want to go? (north/south/east/west)");
            String direction = getChoice("north", "south", "east", "west");
            exploreDirection(direction);

            if (alive) {
                randomLootEncounter();
                if (!alive) break;
                prompt("Do you want to continue exploring? (yes/no)");
                if (getChoice("yes", "no").equals("no")) exploring = false;
            }
        }
    }

    public static void exploreDirection(String direction) {
        if (direction.equals("north")) {
            section("The waterfall");
            story("You head north and find a beautiful waterfall.");
            story("You dive into the water and discover a locked chest beneath the surface.");
            if (!hasItem("Locked Chest")) addItem("Locked Chest");
            else info("You have already taken the chest.");

        } else if (direction.equals("south")) {
            section("The hidden cave");
            story("You head south and find a hidden cave.");
            story("Ancient drawings cover the walls. One depicts a skull crowned with a red stone.");
            if (rubySkullInInventory) {
                occult("The ruby in your skull begins to glow. The drawing shows the same object.");
            }

        } else if (direction.equals("east")) {
            section("The wildflower field");
            story("You head east and come across a field of wildflowers.");
            success("For a moment, the forest seems almost peaceful.");

        } else if (direction.equals("west")) {
            village();
        }
    }

    // ---------- Village hub ----------

    public static void village() {
        section("Greyhaven");
        story("You follow a narrow trail west and reach a small village surrounded by a crooked wooden fence.");
        story("Smoke rises from a few chimneys, but nobody seems surprised to see you.");
        typeLine(color(GOLD + BOLD, "  GREYHAVEN"));

        boolean inVillage = true;
        while (alive && inVillage) {
            typeLine("\n" + color(GREEN, "  ┌──────────────────────────────────────┐"));
            typeLine(color(GREEN, "  │") + "  " + color(BOLD + WHITE, "VILLAGE MENU") + color(GREEN, "                         │"));
            typeLine(color(GREEN, "  ├──────────────────────────────────────┤"));
            typeLine(color(CYAN, "  │  1.") + " Visit the inn " + color(GRAY, "(rest)"));
            typeLine(color(CYAN, "  │  2.") + " Speak to the villagers");
            typeLine(color(CYAN, "  │  3.") + " Visit the trader");
            typeLine(color(CYAN, "  │  4.") + " Check inventory");
            typeLine(color(CYAN, "  │  5.") + " Leave the village");
            typeLine(color(GREEN, "  └──────────────────────────────────────┘"));
            prompt("What do you want to do? (1-5)");
            String choice = getChoice("1", "2", "3", "4", "5");

            switch (choice) {
                case "1" -> {
                    story("The innkeeper offers you a room. You wake later, feeling somewhat restored.");
                    heal(25);
                }
                case "2" -> {
                    if (rubySkullInInventory) {
                        story("A woman watches the ruby skull at your side.");
                        occult("\"Cover that thing,\" she whispers. \"Greyhaven was built to keep what is in the forest out.\"");
                        warning("An old man adds: \"If it has started calling to you, the old boundary is broken.\"");
                    } else {
                        warning("\"Don't follow red lights between the trees,\" she says. \"And never answer a voice that knows your name.\"");
                    }
                }
                case "3" -> trader();
                case "4" -> showInventory();
                case "5" -> {
                    story("You leave Greyhaven and return to the forest.");
                    inVillage = false;
                }
            }
        }
    }

    private static void trader() {
        section("The trader");
        story("The trader lays out a few supplies.");
        info("1. Buy a small healing tonic (requires Old coin)");
        info("2. Return");
        prompt("What do you want to do? (1-2)");
        String choice = getChoice("1", "2");
        if (choice.equals("1")) {
            if (hasItem("Old coin")) {
                inventory.remove("Old coin");
                addItem("Healing tonic");
                warning("The trader refuses to meet your eyes as he takes the coin.");
            } else {
                warning("\"No coin, no trade,\" the trader says.");
            }
        }
    }
}
