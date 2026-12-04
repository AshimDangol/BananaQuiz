package com.bananaquiz.peripherals;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;

import javax.swing.JComponent;

/** Circular countdown ring with the seconds inside, arcade HUD style.
 * The ring drains clockwise and pulses yellow in the last five seconds.
 */
public class RingTimer extends JComponent {

	private static final long serialVersionUID = 1L;
	private static final int SIZE = 76;
	private static final int RING = 8;

	/** Seconds left, painted in the middle. */
	int left = 20;
	/** Round length the ring drains against. */
	int total = 20;
	/** Pulses in the last seconds when true. */
	boolean warn = false;
	/** Alternates the warn colour for the urgency pulse. */
	boolean hot = false;

	/** Builds a ring showing a full 20s round. */
	public RingTimer() {
		setPreferredSize(new Dimension(SIZE, SIZE));
		setOpaque(false);
	}

	/** Updates the drain and the number.
	 * @param secondsLeft seconds remaining
	 * @param totalSeconds round length
	 */
	public void setValue(int secondsLeft, int totalSeconds) {
		this.left = secondsLeft;
		this.total = totalSeconds;
		repaint();
	}

	/** Turns the last-seconds pulse on or off.
	 * @param on true to pulse
	 */
	public void setWarn(boolean on) {
		this.warn = on;
		if (!on) {
			hot = false;
		}
		repaint();
	}

	/** Flips between warn and danger during the pulse.
	 */
	public void togglePulse() {
		hot = !hot;
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		try {
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
					RenderingHints.VALUE_ANTIALIAS_ON);
			int d = SIZE - RING - 2;
			int x = (getWidth() - d) / 2;
			int y = (getHeight() - d) / 2;
			// track
			g2.setStroke(new java.awt.BasicStroke(RING, java.awt.BasicStroke.CAP_ROUND,
					java.awt.BasicStroke.JOIN_ROUND));
			g2.setColor(new Color(255, 255, 255, 40));
			g2.draw(new Arc2D.Double(x, y, d, d, 0, 360, Arc2D.OPEN));
			// drain: accent normally, warn (flipping to danger) in the pulse phase
			Color c = warn ? (hot ? Theme.BAD : Theme.WARN) : Theme.ACCENT;
			float frac = total <= 0 ? 0f : (float) left / total;
			if (frac > 0f) {
				// glow behind the arc
				g2.setStroke(new java.awt.BasicStroke(RING + 6,
						java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
				g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 70));
				g2.draw(new Arc2D.Double(x, y, d, d, 90, -360f * frac, Arc2D.OPEN));
				g2.setStroke(new java.awt.BasicStroke(RING, java.awt.BasicStroke.CAP_ROUND,
						java.awt.BasicStroke.JOIN_ROUND));
				g2.setColor(c);
				g2.draw(new Arc2D.Double(x, y, d, d, 90, -360f * frac, Arc2D.OPEN));
			}
			// seconds inside
			g2.setColor(warn ? Theme.WARN : Color.WHITE);
			g2.setFont(Theme.font(Font.BOLD, 22));
			String s = String.valueOf(Math.max(left, 0));
			int w = g2.getFontMetrics().stringWidth(s);
			g2.drawString(s, getWidth() / 2 - w / 2,
					getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
		} finally {
			g2.dispose();
		}
	}
}
