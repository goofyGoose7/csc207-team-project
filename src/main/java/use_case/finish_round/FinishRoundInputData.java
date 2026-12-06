package use_case.finish_round;

/**
 * the input data for the finish round use case
 */
public class FinishRoundInputData {
    private final String username;
    private final String correctAnswer;

    public FinishRoundInputData(String username, String correctAnswer){
        this.username = username;
        this.correctAnswer = correctAnswer;
    }

    public String getUsername() { return username; }

    public String getCorrectAnswer() { return correctAnswer; }
}
