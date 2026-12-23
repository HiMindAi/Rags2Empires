# Rags to Empire

An offline medieval RPG for Android, built on top of the open-source strategy game
[Unciv](https://github.com/yairm210/Unciv) (MPL-2.0). You start as a homeless boy, grow into a king, and end as a
conquering emperor. The Atlas (strategic map) and a fully open 3D world are one integrated game.

> **Status: work in progress.** Every build is checked by headless tests and software renders, but it has **not yet
> been run on a real device or emulator**. Expect rough edges: sizes, camera heights, balance and frame rate on real
> hardware are untested.

## What is in the game

- **Open 3D world** with biomes, terrain effects, stealth, weather-style hazards, points of interest, ruins, camps and forts.
- **Kingdom building and conquest:** claim or conquer towns and villages, upgrade walls, barracks, markets, keeps and workshops,
  raise armies, garrison, besiege, run caravans and trade routes.
- **Heroes and squads:** recruit heroes, switch between them, lead squads; many classes, weapon types, gear slots,
  rarities, levelling, talents and augments.
- **Bounty boards:** wanted outlaws, slay contracts and rare **legendary beast hunts**.
- **Wildlife and hunting:** peaceful deer, stags, aurochs and alpacas you can hunt for Food and hides; hostile wolves,
  bears, spiders, rats, wasps, bulls and foxes.
- **Travelling merchants:** every 9-15 minutes a merchant pitches camp near you (gold marker) with rotating stock: rare gear, potions, supplies and a mystery sack. Or rob him, at a cost to your conscience.
- **Wider companion quests:** recruited heroes can now be given oaths to hunt beasts, fish, trade with merchants, hold several settlements at once or win arena tournaments, alongside the old slay/conquer/explore quests.
- **Ruin delves:** owned ruins offer a five-floor crawl (gatehall, webbed galleries, trapped crypt, coin vault, guardian boss) with loot paid per floor and a relic at the bottom. Fleeing keeps what you won.
- **Combat 2.0:** burn, chill, bleed (stacking), shock and sunder statuses with combos (chilled enemies shatter, burning douses chill); a poise bar that staggers enemies and heroes; 3-hit weapon combos with finishers; a dodge roll with i-frames and a perfect-dodge counter; and telegraphed heavy slams from brutes and bosses. Potions and healing cleanse your party.
- **Block, parry and tactics:** hold Block to cut frontal damage by 70% (slower movement, no attacking); a block raised just before a hit is a parry that staggers the attacker and arms a counter. Shielded guards resist frontal hits, so flank them. Archers and mages back away to keep range, and AI heroes roll out of telegraphed slams.
- **Stealth:** toggle Sneak to halve (or, standing still, nearly eliminate) how far enemies notice you, with a blind spot behind them. Foes build suspicion ("?") before they spot you ("!"), your party creeps along and holds fire, and a strike on an unaware foe is an Ambush (x2) or, from behind, an Assassination (x3.5). Taking a hit breaks your cover.
- **Deeper stealth:** eight new stealth augments (Cloak of Hush, Assassin's Mark, Cutpurse's Kiss, Nightshade Veil, Viper's Patience, Smoke Vestige, Ghost Walk, Hollow Fang) hidden close to the start; a Toss button lures unaware guards with a thrown stone; kills of unaware foes are silent while noisy fights draw nearby foes to investigate; and companions can be sworn to ambush quests.
- **Twelve skill trees (v78):** six new trees join the originals — Deadeye (crits, piercing bleed, Rain of Arrows), Steward (cheaper building, bigger stores, Fortify), Rider (saddle speed, charges, a chance to stay mounted when hit, Stampede), Light (healing, smite undead, Revive), Grave (risen minions, soul and bone, Raise Dead) and Underworld (smuggling, fences, Heist). That is 84 perks and 12 active abilities. Skill points now also come from finishing oath quests, arena wins, ruin delves and legend kills.
- **Combat 3.0 (v79):** wounded foes can break and flee, and killing a warlord or boss routs the followers around it. Foes that lose you walk to where they last saw you and search. Hitting a staggered foe is a Crushing Blow (x1.5); heavy slams and parries knock targets back; shielded soldiers parry about 30% of melee hits.
- **Weapon arts (v80):** every weapon type has a signature art on a new Art button, with a cooldown: Sword Dash Strike, Axe Cleave, Mace Ground Slam, Spear Impale, Dagger Flurry, Bow Power Shot, Staff Arcane Nova. Warcraft mastery and Mysticism focus shorten the cooldown, and your other heroes use their arts on their own.
- **Naval combat, colonies and churches (v81):** coastal cities can build a shipyard (some come with one); owning one opens the quest "A Ship of Your Own" (ironwood from bosses and beast lairs, sailcloth from bounties and arena prizes, cannon castings from ruin delves and captured forts) to lay the keel of your flagship, which you summon from any shore, upgrade in five tracks and can always re-summon if it sinks. Sail with the joystick (wind matters), fire broadsides with the attack button, ram, and board weakened ships to fight their crew on deck; prizes join your fleet. Shipyard levels unlock Sloops through Man-o-Wars and five base ships that unload into Outposts, Trading Posts, Raider Camps, Forts and Missions on far shores. Towns and villages have chapels that you attune to, and you can build churches; if your party falls you wake at the nearest one.
- **Treasure and sea polish (v82):** plundering and boarding ships can yield treasure maps; the red X shows on the Atlas and digging there pays out gold, supplies and gear (sometimes guarded by skeletons). The Atlas also marks colonies and your ships, and cannons and splashes now have their own sounds.
- **Arena ring and crowd (v84):** tournaments now happen in a proper ring: a walled sand arena with gates, banners, torches and two tiers of seating filled with a bobbing crowd that cheers when you clear a round. Fighters are kept inside the ring, you forfeit if you fall or wander off, and a Yield button lets you bow out.
- **Sea legends and balance (v83):** pirate cannons hit about 28% softer. From level 9, sailing can raise a sea legend: the Ghost Admiral (a ghostly man-o-war with extra guns and a tough captain you can board once she is wounded) or the Leviathan (a tentacled sea monster that hunts your ships, crushes everything near it and slows your flagship; it cannot be boarded). Slaying one pays thousands of gold, a skill point for every hero, a relic item and a master treasure map.
- **Colosseum and naumachia (v85):** the arena is now a ~125 m grand colosseum on its own flattened grounds beside the town, with a ring of walls, two tiers of seating and a packed crowd. Land tournaments are real squad battles: enemy squads charge from the far gate and grow with the soldiers you bring. If you own a flagship, the **Naumachia** option floods the arena: your flagship (plus up to three fleet ships) fights gladiator ships round by round, Roman-style, then the water drains and everyone is carried home. Allied ships are disabled rather than lost, and a disabled flagship ends your games.
- **Prize matches (v86):** a special naumachia where enemy ships cannot be sunk, only disabled, and you must board and capture them (real boarding fights, with a tougher crew and captain on the prize). Win the final round by capturing the gilded prize ship, a unique upgraded ship that joins your fleet for good: The Gilded Corsair, then The Imperial Galleon, then The Emperor's Dreadnought (after that, a purse of gold).
- **Ship crews (v87):** post your recruited heroes aboard the flagship and fleet ships from the new Crews screen (Port menu, or the Crews button at the helm). Berths depend on the ship (1 on a sloop up to 4 on the flagship). Class decides the role: Gunners add firepower and faster reloads, Surgeons repair the hull, Navigators add speed and turning, Marines toughen the hull, and the highest-level officer is captain. Officers fight beside you in boardings, earn XP from naval victories, are rescued (hurt) if their fleet ship goes down, and stay with the flagship when it is raised again.
- **Ship versus shore (v88):** your cannons can now shell coastal garrisons. Fire the broadside (ATK at the helm) with no enemy ship in range and the guns turn on the nearest garrison fighter within about 50 m; shells explode on land and blast groups of defenders, so you can soften a fort or camp from the sea before landing. Hostile coastal forts, camps and towns at war with you fight back with shore batteries that fire on any of your ships within about 74 m, so choose your range.
- **Fleet gunnery and conscience (v89):** fleet ships now shell shore garrisons too when sailing in formation. Heroes also have a conscience: a hero whose class clashes with your reputation (a paladin under a tyrant, a necromancer under a saint) grows restless over minutes of play, fights 10% weaker at 60% unrest and walks out at 100%, leaving their gear in your stores. Calm them with gold from the Party screen, or mend your ways; unrest fades when the clash ends.
- **Skill trees:** six trees of seven perks each (Shadow, Warcraft, Command, Wilds, Silver Tongue, Mysticism), one skill point per level, tier 2 and 3 unlocked by points spent in the tree. Perks change how you lead troops: bigger squads, cheaper hires, tougher and harder-hitting soldiers, a party that shares your stealth and speed, plus two new team stances (Ambush, Shield Wall) and six active abilities (Smoke Bomb, Battle Cry, Rally, Wild Call, Bribe, Arcane Surge). Open it from the Party screen.
- **Arena tournaments:** towns host a 3-round arena (bandits, orcs, then a champion with guards and a mage) for an entry fee; win for gold, a trophy item and honour.
- **Conscience (morality):** a -100 to +100 reputation (Tyrant ... Pragmatic ... Paragon) shaped by your deeds. Honourable acts (rescuing caravans, defending towns, alms, sparing the conquered, lowering taxes) raise it; cruel ones (unprovoked war, sacking towns, betraying allies, harsh taxes, starving your troops) lower it. Perks differ by side: the good get cheaper troops, prices and alliances and a damage bonus; the feared get bigger plunder and tribute, enemy dread, faster vassals. Taxes and conduct of war are policies. Settlements have a contentment meter (riots when low, volunteers when high). Realms remember how you conquer: mercy makes their other towns cheaper to claim and warmer to you, sacking makes them cheaper but bitter and fearful. Twenty-eight moral dilemma events (data-driven, in `Dilemmas.java`) whose choices change the world for real: timed plagues, blessings, famines, harvests and unrest; permanent orphanages, thieves' guilds, informants, healers and corrupt stewards; wars, alliances and realm relations; soldiers who join you or raiders who attack; and follow-up events that come back to reward or punish earlier choices (a spared bandit chief returns, a hostage's family seeks revenge, a sheltered heir repays you), class leanings (some heroes refuse the wrong reputation), realms that warm or cool to you, and a Conscience screen with a deed log. Saved with the game.
- **Fishing:** stand at a shoreline and the Gather button becomes Fish; catches give food, with a chance of gold or a potion.
- **Atlas site filter:** show all sites, only yours, attack targets, or towns.
- **Terrain footsteps:** soft, hard and wet step sounds depending on the ground.
- **Signature talents:** every hero has an 8th, class-specific talent (20 classes, 5 ranks each).
- **Foraging camps:** an army can pitch a temporary camp; its soldiers go out and hunt real animals to refill its food; each region's game
  stock runs down and slowly regrows.
- **Legendary trophies:** six legendary beasts drop rare trophies used to raise one **special building** per settlement
  (Frostfang Lodge, Thunderhorn Hall, Silkweaver Loom, Royal Apiary, Dawn Shrine, Emberforge) and to forge
  **legendary gear** with unique effects.
- **Animated characters:** KayKit heroes and skeletons, Quaternius animals and monsters, Kenney characters, an animated
  dragon; death animations and corpses; weapons held in the hand.
- **Loot pops:** coins, gear, crystals, meat and trophies burst from kills and fly to your hero; bosses wear real crowns; foes flinch when hit.
- Fully **offline**.

## Repository layout

| Path | What it is |
|---|---|
| `game/src/com/ragsempire/` | The game: `World`, `Game` (rules, no GL), `Renderer`, `HudView`, `RagsActivity`, `Sfx`, `Terrain`, `Item`, `Defs`, `Aug`, model and animation decoders. `ModelData`, `AnimData` and `SfxData` are **generated** (see `tools/`). |
| `game/test/` | Headless tests (Game logic, GL call fuzzing against a shim, UI fuzzing, soak/sim tests). |
| `game/shim`, `game/testlib` | Android API shim and test libraries so the game runs on a plain JVM. |
| `tools/` | Asset pipeline: GLB/GLTF/Collada to the compact model and animation blobs embedded in the Java sources. |
| `build/` | APK pipeline (`build2.py`) and Unciv rule edits (`hodge.py`, `uncivdata/`). |
| `releases/` | The latest built, debug-signed APK. |

## Building

The pipeline is script-driven and currently uses absolute paths (`/home/claude/...`) near the top of each script;
edit them for your machine. It needs: JDK 8+, the Android SDK (`build-tools 34`, `android-34`), Python 3 with `hjson`,
a stock `unciv.apk`, and the HackBox tool (from the MyTools repo) used to decode and rebuild the Unciv APK.

1. (Optional) regenerate model data: `python3 tools/build_models.py` and `python3 tools/build_anim.py`
   (needs the CC0 source packs listed in Credits).
2. `python3 build/build2.py` compiles the game, edits the Unciv data, adds a dex, aligns and signs
   (`/home/claude/apks/rags-to-empire.apk`). A debug keystore is generated if missing.
3. Compile and run tests on a JVM:
   `javac --release 8 -cp android.jar -d out game/src/com/ragsempire/*.java`, then run classes from `game/test`.

## Credits and licences

- **Unciv**: MPL-2.0, https://github.com/yairm210/Unciv. This project modifies its rules data and adds code; the Unciv parts remain MPL-2.0.
- **Kenney** asset packs (CC0): https://kenney.nl
- **KayKit** packs by Kay Lousberg (CC0): Adventurers, Skeletons, Medieval Hexagon, Dungeon Remastered.
- **Quaternius** packs (CC0): animals, easy enemies, medieval village, modular medieval buildings, medieval weapons.
- **Cethiel's dragon** (CC0, OpenGameArt).
- Sound effects from a CC0 SFX kit.

Only CC0 or similarly permissive assets are used. No CC-BY-SA assets are included.

## Known limits

- The renderer uses vertex colours only (no texture mapping); models are stylised low-poly.
- Rigid-part skinning leaves small gaps at joints on some animals.
- Some effects, mesas and the warlord crown are still procedural shapes.
- Camp hunting is simple: soldiers chase and kill nearby game, and the camp also earns a steady background food income.
- The APK is large (30+ MB); it carries the whole Unciv base.
- **Settlement infiltration (v90):** sneak up to a garrisoned camp or fort and, unseen, poison the wells, loot the strongbox or slay the commander. Each works once per site, the Distract skill shortens the work, and being spotted alerts the garrison.
- **Harbour defenders (v91):** a hostile port or fort that shells your ships also launches guard ships. Sink them all for a bounty, XP and a weakened garrison; each port sorties again only after a cooldown.
- **Naval blockade (v92):** park your flagship within 70 m of a hostile port whose guard ships are sunk. Every 40 s the blockade bites (up to 3 times per port): the garrison weakens and merchants pay for passage.
- **Banners in the arena (v93):** in land tournaments your other nearby squads and heroes take the sand beside you, hold position while the games last, and return to their posts afterwards. Bigger forces draw bigger waves.
- **Runes & Tech (v94):** Heroes carry 10 Rune slots (Magic) and 10 Tech slots (Science). Any recipe whose ingredients are all equipped becomes an ability, powered by the ingredients' levels (core counts double). Magic spends mana with cast times and backlash; Tech builds heat and can misfire. Craft and upgrade at a Sanctum or Forge in your settlements; study to raise Arcana or Engineering. 11 rune recipes and 8 tech recipes so far; Party screen > Runes & Tech.
- **Runes & Tech expansion (v95):** now 30 runes and 24 tech parts making 152 recipes (about 90 Magic and 60 Science) across fire, frost, storm, earth, life, shadow, spirit, void, light, wind, water, blood, time, iron, wild and death, plus powder, clockwork, optics, hydraulics, galvanics and alchemy. New effects: fields, mines, meteors, black holes, beams, volleys, blinks, summons, revives, buffs, smoke, weapon imbues. Pin up to 12 abilities to your quick-cast bar.
- **Special forces and facility perks (v96):** barracks train ten special troop types (Battle-Mage, Mender, Rune Knight, Storm-Caller, Arch-Mage, Grenadier, Sapper, Alchemist, Clockwork Knight, Siege Engineer) that cast real recipes, scaled by the settlement's Sanctum or Forge level. Sanctums and Forges also add income, mage and gunner defenders in sieges, tougher garrisons, faster mana regen (Sanctum) and faster heat cooling (Forge) near the settlement.
- **Discovery and class affinity (v97):** only the basic runes and tech parts are known at the start. Find the rest from boss tomes (stronger heroes find rarer ones) or by experimenting at a Sanctum or Forge (a better facility reaches rarer tiers; repeated failures guarantee a find). Every class now has a Magic and Science affinity that raises starting skill, skill cap, practice speed and ability power.
- **Tomes in the world (v98):** travelling merchants sometimes sell a Tome that teaches a rune or tech part (tier scaled to your level), and delve floors can turn tomes up as well as bosses.
- **Spell visuals (v99):** Runes and Tech now have their own effects: travelling bolts, beams, falling meteors and rain, lightning arcs between chained foes, rising embers and healing motes, warding domes and black-hole whirlpools, instead of one generic ring.
- **Spells vs ships (v100):** Rune and Tech abilities now work at sea and in the naumachia. Bolts, drains, executes, barrages, chains, lines, blasts and meteors strike enemy ships (area spells hit every ship in the blast, chains arc between nearby ships); fleet and arena-prize ships are never targeted and the arena's disable-not-sink rules still apply.
- **Sea-going spellcasters (v101):** heroes posted aboard a ship lend it their gear: equipped Techs add gun damage and faster reloads, equipped Runes add speed, hull strength and slow repair, on top of the class-role bonuses (all capped). Shown in the crew summary.
- **Standing in the realms (v102):** the Conscience screen now lists each realm's view of you: how often you were Merciful or Feared there, the claim-cost discount that earns, and the loyalty bloodless towns start with.
- **Enemy sorcery (v103):** dark mages (and Wraith bosses) now cast too: they mark a glowing ground ring on or just ahead of you, and the blast lands about 1.5 s later, so you can step out of it. Bosses mark three at once. No friendly fire; killing the caster cancels its marks.
- **Tavern games (v104):** town hubs get a Tavern Games screen: Twenty-One Dice (press your luck, house stands on 18, optional cheating that can start a brawl and costs honour) and best-of-three Arm-Wrestling with a Power/Patience/Feint stance triangle. Each town's house purse is limited and refills over about 10 minutes, so it can't be farmed.
- **Weather (v105):** a roaming weather system (clear, overcast, rain, thunderstorm, fog; 2–6 min each, saved). Rain halves burning and douses it faster but boosts shock and chill; thunderstorms mark glowing strike rings on whoever stands near you (friend or foe; step out of them) and slow ships; fog shortens how far enemies spot you. Grey sky, thicker distance fog, rain streaks and a HUD label; delves are sheltered.
- **Weather audio and snow (v106):** procedural rain and wind ambience that fades with the weather, plus a thunder crack and distant rumbles in storms. Over snow and ice, rain becomes snow and storms become blizzards: snowflakes, no lightning, no dousing of fire (only a little), stronger chill, and heavily reduced enemy sight in a blizzard.
- **Great Towers (v107):** two capstone buildings, built from the hub of an owned settlement ("Great Towers"). The **HARP Tower** (needs a hero with Engineering 20, a level-5 Forge, 20,000 gold) lets you set the weather of its whole region for five minutes at a time (clear, overcast, rain, storm, fog); storms you raise strike only your enemies. The **Terraform Tower** (needs a hero with Arcana 20, a level-5 Sanctum, 25,000 gold) remakes every dry acre of its region into any of twelve biomes (settlement yields, scenery, terrain effects and hazards follow), or restores it. Saved with the game.
- **People, quests and companions (v108):** 16 unique named NPCs placed in towns and villages (hub > People of ...), 47 quests in chains plus 8 companion quests, a Quest Journal (Party screen) and an on-screen tracker. Quests can be done by anyone you are playing, by the player only, by one named companion only, or by a class. Objectives: slay foes or great beasts, conquer, hunt, fish, cast spells, craft, infiltrate, win arena rounds, sink ships, delve, hold settlements, cross terrains, fetch materials or gold, reach a place. Eight unique recruitable heroes (Pip, Ser Aldric, Vesna, Sister Maren, Ketil, Dagny, Nadir, Old Hob) join when their chain ends, each with a named weapon, signature Runes/Tech and a passive, and a personal quest only they can finish.
- **Living towns (v109):** NPCs now stand in the 3D world with nameplates and ! / ? quest markers (also on the minimap), the Atlas shows quest-givers and quest destinations, and a second wave adds 17 NPCs (7 wandering pedlars, pilgrims and heralds who move between settlements every two days), 6 new recruitable heroes (Wren, Lucan, Cael, Elowen, Corin, Zephyra) and 51 more quests.
- **Choices and consequences (v110):** 17 quests now end with a decision (spare or execute, give freely or charge, share or sell) that changes honour, gold or XP and feeds the morality system.
- **Townsfolk and Civilian Homes (v111):** 40 trades (baker to rune-wright) each with a six-quest chain (240 templates, instanced per resident and scaled to the settlement's level). Every prebuilt town and village has residents, and a new Civilian Homes building lets your own settlements attract more: each trade only moves in once its buildings stand (homes, market, keep, workshop, forge, sanctum, barracks, walls). Residents appear as 3D figures, on the minimap and on the Atlas.
- **Population, gossip and unique figures (v112):** a Townsfolk screen for each settlement you own (who lives there, what each trade requires, and which trades are still missing and what they need), residents whose gossip reflects the town's mood (hunger, unrest, weather, your reputation), and 8 one-of-a-kind residents (Archmage, Grand Marshal, Admiral and others) who only come to a fully developed settlement, one per world, with tougher quest chains.
- **Story NPCs (v113):** 12 new characters (Widow Marta, Silas the Coiner, Ottilie, Abbess Agnes, Thorn the Poacher, Ilsa Frostbrook, Gunnar Two-Axes, Perrin the Messenger, Old Wulfric, Tobias the Puppeteer and two recruitable heroes, Kaspar the Last Heir and Sabine the Runaway Bride), each with a story whose big decision locks one of two different endings. The 8 unique residents now have hand-written six-part stories instead of templates.
- **Legacy of your choices (v114):** every story decision now leaves a permanent mark: 24 effects such as faster ships (Anders' Light), cheaper trade, harder-to-spot stealth, party regeneration, income and loyalty trade-offs, undead resistance, bonus coin per kill or conquest, and cheaper troops. They stack, are saved, and are listed in the Quest Journal.
- **A changed world (v115):** story choices now leave visible marks: nine 3D landmarks near the people involved (Anders' Light lighthouse with a sweeping beam, a memorial cairn, a banner grave, an abbey shrine or dark sentinel, the steward's banner, a feast table, a healers' tent, a champion's trophy), Ilsa's region freezes under a permanent blizzard or thaws and clears depending on your choice, and townsfolk bring up what you did.
