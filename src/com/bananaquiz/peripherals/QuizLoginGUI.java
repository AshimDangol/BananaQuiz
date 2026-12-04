package com.bananaquiz.peripherals;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

// login + signup window, opens the menu when logged in
// base layout from https://best-programming-tricks.blogspot.com/2011/07/how-to-make-login-form-with-java-gui.html
/** Login and signup window.
 */
public class QuizLoginGUI extends JFrame {

	private static final long serialVersionUID = 1L;

	/** Login button. */
	JButton blogin;
	/** Signup button. */
	JButton bsignup;
	/** Whether to keep a session. */
	JCheckBox remember;
	/** Username field. */
	JTextField txuser;
	/** Password field. */
	JPasswordField pass;

	/** Login and session logic. */
	LoginData ldata = new LoginData();

	/** Entry point for the standalone login window.
	 * @param args unused
	 */
	public static void main(String[] args) {
		new QuizLoginGUI();
	}

	/** Opens the login form, or goes straight to the menu for a saved session.
	 */
	public QuizLoginGUI() {
		super("Banana Quiz Login");
		Theme.apply();
		// controls are built AFTER the laf is installed; as field
		// initialisers they were created while the default metal laf
		// was still active and kept its white fields and grey band
		blogin = new JButton("Login");
		bsignup = new JButton("Sign up");
		remember = new JCheckBox("remember me", true);
		txuser = new JTextField(14);
		pass = new JPasswordField(14);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		AnimatedBackground bg = new AnimatedBackground();
		setContentPane(bg);
		bg.start();
		setLayout(new BorderLayout());
		add(Theme.banner("Banana Quiz", 26), BorderLayout.NORTH);
		add(Theme.column(buildCard(), 460), BorderLayout.CENTER);
		getRootPane().setDefaultButton(blogin);
		setMinimumSize(new Dimension(420, 360));
		setResizable(false);
		Theme.openCentered(this);
		// window shows itself only when there is no session to resume;
		// a saved session opens the menu instead, so callers must not
		// call setVisible(true) on this frame afterwards
		String saved = ldata.checkSession();
		if (saved != null) {
			// the saved player's theme choice applies before any window
			// paints, so the app opens in the palette they picked
			Theme.setDark(new com.bananaquiz.engine.Settings(saved).dark);
			openQuiz(saved);
			return;
		}
		actions();
		setVisible(true);
	}

	private JPanel buildCard() {
		JPanel card = new JPanel(new BorderLayout(0, 12));
		card.setOpaque(false);
		JLabel title = new JLabel("Log in to play");
		title.setFont(Theme.font(Font.BOLD, 20));
		title.setForeground(Theme.TEXT);
		card.add(title, BorderLayout.NORTH);
		card.add(buildForm(), BorderLayout.CENTER);
		card.add(buildButtons(), BorderLayout.SOUTH);
		return card;
	}

	private JPanel buildForm() {
		txuser.setFont(Theme.bodyFont(Font.PLAIN));
		pass.setFont(Theme.bodyFont(Font.PLAIN));
		JPanel form = new JPanel(new GridBagLayout());
		form.setOpaque(false);
		form.setBorder(new EmptyBorder(0, 0, 0, 0));
		GridBagConstraints c = new GridBagConstraints();
		c.insets = new Insets(6, 6, 6, 6);
		c.anchor = GridBagConstraints.WEST;
		c.fill = GridBagConstraints.HORIZONTAL;
		c.gridx = 0;
		c.gridy = 0;
		JLabel userLabel = new JLabel("username");
		userLabel.setFont(Theme.smallFont(Font.BOLD));
		userLabel.setForeground(Theme.TEXT);
		form.add(userLabel, c);
		c.gridx = 1;
		form.add(txuser, c);
		c.gridx = 0;
		c.gridy = 1;
		JLabel passLabel = new JLabel("password");
		passLabel.setFont(Theme.smallFont(Font.BOLD));
		passLabel.setForeground(Theme.TEXT);
		form.add(passLabel, c);
		c.gridx = 1;
		form.add(pass, c);
		c.gridx = 1;
		c.gridy = 2;
		c.anchor = GridBagConstraints.WEST;
		c.fill = GridBagConstraints.NONE;
		remember.setFont(Theme.bodyFont(Font.PLAIN));
		remember.setForeground(Theme.TEXT);
		form.add(remember, c);
		return form;
	}

	private JPanel buildButtons() {
		JPanel buttons = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 12, 0));
		buttons.setOpaque(false);
		blogin.setPreferredSize(new Dimension(130, 36));
		bsignup.setPreferredSize(new Dimension(130, 36));
		Theme.button(blogin, Theme.ACCENT);
		Theme.button(bsignup, Theme.SURFACE);
		buttons.add(blogin);
		buttons.add(bsignup);
		JLabel hint = new JLabel("new here? sign up with the same boxes",
				JLabel.CENTER);
		hint.setFont(Theme.smallFont(Font.PLAIN));
		hint.setForeground(Theme.MUTED);
		JPanel south = new JPanel(new BorderLayout(0, 8));
		south.setOpaque(false);
		south.add(buttons, BorderLayout.NORTH);
		south.add(hint, BorderLayout.SOUTH);
		return south;
	}
	void openQuiz(String user) {
		MenuGUI m = new MenuGUI(user);
		m.setVisible(true);
		dispose();
	}

	void actions() {
		blogin.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ae) {
				String name = txuser.getText().trim();
				String pw = String.valueOf(pass.getPassword());
				if (ldata.checkPassword(name, pw)) {
					if (remember.isSelected()) {
						ldata.createSession(name);
					} else {
						ldata.clearSession();
					}
					openQuiz(name);
				} else {
					JOptionPane.showMessageDialog(null, "Wrong Password / Username");
					pass.setText("");
					txuser.requestFocus();
				}
			}
		});
		bsignup.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent ae) {
				String name = txuser.getText().trim();
				String pw = String.valueOf(pass.getPassword());
				if (name.equals("") || pw.length() < 4) {
					JOptionPane.showMessageDialog(null, "pick a name and 4+ char password");
					return;
				}
				try {
					boolean ok = ldata.addUser(name, pw);
					if (ok) {
						JOptionPane.showMessageDialog(null, "account made, log in now");
					} else {
						JOptionPane.showMessageDialog(null, "name taken or bad input");
					}
				} catch (Exception e) {
					JOptionPane.showMessageDialog(null, "error making account");
				}
				// password stays on screen after the popup, wipe it
				pass.setText("");
			}
		});
	}
}
