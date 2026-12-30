package com.ragsempire;
import java.util.*;
import org.json.*;

/** Unique named people, their quest chains and the companions who join when a chain is finished.
 *  Quests can be restricted to the player alone, to a particular companion, or to a class; everything else counts whoever you are playing. */
public final class Folk {
    final Game g;
    public final Townsfolk town; public final Legacy legacy; public Folk(Game g){ this.g=g; town=new Townsfolk(g,this); legacy=new Legacy(g,this); }
    public Q qby(String id){ Q q=QBY.get(id); return q!=null?q:town.lazyQ(id); }
    public Npc npcById(String id){ if(id.startsWith("@")) id=id.substring(1); Npc n=NBY.get(id); return n!=null?n:town.byId(id); }
    public World.Poi homeOf(Npc n){ return n.res?town.homeOf(n):home(n); }
    final HashMap<String,ArrayList<Q>> fq=new HashMap<>();
    public ArrayList<Q> questsOf(Npc n){ if(n.res) return town.questsOf(n); ArrayList<Q> l=fq.get(n.id); if(l==null){ l=new ArrayList<>(); for(Q q:QUESTS) if(q.npc.equals(n.id)) l.add(q); fq.put(n.id,l); } return l; }
    public String[] choiceOf(String qid){ String[] c=CHOICE.get(qid); return c!=null?c:Townsfolk.genericChoice(qid); }

