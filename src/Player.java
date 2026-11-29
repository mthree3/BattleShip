public abstract class Player {
    private final String name;
    private final Board board;

    protected Player(String name) {
        this.name = name;
        this.board = new Board();
    }

    public String getName() {
        return name;
    }

    public Board getBoard() {
        return board;
    }

    public abstract void placeFleet();

    public abstract int[] chooseShot(Board opponentBoard);
}