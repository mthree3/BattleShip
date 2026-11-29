// Entry point for the BattleShip console game.
public class Main {
    public static void main(String[] args) {
        String name = IO.readln("Enter your name: ").trim();
        if (name.isEmpty()) {
            name = "Player 1";
        }

        Game game = new Game(name);
        game.start();
    }
}