// Orchestrates Battleship setup, mode selection, turn alternation, shot resolution, and win detection.
public class Game {
    public static final int MODE_SINGLE_PLAYER = 1;
    public static final int MODE_TWO_PLAYER = 2;

    private final Player player1;
    private final Player player2;
    private final boolean twoPlayerMode;

    // Creates a game in single-player mode (vs. Computer) or pass-and-play 2-player mode.
    public Game(int mode, String player1Name, String player2Name) {
        this.twoPlayerMode = (mode == MODE_TWO_PLAYER);
        this.player1 = new HumanPlayer(player1Name);

        if (twoPlayerMode) {
            this.player2 = new HumanPlayer(player2Name);
        } else {
            this.player2 = new ComputerPlayer("Computer");
        }
    }

    // Runs the full match from fleet placement through victory.
    public void start() {
        IO.println("\nWelcome to BattleShip!");

        // Phase 1: Players place their fleets. In 2-player mode, pause between turns to avoid screen peeking.
        player1.placeFleet();
        if (twoPlayerMode) {
            pauseForPass(player2.getName());
        }
        player2.placeFleet();

        boolean player1Turn = true;

        // Phase 2: Alternate turns until all ships of one player are sunk.
        while (true) {
            if (player1Turn) {
                takeHumanTurn(player1, player2);
                if (player2.getBoard().allShipsSunk()) {
                    IO.println("\nCongratulations, " + player1.getName() + "! You sank the entire enemy fleet and won!");
                    break;
                }
            } else {
                if (twoPlayerMode) {
                    pauseForPass(player2.getName());
                    takeHumanTurn(player2, player1);
                } else {
                    takeComputerTurn();
                }

                if (player1.getBoard().allShipsSunk()) {
                    IO.println("\nCongratulations, " + player2.getName() + "! You sank the entire enemy fleet and won!");
                    break;
                }
            }

            if (twoPlayerMode && player1Turn) {
                pauseForPass(player2.getName());
            } else if (twoPlayerMode && !player1Turn) {
                pauseForPass(player1.getName());
            }

            player1Turn = !player1Turn;
        }
    }

    // Executes a turn for any human player firing at the given opponent.
    private void takeHumanTurn(Player shooter, Player opponent) {
        shooter.getBoard().displayMenu(shooter.getName());
        IO.println(shooter.getName() + "'s turn to fire!");

        int[] coords = shooter.chooseShot(shooter.getBoard());
        int row = coords[0];
        int col = coords[1];

        String result = shooter.getBoard().fireAt(opponent.getBoard(), row, col);
        printShotResult(shooter.getName(), row, col, result);
    }

    // Selects the computer's shot, applies it to player 1's board, and reports the result.
    private void takeComputerTurn() {
        IO.println("\n" + player2.getName() + "'s turn...");

        int[] coords = player2.chooseShot(player2.getBoard());
        int row = coords[0];
        int col = coords[1];

        String result = player2.getBoard().fireAt(player1.getBoard(), row, col);
        printShotResult(player2.getName(), row, col, result);
    }

    // Pauses in pass-and-play mode so players can hand off the device without seeing each other's boards.
    private void pauseForPass(String nextPlayerName) {
        IO.println("\nPass the device to " + nextPlayerName + ".");
        IO.readln("Press Enter when ready...");
    }

    // Formats and prints human-readable feedback for a shot at (row, col).
    private void printShotResult(String shooterName, int row, int col, String result) {
        String square = formatCoordinate(row, col);

        if (result.equals("MISS")) {
            IO.println(shooterName + " fired at " + square + " -> Miss!");
        } else if (result.equals("HIT")) {
            IO.println(shooterName + " fired at " + square + " -> Hit!");
        } else if (result.startsWith("SUNK:")) {
            char shipSymbol = result.charAt(result.length() - 1);
            String shipName = Board.getShipName(shipSymbol);
            IO.println(shooterName + " fired at " + square + " -> Hit and sunk the " + shipName + "!");
        } else {
            IO.println(shooterName + " fired at " + square + " -> " + result);
        }
    }

    // Converts 0-based (row, col) indices into standard board notation like A1 or J10.
    private String formatCoordinate(int row, int col) {
        char rowChar = (char) ('A' + row);
        int colNumber = col + 1;
        return "" + rowChar + colNumber;
    }
}