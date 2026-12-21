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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.AnimationController;
import net.runelite.api.Client;
import net.runelite.api.CollisionData;
import net.runelite.api.ItemComposition;
import net.runelite.api.JagexColor;
import net.runelite.api.ModelData;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Player;
import net.runelite.api.RuneLiteObject;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.AnimationID;
import nz.tate.bankstanding.core.Furnishings;
import nz.tate.bankstanding.core.Moments;
import nz.tate.bankstanding.core.Unlocks;

/**
 * The level unlocks you can see while standing: the rug, the seat, fidgeting, bankers
 * talking to you, and the cape emote. All of it is drawn in this client only; nothing is sent
 * to the server and nobody else sees it. Runs on the client thread.
 */
@Slf4j
@Singleton
class StandCosmetics
{
	// Rug pieces: corner, side, middle. The standard rug is red with a gold trim. The game's
	// worn rug (objects 917 and 918) has only corners and sides, so its middle is the standard
	// rug's, recoloured to match.
	private static final int[] WORN_RUG = {1061, 1117, 1067};
	private static final int[] RUG = {1110, 1134, 1067};
	private static final short RUG_BODY = 926;
	private static final short RUG_TRIM = 9145;
	/** The standard rug middle's pattern. */
	private static final short RUG_PATTERN = 0;
	private static final short WORN_BODY = 7952;
	private static final short WORN_TRIM = 9114;
	private static final short BLUE_BODY = (short) 46249;
	private static final short BLUE_TRIM = (short) 47378;
	private static final short GOLD_BODY = 9000;
	private static final int GILD_HUE = 7;
	private static final int GILD_SATURATION = 6;

	private static final int STOOL_MODEL = 10089;
	private static final int STOOL_SIT = AnimationID.CHAIR_SIT_READY_STOOL_1;
	private static final int THRONE_MODEL = 12594;
	private static final int THRONE_SIT = AnimationID.CHAIR_SIT_READY_THRONE_4;
	/** The Construction crystal throne (object 13670), from the Bank crystal drop. */
	private static final int CRYSTAL_MODEL = 12590;
	private static final int CRYSTAL_SIT = AnimationID.CHAIR_SIT_READY_THRONE_6;

	/** The Golden booth key's sparkle: the Tombs of Amascut chest sparkles (spotanim 4406), looping over you. */
	private static final int SPARKLE_MODEL = 62367;
	private static final int SPARKLE_ANIMATION = 15104;
	private static final int SPARKLE_SCALE = 160;
	/** How high over the ground the sparkles hang: just above your head, sitting or standing. */
	private static final int SPARKLE_HEIGHT = 190;

	/** At 99 the gold carpet comes with riches: coin piles on its corners and gold bars at the front and back. */
	private static final int COIN_PILE = 1004;
	private static final int GOLD_BAR = 2357;
	private static final int RICHES_SCALE = 192;

	/** The side table: a small round mahogany one, narrowed so it fits beside you. */
	private static final int TABLE_MODEL = 30926;
	private static final int TABLE_WIDTH_SCALE = 80;
	/** How far the table stands from you each way, in local units: pulled in from the corner tile's middle. */
	private static final int TABLE_REACH = 92;
	private static final int CUP_SCALE = 64;

	private static final int[] FIDGETS = {AnimationID.EMOTE_THINK, AnimationID.EMOTE_SHRUG, AnimationID.EMOTE_YAWN};
	private static final int CAPE_EMOTE = AnimationID.MAX_CAPE_PLAYER_ANIM;
	private static final int CAPE_EMOTE_SPOTANIM = 1286;
	private static final int CAPE_EMOTE_KEY = 0x42414E50;
	/** Ticks an animation we played is ignored by the emote bonuses. */
	private static final int OWN_ANIMATION_TICKS = 8;

	private static final int SALUTE = AnimationID.EMOTE_BOW;
	/**
	 * How bankers with a human skeleton idle. Only they can bow: a human animation pulls the
	 * dwarf, gnome, TzHaar and other bankers out of shape, so those just say their line.
	 */
	private static final Set<Integer> HUMAN_IDLES = Set.of(AnimationID.HUMAN_READY, 4424, 8764, 11092, 15055);
	private static final String[] SALUTE_LINES = {
		"Banker on the floor!", "Welcome back!", "An honour, as always.", "Look sharp, everyone!",
	};

