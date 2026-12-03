/*
 * Copyright (c) 2026, dan <dan@tate.nz>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON
 * ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package nz.tate.bankstanding;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.util.AsyncBufferedImage;
import net.runelite.client.util.ImageUtil;

/**
 * The side panel's pets, one square each like the calendar's days: a dark shape for one you
 * haven't found, grey when it's put away, and in colour, ringed in the accent, when it's out
 * with you. Clicking one you have puts it away or brings it out, as the collection log does.
 */
class PetsCard extends JComponent
{
	private static final Color CELL = new Color(52, 52, 52);
	private static final Color CELL_HOVER = new Color(64, 64, 64);
	private static final Color SHADOW = new Color(30, 30, 30);
	private static final int GAP = 6;
	private static final int HEIGHT = 50;

	/** One pet as the card shows it. */
	static final class Pet
	{
		final String key;
		final String name;
		final int icon;
		final int tint;
		final int rate;
		final int count;
		final boolean out;

		Pet(String key, String name, int icon, int tint, int rate, int count, boolean out)
		{
			this.key = key;
			this.name = name;
			this.icon = icon;
			this.tint = tint;
			this.rate = rate;
			this.count = count;
			this.out = out;
		}

		boolean owned()
		{
			return count > 0;
		}
	}

	private final BiFunction<Integer, Integer, Image> icons;
	private final Consumer<String> onToggle;
	/** Grey and shadow copies of each loaded icon, so they're made once. */
	private final Map<Image, BufferedImage> greys = new IdentityHashMap<>();
	private final Map<Image, BufferedImage> shadows = new IdentityHashMap<>();
	private List<Pet> pets = new ArrayList<>();
	/** Icons still loading are watched, and drawn (and greyed) only once they've loaded. */
	private final Map<Image, Boolean> loaded = new IdentityHashMap<>();
	private int hovered = -1;

	/** {@code icons} gives an item's icon, tinted (0 for none); {@code onToggle} puts a pet away or brings it out. */
	PetsCard(BiFunction<Integer, Integer, Image> icons, Consumer<String> onToggle)
	{
		this.icons = icons;
		this.onToggle = onToggle;
		setPreferredSize(new Dimension(10, HEIGHT));
		MouseAdapter mouse = new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent e)
			{
				int at = petAt(e.getX());
				if (at >= 0 && pets.get(at).owned())
				{
					onToggle.accept(pets.get(at).key);
				}
			}

			@Override
			public void mouseMoved(MouseEvent e)
			{
				int at = petAt(e.getX());
				if (at != hovered)
				{
					hovered = at;
					setToolTipText(at < 0 ? null : tip(pets.get(at)));
					setCursor(Cursor.getPredefinedCursor(at >= 0 && pets.get(at).owned() ? Cursor.HAND_CURSOR
						: Cursor.DEFAULT_CURSOR));
					repaint();
				}
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				hovered = -1;
				repaint();
			}
		};
		addMouseListener(mouse);
		addMouseMotionListener(mouse);
	}

	void show(List<Pet> pets)
	{
		this.pets = pets;
		if (hovered >= 0 && hovered < pets.size())
		{
			setToolTipText(tip(pets.get(hovered)));
		}
		repaint();
	}

	/** "2/3 pets", for the card's heading. */
	String summary()
	{
		int owned = 0;
		for (Pet pet : pets)
		{
			if (pet.owned())
			{
				owned++;
			}
		}
		return owned + "/" + pets.size() + " pets";
	}

	private static String tip(Pet pet)
	{
		String rate = "1/" + NumberFormat.getIntegerInstance(Locale.ENGLISH).format(pet.rate);
		if (!pet.owned())
		{
			return "<html>Not found yet<br>" + rate + "</html>";
		}
		return "<html>" + pet.name + (pet.count > 1 ? " x" + pet.count : "") + "<br>"
			+ (pet.out ? "Keeps you company. Click to put it away." : "Put away. Click to bring it out.") + "</html>";
	}

	private int cellWidth()
	{
		int n = Math.max(1, pets.size());
		return (getWidth() - (n - 1) * GAP) / n;
	}

	private int cellX(int index)
	{
		int n = Math.max(1, pets.size());
		int left = (getWidth() - (n * cellWidth() + (n - 1) * GAP)) / 2;
		return left + index * (cellWidth() + GAP);
	}

	private int petAt(int x)
	{
		for (int i = 0; i < pets.size(); i++)
		{
			if (x >= cellX(i) && x < cellX(i) + cellWidth())
			{
				return i;
			}
		}
		return -1;
	}

	/** Whether an icon has loaded; one still loading repaints the card when it has. */
	private boolean ready(Image icon)
	{
		if (!(icon instanceof AsyncBufferedImage))
		{
			return true;
		}
		Boolean done = loaded.get(icon);
		if (done == null)
		{
			loaded.put(icon, false);
			((AsyncBufferedImage) icon).onLoaded(() -> SwingUtilities.invokeLater(() ->
			{
				loaded.put(icon, true);
				greys.remove(icon);
				shadows.remove(icon);
				repaint();
			}));
			return false;
		}
		return done;
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		int w = cellWidth();
		int h = getHeight();
		for (int i = 0; i < pets.size(); i++)
		{
			Pet pet = pets.get(i);
			int x = cellX(i);
			g2.setColor(i == hovered && pet.owned() ? CELL_HOVER : CELL);
			g2.fillRoundRect(x, 0, w, h, 4, 4);
			if (pet.out)
			{
				g2.setColor(PanelGraphs.accent());
				g2.setStroke(new java.awt.BasicStroke(2f));
				g2.drawRoundRect(x + 1, 1, w - 2, h - 2, 4, 4);
			}
			Image icon = icons.apply(pet.icon, pet.tint);
			BufferedImage drawn = icon instanceof BufferedImage && ready(icon) ? (BufferedImage) icon : null;
			if (drawn != null)
			{
				Image shown = pet.out ? drawn : pet.owned() ? greys.computeIfAbsent(icon, k -> ImageUtil.grayscaleImage(drawn))
					: shadows.computeIfAbsent(icon, k -> ImageUtil.fillImage(drawn, SHADOW));
				int iw = drawn.getWidth();
				int ih = drawn.getHeight();
				g2.drawImage(shown, x + (w - iw) / 2, (h - ih) / 2, null);
			}
			if (pet.count > 1)
			{
				g2.setFont(FontManager.getRunescapeSmallFont());
				FontMetrics metrics = g2.getFontMetrics();
				String count = "x" + pet.count;
				g2.setColor(pet.out ? Color.WHITE : ColorScheme.LIGHT_GRAY_COLOR);
				g2.drawString(count, x + w - metrics.stringWidth(count) - 4, h - 4);
			}
		}
		g2.dispose();
	}
}
