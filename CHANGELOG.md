# Changelog

## 1.12.1

- **Side panel scroll**: a new setting. By default the side panel now opens where you left
  it when you log in, even after restarting RuneLite. Pick **Top on login** to start at the
  top instead.

## 1.12

- **Side table** (level 65): a small table stands beside you while you bank stand, and your
  tea stays on it once a banker has brought it. Switch it off for each look in Furnishings.
- **Pet luck** (level 65): until you get your first pet, your first hour of bank standing each
  day rolls for pets twice.
- **Bankers salute you** (level 95): the bankers near you bow when you start a stand.
- A few more secret phrases to find.

## 1.11

- **Furnishings**: a new side panel card for what's laid out while you stand. Pick any rug or
  seat you've unlocked, not just your best: a red carpet at 99, or the stool instead of the
  throne. A preview at the top shows what's out.
- **Saved looks**: keep three looks, each with its own rug, colour, seat and extras, rename
  them, and switch between them with one click. Pin a look to the bank you're standing at and
  it comes out by itself whenever you stand there.
- **New drops that unlock things**, all in the collection log, each telling you what it
  unlocks when it drops:
  - **Bank dye**: dye your rug any colour, and unlock **Auto**, a look that matches the rug to
    the bank: sand in the desert, crystal in Prifddinas, lava in TzHaar, and more.
  - **Bank crystal** (from level 60): the Construction crystal throne to sit on.
  - **Midas ledger**: the bankers near you turn to gold while you stand.
- **Old drops that unlock things now**:
  - **Gold leaf**: gilds your stool or crystal throne.
  - **Golden booth key**: a golden sparkle over your head while you stand.
- The coins and gold bars at 99 can now go on any rug, or be switched off.
- The gold carpet's trim now matches the other rugs.
- **Pets**: a new side panel card shows your pets. Ones you haven't found are a shadow; click
  one you have to bring it out (in colour) or put it away (in grey).
- **Fold away cards**: click any side panel card's heading to fold it down, and again to open
  it. The panel remembers, and **Copy as image** leaves folded cards out.
- `!bs setup` shares your rug, seat and extras, and how many of the five unlocking drops you
  have.

## 1.10

- **Bank of the day**: each day one bank gives 25% more XP, on top of your other bonuses.
  Everyone has the same bank, and it changes at midnight UTC. It's at the top of the side
  panel, in chat when you log in, in the active modifiers while you stand there, and picked
  out in the collection log's Banks tab. `!bs today` shares it.
- **XP wasted**: a new side panel card shows the Bank Standing XP you'd have earned if you'd
  spent the rest of your logged-in time at a bank, and how your time splits between standing
  and not. It counts from when you update. `!bs wasted` shares it, and **Show XP wasted** in
  the settings hides it.
- **Copy as image**: a new side panel button copies a picture of your panel, ready to paste
  into Discord, and saves it in your RuneLite screenshots folder under Bank Standing.
- Big item counts in the collection log are shortened like the game's stacks (100K, 10M,
  1.2B) and coloured the same way, so they fit in the slot.
- Rares, outfit pieces and pets you haven't had yet show how many rolls you've had so far.
- Getting a pet you already have gives you a funny feeling.
- The **This session** graph shows your XP each minute as bars, with a line at your average,
  so big drops and bonus minutes stand out. Before, it was your total, which always looked
  like a straight line.

## 1.9

- **Sidebar accent colour**: a new setting to change the side panel's gold highlights, bars and
  graphs to any colour you like. First place on the bank leaderboard stays gold.
- The three pets are now much easier to get.

## 1.8

### Side panel
- A fresh look: each section has its own card, your level is shown large at the top, and
  progress to the next level is a slim gold bar. Long names like "Standing today" are no
  longer cut off.
- **This session** now has a graph of your XP, one point for each minute you stand. Hover
  over it to see your XP at that point.
- **Days stood** is a calendar. Each day you stood at a bank is shaded gold: the longer you
  stood, the brighter it is. Use the arrows to flick back through the months, and hover over
  a day to see how long you stood, or click it to see which banks you stood at and for how
  long. The heading shows the month's days and total time. Days from before 1.8 show in the
  dimmest shade, because how long you stood on them wasn't recorded.
- **Records** shows your total standing, longest stand, best day and best XP per hour as
  tiles, with your start date and milestones underneath.
- **Banks** is now a leaderboard. Each bank shows its rank, with gold, silver and bronze for
  your top three, plus its region, its share of your bank time, a bar against your most-stood
  bank, and your XP and visits there. Hover over a bank to see when you first stood there.
  It shows your top 3 banks, with **Show all** to see the rest.
- The link to this changelog is now at the top, under your title.

### Fixes
- The Blast Furnace bank is now named Blast Furnace, not "Bank near Zanaris". Time you've
  already stood there moves across.
