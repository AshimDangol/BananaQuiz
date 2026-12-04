package com.bananaquiz.peripherals;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

// hub after login, keeps single quiz window from doing everything
/** Hub window after login.
 */
public class MenuGUI extends JFrame {

	private static final long serialVersionUID = 1L;

	/** Logged-in player. */
	String user;
	/** Login and session data. */
	LoginData login;
	/** Name and role shown in the identity chip. */
	JLabel identityText;
	/** Session countdown shown in the identity chip. */
	JLabel sessionLabel;
	/** One-second countdown timer. */
	Timer sessionTimer;

	/** @param user logged-in player
	 */
	public MenuGUI(String user) {
		super("Menu - " + user);
		Theme.apply();
		this.user = user;
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		AnimatedBackground bg = new AnimatedBackground();
		setContentPane(bg);
		setLayout(new BorderLayout());
		bg.start();
		getContentPane().add(Theme.banner("Banana Quiz", 32), BorderLayout.NORTH);
		login = new LoginData();
		getContentPane().add(Theme.column(buildPanel(user), 1100), BorderLayout.CENTER);
		sessionTimer = new Timer(1000, e -> updateSession());
		sessionTimer.start();
		setMinimumSize(new Dimension(400, 320));
		Theme.openMaximized(this);
		setVisible(true);
	}

	private JPanel buildPanel(final String name) {
		JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
		panel.setOpaque(false);
		panel.setBorder(new EmptyBorder(16, 24, 16, 24));
		String role = login.getRole(name);
		JPanel chip = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
		chip.setOpaque(false);
		JLabel avatar = new JLabel(name.substring(0, 1).toUpperCase(), JLabel.CENTER);
		avatar.setFont(Theme.font(Font.BOLD, 20));
		avatar.setForeground(Theme.HEADER_FG);
		avatar.setOpaque(true);
		avatar.setBackground(Theme.ACCENT);
		avatar.setBorder(Theme.roundedBorder(18, 4));
		avatar.setPreferredSize(new Dimension(44, 44));
		identityText = new JLabel(name + " | " + role);
		identityText.setFont(Theme.bodyFont(Font.BOLD));
		identityText.setForeground(Theme.TEXT);
		sessionLabel = new JLabel("");
		sessionLabel.setFont(Theme.smallFont(Font.PLAIN));
		sessionLabel.setForeground(Theme.TEXT);
		chip.add(avatar);
		chip.add(identityText);
		chip.add(sessionLabel);
		panel.add(chip);
		JLabel pick = new JLabel("what do you want to do?", JLabel.CENTER);
		pick.setFont(Theme.smallFont(Font.PLAIN));
		pick.setForeground(Theme.MUTED);
		pick.setBorder(new EmptyBorder(6, 0, 10, 0));
		panel.add(pick);
		updateSession();
		for (JButton b : buildButtons(name)) {
			panel.add(b);
		}
		return panel;
	}

	private JButton[] buildButtons(final String name) {
		JButton play = new JButton("PLAY");
		JButton board = new JButton("LEADERBOARD");
		JButton settings = new JButton("SETTINGS");
		JButton logout = new JButton("LOGOUT");
		// the play button is the arcade hero: neon keycap, biggest target
		play.setFont(Theme.font(Font.BOLD, 20));
		play.setPreferredSize(new Dimension(0, 56));
		Theme.button(play, Theme.NEON);
		play.setForeground(Theme.HEADER_BG);
		board.setFont(Theme.font(Font.BOLD, 15));
		board.setPreferredSize(new Dimension(0, 44));
		Theme.button(board, Theme.ACCENT);
		settings.setFont(Theme.font(Font.BOLD, 15));
		settings.setPreferredSize(new Dimension(0, 44));
		Theme.button(settings, Theme.SURFACE);
		logout.setFont(Theme.font(Font.BOLD, 15));
		logout.setPreferredSize(new Dimension(0, 44));
		Theme.button(logout, Theme.BAD);
		wireActions(play, board, settings, logout, name);
		return new JButton[] { play, board, settings, logout };
	}

	private void wireActions(JButton play, JButton board, JButton settings,
			JButton logout, final String name) {
		play.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				QuizGUI g = new QuizGUI(name);
				g.setVisible(true);
				dispose();
			}
		});
		board.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				BoardGUI b = new BoardGUI(name);
				b.setVisible(true);
				dispose();
			}
		});
		settings.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new SettingsGUI(name);
				dispose();
			}
		});
		logout.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				new LoginData().clearSession();
				// login window shows itself now, no setVisible after this
				new QuizLoginGUI();
				dispose();
			}
		});
	}

	private void updateSession() {
		if (sessionLabel == null) {
			return;
		}
		long secs = login.sessionMillisLeft() / 1000;
		if (!login.hasSessionFile()) {
			// logged in without "remember me": nothing to count down
			sessionLabel.setVisible(false);
			if (sessionTimer != null) {
				sessionTimer.stop();
			}
			return;
		}
		if (secs <= 0) {
			// the saved session ran out while this window was open
			sessionLabel.setVisible(true);
			sessionLabel.setText("session expired");
			sessionLabel.setForeground(Theme.BAD);
			login.clearSession();
			if (sessionTimer != null) {
				sessionTimer.stop();
			}
			return;
		}
		sessionLabel.setVisible(true);
		sessionLabel.setForeground(Theme.TEXT);
		sessionLabel.setText("session " + (secs / 60) + ":"
				+ String.format("%02d", secs % 60) + " left");
	}

	@Override
	public void removeNotify() {
		if (sessionTimer != null) {
			sessionTimer.stop();
		}
		super.removeNotify();
	}
}
