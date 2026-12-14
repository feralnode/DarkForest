public class alive {

    public alive() {
        if (DarkForest.alive) {
            System.out.println("\nYou survived this part of your journey.");
        } else {
            System.out.println("\nGame over.");
        }

        System.out.println("\nFinal health: " + DarkForest.health);
        DarkForest.showInventory();
        System.out.println("\nRespawn? yes/no");

        String choice = DarkForest.getChoice("yes", "no");
        if (choice.equals("no")) {
            DarkForest.playing = false;
        }
    }
}