- The deposit box inside the Tombs of Amascut raid counts as Tombs of Amascut. Time stood
  there, which showed as "Bank near Chambers of Xeric", moves across.
- Standing by the deposit box and hopper at the Motherlode Mine now counts as the Motherlode
  Mine, not "Bank near Motherlode Mine".
- Lletya's bank counts as Lletya wherever the game puts you in it. Time stood at the other
  copy, which showed as an unnamed bank, moves across.
- The collection log's Max hit entry now says it counts from level 19. Before that, a max hit
  still shows its gold splat but isn't added to the log, which looked like the log had missed it.

## 1.7.1

- The Tombs of Amascut lobby bank is now named Tombs of Amascut, not "Bank near Guardians
  of the Rift". Time you've already stood there moves across.
- Other players can now actually see your `!bs` answers. 1.7 tried to put the answer in your
  message, but the game sent what you'd typed, so everyone else only saw `!bs`. Now pressing
  Enter on `!bs` puts the answer in your chatbox, and pressing Enter again sends it.

## 1.7

### Chat commands
- Other players now see your `!bs` answers too. Your message goes out with the answer in it,
  like `!bs - Bank Standing level 87 (...)`. Anyone with the plugin sees just the answer, and
  everyone else sees it as you sent it. Every command works this way except `!bs help`.
  Long answers are shortened to fit in a chat message.

### Settings
- New switches for hitsplats, XP drops, collection log popups and Bank Standing's chat
  messages. Turning one off only hides it: you still earn the XP and the finds.
- Bankers bringing tea can now be turned off in the plugin settings.
- The peek timer can be turned off, or moved to any side of the bank, above the chatbox or
  beside the minimap.
- **Compact overlays** draws the skill tile, active modifiers, XP drops and peek timer smaller.

### Side panel
- **Time to level** shows how long the next level will take at this session's XP per hour.
- A **Reset** button starts this session's XP, time and XP per hour again from zero.

### Credits
- Thanks to WyattSociety and GarlikStixx on Twitch, now in the credits.

## 1.6

- A **Skill guide** button in the side panel opens the skill guide, so you don't need the
  skill tile to get to it.
- A **Show skill tile** checkbox in the side panel hides or shows the skill tile. It's also
  in the settings.
- Peeks last much longer: 5 seconds at level 5, 10 at 10, 20 at 20, 30 at 30, 45 at 50,
  a minute at 60, 2 minutes at 70 and 5 minutes at 85.
- New at 99, **Make yourself at home**: keep the bank open as long as you like. The stand
  never ends and the timer doesn't show.

## 1.5

### The Fractured Archive
- The two bank chests in the Fractured Archive's lobby are in the collection log, west and
  east as separate banks. Time already stood there moves to the east bank.
- Archive junk: three things that only turn up in your pockets at the Archive.
- New moments for the Archive, including one for standing there on its anniversary, 20 October.
- The banker on the east chest has things to say about the place, and calls across to the
  west chest too.
- More secrets to find down there.

### Tea
- At level 85, instead of a giant cup appearing beside you, a banker now walks over and hands
  you your tea. Now and then it's a banker from another bank you've stood at.

### Peeking in the bank
- Eight peeks instead of three, starting much sooner: open the bank for 1 second at level 5,
  rising to 30 seconds at level 85, without ending your stand.

### Skill guide and log
- Every line of the skill guide has its own icon: better boots as your reach grows, clocks as
  XP starts sooner, rugs in their real colours, and something fitting for each title.
- The bank rat pet looks like a rat, and now joins you while you stand: a rat of solid gold
  that scurries off for a look round now and then, leaving a trail of coins and jewellery.
- The moneybag pet hops around you every so often, flinging coins as it goes.
- A new pet, a gold butterfly, a little more common than the others. It flutters round you
  while you stand.
- Click a pet you own in the collection log to put it away, or bring it back out.
- The gold carpet at 99 comes with coin piles and gold bars.

### Side panel
- A "What's new" link next to the version number opens this changelog. It's marked NEW
  after an update until you've opened it.

### Fixes
- You no longer fidget while sitting on the stool or the throne.

## 1.4.1

- Progress syncing between computers is safer. If two copies of your progress end up out of
  step, for example from having RuneLite open on two computers at once, Bank Standing now
  combines them instead of keeping whichever saved last: the copy with the most XP, plus
  any collection log entries, phrases and journal entries found only on the other.
- The README now explains that your progress follows your RuneLite account when RuneLite
  syncs your settings.

## 1.4

### Active modifiers
- A small row of boxes in the corner shows what's helping your stand right now: the emote
  you just did with its countdown, and full outfits and other sets while they count. Hover
  one to see what it does.
- Sitting down and the like show how long until they're ready again, and a gold box adds up
  everything shown.
