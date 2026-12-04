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
		getContentPane().add(Theme.column(buildPanel(new Settings(user)), 560));
		setMinimumSize(new java.awt.Dimension(460, 400));
		setResizable(false);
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
		c.gridx = 0;
		c.gridy = 0;
		c.gridwidth = 2;
		JLabel title = new JLabel("Settings");
		title.setFont(Theme.font(Font.BOLD, 20));
		title.setForeground(Theme.TEXT);
		panel.add(title, c);
		c.gridwidth = 1;
		c.gridy = 1;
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
		final JCheckBox darkBox = new JCheckBox("dark theme", s.dark);
		boardBox.setFont(Theme.bodyFont(Font.PLAIN));
		offBox.setFont(Theme.bodyFont(Font.PLAIN));
		darkBox.setFont(Theme.bodyFont(Font.PLAIN));
		boardBox.setForeground(Theme.TEXT);
		offBox.setForeground(Theme.TEXT);
		darkBox.setForeground(Theme.TEXT);
		// flip the palette straight away so the choice is visible before
		// saving; a save keeps it, going back without saving reverts
		darkBox.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				Theme.setDark(darkBox.isSelected());
			}
		});
		c.gridx = 0;
		c.gridy = 1;
		JLabel secLabel = new JLabel("seconds per question:");
		secLabel.setFont(Theme.bodyFont(Font.PLAIN));
		secLabel.setForeground(Theme.TEXT);
		panel.add(secLabel, c);
		c.gridx = 1;
		panel.add(secBox, c);
		c.gridx = 0;
		c.gridy = 2;
		c.gridwidth = 2;
		panel.add(boardBox, c);
		c.gridy = 3;
		panel.add(offBox, c);
		c.gridy = 4;
		panel.add(darkBox, c);
		return wireSave(secBox, boardBox, offBox, darkBox, s);
	}

	private JButton wireSave(final JComboBox<Integer> secBox, final JCheckBox boardBox,
			final JCheckBox offBox, final JCheckBox darkBox, final Settings s) {
		JButton save = new JButton("save");
		Theme.button(save, Theme.ACCENT);
		save.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				s.seconds = (Integer) secBox.getSelectedItem();
				s.liveBoard = boardBox.isSelected();
				s.showOffline = offBox.isSelected();
				s.dark = darkBox.isSelected();
				Theme.setDark(s.dark);
				s.save();
				JOptionPane.showMessageDialog(SettingsGUI.this, "saved, applies next quiz");
				back();
			}
		});
		return save;
	}

	private void buildButtons(JPanel panel, GridBagConstraints c, Settings s, JButton save) {
		c.gridy = 5;
		c.gridx = 0;
		c.gridwidth = 2;
		c.fill = GridBagConstraints.NONE;
		c.anchor = GridBagConstraints.CENTER;
		JPanel row = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 12, 0));
		row.setOpaque(false);
		row.add(save);
		JButton back = new JButton("back");
		Theme.button(back, Theme.SURFACE);
		back.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// leaving without saving reverts the live flip above
				Theme.setDark(s.dark);
				back();
			}
		});
		row.add(back);
		panel.add(row, c);
	}
	// menu disposes itself when it opens this window, so close the loop here
	void back() {
		new MenuGUI(user);
		dispose();
	}
}
