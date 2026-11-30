package use_case.finish_round;

/**
 * Input Boundary for the FinishRound use case.
 */
public interface FinishRoundInputBoundary {
    /**
     * Executes the FinishRound use case.
     * @param inputData the input data
     */
    void execute(FinishRoundInputData inputData);
}
