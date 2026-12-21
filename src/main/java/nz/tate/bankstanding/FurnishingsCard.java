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

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.ui.components.colorpicker.ColorPickerManager;
import net.runelite.client.ui.components.colorpicker.RuneliteColorPicker;
import nz.tate.bankstanding.core.Furnishings;
import nz.tate.bankstanding.core.Unlocks;

/**
 * The side panel's Furnishings: a preview of the look laid out now, then the look you're
 * editing (or Auto), its rug, colour, seat and extras, from what you've unlocked, and a pin for
 * the bank you're standing at. Each part has its label above it, so the controls get the
 * panel's whole width. Painted in the same squares as the calendar, so it fits the other cards.
 * Rebuilt only when something it shows changes. Changes go to the plugin, which saves them and
 * sends the new state back.
 */
class FurnishingsCard extends JPanel
{
	/** The calendar's empty square, and a step lighter for its edge and when hovered. */
	private static final Color CELL = new Color(52, 52, 52);
	private static final Color CELL_EDGE = new Color(64, 64, 64);
	private static final Color CELL_HOVER = new Color(72, 72, 72);
	private static final Color DIVIDER = ColorScheme.DARK_GRAY_COLOR;
	private static final int SECTION_GAP = 9;
	private static final int LABEL_GAP = 4;
	private static final int CELL_GAP = 4;
	private static final int CELL_HEIGHT = 22;
	/** The card's inside width, for wrapping notes before they're laid out. */
	private static final int INSIDE_WIDTH = PluginPanel.PANEL_WIDTH - 38;

	/** A copy of what the card shows, made on the client thread. */
	static final class View
	{
		final Furnishings.Owned owned;
		final Furnishings.Saved saved;
		/** The bank you're standing at, and its name, or null. */
		final String bank;
		final String bankName;
		/** The look laid out right now. */
		final int showing;
		/** What's laid out right now, for the preview. */
		final Furnishings.Shown shown;

		View(Furnishings.Owned owned, Furnishings.Saved saved, String bank, String bankName, int showing)
		{
			this.owned = owned;
			this.saved = copy(saved);
			this.bank = bank;
			this.bankName = bankName;
			this.showing = showing;
			this.shown = Furnishings.shown(this.saved, owned, bank);
		}

		private static Furnishings.Saved copy(Furnishings.Saved saved)
		{
			Furnishings.Saved copy = new Furnishings.Saved();
			copy.looks.clear();
			for (Furnishings.Look look : saved.looks)
			{
				copy.looks.add(look.copy());
			}
			copy.auto = saved.auto.copy();
			copy.chosen = saved.chosen;
			copy.pins.putAll(saved.pins);
			return copy;
		}

		/** Whether there's anything to choose yet: a rug, or a drop that unlocks something. */
		boolean worthShowing()
		{
			return owned.level >= Unlocks.Rug.WORN.level || owned.drops() > 0;
		}

		/** Everything the card shows, to tell when it needs building again. */
		String signature()
		{
			StringBuilder s = new StringBuilder();
			s.append(owned.level).append(owned.dye).append(owned.crystal).append(owned.goldLeaf).append(owned.boothKey).append(owned.ledger)
				.append('|').append(saved.chosen).append('|').append(bank).append('|').append(showing).append('|')
				.append(bank == null ? null : saved.pins.get(bank));
			for (int i = 0; i <= Furnishings.LOOKS; i++)
			{
				Furnishings.Look look = saved.look(i);
				s.append('|').append(look.name).append(',').append(look.rug).append(',').append(look.seat).append(',')
					.append(look.dye).append(',').append(look.goldLeaf).append(look.riches).append(look.goldenBooth)
					.append(look.goldenBankers).append(look.table);
			}
			return s.toString();
		}
	}

	private final Consumer<Consumer<Furnishings.Saved>> furnish;
	private final ColorPickerManager colorPicker;
	/** Beside the card's heading: which look is out. */
	private final JLabel status = new JLabel();
	private String shownSignature;

	FurnishingsCard(Consumer<Consumer<Furnishings.Saved>> furnish, ColorPickerManager colorPicker)
	{
		this.furnish = furnish;
		this.colorPicker = colorPicker;
		setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
		setOpaque(false);
		status.setFont(FontManager.getRunescapeSmallFont());
		status.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
	}

	/** For the card's heading. */
	JLabel status()
	{
		return status;
	}

