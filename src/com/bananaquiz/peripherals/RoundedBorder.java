package com.bananaquiz.peripherals;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;

import javax.swing.border.AbstractBorder;

/** Rounded outline with a small offset shadow, shared by cards and buttons. */
public class RoundedBorder extends AbstractBorder {

	private static final long serialVersionUID = 1L;
	private static final Color SHADOW = new Color(8, 18, 32, 90);

	/** Corner radius. */
	private final int arc;
	/** Inset from the component edge. */
	private final int pad;

	/** Creates a rounded border.
	 * @param arc corner radius in pixels
	 * @param pad inset from the component edge
	 */
	public RoundedBorder(int arc, int pad) {
		this.arc = arc;
		this.pad = pad;
	}

	@Override
	public Insets getBorderInsets(Component c) {
		return new Insets(pad, pad, pad, pad);
	}

	@Override
	public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
		Graphics2D g2 = (Graphics2D) g.create();
		try {
			g2.setColor(SHADOW);
			g2.drawRoundRect(x + 2, y + 2, width - pad - 2, height - pad - 2, arc, arc);
			g2.setColor(c.getBackground().darker());
			g2.drawRoundRect(x + 1, y + 1, width - pad - 2, height - pad - 2, arc, arc);
		} finally {
			g2.dispose();
		}
	}
}
