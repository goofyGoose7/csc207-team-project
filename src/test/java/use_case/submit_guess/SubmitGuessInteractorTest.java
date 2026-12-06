package use_case.submit_guess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.AnswerCity;
import entity.City;
import entity.GuessResult;
import entity.Round;
import entity.RoundStatus;
import use_case.MapImageProvider;

class SubmitGuessInteractorTest {

  // ---- Fakes -------------------------------------------------------------

  private static class FakeDataAccess implements SubmitGuessDataAccessInterface {
    private final Map<String, City> cities = new HashMap<>();
    private Round currentRound;
    int saveCount;

    void add(String key, City city) { cities.put(key, city); }

    void setCurrentRound(Round round) { this.currentRound = round; } // seeding, not counted as a save

    @Override
    public City findCityByName(String name) { return cities.get(name); }

    @Override
    public Round getCurrentRound() { return currentRound; }

    @Override
    public void saveRound(Round round) {
      this.currentRound = round;
      saveCount++;
    }
  }

  private static class RecordingPresenter implements SubmitGuessOutputBoundary {
    SubmitGuessOutputData success;
    String failure;
    int successCount;
    int failureCount;

    @Override
    public void prepareSuccessView(SubmitGuessOutputData outputData) {
      success = outputData;
      successCount++;
    }

    @Override
    public void prepareFailView(String message) {
      failure = message;
      failureCount++;
    }
  }

  private static class RecordingImageProvider implements MapImageProvider {
    final List<City> cities = new ArrayList<>();
    final List<Integer> zooms = new ArrayList<>();

    @Override
    public String getImageURL(City city, int zoom) {
      cities.add(city);
      zooms.add(zoom);
      return "test-url";
    }
  }

  // ---- Setup -------------------------------------------------------------

  private FakeDataAccess dataAccess;
  private RecordingPresenter presenter;
  private RecordingImageProvider imageProvider;
  private SubmitGuessInteractor interactor;
  private AnswerCity target;
  private Round round;

  @BeforeEach
  void setUp() {
    target = new AnswerCity("New York", "Statue of Liberty", 40.71, -74.0);
    dataAccess = new FakeDataAccess();
    dataAccess.add("new york", target);
    dataAccess.add("nyc", target);
    dataAccess.add("paris", new City("Paris", 48.86, 2.35));
    dataAccess.add("tokyo", new City("Tokyo", 35.68, 139.69));

    presenter = new RecordingPresenter();
    imageProvider = new RecordingImageProvider();
    interactor = new SubmitGuessInteractor(dataAccess, presenter, imageProvider);

    round = new Round(target);
    dataAccess.setCurrentRound(round);
  }

  private void guess(String text) {
    interactor.execute(new SubmitGuessInputData(text));
  }

  /** Names of the guesses in the last success output, in guess order. */
  private List<String> guessedNames() {
    List<String> names = new ArrayList<>();
    for (GuessResult result : presenter.success.getPreviouslyGuessed()) {
      names.add(result.getName());
    }
    return names;
  }

  /** Makes n distinct wrong guesses (none of them the target). */
  private void guessWrong(int n) {
    for (int i = 0; i < n; i++) {
      String name = "Wrong" + i;
      dataAccess.add(name.toLowerCase(), new City(name, i, i));
      guess(name);
    }
  }

  // ---- Success paths -----------------------------------------------------

  @Test
  void correctGuessWinsRound() {
    guess("New York");

    assertEquals(1, presenter.successCount);
    assertEquals(0, presenter.failureCount);
    assertTrue(presenter.success.isCorrectGuess());
    assertTrue(presenter.success.isRoundOver());
    assertEquals(RoundStatus.WON, round.getStatus());
    assertEquals(Round.MAX_ATTEMPTS - 1, presenter.success.getGuessesRemaining());
    assertTrue(guessedNames().contains("New York"));
    assertEquals("New York", presenter.success.getCorrectCityName());
    assertEquals("", presenter.success.getImageURL());
  }

