package com.bananaquiz.engine;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// scores.txt lines: name:score:tries:mode
// kept simple so it runs with no db
/** Appends every game to scores.txt and ranks the best one per player.
 */
public class Board {

	static String file() {
		String home = System.getProperty("user.home");
		java.io.File d = new java.io.File(home, ".bananaquiz");
		d.mkdirs();
		return new java.io.File(d, "scores.txt").getAbsolutePath();
	}

	/** One saved game.
	 */
	public static class Row {
		/** Player name.
		 */
		public String name;
		/** Correct answers in that game.
		 */
		public int score;
		/** Answers plus timeouts in that game.
		 */
		public int tries;
		/** Quiz mode that produced the game.
		 */
		public String mode;
		/** Score of this player's most recent game, their live run while playing.
		 */
		public int current;

		/** Creates a row whose current score equals its best score.
		 * @param name player name
		 * @param score correct answers
		 * @param tries answers plus timeouts
		 * @param mode quiz mode
		 */
		public Row(String name, int score, int tries, String mode) {
			this(name, score, tries, mode, score);
		}

		/** @param name player name
		 * @param score best number of correct answers
		 * @param tries tries in the best game
		 * @param mode quiz mode
		 * @param current score of the latest saved game
		 */
		public Row(String name, int score, int tries, String mode, int current) {
			this.name = name;
			this.score = score;
			this.tries = tries;
			this.mode = mode;
			this.current = current;
		}
	}

	/** Appends one game; bad writes are logged and ignored.
	 * @param name player name
	 * @param score correct answers
	 * @param tries answers plus timeouts
	 * @param mode quiz mode
	 */
	public static void save(String name, int score, int tries, String mode) {
		String line = name + ":" + score + ":" + tries + ":" + mode + "\n";
		try {
			Files.write(Paths.get(file()), line.getBytes("UTF-8"),
					StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (Exception e) {
			System.out.println("could not save score");
		}
	}

	/** Ranks the best game per player, highest score then fewest tries.
	 * @param n maximum rows to return
	 * @return ranked rows, empty when the file has none
	 */
	public static List<Row> top(int n) {
		List<Row> rows = new ArrayList<Row>();
		Map<String, Integer> latest = new HashMap<String, Integer>();
		try {
			if (!Files.exists(Paths.get(file()))) {
				return rows;
			}
			for (String line : Files.readAllLines(Paths.get(file()))) {
				// one bad line should not kill the whole board
				try {
					String[] p = line.split(":");
					if (p.length >= 4) {
						int score = Integer.parseInt(p[1]);
						rows.add(new Row(p[0], score, Integer.parseInt(p[2]), p[3], score));
						// lines are appended, so the last one is the live run
						latest.put(p[0], score);
					}
				} catch (Exception badLine) {
					System.out.println("skipping bad score line: " + line);
				}
			}
		} catch (Exception e) {
			System.out.println("bad scores file");
		}
		Collections.sort(rows, new java.util.Comparator<Row>() {
			public int compare(Row a, Row b) {
				if (b.score != a.score) {
					return b.score - a.score;
				}
				return a.tries - b.tries;
			}
		});
		// one entry per player: the sort already puts each player's best
		// game first, so keep the first row seen for a name and drop the
		// rest. the file still keeps every game played
		java.util.LinkedHashMap<String, Row> best = new java.util.LinkedHashMap<String, Row>();
		for (Row r : rows) {
			if (!best.containsKey(r.name)) {
				best.put(r.name, r);
			}
		}
		rows = new ArrayList<Row>(best.values());
		for (Row r : rows) {
			if (latest.containsKey(r.name)) {
				r.current = latest.get(r.name);
			}
		}
		if (rows.size() > n) {
			return rows.subList(0, n);
		}
		return rows;
	}
}
