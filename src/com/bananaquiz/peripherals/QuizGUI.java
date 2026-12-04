package com.bananaquiz.peripherals;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.OverlayLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import javax.swing.Timer;

import com.bananaquiz.engine.BananaFetch;
import com.bananaquiz.engine.Board;
import com.bananaquiz.engine.QuizEngine;

// main window for the banana quiz
// button + timer events all in here
// actionPerformed pattern follows GameGUI from the TomatoFull example (Marc Conrad, unit BREO site)
/** Main quiz window: buttons, countdown, scoring and the live board.
 */
public class QuizGUI extends JFrame implements ActionListener {

	private static final long serialVersionUID = 1L;

	/** Score and current question. */
	QuizEngine quiz = null;
	/** This player's settings. */
	com.bananaquiz.engine.Settings prefs = null;
	/** Question prompt. */
	JLabel question = null;
	/** Player and score label. */
	JLabel scoreLabel = null;
	/** Countdown label. */
	JLabel timerLabel = null;
	/** Feedback line under the picture. */
	JTextArea info = null;
	/** Puzzle picture panel. */
	FadeImagePanel picLabel = null;
	/** In-quiz leaderboard, null when disabled. */
	BoardPanel liveBoard = null;
	/** Confetti overlay above the puzzle. */
	ConfettiLayer confettiLayer = null;
	/** Header strip that flashes on an answer. */
	JPanel status = null;
	/** Circular countdown in the header. */
	RingTimer ring = null;
	/** Digit buttons 0-9. */
	JButton[] numBtns = new JButton[10];
	/** One-second countdown. */
	Timer countTimer = null;
	/** Pause before the next question. */
	Timer pauseTimer = null;
	/** Answer flash. */
	Timer flashTimer = null;
	/** Last-five-seconds pulse. */
	Timer lowFlash = null;
	/** Seconds left in the current round. */
	int left = 20;
	/** Invalidates fetches from older questions. */
	int loadToken = 0;
	/** Configured seconds per question. */
	int timeMax = 20;
	/** API status badge in the header. */
	JLabel apiBadge = null;
	/** When the current question arrived. */
	long apiFetchAt = 0;

	/** @param player logged-in player
	 */
	public QuizGUI(String player) {
		super("Banana Quiz - " + player);
		Theme.apply();
		quiz = new QuizEngine(player);
		prefs = new com.bananaquiz.engine.Settings(player);
		// settings drive the countdown length, clamped in Settings.load()
		timeMax = prefs.seconds;
		left = timeMax;
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		AnimatedBackground bg = new AnimatedBackground();
		setContentPane(bg);
		bg.start();
		((JPanel) getContentPane()).setBorder(new javax.swing.border.EmptyBorder(8, 8, 8, 8));
		setLayout(new BorderLayout(0, 8));
		QuizKeyBindings.install(getRootPane(), this::answer);
		add(buildHeader(player), BorderLayout.NORTH);
		JPanel centerWrap = new JPanel();
		centerWrap.setLayout(new OverlayLayout(centerWrap));
		centerWrap.setOpaque(false);
		centerWrap.add(buildCenter());
		confettiLayer = new ConfettiLayer();
		centerWrap.add(confettiLayer);
		// one capped column keeps picture, digits and feedback edge-aligned;
		// BorderLayout would stretch each past the cap to the frame width
		JPanel col = new JPanel(new BorderLayout(0, 6));
		col.setOpaque(false);
		col.add(centerWrap, BorderLayout.CENTER);
		col.add(buildInfoPanel(), BorderLayout.SOUTH);
		add(Theme.capped(col, 1100), BorderLayout.CENTER);
		buildSidePanel();
		buildTimers();
		setMinimumSize(new Dimension(620, 600));
		// opens maximised like the other windows
		setExtendedState(JFrame.MAXIMIZED_BOTH);
		newQuestion();
	}

