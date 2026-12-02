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
import javax.swing.JProgressBar;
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
	/** Countdown bar. */
	JProgressBar timeBar = null;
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
		add(centerWrap, BorderLayout.CENTER);
		buildSidePanel();
		add(buildInfoPanel(), BorderLayout.SOUTH);
		buildTimers();
		setMinimumSize(new Dimension(620, 600));
		// quiz runs full screen, the other three windows stay openCentered
		setExtendedState(JFrame.MAXIMIZED_BOTH);
		newQuestion();
	}

	private JPanel buildHeader(String player) {
		JPanel top = new JPanel(new BorderLayout(0, 6));
		top.setOpaque(false);
		status = new JPanel(new BorderLayout());
		status.setOpaque(true);
		status.setBackground(Theme.HEADER_BG);
		status.setBorder(new javax.swing.border.EmptyBorder(6, 10, 6, 10));
		scoreLabel = new JLabel("player: " + player + "  score: 0");
		scoreLabel.setFont(Theme.bodyFont(Font.PLAIN));
		scoreLabel.setForeground(Theme.HEADER_FG);
		timerLabel = new JLabel(timeMax + "s", JLabel.RIGHT);
		timerLabel.setForeground(Theme.HEADER_FG);
		timerLabel.setFont(Theme.font(Font.BOLD, 18));
		status.add(scoreLabel, BorderLayout.WEST);
		status.add(timerLabel, BorderLayout.EAST);
		top.add(status, BorderLayout.NORTH);
		// thin bar that drains with the timer, yellow when nearly out
		timeBar = new JProgressBar(0, timeMax);
		timeBar.setValue(timeMax);
		timeBar.setForeground(Theme.ACCENT);
		timeBar.setBackground(Theme.CARD_BORDER);
		timeBar.setPreferredSize(new Dimension(0, 6));
		timeBar.setBorderPainted(false);
		top.add(timeBar, BorderLayout.CENTER);
		top.add(buildControls(), BorderLayout.SOUTH);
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
		question.setFont(Theme.bodyFont(Font.BOLD));
		question.setForeground(Theme.CARD_BG);
		question.setBorder(new javax.swing.border.EmptyBorder(6, 4, 6, 4));
		center.add(question, BorderLayout.NORTH);
		picLabel = new FadeImagePanel();
		picLabel.setBackground(Theme.CARD_BG);
		JScrollPane picScroll = new JScrollPane(picLabel);
		picScroll.setPreferredSize(new Dimension(1000, 560));
		picScroll.setBorder(Theme.card());
		picScroll.getViewport().setBackground(Theme.CARD_BG);
		center.add(picScroll, BorderLayout.CENTER);
		JPanel digits = new JPanel(new GridLayout(2, 5, 8, 8));
		digits.setOpaque(false);
		digits.setBorder(new javax.swing.border.EmptyBorder(4, 0, 4, 0));
		for (int i = 0; i < 10; i++) {
			numBtns[i] = new JButton(String.valueOf(i));
			numBtns[i].setFont(Theme.bodyFont(Font.BOLD));
			numBtns[i].setActionCommand("num" + i);
			numBtns[i].addActionListener(this);
			Theme.button(numBtns[i], Theme.ACCENT);
			digits.add(numBtns[i]);
		}
		// flow layout keeps the digit buttons at their own size instead of
		// letting the full screen width stretch each one to 300px
		JPanel digitWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
		digitWrap.setOpaque(false);
		digitWrap.add(digits);
		center.add(digitWrap, BorderLayout.SOUTH);
		return center;
	}

	private void buildSidePanel() {
		// live leaderboard down the right edge, polled so a score saved in
		// another window turns up without anyone pressing refresh
		if (prefs.liveBoard) {
			JPanel east = new JPanel(new BorderLayout(0, 6));
			east.setOpaque(false);
			east.setBorder(new javax.swing.border.EmptyBorder(0, 4, 0, 0));
			east.add(Theme.banner("Leaderboard", 15), BorderLayout.NORTH);
			liveBoard = new BoardPanel();
			liveBoard.setOpaque(false);
			liveBoard.startLive();
			east.add(liveBoard, BorderLayout.CENTER);
			east.setPreferredSize(new Dimension(330, 0));
			add(east, BorderLayout.EAST);
		}
	}

	private JScrollPane buildInfoPanel() {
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
		infoScroll.setBorder(Theme.card());
		return infoScroll;
	}

	private void buildTimers() {
		countTimer = new Timer(1000, new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				left--;
				timerLabel.setText(left + "s");
				boolean warn = left <= 5;
				if (warn) {
					// last 5s pulse the label instead of just recolouring it
					if (lowFlash == null || !lowFlash.isRunning()) {
						startLowFlash();
					}
				} else {
					stopLowFlash();
					timerLabel.setForeground(Theme.HEADER_FG);
				}
				timeBar.setValue(Math.max(left, 0));
				timeBar.setForeground(warn ? Theme.WARN : Theme.ACCENT);
				if (left <= 0) {
					stopLowFlash();
					timerLabel.setForeground(Theme.WARN);
					digitsOff();
					info.setText("time up! answer was " + quiz.bananaSolution);
					quiz.miss();
					updateScore();
					autoSave();
					flash(Theme.WARN);
					newQuestionDelayed();
				}
			}
		});
	}
	void updateScore() {
		scoreLabel.setText("player: " + quiz.getPlayer()
				+ "  score: " + quiz.getScore() + " tries: " + quiz.getTries());
	}

	// every answer writes itself out, no save button to press. the live
	// panel gets reloaded too so the row changes straight away
	void autoSave() {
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
		timerLabel.setForeground(Theme.HEADER_FG);
		timerLabel.setText("--");
		timeBar.setValue(timeMax);
		timeBar.setForeground(Theme.ACCENT);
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
					question.setText("no question loaded");
					info.setText("could not load a banana puzzle, press skip to try again");
					return;
				}
				showLoaded();
			}
		}.execute();
	}

	void showLoaded() {
		left = timeMax;
		timerLabel.setText(timeMax + "s");
		stopLowFlash();
		timerLabel.setForeground(Theme.HEADER_FG);
		timeBar.setValue(timeMax);
		timeBar.setForeground(Theme.ACCENT);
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

	// last 5 seconds: flip the timer text between warn and bad so the
	// countdown feels urgent instead of just sitting one static colour
	void startLowFlash() {
		stopLowFlash();
		lowFlash = new Timer(150, new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				timerLabel.setForeground(
						timerLabel.getForeground().equals(Theme.WARN) ? Theme.BAD : Theme.WARN);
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

	/** Opens a quiz with a test player.
	 * @param args unused
	 */
	public static void main(String[] args) {
		QuizGUI g = new QuizGUI("test");
		g.setVisible(true);
	}
}