	/** Shows this state; false if there's nothing to choose yet, so the card can hide. */
	boolean show(View view)
	{
		String signature = view.signature();
		if (!signature.equals(shownSignature))
		{
			shownSignature = signature;
			build(view);
		}
		return view.worthShowing();
	}

	private void build(View view)
	{
		removeAll();
		Furnishings.Owned owned = view.owned;
		Furnishings.Saved saved = view.saved;
		int number = saved.chosen == Furnishings.AUTO && !owned.auto() ? 0 : saved.chosen;
		Furnishings.Look look = saved.look(number);
		status.setText(view.bank != null && saved.pins.containsKey(view.bank) ? "Pinned here" : "");

		section(preview(view), 0);

		// Which look you're editing: three of your own, then Auto once you have the dye.
		List<String> names = new ArrayList<>();
		List<String> tips = new ArrayList<>();
		for (int i = 0; i < Furnishings.LOOKS; i++)
		{
			names.add(saved.looks.get(i).name);
			tips.add(saved.looks.get(i).name + ": click to wear it and change it below");
		}
		if (owned.auto())
		{
			names.add("Auto");
			tips.add("Like a saved look, but the rug's colour matches the bank");
		}
		Pills looks = new Pills(names, tips, number, picked -> furnish.accept(s -> s.chosen = picked));
		JLabel rename = link("Rename", () -> rename(look, number));
		rename.setVisible(number != Furnishings.AUTO);
		section(labelled("Saved looks", rename, looks), SECTION_GAP);
		section(note(number == Furnishings.AUTO
			? "Auto: banks with a theme pick the rug's colour, sand in the desert, crystal in Prifddinas."
			: "Each keeps its own rug, colour and seat. Click one to wear it; changes below save to it."), LABEL_GAP);

		// The rug, as little rugs to click.
		List<Unlocks.Rug> rugs = owned.rugs();
		if (!rugs.isEmpty())
		{
			Unlocks.Rug rug = Furnishings.shown(saved, owned, null).rug;
			Unlocks.Rug current = number == view.showing || view.bank == null ? view.shown.rug : rug;
			current = lookRug(look, owned, current);
			List<RugSwatch> swatches = new ArrayList<>();
			int selected = 0;
			for (Unlocks.Rug each : rugs)
			{
				if (each == current)
				{
					selected = swatches.size();
				}
				swatches.add(new RugSwatch(each, Furnishings.name(each)));
			}
			int dye = owned.dye ? look.dye : Furnishings.NO_DYE;
			List<Integer> locked = new ArrayList<>();
			for (Unlocks.Rug each : Unlocks.Rug.values())
			{
				if (each != Unlocks.Rug.NONE && !rugs.contains(each))
				{
					locked.add(each.level);
				}
			}
			Rugs picker = new Rugs(swatches, locked, selected, dye,
				picked -> furnish.accept(s -> s.look(number).rug = rugs.get(picked).name()));
			section(labelled("Rug: " + Furnishings.name(current), null, picker), SECTION_GAP);
		}

		// The Bank dye's colour.
		if (owned.dye)
		{
			boolean dyed = look.dye != Furnishings.NO_DYE;
			JLabel undye = link("Undye", () -> furnish.accept(s -> s.look(number).dye = Furnishings.NO_DYE));
			undye.setVisible(dyed);
			String heading = number == Furnishings.AUTO ? "Colour elsewhere" : "Colour";
			section(labelled(heading, undye, new ColourBar(look.dye, () -> pickColour(look, number))), SECTION_GAP);
		}

		// The seat.
		List<Unlocks.Seat> seats = owned.seats();
		if (!seats.isEmpty())
		{
			Unlocks.Seat current = lookSeat(look, owned);
			List<String> seatNames = new ArrayList<>();
			int selected = 0;
			for (Unlocks.Seat seat : seats)
			{
				if (seat == current)
				{
					selected = seatNames.size();
				}
				seatNames.add(shortName(seat));
			}
			List<String> seatTips = new ArrayList<>();
			for (Unlocks.Seat seat : seats)
			{
				seatTips.add(Furnishings.name(seat));
			}
			Pills picker = new Pills(seatNames, seatTips, selected,
				picked -> furnish.accept(s -> s.look(number).seat = seats.get(picked).name()));
			section(labelled("Seat", null, picker), SECTION_GAP);
		}

		// The extras, as switches.
		List<JComponent> extras = new ArrayList<>();
		if (owned.goldLeaf && Furnishings.gildable(lookSeat(look, owned)))
		{
			extras.add(toggle("Gild the " + Furnishings.name(lookSeat(look, owned)).toLowerCase(), look.goldLeaf,
				on -> furnish.accept(s -> s.look(number).goldLeaf = on)));
		}
		if (Unlocks.table(owned.level))
		{
			extras.add(toggle("Side table", look.table, on -> furnish.accept(s -> s.look(number).table = on)));
		}
		if (owned.level >= Unlocks.MAX)
		{
			extras.add(toggle("Coins and gold bars", look.riches, on -> furnish.accept(s -> s.look(number).riches = on)));
		}
		if (owned.boothKey)
		{
			extras.add(toggle("Sparkle over me", look.goldenBooth,
				on -> furnish.accept(s -> s.look(number).goldenBooth = on)));
		}
		if (owned.ledger)
		{
			extras.add(toggle("Golden bankers", look.goldenBankers,
				on -> furnish.accept(s -> s.look(number).goldenBankers = on)));
		}
		if (!extras.isEmpty())
		{
			JPanel list = column();
			for (JComponent extra : extras)
			{
				if (list.getComponentCount() > 0)
				{
					list.add(Box.createVerticalStrut(5));
				}
				list.add(extra);
			}
			section(labelled("Extras", null, list), SECTION_GAP);
		}

		// Pinning a look to the bank you're at.
		if (view.bank != null)
		{
			Integer pinned = saved.pins.get(view.bank);
			List<String> pinNames = new ArrayList<>();
			List<String> pinTips = new ArrayList<>();
			pinNames.add("Off");
			pinTips.add("Use the look you pick above");
			for (int i = 0; i < Furnishings.LOOKS; i++)
			{
				pinNames.add(saved.looks.get(i).name);
				pinTips.add("Wear " + saved.looks.get(i).name + " whenever you stand here");
			}
			String bank = view.bank;
			Pills pin = new Pills(pinNames, pinTips, pinned == null ? 0 : pinned + 1, picked -> furnish.accept(s ->
			{
				if (picked <= 0)
				{
					s.pins.remove(bank);
				}
				else
				{
					s.pins.put(bank, picked - 1);
				}
			}));
			JPanel block = column();
			block.setBorder(new javax.swing.border.CompoundBorder(new MatteBorder(1, 0, 0, 0, DIVIDER),
				new EmptyBorder(SECTION_GAP, 0, 0, 0)));
			block.add(labelled("Pin a look to " + view.bankName, null, pin));
			if (pinned != null && pinned != number)
			{
				block.add(Box.createVerticalStrut(LABEL_GAP));
				block.add(note(saved.look(pinned).name + " is pinned here, so it's the one out now."));
			}
			section(block, SECTION_GAP + 2);
		}
		revalidate();
		repaint();
	}

