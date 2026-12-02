package com.bananaquiz.peripherals;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

// hub after login, keeps single quiz window from doing everything
/** Hub window after login.
 */
public class MenuGUI extends JFrame {

	private static final long serialVersionUID = 1L;

	/** Logged-in player. */
	String user;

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
		getContentPane().add(Theme.banner("Banana Quiz", 22), BorderLayout.NORTH);
		getContentPane().add(buildPanel(user), BorderLayout.CENTER);
		setMinimumSize(new Dimension(400, 320));
		Theme.openCentered(this);
		setVisible(true);
	}

	private JPanel buildPanel(final String name) {
		JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
		panel.setOpaque(false);
		panel.setBorder(new EmptyBorder(16, 24, 16, 24));
		String role = new LoginData().getRole(name);
		JLabel hi = new JLabel("hi " + name + " (" + role + "), pick one:", JLabel.CENTER);
		hi.setFont(Theme.bodyFont(Font.PLAIN));
		hi.setForeground(Theme.CARD_BG);
		panel.add(hi);
		for (JButton b : buildButtons(name)) {
			panel.add(b);
		}
		return panel;
	}

	private JButton[] buildButtons(final String name) {
		JButton play = new JButton("Play banana quiz");
		JButton board = new JButton("Leaderboard");
		JButton settings = new JButton("Settings");
		JButton logout = new JButton("Logout");
		play.setFont(play.getFont().deriveFont(15f));
		Theme.button(play, Theme.ACCENT);
		Theme.button(board, Theme.SURFACE);
		Theme.button(settings, Theme.SURFACE);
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

}
