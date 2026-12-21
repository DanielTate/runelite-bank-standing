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
package nz.tate.bankstanding.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Furnishings: which of your unlocked rugs and seats you use, the rug's colour, and the
 * extras the rarer drops unlock. You keep three looks and pick one, or Auto, which tints the
 * rug to suit the bank once you have the Bank dye. A look can be pinned to a bank, so it
 * comes out by itself there. Anything you haven't unlocked falls back to your best unlocked.
 */
public final class Furnishings
{
	/** How many looks you can keep. */
	public static final int LOOKS = 3;
	/** The look number that means Auto. */
	public static final int AUTO = LOOKS;
	/** No dye: the rug keeps its own colour. */
	public static final int NO_DYE = -1;

	public static final String DYE = "bank-dye";
	public static final String CRYSTAL = "bank-crystal";
	public static final String GOLD_LEAF = "gold-leaf";
	public static final String BOOTH_KEY = "golden-booth-key";
	public static final String LEDGER = "midas-ledger";
	/** Every drop that unlocks a furnishing, in the order they're listed. */
	public static final String[] DROPS = {DYE, CRYSTAL, GOLD_LEAF, BOOTH_KEY, LEDGER};

	/** One saved look. Null rug or seat means your best unlocked one. Field names are the save format. */
	public static final class Look
	{
		public String name;
		public String rug;
		public String seat;
		/** The rug's colour as 0xRRGGBB, or {@link #NO_DYE}. */
		public int dye = NO_DYE;
		/** With the Gold leaf: the stool or crystal throne is gilded. */
		public boolean goldLeaf = true;
		/** Coins and gold bars on the rug, from 99. */
		public boolean riches = true;
		public boolean goldenBooth = true;
		/** The side table, from level 65. */
		public boolean table = true;
		/** With the Midas ledger: the bankers near you turn to gold. */
		public boolean goldenBankers = true;

		Look()
		{
		}

		Look(String name)
		{
			this.name = name;
		}

		public Look copy()
		{
			Look look = new Look(name);
			look.rug = rug;
			look.seat = seat;
			look.dye = dye;
			look.goldLeaf = goldLeaf;
			look.riches = riches;
			look.goldenBooth = goldenBooth;
			look.table = table;
			look.goldenBankers = goldenBankers;
			return look;
		}
	}

	/** Everything saved, inside {@link Progress}. Field names are the save format. */
	public static final class Saved
	{
		public List<Look> looks = new ArrayList<>();
		public Look auto;
		/** The look in use: 0 to {@link #LOOKS} - 1, or {@link #AUTO}. */
		public int chosen;
		/** Looks pinned to banks, by bank key. */
		public Map<String, Integer> pins = new LinkedHashMap<>();

		public Saved()
		{
			tidy();
		}

		/** Fills in anything an older save, or a damaged one, is missing. */
		public void tidy()
		{
			if (looks == null)
			{
				looks = new ArrayList<>();
			}
			looks.removeIf(Objects::isNull);
			while (looks.size() < LOOKS)
			{
				looks.add(new Look("Look " + (looks.size() + 1)));
			}
			while (looks.size() > LOOKS)
			{
				looks.remove(looks.size() - 1);
			}
			for (int i = 0; i < LOOKS; i++)
			{
				Look look = looks.get(i);
				if (look.name == null || look.name.trim().isEmpty())
				{
					look.name = "Look " + (i + 1);
				}
			}
			if (auto == null)
			{
				auto = new Look("Auto");
			}
			auto.name = "Auto";
			if (chosen < 0 || chosen > AUTO)
			{
				chosen = 0;
			}
			if (pins == null)
			{
				pins = new LinkedHashMap<>();
			}
			pins.values().removeIf(look -> look == null || look < 0 || look >= LOOKS);
		}

		/** The look by number, {@link #AUTO} included. */
		public Look look(int number)
		{
			tidy();
			return number == AUTO ? auto : looks.get(Math.max(0, Math.min(LOOKS - 1, number)));
		}
	}