	/** The rug a look asks for, if you have it, else your best. */
	private static Unlocks.Rug lookRug(Furnishings.Look look, Furnishings.Owned owned, Unlocks.Rug fallback)
	{
		for (Unlocks.Rug rug : owned.rugs())
		{
			if (rug.name().equals(look.rug))
			{
				return rug;
			}
		}
		return Unlocks.rug(owned.level) != Unlocks.Rug.NONE ? Unlocks.rug(owned.level) : fallback;
	}

	private static Unlocks.Seat lookSeat(Furnishings.Look look, Furnishings.Owned owned)
	{
		for (Unlocks.Seat seat : owned.seats())
		{
			if (seat.name().equals(look.seat))
			{
				return seat;
			}
		}
		return Unlocks.seat(owned.level);
	}

	private static String shortName(Unlocks.Seat seat)
	{
		switch (seat)
		{
			case THRONE:
				return "Gilded";
			case CRYSTAL:
				return "Crystal";
			default:
				return "Stool";
		}
	}

	/**
	 * What's out now, like a Records tile: a little rug with the seat's initial on it, and
	 * what it is beside it.
	 */
	private JComponent preview(View view)
	{
		Furnishings.Shown shown = view.shown;
		JPanel tile = new PanelGraphs.Rounded(new BorderLayout(8, 0), ColorScheme.DARK_GRAY_COLOR, null, true);
		tile.setBorder(new EmptyBorder(6, 9, 6, 6));
		RugSwatch rug = new RugSwatch(shown.rug, null);
		JComponent picture = new JComponent()
		{
			@Override
			protected void paintComponent(Graphics g)
			{
				Graphics2D g2 = (Graphics2D) g.create();
				rug.paint(g2, 0, 0, getWidth(), getHeight(), shown.dye);
				if (shown.riches)
				{
					g2.setColor(new Color(255, 200, 60));
					for (int[] corner : new int[][]{{1, 1}, {getWidth() - 6, 1}, {1, getHeight() - 6}, {getWidth() - 6, getHeight() - 6}})
					{
						g2.fillOval(corner[0], corner[1], 5, 5);
					}
				}
				g2.dispose();
			}
		};
		picture.setPreferredSize(new Dimension(40, 30));
		JPanel art = new JPanel(new BorderLayout());
		art.setOpaque(false);
		art.add(picture, BorderLayout.CENTER);

		JLabel title = new JLabel(shown.rug == Unlocks.Rug.NONE ? "No rug yet" : Furnishings.name(shown.rug));
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(Color.WHITE);
		List<String> details = new ArrayList<>();
		String theme = view.showing == Furnishings.AUTO ? Furnishings.themeName(view.bank) : null;
		if (theme != null && shown.dye == Furnishings.theme(view.bank))
		{
			details.add(theme + " for " + view.bankName);
		}
		else if (shown.dye != Furnishings.NO_DYE)
		{
			details.add("dyed " + Furnishings.colourName(shown.dye));
		}
		if (shown.seat != Unlocks.Seat.NONE)
		{
			details.add((shown.gildedSeat ? "gold " : "") + Furnishings.name(shown.seat).toLowerCase());
		}
		String lookName = view.saved.look(view.showing).name;
		JLabel line = small(details.isEmpty() ? lookName : capitalise(String.join(", ", details)));
		JLabel which = small(details.isEmpty() ? "" : lookName + (shown.pinned ? ", pinned here" : ""));
		which.setVisible(!details.isEmpty());
		JPanel words = column();
		words.add(title);
		words.add(Box.createVerticalStrut(1));
		words.add(line);
		words.add(which);
		tile.add(art, BorderLayout.WEST);
		tile.add(words, BorderLayout.CENTER);
		tile.setToolTipText("What's laid out while you stand");
		return tile;
	}

