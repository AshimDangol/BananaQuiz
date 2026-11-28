package com.bananaquiz.peripherals;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.function.IntConsumer;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JRootPane;
import javax.swing.KeyStroke;

/** Binds the number row and numpad to the quiz's answer method. */
public final class QuizKeyBindings {

	/** Installs digit bindings in the focused-window input map.
	 * @param root root pane of the quiz window
	 * @param handler receives the digit 0-9
	 */
	public static void install(JRootPane root, IntConsumer handler) {
		InputMap input = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
		ActionMap actions = root.getActionMap();
		for (int d = 0; d < 10; d++) {
			String command = "digit-" + d;
			input.put(KeyStroke.getKeyStroke(KeyEvent.VK_0 + d, 0), command);
			input.put(KeyStroke.getKeyStroke(KeyEvent.VK_NUMPAD0 + d, 0), command);
			actions.put(command, new DigitAction(command, handler));
		}
	}

	private static final class DigitAction extends AbstractAction {
		private static final long serialVersionUID = 1L;
		private final int digit;
		private final IntConsumer handler;

		DigitAction(String command, IntConsumer handler) {
			super(command);
			this.digit = Character.digit(command.charAt(6), 10);
			this.handler = handler;
		}

		public void actionPerformed(ActionEvent e) {
			handler.accept(digit);
		}
	}
}