	private static final String[] BANKER_LINES = {
		"Back again?", "Nice day for it.", "Your usual spot is free.", "Still here?",
		"Don't mind me, just counting coins.", "I could set my watch by you.",
		"Busy day, isn't it?", "Take your time.",
	};
	private static final String[] REGULAR_LINES = {
		"Good to see a regular!", "We saved your spot.", "Standing like a pro.",
		"The bank wouldn't be the same without you.",
	};
	/** Said when a banker hands you tea, from level 85. */
	private static final String[] TEA_LINES = {
		"Here's your cuppa.", "Milk, no sugar, right?", "Fresh from the pot.", "Careful, it's hot.",
		"Tea's on the house.", "Thought you could use a brew.",
	};
	/**
	 * Said by the banker at the Fractured Archive: hints toward the phrases that work there,
	 * never the phrases themselves.
	 */
	private static final String[] ARCHIVE_LINES = {
		"Last chance to deposit before the cliff face.", "Everyone calls this place by a nickname from the trailer.",
		"The builders' note ends with a prayer to their god.", "They left this place for something more important.",
		"The Guthixians named that stone after a hand.", "Juna says these rocks once cried.",
		"He sent the gods away by decree, you know.", "That megarare hammer has two ways to swing.",
		"Everyone's begging for the megarare.", "A Mahjarrat took the stone that opened this place.",
		"An assassin once told you it wasn't personal.", "Bork brought friends this time.",
		"Stop pinging your inventory at people.", "The general plans at a board out west.",
		"Looking for a team? There's a board east of me.", "A new prayer takes more than a bit of reading.",
	};
	/** At the Archive the banker sits on the east chest and calls across to the west one. */
	private static final int ARCHIVE_BANKER_TILES = 20;
	private static final int BANKER_TILES = 10;
	/** The drink animation you do when the tea arrives, if you aren't sitting. */
	private static final int DRINK = AnimationID.HUMAN_EAT;
	private static final String[] MASTER_LINES = {
		"Good day, Master.", "An honour, Master.", "Master of the bank floor!",
		"Can I get you anything, Master?",
	};

	private final Client client;
	private final Random random = new Random();

	private final List<RuneLiteObject> rugPieces = new ArrayList<>();
	/** The rug laid out, with its colour and extras; null for none. */
	private Furnishings.Shown rugShown;
	private RuneLiteObject sparkle;
	private boolean sparkleOn;
	/** The bankers near you in gold, standing in for the real ones, which aren't drawn meanwhile. */
	private final Map<NPC, RuneLiteObject> goldBankers = new HashMap<>();
	/** Each kind of banker's gold model, by NPC id. */
	private final Map<Integer, ModelData> goldModels = new HashMap<>();
	private RuneLiteObject seatObject;
	private final List<RuneLiteObject> riches = new ArrayList<>();
	private RuneLiteObject table;
	private RuneLiteObject tableCup;
	/** The corner tile the table is on, as {dx, dy} from you; null for no table. */
	private int[] tableTile;
	private boolean tableOn;
	private int tableHeight;
	private final TeaDelivery teaDelivery;
	private final Pets pets;
	/** Whether tea has come this stand: one cup a stand. */
	private boolean teaServed;
	private Unlocks.Seat seatShown = Unlocks.Seat.NONE;
	private boolean seatGilded;
	private int sitAnimation = -1;
	private int standingIdlePose = -1;
	private boolean wasStanding;
	private int nextFidgetTick;
	private int nextBankerTick;
	private int ownAnimation = -1;
	private int ownAnimationUntilTick;

	@Inject
	StandCosmetics(Client client, TeaDelivery teaDelivery, Pets pets)
	{
		this.client = client;
		this.teaDelivery = teaDelivery;
		this.pets = pets;
	}

