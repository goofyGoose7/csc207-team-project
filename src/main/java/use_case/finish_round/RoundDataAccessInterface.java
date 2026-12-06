package use_case.finish_round;

import entity.Round;

/**
 * DAO interface for access to the current round of the game
 */
public interface RoundDataAccessInterface {
  /**
   * gets the current round of the game
   * @return the current Round, or null if no round has been started
   */
  Round getCurrentRound();
}