    // ---------- data ----------
    public static final class Npc { public String id,name,title,greet; public int[] types; public int rmin,rmax; public String hero; public boolean wander,res; public String arch,poi; }
    public static final class Obj { public int type,arg,n; }
    public static final class Q { public String id,npc,title,offer,done,reward,whoArg=""; public int minLv,who; public String prev; public Obj[] objs; }
    public static final class Hero { public String id,name,title,blurb; public int cls,passive; public String weapon,personal; public int[][] runes,techs; }
    public static final int WHO_ANY=0,WHO_PLAYER=1,WHO_HERO=2,WHO_CLASS=3;
    public static final int K=0,KA=1,KB=2,V=3,C=4,M=5,GD=6,H=7,F=8,S=9,A=10,N=11,D=12,O=13,T=14,I=15,W=16;
    public static final int P_REGEN=1,P_VAMP=2,P_THORN=3,P_GOLD=4,P_XP=5,P_CRIT=6,P_WARD=7,P_MANA=8;
    public static final String[] PASSIVE={"","Stitching wounds: regenerates health constantly","Bloodthirst: heals from the damage dealt","Thorned hide: reflects part of the damage taken","Sticky fingers: every kill earns extra coin","Quick study: every kill earns extra experience","Deadly aim: deals much more damage","Iron discipline: takes much less damage","Deep wells: Rune mana returns faster"};
    static final String[] NPC_DATA={
        "rurik|Captain Rurik|Weary Garrison Captain|2|6|T|Redhold is three days march. Three days I would rather spend asleep.",
        "thessaly|Elder Thessaly|Speaker of a Divided Town|2|6|T|Half the town wants the old banner, half the new. I want a quiet life.",
        "nan|Nan Ashgrove|Beekeeper|0|4|V|Bees do not like loud people. You are loud, aren't you?",
        "dunmar|Old Dunmar|Ferryman|1|5|V|River's up again. The ford drowned two oxen last spring.",
        "marn|Reedwife Marn|Keeper of the Sour Marsh|1|5|V|The marsh gives, the marsh takes. Mostly it takes.",
        "hakon|Hakon Cinderward|Warden of the Ashen Ridge|2|6|V|The ridge is angry today. Mind where you put your feet.",
        "ilvane|Sister Ilvane|Keeper of the Frost Shrine|2|6|V|Cold keeps the dead honest. Come in, but shut the door.",
        "veyra|Chancellor Veyra|Exiled Chancellor|3|7|T|I served a monster for ten years. I would like to be the one who ends it.",
        "grettir|Old Grettir|Barrow-Warden|2|6|V|The barrow is not quiet. It never was. It is just louder lately.",
        "tamsin|Tamsin Quickwater|Millwright|0|4|V|Water wants to go somewhere. All I ask is that it works on the way.",
        // id|name|title|ring min|ring max|types (T=town V=village)|greeting
        "pip|Pip|Prince of the Gutter|0|1|TV|Oi! Spare a thought for a prince of the gutter?",
        "brenna|Mother Brenna|Innkeeper|0|2|TV|Sit, sit. You look like you could use a bowl of something hot.",
        "aldric|Ser Aldric Thorne|Disgraced Knight|1|3|T|I was a knight once. Now I drink from a borrowed cup.",
        "vesna|Vesna Hollowmere|Hedge-Witch|1|4|V|The runes told me you'd come. They are rarely wrong, and never polite.",
        "oswin|Oswin Cogwright|Tinker-Master|1|4|T|Mind the springs! Everything in here is wound tight and eager to hurt someone.",
        "ketil|Ketil Longtongue|Skald|1|4|T|A song for the road? Or a coin for a better one?",
        "dagny|Dagny Ironhand|Shield-Maiden|2|5|TV|Strength settles every argument eventually. I prefer to settle them early.",
        "salla|Harbourmaster Salla|Keeper of the Tides|1|5|T|The sea gives and takes. Mostly she takes.",
        "gravedigger|Old Moss|Gravedigger|1|4|V|Shh. Some of my customers have not yet agreed to stay put.",
        "isolde|Lady Isolde of the March|Border Steward|2|5|T|Politics is war with better manners. Sit. Be careful what you agree to.",
        "nettle|Old Nettle|Beekeeper|0|3|V|Slow hands, slow steps, slow breath. The bees teach patience.",
        "tam|Tam the Drummer Boy|Boy with a Drum|0|2|V|I lost my brother in the woods. Please, will you help?",
        "theo|Theo Starwright|Astronomer|2|5|T|The sky is a ledger, and someone is moving the figures.",
        "maren|Sister Maren Vael|Wandering Cleric|1|4|T|Peace be on you. Peace is also what I will beat out of anything that disagrees.",
        "nadir|Nadir the Pale|Contract-Taker|2|5|V|You did not see me. We have not spoken. Now, listen.",
        "hob|Old Hob|Warden of the Wood|2|5|V|Tread softly, and leave the saplings be.",
        "mirel|Mirel Quickhand|Travelling Pedlar|0|6|TV|Ribbons, remedies, rumours! All priced to move, and so am I.|W",
        "bram|Bram Ashfield|Farmer|0|3|V|The crows have grown bold this year. So have the wolves.",
        "corvin|Corvin Blackwell|Master Smith|1|4|T|Good steel does not care who holds it. I do.",
        "ysolde|Ysolde Marsh|Herbalist|0|4|V|Mind the foxglove. It cures, and it kills, and it does both politely.",
        "gorm|Gorm One-Eye|Retired Pirate|1|5|T|Aye, I had two eyes once. The sea took one for the pleasure of it.",
        "fenn|Brother Fenn|Wandering Pilgrim|0|6|TV|Walking is prayer, friend. My knees have been praying for forty years.|W",
        "oda|Oda the Cartographer|Mapmaker|2|6|T|Every blank corner of the map is a coin I am owed.|W",
        "varric|Varric Stonehand|Prospector|1|5|V|Rock tells the truth if you listen. People, less so.",
        "lenka|Lenka the Drover|Cattle Drover|0|5|V|Hup! Hup! Oh, pay no mind. The herd never does.|W",
        "quill|Quill the Herald|Royal Herald|2|6|T|Hear ye! Hear ye! And pay attention, because I charge by the repeat.|W",
        "mord|Mordecai Gray|Bounty Clerk|1|5|T|Names, prices and what is left of them. That is my whole trade.",
        "wren|Wren Fletcher|Outlaw Archer|0|4|V|Did you follow me? No. Good. Do not start now.",
        "lucan|Lucan Dreadmoor|Grave-Scholar|2|6|V|The dead are not silent. They simply lack an audience.",
        "cael|Brother Cael|Mountain Monk|1|5|V|Be still. The mountain does not hurry, and it has never been late.",
        "elowen|Elowen Brightwater|Druid of the Spring|1|5|V|The river told me your name before the wind carried you here.",
        "corin|Corin Vale|Duelling Master|2|6|T|Steel is a conversation. Most people only know how to shout.",
        "zephyra|Zephyra Quill|Storm-Sorceress|3|7|T|Lightning is simply the sky making up its mind.",
        "marta|Widow Marta Quill|Lighthouse-Keeper's Widow|1|5|TV|The lamp has been dark since the night he did not come home.",
        "silas|Silas Penny|Fugitive Coiner|1|5|T|Quiet. If anyone asks, I make spoons.",
        "ottilie|Ottilie Gray|Plague Nurse|0|4|V|Wash your hands. Then wash them again. Then we can talk.",
        "kaspar|Kaspar of the Fallen House|Last Heir of a Melted Crown|2|6|T|I carry a name that nobody alive is allowed to say aloud.",
        "agnes|Abbess Agnes|Troubled Abbess|1|5|V|The bells ring at midnight. We have no bell-ringer. We have not had one for forty years.",
        "thorn|Thorn Reedwhistle|Reluctant Poacher|0|4|V|I do not poach. I... borrow, from the forest. Without asking.",
        "ilsa|Ilsa Frostbrook|Daughter of the Ice-Witch|2|6|V|It has been winter in my house for nine years. I would like it to stop.",
        "gunnar|Gunnar Two-Axes|Rival of the Arena|1|5|T|Face me in the sand, friend, and we will see who is the legend.",
        "perrin|Perrin Dovecote|Royal Messenger|2|6|TV|I have one letter left to deliver, and a very good reason to keep it.",
        "wulfric|Old Wulfric|Last of the Border Guard|2|6|V|Sit. The war ended forty years ago. Nobody told my knees.",
        "sabine|Sabine Lacewing|Runaway Bride|1|5|TV|If a tall man in a green coat asks, you never met me. I will make it worth it.",
        "tobias|Tobias Thimble|Travelling Puppeteer|0|6|TV|Gather round! Gather round! A show in three acts, and a dragon with real teeth!|W"
    };
    static final String[] HERO_DATA={
        // id|name|title|cls|passive|weapon|blurb|personal quest id
        "pip|Pip|Prince of Rags|0|4|Pip's Lucky Knife|A street urchin who knows every alley and every purse. Every kill earns him extra coin.|p_pip",
        "aldric|Ser Aldric Thorne|The Penitent Knight|13|7|Oathbreaker's Penance|A fallen knight seeking one last honourable fight. Takes much less damage.|p_aldric",
        "vesna|Vesna Hollowmere|Hedge-Witch|10|8|Thirteenth Rune Staff|A witch whose old magic runs deep. Rune mana returns faster.|p_vesna",
        "maren|Sister Maren Vael|Wandering Cleric|8|1|Mace of Quiet Mercy|A cleric who walks the roads tending the dying. Constantly regenerates health.|p_maren",
        "ketil|Ketil Longtongue|The Skald|12|5|Saga-Singer's Lyre|A bard who turns every battle into a verse. Every kill earns extra experience.|p_ketil",
        "dagny|Dagny Ironhand|Shield-Maiden|7|2|Ironhand's Cleaver|A fearless northern berserker. Heals from the damage she deals.|p_dagny",
        "nadir|Nadir the Pale|Contract-Taker|18|6|Pale Contract|A quiet professional with a long list of names. Deals much more damage.|p_nadir",
        "hob|Old Hob|Warden of the Wood|17|3|Hob's Thornstaff|A gruff forest warden. His hide reflects part of the damage he takes.|p_hob",
        "wren|Wren Fletcher|The Outlaw Archer|2|5|Greenwood Longbow|A hunted archer with a hundred arrows and no home. Gains extra experience from every kill.|p_wren",
        "lucan|Lucan Dreadmoor|Grave-Scholar|6|2|Ossuary Staff|A scholar who spoke to the dead and got answers. Heals from the damage he deals.|p_lucan",
        "cael|Brother Cael|Mountain Monk|11|7|Staff of Still Water|A monk who learned stillness on a cold peak. Takes much less damage.|p_cael",
        "elowen|Elowen Brightwater|Druid of the Spring|14|1|Heartwood Crook|A druid whose wounds close like water. Constantly regenerates health.|p_elowen",
        "corin|Corin Vale|Duelling Master|15|6|Vale's Needle|A duellist who has never lost a fair fight. Deals much more damage.|p_corin",
        "zephyra|Zephyra Quill|Storm-Sorceress|16|8|Stormcaller's Rod|A sorceress with the weather in her sleeves. Rune mana returns faster.|p_zephyra",
        "kaspar|Kaspar of the Fallen House|Last Heir|5|3|Crownless Blade|A paladin-prince with no kingdom and a heavy name. His hide reflects part of the damage he takes.|p_kaspar",
        "sabine|Sabine Lacewing|Runaway Bride|4|6|Wedding-Day Stiletto|A rogue in a ruined wedding dress who stabs first. Deals much more damage.|p_sabine"
    };
    // qid|labelA|effA|textA|labelB|effB|textB (effects: D honour/shame, G gold, X xp, P potions)
    static final String[] CHOICE_DATA={
        "rurik2|Raze the stronghold|D-1,Z0|Fire and sappers. When the dust clears, Redhold is a scar in the hill, and the road is safe.|Take the spoils and move on|G400,D-1|You load the carts. The stronghold, minus its gold, goes on being a stronghold.",
        "thessaly2|Pledge the town to the realm that loves you best|D1,R0|The old banner comes down in the square. The town swears to your friends, and the divided half grumbles and obeys.|Give the town to your worst enemy|D-1,R1|The hardest bargain in the land: your enemy is offered a peace, and the town is the price.",
        "nan2|Burn the hive-nest for good|D-1,Z0|The smoke rolls over the hills. The wasp-nest, and everything that sheltered in it, is gone.|Tend the hives for honey|D2,M5|Nan laughs as the buzzing settles. The hives yield, and the hills smell of clover.",
        "dunmar2|Raise a free bridge|D3,M6|The bridge opens at dawn. The village sends its children to run across it, just to see.|Charge a toll|D-2,M7|A toll-house goes up at the bridge. The coin flows, and so do the complaints.",
        "marn2|Drain the marsh for farmland|D-1,B0|The dikes hold. Where the reeds stood, grass takes root and the plough follows.|Leave it sacred and bless the spring|D3,M1|Marn sings over the water. The marsh stays, and the spring runs clean and bright.",
        "hakon2|Quench the ridge-fires for good|D1,B4|The great vents are sealed. The ridge cools to bare rock, and quiet.|Let the fires roar|D-1,B9|Hakon opens the vents. The ridge burns, and lava wells where the grass once grew.",
        "ilvane2|Thaw the shrine and the valley|D2,B0|The ice breaks with a sound like a bell. Green comes back to the valley.|Deepen the winter|D-1,B3|Ilvane lays her palms on the frost. Snow falls and does not stop.",
        "veyra2|Crown the heir (a kind rule)|D3,L0|The old tyrant's heir is crowned. The realm exhales.|Burn it down|D-4,L1|The palace burns. A harder hand seizes the throne, and remembers who lit the fire.",
        "grettir2|Lay the dead to rest with rites|D3,M3|The barrow falls silent. The ground there is hallowed, and the living sleep easier.|Seal the barrow with iron|D-1,M4|Grettir bolts iron bands across the door. Nothing will leave, and nothing will enter.",
        "tamsin2|Build the mill for the village|D2,M2|The wheel turns, and for the first time the village counts grain by the sack.|Sell the water rights|G200,D-2|The rights are sold. The mill never gets built, but your purse sings.",
        "pip2|Let them keep it free|D4|Pip hugs you and the gutter kids sleep warm all winter.|Charge a modest rent|G150,D-2|The rent is paid in grumbles and coppers. The kids remember who asked.",
        "bren3|Refuse payment|D3|'Nonsense, you are family now.' She will not take a coin.|Take the full fee|G120|You pocket the fee. Fair is fair.",
        "ald1|Spare the last bandit|D4|The bandit flees weeping. Aldric nods slowly. 'Mercy is also an edge.'|Leave none alive|X2,D-2|Aldric says nothing. The road is quiet, and so are the ditches.",
        "mir2|Share the recovered goods with the poor|D4,G-60|The village eats well because of you.|Sell the recovered goods|G180|The goods sell fast. Mirel takes her cut cheerfully.",
        "bra3|Ask no reward|D3|Bram insists on pressing a loaf into your hands.|Ask for the field's first harvest|P2,G90|Bram grumbles, but a deal is a deal.",
        "cor2|Give him the best axes|G-80,X2|Corvin forges for a day and gifts you an edge you cannot name.|Keep the best axe for yourself|G110|You keep the finest axe and sell the rest.",
        "yso2|Purify the spring for everyone|D3|The village drinks clean water, and does not ask who did it.|Sell the cleansed water as tonic|G160,D-2|It sells. Whether it cures anything is another matter.",
        "gor2|Keep the map to yourself|G200|Gorm's map leads to a modest chest. All yours.|Share the treasure with the crew|D4,G60|The old crew cheer, and Gorm weeps into his rum.",
        "fen2|Give it all to the poor|D5,G-50|Fenn blesses you three times and does not stop smiling.|Give half and keep half|D1|It is generous enough. Mostly.",
        "mor1|Turn the chieftain's body in to the law|D3,G40|The sheriff nods. Justice is served, and quietly.|Collect the private bounty|G200,D-1|The private purse is fatter. Mordecai looks away.",
        "len3|Free the stolen herds|D4|The herds return home bellowing. Lenka wipes her eyes.|Keep a few for yourself|P3,G100,D-2|A few stray cattle find their way to your cart.",
        "var2|Share the trolls' hoard|G-100,D3|Varric leaves most of it for the miners.|Claim the hoard|G220,D-2|A tidy fortune, and a few miners go hungry.",
        "qui2|Allow a public holiday|D4,G-100|The heralds cry your name, and the town makes merry at your expense.|Allow a tax instead|G250,D-3|The coffers swell. The crowd is quieter than usual.",
        "wre2|Pay the fine from your own purse|D3,G-100|Wren stares at you. 'No one has ever done that for me.'|Let her keep her money|X2|She grins and pockets her coin. 'Good. Let us ride.'",
        "luc2|Ask the dead to rest|D3|The wraiths fade, whispering your name.|Bind the wraiths' knowledge|X3,D-3|Lucan binds their secrets. The air around you is a little colder.",
        "cae2|Meditate over the fallen|D3|You say a quiet word over the beasts. Cael bows.|Sell the trophies|G180|The pelts and fangs fetch a good price.",
        "oda3|Share the map with everyone|D3|Copies sell cheap. Travellers sing your name.|Sell the map to the highest bidder|G300,D-1|A rich merchant buys it. The poor go without.",
        "mor2|Burn the ledger after reading|D2|You burn it. Some names will sleep easy tonight.|Keep it for leverage|G140,D-2|The ledger will serve you again. Names are currency.",
        "mta3|Tell her he died a hero|D3,Fmarta_kind|She weeps and smiles together. 'That is how I will remember him.'|Tell her the truth|X3,Fmarta_truth|She is silent a long time. 'Then I will know him better than I did.'",
        "sil3|Help him flee the realm|G-100,D2,Fsilas_free|Silas presses a bag of coins into your hand. 'Not enough. Never enough.'|Turn him in for the reward|G250,D-3,Fsilas_turned|The bailiffs take him quietly. He does not look back.",
        "ott3|Share the cure freely|G-120,D5,Fott_free|Ottilie spreads the cure through the valley without a word about money.|Sell the cure dear|G300,D-4,Fott_sold|The coin is heavy. So is the silence in the street.",
        "kas3|Crown Kaspar as your steward|D4,Fkaspar_steward|Kaspar kneels on the stronghold's steps. 'A crown to serve, not to wear.'|Keep the stronghold's crown for yourself|G300,D-3,Fkaspar_taken|You take the crown. Kaspar turns away, without a word.",
        "agn3|Lay the ghost to rest|D4,Fagnes_rest|The abbot's ghost whispers a thank you and fades into the dawn.|Bind the ghost to the abbey|X3,G150,D-2,Fagnes_bound|The ghost stands at the gate, silent and obedient. Agnes does not meet your eyes.",
        "tho3|Give the meat to the poor|D2,Ftho_poor|The parish eats well. No one asks whose stag it was.|Give the antlers to the lord|G220,D-2,Ftho_lord|The lord pays well, and forgets he ever had a poacher.",
        "ils3|Break the curse|D4,Filsa_break|The ice shatters. Ilsa's magic is gone, and she is free.|Bind the winter to serve|X4,Filsa_bind|The winter kneels. Ilsa wears a crown of frost she did not ask for.",
        "gun3|Throw the last round|D3,G-100,Fgun_spare|Gunnar wears the belt. He knows what you did. He says nothing.|Win it fair|X3,G150,Fgun_win|The belt is yours. Gunnar's grin does not reach his eyes.",
        "per3|Deliver the letter sealed|D3,Fperrin_seal|Perrin breathes out slowly. 'Thank you. Some secrets keep a world together.'|Read it and sell the secret|G320,D-3,Fperrin_read|The secret sells at a very good price. Perrin does not ask what you did.",
        "wul3|Give him a hero's burial|G-150,D4,Fwulfric_burial|The banner is laid with the fallen. Wulfric salutes it, and you.|Sell the banner to a collector|G260,D-3,Fwulfric_sold|A rich man hangs it over his hearth. Wulfric never speaks of it again.",
        "sab3|Burn the contract|D3,Fsabine_burn|The contract burns green and curls to ash. Sabine laughs until she cries.|Keep it as leverage|G200,D-2,Fsabine_keep|She folds it into her bodice. 'A knife in a drawer is still a knife.'",
        "tob3|Perform for the poor|D3,Ftobias_free|The poor quarter has never had a better night.|Perform for the king's purse|G250,D-1,Ftobias_paid|The purse is heavy. The poor quarter hears about it."
    };
    public static final HashMap<String,String[]> CHOICE=new HashMap<>(); static{ for(String c:CHOICE_DATA){ String[] f=c.split("\\|"); CHOICE.put(f[0],f); } }
    static final String[] QUEST_DATA_MARK={};
    static final String[] QUEST_DATA={
        "rurik1|rurik|Redhold's Outriders|4||any|K:BANDIT:12|g4 x4|'The raiders of Redhold range far. Twelve of them dead, and the garrison will march with you.'|'That thins them. Now, Redhold itself.'",
        "rurik2|rurik|The Siege of Redhold|6|rurik1|any|KB:1|g7 x7 i2 r9|'Their captain holds the fort. Break him, and Redhold's fate is in your hands.'|The captain falls. Rurik looks at the burning gate. 'Raze it, or take the spoils. Your word.'",
        "thessaly1|thessaly|A Heavy Purse|4||any|G:300|g4 x4|'To settle a town's loyalty takes coin for the factions, three hundred in a sealed purse. Then I will ask a favour.'|She hides the purse in her sleeve. 'It will help. Now, the real trouble.'",
        "thessaly2|thessaly|The Garrison Question|6|thessaly1|any|K:GUARD_UNIT:8|g6 x6 i2|'The old garrison will not leave. Eight of them dead or driven off and the town may choose its banner.'|The last guard flees. Thessaly breathes out. 'Whose banner flies tomorrow is your choice.'",
        "nan1|nan|The Wasp Queen|2||any|K:WASP:10|g2 x2|'A wasp queen has taken the old orchard. Ten of her brood dead and I will tell you what to do with the nest.'|'That is the worst of it. The nest itself remains.'",
        "nan2|nan|The Nest|4|nan1|any|M:0:20|g3 x3|'Twenty portions of food to smoke it quiet. Then burn it for good, or tend it for honey.'|The smoke settles. Nan wipes her hands. 'Well? Fire or honey?'",
        "dunmar1|dunmar|Timber for the Piers|3||any|M:1:80|g3 x3|'Eighty timber for the piers. A bridge, if you have the gold after.'|'The piers are driven. The rest is up to you.'",
        "dunmar2|dunmar|The Drowned Bridge|5|dunmar1|any|G:300|g5 x5|'Three hundred gold finishes the span. Then choose whether the bridge is free or taxed.'|Dunmar taps the new rail. 'Free, or a toll? Your word, your river.'",
        "marn1|marn|The Sour Marsh|3||any|K:SPIDER:8|g3 x3|'Giant spiders have webbed the reed-paths and the marsh folk dare not cross. Eight of them dead and I will tell you what ails this water.'|'The paths are open. The water is sick, though, and it will take a bigger hand than mine.'",
        "marn2|marn|Dike or Spring|4|marn1|any|M:2:60|g4 x4 r6|'Sixty stone for a proper dike, or a proper blessing. Bring it, and then choose what the marsh becomes.'|Marn watches you stack the stone. 'Now. Which will it be?'",
        "hakon1|hakon|Ashen Raiders|4||any|K:ORC:8|g4 x4|'Orcs raid the forge-villages from the ridge. Eight of them dead, and I will trust you with the ridge's secret.'|'Good. Now come, and see why they chose that ridge.'",
        "hakon2|hakon|The Ridge-Fires|5|hakon1|any|KB:1|g5 x5 i2 r7|'A warlord stokes the great vents to bake the valley into a fortress. Break him, and the ridge is yours to decide.'|The warlord falls, and the vents shudder. Hakon looks at you. 'Quench them, or let them roar. Your hand.'",
        "ilvane1|ilvane|The Restless Cold|4||any|K:SKELETON:10|g4 x4|'The frost holds the dead, but it is cracking. Ten of them dead for good, and I will show you the shrine.'|'The cold is quiet again, for now.'",
        "ilvane2|ilvane|Winter's Heart|6|ilvane1|any|K:WRAITH:3|g6 x6 i2|'A winter-wraith has taken the shrine's heart. Three of its kind dead, and the winter is yours to command.'|The wraiths dissolve, and the shrine hums. 'Warm the valley, or deepen the cold. Choose.'",
        "veyra1|veyra|The Tyrant's Guards|6||any|K:GUARD_UNIT:10|g6 x6|'The tyrant's guard are loyal only to his coin. Ten of them dead and the palace will have no walls.'|'They say the guard is thin now. It is time.'",
        "veyra2|veyra|The Tyrant's Fall|8|veyra1|any|KB:1|g10 x10 i3|'Kill the one who leads them, and the throne is empty. What fills it is for you to decide.'|The tyrant is dead. Veyra's hands shake. 'Who sits there now? That is your choice, not mine.'",
        "grettir1|grettir|Barrow Bones|4||any|K:SKELETON:12|g4 x4|'Twelve of the barrow's dead put down, and I will open the inner door for you.'|'There. The inner door is open, and I will need a braver hand than mine.'",
        "grettir2|grettir|The Inner Barrow|6|grettir1|any|KB:1|g6 x6 i2|'The barrow-king stirs. Break him, and I will tell you how to be rid of the barrow forever.'|The barrow-king crumbles. 'Rites, or iron. Which will you give it?'",
        "tamsin1|tamsin|Timber for the Wheel|2||any|M:1:50|g2 x2|'Fifty timber for the wheel, and I will show you what this river could do.'|'The wheel is cut. Now the real question.'",
        "tamsin2|tamsin|The Mill Race|3|tamsin1|any|G:250|g3 x3|'Two hundred and fifty gold for the stones and gearing. Then you may build it, or sell the race to the highest bidder.'|She counts the coin. 'The stones are ordered. What is it to be?'",
        // id|npc|title|minLv|prev|who|objectives|reward|offer|done
        "pip1|pip|A Crust for Pip|1||player|M:0:15|g1 x1|A gap-toothed urchin who reminds you of yourself eyes your pack. 'Spare some food, mate? Fifteen portions feeds the whole gang. I'll remember it.'|He wolfs it down and grins. 'You're all right. You know what it's like out here.'",
        "pip2|pip|The Warm Cellar|2|pip1|player|O:1|g3 x2|'The gutter kids freeze every winter. If you ever hold a town of your own, find us a cellar. Just one.'|Pip stares at you. 'You really did it. A real roof.' He tries not to cry, and fails.",
        "pip3|pip|Crown of Rags|6|pip2|player|O:3;G:400|g8 x6 i3 hpip|'Three towns of your own, and four hundred in the purse for the gang's first honest year. Then take me with you. I know every back alley in the land.'|'A king of the gutter and a king of the throne.' Pip salutes sloppily. 'I'm yours.'",
        "bren1|brenna|Wolves at the Door|1||any|K:WOLF:6|g2 x2|'Grey thieves raid my smokehouse every night. Six of them dead and I'll feed you for a week.'|'Bless you. The smokehouse sleeps tonight.'",
        "bren2|brenna|The Larder Runs Dry|2|bren1|any|H:4|g2 x2 p3|'The winter stores are thin. Four good beasts from the wild would see the house through.'|She hangs the game and pats your arm. 'That will keep the pot full till spring.'",
        "bren3|brenna|A Fish Supper for the Fleet|3|bren2|any|F:8|g4 x3 i2|'A fleet comes into port hungry on market day. Eight fish by the evening bell would earn a good name for my kitchen.'|'Not a single guest left hungry! Take this, with my thanks.'",
        "ald1|aldric|Honour in the Dust|3||any|K:BANDIT:10|g4 x4|'Bandits strip the road and the king's men look away. Ten of them dead, and perhaps I will remember what a sword is for.'|He straightens his stooped back. 'It has been a long time since I was proud of anything.'",
        "ald2|aldric|The Black Banner|5|ald1|cls:13,1,5,17|KB:1|g6 x6 i3|'A warlord flies a black banner over the old fort. A knight's duty falls on a knight, a squire, a paladin or a warden. Slay him.'|'The banner burns. For the first time in years, I feel clean.'",
        "ald3|aldric|Oath of the Fallen|8|ald2|any|C:0:2|g8 x8 haldric r16|'Take two strongholds in a righteous war and I will kneel and swear to you the oath I once broke.'|He kneels, and the old words come back to him. 'My sword is yours, my liege.'",
        "ves1|vesna|Hex and Hollow|3||any|K:SKELETON:8|g3 x3 t1|'Something has stirred the old bones beneath the hollow. Break eight of them and I will teach you a little of what I know.'|She presses a scrap of vellum into your hand. 'Read it by candlelight. Not by moonlight. Never by moonlight.'",
        "ves2|vesna|Words of Power|5|ves1|any|S:15|g4 x5 t2|'Fifteen spells cast in anger or in craft. The runes only listen to those who use them.'|'They liked that. Runes can be flattered, you know.'",
        "ves3|vesna|The Cursed Grove|9|ves2|cls:3,16,10,6,14|K:WRAITH:2;S:20|g9 x9 hvesna r11|'Two wraiths haunt the grove and only a caster can unpick their binding. Burn them out and I shall walk with you.'|'The grove breathes easier. And so do I. Where do we go next?'",
        "osw1|oswin|Gears for the Gatehouse|4||any|M:3:20|g3 x3|'The gatehouse winch has seized. Twenty iron and I can rebuild it in a day.'|He hammers away, whistling. 'Good iron. Good as new.'",
        "osw2|oswin|Lightning in a Jar|6|osw1|player|K:DMAGE:3|g5 x5 t2|'Dark mages sling lightning like confetti. Bring me their staves, three of them, and I will bottle it for you.'|'Marvellous! Look at that coil! You are, if I may say so, a menace.'",
        "osw3|oswin|The Great Mainspring|10|osw2|any|W:3;M:3:60|g10 x10 i4 r22|'The great clock of the keep needs a mainspring the size of a cart axle. Craft three Rune or Tech devices to prove you can wind it, and sixty iron to forge it.'|The great clock ticks for the first time in a century, and Oswin weeps openly.",
        "ket1|ketil|Songs for Silver|2||any|A:1|g3 x3|'A song needs a story. Win a round in the arena and I will sing it to every tavern on the road.'|'Oh, the verse writes itself!'",
        "ket2|ketil|Verses of Valour|5|ket1|any|KB:2|g5 x5|'Slay two great beasts, or two chieftains, and I shall name you in the next saga.'|'That is a ballad worth a hundred ale-houses.'",
        "ket3|ketil|The Saga of the Sea|9|ket2|player|N:3|g9 x9 hketil r21|'Sink three ships and let me sail with you to sing it. A skald must see his saga to sing it true.'|'The sea sings of you already, and I have the first verse.'",
        "dag1|dagny|Trial by Combat|4||any|K:ORC:12|g4 x4|'Twelve orcs. No tricks. No hiding. That is how the north tests a stranger.'|She slaps your shoulder, hard enough to bruise. 'You will do.'",
        "dag2|dagny|Blood and Iron|7|dag1|cls:7,13,1,5,17|K:TROLL:2|g7 x7 i3|'Two trolls fed on my father's steading. Only a front-line fighter should face them: a berserker, knight, squire, paladin or warden.'|'Their bones will make a fine fence. Ha!'",
        "dag3|dagny|Last Stand in the Deep|10|dag2|any|D:1|g10 x10 hdagny r12|'Delve to the bottom of the old ruin and come back alive. Then I will carry a shield for you.'|'You came back. The north will hear of this.'",
        "sal1|salla|Tide Tables|3||any|T:3|g3 x3|'Walk the shores, the forests and the heights, and tell me what the weather does in each. Three kinds of land.'|She scratches fresh marks into her charts. 'Good. That will save a ship or two.'",
        "sal2|salla|Pirates Off the Point|6|sal1|any|N:2|g6 x6|'Two pirate ships prey on my harbour. Sink them and I will name a quay after you.'|'Two less. The tide is kinder this week.'",
        "sal3|salla|The Drowned Hoard|10|sal2|player|N:5|g10 x10 i4 r15|'Five more ships to the bottom, and I will tell you where the old pirate-king hid his hoard.'|'There. Where the rocks fork. Take what the sea has kept.'",
        "grv1|gravedigger|Restless Dead|3||any|K:SKELETON:10|g3 x3|'Ten of my customers would not stay in the ground. Put them back for me.'|'Rest well, rest well. I'll top up the soil.'",
        "grv2|gravedigger|The Pale Ladies|7|grv1|any|K:WRAITH:3|g7 x7 i3|'The pale ladies haunt the lower graves. Three of them dispelled, if you can do it.'|'They sleep now. I hope.'",
        "grv3|gravedigger|What the Barrow Keeps|10|grv2|player|D:2|g10 x10 t3 r10|'Delve into the old barrow twice, and fetch back the thing that keeps waking the dead.'|He takes the thing in a cloth, and drops it into a deep, deep hole.",
        "iso1|isolde|A Seat at the Table|5||any|O:2|g5 x5|'Hold two settlements of your own and I will take your counsel seriously.'|'Welcome, then, to the game.'",
        "iso2|isolde|A Quiet Knife|7|iso1|player|I:2|g7 x7 i3|'There are two garrisons I would like quietly weakened. You will have been nowhere near.'|'Remarkable. And you were never here.'",
        "iso3|isolde|The Warden of the March|11|iso2|any|C:0:3;O:4|g12 x12 i4 r1|'Take three more holdings, and hold four at once, and the March is yours to keep.'|She lays a ring on the table. 'The March is yours. Do not make me regret it.'",
        "net1|nettle|Honey for the Wounded|1||any|H:3|g1 x2 p2|'The bees will pay for wax and meat. Three beasts from the wild, and I will make you a salve.'|She dabs a salve onto your wounds. 'Better, no?'",
        "net2|nettle|The Long Walk|3|net1|any|T:4|g3 x3|'My hives sleep in four different kinds of land. Walk all four and tell me what blooms.'|'Heather, thistle and snow-clover. Lovely.'",
        "net3|nettle|The Standing Stones|6|net2|any|V:RUIN|g5 x5 i2|'There are old stones where the first bees swarmed. Visit them for me and bring back the quiet.'|'The old ones are pleased. They sent honey.'",
        "tam1|tam|My Brother's Drum|1||any|V:CAMP|g2 x2|'My brother took his drum to a camp in the hills and did not come back. Please go and look.'|Tam finds his brother's drum on your pack and weeps and laughs at once.",
        "tam2|tam|Bandits in the Reeds|3|tam1|any|K:BANDIT:8|g3 x3 i2|'The ones who took him are still out there. Eight of them, I counted.'|'Now no one will be stolen from again.'",
        "the1|theo|Charting the Heavens|6||any|V:RUIN;T:4|g5 x5|'Visit a ruin whose stones align with the stars, and chart four different lands on the way.'|He copies your notes in a fever. 'It matches! It matches!'",
        "the2|theo|Stone for the Observatory|8|the1|any|M:2:50|g7 x7|'Fifty stone for the observatory's footings. The heavens deserve a steady floor.'|The foundations are laid by dawn.",
        "the3|theo|The Star That Fell|12|the2|player|K:WYVERN:1;S:25|g12 x12 t4 r14|'A star fell and woke a wyvern. Slay it and cast twenty-five spells to read the fallen metal.'|He reads the glowing metal, and gives you the first and most dangerous verse.",
        "mar1|maren|Salt and Prayer|3||any|K:SKELETON:6|g3 x3|'The graveyard bones are walking. Salt and steel, six of them, and a prayer.'|'Rest in peace, and stay there.'",
        "mar2|maren|The Plague Cart|6|mar1|any|M:0:40;G:200|g6 x6 d2|'A cart of the sick waits outside the walls. Forty food and two hundred gold for medicine and bread.'|She tends them for three days and nights. Then she comes to find you.",
        "mar3|maren|A Light in the Dark|9|mar2|cls:8,5,11|K:WRAITH:2|g9 x9 hmaren r20|'Two wraiths feed on the dying. Only a cleric, paladin or monk's light can break them. Do it, and I walk with you.'|'The dark flinches from you. I would walk with that kind of light.'",
        "nad1|nadir|The First Contract|5||player|I:1|g5 x5|'A small job, and a test. One garrison quietly weakened. Do not be seen.'|'Competent. I did not think you would be.'",
        "nad2|nadir|Eight Knives|7|nad1|any|K:BANDIT:8|g7 x7|'Eight bandits stole from the wrong people. Remove them.'|'Eight names crossed off. A pleasure.'",
        "nad3|nadir|The Third Contract|10|nad2|cls:4,18,15,12|I:3|g10 x10 hnadir r13|'Three infiltrations for a rogue, an assassin, a duelist or a bard, and I will join you. The contract is the last I will take alone.'|'Well. It seems we are partners now.'",
        "hob1|hob|Wolves and Wardens|4||any|K:WOLF:10|g4 x4|'The wolves are thin on food and thick on cheek. Ten of them gone before the lambs are dropped.'|'The forest is quieter now.'",
        "hob2|hob|The Bear Below the Hill|7|hob1|any|K:BEAR:3|g7 x7 i3|'Three great bears have made dens under the hill, close by the village. Please.'|'They will not be missed, though I wish they had listened.'",
        "hob3|hob|The Warden's Charge|10|hob2|any|K:WYVERN:1;T:5|g10 x10 hhob r4|'A wyvern roosts above the old road. Slay it, and cross five kinds of land. Then I will walk with you.'|'My old legs can walk again. I will come.'",
        // personal quests: only that companion can complete them, anywhere
        "p_pip|@pip|Pip's Reckoning|5||hero:Pip|KA:25|g8 x8 i4 s|'I want to prove I'm not a thief any more, boss. Let me take on twenty-five of them on my own.'|'Twenty-five. Not a single purse lifted. I might be getting the hang of this.'",
        "p_aldric|@aldric|A Knight's Penance|6||hero:Ser Aldric Thorne|C:0:1|g8 x8 i4 s|'Let me lead the assault on one stronghold with my own hand, so that I might earn my spurs again.'|'My spurs. I can feel them. Thank you.'",
        "p_vesna|@vesna|The Thirteenth Rune|6||hero:Vesna Hollowmere|S:30|g8 x8 i4 s|'Let me cast thirty spells, and the thirteenth rune will wake. The runes only listen when I do the work.'|The thirteenth rune glows, and she laughs like a young woman.",
        "p_maren|@maren|Mercy Unbound|6||hero:Sister Maren Vael|K:SKELETON:15|g8 x8 i4 s|'Let me lay fifteen of the walking dead to rest, for the sake of their families.'|'Peace. For them and a little for me.'",
        "p_ketil|@ketil|The Skald's Last Verse|6||hero:Ketil Longtongue|A:2|g8 x8 i4 s|'Let me win two arena rounds with my own voice and lyre, and the last verse will write itself.'|'It is a good verse. I think it is the best I have written.'",
        "p_dagny|@dagny|Blood Price|6||hero:Dagny Ironhand|KB:2|g8 x8 i4 s|'Two great beasts must pay for my father's death. Let me bring them down myself.'|She sheathes her cleaver. 'My father can rest.'",
        "p_nadir|@nadir|The Final Contract|6||hero:Nadir the Pale|I:3|g8 x8 i4 s|'One last contract. Three garrisons, no witnesses, and only my hand will do.'|'Now I am a man with no unfinished business. Strange.'",
        "p_hob|@hob|The Warden's Walk|6||hero:Old Hob|T:5|g8 x8 i4 s|'Let me walk five kinds of land myself, and see how the forest has changed.'|'It has changed. And it has not. Good.'",
        "mir1|mirel|Pedlar's Pelts|1||any|H:5|g2 x2|'Hides sell, if someone brings them. Five wild beasts, and I will split the profit with you.'|'Splendid! Hides to market, coin to you.'",
        "mir2|mirel|Thieves on the Cart Road|3|mir1|any|K:BANDIT:8|g4 x4 p2|'Bandits cleaned out my last cart. Eight of them dead and I may travel without a sword.'|'Safe roads, fat purses. That is how trade should be.'",
        "mir3|mirel|A Crate for the Capital|5|mir2|any|M:1:60;G:300|g6 x6 t|'Sixty timber and three hundred gold for a cart and guards, and I will bring you something rare in return.'|She presses a strange tome into your hands. 'Do not ask where it came from.'",
        "bra1|bram|Crows in the Barley|1||any|KA:12|g1 x2|'Whatever is eating my barley, kill a dozen of anything that crawls out of the woods.'|'The barley breathes easier. Thank you.'",
        "bra2|bram|Bread for the Village|2|bra1|any|M:0:40|g3 x3|'Forty portions of food would feed the village through a bad winter.'|'You have saved more than you know.'",
        "bra3|bram|The Troll Under the Bridge|5|bra2|any|K:TROLL:2|g5 x5 i3|'A troll lives under the bridge to my far field. Two of them, they say. Please.'|'The field is open again. Take this, it was my father's.'",
        "cor1|corvin|Iron for the Forge|2||any|M:3:30|g3 x3|'Thirty iron and I will forge you something worth carrying.'|He hammers for an hour and hands you the blade. 'There. It will outlive you.'",
        "cor2|corvin|The Perfect Edge|4|cor1|any|K:ORC:6|g5 x5 i3|'An orc war-axe is the finest steel I have seen. Bring me six, so I may study the craft.'|'Crude, but strong. I have learned much.'",
        "cor3|corvin|Forge of Kings|7|cor2|player|O:2;M:3:80|g8 x8 i4|'A king should own two seats and eighty iron should stand in your vault. Then I will forge your crown-blade.'|'Behold. Worthy of a throne.'",
        "yso1|ysolde|Foxglove and Fever|1||any|F:5|g2 x2 p3|'The sick want fish broth. Five fish, if you please.'|'It will bring down the fever. Bless your hands.'",
        "yso2|ysolde|The Poisoned Well|3|yso1|any|K:GOBLIN:10|g4 x4|'Goblins have fouled the spring. Ten of them dead and I can purify it.'|'The water runs clear again.'",
        "yso3|ysolde|The Moonlit Herb|6|yso2|cls:14,8,9,3|S:25|g6 x6 t|'A druid, cleric, ranger or mage may cast twenty-five spells beneath the moon to wake the night-bloom.'|The night-bloom opens and she weeps with joy.",
        "gor1|gorm|Dead Men Tell No Tales|2||any|K:SKELETON:10|g3 x3|'Ten dead men walking my old dock. Put them back where they belong.'|'Rest easy, lads. Rest easy.'",
        "gor2|gorm|Sunk and Sorry|4|gor1|any|N:3|g5 x5 p2|'Send three ships to the bottom and I will tell you where I buried my gold.'|'Good. Davy Jones will be pleased.'",
        "gor3|gorm|The Dread Admiral|8|gor2|any|N:8|g8 x8 i4|'Eight ships under the waves. Then I will give you a ship's map I have kept for thirty years.'|He weeps, laughs, and hands you the map. 'Go, you magnificent fool.'",
        "fen1|fenn|A Walk to Remember|0||any|T:3|g1 x2|'Walk through three kinds of country and I will bless your boots.'|'Your feet are holy now. Do not wash them.'",
        "fen2|fenn|The Poor Box|2|fen1|any|G:150|g3 x3 d|'A hundred and fifty gold for the poor. I will not say who gave it.'|'The needy shall hear of this. Quietly.'",
        "fen3|fenn|The Long Road|5|fen2|any|T:6|g6 x6 s|'Six kinds of land, from sand to snow. Then you will understand what I have spent my life learning.'|'You walk like a pilgrim now. Peace.'",
        "oda1|oda|Blank Corners|2||any|V:RUIN|g3 x3|'There is a ruin I have never mapped. Go there and tell me what is inside.'|'Marked. Thank you.'",
        "oda2|oda|The Hollow Fort|4|oda1|any|V:FORT|g4 x4|'A fort I have drawn from rumours. Go see whether it is a real one.'|'Rumours do tend to be wrong. Splendid.'",
        "oda3|oda|Edge of the World|7|oda2|any|V:CAMP;D:1|g7 x7 i3|'An enemy camp and the deepest hole you can find. Then the map will be complete.'|'Complete! Or nearly. There is always one more corner.'",
        "var1|varric|Veins of Stone|1||any|M:2:30|g2 x2|'Thirty stone from the quarry, and I will teach you to read the rock.'|'You have good hands. I can use you.'",
        "var2|varric|Trolls in the Deep|4|var1|any|K:TROLL:3|g5 x5|'Trolls claim the lower seams. Three of them and I can work again.'|'The tunnels sing once more.'",
        "var3|varric|The Deepest Dig|6|var2|any|D:3|g7 x7 i4|'Three ruins, all the way to the bottom. Under them lies the best vein I have ever heard of.'|He laughs for a full minute. 'I was right! I was right!'",
        "len1|lenka|Strays|0||any|K:WOLF:8|g1 x2 p2|'Wolves cut out the weak. Eight dead and the herd walks safe.'|'Good dogs, you.'",
        "len2|lenka|Green Pastures|2|len1|any|V:VILLAGE|g3 x3|'Go to the next village and see if the pasture is still free. My herd needs somewhere to go.'|'Free pasture! The herd and I are in your debt.'",
        "len3|lenka|Cattle Barons|5|len2|any|KB:1;K:BANDIT:12|g6 x6 i3|'A chieftain steals herds. Slay him, and twelve of his men, and I will drive you a fine herd of my own.'|'The herds are home. You are a hero to cattle everywhere.'",
        "qui1|quill|By Royal Decree|3||any|C:0:1|g4 x4|'The crown has need of a bold strike. Take one stronghold and I will cry your name.'|'Hear ye! A stronghold falls!'",
        "qui2|quill|Tribute and Honour|5|qui1|player|G:500;O:1|g6 x6 d|'Five hundred in tribute, and a seat of your own. Then, a title.'|'A proclamation in your honour! Rise, my lord.'",
        "qui3|quill|The Crown's Champion|8|qui2|player|C:0:3;A:3|g8 x8 i4 s|'Three strongholds and three arena wins. The people will sing of you.'|'The heralds will sing of this for a century!'",
        "mor1|mord|Wanted: Dead|2||any|KB:1|g4 x4|'A chieftain with a price on his head. The bounty board has been waiting.'|'Paid in full. Name crossed off.'",
        "mor2|mord|The Paper Trail|4|mor1|player|I:1|g5 x5|'A garrison holds a ledger with names I need. Slip in unseen and fetch it.'|'Every name legible. You are a rare find.'",
        "mor3|mord|Last Name on the List|7|mor2|any|KB:3;K:WRAITH:4|g8 x8 i4|'Three great beasts and four wraiths, and the board is clear.'|'The board is empty. First time in ten years.'",
        "wre1|wren|A Hundred Arrows|1||any|KA:20|g2 x3|'Twenty kills. Then maybe I will believe you can fight.'|'Not bad. For a townie.'",
        "wre2|wren|The Sheriff's Bounty|3|wre1|any|K:BANDIT:12;G:100|g5 x5 hwren|'Twelve of the sheriff's men dead, and a hundred gold for my fines. Then I might trust you.'|'You are all right. I will come along, if you will have me.'",
        "p_wren|@wren|The Greenwood Oath|6||hero:Wren Fletcher|KA:40|g8 x8 i4 s|'Let me take forty by my own arrows, and the sheriff's price on my head is paid in full.'|'Forty. And not one innocent. My conscience is lighter.'",
        "luc1|lucan|Bones and Whispers|3||any|K:SKELETON:12|g4 x4|'The dead are restless. Lay twelve of them to rest, so I may question the quiet ones.'|'Some of them spoke. Useful.'",
        "luc2|lucan|The Wraith's Secret|5|luc1|any|K:WRAITH:3;S:20|g6 x6 hlucan|'Three wraiths and twenty spells, and I will tell you what the dead have said about you.'|'They said you are worth following. I will come.'",
        "p_lucan|@lucan|The Last Question|7||hero:Lucan Dreadmoor|D:2|g8 x8 i4 s|'Let me walk two ruins to the bottom. There is one question the dead have not answered.'|'And now I know. I wish I did not. Thank you.'",
        "cae1|cael|Stillness in Motion|2||any|T:4|g3 x3|'Walk through four different kinds of land with open eyes.'|'You walk with a calm mind. It suits you.'",
        "cae2|cael|The Mountain Test|4|cae1|any|KB:2|g5 x5 hcael|'Two great beasts, calmly slain. Then I will walk with you.'|'Slain without hate. I am impressed. Lead on.'",
        "p_cael|@cael|Silence Between Blows|7||hero:Brother Cael|KA:50|g8 x8 i4 s|'Let me defeat fifty enemies without a wasted blow.'|'Fifty. I counted every breath. Good.'",
        "elo1|elowen|The Dying Spring|2||any|K:GOBLIN:10|g3 x3|'Goblins poison the spring. Ten of them dead, and the water runs clean.'|'The water remembers. Thank you.'",
        "elo2|elowen|Wolf and Wood|4|elo1|any|H:10|g5 x5 helowen|'Hunt ten beasts, and only what the forest can spare. Then I will follow you.'|'The forest approves. I will go with you.'",
        "p_elowen|@elowen|Rooted|7||hero:Elowen Brightwater|T:6|g8 x8 i4 s|'Let me walk six kinds of land and feel every root I have only heard of.'|'I have felt them all. The world is much bigger than the spring.'",
        "cri1|corin|First Blood|3||any|A:2|g4 x4|'Win two rounds in the arena. Show me you can stand in front of an audience.'|'You have the nerve. Now we shall see the skill.'",
        "cri2|corin|The Duellist's Code|6|cri1|any|KB:2;A:4|g7 x7 hcorin|'Two great beasts and four arena rounds. Then I will give you the lessons of my life.'|'You fight honestly. I will fight beside you.'",
        "p_corin|@corin|Unbeaten|8||hero:Corin Vale|A:6|g8 x8 i4 s|'Let me win six arena rounds without a single loss.'|'Six. Not a scratch. I may retire. Or I may not.'",
        "zep1|zephyra|Static in the Air|4||any|S:30|g5 x5|'Cast thirty Rune or Tech abilities. The storm needs a spark.'|'Do you feel that? The sky is listening.'",
        "zep2|zephyra|Weather Eye|7|zep1|any|K:WYVERN:2;S:60|g7 x7 hzephyra|'Two wyverns and sixty spells, and I will ride the storm with you.'|'The storm approves. Let us go.'",
        "p_zephyra|@zephyra|The Eye of the Storm|9||hero:Zephyra Quill|S:100|g8 x8 i4 s|'A hundred spells, and I will make the thunder bow.'|'The thunder bowed. Now it is simply loud.'",
        "mta1|marta|The Last Lamp|2||any|K:SKELETON:6|g3 x3|'My Anders kept the harbour light for thirty years. Now the drowned walk the shore beneath it and the lamp has gone dark. Lay six of them to rest, so I can climb the tower again.'|'The shore is quiet. I can hear the sea without flinching. Thank you.'",
        "mta2|marta|The Wreckers|3|mta1|any|N:2|g4 x4 p2|'The night Anders vanished, a false light was shown on the rocks. Wreckers, I am sure of it. Sink two ships that fly their colours and I will show you what I found in his things.'|She unfolds a stained map. 'He was hunting them. He never told me.'",
        "mta3|marta|The Captain's Ring|5|mta2|any|KB:1|g5 x5 i3|'Their captain wears my husband's ring. Bring it to me, and the truth of what happened out there.'|She turns the ring over and over. 'Tell me what you learned. All of it.'",
        "mta4a|marta|A Light for Anders|6|flag:marta_kind|any|M:1:40|g6 x6 i3 d3|'Then let his lamp burn bright. Forty timber for a new lantern frame, and the sea will know a hero kept this light.'|The lamp blazes across the water. Sailors will call it Anders' Light for a hundred years.",
        "mta4b|marta|The Debt of Anders|6|flag:marta_truth|any|G:200;K:BANDIT:10|g7 x7 i4|'He was a wrecker once, and he tried to stop. I will not hide it. Pay two hundred in damages to the families and silence the last of his old crew.'|'The families will know he tried to make it right. It is enough. It has to be.'",
        "sil1|silas|Dies and Dye|2||any|M:3:10|g2 x2|'A man in my trade needs good iron and a better excuse. Ten iron, no questions, and I will make it worth your while.'|He grins with half his teeth. 'Good iron. Almost as good as the real thing.'",
        "sil2|silas|The Crown's Collectors|3|sil1|any|K:BANDIT:8|g4 x4|'The king's collectors hunt me with hired blades. Eight of them dead and I can breathe again.'|'Eight fewer sets of boots outside my window. A fine night.'",
        "sil3|silas|A Perfect Penny|5|sil2|any|V:FORT|g5 x5 i2|'My last batch must be spent in a place that will not look twice. Carry it to a fort and see whether the soldiers' wine is paid for with my silver.'|'They took it without a glance! I am an artist!'",
        "sil4a|silas|The Long Road|6|flag:silas_free|any|T:4|g5 x5 i3 d3|'Walk the roads with me through four lands, and see me safely across the border.'|'Free. Free! I am going to open a bakery.'",
        "sil4b|silas|Blood Money|6|flag:silas_turned|any|KA:25|g6 x6 i3|'His friends want blood for the arrest. Twenty-five of them will find you before you leave this town.'|'The last of them is down. The reward is yours, and so is whatever comes after.'",
        "ott1|ottilie|Linen and Broth|1||any|M:0:25|g2 x2 p2|'Twenty-five portions of food for the sickroom. The fever does not care that the larder is bare.'|'They will eat tonight. Thank you.'",
        "ott2|ottilie|The Fever Beasts|3|ott1|any|K:WOLF:8|g3 x3|'The sick draw wolves in from the hills. Eight of them dead, and I can leave the door open for the air.'|'Open windows. At last.'",
        "ott3|ottilie|The Sickroom Herb|4|ott2|any|V:RUIN|g4 x4 i2|'An old herbal grows in a ruin I cannot reach. Go and find the ruin; I will tell you the herb when you are there.'|'You have found it! The cure is ours.'",
        "ott4a|ottilie|The Whole Valley|5|flag:ott_free|any|H:6|g5 x5 i3 p4 d3|'Now the whole valley is mending, and hungry. Six beasts, so the cured may eat.'|'You gave the valley its life back twice.'",
        "ott4b|ottilie|Bought Silence|5|flag:ott_sold|any|KA:20|g6 x6 i3|'The poor know you sold the cure. Twenty of their angriest fighters will find you before long.'|'The streets are quiet. I do not like how quiet.'",
        "kas1|kaspar|A Name Without a Land|3||any|V:FORT|g3 x3|'I was heir to a crown they melted down. Scout a fort for me; I want to see whose banner flies there now.'|'Not mine. It never is. Thank you for looking.'",
        "kas2|kaspar|Old Loyalties|5|kas1|any|K:BANDIT:12|g4 x4 i2|'My father's guards turned to banditry when the crown fell. Twelve of them dead, and let it be quick for them.'|'They were good men once. May they rest.'",
        "kas3|kaspar|The Pretender's Banner|7|kas2|any|C:0:1|g6 x6 i3|'Take one stronghold in the old crown's name. Prove it can be done.'|'A stronghold, and a crown within reach. I never dared to hope.'",
        "kas4a|kaspar|The Steward's Oath|8|flag:kaspar_steward|any|O:2|g8 x8 i4 hkaspar d3|'Hold two holdings, and I will kneel to you as steward and sword. I would rather serve a good crown than wear a bad one.'|He kneels in the dust. 'My blade is yours, my liege.'",
        "kas4b|kaspar|Exile's Wrath|8|flag:kaspar_taken|any|KB:2|g7 x7 i4|'He has gone, in the night, with half the garrison. Two great beasts at the gates are all that remain of his oath.'|'No one to guard the walls but you. I hope the crown was worth it.'",
        "agn1|agnes|Midnight Bells|2||any|K:SKELETON:8|g3 x3|'The bells ring at midnight and the dead come down from the hill to listen. Eight of them, laid back in their graves, and the nuns may sleep.'|'The bells are silent. Sleep, at last.'",
        "agn2|agnes|The Bell-Ringer's Grave|4|agn1|any|D:1|g4 x4 i2|'Our bell-ringer was buried in the ruin below the hill. Delve it, all the way, and learn what he wanted.'|'He wanted to be remembered. And to be forgiven.'",
        "agn3|agnes|The Abbot's Ghost|6|agn2|any|K:WRAITH:3|g5 x5 i3|'The abbot's ghost rings the bell. He walks with three others, and they will not be reasoned with. Three of them, if you can.'|'The last one whispered a name. Mine.'",
        "agn4a|agnes|A Blessing for the Wood|7|flag:agnes_rest|any|T:3|g6 x6 i3 d3|'Walk three different lands with this blessing, and let the dead go quietly.'|'The land is quieter. So is the abbey.'",
        "agn4b|agnes|The Warden's Chains|7|flag:agnes_bound|any|S:20|g7 x7 i4|'A bound ghost must be fed with working. Twenty spells will do.'|'He guards the gate now, in silence. I do not ask what it costs him.'",
        "tho1|thorn|Empty Pots|1||any|H:6|g2 x2 p2|'My children have not seen meat in a month. Six beasts, and not a word to the warden.'|'They ate like lords. Thank you.'",
        "tho2|thorn|The Landlord's Dogs|3|tho1|any|KA:12|g3 x3|'The landlord's men set dogs on poachers. Twelve of them, and I might sleep.'|'The dogs ran off. So did their masters.'",
        "tho3|thorn|The Lord's White Stag|5|tho2|any|KB:1|g5 x5 i3|'There is a white stag the lord keeps for himself. Bring it down, and the whole parish will feast.'|'It is magnificent. And enormous. And already cooking.'",
        "tho4a|thorn|Feast Day|6|flag:tho_poor|any|F:10|g4 x4 i2 d3|'We will need fish for the feast. Ten of them, and the whole parish eats.'|'The best feast in living memory.'",
        "tho4b|thorn|A Place at the Table|6|flag:tho_lord|any|G:150|g5 x5 i3|'The lord has forgiven me, for a fee. A hundred and fifty gold would make my pardon legal.'|'Legal! I am a legal man! I will not know what to do.'",
        "ils1|ilsa|Frost on the Hearth|3||any|T:2|g3 x3|'The curse began at the edge of the world. Walk two kinds of land and bring back what you find.'|'Frost in your boots. It matches the frost in my kitchen.'",
        "ils2|ilsa|The White Wyrm|6|ils1|any|K:WYVERN:1|g6 x6 i3|'My mother's familiar still hunts the pass. Slay the wyrm and the winter weakens.'|'It fell, and the snow stopped for a whole minute. I wept.'",
        "ils3|ilsa|The Heart of Winter|8|ils2|any|S:30|g7 x7 i4|'Thirty spells at the heart of the curse, to weaken it. Then you must choose what becomes of the winter.'|'The ice is cracking. It is waiting for your answer.'",
        "ils4a|ilsa|Thaw|9|flag:ilsa_break|any|M:1:60|g8 x8 i4 d3|'Sixty timber for the first fire this house has had in nine years.'|'The hearth is warm. I did not think I would live to feel it.'",
        "ils4b|ilsa|Winter's Price|9|flag:ilsa_bind|any|K:WRAITH:6|g8 x8 i4|'A bound winter demands payment. Six wraiths, drawn out of the cold, will keep it content.'|'The winter obeys. I am not sure that is better.'",
        "gun1|gunnar|Sand and Sorrow|2||any|A:1|g3 x3|'Win a round in the arena, and we will talk about a rematch. I do not duel nobodies.'|'You can fight. That will do for a start.'",
        "gun2|gunnar|The Rematch|4|gun1|any|A:2|g4 x4 i2|'Two more rounds. Make them count. The crowd is watching, and so am I.'|'Now THAT was a fight.'",
        "gun3|gunnar|The Champion's Belt|7|gun2|any|A:4|g6 x6 i3|'Four rounds, one belt, and a final bout against me. Come. Prove it.'|He grins through a split lip. 'Yours. Fairly. Or was it?'",
        "gun4a|gunnar|Brother at Arms|8|flag:gun_spare|any|KA:30|g7 x7 i4 d3|'A man who lets his rival keep his pride is a rare thing. Fight beside me against thirty of anything that crawls.'|'We make a fine pair, you and I.'",
        "gun4b|gunnar|A Grudge Settled|8|flag:gun_win|any|KB:2|g7 x7 i4|'I am not done. Two great beasts, and I will say I was beaten by the best.'|'Beaten, and by the best. I will live with it.'",
        "per1|perrin|Undelivered|3||any|V:CAMP|g3 x3|'My last letter is for a man in an enemy camp. Find the camp, and let me know whether he lives.'|'Alive! In the worst possible place, but alive.'",
        "per2|perrin|The Sealed Letter|5|per1|any|V:FORT|g4 x4 i2|'He has moved to a fort. Ride there and ask whether the letter is still wanted.'|'Still wanted, and urgent. Of course it is.'",
        "per3|perrin|What the Letter Said|7|per2|any|I:1|g6 x6 i3|'The garrison has the letter. Slip in, find it, and bring it back unread. Or not.'|He turns it over, not looking at the seal. 'And now the question.'",
        "per4a|perrin|A Reply|8|flag:perrin_seal|any|T:4|g7 x7 i3 d3|'Carry the reply across four lands, and the debt is wiped.'|'Delivered. For the first time in thirty years I have nothing left in my bag.'",
        "per4b|perrin|Hush Money|8|flag:perrin_read|any|K:BANDIT:12|g8 x8 i4|'The letter's owner has hired twelve to find whoever read it. Make sure none of them can say so.'|'No one knows. No one. Good.'",
        "wul1|wulfric|The Ford at Dunmere|3||any|K:ORC:8|g3 x3|'Eight orcs, to remember the ford. I have not killed one in forty years, and I miss it.'|'A good day. Better than I had hoped.'",
        "wul2|wulfric|Brothers Under the Hill|5|wul1|any|C:1:1|g5 x5 i2|'My regiment died in a lair under the hill. Clear it, so they can be buried properly.'|'Quiet now. Quiet at last.'",
        "wul3|wulfric|The Bannerman's Grave|7|wul2|any|O:1|g6 x6 i3|'Hold a holding of your own, and I will give you the banner. A flag is only worth carrying if there is land beneath it.'|He lays the faded banner in your hands. 'What will you do with it?'",
        "wul4a|wulfric|Last Muster|8|flag:wulfric_burial|any|KA:40|g7 x7 i4 d3|'Forty enemies, in the old regiment's name. Let the dead see the line hold.'|'The line holds. Rest, boys.'",
        "wul4b|wulfric|Empty Hands|8|flag:wulfric_sold|any|G:100|g6 x6 i3|'I have nothing left to give. A hundred gold for an old man's rent, and we are even.'|'Even. I suppose that is something.'",
        "sab1|sabine|Wedding Bells|2||any|K:BANDIT:6|g3 x3|'My betrothed hires men to drag me back to the altar. Six of them dead, and I will run again, quicker.'|'You are better than any bodyguard I ever bought.'",
        "sab2|sabine|A Borrowed Name|4|sab1|any|G:150|g4 x4 i2|'A hundred and fifty gold buys a new name and a forger who will not talk.'|'Sabine Lacewing. It suits me. It is even mostly legal.'",
        "sab3|sabine|The Betrothed|6|sab2|any|I:1|g6 x6 i3|'He keeps our marriage contract in his keep. Slip into his garrison and bring it to me.'|She weighs the paper in her hand. 'Burn it, or keep it? Tell me.'",
        "sab4a|sabine|A Free Woman|7|flag:sabine_burn|any|T:3|g7 x7 i4 hsabine d3|'Walk three lands with me, and see what it means to have no master. And I would be honoured to walk beside you.'|'No one owns me. Not him, not you. But I choose you.'",
        "sab4b|sabine|Blackmail Pays|7|flag:sabine_keep|any|K:DMAGE:3|g8 x8 i4|'His court mages want the contract back. Three of them will not trouble me again.'|'Leverage is a lovely thing. Cold, but lovely.'",
        "p_kaspar|@kaspar|The Line Restored|8||hero:Kaspar of the Fallen House|C:0:2|g8 x8 i4 s|'Let me lead two assaults in my father's name, so the line is worthy of its sword.'|'The line stands. For the first time in a generation, I can say it without lowering my voice.'",
        "p_sabine|@sabine|No One's Bride|7||hero:Sabine Lacewing|I:5|g8 x8 i4 s|'Let me slip into five garrisons alone, so I know I can do it without you.'|'Five keeps and not one alarm. I am enjoying this.'",
        "tob1|tobias|The Dragon Puppet|1||any|M:1:20|g2 x2|'The dragon needs a frame of good timber. Twenty timber, a dab of paint, and there will be a show.'|'It breathes! Well, a bellows breathes. Close enough.'",
        "tob2|tobias|A Tough Crowd|3|tob1|any|K:GOBLIN:10|g3 x3|'Goblins heckle from the back and throw rotten fruit. Ten of them dead and I can finish act two.'|'Applause! Without fruit!'",
        "tob3|tobias|The Royal Command|5|tob2|any|A:2|g5 x5 i2|'The Arena Master wants a show between bouts. Win two rounds yourself, and I will have my audience.'|'The crowd is delighted. So is the Master. So is my purse.'",
        "tob4a|tobias|A Free Show|6|flag:tobias_free|any|S:12|g4 x4 i2 d3|'Cast twelve spells in the village square, so the children have fireworks.'|'The children are screaming with joy. It is the best sound in the world.'",
        "tob4b|tobias|Encore|6|flag:tobias_paid|any|W:3|g5 x5 i3|'The king demands an encore with real wonders. Craft three Runes or Techs for the finale.'|'The king clapped. Once. That is practically a standing ovation.'"
    };
    public static final ArrayList<Npc> NPCS=new ArrayList<>(); public static final ArrayList<Q> QUESTS=new ArrayList<>(); public static final ArrayList<Hero> HEROES=new ArrayList<>();
    static final HashMap<String,Q> QBY=new HashMap<>(); static final HashMap<String,Npc> NBY=new HashMap<>(); static final HashMap<String,Hero> HBY=new HashMap<>();
    static int foeId(String s){ switch(s){ case "WOLF": return Defs.WOLF; case "BANDIT": return Defs.BANDIT; case "GOBLIN": return Defs.GOBLIN; case "SKELETON": return Defs.SKELETON; case "ORC": return Defs.ORC; case "TROLL": return Defs.TROLL; case "BEAR": return Defs.BEAR; case "BARCHER": return Defs.BARCHER; case "DMAGE": return Defs.DMAGE; case "WYVERN": return Defs.WYVERN; case "WRAITH": return Defs.WRAITH; default: return Defs.WOLF; } }
    static int typeOf(String s){ switch(s){ case "K": return K; case "KA": return KA; case "KB": return KB; case "V": return V; case "C": return C; case "M": return M; case "G": return GD; case "H": return H; case "F": return F; case "S": return S; case "A": return A; case "N": return N; case "D": return D; case "O": return O; case "T": return T; case "I": return I; default: return W; } }
    public static Obj[] parseObjs(String spec){ String[] os=spec.split(";"); Obj[] r=new Obj[os.length]; for(int i=0;i<os.length;i++){ String[] p=os[i].split(":"); Obj o=new Obj(); o.type=typeOf(p[0]); if(o.type==K){ o.arg=foeId(p[1]); o.n=Integer.parseInt(p[2]); } else if(o.type==V){ o.arg=p[1].equals("RUIN")?World.T_RUIN:p[1].equals("CAMP")?World.T_CAMP:p[1].equals("FORT")?World.T_FORT:World.T_TOWN; o.n=1; } else if(o.type==C||o.type==M){ o.arg=Integer.parseInt(p[1]); o.n=Integer.parseInt(p[2]); } else { o.n=Integer.parseInt(p[1]); } r[i]=o; } return r; }
    static {
        for(String s:NPC_DATA){ String[] f=s.split("\\|"); Npc n=new Npc(); n.id=f[0]; n.name=f[1]; n.title=f[2]; n.rmin=Integer.parseInt(f[3]); n.rmax=Integer.parseInt(f[4]); n.types=new int[f[5].length()]; for(int i=0;i<n.types.length;i++) n.types[i]=f[5].charAt(i)=='T'?World.T_TOWN:World.T_VILLAGE; n.greet=f[6]; n.wander=f.length>7&&f[7].equals("W"); NPCS.add(n); NBY.put(n.id,n); }
        for(String s:HERO_DATA){ String[] f=s.split("\\|"); Hero h=new Hero(); h.id=f[0]; h.name=f[1]; h.title=f[2]; h.cls=Integer.parseInt(f[3]); h.passive=Integer.parseInt(f[4]); h.weapon=f[5]; h.blurb=f[6]; h.personal=f[7]; HEROES.add(h); HBY.put(h.id,h); if(NBY.containsKey(h.id)) NBY.get(h.id).hero=h.id; }
        for(String s:QUEST_DATA){ String[] f=s.split("\\|"); Q q=new Q(); q.id=f[0]; q.npc=f[1]; q.title=f[2]; q.minLv=Integer.parseInt(f[3]); q.prev=f[4].isEmpty()?null:f[4];
            String w=f[5]; if(w.equals("player")) q.who=WHO_PLAYER; else if(w.startsWith("hero:")){ q.who=WHO_HERO; q.whoArg=w.substring(5); } else if(w.startsWith("cls:")){ q.who=WHO_CLASS; q.whoArg=w.substring(4); } else q.who=WHO_ANY;
            q.objs=parseObjs(f[6]);
            q.reward=f[7]; q.offer=f[8]; q.done=f[9]; QUESTS.add(q); QBY.put(q.id,q); }
    }
    // ---------- state ----------
    public static final class Active { public Q q; public int[] prog,last; public String tid; public float tx,tz; }
    public final LinkedHashMap<String,Active> act=new LinkedHashMap<>(); public final HashSet<String> done=new HashSet<>(),unlocked=new HashSet<>(),joined=new HashSet<>();
    final HashMap<String,World.Poi> homes=new HashMap<>(); float pollT;