	/** What you can choose from. */
	public static final class Owned
	{
		public final int level;
		public final boolean dye;
		public final boolean crystal;
		public final boolean goldLeaf;
		public final boolean boothKey;
		public final boolean ledger;

		public Owned(int level, boolean dye, boolean crystal, boolean goldLeaf, boolean boothKey)
		{
			this(level, dye, crystal, goldLeaf, boothKey, false);
		}

		public Owned(int level, boolean dye, boolean crystal, boolean goldLeaf, boolean boothKey, boolean ledger)
		{
			this.ledger = ledger;
			this.level = level;
			this.dye = dye;
			this.crystal = crystal;
			this.goldLeaf = goldLeaf;
			this.boothKey = boothKey;
		}

		public static Owned of(Progress progress)
		{
			return new Owned(progress.level(), progress.collection.containsKey(DYE),
				progress.collection.containsKey(CRYSTAL), progress.collection.containsKey(GOLD_LEAF),
				progress.collection.containsKey(BOOTH_KEY), progress.collection.containsKey(LEDGER));
		}

		public List<Unlocks.Rug> rugs()
		{
			List<Unlocks.Rug> rugs = new ArrayList<>();
			for (Unlocks.Rug rug : Unlocks.Rug.values())
			{
				if (rug != Unlocks.Rug.NONE && level >= rug.level)
				{
					rugs.add(rug);
				}
			}
			return rugs;
		}

		public List<Unlocks.Seat> seats()
		{
			List<Unlocks.Seat> seats = new ArrayList<>();
			for (Unlocks.Seat seat : Unlocks.Seat.values())
			{
				if (seat != Unlocks.Seat.NONE && has(seat))
				{
					seats.add(seat);
				}
			}
			return seats;
		}

		boolean has(Unlocks.Seat seat)
		{
			return seat.drop ? crystal && level >= seat.level : level >= seat.level;
		}

		/** Whether Auto can be picked: it comes with the Bank dye. */
		public boolean auto()
		{
			return dye;
		}

		/** How many of the drops that unlock furnishings you have. */
		public int drops()
		{
			return (dye ? 1 : 0) + (crystal ? 1 : 0) + (goldLeaf ? 1 : 0) + (boothKey ? 1 : 0) + (ledger ? 1 : 0);
		}
	}

	/** What's laid out while you stand. */
	public static final class Shown
	{
		public final Unlocks.Rug rug;
		public final Unlocks.Seat seat;
		/** The rug's colour as 0xRRGGBB, or {@link #NO_DYE}. */
		public final int dye;
		/** The seat is gilded with the Gold leaf: never the gilded throne, which already is. */
		public final boolean gildedSeat;
		public final boolean riches;
		public final boolean goldenBooth;
		public final boolean goldenBankers;
		public final boolean table;
		/** Which look it came from, {@link #AUTO} included, and whether a pin chose it. */
		public final int look;
		public final boolean pinned;

		Shown(Unlocks.Rug rug, Unlocks.Seat seat, int dye, boolean gildedSeat, boolean riches, boolean goldenBooth,
			boolean goldenBankers, boolean table, int look, boolean pinned)
		{
			this.table = table;
			this.goldenBankers = goldenBankers;
			this.rug = rug;
			this.seat = seat;
			this.dye = dye;
			this.gildedSeat = gildedSeat;
			this.riches = riches;
			this.goldenBooth = goldenBooth;
			this.look = look;
			this.pinned = pinned;
		}

		/** The same rug, laid out the same way. */
		public boolean sameRug(Shown other)
		{
			return other != null && rug == other.rug && dye == other.dye && riches == other.riches;
		}
	}

	/**
	 * Rug colours for Auto, by bank: sand in the desert, crystal in Prifddinas, and so on.
	 * Banks not listed keep the look's own colour.
	 */
	private static final Map<String, Integer> THEMES;
	/** What each theme colour is, for the side panel: "sand", "crystal". */
	private static final Map<Integer, String> THEME_NAMES;

