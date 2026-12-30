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
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(BankStandingConfig.GROUP)
public interface BankStandingConfig extends Config
{
	String GROUP = "bankstanding";
	String ACCENT_KEY = "accentColour";
	/** How much smaller "Compact overlays" draws them. */
	double COMPACT_SCALE = 0.7;

	/** Where the peek timer sits: a side of the bank, above the chatbox or beside the minimap. */
	enum PeekTimerPosition
	{
		ABOVE("Above the bank"),
		BELOW("Below the bank"),
		LEFT("Left of the bank"),
		RIGHT("Right of the bank"),
		ABOVE_CHAT("Above the chatbox"),
		BY_MINIMAP("Beside the minimap");

		private final String label;

		PeekTimerPosition(String label)
		{
			this.label = label;
		}

		@Override
		public String toString()
		{
			return label;
		}
	}

	/** Where the side panel is scrolled to when you log in. */
	enum PanelScroll
	{
		KEEP("Where you left it"),
		TOP("Top on login");

		private final String label;

		PanelScroll(String label)
		{
			this.label = label;
		}

		@Override
		public String toString()
		{
			return label;
		}
	}

	@ConfigItem(
		keyName = "showSkillTile",
		name = "Show skill tile",
		description = "Show the skills-tab style tile with your level. The skill guide also opens from the side panel."
	)
	default boolean showSkillTile()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showCape",
		name = "Show 99 cape",
		description = "At level 99, wear the Bank Standing cape while you bank stand. Only you can see it."
	)
	default boolean showCape()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showRug",
		name = "Show rug",
		description = "From level 10, stand on a rug while you bank stand. Only you can see it."
	)
	default boolean showRug()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showSeat",
		name = "Show seat",
		description = "From level 60, sit while you bank stand. Only you can see it."
	)
	default boolean showSeat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showPet",
		name = "Show pets",
		description = "Once you have a Bank Standing pet, it keeps you company while you bank stand. Only you can see it."
	)
	default boolean showPet()
	{
		return true;
	}

	@ConfigItem(
		keyName = "fidgets",
		name = "Fidget",
		description = "From level 25, your character fidgets now and then while you bank stand."
	)
	default boolean fidgets()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bankerChat",
		name = "Bankers talk",
		description = "From level 30, nearby bankers say something now and then while you bank stand. From level 95, they also salute you when you start."
	)
	default boolean bankerChat()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showModifiers",
		name = "Show active modifiers",
		description = "While you bank stand, show a small box for each emote or full set that's helping, with a timer for emotes. Hidden ones only show once you've found them."
	)
	default boolean showModifiers()
	{
		return true;
	}

	@ConfigItem(
		keyName = "teaDelivery",
		name = "Bankers bring tea",
		description = "From level 85, a banker brings you a cup of tea now and then while you bank stand."
	)
	default boolean teaDelivery()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showHitsplats",
		name = "Show hitsplats",
		description = "Show a hitsplat over your character for each Bank Standing XP drop."
	)
	default boolean showHitsplats()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showXpDrops",
		name = "Show XP drops",
		description = "Show Bank Standing XP drops in the corner of the screen."
	)
	default boolean showXpDrops()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showCollectionPopups",
		name = "Show collection log popups",
		description = "Show a popup when something new goes in the collection log. It's still added to the log when this is off."
	)
	default boolean showCollectionPopups()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showXpWasted",
		name = "Show XP wasted",
		description = "Show the XP wasted card in the side panel: the Bank Standing XP you'd have earned if you'd spent your other logged-in time at a bank."
	)
	default boolean showXpWasted()
	{
		return true;
	}

	@ConfigItem(
		keyName = "chatMessages",
		name = "Chat messages",
		description = "Say in chat when you level up or find something new for the collection log."
	)
	default boolean chatMessages()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showPeekTimer",
		name = "Show peek timer",
		description = "While you peek in the bank, show a stopwatch counting down until your stand ends."
	)
	default boolean showPeekTimer()
	{
		return true;
	}

	@ConfigItem(
		keyName = "peekTimerPosition",
		name = "Peek timer position",
		description = "Where the peek timer sits: a side of the bank, above the chatbox, or beside the minimap."
	)
	default PeekTimerPosition peekTimerPosition()
	{
		return PeekTimerPosition.ABOVE;
	}

	@ConfigItem(
		keyName = "compactOverlays",
		name = "Compact overlays",
		description = "Draw the skill tile, active modifiers, XP drops and peek timer smaller."
	)
	default boolean compactOverlays()
	{
		return false;
	}

	@ConfigItem(
		keyName = ACCENT_KEY,
		name = "Sidebar accent colour",
		description = "The colour of the side panel's highlights, bars and graphs. First place on the bank leaderboard stays gold."
	)
	default Color accentColour()
	{
		return PanelGraphs.DEFAULT_ACCENT;
	}

	@ConfigItem(
		keyName = "panelScroll",
		name = "Side panel scroll",
		description = "When you log in, open the side panel where you left it, even after restarting RuneLite, or back at the top."
	)
	default PanelScroll panelScroll()
	{
		return PanelScroll.KEEP;
	}
}
