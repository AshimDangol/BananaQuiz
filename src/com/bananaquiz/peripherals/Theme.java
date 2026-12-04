package com.bananaquiz.peripherals;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

// one place for colors and styling so every window matches
/** Colours, fonts and shared UI helpers for every window.
 */
public class Theme {

	// colours are reassigned by setDark(), so they cannot be final; the
	// light palette is the default and matches the original design
	/** Header background.
	 */
	public static Color HEADER_BG = new Color(30, 58, 95);
	/** Header text.
	 */
	public static final Color HEADER_FG = new Color(255, 255, 255);
	/** Primary button colour.
	 */
	public static Color ACCENT = new Color(59, 130, 246);
	/** Secondary button colour.
	 */
	public static Color SURFACE = new Color(100, 116, 139);
	/** Hints and captions: readable, but quieter than body text.
	 */
	public static Color MUTED = new Color(100, 116, 139);
	/** Correct-answer flash.
	 */
	public static Color GOOD = new Color(39, 174, 96);
	/** Wrong-answer flash.
	 */
	public static Color BAD = new Color(192, 57, 43);
	/** Low-time warning colour.
	 */
	public static final Color WARN = new Color(255, 214, 51);
	/** Neon game accent (banana yellow).
	 */
	public static Color NEON = new Color(255, 214, 51);
	/** Card background.
	 */
	public static Color CARD_BG = new Color(245, 247, 250);
	/** Card border.
	 */
	public static Color CARD_BORDER = new Color(210, 218, 228);
	/** Body text.
	 */
	public static Color TEXT = new Color(44, 62, 80);

	/** Whether the dark palette is active; the game look is the default. */
	private static boolean dark = true;

	static {
		applyPalette();
	}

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

	/** Installs FlatLaf (when on the module path) and the default fonts.
	 */
	public static void apply() {
		installLaf();
		styleDefaults();
	}

	// flatlaf setup resets the UI defaults, so this runs after every install
	private static void styleDefaults() {
		UIManager.put("Button.font", bodyFont(Font.PLAIN));
		UIManager.put("Label.font", bodyFont(Font.PLAIN));
		UIManager.put("TextField.font", bodyFont(Font.PLAIN));
		UIManager.put("PasswordField.font", bodyFont(Font.PLAIN));
		UIManager.put("CheckBox.font", bodyFont(Font.PLAIN));
		UIManager.put("ComboBox.font", bodyFont(Font.PLAIN));
		UIManager.put("Table.font", bodyFont(Font.PLAIN));
		UIManager.put("TableHeader.font", smallFont(Font.BOLD));
		UIManager.put("CheckBox.foreground", TEXT);
		UIManager.put("CheckBox.background", CARD_BG);
		UIManager.put("CheckBox.opaque", false);
		UIManager.put("ComboBox.background", CARD_BG);
		UIManager.put("ComboBox.foreground", TEXT);
		UIManager.put("ComboBox.border", BorderFactory.createLineBorder(CARD_BORDER));
		// inputs sit on the card, not on flatlaf's grey
		UIManager.put("TextField.background", CARD_BG);
		UIManager.put("TextField.foreground", TEXT);
		UIManager.put("PasswordField.background", CARD_BG);
		UIManager.put("PasswordField.foreground", TEXT);
		// rows and headers follow the palette instead of the laf default
		UIManager.put("Table.background", CARD_BG);
		UIManager.put("Table.foreground", TEXT);
		UIManager.put("Table.selectionBackground", ACCENT);
		UIManager.put("Table.selectionForeground", Color.WHITE);
		UIManager.put("Table.gridColor", CARD_BORDER);
		UIManager.put("TableHeader.background", SURFACE);
		UIManager.put("TableHeader.foreground", TEXT);
	}

	private static void installLaf() {
		try {
			if (dark) {
				FlatDarkLaf.setup();
			} else {
				FlatLightLaf.setup();
			}
			return;
		} catch (Throwable flatMissing) {
			// flatlaf jar not on the module path, fall back to nimbus
		}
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
	}

