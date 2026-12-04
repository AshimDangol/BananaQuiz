package com.bananaquiz.peripherals;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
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

	static final String[] COLS = { "#", "name", "score", "tries" };
	static final int REFRESH_MS = 5000;

	/** Ranked score table. */
	JTable table = new JTable();
	/** Five-second refresh timer. */
	Timer live = null;
	/** Player whose current-session score is shown in the card; null = hide card. */
	String forPlayer = null;
	/** Card showing the current player's live score. */
	JPanel scoreCard = null;
	/** Label inside the score card. */
	JLabel scoreLine = null;
	/** Rank label inside the score card. */
	JLabel rankLine = null;
	/** Centred message shown while the table has no rows; null = not built. */
	JLabel emptyLabel = null;

	/** Builds the table and loads the current scores.
	 */
	public BoardPanel() {
		super(new BorderLayout(0, 8));
		table.setRowHeight(26);
		table.setFont(Theme.bodyFont(Font.PLAIN));
		table.setForeground(Theme.TEXT);
		table.getTableHeader().setFont(Theme.smallFont(Font.BOLD));
		table.setFillsViewportHeight(true);
		table.setDefaultEditor(Object.class, null);
		JScrollPane scroll = new JScrollPane(table);
		emptyLabel = new JLabel("no scores yet - play a round", JLabel.CENTER);
		emptyLabel.setFont(Theme.bodyFont(Font.PLAIN));
		emptyLabel.setForeground(Theme.MUTED);
		emptyLabel.setOpaque(false);
		// table and message share one cell; the label is added last so it
		// paints over the empty table instead of being a clipped fake row
		JPanel stack = new JPanel(new java.awt.GridBagLayout());
		stack.setOpaque(false);
		java.awt.GridBagConstraints g = new java.awt.GridBagConstraints();
		g.gridx = 0;
		g.gridy = 0;
		g.weightx = 1;
		g.weighty = 1;
		g.fill = java.awt.GridBagConstraints.BOTH;
		stack.add(emptyLabel, g);
		stack.add(scroll, g);
		add(stack, BorderLayout.CENTER);
		scoreCard = buildScoreCard();
		scoreCard.setVisible(false);
		add(scoreCard, BorderLayout.SOUTH);
		load();
	}

	/** Sets the player whose current score is highlighted at the bottom.
	 * @param player name, or null to hide the card
	 */
	public void forPlayer(String player) {
		this.forPlayer = player;
		load();
	}

	// re-read scores.txt and repaint the rows
	/** Re-reads scores.txt and replaces the table model.
	 */
	public void load() {
		List<Board.Row> rows = Board.top(50);
		String[][] out = new String[rows.size()][COLS.length];
		for (int i = 0; i < rows.size(); i++) {
			Board.Row r = rows.get(i);
			out[i] = new String[] { String.valueOf(i + 1), r.name,
					String.valueOf(r.score), String.valueOf(r.tries) };
		}
		table.setModel(new DefaultTableModel(out, COLS) {
			private static final long serialVersionUID = 1L;

			public boolean isCellEditable(int row, int col) {
				return false;
			}
		});
		updateScoreCard(rows);
		emptyLabel.setVisible(rows.isEmpty());
	}

	private void updateScoreCard(List<Board.Row> rows) {
		if (forPlayer == null || scoreCard == null) {
			if (scoreCard != null) {
				scoreCard.setVisible(false);
			}
			return;
		}
		// find this player in the ranked list
		int rank = -1;
		int current = 0;
		int best = 0;
		int tries = 0;
		for (int i = 0; i < rows.size(); i++) {
			if (rows.get(i).name.equals(forPlayer)) {
				rank = i + 1;
				current = rows.get(i).current;
				best = rows.get(i).score;
				tries = rows.get(i).tries;
				break;
			}
		}
		if (rank < 0) {
			scoreCard.setVisible(false);
			return;
		}
		scoreLine.setText(forPlayer + "   current " + current
				+ "   best " + best + "   tries " + tries);
		rankLine.setText("rank  #" + rank);
		scoreCard.setVisible(true);
		scoreCard.revalidate();
		scoreCard.repaint();
	}

	private JPanel buildScoreCard() {
		// painted card: dark navy + accent gradient, neon text
		JPanel card = new JPanel(new BorderLayout(12, 0)) {
			private static final long serialVersionUID = 1L;

			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g.create();
				try {
					g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
							RenderingHints.VALUE_ANTIALIAS_ON);
					g2.setPaint(new GradientPaint(0, 0, Theme.HEADER_BG,
							getWidth(), 0, Theme.ACCENT.darker()));
					int arc = 14;
					g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
					// neon rim
					g2.setColor(new Color(Theme.CARD_BORDER.getRed(),
							Theme.CARD_BORDER.getGreen(),
							Theme.CARD_BORDER.getBlue(), 180));
					g2.setStroke(new java.awt.BasicStroke(1.5f));
					g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
				} finally {
					g2.dispose();
				}
			}
		};
		card.setOpaque(false);
		card.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

		scoreLine = new JLabel("", JLabel.LEFT);
		scoreLine.setFont(Theme.bodyFont(Font.BOLD));
		scoreLine.setForeground(Color.WHITE);

		rankLine = new JLabel("", JLabel.RIGHT);
		rankLine.setFont(Theme.font(Font.BOLD, 20));
		rankLine.setForeground(Theme.NEON);

		card.add(scoreLine, BorderLayout.CENTER);
		card.add(rankLine, BorderLayout.EAST);
		return card;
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
