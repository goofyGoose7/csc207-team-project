package interface_adapter.game_flow;

/**
 * Mediator for the flow of the game.
 * Screens and presenters report what happened here instead of calling each other's controllers.
 */
public interface GameMediator {
    /**
     * The player wants to play a round (Play or Play Again).
     */
    void playRequested();

    /**
     * The current round was won or lost.
     * @param correctCity the name of the city the player was guessing
     */
    void roundFinished(String correctCity);

    /**
     * The player wants to see their stats.
     */
    void statsRequested();

    /**
     * The player is done looking at their stats.
     */
    void statsClosed();

    /**
     * The player wants to go to the main menu.
     */
    void menuRequested();
}