	// dark palette: same roles, night values; buttons keep white text
	private static void applyPalette() {
		if (dark) {
			HEADER_BG = new Color(15, 23, 42);
			ACCENT = new Color(96, 165, 250);
			SURFACE = new Color(71, 85, 105);
			MUTED = new Color(148, 163, 184);
			GOOD = new Color(74, 222, 128);
			BAD = new Color(248, 113, 113);
			NEON = new Color(255, 214, 51);
			CARD_BG = new Color(30, 41, 59);
			CARD_BORDER = new Color(96, 165, 250);
			TEXT = new Color(226, 232, 240);
		} else {
			HEADER_BG = new Color(30, 58, 95);
			ACCENT = new Color(59, 130, 246);
			SURFACE = new Color(100, 116, 139);
			MUTED = new Color(100, 116, 139);
			GOOD = new Color(39, 174, 96);
			BAD = new Color(192, 57, 43);
			NEON = new Color(255, 214, 51);
			CARD_BG = new Color(245, 247, 250);
			CARD_BORDER = new Color(120, 160, 220);
			TEXT = new Color(44, 62, 80);
		}
	}

	/** Switches the light and dark palettes live.
	 * @param on true for the dark palette
	 */
	public static void setDark(final boolean on) {
		dark = on;
		applyPalette();
		installLaf();
		styleDefaults();
		// every open window restyles itself; card backgrounds and the
		// animated backdrop read the palette while painting
		for (Window w : Window.getWindows()) {
			SwingUtilities.updateComponentTreeUI(w);
			w.repaint();
		}
	}

	/** @return whether the dark palette is active
	 */
	public static boolean isDark() {
		return dark;
	}

	// flat button, white text, subtle darker edge, lightens on hover
	/** Flat button with hover lightening and a keyboard focus ring.
	 * @param b button to style
	 * @param bg resting background colour
	 */
	public static void button(final JButton b, final Color bg) {
		b.setUI(new FlatButtonUI());
		b.setBackground(bg);
		b.setForeground(Color.WHITE);
		b.setFont(bodyFont(Font.PLAIN));
		b.setFocusPainted(false);
		b.setMargin(new Insets(8, 16, 8, 16));
	}

	// arcade number key: dark keycap, neon digit, square-ish and big
	/** Styles a digit key with a dark keycap and a bright number.
	 * @param b key button
	 */
	public static void key(final JButton b) {
		b.setUI(new FlatButtonUI());
		b.setBackground(SURFACE);
		b.setForeground(Color.WHITE);
		b.setFont(font(Font.BOLD, 20));
		b.setFocusPainted(false);
		b.setMargin(new Insets(10, 10, 10, 10));
		b.setPreferredSize(new Dimension(64, 56));
	}

