package com.bananaquiz.peripherals;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

// scores window, built on BoardPanel so the table logic lives in one place
/** Standalone leaderboard window.
 */
public class BoardGUI extends JFrame {

	private static final long serialVersionUID = 1L;

	/** Shared leaderboard table. */
	BoardPanel panel;
	/** Player returning to the menu. */
	String user;

	/** @param user player returning to the menu
	 */
	public BoardGUI(String user) {
		super("Leaderboard");
		Theme.apply();
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		this.user = user;
		AnimatedBackground bg = new AnimatedBackground();
		setContentPane(bg);
		setLayout(new BorderLayout());
		bg.start();

		panel = new BoardPanel();
		panel.setOpaque(false);
		panel.forPlayer(user);
		// polls like the quiz panel, so a score saved elsewhere turns up
		// without pressing Refresh (timer stops itself when we dispose)
		panel.startLive();

		JButton refresh = new JButton("Refresh");
		Theme.button(refresh, Theme.ACCENT);
		refresh.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				panel.load();
			}
		});
		JButton back = new JButton("back");
		Theme.button(back, Theme.SURFACE);
		back.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				MenuGUI m = new MenuGUI(user);
				m.setVisible(true);
				dispose();
			}
		});

		JLabel title = new JLabel("Leaderboard");
		title.setFont(Theme.font(Font.BOLD, 20));
		title.setForeground(Theme.TEXT);
		JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
		actions.setOpaque(false);
		actions.add(refresh);
		actions.add(back);
		JPanel card = new JPanel(new BorderLayout(0, 12));
		card.setOpaque(false);
		card.add(title, BorderLayout.NORTH);
		card.add(panel, BorderLayout.CENTER);
		card.add(actions, BorderLayout.SOUTH);
		add(Theme.fillColumn(card, 1100), BorderLayout.CENTER);

		setMinimumSize(new Dimension(560, 400));
		Theme.openMaximized(this);
		setVisible(true);
	}
}