	/**
	 * Called every game tick with whether a stand is under way, what's switched on, the
	 * furnishings to lay out, the bank you're at and the banks you've stood at.
	 */
	void tick(boolean standing, int level, BankStandingConfig config, Furnishings.Shown furnishings,
		boolean moneybag, boolean rat, boolean butterfly, String bankKey, Set<String> visited)
	{
		Player player = client.getLocalPlayer();
		if (player == null || !standing || !onLand(player))
		{
			clear();
			return;
		}
		int now = client.getTickCount();
		boolean started = !wasStanding;
		wasStanding = true;

		Furnishings.Shown rug = config.showRug() && furnishings.rug != Unlocks.Rug.NONE ? furnishings : null;
		Unlocks.Seat seat = config.showSeat() ? furnishings.seat : Unlocks.Seat.NONE;
		boolean tableChanged = started || furnishings.table != tableOn;
		if (tableChanged)
		{
			placeTable(player, furnishings.table);
		}
		// The coins on the rug make way for the table.
		if (tableChanged || (rug == null ? rugShown != null : !rug.sameRug(rugShown)))
		{
			placeRug(player, rug);
		}
		boolean gilded = furnishings.gildedSeat;
		if (started || seat != seatShown || gilded != seatGilded)
		{
			placeSeat(player, seat, gilded);
		}
		if (started || furnishings.goldenBooth != sparkleOn)
		{
			placeSparkle(player, furnishings.goldenBooth);
		}
		gildBankers(player, furnishings.goldenBankers);
		keepSitting(player);
		pets.tick(player, moneybag, rat, butterfly);

		if (started)
		{
			nextFidgetTick = now + 20 + random.nextInt(40);
			nextBankerTick = now + 3 + random.nextInt(5);
			if (config.bankerChat() && Unlocks.salute(level))
			{
				salute(player, level, SALUTE);
				nextBankerTick = now + 15 + random.nextInt(15);
			}
		}
		if (config.fidgets() && Unlocks.fidgets(level) && now >= nextFidgetTick)
		{
			nextFidgetTick = now + 40 + random.nextInt(60);
			// The fidgets are standing emotes, so they'd pull you half out of your seat.
			if (player.getAnimation() == -1 && sitAnimation == -1)
			{
				play(player, FIDGETS[random.nextInt(FIDGETS.length)]);
			}
		}
		if (config.bankerChat() && Unlocks.bankersNotice(level) && now >= nextBankerTick)
		{
			nextBankerTick = now + 60 + random.nextInt(120);
			bankerSays(player, level, config.teaDelivery(), bankKey, visited);
		}
	}

	/** Takes everything away and puts your normal pose back. */
	void clear()
	{
		wasStanding = false;
		removeRug();
		rugShown = null;
		placeTable(null, false);
		placeSparkle(null, false);
		gildBankers(null, false);
		if (seatObject != null)
		{
			seatObject.setActive(false);
			seatObject = null;
		}
		seatShown = Unlocks.Seat.NONE;
		pets.clear();
		teaDelivery.clear();
		teaServed = false;
		standUp(client.getLocalPlayer());
	}

	/**
	 * An item's model as it looks on the ground, with the item's own colours: a gold bar is the
	 * bronze bar model recoloured, for one. A copy, safe to scale.
	 */
	static ModelData itemModel(Client client, int item)
	{
		ItemComposition composition = client.getItemDefinition(item);
		int id = composition.getInventoryModel();
		ModelData data = id < 0 ? null : client.loadModelData(id);
		if (data == null)
		{
			return null;
		}
		ModelData model = data.cloneVertices().cloneColors();
		short[] from = composition.getColorToReplace();
		short[] to = composition.getColorToReplaceWith();
		if (from != null && to != null)
		{
			for (int i = 0; i < Math.min(from.length, to.length); i++)
			{
				model.recolor(from[i], to[i]);
			}
		}
		return model;
	}

	/** The 99 cape emote: the max cape animation, played in this client only. */
	void capeEmote()
	{
		Player player = client.getLocalPlayer();
		if (player != null)
		{
			play(player, CAPE_EMOTE);
			player.createSpotAnim(CAPE_EMOTE_KEY, CAPE_EMOTE_SPOTANIM, 0, 0);
		}
	}

	/** True for an animation this class just played, so it doesn't count as the player's emote. */
	boolean isOwnAnimation(int animation)
	{
		return animation == ownAnimation && client.getTickCount() <= ownAnimationUntilTick;
	}

	private void play(Player player, int animation)
	{
		ownAnimation = animation;
		ownAnimationUntilTick = client.getTickCount() + OWN_ANIMATION_TICKS;
		player.setAnimation(animation);
		player.setAnimationFrame(0);
	}

	/** Boats move under you, so the props are only laid out on solid ground. */
	private boolean onLand(Player player)
	{
		WorldView view = player.getWorldView();
		return view != null && view.isTopLevel();
	}