    // ---------- placement ----------
    ArrayList<World.Poi> cands(Npc n){ ArrayList<World.Poi> c=new ArrayList<>(); for(int rx=-n.rmax;rx<=n.rmax;rx++) for(int rz=-n.rmax;rz<=n.rmax;rz++){ int r=Math.max(Math.abs(rx),Math.abs(rz)); if(r<n.rmin||r>n.rmax) continue; World.Poi q=g.world.poiOfRegion(rx,rz); if(q==null||q.id==null) continue; boolean ok=false; for(int t:n.types) if(q.type==t) ok=true; if(ok) c.add(q); } return c; }
    final HashMap<String,Integer> hbk=new HashMap<>();
    boolean hasActive(Npc n){ for(Active a:act.values()) if(a.q.npc.equals(n.id)) return true; return false; }
    public World.Poi home(Npc n){ World.Poi p=homes.get(n.id);
        if(n.wander){ int b=(int)(g.time/960f); Integer ob=hbk.get(n.id); if(p!=null&&((ob!=null&&ob==b)||hasActive(n))) return p; ArrayList<World.Poi> c=cands(n); if(!c.isEmpty()){ int idx=(int)Defs.mod(n.id.hashCode()*31L+b*7919L+g.world.seed,(long)c.size()); World.Poi q=c.get(idx); if(q==p&&c.size()>1) q=c.get((idx+1)%c.size()); p=q; homes.put(n.id,p); hbk.put(n.id,b); } return p; }
        if(p!=null) return p; ArrayList<World.Poi> c=cands(n);
        if(c.isEmpty()){ p=g.world.nearestPoi(0,0,4000); } else { int best=Integer.MAX_VALUE; int start=Math.abs((int)((n.id.hashCode()*31L+g.world.seed)%c.size())); for(int k=0;k<c.size();k++){ World.Poi q=c.get((start+k)%c.size()); int cnt=0; for(World.Poi o:homes.values()) if(o==q) cnt++; if(cnt<best){ best=cnt; p=q; if(cnt==0) break; } } }
        if(p!=null) homes.put(n.id,p); return p; }
    // ---------- 3D figures and map markers ----------
    static final String CLS_MAP="marta:8,silas:4,ottilie:8,agnes:8,thorn:9,ilsa:3,gunnar:7,perrin:4,wulfric:13,tobias:12,pip:0,brenna:8,aldric:13,vesna:10,oswin:3,ketil:12,dagny:7,salla:9,gravedigger:6,isolde:5,nettle:14,tam:0,theo:3,maren:8,nadir:18,hob:17,mirel:4,bram:1,corvin:1,ysolde:14,gorm:7,fenn:11,oda:9,varric:1,lenka:9,quill:12,mord:4";
    final HashMap<String,Game.Unit> figs=new HashMap<>();
    public int figCls(Npc n){ if(n.res){ Townsfolk.Arch a=Townsfolk.ABY.get(n.arch); return a==null?1:Integer.parseInt(Townsfolk.GROUP[a.group].split(",")[0]); } if(n.hero!=null) return HBY.get(n.hero).cls; for(String t:CLS_MAP.split(",")){ String[] k=t.split(":"); if(k[0].equals(n.id)) return Integer.parseInt(k[1]); } return 1; }
    /** standing townsfolk near (x,z), as unit-like figures that live outside g.units */
    public ArrayList<Game.Unit> figures(float x,float z,float r){ ArrayList<Game.Unit> l=new ArrayList<>(); for(Npc n:peopleNear(x,z,r)){ World.Poi p=homeOf(n); if(p==null) continue; Game.Unit u=figs.get(n.id); if(u==null){ u=g.makeHero(n.name,figCls(n),1); figs.put(n.id,u); figNpc.put(u,n); }
            int h=Math.abs(n.id.hashCode()); float a=(h%628)/100f, rad=7f+(h/7%60)/10f; u.x=p.x+(float)Math.cos(a)*rad; u.z=p.z+(float)Math.sin(a)*rad; u.y=g.world.height(u.x,u.z); u.mv=0; u.dead=false;
            float ax=g.active==null?0:g.active.x-u.x, az=g.active==null?0:g.active.z-u.z; u.face=(ax*ax+az*az<14*14)?(float)Math.atan2(ax,az):a+1.57f; l.add(u); } return l; }
    final IdentityHashMap<Game.Unit,Npc> figNpc=new IdentityHashMap<>(); public Npc npcOf(Game.Unit u){ return figNpc.get(u); }
    /** 0 none, 1 has a quest to offer, 2 something ready to hand in */
    public int npcMark(Npc n){ int m=0; for(Q q:questsOf(n)){ Active a=act.get(q.id); if(a!=null&&complete(a)) return 2; if(state(q)==0&&acceptBlock(q)==null) m=1; } if(n.hero!=null&&canAsk(HBY.get(n.hero))) m=1; return m; }
    float mkT; ArrayList<float[]> mk=new ArrayList<>();
    /** Atlas markers: {x,z,kind} kind 1 offer, 2 hand in, 3 destination */
    public ArrayList<float[]> markers(){ return mk; }
    void rebuildMarkers(){ ArrayList<float[]> l=new ArrayList<>(); HashSet<String> seen=new HashSet<>(); ArrayList<Npc> all=new ArrayList<>(); for(Npc n:NPCS) if(!(n.hero!=null&&joined.contains(n.hero))) all.add(n); if(g.active!=null) all.addAll(peopleNear(g.active.x,g.active.z,700f)); for(String id:town.persist){ ArrayList<Npc> r=town.byPoi.get(id); if(r!=null) all.addAll(r); } for(Npc n:all){ if(!seen.add(n.id)) continue; World.Poi p=homeOf(n); if(p==null) continue; int m=npcMark(n); if(m>0) l.add(new float[]{p.x,p.z,m}); } for(Active a:act.values()) if(a.tid!=null) l.add(new float[]{a.tx,a.tz,3}); mk=l; }
    public ArrayList<Npc> npcsAt(World.Poi p){ ArrayList<Npc> l=new ArrayList<>(); if(p==null) return l; for(Npc n:NPCS){ if(n.hero!=null&&joined.contains(n.hero)) continue; if(home(n)==p||(home(n)!=null&&home(n).id.equals(p.id))) l.add(n); } l.addAll(town.residentsAt(p)); return l; }
    /** every named person within r of (x,z): the fixed cast plus townsfolk of nearby settlements */
    ArrayList<Npc> peopleNear(float x,float z,float r){ ArrayList<Npc> l=new ArrayList<>(); for(Npc n:NPCS){ if(n.hero!=null&&joined.contains(n.hero)) continue; World.Poi p=home(n); if(p==null) continue; float dx=p.x-x,dz=p.z-z; if(dx*dx+dz*dz<=r*r) l.add(n); } int span=(int)Math.ceil(r/World.REG)+1; int cx=World.floorDiv(x,World.REG),cz=World.floorDiv(z,World.REG); for(int i=cx-span;i<=cx+span;i++) for(int j=cz-span;j<=cz+span;j++){ World.Poi p=g.world.poiOfRegion(i,j); if(p==null||p.id==null) continue; float dx=p.x-x,dz=p.z-z; if(dx*dx+dz*dz>r*r) continue; l.addAll(town.residentsAt(p)); } return l; }
    /** something here is ready: a quest to turn in or accept, or a companion to invite */
    public boolean attention(World.Poi p){ for(Npc n:npcsAt(p)){ for(Q q:questsOf(n)){ Active a=act.get(q.id); if(a!=null&&complete(a)) return true; if(state(q)==0&&acceptBlock(q)==null) return true; } if(n.hero!=null&&canAsk(HBY.get(n.hero))) return true; } return false; }
    public World.Poi poiById(String id){ return g.findPoi(id); }
    // ---------- eligibility ----------
    public boolean classOk(String list,int cls){ for(String s:list.split(",")) if(Integer.parseInt(s.trim())==cls) return true; return false; }
    public boolean eligible(Q q){ Game.Unit a=g.active; if(a==null||a.dead||a.down) return false; switch(q.who){ case WHO_PLAYER: return !g.roster.isEmpty()&&a==g.roster.get(0); case WHO_HERO: return a.name.equals(q.whoArg); case WHO_CLASS: return classOk(q.whoArg,a.cls); default: return true; } }
    public String whoText(Q q){ switch(q.who){ case WHO_PLAYER: return "Player only"; case WHO_HERO: return q.whoArg+" only"; case WHO_CLASS: { StringBuilder b=new StringBuilder(); for(String s:q.whoArg.split(",")){ if(b.length()>0) b.append("/"); b.append(Defs.CLASS[Integer.parseInt(s.trim())].name); } return "Class: "+b; } default: return "Anyone in your party"; } }
    String partyBlock(Q q){ if(q.who==WHO_HERO){ for(Game.Unit h:g.roster) if(h.name.equals(q.whoArg)) return null; return q.whoArg+" must be in your party"; } if(q.who==WHO_CLASS){ for(Game.Unit h:g.roster) if(classOk(q.whoArg,h.cls)) return null; return "Needs a "+whoText(q).substring(7).replace("/"," or ")+" in your party"; } return null; }
    // ---------- quest flow ----------
    public int doneCount(){ int n=0; for(String d:done) if(!d.startsWith("flag:")) n++; return n; }
    public int state(Q q){ return done.contains(q.id)?2:act.containsKey(q.id)?1:0; }
    public String acceptBlock(Q q){ if(state(q)!=0) return "Already "+(state(q)==2?"done":"under way"); if(q.prev!=null&&!done.contains(q.prev)) return "Finish the earlier task first"; if(g.active==null||g.active.level<q.minLv) return "Needs level "+q.minLv; if(act.size()>=8) return "Your journal is full (8)"; if(q.npc.startsWith("@")&&!joinedHero(q.npc.substring(1))) return "Companion not with you"; return partyBlock(q); }
    boolean joinedHero(String id){ Hero h=HBY.get(id); if(h==null) return false; for(Game.Unit u:g.roster) if(u.name.equals(h.name)) return true; return false; }
    public boolean accept(Q q){ if(acceptBlock(q)!=null) return false; Active a=new Active(); a.q=q; a.prog=new int[q.objs.length]; a.last=new int[q.objs.length]; for(int i=0;i<q.objs.length;i++){ a.last[i]=stat(q.objs[i]); if(q.objs[i].type==V){ pickTarget(a,i); } } act.put(q.id,a); g.say("Quest: "+q.title+(q.who!=WHO_ANY?" ("+whoText(q)+")":"")); g.snd(Sfx.CLICK,g.active.x,g.active.z); return true; }
    void pickTarget(Active a,int i){ Obj o=a.q.objs[i]; Npc n=npcById(a.q.npc); World.Poi h=n==null?null:homeOf(n); float ox=h!=null?h.x:g.active.x,oz=h!=null?h.z:g.active.z; if(a.q.npc.startsWith("@")){ ox=g.active.x; oz=g.active.z; } int crx=World.floorDiv(ox,World.REG),crz=World.floorDiv(oz,World.REG); ArrayList<World.Poi> c=new ArrayList<>(),far=new ArrayList<>();
        for(int dx=-6;dx<=6;dx++) for(int dz=-6;dz<=6;dz++){ World.Poi q=g.world.poiOfRegion(crx+dx,crz+dz); if(q==null||q.id==null||q.type!=o.arg) continue; float d=(float)Math.hypot(q.x-ox,q.z-oz); if(d>=100f&&d<=900f) c.add(q); else if(d>=100f) far.add(q); }
        if(c.isEmpty()) c=far; if(c.isEmpty()){ World.Poi q=g.world.nearestPoi(ox,oz,3000); if(q!=null) c.add(q); } if(c.isEmpty()) return; World.Poi t=c.get(Math.abs(a.q.id.hashCode()%c.size())); a.tid=t.id; a.tx=t.x; a.tz=t.z; }
    public boolean abandon(String id){ return act.remove(id)!=null; }
    int stat(Obj o){ switch(o.type){ case H: return g.hunted; case F: return g.fished; case A: return g.arenaWins; case N: return g.sea.shipsSunk; case D: return g.delves; default: return 0; } }
    int have(Obj o){ switch(o.type){ case M: return (int)g.mat[o.arg]; case GD: return g.gold; case O: return g.owned.size(); default: return 0; } }
    public int progress(Active a,int i){ Obj o=a.q.objs[i]; if(o.type==M||o.type==GD||o.type==O) return Math.min(o.n,have(o)); return Math.min(o.n,a.prog[i]); }
    public boolean complete(Active a){ for(int i=0;i<a.q.objs.length;i++) if(progress(a,i)<a.q.objs[i].n) return false; return true; }
    public String objLine(Active a,int i){ Obj o=a.q.objs[i]; String s; switch(o.type){ case K: s="Slay "+o.n+" "+Defs.FOE[o.arg].name+"s"; break; case KA: s="Defeat "+o.n+" enemies"; break; case KB: s="Slay "+o.n+" great beast"+(o.n>1?"s":"")+" or chieftain"+(o.n>1?"s":""); break; case V: { World.Poi t=a.tid==null?null:poiById(a.tid); s="Reach "+(t!=null?t.name:"the "+World.TYPE_NAME[o.arg].toLowerCase())+(t!=null?" "+where(t.x,t.z):""); break; } case C: s=(o.arg==1?"Clear ":"Conquer ")+o.n+(o.arg==1?" lair":" stronghold")+(o.n>1?"s":""); break; case M: s="Bring "+o.n+" "+Game.MAT_NAME[o.arg].toLowerCase(); break; case GD: s="Pay "+o.n+" gold"; break; case H: s="Hunt "+o.n+" wild beasts"; break; case F: s="Catch "+o.n+" fish"; break; case S: s="Cast "+o.n+" Rune or Tech abilities"; break; case A: s="Win "+o.n+" arena round"+(o.n>1?"s":""); break; case N: s="Sink "+o.n+" ships"; break; case D: s="Delve "+o.n+" ruin"+(o.n>1?"s":"")+" to the bottom"; break; case O: s="Hold "+o.n+" settlement"+(o.n>1?"s":""); break; case T: s="Walk through "+o.n+" different kinds of land"; break; case I: s="Infiltrate "+o.n+" garrison"+(o.n>1?"s":""); break; default: s="Craft "+o.n+" Rune or Tech devices"; }
        return s+" ("+progress(a,i)+"/"+o.n+")"; }
    String where(float x,float z){ float dx=x-g.active.x,dz=z-g.active.z; float d=(float)Math.sqrt(dx*dx+dz*dz); String[] c={"E","NE","N","NW","W","SW","S","SE"}; int k=(int)Math.round(Math.atan2(-dz,dx)/(Math.PI/4)); k=((k%8)+8)%8; return "— "+(int)d+" m "+c[k]; }
    public String trackLine(){ for(Active a:act.values()){ for(int i=0;i<a.q.objs.length;i++) if(progress(a,i)<a.q.objs[i].n) return a.q.title+": "+objLine(a,i); return a.q.title+": return to turn it in"; } return ""; }
    public int rewardGold(Q q,int lv){ for(String t:q.reward.split(" ")) if(t.startsWith("g")&&t.length()>1&&Character.isDigit(t.charAt(1))) return Integer.parseInt(t.substring(1))*(40+10*lv); return 0; }
    public String rewardText(Q q){ StringBuilder b=new StringBuilder(); int lv=g.active==null?1:g.active.level; for(String t:q.reward.split(" ")){ char c=t.charAt(0); String r=null; if(c=='g'&&t.length()>1) r=rewardGold(q,lv)+" gold"; else if(c=='x') r=Integer.parseInt(t.substring(1))*(20+8*lv)+" xp"; else if(c=='i') r=(Integer.parseInt(t.substring(1))>=4?"epic":"fine")+" gear"; else if(c=='m') r=t.substring(1).split(":")[1]+" "+Game.MAT_NAME[Integer.parseInt(t.substring(1).split(":")[0])].toLowerCase(); else if(c=='t') r="a Rune/Tech tome"; else if(c=='s'&&t.length()==1) r="a skill point"; else if(c=='p') r=t.substring(1)+" potions"; else if(c=='h'){ Hero h=HBY.get(t.substring(1)); if(h!=null) r=h.name+" will join you"; } else if(c=='d') r="honour"; else if(c=='r') r="the relic "+Relics.name(Integer.parseInt(t.substring(1))); if(r!=null){ if(b.length()>0) b.append(", "); b.append(r); } } return b.toString(); }
    float lgT;
    void legacyTick(float dt){ g.beasts.tick(dt); g.necro.tick(dt); g.alch.tick(dt); g.court.tick(dt); g.intrigue.tick(dt); g.bonds.tick(dt); g.trials.tick(dt); g.champs.tick(dt); g.camp.tick(dt); g.treasure.tick(dt); g.destiny.tick(dt); g.jobs.tick(dt); g.live.tick(dt); g.exped.tick(dt); g.feats.tick(dt); g.nemesis.tick(dt); g.townEvents.tick(dt); g.faith.tick(dt); g.justice.tick(dt); g.creed.tick(dt); legacy.ilsaTick(dt); lgT+=dt; if(lgT<0.5f) return; float s=lgT; lgT=0f; float rg=legacy.sum("regen"); if(rg>0f) for(Game.Unit u:g.roster) if(!u.dead&&!u.down&&u.hp<u.maxhp) u.hp=Math.min(u.maxhp,u.hp+u.maxhp*rg*s); float lv=legacy.sum("loy"); if(lv!=0f) for(Game.Own o:g.owned.values()){ o.loy=lv>0?Math.min(100f,o.loy+lv*s):Math.max(45f,o.loy+lv*s); } }
    public boolean turnIn(String id){ return turnIn(id,-1); }
    /** permanent changes to the world: B terraforms the region, L replaces the realm's lord (0 friendly, 1 hostile), M gives the settlement a boon */
    void worldEffect(String qid,char kind,int v){ Q q=qby(qid); Npc n=q==null?null:npcById(q.npc); World.Poi p=n==null?null:home(n); if(p==null) return; String where=p.name==null?"the land":p.name;
        if(kind=='B'){ if(v<0||v>=Wonders.BIOMES.length) return; int rx=Wonders.rx(p),rz=Wonders.rz(p); g.world.setTerra(rx,rz,Wonders.BIOMES[v]); g.wonders.dirtyRegion(rx,rz); g.fx(2,p.x,g.world.height(p.x,p.z)+0.3f,p.z,0,0,30f,2f,0x80e0a0); g.chronicle("The land around "+where+" was remade by your deeds."); }
        else if(kind=='L'){ int r=Math.max(0,Math.min(Defs.REALM.length-1,g.realmOf(p))); String old=g.lordName(r); g.lordEpoch[r]++; g.initRelations(); g.initPowers(); g.lordPower[r]=1f; if(v==0){ g.rel[r]=Math.min(100,g.rel[r]+25); if(g.stance[r]==Game.ST_WAR) g.stance[r]=Game.ST_NEUTRAL; } else { g.rel[r]=Math.max(-100,g.rel[r]-30); g.lordPower[r]=0.7f; } String nl=g.lordName(r); g.say("A new ruler takes the throne of "+Defs.REALM[r]+": "+nl+"."); g.chronicle(old+" of "+Defs.REALM[r]+" fell; "+nl+" rules now."); }
        else if(kind=='Z'){ World.Poi best=null; float bd=700f*700f; for(int i=-3;i<=3;i++) for(int j=-3;j<=3;j++){ World.Poi q2=g.world.poiOfRegion(Wonders.rx(p)+i,Wonders.rz(p)+j); if(q2==null||q2.id==null||q2.name==null||g.cleared.contains(q2.id)||g.owned.containsKey(q2.id)) continue; if(q2.type!=World.T_CAMP&&q2.type!=World.T_RUIN&&q2.type!=World.T_FORT) continue; float d=Game.dist2xz(p.x,p.z,q2.x,q2.z); if(d<bd){ bd=d; best=q2; } }
            if(best==null){ g.say("Nothing hostile remains nearby to destroy."); return; } g.cleared.add(best.id); g.hostile.remove(best.id); g.fx(2,best.x,g.world.height(best.x,best.z)+0.3f,best.z,0,0,30f,2f,0xff8040); g.say(best.name+" is destroyed for good."); g.chronicle(best.name+" was razed and will never rise again."); }
        else if(kind=='R'){ if(g.owned.containsKey(p.id)){ g.say(p.name+" is already yours; the pledge changes nothing."); return; } int cur=g.realmOf(p); g.initRelations(); int pick=-1; for(int r=0;r<Defs.REALM.length;r++){ if(r==cur) continue; if(pick<0||(v==0?g.rel[r]>g.rel[pick]:g.rel[r]<g.rel[pick])) pick=r; } if(pick<0) return; g.lordHeld.put(p.id,pick); g.lordUnrest.put(p.id,240f); g.rel[pick]=Math.min(100,g.rel[pick]+25); if(g.stance[pick]==Game.ST_WAR&&g.rel[pick]>=0) g.stance[pick]=Game.ST_NEUTRAL; g.say(p.name+" pledges itself to "+Defs.REALM[pick]+"."); g.chronicle(p.name+" swore itself to "+Defs.REALM[pick]+"."); }
        else if(kind=='M'){ if(v<=0||v>=Game.BOON_NAME.length) return; g.boons.put(p.id,v); g.say(where+" is changed forever: "+Game.BOON_NAME[v]+" ("+Game.BOON_DESC[v]+")."); g.chronicle(where+" gained "+Game.BOON_NAME[v]+"."); } }
    void applyChoice(String q,int c){ String[] f=choiceOf(q); if(f==null||c<0||c>1) return; String eff=f[2+c*3], txt=f[3+c*3]; for(String t:eff.split(",")){ if(t.charAt(0)=='F'){ done.add("flag:"+t.substring(1)); continue; } int v=Integer.parseInt(t.substring(1)); switch(t.charAt(0)){ case 'B': case 'L': case 'M': case 'Z': case 'R': worldEffect(q,t.charAt(0),v); break; case 'D': g.deed(v,(v>0?"Chose kindly: ":"Chose coldly: ")+qby(q).title); break; case 'G': g.gold=Math.max(0,g.gold+v); break; case 'X': g.addXpPublic(g.active,(long)v*(20+8*g.active.level)); break; case 'P': g.potions+=v; break; } } g.say(txt); }
    public boolean turnIn(String id,int choice){ Active a=act.get(id); if(a==null||!complete(a)) return false; Q q=a.q; for(Obj o:q.objs){ if(o.type==M) g.mat[o.arg]=Math.max(0,g.mat[o.arg]-o.n); else if(o.type==GD) g.gold-=o.n; }
        act.remove(id); done.add(id); int lv=g.active.level; Game.Unit who=g.active;
        for(String t:q.reward.split(" ")){ char c=t.charAt(0); try{ if(c=='g'&&t.length()>1) g.gold+=rewardGold(q,lv); else if(c=='x') g.addXpPublic(who,(long)Integer.parseInt(t.substring(1))*(20+8*lv)); else if(c=='i'){ g.giveItem(Item.gen(g.rng,lv+2,g.rng.nextInt(5),Integer.parseInt(t.substring(1)))); } else if(c=='m'){ String[] p=t.substring(1).split(":"); g.mat[Integer.parseInt(p[0])]+=Integer.parseInt(p[1]); } else if(c=='t') g.lore.grantTome(Math.min(4,1+lv/8),"tome"); else if(c=='s'&&t.length()==1) g.awardSkillPoint(who,"quest: "+q.title); else if(c=='p') g.potions+=Integer.parseInt(t.substring(1)); else if(c=='h'){ unlocked.add(t.substring(1)); } else if(c=='d') g.deed(Integer.parseInt(t.substring(1)),"Kept a promise"); else if(c=='r') g.giveRelic(Integer.parseInt(t.substring(1)),lv); }catch(Exception e){} }
        g.fx(1,who.x,who.y,who.z,0,0,5f,1.4f,0xffd040); g.snd(Sfx.FANFARE,who.x,who.y); g.say("Quest complete: "+q.title+"! "+q.done); applyChoice(q.id,choice); return true; }
    // ---------- heroes ----------
    public boolean canAsk(Hero h){ return unlocked.contains(h.id)&&!joined.contains(h.id); }
    public String joinBlock(Hero h){ if(!canAsk(h)) return "Not ready"; if(g.roster.size()>=8) return "Your roster is full"; return null; }
    public boolean join(Hero h){ if(joinBlock(h)!=null) return false; int lv=5; for(Game.Unit u:g.roster) lv=Math.max(lv,u.level-1); Game.Unit u=g.makeHero(h.name,h.cls,lv); u.uniq=h.passive; u.x=g.active.x+1; u.z=g.active.z+1; u.y=g.world.height(u.x,u.z);
        Item w=null; for(int i=0;i<80;i++){ w=Item.gen(g.rng,lv+6,0,5); if(w.wtype==Defs.CLASS[h.cls].pref) break; } w.name=h.weapon; w.rarity=5; w.power*=1.2f; w.value*=3; u.gear[0]=w; u.maxhp=g.computeMaxHp(u); u.hp=u.maxhp;
        gearRelics(u,h); g.roster.add(u); g.addToTeam(g.active.team,u); g.addUnit(u); joined.add(h.id); g.say(h.name+", "+h.title+", joins your company! "+PASSIVE[h.passive]+"."); g.snd(Sfx.FANFARE,g.active.x,g.active.z); g.fx(1,u.x,u.y,u.z,0,0,5f,1.4f,0xffd040); return true; }
    void gearRelics(Game.Unit u,Hero h){ int[][] r,t; switch(h.id){ case "pip": r=new int[][]{}; t=new int[][]{{1,2},{7,2}}; break; case "aldric": r=new int[][]{{10,3},{3,2}}; t=new int[][]{}; break; case "vesna": r=new int[][]{{5,4},{15,3},{19,3},{7,2}}; t=new int[][]{}; break; case "maren": r=new int[][]{{4,4},{12,3},{10,2}}; t=new int[][]{}; break; case "ketil": r=new int[][]{{2,2},{12,2}}; t=new int[][]{{1,2}}; break; case "dagny": r=new int[][]{{15,3},{0,2}}; t=new int[][]{}; break; case "nadir": r=new int[][]{{5,3}}; t=new int[][]{{8,3},{7,2}}; break; default: r=new int[][]{{18,3},{3,2}}; t=new int[][]{}; }
        for(int[] x:r) g.lore.equip(u,g.lore.give(0,x[0],x[1]),-1); for(int[] x:t) g.lore.equip(u,g.lore.give(1,x[0],x[1]),-1); }
    // ---------- passives ----------
    boolean anyPassive(int p){ for(Game.Unit u:g.roster) if(u.uniq==p&&!u.dead&&!u.down) return true; return false; }
    /** applied to every hit: bonus and mitigation, plus bloodthirst and thorns */
    public float hit(Game.Unit src,Game.Unit t,float dmg){ if(dmg<=0f) return dmg; dmg=g.creed.hit(src,t,dmg); if(src!=null&&src.kind!=2&&t!=null&&t.kind==2){ dmg*=legacy.mul("dealt"); if(src.kind==1) dmg*=legacy.mul("soldier"); } if(t!=null&&t.kind!=2){ dmg*=legacy.mul("taken"); if(src!=null&&src.kind==2&&(src.cls==Defs.SKELETON||src.cls==Defs.WRAITH)) dmg*=legacy.mul("undead"); } if(src!=null&&src.kind==0){ if(src.uniq==P_CRIT) dmg*=1.25f; if(src.uniq==P_VAMP&&t.kind==2){ src.hp=Math.min(src.maxhp,src.hp+dmg*0.08f); } }
        if(t!=null&&t.kind==0){ if(t.uniq==P_WARD) dmg*=0.78f; if(t.uniq==P_THORN&&src!=null&&src.kind==2&&!src.dead&&src!=t){ src.hp-=dmg*0.15f; if(src.hp<1f) src.hp=1f; } } return dmg; }
    public float manaMul(Game.Unit u){ return (u!=null&&u.uniq==P_MANA?1.6f:1f)*legacy.mul("mana"); }
    // ---------- events ----------
    public void onKill(Game.Unit killer,Game.Unit t){ if(g.active==null) return; g.creed.onKill(killer); g.faith.onKill(killer,t); if(t!=null&&t.kind==2&&killer!=null&&killer.kind!=2){ float gp=legacy.sum("gpk"); if(gp>0f) g.gold+=Math.max(1,Math.round(gp*t.level)); float fd=legacy.sum("food"); if(fd>0f&&t.prey()) g.mat[0]+=fd; } if(anyPassive(P_GOLD)) g.gold+=Math.max(1,Math.round((2+t.level*1.5f)*0.5f)); if(anyPassive(P_XP)) g.addXpPublic(g.active,(long)Math.max(1,t.level*2));
        if(act.isEmpty()||Game.dist2xz(g.active.x,g.active.z,t.x,t.z)>90f*90f) return; for(Active a:act.values()){ if(!eligible(a.q)) continue; for(int i=0;i<a.q.objs.length;i++){ Obj o=a.q.objs[i]; boolean hit=(o.type==K&&t.cls==o.arg)||o.type==KA||(o.type==KB&&t.boss); if(hit&&a.prog[i]<o.n) bump(a,i,1); } } }
    public void onConquer(boolean lair){ float cq=legacy.sum("conq"); if(cq>0f&&g.active!=null) g.gold+=Math.round(cq*g.active.level); for(Active a:act.values()){ if(!eligible(a.q)) continue; for(int i=0;i<a.q.objs.length;i++){ Obj o=a.q.objs[i]; if(o.type==C&&(o.arg==0||lair)&&a.prog[i]<o.n) bump(a,i,1); } } }
    public void onCast(Game.Unit u){ if(u!=g.active) return; counter(S); } public void onCraft(){ counter(W); } public void onInfil(){ counter(I); }
    public void onTerrain(int nb){ for(Active a:act.values()){ if(!eligible(a.q)) continue; for(int i=0;i<a.q.objs.length;i++){ Obj o=a.q.objs[i]; if(o.type!=T||a.prog[i]>=o.n) continue; int bit=1<<nb; if((a.last[i]&bit)==0){ a.last[i]|=bit; bump(a,i,1); } } } }
    void counter(int type){ for(Active a:act.values()){ if(!eligible(a.q)) continue; for(int i=0;i<a.q.objs.length;i++) if(a.q.objs[i].type==type&&a.prog[i]<a.q.objs[i].n) bump(a,i,1); } }
    void bump(Active a,int i,int n){ a.prog[i]=Math.min(a.q.objs[i].n,a.prog[i]+n); if(complete(a)) g.say(a.q.title+": ready to turn in!"); else if(a.prog[i]>=a.q.objs[i].n||a.prog[i]%3==0) g.say(a.q.title+": "+objLine(a,i)); }
    /** polled twice a second: stat deltas, destinations, regeneration */
    public void tick(float dt){ if(g.active==null) return; town.tick(dt); legacyTick(dt); for(Game.Unit u:g.roster){ if(u.uniq==P_REGEN&&!u.dead&&!u.down&&u.hp<u.maxhp) u.hp=Math.min(u.maxhp,u.hp+u.maxhp*0.012f*dt); }
        mkT-=dt; if(mkT<=0f){ mkT=1.5f; rebuildMarkers(); } pollT-=dt; if(pollT>0f) return; pollT=0.5f; for(Active a:new ArrayList<>(act.values())){ boolean el=eligible(a.q); for(int i=0;i<a.q.objs.length;i++){ Obj o=a.q.objs[i]; int t=o.type; if(t==H||t==F||t==A||t==N||t==D){ int s=stat(o); if(el&&s>a.last[i]&&a.prog[i]<o.n) bump(a,i,s-a.last[i]); a.last[i]=s; } else if(t==V&&el&&a.tid!=null&&a.prog[i]<o.n&&Game.dist2xz(g.active.x,g.active.z,a.tx,a.tz)<30f*30f) bump(a,i,1); } } }
    // ---------- save ----------
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ o.put("done",new JSONArray(done)); o.put("unl",new JSONArray(unlocked)); o.put("join",new JSONArray(joined)); JSONArray aa=new JSONArray(); for(Active a:act.values()){ JSONObject j=new JSONObject(); j.put("id",a.q.id); j.put("p",new JSONArray(a.prog)); j.put("l",new JSONArray(a.last)); if(a.tid!=null){ j.put("t",a.tid); j.put("x",(double)a.tx); j.put("z",(double)a.tz); } aa.put(j); } o.put("act",aa); o.put("town",town.save()); }catch(Exception e){} return o; }
    public void load(JSONObject o){ done.clear(); unlocked.clear(); joined.clear(); act.clear(); town.byPoi.clear(); town.byId.clear(); town.persist.clear(); town.counter.clear(); town.qcache.clear(); town.uniqueHost.clear(); if(o==null) return; town.load(o.optJSONObject("town")); try{ JSONArray d=o.optJSONArray("done"); if(d!=null) for(int i=0;i<d.length();i++) done.add(d.getString(i)); d=o.optJSONArray("unl"); if(d!=null) for(int i=0;i<d.length();i++) unlocked.add(d.getString(i)); d=o.optJSONArray("join"); if(d!=null) for(int i=0;i<d.length();i++) joined.add(d.getString(i));
        JSONArray aa=o.optJSONArray("act"); if(aa!=null) for(int i=0;i<aa.length();i++){ JSONObject j=aa.getJSONObject(i); Q q=qby(j.getString("id")); if(q==null) continue; Active a=new Active(); a.q=q; a.prog=new int[q.objs.length]; a.last=new int[q.objs.length]; JSONArray p=j.optJSONArray("p"),l=j.optJSONArray("l"); for(int k=0;k<q.objs.length;k++){ if(p!=null&&k<p.length()) a.prog[k]=p.getInt(k); if(l!=null&&k<l.length()) a.last[k]=l.getInt(k); } a.tid=j.optString("t",null); a.tx=(float)j.optDouble("x",0); a.tz=(float)j.optDouble("z",0); act.put(q.id,a); } }catch(Exception e){} }
}
