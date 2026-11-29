// Entry point for selecting game mode and starting BattleShip.
public class Main {
    public static void main(String[] args) {
        int mode = resolveMode(args);

        String player1Name = promptName("Enter Player 1 name: ", "Player 1");
        String player2Name = "Computer";

        if (mode == Game.MODE_TWO_PLAYER) {
            player2Name = promptName("Enter Player 2 name: ", "Player 2");
        }

        Game game = new Game(mode, player1Name, player2Name);
        game.start();
    }

    // Checks command-line flags first, falling back to the interactive menu if needed.
    private static int resolveMode(String[] args) {
        if (args == null || args.length == 0) {
            return promptMode();
        }

        for (String arg : args) {
            if ("--ai".equals(arg)) {
                return Game.MODE_SINGLE_PLAYER;
            }
            if ("--2p".equals(arg)) {
                return Game.MODE_TWO_PLAYER;
            }
        }

        IO.println("Unrecognized option. Falling back to mode menu.\n");
        return promptMode();
    }

    // Prompts the user to choose between Single Player (1) and Pass-and-Play 2 Player (2).
    private static int promptMode() {
        while (true) {
            IO.println("Select game mode:");
            IO.println("1. Single Player (vs. Computer)");
            IO.println("2. Pass and Play (2 Players)");
            String input = IO.readln("Enter choice (1 or 2): ").trim();

            if (input.equals("1")) {
                return Game.MODE_SINGLE_PLAYER;
            }
            if (input.equals("2")) {
                return Game.MODE_TWO_PLAYER;
            }
            IO.println("Invalid choice. Please enter 1 or 2.\n");
        }
    }

    // Reads a non-empty player name, falling back to defaultName if left blank.
    private static String promptName(String prompt, String defaultName) {
        String name = IO.readln(prompt).trim();
        return name.isEmpty() ? defaultName : name;
    }
}