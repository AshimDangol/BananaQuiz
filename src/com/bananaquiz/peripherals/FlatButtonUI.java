package com.bananaquiz.peripherals;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicButtonUI;

/** Game-style pill button: gradient fill, glow on hover, neon focus ring. */
public class FlatButtonUI extends BasicButtonUI {

	private static final int RADIUS = 18;
	private static final Color DISABLED = new Color(90, 98, 112);

	@Override
	public void installUI(JComponent c) {
		super.installUI(c);
		c.setOpaque(false);
		c.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
	}

	@Override
	public void paint(Graphics g, JComponent c) {
		AbstractButton b = (AbstractButton) c;
		ButtonModel model = b.getModel();
		Color base = b.getBackground();
		Color fill = !model.isEnabled() ? DISABLED
				: model.isPressed() ? base.darker().darker()
				: base;
		Graphics2D g2 = (Graphics2D) g.create();
		try {
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
					RenderingHints.VALUE_ANTIALIAS_ON);
			int w = c.getWidth() - 3;
			int h = c.getHeight() - 3;
			int x = 1;
			int y = 1;
			if (model.isPressed()) {
				y += 2;
			}
			// outer glow when hovered: layered translucent rounds
			if (model.isEnabled() && (model.isRollover() || model.isPressed())) {
				Color glow = base.brighter();
				for (int i = 3; i >= 1; i--) {
					g2.setColor(new Color(glow.getRed(), glow.getGreen(), glow.getBlue(),
							26 * i));
					g2.fillRoundRect(x - i, y - i, w + i * 2, h + i * 2,
							RADIUS + i, RADIUS + i);
				}
			}
			// vertical gradient: brighter at the top, arcade cabinet feel
			GradientPaint grad = new GradientPaint(0, y, fill.brighter(), 0, y + h,
					fill.darker());
			g2.setPaint(grad);
			g2.fillRoundRect(x, y, w, h, RADIUS, RADIUS);
			// top sheen line
			g2.setColor(new Color(255, 255, 255, 46));
			g2.setStroke(new BasicStroke(1f));
			g2.drawArc(x + RADIUS / 2, y + 1, w - RADIUS, 2, 0, 180);
			// keyboard focus ring for digit-key players
			if (b.hasFocus() && b.isEnabled()) {
				g2.setColor(Color.WHITE);
				g2.setStroke(new BasicStroke(1.5f));
				g2.drawRoundRect(x + 2, y + 2, w - 4, h - 4, RADIUS - 2, RADIUS - 2);
			}
		} finally {
			g2.dispose();
		}
		super.paint(g, c);
	}
}