	// glowing arcade title strip, painted by hand for the neon glow
	/** Gradient header strip with a glowing uppercase game title.
	 * @param text banner text
	 * @param size font size
	 * @return the styled header panel
	 */
	public static JPanel banner(final String text, final int size) {
		final String spaced = text.toUpperCase().replaceAll("(.)", "$1 ");
		final Font titleFont = font(Font.BOLD, size);
		JPanel p = new JPanel(new BorderLayout()) {
			private static final long serialVersionUID = 1L;

			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2 = (Graphics2D) g;
				g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
						java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
				g2.setPaint(new GradientPaint(0, 0, HEADER_BG, getWidth(), 0, ACCENT));
				g2.fillRect(0, 0, getWidth(), getHeight());
				// soft dark vignette so the glow pops
				g2.setColor(new Color(6, 12, 24, 70));
				g2.fillRect(0, 0, getWidth(), getHeight());
				FontMetrics fm = g2.getFontMetrics(titleFont);
				int tx = (getWidth() - fm.stringWidth(spaced)) / 2;
				int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
				// glow: translucent neon copies, then the sharp white text
				g2.setFont(titleFont);
				for (int i = 3; i >= 1; i--) {
					g2.setColor(new Color(NEON.getRed(), NEON.getGreen(), NEON.getBlue(),
							40 * i));
					g2.drawString(spaced, tx, ty + i / 2);
				}
				g2.setColor(Color.WHITE);
				g2.drawString(spaced, tx, ty);
			}
		};
		p.setBorder(BorderFactory.createEmptyBorder(18, 12, 18, 12));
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
		return card(12);
	}

	/** @param pad inner padding in pixels
	 * @return the standard card border with a custom padding
	 */
	public static javax.swing.border.Border card(final int pad) {
		return BorderFactory.createCompoundBorder(
				roundedBorder(18, 1),
				BorderFactory.createEmptyBorder(pad, pad, pad, pad));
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

	/** Packs a window and opens it maximised.
	 * @param w window to show
	 */
	public static void openMaximized(JFrame w) {
		w.pack();
		w.setExtendedState(w.getExtendedState() | JFrame.MAXIMIZED_BOTH);
	}

	// small-window cards never shrink below this; quiz (capped) is exempt
	private static final int MIN_COLUMN_WIDTH = 600;

	// BorderLayout stretches both dimensions; this wrapper keeps width capped
	/** Centres content in a card column of at most maxWidth.
	 * @param content panel to wrap in a card
	 * @param maxWidth cap on the card width in pixels
	 * @return the column panel to add as BorderLayout.CENTER
	 */
	public static JPanel column(final JPanel content, final int maxWidth) {
		content.setOpaque(true);
		content.setBackground(CARD_BG);
		content.setBorder(card(16));
		return wrap(content, maxWidth, false, MIN_COLUMN_WIDTH, false);
	}

	/** A card that fills both the width and the height available to it.
	 * @param content panel to wrap in a card
	 * @param maxWidth cap on the card width in pixels
	 * @return the column panel to add as BorderLayout.CENTER
	 */
	public static JPanel fillColumn(final JPanel content, final int maxWidth) {
		content.setOpaque(true);
		content.setBackground(CARD_BG);
		content.setBorder(card(16));
		return wrap(content, maxWidth, true, 0, true);
	}

	/** Caps content width at maxWidth and lets it fill the available height.
	 * A GridBagLayout falls back to minimum sizes for the whole grid when the
	 * preferred height exceeds the frame, which collapsed the quiz column to
	 * 314px; this wrapper squeezes toward the frame instead of the minimum.
	 * @param content panel to wrap
	 * @param maxWidth cap on the content width in pixels
	 * @return the column panel to add to a BorderLayout
	 */
	public static JPanel capped(final JPanel content, final int maxWidth) {
		return wrap(content, maxWidth, true, 0, false);
	}

	// width at preferred capped and centred; height fills when fillHeight,
	// otherwise centred at preferred like a floating card
	private static JPanel wrap(final JPanel content, final int maxWidth,
			final boolean fillHeight, final int minWidth, final boolean fillWidth) {
		JPanel holder = new JPanel() {
			private static final long serialVersionUID = 1L;

			@Override
			public void doLayout() {
				java.awt.Component c = getComponent(0);
				Dimension pref = c.getPreferredSize();
				int cap = Math.min(maxWidth, getWidth());
				int w = fillWidth ? Math.min(maxWidth, getWidth())
						: Math.max(Math.min(pref.width, cap), Math.min(minWidth, cap));
				int h = fillHeight ? getHeight() : Math.min(pref.height, getHeight());
				c.setBounds((getWidth() - w) / 2, (getHeight() - h) / 2, w, h);
			}

			@Override
			public Dimension getPreferredSize() {
				Dimension d = getComponent(0).getPreferredSize();
				return new Dimension(Math.min(d.width, maxWidth), d.height);
			}

			@Override
			public Dimension getMinimumSize() {
				return getComponent(0).getMinimumSize();
			}
		};
		holder.setOpaque(false);
		holder.add(content);
		return holder;
	}
}