  @Test
  void wrongGuessKeepsRoundGoing() {
    guess("Paris");

    assertEquals(1, presenter.successCount);
    assertFalse(presenter.success.isCorrectGuess());
    assertFalse(presenter.success.isRoundOver());
    assertEquals(RoundStatus.IN_PROGRESS, round.getStatus());
    assertEquals(Round.MAX_ATTEMPTS - 1, presenter.success.getGuessesRemaining());
    assertEquals("test-url", presenter.success.getImageURL());
  }

  @Test
  void wrongGuessRequestsImageOfTargetAtNextZoomStep() {
    guess("Paris");

    assertEquals(1, imageProvider.cities.size());
    assertSame(target, imageProvider.cities.get(0)); // the target, not the guessed city
    assertEquals(2, presenter.success.getZoomStep());
    assertEquals(presenter.success.getZoomStep(), imageProvider.zooms.get(0));
  }

  @Test
  void lastWrongGuessLosesRound() {
    guessWrong(Round.MAX_ATTEMPTS);

    assertEquals(Round.MAX_ATTEMPTS, presenter.successCount);
    assertEquals(0, presenter.failureCount);
    assertFalse(presenter.success.isCorrectGuess());
    assertTrue(presenter.success.isRoundOver());
    assertEquals(0, presenter.success.getGuessesRemaining());
    assertEquals("New York", presenter.success.getCorrectCityName());
    assertEquals(RoundStatus.LOST, round.getStatus());
  }

  @Test
  void correctGuessOnLastAttemptStillWins() {
    guessWrong(Round.MAX_ATTEMPTS - 1);
    guess("New York");

    assertTrue(presenter.success.isCorrectGuess());
    assertTrue(presenter.success.isRoundOver());
    assertEquals(0, presenter.success.getGuessesRemaining());
    assertEquals(RoundStatus.WON, round.getStatus());
  }

  @Test
  void previouslyGuessedKeepsGuessOrder() {
    guess("Paris");
    guess("Tokyo");

    assertEquals(List.of("Paris", "Tokyo"), guessedNames());
  }

  @Test
  void aliasWithWhitespaceAndCaseResolvesAndWins() {
    guess("  NYC ");

    assertEquals(1, presenter.successCount);
    assertTrue(presenter.success.isCorrectGuess());
    assertTrue(guessedNames().contains("New York"));
    assertEquals(RoundStatus.WON, round.getStatus());
  }

  @Test
  void successfulGuessSavesTheRound() {
    guess("Paris");

    assertTrue(dataAccess.saveCount >= 1);
    assertSame(round, dataAccess.getCurrentRound());
  }

  // ---- Failure paths -----------------------------------------------------

  @Test
  void duplicateGuessIsRejected() {
    guess("Paris");
    guess("Paris");

    assertEquals(1, presenter.successCount);
    assertEquals(1, presenter.failureCount);
    assertEquals("City already guessed", presenter.failure);
    assertEquals(1, round.attemptsUsed());
  }

  @Test
  void aliasAndCanonicalNameCountAsSameGuess() {
    round = new Round(new AnswerCity("Paris", "Eiffel Tower", 48.86, 2.35));
    dataAccess.setCurrentRound(round);

    guess("New York");
    guess("nyc");

    assertEquals("City already guessed", presenter.failure);
    assertEquals(1, round.attemptsUsed());
  }

  @Test
  void unknownCityIsRejected() {
    guess("Atlantis");

    assertEquals("No city found", presenter.failure);
    assertEquals(0, presenter.successCount);
    assertEquals(0, round.attemptsUsed());
  }

  @Test
  void emptyGuessIsRejected() {
    guess("   ");

    assertEquals("Guess box empty", presenter.failure);
    assertEquals(0, presenter.successCount);
    assertEquals(0, round.attemptsUsed());
  }

  @Test
  void guessAfterRoundOverIsRejected() {
    round.endRound(false);

    guess("Paris");

    assertEquals("Round over", presenter.failure);
    assertEquals(0, presenter.successCount);
    assertEquals(0, round.attemptsUsed());
    assertNull(presenter.success);
  }

  @Test
  void noCurrentRoundIsRejected() {
    dataAccess.setCurrentRound(null);

    guess("Paris");

    assertEquals(1, presenter.failureCount);
    assertEquals(0, presenter.successCount);
  }
}