	private void placeRug(Player player, Furnishings.Shown shown)
	{
		removeRug();
		rugShown = shown;
		if (shown == null)
		{
			return;
		}
		Unlocks.Rug rug = shown.rug;
		int[] pieces = rug == Unlocks.Rug.WORN ? WORN_RUG : RUG;
		for (int dx = -1; dx <= 1; dx++)
		{
			for (int dy = -1; dy <= 1; dy++)
			{
				int edges = Math.abs(dx) + Math.abs(dy);
				ModelData base = client.loadModelData(pieces[edges == 2 ? 0 : edges == 1 ? 1 : 2]);
				if (base == null)
				{
					removeRug();
					rugShown = null;
					return;
				}
				ModelData piece = base.cloneColors();
				if (rug == Unlocks.Rug.WORN && edges == 0)
				{
					piece.recolor(RUG_BODY, WORN_BODY).recolor(RUG_PATTERN, WORN_TRIM);
				}
				else if (rug == Unlocks.Rug.BLUE)
				{
					piece.recolor(RUG_BODY, BLUE_BODY).recolor(RUG_TRIM, BLUE_TRIM);
				}
				else if (rug == Unlocks.Rug.GOLD)
				{
					// Its trim stays the standard one: bright gold trim comes from the Gold leaf drop.
					piece.recolor(RUG_BODY, GOLD_BODY);
				}
				furnish(piece, rug, shown);
				int turns = edges == 0 ? 0 : turnsToFaceMiddle(base, dx, dy);
				RuneLiteObject object = spawn(player, piece, dx, dy, turns * 512);
				if (object != null)
				{
					rugPieces.add(object);
				}
			}
		}
		if (shown.riches)
		{
			placeRiches(player);
		}
	}

	/**
	 * The Bank dye and gold leaf, on a rug piece already in its rug's colours: the body is
	 * dyed and the trim turned gold. The worn rug's own pieces have their own body and trim
	 * colours, so each is swapped wherever it appears.
	 */
	private static void furnish(ModelData piece, Unlocks.Rug rug, Furnishings.Shown shown)
	{
		short[] bodies;
		short[] trims;
		switch (rug)
		{
			case WORN:
				bodies = new short[]{WORN_BODY};
				trims = new short[]{WORN_TRIM};
				break;
			case BLUE:
				bodies = new short[]{BLUE_BODY};
				trims = new short[]{BLUE_TRIM};
				break;
			case GOLD:
				bodies = new short[]{GOLD_BODY};
				trims = new short[]{RUG_TRIM};
				break;
			default:
				bodies = new short[]{RUG_BODY};
				trims = new short[]{RUG_TRIM};
				break;
		}
		if (shown.dye != Furnishings.NO_DYE)
		{
			short dye = JagexColor.rgbToHSL(shown.dye, 1.0);
			for (short body : bodies)
			{
				piece.recolor(body, dye);
			}
		}
	}

	/** The Golden booth key's sparkle, looping just over your head; false takes it away. */
	private void placeSparkle(Player player, boolean on)
	{
		if (sparkle != null)
		{
			sparkle.setActive(false);
			sparkle = null;
		}
		sparkleOn = on;
		if (player == null || !on)
		{
			return;
		}
		ModelData model = client.loadModelData(SPARKLE_MODEL);
		LocalPoint you = player.getLocalLocation();
		if (model == null || you == null)
		{
			return;
		}
		RuneLiteObject object = client.createRuneLiteObject();
		object.setModel(model.cloneVertices().scale(SPARKLE_SCALE, SPARKLE_SCALE, SPARKLE_SCALE)
			.light(64 + 30, 768 + 30 * 5, -50, -10, -50));
		// Looped the way the pets are, through a controller.
		AnimationController controller = new AnimationController(client, client.loadAnimation(SPARKLE_ANIMATION));
		controller.setOnFinished(AnimationController::loop);
		object.setAnimationController(controller);
		object.setLocation(you, player.getWorldLocation().getPlane());
		object.setZ(object.getZ() - SPARKLE_HEIGHT);
		object.setActive(true);
		sparkle = object;
	}