	private JPanel buildHeader(String player) {
		JPanel top = new JPanel(new BorderLayout(0, 8));
		top.setOpaque(false);
		status = new JPanel(new BorderLayout(12, 0));
		status.setOpaque(true);
		status.setBackground(Theme.HEADER_BG);
		status.setBorder(new javax.swing.border.EmptyBorder(8, 14, 8, 14));
		JPanel hudWest = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 0));
		hudWest.setOpaque(false);
		JLabel playerTag = new JLabel(player.toUpperCase());
		playerTag.setFont(Theme.smallFont(Font.BOLD));
		playerTag.setForeground(new Color(255, 255, 255, 150));
		scoreLabel = new JLabel("SCORE 0");
		scoreLabel.setFont(Theme.font(Font.BOLD, 20));
		scoreLabel.setForeground(Theme.NEON);
		hudWest.add(playerTag);
		hudWest.add(scoreLabel);
		status.add(hudWest, BorderLayout.WEST);
		// the ring is the timer now: seconds live inside it
		ring = new RingTimer();
		JPanel ringWrap = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 0, 0));
		ringWrap.setOpaque(false);
		ringWrap.add(ring);
		status.add(ringWrap, BorderLayout.CENTER);
		apiBadge = new JLabel("connecting...", JLabel.RIGHT);
		apiBadge.setFont(Theme.smallFont(Font.PLAIN));
		apiBadge.setForeground(new Color(255, 255, 255, 150));
		status.add(apiBadge, BorderLayout.EAST);
		top.add(status, BorderLayout.NORTH);
		top.add(buildControls(), BorderLayout.CENTER);
		return top;
	}

	private JPanel buildControls() {
		JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
		controls.setOpaque(false);
		JButton logout = new JButton("logout");
		logout.setActionCommand("logout");
		logout.addActionListener(this);
		Theme.button(logout, Theme.BAD);
		JButton skip = new JButton("skip");
		skip.setActionCommand("skip");
		skip.addActionListener(this);
		Theme.button(skip, Theme.SURFACE);
		JButton menu = new JButton("menu");
		menu.setActionCommand("menu");
		menu.addActionListener(this);
		Theme.button(menu, Theme.SURFACE);
		controls.add(skip);
		controls.add(menu);
		controls.add(logout);
		return controls;
	}

	private JPanel buildCenter() {
		JPanel center = new JPanel(new BorderLayout(0, 6));
		center.setOpaque(false);
		question = new JLabel("loading...", JLabel.CENTER);
		question.setFont(Theme.font(Font.BOLD, 19));
		question.setForeground(Theme.HEADER_FG);
		question.setBorder(new javax.swing.border.EmptyBorder(8, 4, 8, 4));
		center.add(question, BorderLayout.NORTH);
		picLabel = new FadeImagePanel();
		picLabel.setBackground(Theme.CARD_BG);
		// the panel scales the picture to fit itself, so a viewport would only
		// pin it at the image's native height and hide the bottom under a bar
		JPanel picCard = new JPanel(new BorderLayout());
		picCard.setOpaque(true);
		picCard.setBackground(Theme.CARD_BG);
		picCard.setBorder(Theme.card());
		picCard.add(picLabel, BorderLayout.CENTER);
		center.add(picCard, BorderLayout.CENTER);
		JPanel digits = new JPanel(new GridLayout(2, 5, 8, 8));
		digits.setOpaque(false);
		digits.setBorder(new javax.swing.border.EmptyBorder(4, 0, 4, 0));
		for (int i = 0; i < 10; i++) {
			numBtns[i] = new JButton(String.valueOf(i));
			numBtns[i].setActionCommand("num" + i);
			numBtns[i].addActionListener(this);
			Theme.key(numBtns[i]);
			digits.add(numBtns[i]);
		}
		// flow layout keeps the digit buttons at their own size instead of
		// letting the full screen width stretch each one to 300px
		JPanel digitWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
		digitWrap.setOpaque(true);
		digitWrap.setBackground(Theme.CARD_BG);
		digitWrap.setBorder(Theme.card());
		digitWrap.add(digits);
		center.add(digitWrap, BorderLayout.SOUTH);
		return center;
	}

	private void buildSidePanel() {
		// live leaderboard down the right edge, polled so a score saved in
		// another window turns up without anyone pressing refresh
		if (prefs.liveBoard) {
			JPanel east = new JPanel(new BorderLayout(0, 6));
			east.setOpaque(true);
			east.setBackground(Theme.CARD_BG);
			east.setBorder(Theme.card());
			east.add(Theme.banner("Leaderboard", 18), BorderLayout.NORTH);
			liveBoard = new BoardPanel();
			liveBoard.setOpaque(false);
			liveBoard.forPlayer(quiz.getPlayer());
			liveBoard.startLive();
			east.add(liveBoard, BorderLayout.CENTER);
			east.setPreferredSize(new Dimension(330, 0));
			add(east, BorderLayout.EAST);
		}
	}

	private JPanel buildInfoPanel() {
		info = new JTextArea(3, 40);
		info.setFont(Theme.bodyFont(Font.PLAIN));
		info.setEditable(false);
		info.setLineWrap(true);
		info.setWrapStyleWord(true);
		info.setBackground(Theme.CARD_BG);
		info.setForeground(Theme.TEXT);
		info.setCaretColor(Theme.TEXT);
		info.setBorder(new javax.swing.border.EmptyBorder(6, 8, 6, 8));
		JScrollPane infoScroll = new JScrollPane(info);
		infoScroll.setBorder(javax.swing.BorderFactory.createEmptyBorder());
		infoScroll.setOpaque(true);
		infoScroll.setBackground(Theme.CARD_BG);
		infoScroll.getViewport().setBackground(Theme.CARD_BG);
		JPanel wrap = new JPanel(new BorderLayout());
		wrap.setOpaque(true);
		wrap.setBackground(Theme.CARD_BG);
		wrap.setBorder(Theme.card(10));
		wrap.add(infoScroll, BorderLayout.CENTER);
		return wrap;
	}

	// no-op: event feed removed, kept so call sites compile without change
	void logEvent(String text) {
	}

	private void buildTimers() {
		countTimer = new Timer(1000, new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				left--;
				if (!quiz.bananaOffline && apiFetchAt > 0) {
					apiBadge.setText("API live ("
							+ ((System.currentTimeMillis() - apiFetchAt) / 1000) + "s ago)");
				}
				boolean warn = left <= 5;
				ring.setValue(Math.max(left, 0), timeMax);
				ring.setWarn(warn);
				if (warn) {
					// last 5s the ring pulses instead of just recolouring
					if (lowFlash == null || !lowFlash.isRunning()) {
						startLowFlash();
					}
				} else {
					stopLowFlash();
				}
				if (left <= 0) {
					stopLowFlash();
					digitsOff();
					info.setText("time up! answer was " + quiz.bananaSolution);
					quiz.miss();
					logEvent("time up -> miss()");
					updateScore();
					autoSave();
					flash(Theme.WARN);
					newQuestionDelayed();
				}
			}
		});
	}
	void updateScore() {
		scoreLabel.setText("SCORE " + quiz.getScore() + " / " + quiz.getTries()
				+ " TRIES");
	}

	// every answer writes itself out, no save button to press. the live
	// panel gets reloaded too so the row changes straight away
	void autoSave() {
		logEvent("score saved -> scores.txt");
		Board.save(quiz.getPlayer(), quiz.getScore(), quiz.getTries(), "banana");
		if (liveBoard != null) {
			liveBoard.load();
		}
	}

	void digitsOff() {
		for (int i = 0; i < 10; i++) {
			numBtns[i].setEnabled(false);
		}
	}

	void digitsOn() {
		for (int i = 0; i < 10; i++) {
			numBtns[i].setEnabled(true);
		}
	}

	void newQuestion() {
		final int myLoad = ++loadToken;
		logEvent("fetch started -> SwingWorker");
		countTimer.stop();
		if (pauseTimer != null) {
			pauseTimer.stop();
		}
		if (flashTimer != null) {
			flashTimer.stop();
		}
		stopLowFlash();
		picLabel.stopFade();
		confettiLayer.reset();
		ring.setValue(0, timeMax);
		ring.setWarn(false);
		digitsOff();
		question.setText("loading...");
		info.setText("fetching, wait...");
		// fetch off the button thread so the window never freezes,
		// done() runs back on the button thread to touch labels
		new SwingWorker<BananaFetch.Question, Void>() {
			protected BananaFetch.Question doInBackground() {
				return quiz.fetchBanana();
			}

			protected void done() {
				// window moved on while this fetch was in flight
				if (myLoad != loadToken) {
					return;
				}
				BananaFetch.Question q = null;
				try {
					q = get();
				} catch (Exception e) {
					System.out.println("fetch failed: " + e.getMessage());
				}
				if (!quiz.acceptBanana(q)) {
					logEvent("fetch failed -> press skip");
					question.setText("no question loaded");
					info.setText("could not load a banana puzzle, press skip to try again");
					return;
				}
				logEvent("fetch done -> " + (q.offline ? "offline fallback" : "API question"));
				showLoaded();
			}
		}.execute();
	}

	void showLoaded() {
		apiFetchAt = System.currentTimeMillis();
		apiBadge.setText(quiz.bananaOffline ? "offline fallback" : "API live (0s ago)");
		left = timeMax;
		stopLowFlash();
		ring.setValue(timeMax, timeMax);
		ring.setWarn(false);
		countTimer.restart();
		// the offline tag is optional, some people find it noise
		String tag = "";
		if (prefs.showOffline && quiz.bananaOffline) {
			tag = " (offline)";
		}
		question.setText("Banana puzzle: missing number?" + tag);
		// a fresh score may have just landed, pick it up right away
		if (liveBoard != null) {
			liveBoard.load();
		}
		BufferedImage img = quiz.getBananaImage();
		if (img != null) {
			picLabel.setImage(img);
		} else {
			picLabel.setPlaceholder("no image, check net");
		}
		digitsOn();
		info.setText("pick 0-9...");
	}

	// background pops to a color then fades back to navy
	void flash(final Color hit) {
		status.setBackground(hit);
		if (flashTimer != null) {
			flashTimer.stop();
		}
		flashTimer = new Timer(450, new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				status.setBackground(Theme.HEADER_BG);
				((Timer) e.getSource()).stop();
			}
		});
		flashTimer.setRepeats(false);
		flashTimer.start();
	}

	// last 5 seconds: flip the ring between warn and danger so the
	// countdown feels urgent instead of just sitting one static colour
	void startLowFlash() {
		stopLowFlash();
		lowFlash = new Timer(150, new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				ring.togglePulse();
			}
		});
		lowFlash.start();
	}

	void stopLowFlash() {
		if (lowFlash != null && lowFlash.isRunning()) {
			lowFlash.stop();
		}
	}

	// short pause so you can read the result before next loads
	void stopPause() {
		if (pauseTimer != null) {
			pauseTimer.stop();
		}
	}

	void newQuestionDelayed() {
		countTimer.stop();
		digitsOff();
		if (pauseTimer != null) {
			pauseTimer.stop();
		}
		pauseTimer = new Timer(1800, new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				newQuestion();
			}
		});
		pauseTimer.setRepeats(false);
		pauseTimer.start();
	}

	public void actionPerformed(ActionEvent e) {
		String cmd = e.getActionCommand();
		if (cmd.equals("logout")) {
			loadToken++;
			countTimer.stop();
			stopPause();
			stopLowFlash();
			if (liveBoard != null) {
				liveBoard.stopLive();
			}
			new LoginData().clearSession();
			// login window shows itself now, no setVisible after this
			new QuizLoginGUI();
			dispose();
			return;
		}
		if (cmd.equals("skip")) {
			newQuestion();
			return;
		}
		if (cmd.equals("menu")) {
			loadToken++;
			countTimer.stop();
			stopPause();
			stopLowFlash();
			if (liveBoard != null) {
				liveBoard.stopLive();
			}
			MenuGUI m = new MenuGUI(quiz.getPlayer());
			m.setVisible(true);
			dispose();
			return;
		}
		if (cmd.startsWith("num")) {
			answer(Integer.parseInt(cmd.substring(3)));
		}
	}

	// one scoring path for buttons and digit keys; the enabled state of the
	// digit buttons is the single guard against answering mid-load or twice
	void answer(int guess) {
		if (guess < 0 || guess > 9 || !numBtns[0].isEnabled()) {
			return;
		}
		boolean ok = quiz.checkBanana(guess);
		logEvent("digit " + guess + " -> checkBanana() -> score " + quiz.getScore());
		// the pressed button answers back in place, and a miss also
		// reveals which digit was right
		flashDigit(numBtns[guess], ok ? Theme.GOOD : Theme.BAD);
		if (!ok && quiz.bananaSolution >= 0 && quiz.bananaSolution <= 9) {
			flashDigit(numBtns[quiz.bananaSolution], Theme.GOOD);
		}
		if (ok) {
			info.setText("right! answer was " + quiz.bananaSolution);
			confettiLayer.burst();
			flash(Theme.GOOD);
		} else {
			info.setText("wrong. answer was " + quiz.bananaSolution);
			flash(Theme.BAD);
		}
		updateScore();
		autoSave();
		newQuestionDelayed();
	}

	// recolors one digit key for half a second, then restores the
	// keycap; independent of the header flash so both can run at once
	void flashDigit(final JButton b, final Color hit) {
		b.setBackground(hit);
		Timer t = new Timer(500, new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				b.setBackground(Theme.SURFACE);
				((Timer) e.getSource()).stop();
			}
		});
		t.setRepeats(false);
		t.start();
	}

	// a disposed quiz must stop ticking: countTimer reaching zero would
	// otherwise autoSave() from a dead window
	@Override
	public void removeNotify() {
		if (countTimer != null) {
			countTimer.stop();
		}
		if (pauseTimer != null) {
			pauseTimer.stop();
		}
		if (flashTimer != null) {
			flashTimer.stop();
		}
		if (lowFlash != null) {
			lowFlash.stop();
		}
		super.removeNotify();
	}

	/** Opens a quiz with a test player.
	 * @param args unused
	 */
	public static void main(String[] args) {
		QuizGUI g = new QuizGUI("test");
		g.setVisible(true);
	}
}
