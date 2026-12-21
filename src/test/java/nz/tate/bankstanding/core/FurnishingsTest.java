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

import java.time.LocalDate;
import java.util.Random;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class FurnishingsTest
{
	private static Progress at(int level, String... drops)
	{
		Progress p = new Progress();
		p.xp = Experience.xpForLevel(level);
		for (String drop : drops)
		{
			CollectionLog.collect(p, CollectionLog.find(drop), 1);
		}
		return p;
	}

	private static Furnishings.Shown shown(Progress p, String bank)
	{
		return Furnishings.shown(p.furnishings(), Furnishings.Owned.of(p), bank);
	}

	@Test
	public void untouchedLooksMatchTheLevelUnlocks()
	{
		for (int level : new int[]{1, 10, 40, 60, 70, 99})
		{
			Furnishings.Shown shown = shown(at(level), "ge");
			assertEquals(Unlocks.rug(level), shown.rug);
			assertEquals(Unlocks.seat(level), shown.seat);
			assertEquals(Furnishings.NO_DYE, shown.dye);
			assertEquals(level >= 99, shown.riches);
			assertFalse(shown.gildedSeat);
			assertFalse(shown.goldenBooth);
		}
	}

	@Test
	public void theSideTableComesAt65AndCanBePutAway()
	{
		assertFalse(shown(at(64), "ge").table);
		Progress p = at(65);
		assertTrue(shown(p, "ge").table);
		p.furnishings().look(0).table = false;
		assertFalse(shown(p, "ge").table);
		assertFalse(p.furnishings().look(0).copy().table);
	}

	@Test
	public void anUnlockedRugOrSeatCanBePicked()
	{
		Progress p = at(99);
		p.furnishings().look(0).rug = "RED";
		p.furnishings().look(0).seat = "STOOL";
		assertEquals(Unlocks.Rug.RED, shown(p, "ge").rug);
		assertEquals(Unlocks.Seat.STOOL, shown(p, "ge").seat);
	}

	@Test
	public void aLockedPickFallsBackToTheBest()
	{
		Progress p = at(45);
		p.furnishings().look(0).rug = "GOLD";
		p.furnishings().look(0).seat = "THRONE";
		assertEquals(Unlocks.Rug.BLUE, shown(p, "ge").rug);
		assertEquals(Unlocks.Seat.NONE, shown(p, "ge").seat);
		p.furnishings().look(0).rug = "NOT-A-RUG";
		assertEquals(Unlocks.Rug.BLUE, shown(p, "ge").rug);
	}

	@Test
	public void theCrystalThroneNeedsTheCrystalAndLevel60()
	{
		Progress p = at(99);
		p.furnishings().look(0).seat = "CRYSTAL";
		assertEquals(Unlocks.Seat.THRONE, shown(p, "ge").seat);
		CollectionLog.collect(p, CollectionLog.find(Furnishings.CRYSTAL), 1);
		assertEquals(Unlocks.Seat.CRYSTAL, shown(p, "ge").seat);

		Progress early = at(50, Furnishings.CRYSTAL);
		early.furnishings().look(0).seat = "CRYSTAL";
		assertEquals(Unlocks.Seat.NONE, shown(early, "ge").seat);
		assertFalse(Furnishings.Owned.of(early).seats().contains(Unlocks.Seat.CRYSTAL));
	}

	@Test
	public void theCrystalOnlyDropsFromLevel60()
	{
		Random everyRollHits = new Random()
		{
			@Override
			public int nextInt(int bound)
			{
				return bound == 250_000 ? 0 : 1;
			}
		};
		CollectionLog.Drop early = CollectionLog.roll(everyRollHits, LocalDate.of(2026, 8, 1), "ge", 59);
		CollectionLog.Drop later = CollectionLog.roll(everyRollHits, LocalDate.of(2026, 8, 1), "ge", 60);
		assertNotNull(early);
		assertFalse(early.key.equals(Furnishings.CRYSTAL));
		assertNotNull(later);
		assertTrue(later.key.equals(Furnishings.CRYSTAL) || later.key.equals(Furnishings.DYE)
			|| later.key.equals("bankers-quill"));
	}

	@Test
	public void theDyeOnlyColoursOnceYouHaveIt()
	{
		Progress p = at(70);
		p.furnishings().look(0).dye = 0x00ff00;
		assertEquals(Furnishings.NO_DYE, shown(p, "ge").dye);
		CollectionLog.collect(p, CollectionLog.find(Furnishings.DYE), 1);
		assertEquals(0x00ff00, shown(p, "ge").dye);
	}

	@Test
	public void autoMatchesThemedBanksAndComesWithTheDye()
	{
		Progress p = at(70);
		p.furnishings().chosen = Furnishings.AUTO;
		p.furnishings().auto.dye = 0x123456;
		// Without the dye, Auto isn't there, so the first look is used.
		assertEquals(0, shown(p, "nardah").look);
		assertEquals(Furnishings.NO_DYE, shown(p, "nardah").dye);

		CollectionLog.collect(p, CollectionLog.find(Furnishings.DYE), 1);
		assertEquals(Furnishings.AUTO, shown(p, "nardah").look);
		assertEquals(Furnishings.theme("nardah"), shown(p, "nardah").dye);
		// A bank with no theme keeps Auto's own colour.
		assertEquals(0x123456, shown(p, "edgeville").dye);
	}

	@Test
	public void aPinnedLookComesOutAtItsBank()
	{
		Progress p = at(99);
		p.furnishings().look(1).rug = "RED";
		p.furnishings().pins.put("ge", 1);
		Furnishings.Shown ge = shown(p, "ge");
		assertEquals(Unlocks.Rug.RED, ge.rug);
		assertTrue(ge.pinned);
		assertEquals(Unlocks.Rug.GOLD, shown(p, "edgeville").rug);
		assertFalse(shown(p, "edgeville").pinned);
	}

	@Test
	public void goldExtrasAreSwitches()
	{
		Progress p = at(99, Furnishings.GOLD_LEAF, Furnishings.BOOTH_KEY);
		assertFalse("the gilded throne is gold already", shown(p, "ge").gildedSeat);
		p.furnishings().look(0).seat = "STOOL";
		assertTrue(shown(p, "ge").gildedSeat);
		assertTrue(shown(p, "ge").goldenBooth);
		assertTrue(shown(p, "ge").riches);
		Furnishings.Look look = p.furnishings().look(0);
		look.rug = "WORN";
		assertTrue("riches go on any rug", shown(p, "ge").riches);
		look.goldLeaf = false;
		look.riches = false;
		look.goldenBooth = false;
		assertFalse(shown(p, "ge").gildedSeat);
		assertFalse(shown(p, "ge").riches);
		assertFalse(shown(p, "ge").goldenBooth);
	}

	@Test
	public void olderAndDamagedSavesAreTidied()
	{
		Progress p = new Progress();
		p.furnishings = null;
		assertEquals(Furnishings.LOOKS, p.furnishings().looks.size());

		Furnishings.Saved saved = p.furnishings();
		saved.looks.remove(0);
		saved.looks.add(null);
		saved.chosen = 9;
		saved.auto = null;
		saved.pins.put("ge", 7);
		saved.tidy();
		assertEquals(Furnishings.LOOKS, saved.looks.size());
		assertEquals(0, saved.chosen);
		assertNotNull(saved.auto);
		assertNull(saved.pins.get("ge"));
	}

	@Test
	public void coloursHaveChatNames()
	{
		assertEquals("red", Furnishings.colourName(0xdc2828));
		assertEquals("teal", Furnishings.colourName(0x20c0b0));
		assertEquals("dark blue", Furnishings.colourName(0x101a60));
		assertEquals("white", Furnishings.colourName(0xf8f8f8));
		assertEquals("black", Furnishings.colourName(0x050505));
	}
}
