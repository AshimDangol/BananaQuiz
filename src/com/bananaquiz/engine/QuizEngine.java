package com.bananaquiz.engine;

// keeps score and talks to BananaFetch for each question
// structure follows GameEngine from the TomatoFull example (Marc Conrad, unit BREO site)
/** Keeps the score and hands each question to the GUI.
 */
public class QuizEngine {

	BananaFetch banana = new BananaFetch();

	/** Answer for the current question.
	 */
	public int bananaSolution = -1;
	/** Whether the current question used the offline fallback.
	 */
	public boolean bananaOffline = false;

	/** Correct answers so far.
	 */
	public int score = 0;
	int tries = 0;
	String player = null;

	/** Creates an engine for one player.
	 * @param player name shown on the score label
	 */
	public QuizEngine(String player) {
		this.player = player;
	}

	// background thread only, does not touch the public fields,
	// the result goes back through acceptBanana on the UI thread
	/** Fetches on a background thread without touching game state.
	 * @return the fetched puzzle
	 */
	public BananaFetch.Question fetchBanana() {
		return banana.fetch();
	}

	// UI thread only, swaps in a finished fetch, returns false if it
	// was null so the caller can bail before starting the timer
	/** Commits a finished fetch on the UI thread.
	 * @param q fetched puzzle, may be null
	 * @return false when there was no puzzle to commit
	 */
	public boolean acceptBanana(BananaFetch.Question q) {
		if (q == null) {
			return false;
		}
		banana.commit(q);
		bananaSolution = q.solution;
		bananaOffline = q.offline;
		return true;
	}

	// fetch and commit in one go, kept for tests
	/** Fetches and commits in one go, used by the headless tests.
	 * @return false when no question loaded
	 */
	public boolean nextBanana() {
		return acceptBanana(banana.fetch());
	}

	/** @return the current puzzle picture
	 */
	public java.awt.image.BufferedImage getBananaImage() {
		return banana.image;
	}

	/** Scores one answer.
	 * @param guess digit 0-9
	 * @return true when the guess was correct
	 */
	public boolean checkBanana(int guess) {
		tries++;
		if (guess == bananaSolution) {
			score++;
			return true;
		}
		return false;
	}

	// timeout counts as a miss with no point
	/** Counts a timeout as a try with no point.
	 */
	public void miss() {
		tries++;
	}

	/** @return the player name
	 */
	public String getPlayer() {
		return player;
	}

	/** @return correct answers so far
	 */
	public int getScore() {
		return score;
	}

	/** @return answers plus timeouts so far
	 */
	public int getTries() {
		return tries;
	}
}
