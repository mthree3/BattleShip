// Human-controlled player that reads ship placements and shot coordinates from console input
public class HumanPlayer extends Player {
    // Creates a human player with the given display name and an empty Board.
    public HumanPlayer(String name) {
        super(name);
    }

    // Prompts the player to place every ship in Board.SHIPS onto their own ocean board.
    @Override 
    public void placeFleet() {
        Board ownBoard = getBoard();

        for (char ship : Board.SHIPS) {
            boolean placed = false;

            while (!placed) {
                // Show the player's current target and ocean grids before each ship placement.
                ownBoard.displayMenu(getName());
                IO.println(getName() + ", place your " + Board.getShipName(ship)
                        + " (Length: " + Board.getShipLength(ship) + ")");

                char orientation = promptOrientation();
                int row = promptRow("Enter starting row (A-J): ");
                int col = promptCol("Enter starting column (1-10): ");

                // Attempt placement; Board checks bounds, overlaps, and adjacent neighbors.
                placed = ownBoard.placeShip(ship, orientation, row, col);
                if (!placed) {
                    IO.println("Invalid placement! Ships cannot overlap, touch each other, or go out of bounds.");
                    IO.println("Try again.\n");
                }
            }

            IO.println("\nShip placed successfully!\n");
        }
    }

    // Prompts the human player for a valid [row, col] coordinate to fire at opponentBoard.
    @Override
    public int[] chooseShot(Board opponentBoard) {
        while (true) {
            int row = promptRow("Enter target row (A-J): ");
            int col = promptCol("Enter target column (1-10): ");

            // Reject cells already marked as hit or miss on this player's target view.
            char existing = opponentBoard.getTargetCell(row, col);
            if (existing == Board.HIT || existing == Board.MISS) {
                IO.println("You have already fired at this location! Try again.");
                continue;
            }

            return new int[]{row, col};
        }
    }

    // Reads and validates ship orientation ('H' or 'V').
    private char promptOrientation() {
        while (true) {
            String input = IO.readln("Enter orientation (H or V): ").trim().toUpperCase();
            if (input.equals("H") || input.equals("V")) {
                return input.charAt(0);
            }
            IO.println("Invalid orientation. Please enter H or V.");
        }
    }

    // Reads a row letter (A-J) and converts it to a 0-based row index (0-9).
    private int promptRow(String message) {
        while (true) {
            String input = IO.readln(message).trim().toUpperCase();
            if (input.length() == 1) {
                char ch = input.charAt(0);
                if (ch >= 'A' && ch <= 'J') {
                    return ch - 'A';
                }
            }
            IO.println("Invalid row input. Please enter a letter between A and J.");
        }
    }

    // Reads a column number (1-10) and converts it to a 0-based column index (0-9).
    private int promptCol(String message) {
        while (true) {
            String input = IO.readln(message).trim();
            try {
                int colNumber = Integer.parseInt(input);
                if (colNumber >= 1 && colNumber <= Board.COLS) {
                    return colNumber - 1;
                }
                IO.println("Out of range! Please enter a number between 1 and 10.");
            } catch (NumberFormatException e) {
                IO.println("Invalid column input. Please enter a number between 1 and 10.");
            }
        }
    }
}