- Hidden ones only appear once you've found them. Turn it all off with "Show active
  modifiers" in the settings.

### Chat commands
- Type `!bs` (or `!bankstanding`) in chat for your level, XP and time stood.
- Add a word for more: `here`, a bank's name, `fav`, `regulars`, `banks`, `log`, `pet`,
  `secrets`, `session`, `streak` or `title`. `!bs help` lists them.
- Only you see the answer: your message is sent as typed, and your own copy of it is
  redrawn, like RuneLite's `!kc`.
- Each bank now counts your visits and when you first stood there, from this version on.

### Other
- Thanks to Hochep, now in the credits.

## 1.3.1

- Finding a secret phrase for the first time now shows the collection log popup, like
  everything else in the log.
- A phrase still counts with punctuation on the end, like a question mark.
- Phrases now count as soon as you're standing still at a bank, including the 30 seconds
  before your first drop.

## 1.3

Plenty more to find. As always, please don't spoil the secrets for other players.

### Journal
- Once you've found some secret phrases, or been "Dressed for it", a little book appears next
  to their count in the collection log. Click it to read the ones you've found, with where
  and when you found them. New finds get a gold star until you've read them.
- Phrases you found before 1.3 get written into the journal the next time you say them.

### Skill unlocks
- Peeking in the bank now comes in steps: a Glance at level 40, a Quick peek at 50 and a Peek
  at 65.
- From level 85, bankers sometimes bring you a cup of tea.
- Two new titles, at levels 45 and 90.

### Other
- Lots more secret phrases, spread across almost every bank, plus a few other new secrets.
- A new hidden entry on the collection log's Gear tab.
- Sangvesti is now listed under Other realms in the collection log.

## 1.2.1

- Tooltips in the collection log show on top of it again, instead of underneath.
- The collection log's bottom and left borders now match the game's.
- The collection log's tab labels use the smaller font so they all fit, and the list on
  the left is centred in its highlight.

## 1.2

Lots more to find this time, and most of it is secret. Please don't spoil it for other players.

### Collection log
- Secret entries: some moments, and one drop, show as "Secret" with only a hint until you
  find them.
- A new **Places** entry on the Moments tab, full of secrets.
- A new gear set: **Random event outfits**. Wear the whole outfit while standing at any bank.
- Tutorial Island is no longer listed on the Banks tab.

### Other
- More secret phrases and other hidden things to discover.
- The version number now shows at the bottom of the side panel.
- The README has screenshots and a short FAQ.

### Fixes
- The collection log and skill guide are now drawn on top of the side panel and other
  plugins' bars in resizable mode.
- The skill guide always opens on its first tab.
- The worn rug (levels 10 to 39) no longer has a gap in the middle.
- "Today" in the side panel, and everything else that counts days, now follows your own
  clock. It used to roll over at midnight UTC.
- Progress is now saved when you close RuneLite, and a world hop no longer resets your
  session stats.
- If your saved progress ever can't be read, a copy of it is kept instead of being
  overwritten.
- Right-clicking in the collection log or skill guide no longer counts as a left click, and
  a closed window can no longer block clicks.
- Banks two tiles wide, like the Bank Camel at the Tombs of Amascut, are now measured from
  the tiles they really stand on. Before, some couldn't be reached at low levels.
- Fixed a few rare crashes when turning the plugin off or clicking in the collection log.

## 1.1.1

- Quick peek now shows a stopwatch above the bank, counting down how long you can keep it
  open before your stand ends.
- Fixed the Sit emote not adding "Take a seat" to the collection log.
- The max hit splat now only counts for the collection log once your max hit is 10 or more
  (level 19). At low levels it was coming up every other drop.
- The 6 hour stand milestone can now actually be earned. The game logs you out at 6 hours,
  so it used to be impossible.

## 1.1

The collection log is much bigger. Some of what's new is hidden on purpose: please don't
spoil it for other players.

### Collection log
- New **Gear** tab: 13 sets of tools and gear (axes, pickaxes, harpoons, defenders,
  godswords, partyhats, slayer helmets and more), each collected by standing at the right
  guild or bank with it. Hover a missing one to see where.
- New **Unlocks** tab, listing everything from the skill guide.
- New **Moments** tab: holidays, cats and dogs that keep you company while you stand, and
  dozens of moments across Calendar, Streaks, Luck, Crowds, Worlds and more.
- More drops: pocket junk for early luck, a five-piece banker's outfit, seasonal drops that
  only appear on their holiday, and a second, very rare pet.
- The hitsplats you've seen are collected, using the game's own splat art.
- Counts of the secret phrases and other hidden things you've found, grouped by kind. The
  log never says which ones.
- A **Collection log** link in the skill guide, so it's easy to find.

### Other
- More secrets to discover.
- Banks inside instances, like clan halls, are now recognised.

## 1.0

First release.