	private static String capitalise(String text)
	{
		return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
	}

	private void rename(Furnishings.Look look, int number)
	{
		Object name = JOptionPane.showInputDialog(this, "Name this look:", "Bank Standing",
			JOptionPane.PLAIN_MESSAGE, null, null, look.name);
		if (name != null && !name.toString().trim().isEmpty())
		{
			String trimmed = name.toString().trim();
			String kept = trimmed.length() > 20 ? trimmed.substring(0, 20) : trimmed;
			furnish.accept(s -> s.look(number).name = kept);
		}
	}

	private void pickColour(Furnishings.Look look, int number)
	{
		boolean dyed = look.dye != Furnishings.NO_DYE;
		RuneliteColorPicker picker = colorPicker.create(SwingUtilities.getWindowAncestor(this),
			dyed ? new Color(look.dye) : new Color(0xdc2828), "Rug colour", true);
		picker.setLocationRelativeTo(this);
		picker.setOnClose(picked ->
		{
			int rgb = picked.getRGB() & 0xffffff;
			furnish.accept(s -> s.look(number).dye = rgb);
		});
		picker.setVisible(true);
	}

	/** Adds a part with a gap above it. */
	private void section(JComponent part, int gap)
	{
		if (gap > 0 && getComponentCount() > 0)
		{
			add(Box.createVerticalStrut(gap));
		}
		part.setAlignmentX(LEFT_ALIGNMENT);
		part.setMaximumSize(new Dimension(Integer.MAX_VALUE, part.getPreferredSize().height));
		add(part);
	}

	/** A label above its control, with a link on the right of the label if there is one. */
	private static JComponent labelled(String label, JLabel link, JComponent control)
	{
		JPanel top = new JPanel(new BorderLayout(6, 0));
		top.setOpaque(false);
		JLabel name = small(label);
		top.add(name, BorderLayout.CENTER);
		if (link != null)
		{
			top.add(link, BorderLayout.EAST);
		}
		JPanel part = column();
		top.setAlignmentX(LEFT_ALIGNMENT);
		part.add(top);
		part.add(Box.createVerticalStrut(LABEL_GAP));
		control.setAlignmentX(LEFT_ALIGNMENT);
		part.add(control);
		return part;
	}