	static
	{
		Map<String, Integer> themes = new HashMap<>();
		int sand = 0xd2b06a;
		int crystal = 0x8fd8f0;
		int elf = 0x3f8f4a;
		int fairy = 0x6ad06a;
		int lava = 0xe0561c;
		int ice = 0xd8ecff;
		int stone = 0x7a6c5c;
		int sea = 0x2f6fc0;
		int haunted = 0x5a1e2a;
		int ecto = 0x7ce05a;
		int jungle = 0x4a7a2a;
		int lunar = 0x6a5ad0;
		int kourend = 0x8a2a6a;
		for (String key : new String[]{"nardah", "sophanem", "al-kharid", "shantay-pass", "emirs-arena",
			"tombs-of-amascut", "unkah"})
		{
			themes.put(key, sand);
		}
		themes.put("prifddinas-north", crystal);
		themes.put("prifddinas-south", crystal);
		themes.put("gauntlet", crystal);
		themes.put("lletya", elf);
		themes.put("zanaris", fairy);
		for (String key : new String[]{"tzhaar", "mor-ul-rek", "volcanic-mine", "blast-furnace", "giants-foundry"})
		{
			themes.put(key, lava);
		}
		for (String key : new String[]{"neitiznot", "jatizso", "wintertodt", "darkfrost", "lunar-isle"})
		{
			themes.put(key, key.equals("lunar-isle") ? lunar : ice);
		}
		for (String key : new String[]{"keldagrim", "dorgesh-kaan", "motherlode", "mining-guild", "camdozaal",
			"lovakengj-mine", "sulphur-mine", "blast-mine"})
		{
			themes.put(key, stone);
		}
		for (String key : new String[]{"fishing-guild", "piscatoris", "port-piscarilius", "deepfin-point",
			"great-conch", "corsair-cove", "port-khazard", "buccaneers-haven", "bank-boat"})
		{
			themes.put(key, sea);
		}
		for (String key : new String[]{"canifis", "darkmeyer", "burgh-de-rott", "ver-sinhaza", "hallowed-sepulchre"})
		{
			themes.put(key, haunted);
		}
		themes.put("port-phasmatys", ecto);
		for (String key : new String[]{"ape-atoll", "shilo", "farming-guild", "farming-guild-upper",
			"woodcutting-guild", "gnome-stronghold-north", "gnome-stronghold-south"})
		{
			themes.put(key, jungle);
		}
		for (String key : new String[]{"arceuus", "kourend-castle", "hosidius", "shayzien"})
		{
			themes.put(key, kourend);
		}
		THEMES = Collections.unmodifiableMap(themes);
		Map<Integer, String> names = new HashMap<>();
		names.put(sand, "sand");
		names.put(crystal, "crystal");
		names.put(elf, "elven green");
		names.put(fairy, "fairy green");
		names.put(lava, "lava");
		names.put(ice, "ice");
		names.put(stone, "stone");
		names.put(sea, "sea blue");
		names.put(haunted, "haunted red");
		names.put(ecto, "ecto green");
		names.put(jungle, "jungle green");
		names.put(lunar, "lunar purple");
		names.put(kourend, "Kourend purple");
		THEME_NAMES = Collections.unmodifiableMap(names);
	}

	private Furnishings()
	{
	}

	/** The rug colour Auto uses at this bank, or {@link #NO_DYE} if it has no theme. */
	public static int theme(String bankKey)
	{
		Integer colour = bankKey == null ? null : THEMES.get(bankKey);
		return colour == null ? NO_DYE : colour;
	}

	/** What Auto's colour is at this bank, "sand" for one, or null if it has no theme. */
	public static String themeName(String bankKey)
	{
		int theme = theme(bankKey);
		return theme == NO_DYE ? null : THEME_NAMES.get(theme);
	}

	/** The look in use at this bank: one pinned here, otherwise the one you chose. */
	public static int lookAt(Saved saved, Owned owned, String bankKey)
	{
		saved.tidy();
		Integer pinned = bankKey == null ? null : saved.pins.get(bankKey);
		if (pinned != null)
		{
			return pinned;
		}
		return saved.chosen == AUTO && !owned.auto() ? 0 : saved.chosen;
	}