	/** Stands the side table on a free corner beside you; false takes it away, with any cup on it. */
	private void placeTable(Player player, boolean on)
	{
		if (table != null)
		{
			table.setActive(false);
			table = null;
		}
		if (tableCup != null)
		{
			tableCup.setActive(false);
			tableCup = null;
		}
		tableOn = on;
		tableTile = null;
		ModelData data = player == null || !on ? null : client.loadModelData(TABLE_MODEL);
		int[] corner = data == null ? null : freeCorner(player);
		if (corner != null)
		{
			ModelData model = data.cloneVertices().scale(TABLE_WIDTH_SCALE, 128, TABLE_WIDTH_SCALE);
			tableHeight = Math.round(-top(model));
			tableTile = corner;
			table = onTable(player, model, 0);
		}
		teaDelivery.avoid(tableTile);
		pets.avoid(tableTile);
	}

	/** Your tea, left on the side table until the stand ends. */
	private void putCupOnTable(Player player)
	{
		if (table == null || tableCup != null)
		{
			return;
		}
		ModelData cup = itemModel(client, Unlocks.CUP_OF_TEA);
		if (cup != null)
		{
			tableCup = onTable(player, cup.scale(CUP_SCALE, CUP_SCALE, CUP_SCALE), tableHeight);
		}
	}

	private RuneLiteObject onTable(Player player, ModelData model, int height)
	{
		LocalPoint you = LocalPoint.fromWorld(player.getWorldView(), player.getWorldLocation());
		if (you == null)
		{
			return null;
		}
		RuneLiteObject object = client.createRuneLiteObject();
		object.setModel(model.light());
		object.setLocation(new LocalPoint(you.getX() + tableTile[0] * TABLE_REACH, you.getY() + tableTile[1] * TABLE_REACH,
			player.getWorldView()), player.getWorldLocation().getPlane());
		object.setZ(object.getZ() - height);
		object.setActive(true);
		return object;
	}

	/** The model's highest point; up is negative. */
	private static float top(ModelData model)
	{
		float top = 0;
		float[] ys = model.getVerticesY();
		for (int i = 0; i < model.getVerticesCount(); i++)
		{
			top = Math.min(top, ys[i]);
		}
		return top;
	}

