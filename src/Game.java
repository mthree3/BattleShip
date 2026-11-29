// Orchestrates Battleship setup, turn alternation, shot resolution, and win detection.
public class Game {
    private final Player human;
    private final Player computer;

    // Creates a game between a human player and a computer opponent.
    public Game(String humanName) {
        this.human = new HumanPlayer(humanName);
        this.computer = new ComputerPlayer("Computer");
    }

    // Runs the full match from fleet placement through victory.
    public void start() {
        IO.println("Welcome to BattleShip!");

        // Phase 1: Both players place their fleets on their own ocean boards.
        human.placeFleet();
        computer.placeFleet();

        boolean humanTurn = true;

        // Phase 2: Alternate turns until all ships of one player are sunk.
        while (true) {
            if (humanTurn) {
                takeHumanTurn();
                if (computer.getBoard().allShipsSunk()) {
                    IO.println("\nCongratulations, " + human.getName() + "! You sank the entire enemy fleet and won!");
                    break;
                }
            } else {
                takeComputerTurn();
                if (human.getBoard().allShipsSunk()) {
                    IO.println("\nGame over! " + computer.getName() + " sank your entire fleet.");
                    break;
                }
            }

            humanTurn = !humanTurn;
        }
    }

    // Displays the human's boards, reads a shot, applies it to the computer's board, and reports the result.
    private void takeHumanTurn() {
        human.getBoard().displayMenu(human.getName());
        IO.println(human.getName() + "'s turn to fire!");

        int[] coords = human.chooseShot(human.getBoard());
        int row = coords[0];
        int col = coords[1];

        String result = human.getBoard().fireAt(computer.getBoard(), row, col);
        printShotResult(human.getName(), row, col, result);
    }

    // Selects the computer's shot, applies it to the human's board, and reports the result.
    private void takeComputerTurn() {
        IO.println("\n" + computer.getName() + "'s turn...");

        int[] coords = computer.chooseShot(computer.getBoard());
        int row = coords[0];
        int col = coords[1];

        String result = computer.getBoard().fireAt(human.getBoard(), row, col);
        printShotResult(computer.getName(), row, col, result);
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