package use_case.finish_round;

import entity.Player;

/**
 * The DAO interface for the FinishRound use case.
 */
public interface FinishRoundDataAccessInterface {
    /**
     * Updates the system to save the player's data
     * @param player the player whose data is being saved.
     */
    void save(Player player);

    /**
     * Gets the given user's Player object from the database by the username
     * @param username the username to search by
     * @return Player object for the given username
     */
    Player get(String username);
}
