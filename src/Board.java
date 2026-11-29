public class Board {
    // Declaring the board variables
    public static final int ROWS = 10;
    public static final int COLS = 10;
    public static final char EMPTY = '.';

    // Hit and miss values
    public static final char HIT = 'X';
    public static final char MISS = 'O';

    // Declaring the ships
    public static final char CARRIER = 'C';
    public static final char BATTLESHIP = 'B';
    public static final char DESTROYER = 'D';
    public static final char SUBMARINE = 'S';
    public static final char PATROL = 'P';
    public static final char[] SHIPS = {CARRIER, BATTLESHIP, DESTROYER, SUBMARINE, PATROL};

    private final char[][] ocean = new char[ROWS][COLS]; 
    private final char[][] target = new char[ROWS][COLS];

    public char getTargetCell(int row, int col) {
        return target[row][col];
    }
    
    public Board() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                ocean[r][c] = EMPTY;
                target[r][c] = EMPTY;
            }
        }
    }

    // Helper method to get the length of each ship
    public static int getShipLength(char ship) {
        return switch (ship) {
            case CARRIER -> 5;
            case BATTLESHIP -> 4;
            case DESTROYER, SUBMARINE -> 3;
            case PATROL -> 2;
            default -> 0;
        };
    }

    // Helper method to get the name of each ship
    public static String getShipName(char ship) {
        return switch (ship) {
            case CARRIER -> "Carrier";
            case BATTLESHIP -> "Battleship";
            case DESTROYER -> "Destroyer";
            case SUBMARINE -> "Submarine";
            case PATROL -> "Patrol Boat";
            default -> "Ship";
        };
    }

    // Validates ship placement on the board - returns true if valid, false otherwise
    public boolean isValidPlacement(char ship, char orientation, int row, int col) {
        int shipLen = getShipLength(ship);
        if (shipLen == 0) {
            return false;
        }

        // Check if the ship goes past the grid edges
        switch (orientation) {
            case 'H' -> {
                if (col < 0 || col + shipLen > COLS || row < 0 || row >= ROWS) {
                    return false;
                }
            }
            case 'V' -> {
                if (row < 0 || row + shipLen > ROWS || col < 0 || col >= COLS) {
                    return false;
                }
            }
            default -> {
                return false;
            }
        }

        // Check for overlaps and touching neighbors (horizontally, vertically and diagonally)
        for (int i = 0; i < shipLen; i++) {
            int r = (orientation == 'V') ? row + i : row;
            int c = (orientation == 'H') ? col + i : col;

            for (int dr = -1; dr <= 1; dr++) {
                for (int dc = -1; dc <= 1; dc++) {
                    int nr = r + dr;
                    int nc = c + dc;
                    if (nr >= 0 && nr < ROWS && nc >= 0 && nc < COLS) {
                        if (ocean[nr][nc] != EMPTY) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    // Implementation for placing ships on the oceanBoard
    public boolean placeShip(char ship, char orientation, int row, int col) {
        // Validate placement before modifying the board
        if (!isValidPlacement(ship, orientation, row, col)) {
            return false;
        }
        int shipLength = getShipLength(ship);

        // Place the ship on the board based on orientation
        for (int i = 0; i < shipLength; i++) {
            int r = (orientation == 'V') ? row + i : row;
            int c = (orientation == 'H') ? col + i : col;
            ocean[r][c] = ship;
        }
        return true;
    }

    // Function to fire a shot at the opponent's ocean board while updating the current player's target board
    public String fireAt(Board opponentBoard, int row, int col) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return "OUT_OF_BOUNDS";
        }
        if (opponentBoard.ocean[row][col] == HIT || opponentBoard.ocean[row][col] == MISS) {
            return "DUPLICATE";
        }
        if (opponentBoard.ocean[row][col] == EMPTY) {
            opponentBoard.ocean[row][col] = MISS;
            target[row][col] = MISS;
            return "MISS";
        }

        char hitShip = opponentBoard.ocean[row][col];
        opponentBoard.ocean[row][col] = HIT;
        target[row][col] = HIT;
        if (opponentBoard.isShipSunk(hitShip)) {
            return "SUNK:" + hitShip;
        }
        return "HIT";
    }

    public boolean isShipSunk(char ship) {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (ocean[r][c] == ship) {
                    return false; // Ship is still afloat
                }
            }
        }
        return true; // Ship is sunk
    }

    public boolean allShipsSunk() {
        for (char ship : SHIPS) {
            if (!isShipSunk(ship)) {
                return false;
            }
        }
        return true;
    }

    public void displayMenu(String playerLabel) {
        IO.println("\n------------------------ Battle Ship -------------------------\n");
        IO.println("                          " + playerLabel + "                                  \n");
        IO.println("      Target Board:                        Ocean Board:");
        IO.println();
        IO.println("   1 2 3 4 5 6 7 8 9 10                 1 2 3 4 5 6 7 8 9 10");

        for (int r = 0; r < ROWS; r++) {
            IO.print(" ");
            IO.print(getRowString(target, r));
            IO.print("                ");
            IO.println(getRowString(ocean, r));
        }

        IO.println("\n---------------------------------------------------------------\n");
    }

    private String getRowString(char[][] grid, int r) {
        StringBuilder sb = new StringBuilder();
        char rowLetter = (char) ('A' + r);
        sb.append(rowLetter).append(" ");
        for (int c = 0; c < COLS; c++) {
            if (c == COLS - 1) {
                sb.append(grid[r][c]);
            } else {
                sb.append(grid[r][c]).append(" ");
            }
        }
        return sb.toString();
    }
}
