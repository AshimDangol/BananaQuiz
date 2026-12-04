package com.bananaquiz.peripherals;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Random;

import javax.swing.JPanel;
import javax.swing.Timer;

/** Navy gradient with dim drifting bananas, used as the content pane of every window. */
public class AnimatedBackground extends JPanel {

	private static final long serialVersionUID = 1L;

	private static final int SHAPES = 12;
	private static final Color DARK = new Color(11, 22, 38);
	private static final Color[] TINTS = {
			new Color(255, 214, 51), new Color(255, 231, 130),
			new Color(120, 190, 230), new Color(255, 245, 200)
	};
	private static final AlphaComposite GLOW = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.07f);
	private static final AlphaComposite FRUIT = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.16f);

	/** Horizontal positions. */
	private final float[] x = new float[SHAPES];
	/** Vertical positions. */
	private final float[] y = new float[SHAPES];
	/** Drift speeds. */
	private final float[] speed = new float[SHAPES];
	/** Shape sizes. */
	private final float[] size = new float[SHAPES];
	/** Current angles. */
	private final float[] rot = new float[SHAPES];
	/** Rotation speeds. */
	private final float[] spin = new float[SHAPES];
	/** Colour indexes. */
	private final int[] tint = new int[SHAPES];
	/** Seeded generator for repeatable positions. */
	private final Random random = new Random(7L);
	/** Repaint timer. */
	private final Timer timer;
	/** Cached gradient, rebuilt only on resize. */
	private GradientPaint gradient;
	/** Width the gradient was built for. */
	private int cachedW = -1;
	/** Height the gradient was built for. */
	private int cachedH = -1;

	/** Builds the background with fixed starting positions so renders are repeatable. */
	public AnimatedBackground() {
		setOpaque(true);
		for (int i = 0; i < SHAPES; i++) {
			x[i] = random.nextFloat() * 900f;
			y[i] = random.nextFloat() * 600f;
			speed[i] = 0.25f + random.nextFloat() * 0.55f;
			size[i] = 26f + random.nextFloat() * 34f;
			rot[i] = random.nextFloat() * 6.28f;
			spin[i] = (random.nextFloat() - 0.5f) * 0.008f;
			tint[i] = i % TINTS.length;
		}
		timer = new Timer(33, e -> {
			tick();
			repaint();
		});
	}

	/** Starts the animation, also called automatically when the panel is shown. */
	public void start() {
		if (!timer.isRunning()) {
			timer.start();
		}
	}

	@Override
	public void addNotify() {
		super.addNotify();
		start();
	}

	@Override
	public void removeNotify() {
		timer.stop();
		super.removeNotify();
	}

	private void tick() {
		int w = getWidth();
		int h = getHeight();
		if (w <= 0 || h <= 0) {
			return;
		}
		for (int i = 0; i < SHAPES; i++) {
			x[i] += speed[i];
			y[i] += speed[i] * 0.35f;
			rot[i] += spin[i];
			if (x[i] > w + size[i]) {
				x[i] = -size[i];
			}
			if (y[i] > h + size[i]) {
				y[i] = -size[i];
			}
		}
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		int w = getWidth();
		int h = getHeight();
		if (w <= 0 || h <= 0) {
			return;
		}
		Graphics2D g2 = (Graphics2D) g.create();
		try {
			if (gradient == null || cachedW != w || cachedH != h
					|| !gradient.getColor1().equals(Theme.HEADER_BG)) {
				gradient = new GradientPaint(0, 0, Theme.HEADER_BG, 0, h, DARK);
				cachedW = w;
				cachedH = h;
			}
			g2.setPaint(gradient);
			g2.fillRect(0, 0, w, h);
			// three big soft light orbs drifting on sine paths, the way
			// modern game menus light their backgrounds
			float t = (System.nanoTime() / 1000000000f);
			paintOrb(g2, w, h, 0.5f + 0.38f * (float) Math.sin(t * 0.17f),
					0.34f + 0.3f * (float) Math.cos(t * 0.13f),
					0.55f * Math.min(w, h), Theme.ACCENT, 46);
			paintOrb(g2, w, h, 0.22f + 0.3f * (float) Math.sin(t * 0.11f + 2f),
					0.62f + 0.32f * (float) Math.sin(t * 0.19f + 1f),
					0.4f * Math.min(w, h), Theme.NEON, 34);
			paintOrb(g2, w, h, 0.74f + 0.28f * (float) Math.cos(t * 0.15f + 4f),
					0.18f + 0.3f * (float) Math.sin(t * 0.23f + 3f),
					0.42f * Math.min(w, h), new Color(125, 211, 252), 30);
			g2.setComposite(GLOW);
			for (int i = 0; i < SHAPES; i++) {
				g2.setColor(TINTS[tint[i]]);
				g2.fillOval(Math.round(x[i] - size[i]), Math.round(y[i] - size[i]),
						Math.round(size[i] * 2f), Math.round(size[i] * 2f));
			}
			g2.setComposite(FRUIT);
			for (int i = 0; i < SHAPES; i++) {
				int px = Math.round(x[i]);
				int py = Math.round(y[i]);
				int s = Math.round(size[i]);
				g2.rotate(rot[i], px, py);
				g2.drawArc(px, py - s / 2, s * 2, s, 20, 140);
				g2.rotate(-rot[i], px, py);
			}
		} finally {
			g2.dispose();
		}
	}

	// one soft radial light, centre to transparent
	private void paintOrb(Graphics2D g2, int w, int h, float fx, float fy,
			float radius, Color c, int alpha) {
		float cx = fx * w;
		float cy = fy * h;
		if (cx < -radius || cy < -radius || cx > w + radius || cy > h + radius) {
			return;
		}
		java.awt.geom.Point2D.Float center = new java.awt.geom.Point2D.Float(cx, cy);
		float[] dist = { 0f, 1f };
		Color[] cols = { new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha),
				new Color(c.getRed(), c.getGreen(), c.getBlue(), 0) };
		g2.setPaint(new java.awt.RadialGradientPaint(center, radius, dist, cols));
		g2.fillRect(0, 0, w, h);
	}
}
