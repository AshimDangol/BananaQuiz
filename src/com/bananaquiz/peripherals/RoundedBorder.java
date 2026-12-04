package com.bananaquiz.peripherals;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.border.AbstractBorder;

/** Rounded neon rim: a bright outline with a soft glow halo, shared by cards and keys. */
public class RoundedBorder extends AbstractBorder {

	private static final long serialVersionUID = 1L;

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
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
					RenderingHints.VALUE_ANTIALIAS_ON);
			int w = width - pad * 2 - 1;
			int h = height - pad * 2 - 1;
			// one quiet rim: cards should read as panels, not neon signs
			Color rim = Theme.CARD_BORDER;
			g2.setColor(new Color(rim.getRed(), rim.getGreen(), rim.getBlue(), 150));
			g2.setStroke(new java.awt.BasicStroke(1f));
			g2.drawRoundRect(x + pad, y + pad, w, h, arc, arc);
		} finally {
			g2.dispose();
		}
	}
}
