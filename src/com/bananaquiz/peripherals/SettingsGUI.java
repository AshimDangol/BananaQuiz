package com.bananaquiz.peripherals;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.bananaquiz.engine.Settings;

// per-user options, saved to ~/.bananaquiz/settings.txt
/** Per-user settings window.
 */
public class SettingsGUI extends JFrame {

	private static final long serialVersionUID = 1L;

	/** Player whose settings are edited. */
	String user;

	/** @param user player whose settings are edited
	 */
	public SettingsGUI(final String user) {
		super("Settings - " + user);
		Theme.apply();
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		this.user = user;
		AnimatedBackground bg = new AnimatedBackground();
		setContentPane(bg);
		setLayout(new java.awt.BorderLayout());
		bg.start();
		getContentPane().add(buildPanel(new Settings(user)));
		setMinimumSize(new java.awt.Dimension(440, 320));
		Theme.openCentered(this);
		setVisible(true);
	}

	private JPanel buildPanel(final Settings s) {
		JPanel panel = new JPanel(new GridBagLayout());
		panel.setOpaque(false);
		GridBagConstraints c = new GridBagConstraints();
		c.insets = new Insets(8, 10, 8, 10);
		c.fill = GridBagConstraints.HORIZONTAL;
		c.anchor = GridBagConstraints.WEST;
		JButton save = buildFields(panel, c, s);
		buildButtons(panel, c, s, save);
		return panel;
	}

	private JButton buildFields(JPanel panel, GridBagConstraints c, Settings s) {
		Integer[] secs = { 10, 15, 20, 30, 45, 60 };
		final JComboBox<Integer> secBox = new JComboBox<Integer>(secs);
		secBox.setFont(Theme.bodyFont(Font.PLAIN));
		secBox.setSelectedItem(s.seconds);
		final JCheckBox boardBox = new JCheckBox("show live leaderboard while playing",
				s.liveBoard);
		final JCheckBox offBox = new JCheckBox("tag questions loaded offline", s.showOffline);
		boardBox.setFont(Theme.bodyFont(Font.PLAIN));
		offBox.setFont(Theme.bodyFont(Font.PLAIN));
		boardBox.setForeground(Theme.CARD_BG);
		offBox.setForeground(Theme.CARD_BG);
		c.gridx = 0;
		c.gridy = 0;
		JLabel secLabel = new JLabel("seconds per question:");
		secLabel.setFont(Theme.bodyFont(Font.PLAIN));
		secLabel.setForeground(Theme.CARD_BG);
		panel.add(secLabel, c);
		c.gridx = 1;
		panel.add(secBox, c);
		c.gridx = 0;
		c.gridy = 1;
		c.gridwidth = 2;
		panel.add(boardBox, c);
		c.gridy = 2;
		panel.add(offBox, c);
		return wireSave(secBox, boardBox, offBox, s);
	}

	private JButton wireSave(final JComboBox<Integer> secBox, final JCheckBox boardBox,
			final JCheckBox offBox, final Settings s) {
		JButton save = new JButton("save");
		Theme.button(save, Theme.ACCENT);
		save.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				s.seconds = (Integer) secBox.getSelectedItem();
				s.liveBoard = boardBox.isSelected();
				s.showOffline = offBox.isSelected();
				s.save();
				JOptionPane.showMessageDialog(SettingsGUI.this, "saved, applies next quiz");
				back();
			}
		});
		return save;
	}

	private void buildButtons(JPanel panel, GridBagConstraints c, Settings s, JButton save) {
		c.gridy = 3;
		c.fill = GridBagConstraints.NONE;
		c.anchor = GridBagConstraints.CENTER;
		panel.add(save, c);
		c.gridy = 4;
		JButton back = new JButton("back");
		Theme.button(back, Theme.SURFACE);
		back.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				back();
			}
		});
		panel.add(back, c);
	}
	// menu disposes itself when it opens this window, so close the loop here
	void back() {
		new MenuGUI(user);
		dispose();
	}
}
