package use_case.finish_round;

/**
 * The Output Boundary for the FinishRound use case
 */
public interface FinishRoundOutputBoundary {
    /**
     * Prepares the success view for the FinishRound use case
     * @param outputData the output data
     */
    void prepareSuccessView(FinishRoundOutputData outputData);
}