	/** What to lay out at this bank (null when you aren't at one). */
	public static Shown shown(Saved saved, Owned owned, String bankKey)
	{
		int number = lookAt(saved, owned, bankKey);
		boolean pinned = bankKey != null && saved.pins.containsKey(bankKey);
		Look look = saved.look(number);

		Unlocks.Rug rug = Unlocks.rug(owned.level);
		Unlocks.Rug wanted = parse(Unlocks.Rug.class, look.rug);
		if (wanted != null && wanted != Unlocks.Rug.NONE && owned.level >= wanted.level)
		{
			rug = wanted;
		}
		Unlocks.Seat seat = Unlocks.seat(owned.level);
		Unlocks.Seat wantedSeat = parse(Unlocks.Seat.class, look.seat);
		if (wantedSeat != null && wantedSeat != Unlocks.Seat.NONE && owned.has(wantedSeat))
		{
			seat = wantedSeat;
		}
		int dye = owned.dye ? look.dye : NO_DYE;
		if (number == AUTO && owned.auto() && theme(bankKey) != NO_DYE)
		{
			dye = theme(bankKey);
		}
		return new Shown(rug, seat, dye, owned.goldLeaf && look.goldLeaf && gildable(seat),
			owned.level >= Unlocks.MAX && look.riches, owned.boothKey && look.goldenBooth,
			owned.ledger && look.goldenBankers, Unlocks.table(owned.level) && look.table, number, pinned);
	}

	/** Whether the Gold leaf can gild this seat: the gilded throne already is gold. */
	public static boolean gildable(Unlocks.Seat seat)
	{
		return seat == Unlocks.Seat.STOOL || seat == Unlocks.Seat.CRYSTAL;
	}

	/** A name for a colour, for chat: "teal", "dark red". */
	public static String colourName(int rgb)
	{
		float[] hsb = java.awt.Color.RGBtoHSB(rgb >> 16 & 0xff, rgb >> 8 & 0xff, rgb & 0xff, null);
		float hue = hsb[0] * 360;
		float saturation = hsb[1];
		float brightness = hsb[2];
		if (brightness < 0.15f)
		{
			return "black";
		}
		if (saturation < 0.15f)
		{
			return brightness > 0.85f ? "white" : "grey";
		}
		String name;
		if (hue < 15 || hue >= 345)
		{
			name = "red";
		}
		else if (hue < 40)
		{
			name = brightness < 0.6f ? "brown" : "orange";
		}
		else if (hue < 65)
		{
			name = "yellow";
		}
		else if (hue < 160)
		{
			name = "green";
		}
		else if (hue < 195)
		{
			name = "teal";
		}
		else if (hue < 255)
		{
			name = "blue";
		}
		else if (hue < 290)
		{
			name = "purple";
		}
		else
		{
			name = "pink";
		}
		return brightness < 0.45f && !name.equals("brown") ? "dark " + name : name;
	}

	/** The rug's name as it's shown: "Red carpet". */
	public static String name(Unlocks.Rug rug)
	{
		switch (rug)
		{
			case WORN:
				return "Worn rug";
			case BLUE:
				return "Blue rug";
			case RED:
				return "Red carpet";
			case GOLD:
				return "Gold carpet";
			default:
				return "No rug";
		}
	}

	public static String name(Unlocks.Seat seat)
	{
		switch (seat)
		{
			case STOOL:
				return "Stool";
			case THRONE:
				return "Gilded throne";
			case CRYSTAL:
				return "Crystal throne";
			default:
				return "No seat";
		}
	}

	private static <E extends Enum<E>> E parse(Class<E> type, String name)
	{
		if (name == null)
		{
			return null;
		}
		try
		{
			return Enum.valueOf(type, name);
		}
		catch (IllegalArgumentException e)
		{
			return null;
		}
	}
}
