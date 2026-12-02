package com.bananaquiz.peripherals;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

import com.bananaquiz.engine.Board;

// scores table on its own so the leaderboard window and the live panel in
// the quiz can share it. everyone gets the same full ranked list
/** Leaderboard table shared by the standalone window and the in-quiz panel.
 */
public class BoardPanel extends JPanel {

	private static final long serialVersionUID = 1L;

	static final String[] COLS = { "#", "name", "score", "current", "tries", "mode" };
	static final int REFRESH_MS = 5000;

	/** Ranked score table. */
	JTable table = new JTable();
	/** Five-second refresh timer. */
	Timer live = null;

	/** Builds the table and loads the current scores.
	 */
	public BoardPanel() {
		super(new BorderLayout());
		table.setRowHeight(26);
		table.setFont(Theme.bodyFont(java.awt.Font.PLAIN));
		table.setForeground(Theme.TEXT);
		table.getTableHeader().setFont(Theme.smallFont(java.awt.Font.BOLD));
		table.getTableHeader().setBackground(Theme.CARD_BORDER);
		table.getTableHeader().setForeground(Theme.TEXT);
		table.setFillsViewportHeight(true);
		table.setDefaultEditor(Object.class, null);
		add(new JScrollPane(table), BorderLayout.CENTER);
		load();
	}

	// re-read scores.txt and repaint the rows
	/** Re-reads scores.txt and replaces the table model.
	 */
	public void load() {
		List<Board.Row> rows = Board.top(50);
		String[][] out;
		if (rows.isEmpty()) {
			out = new String[][] { { "", "no scores yet, play first", "", "", "", "" } };
		} else {
			out = new String[rows.size()][COLS.length];
			for (int i = 0; i < rows.size(); i++) {
				Board.Row r = rows.get(i);
				// rank is the position in the full list, so # means the
				// same thing for every player
				out[i] = new String[] { String.valueOf(i + 1), r.name,
						String.valueOf(r.score), String.valueOf(r.current),
						String.valueOf(r.tries), r.mode };
			}
		}
		table.setModel(new DefaultTableModel(out, COLS) {
			private static final long serialVersionUID = 1L;

			public boolean isCellEditable(int row, int column) {
				return false;
			}
		});
	}

	// polls scores.txt so another window saving a score shows up on its own
	/** Starts the five-second refresh timer.
	 */
	public void startLive() {
		if (live != null && live.isRunning()) {
			return;
		}
		live = new Timer(REFRESH_MS, e -> load());
		live.start();
	}

	// called on menu/logout/close so no timer outlives the window
	/** Stops the refresh timer.
	 */
	public void stopLive() {
		if (live != null && live.isRunning()) {
			live.stop();
		}
	}

	@Override
	public void removeNotify() {
		super.removeNotify();
		stopLive();
	}
}
