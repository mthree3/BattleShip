import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Computer-controlled player that places ships at random and selects valid target coordinates.
public class ComputerPlayer extends Player {
    // Valid ship orientations.
    private static final char[] ORIENTATIONS = {'H', 'V'};

    // Four orthogonal neighbor offsets: up, down, left, right.
    private static final int[][] DIRECTIONS = {
        {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };

    private final Random random = new Random();

    // Creates a computer player with the given display name and an empty Board.
    public ComputerPlayer(String name) {
        super(name);
    }

    // Randomly places every ship in Board.SHIPS onto the computer's own ocean board.
    @Override
    public void placeFleet() {
        Board ownBoard = getBoard();

        for (char ship : Board.SHIPS) {
            boolean placed = false;

            // Keep trying random coordinates and orientations until placement succeeds.
            while (!placed) {
                char orientation = ORIENTATIONS[random.nextInt(ORIENTATIONS.length)];
                int row = random.nextInt(Board.ROWS);
                int col = random.nextInt(Board.COLS);

                // Board.placeShip checks grid bounds, overlaps, and adjacent ships.
                placed = ownBoard.placeShip(ship, orientation, row, col);
            }
        }

        IO.println(getName() + " has placed its fleet.");
    }

    // Chooses a valid [row, col] coordinate to fire at, prioritizing cells next to hits.
    @Override
    public int[] chooseShot(Board opponentBoard) {
        List<int[]> priorityTargets = new ArrayList<>();
        List<int[]> fallbackTargets = new ArrayList<>();

        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                char cell = opponentBoard.getTargetCell(r, c);

                // Skip cells that have already been hit or missed.
                if (cell == Board.HIT || cell == Board.MISS) {
                    continue;
                }

                fallbackTargets.add(new int[]{r, c});

                // Favor untargeted squares immediately adjacent to an existing HIT.
                if (isAdjacentToHit(opponentBoard, r, c)) {
                    priorityTargets.add(new int[]{r, c});
                }
            }
        }

        if (!priorityTargets.isEmpty()) {
            return priorityTargets.get(random.nextInt(priorityTargets.size()));
        }

        return fallbackTargets.get(random.nextInt(fallbackTargets.size()));
    }

    // Checks whether (row, col) is orthogonally adjacent to a cell marked Board.HIT.
    private boolean isAdjacentToHit(Board opponentBoard, int row, int col) {
        for (int[] dir : DIRECTIONS) {
            int nr = row + dir[0];
            int nc = col + dir[1];

            if (nr >= 0 && nr < Board.ROWS && nc >= 0 && nc < Board.COLS) {
                if (opponentBoard.getTargetCell(nr, nc) == Board.HIT) {
                    return true;
                }
            }
        }
        return false;
    }
}