	/**
	 * The corner tile for the table, as {dx, dy}: in front of you on the right, then the left,
	 * then behind, skipping corners with a wall or something else in the way. Null if none is
	 * free. The four sides belong to the pets and the gold bars.
	 */
	private static int[] freeCorner(Player player)
	{
		WorldView view = player.getWorldView();
		LocalPoint you = LocalPoint.fromWorld(view, player.getWorldLocation());
		CollisionData[] maps = view.getCollisionMaps();
		if (you == null || maps == null || maps[view.getPlane()] == null)
		{
			return null;
		}
		int[][] flags = maps[view.getPlane()].getFlags();
		// Facing 0 is south, 512 west, 1024 north, 1536 east.
		int[][] ways = {{0, -1}, {-1, 0}, {0, 1}, {1, 0}};
		int[] ahead = ways[(player.getOrientation() + 256 & 2047) / 512];
		int[] right = {ahead[1], -ahead[0]};
		for (int[] pick : new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}})
		{
			int dx = ahead[0] * pick[0] + right[0] * pick[1];
			int dy = ahead[1] * pick[0] + right[1] * pick[1];
			int x = you.getSceneX();
			int y = you.getSceneY();
			if (x + dx >= 0 && y + dy >= 0 && x + dx < flags.length && y + dy < flags[0].length
				&& TeaDelivery.canStep(flags, x, y, dx, dy))
			{
				return new int[]{dx, dy};
			}
		}
		return null;
	}

	/** Coin piles on the gold carpet's corners and gold bars front and back: you've made it. */
	private void placeRiches(Player player)
	{
		int[][] corners = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
		for (int[] corner : corners)
		{
			if (!Arrays.equals(corner, tableTile))
			{
				addRiches(player, COIN_PILE, corner[0], corner[1]);
			}
		}
		addRiches(player, GOLD_BAR, 0, -1);
		addRiches(player, GOLD_BAR, 0, 1);
	}

	private void addRiches(Player player, int item, int dx, int dy)
	{
		ModelData data = itemModel(client, item);
		if (data == null)
		{
			return;
		}
		RuneLiteObject object = spawn(player, data.scale(RICHES_SCALE, RICHES_SCALE, RICHES_SCALE), dx, dy,
			random.nextInt(2048));
		if (object != null)
		{
			riches.add(object);
		}
	}

	private void removeRug()
	{
		for (RuneLiteObject piece : rugPieces)
		{
			piece.setActive(false);
		}
		rugPieces.clear();
		for (RuneLiteObject piece : riches)
		{
			piece.setActive(false);
		}
		riches.clear();
	}

	/**
	 * How many quarter turns make a rug edge piece face the middle. The game's edge pieces only
	 * cover the inner part of their tile (the rug's edge falls mid-tile), so the piece is turned
	 * until the area it covers points back towards the player's tile. A quarter turn moves a
	 * point (x, z) to (z, -x), the same way the renderer turns an object.
	 */
	private static int turnsToFaceMiddle(ModelData model, int dx, int dy)
	{
		double[] centre = centre(model);
		double x = centre[0];
		double z = centre[1];
		int best = 0;
		double bestScore = Double.NEGATIVE_INFINITY;
		for (int turns = 0; turns < 4; turns++)
		{
			double score = -(x * dx + z * dy);
			if (score > bestScore)
			{
				bestScore = score;
				best = turns;
			}
			double turned = z;
			z = -x;
			x = turned;
		}
		return best;
	}

	/** The average x and z of the model's vertices. */
	private static double[] centre(ModelData model)
	{
		float[] xs = model.getVerticesX();
		float[] zs = model.getVerticesZ();
		int n = model.getVerticesCount();
		double x = 0;
		double z = 0;
		for (int i = 0; i < n; i++)
		{
			x += xs[i];
			z += zs[i];
		}
		return n == 0 ? new double[]{0, 0} : new double[]{x / n, z / n};
	}

	private void placeSeat(Player player, Unlocks.Seat seat, boolean gilded)
	{
		seatGilded = gilded;
		if (seatObject != null)
		{
			seatObject.setActive(false);
			seatObject = null;
		}
		standUp(player);
		seatShown = seat;
		if (seat == Unlocks.Seat.NONE)
		{
			return;
		}
		ModelData model = client.loadModelData(seat == Unlocks.Seat.CRYSTAL ? CRYSTAL_MODEL
			: seat == Unlocks.Seat.THRONE ? THRONE_MODEL : STOOL_MODEL);
		if (model == null)
		{
			seatShown = Unlocks.Seat.NONE;
			return;
		}
		seatObject = spawn(player, gilded ? gild(model) : model, 0, 0, player.getOrientation());
		sitAnimation = seat == Unlocks.Seat.CRYSTAL ? CRYSTAL_SIT : seat == Unlocks.Seat.THRONE ? THRONE_SIT : STOOL_SIT;
	}

	/** Whether this NPC is a banker shown in gold, so the real one shouldn't be drawn. Client thread. */
	boolean hidesBanker(NPC npc)
	{
		return goldBankers.containsKey(npc);
	}

	/**
	 * The Midas ledger: every banker within talking distance swapped for a gold copy, which
	 * stands where they stand, faces where they face and idles like them. Off, or for a banker
	 * who walks off, the real one comes back.
	 */
	private void gildBankers(Player player, boolean on)
	{
		Set<NPC> near = new HashSet<>();
		if (on && player != null)
		{
			WorldPoint here = player.getWorldLocation();
			for (NPC npc : client.getTopLevelWorldView().npcs())
			{
				NPCComposition composition = npc.getTransformedComposition();
				if (composition != null && hasBankAction(composition.getActions())
					&& npc.getWorldLocation().distanceTo2D(here) <= BANKER_TILES)
				{
					near.add(npc);
				}
			}
		}
		goldBankers.entrySet().removeIf(entry ->
		{
			if (near.contains(entry.getKey()))
			{
				return false;
			}
			entry.getValue().setActive(false);
			return true;
		});
		for (NPC npc : near)
		{
			RuneLiteObject gold = goldBankers.get(npc);
			if (gold == null)
			{
				NPCComposition composition = npc.getTransformedComposition();
				ModelData model = goldModels.computeIfAbsent(composition.getId(), id -> goldModel(composition));
				if (model == null)
				{
					continue;
				}
				gold = client.createRuneLiteObject();
				gold.setModel(model.light(64, 850, -30, -50, -30));
				idle(gold, npc);
				gold.setActive(true);
				goldBankers.put(npc, gold);
			}
			LocalPoint at = npc.getLocalLocation();
			if (at != null)
			{
				gold.setLocation(at, npc.getWorldLocation().getPlane());
			}
			gold.setOrientation(npc.getCurrentOrientation());
		}
	}

	/** Loops the gold copy through the banker's own idle animation. */
	private void idle(RuneLiteObject gold, NPC npc)
	{
		int idle = npc.getIdlePoseAnimation();
		if (idle != -1)
		{
			AnimationController controller = new AnimationController(client, client.loadAnimation(idle));
			controller.setOnFinished(AnimationController::loop);
			gold.setAnimationController(controller);
		}
	}

	/** Every banker in talking distance bows, and one of them says something. */
	private void salute(Player player, int level, int animation)
	{
		List<NPC> bankers = bankersWithin(player, BANKER_TILES);
		for (NPC banker : bankers)
		{
			if (!HUMAN_IDLES.contains(banker.getIdlePoseAnimation()))
			{
				continue;
			}
			RuneLiteObject gold = goldBankers.get(banker);
			if (gold != null)
			{
				AnimationController controller = new AnimationController(client, client.loadAnimation(animation));
				controller.setOnFinished(done -> idle(gold, banker));
				gold.setAnimationController(controller);
			}
			else
			{
				banker.setAnimation(animation);
				banker.setAnimationFrame(0);
			}
		}
		if (!bankers.isEmpty())
		{
			String[] lines = level >= Unlocks.MAX ? MASTER_LINES : SALUTE_LINES;
			NPC speaker = bankers.get(random.nextInt(bankers.size()));
			speaker.setOverheadText(lines[random.nextInt(lines.length)]);
			speaker.setOverheadCycle(150);
		}
	}

	private List<NPC> bankersWithin(Player player, int tiles)
	{
		WorldPoint here = player.getWorldLocation();
		List<NPC> bankers = new ArrayList<>();
		for (NPC npc : client.getTopLevelWorldView().npcs())
		{
			NPCComposition composition = npc.getTransformedComposition();
			if (composition != null && hasBankAction(composition.getActions())
				&& npc.getWorldLocation().distanceTo2D(here) <= tiles)
			{
				bankers.add(npc);
			}
		}
		return bankers;
	}

	/** Has the bankers salute with this animation now, for the dev panel. */
	void devSalute(int animation)
	{
		Player player = client.getLocalPlayer();
		if (player != null)
		{
			salute(player, Unlocks.SALUTE, animation);
		}
	}

	/** Plays a fidget now, for the dev panel: an animation, or 0 for a sip that suits your seat. */
	void devFidget(int animation)
	{
		Player player = client.getLocalPlayer();
		if (player != null)
		{
			play(player, animation != 0 ? animation
				: seatShown == Unlocks.Seat.THRONE ? AnimationID.CHAIR_EAT_THRONE_4
				: seatShown == Unlocks.Seat.CRYSTAL ? AnimationID.CHAIR_EAT_THRONE_6 : AnimationID.CHAIR_EAT_STOOL_1);
		}
	}

	/** A banker's model, in gold leaf. Null if it can't be loaded. */
	private ModelData goldModel(NPCComposition composition)
	{
		int[] ids = composition.getModels();
		if (ids == null || ids.length == 0)
		{
			return null;
		}
		ModelData[] parts = new ModelData[ids.length];
		for (int i = 0; i < ids.length; i++)
		{
			parts[i] = client.loadModelData(ids[i]);
			if (parts[i] == null)
			{
				return null;
			}
		}
		ModelData model = client.mergeModels(parts);
		int width = composition.getWidthScale();
		int height = composition.getHeightScale();
		if (width != 128 || height != 128)
		{
			model = model.cloneVertices().scale(width, height, width);
		}
		return gild(model);
	}

	/** The seat in gold leaf: every colour turned gold, keeping its light and shade. */
	private static ModelData gild(ModelData model)
	{
		ModelData gilded = model.cloneColors();
		java.util.Set<Short> colours = new java.util.HashSet<>();
		for (short colour : gilded.getFaceColors())
		{
			colours.add(colour);
		}
		for (short colour : colours)
		{
			int luminance = JagexColor.unpackLuminance(colour);
			// Gold: the hue and saturation of the gold carpet, a little brighter so it shines.
			int lifted = Math.min(JagexColor.LUMINANCE_MAX, 20 + luminance * 9 / 10);
			gilded.recolor(colour, JagexColor.packHSL(GILD_HUE, GILD_SATURATION, lifted));
		}
		return gilded;
	}

	/** The game can reset your idle pose at any time, so the sitting pose is put back every tick. */
	private void keepSitting(Player player)
	{
		if (sitAnimation == -1)
		{
			return;
		}
		int idle = player.getIdlePoseAnimation();
		if (idle != sitAnimation)
		{
			standingIdlePose = idle;
			player.setIdlePoseAnimation(sitAnimation);
		}
		if (player.getPoseAnimation() == standingIdlePose)
		{
			player.setPoseAnimation(sitAnimation);
		}
		if (seatObject != null)
		{
			seatObject.setOrientation(player.getOrientation());
		}
	}

	private void standUp(Player player)
	{
		if (sitAnimation != -1 && player != null && standingIdlePose != -1)
		{
			if (player.getIdlePoseAnimation() == sitAnimation)
			{
				player.setIdlePoseAnimation(standingIdlePose);
			}
			if (player.getPoseAnimation() == sitAnimation)
			{
				player.setPoseAnimation(standingIdlePose);
			}
		}
		sitAnimation = -1;
		standingIdlePose = -1;
	}

	/** Places a model on the tile (dx, dy) away from the player. */
	private RuneLiteObject spawn(Player player, ModelData model, int dx, int dy, int orientation)
	{
		LocalPoint here = LocalPoint.fromWorld(player.getWorldView(), player.getWorldLocation().dx(dx).dy(dy));
		if (here == null)
		{
			return null;
		}
		RuneLiteObject object = client.createRuneLiteObject();
		object.setModel(model.light());
		object.setLocation(here, player.getWorldLocation().getPlane());
		object.setOrientation(orientation);
		object.setActive(true);
		return object;
	}

	private void bankerSays(Player player, int level, boolean tea, String bankKey, Set<String> visited)
	{
		boolean archive = Moments.atArchive(bankKey);
		List<NPC> bankers = bankersWithin(player, archive ? ARCHIVE_BANKER_TILES : BANKER_TILES);
		NPC banker = bankers.isEmpty() ? null : bankers.get(random.nextInt(bankers.size()));
		if (tea && Unlocks.tea(level) && !teaServed && !teaDelivery.isBusy() && random.nextInt(3) == 0)
		{
			// One cup a stand, carried over by a banker.
			teaServed = true;
			teaDelivery.start(player, banker, bankKey, visited, TEA_LINES[random.nextInt(TEA_LINES.length)],
				() -> drinkTea(player));
			return;
		}
		if (banker == null)
		{
			return;
		}
		String[] lines = archive && random.nextBoolean() ? ARCHIVE_LINES
			: level >= Unlocks.MAX ? MASTER_LINES : level >= 70 && random.nextBoolean() ? REGULAR_LINES : BANKER_LINES;
		banker.setOverheadText(lines[random.nextInt(lines.length)]);
		banker.setOverheadCycle(150);
	}

	/** Sends a banker over with tea now, for the dev panel. */
	void devTea(String bankKey, Set<String> visited, String banker)
	{
		Player player = client.getLocalPlayer();
		if (player != null)
		{
			teaDelivery.clear();
			teaServed = false;
			nextBankerTick = 0;
			NPC local = null;
			for (NPC npc : client.getTopLevelWorldView().npcs())
			{
				NPCComposition composition = npc.getTransformedComposition();
				if (composition != null && hasBankAction(composition.getActions())
					&& npc.getWorldLocation().distanceTo2D(player.getWorldLocation()) <= ARCHIVE_BANKER_TILES)
				{
					local = npc;
				}
			}
			teaServed = true;
			teaDelivery.start(player, local, bankKey, visited, TEA_LINES[random.nextInt(TEA_LINES.length)],
				() -> drinkTea(player), banker);
		}
	}

	/** You take a sip when the tea arrives, unless you're sitting, where a standing animation looks wrong. */
	private void drinkTea(Player player)
	{
		putCupOnTable(player);
		if (sitAnimation == -1 && player.getAnimation() == -1)
		{
			play(player, DRINK);
		}
	}

	private static boolean hasBankAction(String[] actions)
	{
		if (actions == null)
		{
			return false;
		}
		for (String action : actions)
		{
			if ("Bank".equalsIgnoreCase(action))
			{
				return true;
			}
		}
		return false;
	}
}
