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
	JButton blogin = new JButton("Login");
	/** Signup button. */
	JButton bsignup = new JButton("Sign up");
	/** Whether to keep a session. */
	JCheckBox remember = new JCheckBox("remember me", true);
	/** Username field. */
	JTextField txuser = new JTextField(14);
	/** Password field. */
	JPasswordField pass = new JPasswordField(14);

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
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		AnimatedBackground bg = new AnimatedBackground();
		setContentPane(bg);
		bg.start();
		setLayout(new BorderLayout());
		add(Theme.banner("Banana Quiz", 24), BorderLayout.NORTH);
		add(buildForm(), BorderLayout.CENTER);
		add(buildButtons(), BorderLayout.SOUTH);
		getRootPane().setDefaultButton(blogin);
		setMinimumSize(new Dimension(400, 300));
		Theme.openCentered(this);
		// window shows itself only when there is no session to resume;
		// a saved session opens the menu instead, so callers must not
		// call setVisible(true) on this frame afterwards
		String saved = ldata.checkSession();
		if (saved != null) {
			openQuiz(saved);
			return;
		}
		actions();
		setVisible(true);
	}

	private JPanel buildForm() {
		txuser.setFont(Theme.bodyFont(Font.PLAIN));
		pass.setFont(Theme.bodyFont(Font.PLAIN));
		JPanel form = new JPanel(new GridBagLayout());
		form.setOpaque(false);
		form.setBorder(new EmptyBorder(18, 24, 10, 24));
		GridBagConstraints c = new GridBagConstraints();
		c.insets = new Insets(6, 6, 6, 6);
		c.anchor = GridBagConstraints.WEST;
		c.gridx = 0;
		c.gridy = 0;
		JLabel userLabel = new JLabel("username:");
		userLabel.setFont(Theme.bodyFont(Font.PLAIN));
		userLabel.setForeground(Theme.CARD_BG);
		form.add(userLabel, c);
		c.gridx = 1;
		form.add(txuser, c);
		c.gridx = 0;
		c.gridy = 1;
		JLabel passLabel = new JLabel("password:");
		passLabel.setFont(Theme.bodyFont(Font.PLAIN));
		passLabel.setForeground(Theme.CARD_BG);
		form.add(passLabel, c);
		c.gridx = 1;
		form.add(pass, c);
		c.gridx = 1;
		c.gridy = 2;
		c.anchor = GridBagConstraints.CENTER;
		remember.setFont(Theme.bodyFont(Font.PLAIN));
		remember.setForeground(Theme.CARD_BG);
		form.add(remember, c);
		return form;
	}

	private JPanel buildButtons() {
		JPanel buttons = new JPanel();
		buttons.setOpaque(false);
		buttons.setBorder(new EmptyBorder(4, 24, 18, 24));
		Theme.button(blogin, Theme.ACCENT);
		Theme.button(bsignup, Theme.SURFACE);
		buttons.add(blogin);
		buttons.add(bsignup);
		return buttons;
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