	private static JPanel column()
	{
		JPanel column = new JPanel();
		column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
		column.setOpaque(false);
		return column;
	}

	private static JLabel small(String text)
	{
		JLabel label = new JLabel(text);
		label.setFont(FontManager.getRunescapeSmallFont());
		label.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		label.setMinimumSize(new Dimension(0, 0));
		label.setAlignmentX(LEFT_ALIGNMENT);
		return label;
	}

	/** Small accent text that does something, like "Show all banks". */
	private static JLabel link(String text, Runnable action)
	{
		JLabel link = new PanelGraphs.AccentLabel(text, JLabel.RIGHT);
		link.setFont(FontManager.getRunescapeSmallFont());
		link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		link.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent e)
			{
				action.run();
			}
		});
		return link;
	}

	/** Small grey text that wraps to the card's width. */
	private static JComponent note(String text)
	{
		// A text area, not a label: it wraps by the width the text really draws at.
		JTextArea note = new JTextArea(text);
		note.setLineWrap(true);
		note.setWrapStyleWord(true);
		note.setEditable(false);
		note.setFocusable(false);
		note.setOpaque(false);
		note.setBorder(null);
		note.setFont(FontManager.getRunescapeSmallFont());
		note.setForeground(ColorScheme.LIGHT_GRAY_COLOR.darker());
		note.setSize(INSIDE_WIDTH, Short.MAX_VALUE);
		note.setAlignmentX(LEFT_ALIGNMENT);
		return note;
	}

	/** A name on the left and a switch on the right, like a Records row. */
	private static JComponent toggle(String text, boolean on, Consumer<Boolean> onChange)
	{
		JPanel row = new JPanel(new BorderLayout(6, 0));
		row.setOpaque(false);
		JLabel name = new JLabel(text);
		name.setForeground(on ? Color.WHITE : ColorScheme.LIGHT_GRAY_COLOR);
		Switch box = new Switch(on);
		row.add(name, BorderLayout.CENTER);
		row.add(box, BorderLayout.EAST);
		row.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		row.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent e)
			{
				onChange.accept(!on);
			}
		});
		row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
		return row;
	}

	/** A little on/off switch: the accent when on. */
	private static final class Switch extends JComponent
	{
		private final boolean on;

		Switch(boolean on)
		{
			this.on = on;
			setPreferredSize(new Dimension(24, 13));
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int h = 13;
			int y = (getHeight() - h) / 2;
			g2.setColor(on ? PanelGraphs.accent() : CELL_EDGE);
			g2.fillRoundRect(0, y, 24, h, h, h);
			g2.setColor(on ? ColorScheme.DARKER_GRAY_COLOR : ColorScheme.LIGHT_GRAY_COLOR);
			int knob = h - 4;
			g2.fillOval(on ? 24 - knob - 2 : 2, y + 2, knob, knob);
			g2.dispose();
		}
	}

	/** Squares side by side to pick one of, like the calendar's days: the picked one in the accent. */
	private static class Cells extends JComponent
	{
		final int count;
		final int selected;
		final IntConsumer onPick;
		int hovered = -1;

		Cells(int count, int selected, IntConsumer onPick, int height)
		{
			this.count = count;
			this.selected = selected;
			this.onPick = onPick;
			setPreferredSize(new Dimension(10, height));
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			MouseAdapter mouse = new MouseAdapter()
			{
				@Override
				public void mouseClicked(MouseEvent e)
				{
					int at = cellAt(e.getX());
					if (at >= 0 && at != Cells.this.selected)
					{
						Cells.this.onPick.accept(at);
					}
				}

				@Override
				public void mouseMoved(MouseEvent e)
				{
					int at = cellAt(e.getX());
					if (at != hovered)
					{
						hovered = at;
						setToolTipText(tip(at));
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

		String tip(int index)
		{
			return null;
		}

		int cellWidth()
		{
			return Math.max(10, (getWidth() - (count - 1) * CELL_GAP) / count);
		}

		int cellX(int index)
		{
			int left = (getWidth() - (count * cellWidth() + (count - 1) * CELL_GAP)) / 2;
			return left + index * (cellWidth() + CELL_GAP);
		}

		int cellAt(int x)
		{
			for (int i = 0; i < count; i++)
			{
				if (x >= cellX(i) && x < cellX(i) + cellWidth())
				{
					return i;
				}
			}
			return -1;
		}
	}

	/** The text, cut short with ".." if it's wider than the room. */
	private static String fit(String text, FontMetrics metrics, int room)
	{
		if (metrics.stringWidth(text) <= room)
		{
			return text;
		}
		String cut = text;
		while (cut.length() > 1 && metrics.stringWidth(cut + "..") > room)
		{
			cut = cut.substring(0, cut.length() - 1);
		}
		return cut.trim() + "..";
	}

	/** Words in squares: the look, the seat, the pin. */
	private static final class Pills extends Cells
	{
		private final List<String> names;
		private final List<String> tips;

		Pills(List<String> names, List<String> tips, int selected, IntConsumer onPick)
		{
			super(names.size(), selected, onPick, CELL_HEIGHT);
			this.names = names;
			this.tips = tips;
		}

		@Override
		String tip(int index)
		{
			return index < 0 ? null : tips.get(index);
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setFont(FontManager.getRunescapeSmallFont());
			FontMetrics metrics = g2.getFontMetrics();
			int w = cellWidth();
			for (int i = 0; i < count; i++)
			{
				int x = cellX(i);
				boolean picked = i == selected;
				Color fill = picked ? PanelGraphs.accent() : i == hovered ? CELL_HOVER : CELL;
				g2.setColor(fill);
				g2.fillRoundRect(x, 0, w, getHeight(), 4, 4);
				g2.setColor(picked ? ColorScheme.DARKER_GRAY_COLOR : i == hovered ? Color.WHITE : ColorScheme.LIGHT_GRAY_COLOR);
				String name = fit(names.get(i), metrics, w - 6);
				g2.drawString(name, x + (w - metrics.stringWidth(name)) / 2,
					(getHeight() + metrics.getAscent() - metrics.getDescent()) / 2);
			}
			g2.dispose();
		}
	}

	/** One rug's colours, drawn small. */
	private static final class RugSwatch
	{
		final Unlocks.Rug rug;
		final String name;

		RugSwatch(Unlocks.Rug rug, String name)
		{
			this.rug = rug;
			this.name = name;
		}

		/** A rug: its trim round the edge, the body inside, and a thin line of trim in the body. */
		void paint(Graphics2D g2, int x, int y, int w, int h, int dye)
		{
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			if (rug == Unlocks.Rug.NONE)
			{
				g2.setColor(CELL);
				g2.fillRoundRect(x, y, w, h, 4, 4);
				return;
			}
			Color body = new Color(dye != Furnishings.NO_DYE ? dye : body(rug));
			Color trim = new Color(trim(rug));
			g2.setColor(trim);
			g2.fillRoundRect(x, y, w, h, 3, 3);
			g2.setColor(body);
			g2.fillRect(x + 2, y + 2, w - 4, h - 4);
			g2.setColor(new Color(trim.getRed(), trim.getGreen(), trim.getBlue(), 150));
			if (w > 14 && h > 12)
			{
				g2.drawRect(x + 4, y + 4, w - 9, h - 9);
			}
		}

		private static int body(Unlocks.Rug rug)
		{
			switch (rug)
			{
				case WORN:
					return 0x7a5c3e;
				case BLUE:
					return 0x3a5cc0;
				case GOLD:
					return 0xd8a830;
				default:
					return 0xa82020;
			}
		}

		private static int trim(Unlocks.Rug rug)
		{
			switch (rug)
			{
				case WORN:
					return 0x9c8462;
				case BLUE:
					return 0x9cb4e8;
				default:
					return 0xd0a040;
			}
		}
	}

	/** Your rugs to pick from, each drawn in its colours; the picked one ringed in the accent. */
	private static final class Rugs extends Cells
	{
		private final List<RugSwatch> swatches;
		/** The levels of the rugs still to unlock, shown in their empty squares. */
		private final List<Integer> locked;
		private final int dye;
		Rugs(List<RugSwatch> swatches, List<Integer> locked, int selected, int dye, IntConsumer onPick)
		{
			super(swatches.size() + locked.size(), selected, at ->
			{
				if (at < swatches.size())
				{
					onPick.accept(at);
				}
			}, 28);
			this.swatches = swatches;
			this.locked = locked;
			this.dye = dye;
		}

		@Override
		String tip(int index)
		{
			if (index < 0)
			{
				return null;
			}
			return index < swatches.size() ? swatches.get(index).name
				: "Unlocks at level " + locked.get(index - swatches.size());
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setFont(FontManager.getRunescapeSmallFont());
			FontMetrics metrics = g2.getFontMetrics();
			int w = cellWidth();
			int h = getHeight();
			for (int i = 0; i < count; i++)
			{
				int x = cellX(i);
				if (i >= swatches.size())
				{
					// A rug still to unlock: an empty square, like a day not stood, with its level.
					g2.setColor(CELL);
					g2.fillRoundRect(x, 0, w, h, 4, 4);
					String level = "Lvl " + locked.get(i - swatches.size());
					g2.setColor(ColorScheme.LIGHT_GRAY_COLOR.darker());
					g2.drawString(level, x + (w - metrics.stringWidth(level)) / 2, (h + metrics.getAscent() - metrics.getDescent()) / 2);
					continue;
				}
				boolean picked = i == selected;
				g2.setColor(i == hovered && !picked ? CELL_HOVER : CELL);
				g2.fillRoundRect(x, 0, w, h, 4, 4);
				if (picked)
				{
					// Ringed, not filled, so a gold carpet never looks picked when it isn't.
					g2.setColor(PanelGraphs.accent());
					g2.setStroke(new java.awt.BasicStroke(2f));
					g2.drawRoundRect(x + 1, 1, w - 2, h - 2, 4, 4);
				}
				// Only the picked rug wears the dye, so the others show what they are.
				swatches.get(i).paint(g2, x + 3, 3, w - 6, h - 6, picked ? dye : Furnishings.NO_DYE);
			}
			g2.dispose();
		}
	}

	/** The rug's colour across the card; a rainbow until you pick one. */
	private static final class ColourBar extends JComponent
	{
		private final int dye;
		private boolean hovered;

		ColourBar(int dye, Runnable onClick)
		{
			this.dye = dye;
			setPreferredSize(new Dimension(10, CELL_HEIGHT));
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			setToolTipText("Dye your rug any colour");
			addMouseListener(new MouseAdapter()
			{
				@Override
				public void mouseClicked(MouseEvent e)
				{
					onClick.run();
				}

				@Override
				public void mouseEntered(MouseEvent e)
				{
					hovered = true;
					repaint();
				}

				@Override
				public void mouseExited(MouseEvent e)
				{
					hovered = false;
					repaint();
				}
			});
		}

		@Override
		protected void paintComponent(Graphics g)
		{
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int w = getWidth();
			int h = getHeight();
			String text;
			Color textColour;
			if (dye == Furnishings.NO_DYE)
			{
				g2.setColor(hovered ? CELL_HOVER : CELL);
				g2.fillRoundRect(0, 0, w, h, 4, 4);
				// A thin rainbow along the bottom says "colour" without shouting.
				for (int x = 2; x < w - 2; x++)
				{
					g2.setColor(Color.getHSBColor((float) (x - 2) / (w - 4), 0.6f, 0.85f));
					g2.drawLine(x, h - 3, x, h - 2);
				}
				text = "Pick a colour";
				textColour = hovered ? Color.WHITE : ColorScheme.LIGHT_GRAY_COLOR;
			}
			else
			{
				Color colour = new Color(dye);
				g2.setColor(colour);
				g2.fillRoundRect(0, 0, w, h, 4, 4);
				if (hovered)
				{
					g2.setColor(new Color(255, 255, 255, 60));
					g2.drawRoundRect(0, 0, w - 1, h - 1, 4, 4);
				}
				text = capitalise(Furnishings.colourName(dye)) + String.format("  #%06X", dye);
				textColour = PanelGraphs.MonthCalendar.darkTextOn(colour) ? ColorScheme.DARKER_GRAY_COLOR : Color.WHITE;
			}
			g2.setFont(FontManager.getRunescapeSmallFont());
			FontMetrics metrics = g2.getFontMetrics();
			g2.setColor(textColour);
			g2.drawString(text, (w - metrics.stringWidth(text)) / 2, (h + metrics.getAscent() - metrics.getDescent()) / 2 - 1);
			g2.dispose();
		}
	}
}
