package com.bananaquiz.peripherals;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Random;

import javax.swing.JPanel;
import javax.swing.Timer;

/** Transparent layer that throws a short burst of confetti on a correct answer. */
public class ConfettiLayer extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final int COUNT = 40;
	private static final Color[] COLORS = {
			new Color(255, 214, 51), new Color(39, 174, 96),
			new Color(255, 255, 255), new Color(41, 128, 185)
	};

	/** Horizontal positions. */
	private final double[] x = new double[COUNT];
	/** Vertical positions. */
	private final double[] y = new double[COUNT];
	/** Horizontal velocities. */
	private final double[] vx = new double[COUNT];
	/** Vertical velocities. */
	private final double[] vy = new double[COUNT];
	/** Current angles. */
	private final double[] angle = new double[COUNT];
	/** Spin speeds. */
	private final double[] spin = new double[COUNT];
	/** Colour indexes. */
	private final int[] color = new int[COUNT];
	/** Frames left before a particle dies. */
	private final int[] life = new int[COUNT];
	/** Seeded generator for repeatable bursts. */
	private final Random random = new Random(11L);
	/** Repaint timer. */
	private final Timer timer;
	/** Live particle count. */
	private int active;

	/** Creates an empty overlay; callers add it above the quiz panel. */
	public ConfettiLayer() {
		setOpaque(false);
		timer = new Timer(33, e -> tick());
	}

	/** Starts a new burst from the lower centre of the panel. */
	public void burst() {
		int w = getWidth();
		int h = getHeight();
		for (int i = 0; i < COUNT; i++) {
			x[i] = w / 2.0 + (random.nextDouble() - 0.5) * 120.0;
			y[i] = h - 40.0 - random.nextDouble() * 30.0;
			vx[i] = (random.nextDouble() - 0.5) * 9.0;
			vy[i] = -(5.0 + random.nextDouble() * 7.0);
			angle[i] = random.nextDouble() * 6.28;
			spin[i] = (random.nextDouble() - 0.5) * 0.3;
			color[i] = i % COLORS.length;
			life[i] = 40 + i % 18;
		}
		active = COUNT;
		timer.restart();
		repaint();
	}

	/** Clears all particles and stops the timer, used when a new question loads. */
	public void reset() {
		for (int i = 0; i < COUNT; i++) {
			life[i] = 0;
		}
		active = 0;
		timer.stop();
		repaint();
	}

	/** @return how many particles are still alive */
	public int activeParticles() {
		return active;
	}

	@Override
	public void removeNotify() {
		timer.stop();
		super.removeNotify();
	}

	private void tick() {
		int alive = 0;
		int h = getHeight();
		for (int i = 0; i < COUNT; i++) {
			if (life[i] <= 0) {
				continue;
			}
			x[i] += vx[i];
			y[i] += vy[i];
			vy[i] += 0.22;
			angle[i] += spin[i];
			life[i]--;
			if (y[i] > h || life[i] == 0) {
				life[i] = 0;
			} else {
				alive++;
			}
		}
		active = alive;
		if (alive == 0) {
			timer.stop();
		}
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g.create();
		try {
			for (int i = 0; i < COUNT; i++) {
				if (life[i] <= 0) {
					continue;
				}
				g2.setColor(COLORS[color[i]]);
				g2.rotate(angle[i], x[i], y[i]);
				g2.fillRect((int) x[i] - 4, (int) y[i] - 7, 8, 14);
				g2.rotate(-angle[i], x[i], y[i]);
			}
		} finally {
			g2.dispose();
		}
	}
}
