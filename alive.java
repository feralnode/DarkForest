public class alive {

    public alive() {
        DarkForest.typeLine();
        if (DarkForest.alive) {
            DarkForest.success("You survived this part of your journey.");
        } else {
            DarkForest.danger("GAME OVER");
        }

        DarkForest.section("Run summary");
        DarkForest.typeLine("Final health: " + DarkForest.color(DarkForest.BRIGHT_GREEN, DarkForest.health + "/100 HP"));
        DarkForest.showInventory();
        DarkForest.prompt("Respawn? (yes/no)");

        String choice = DarkForest.getChoice("yes", "no");
        if (choice.equals("no")) {
            DarkForest.playing = false;
        }
    }
}
