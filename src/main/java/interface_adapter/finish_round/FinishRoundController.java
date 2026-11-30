package interface_adapter.finish_round;

import entity.Player;
import entity.Round;
import use_case.finish_round.FinishRoundInputBoundary;
import use_case.finish_round.FinishRoundInputData;

/**
 * Controller for the Finish Round use case.
 */
public class FinishRoundController {
    private final FinishRoundInputBoundary finishRoundUseCaseInteractor;

    public FinishRoundController(FinishRoundInputBoundary finishRoundUseCaseInteractor){
        this.finishRoundUseCaseInteractor = finishRoundUseCaseInteractor;
    }

    /**
     * Executes the Finish Round Use case
     * @param username the username for the user
     * @param round the round that just ended
     */
    public void execute(String username, Round round){
        final FinishRoundInputData finishRoundInputData = new FinishRoundInputData(username, round);
        finishRoundUseCaseInteractor.execute(finishRoundInputData);
    }
}
