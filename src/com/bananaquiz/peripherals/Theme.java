package com.bananaquiz.peripherals;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;

// one place for colors and styling so every window matches
/** Colours, fonts and shared UI helpers for every window.
 */
public class Theme {

	/** Header background.
	 */
	public static final Color HEADER_BG = new Color(30, 58, 95);
	/** Header text.
	 */
	public static final Color HEADER_FG = new Color(255, 255, 255);
	/** Primary button colour.
	 */
	public static final Color ACCENT = new Color(59, 130, 246);
	/** Secondary button colour.
	 */
	public static final Color SURFACE = new Color(100, 116, 139);
	/** Correct-answer flash.
	 */
	public static final Color GOOD = new Color(39, 174, 96);
	/** Wrong-answer flash.
	 */
	public static final Color BAD = new Color(192, 57, 43);
	/** Low-time warning colour.
	 */
	public static final Color WARN = new Color(255, 214, 51);
	/** Card background.
	 */
	public static final Color CARD_BG = new Color(245, 247, 250);
	/** Card border.
	 */
	public static final Color CARD_BORDER = new Color(210, 218, 228);
	/** Body text.
	 */
	public static final Color TEXT = new Color(44, 62, 80);

	static final String UI_FONT = "Segoe UI";
	static final float BODY_SIZE = 14f;
	static final float SMALL_SIZE = 12f;

	// segoe ui on windows, falls back to plain sans on other systems
	/** Segoe UI when present, plain sans elsewhere.
	 * @param style Font style bits
	 * @param size point size
	 * @return a font at the requested size
	 */
	public static Font font(int style, float size) {
		Font f = new Font(UI_FONT, style, (int) size);
		if (!f.getFamily().equalsIgnoreCase(UI_FONT)) {
			f = new Font("SansSerif", style, (int) size);
		}
		return f.deriveFont(size);
	}

	/** @param style Font style bits
	 * @return the standard 14px body font
	 */
	public static Font bodyFont(int style) {
		return font(style, BODY_SIZE);
	}

	/** @param style Font style bits
	 * @return the 12px font for headers and hints
	 */
	public static Font smallFont(int style) {
		return font(style, SMALL_SIZE);
	}

	/** Installs Nimbus (when available) and the default fonts.
	 */
	public static void apply() {
		try {
			for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
				if (info.getName().equals("Nimbus")) {
					UIManager.setLookAndFeel(info.getClassName());
					break;
				}
			}
		} catch (Exception e) {
			System.out.println("nimbus missing, using default");
		}
		UIManager.put("Button.font", bodyFont(Font.PLAIN));
		UIManager.put("Label.font", bodyFont(Font.PLAIN));
		UIManager.put("TextField.font", bodyFont(Font.PLAIN));
		UIManager.put("PasswordField.font", bodyFont(Font.PLAIN));
		UIManager.put("CheckBox.font", bodyFont(Font.PLAIN));
		UIManager.put("ComboBox.font", bodyFont(Font.PLAIN));
		UIManager.put("Table.font", bodyFont(Font.PLAIN));
		UIManager.put("TableHeader.font", smallFont(Font.BOLD));
		UIManager.put("CheckBox.foreground", CARD_BG);
	}

	// flat button, white text, subtle darker edge, lightens on hover
	/** Flat button with hover lightening.
	 * @param b button to style
	 * @param bg resting background colour
	 */
	public static void button(final JButton b, final Color bg) {
		b.setUI(new FlatButtonUI());
		b.setBackground(bg);
		b.setForeground(Color.WHITE);
		b.setFont(bodyFont(Font.PLAIN));
		b.setFocusPainted(false);
	}

	// navy to blue gradient header, nicer than a flat block
	/** Gradient header strip.
	 * @param text banner text
	 * @param size font size
	 * @return the styled header panel
	 */
	public static JPanel banner(String text, int size) {
		final JLabel l = new JLabel(text, JLabel.CENTER);
		l.setFont(font(Font.BOLD, size));
		l.setForeground(HEADER_FG);
		l.setOpaque(false);
		JPanel p = new JPanel(new BorderLayout()) {
			private static final long serialVersionUID = 1L;

			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2 = (Graphics2D) g;
				g2.setPaint(new GradientPaint(0, 0, HEADER_BG, getWidth(), 0, ACCENT));
				g2.fillRect(0, 0, getWidth(), getHeight());
			}
		};
		p.add(l, BorderLayout.CENTER);
		p.setBorder(BorderFactory.createEmptyBorder(14, 12, 14, 12));
		return p;
	}

	/** Rounded outline used by cards and pill buttons.
	 * @param arc corner radius in pixels
	 * @param radius inset from the component edge
	 * @return the rounded border with a small shadow
	 */
	public static javax.swing.border.Border roundedBorder(int arc, int radius) {
		return new RoundedBorder(arc, radius);
	}

	/** @return the standard card border
	 */
	public static javax.swing.border.Border card() {
		return BorderFactory.createCompoundBorder(
				roundedBorder(18, 1),
				BorderFactory.createEmptyBorder(12, 12, 12, 12));
	}

	// every window opens through here: pack, never smaller than its minimum,
	// never bigger than the usable screen, always centered
	/** Packs a window and centres it inside the usable screen area.
	 * @param w window to show
	 */
	public static void openCentered(JFrame w) {
		w.pack();
		Dimension min = w.getMinimumSize();
		int width = Math.max(w.getWidth(), min.width);
		int height = Math.max(w.getHeight(), min.height);
		// taskbar-aware usable area, so it never opens off-screen
		Rectangle max = GraphicsEnvironment.getLocalGraphicsEnvironment()
				.getMaximumWindowBounds();
		width = Math.min(width, max.width);
		height = Math.min(height, max.height);
		w.setSize(width, height);
		w.setLocationRelativeTo(null);
	}
}
