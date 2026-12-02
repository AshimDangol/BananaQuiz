package com.bananaquiz.peripherals;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicButtonUI;

/** Flat rounded button painter, so no look-and-feel draws square corners. */
public class FlatButtonUI extends BasicButtonUI {

	private static final int RADIUS = 18;
	private static final Color DISABLED = new Color(120, 130, 140);

	@Override
	public void installUI(JComponent c) {
		super.installUI(c);
		c.setOpaque(false);
		c.setBorder(BorderFactory.createEmptyBorder(11, 20, 11, 20));
	}

	@Override
	public void paint(Graphics g, JComponent c) {
		AbstractButton b = (AbstractButton) c;
		ButtonModel model = b.getModel();
		Color base = b.getBackground();
		Color fill = !model.isEnabled() ? DISABLED
				: model.isPressed() ? base.darker()
				: model.isRollover() ? base.brighter() : base;
		Graphics2D g2 = (Graphics2D) g.create();
		try {
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
					RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(fill);
			g2.fillRoundRect(1, 1, c.getWidth() - 2, c.getHeight() - 2, RADIUS, RADIUS);
		} finally {
			g2.dispose();
		}
		super.paint(g, c);
	}
}
