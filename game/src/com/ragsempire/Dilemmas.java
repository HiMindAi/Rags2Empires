package com.ragsempire;
/** Data for the data-driven moral dilemmas (ids 7 and up; ids 0-6 are the hand-coded originals in Morality/Game).
 *  Effects are a ';'-separated list of ops, see Game.applyFx. %R = realm name, %L = that realm's lord. */
final class Dilemmas {
    private Dilemmas(){}
    static final int FIRST=7;
    // cond: 6 roadside (hero level>=2), 0 always, 1 owns a settlement, 3 crowned, 4 hero level>=5.  rand=false: only reached through a scheduled follow-up.
    static final Object[][] NEW={
        /*7*/ {"The Plague Ship","A merchant ship from %R docks, its crew coughing and pale. The harbourmaster begs you to decide before the sickness spreads.",0,true,
            "Quarantine the ship","gold:-80;honor:3","Let them trade","gold:150;honor:-2;mod:plague@600","Burn the ship","honor:-6;rel:-20;loy:3"},
        /*8*/ {"The Orphans","A line of orphans trails behind a burned wagon, the last survivors of a raid on a border village.",0,true,
            "Build an orphanage","gold:-150;honor:4;flag:orphanage","Put them to work","gold:60;honor:-3;loy:-5","Turn them away","honor:-1"},
        /*9*/ {"The Envoy","%L of %R sends an envoy bearing gifts and a veiled threat. He wants an answer today.",0,true,
            "Receive him with honour","gold:-100;rel:25;honor:1","Insult him","rel:-30;honor:-1","Hold him hostage","gold:200;rel:-40;honor:-4;follow:10@900"},
        /*10*/ {"The Hostage's Family","The armies of %R gather on your border. The hostage's family demands blood, or gold.",0,false,
            "Pay compensation","gold:-200;rel:25;honor:2","Defy them","war;spawn:5;honor:1","Apologise publicly","honor:2;rel:10;loy:-3"},
        /*11*/ {"The Chief Returns","The bandit chief you spared walks into your camp with a dozen hard men, hat in hand.",0,false,
            "Hire his gang","soldiers:4","Send them to patrol the roads","mod:safe_roads@1200;honor:1","Arrest him","gold:120;honor:-3"},
        /*12*/ {"The Preacher","A wandering preacher draws crowds in the market, denouncing your rule and your taxes.",1,true,
            "Listen and reform","tax:-1;honor:3;loy:5","Silence him","honor:-4;loy:-4;follow:13@800","Ignore him","mod:unrest@500"},
        /*13*/ {"The Martyr's Followers","The silenced preacher's followers march on your hall, carrying his torn robe.",0,false,
            "Release him and apologise","honor:3;loy:8","Crack down","honor:-5;troops:-2;loy:-10;spawn:4","Pay them off","gold:-150;loy:3"},
        /*14*/ {"The Bridge Toll","A bandit gang holds the bridge on your trade road and offers you a cut of the tolls.",0,true,
            "Pay for safe passage","gold:-60;mod:safe_roads@900","Break the gang","spawn:5;honor:2;xp:20","Join the racket","gold:150;honor:-4;flag:thieves"},
        /*15*/ {"The Witch Trial","A frightened mob drags a herbalist to your hall, accusing her of witchcraft. She says nothing.",0,true,
            "Defend her","honor:3;loy:-3;flag:hermit;follow:16@700","Burn her","honor:-6;loy:4;mod:curse@600","Banish her","honor:-1"},
        /*16*/ {"The Hermit's Gift","The herbalist you saved returns from the wilds with a basket of remedies and a warning.",0,false,
            "Accept her remedies","potion:3;heal;mod:blessing@600","Ask her to stay as healer","flag:healer;honor:1","Ask her to curse your enemies","mod:fear@900;honor:-2"},
        /*17*/ {"The Deserters","A frightened captain and three soldiers are caught slipping away from their post at night.",1,true,
            "Pardon them","honor:2;troops:2","Hang the captain","honor:-3;mod:fear@900;troops:-1","Send them to the front","soldiers:3;honor:-1"},
        /*18*/ {"The Trade Dispute","Two merchant guilds, one local and one from %R, demand you rule on a bitter dispute.",1,true,
            "Side with the locals","loy:5;gold:60;rel:-10","Impose a fair settlement","honor:3;gold:-50","Tax both heavily","gold:180;honor:-3;mod:unrest@400"},
        /*19*/ {"The Duel","A drunk knight shoves through your guards and challenges you to a duel before the whole court.",0,true,
            "Accept the duel","hurt:25;xp:30;honor:1;item:2","Refuse politely","honor:-1","Have him arrested","gold:40;honor:-2"},
        /*20*/ {"The Refugees","Hundreds of ragged refugees from %R pile up at your gates, fleeing war.",1,true,
            "Open the gates","food:-20;honor:4;troops:2;mod:harvest@900","Turn them away","honor:-3","Conscript the strong","soldiers:4;honor:-5;loy:-6"},
        /*21*/ {"The Poisoned Well","Your garrison's well is poisoned. A suspect is caught, but the evidence is thin.",1,true,
            "Hold a fair trial","honor:2;loy:3","Punish the whole quarter","honor:-6;loy:-10;mod:fear@900","Pay informers to find the truth","gold:-70;honor:1;flag:informants"},
        /*22*/ {"The Warlord's Tithe","A scarred warlord rides up with fifty riders and demands a tithe in gold, or he will burn the farms.",4,true,
            "Pay the tithe","gold:-250","Refuse and fight","spawn:6;honor:1;xp:40","Bribe his lieutenants","gold:-120;honor:-1;mod:safe_roads@600"},
        /*23*/ {"The Fugitive Heir","A young heir of %R, fleeing a palace coup, begs for asylum in your court.",3,true,
            "Grant asylum","rel:-30;honor:4;follow:24@900","Hand her over","rel:25;honor:-4","Keep her as a hostage","gold:100;honor:-2;rel:-15"},
        /*24*/ {"The Heir's Gratitude","The heir you sheltered has retaken her throne in %R, and sends word.",0,false,
            "Ask for an alliance","ally;gold:150","Ask only for gold","gold:300","Ask nothing","honor:3;rel:30"},
        /*25*/ {"The Grain Hoarder","A rich grain merchant is hoarding stock while the poor starve.",0,true,
            "Seize and distribute it","food:30;honor:3;loy:6;rel:-5","Buy it at his price","gold:-150;food:60","Cut a deal","gold:120;honor:-2"},
        /*26*/ {"The Thieves' Guild","A hooded man offers you the Thieves' Guild's silent loyalty in exchange for looking away.",0,true,
            "Accept their coin","gold:200;honor:-4;flag:thieves","Crush them","spawn:5;honor:2;xp:25","Make them informants","honor:1;flag:informants"},
        /*27*/ {"The Wounded Beast","A great wounded beast limps into the village. The villagers are terrified.",0,true,
            "Tend its wounds","potion:-1;honor:3;xp:20;mod:blessing@600","Slay it","gold:50;item:2","Drive it off",""},
        /*28*/ {"The Corrupt Steward","Your steward has been skimming the treasury for months. The ledgers don't lie.",1,true,
            "Hang him","gold:100;honor:-3;loy:3","Fine and dismiss him","gold:60","Pardon him","honor:1;flag:steward"},
        /*29*/ {"The Beggar King","A filthy old man claims to be the lost king of this land and demands a place at your table.",0,true,
            "Seat him at your table","honor:2;food:-5","Mock and jail him","honor:-1;gold:20","Employ him as a spy","flag:informants"},
        /*30*/ {"The Harvest Feast","The harvest is in. The people expect a feast, and the steward wants to know how lavish.",1,true,
            "A lavish festival","gold:-120;mod:blessing@900;honor:1;loy:10","A modest feast","gold:-40;loy:4","Cancel it","loy:-6;honor:-1"},
        /*31*/ {"The Mercenaries","A company of battle-hardened mercenaries offers its swords at a bargain.",0,true,
            "Hire them","gold:-200;soldiers:5","Refuse","","Rob them","honor:-4;gold:150;spawn:5"},
        /*32*/ {"The Ancient Relic","Diggers uncover a gleaming relic in an old ruin. A priest, a merchant and a scholar all want it.",0,true,
            "Give it to the temple","honor:3;mod:blessing@900","Sell it","gold:300","Study it yourself","item:3;xp:40"},
        /*33*/ {"Prisoners of War","Your men have taken a dozen prisoners from %R. What is to be done with them?",0,true,
            "Ransom them","gold:150;rel:-5","Release them","honor:3;rel:10","Put them to labour","gold:100;honor:-5;loy:-5;rel:-15"},
        /*34*/ {"The Hanging Tree","A village mob demands to hang a 'traitor' without trial. The man is shouting that he is innocent.",0,true,
            "Demand a fair trial","honor:3","Let them hang him","honor:-4;loy:3","Pardon him outright","honor:1;loy:-2"},
        /*35*/ {"The Defector","A spymaster of %R steals into your camp at night, offering his network for a price - or for protection.",0,true,
            "Buy his network","gold:-150;net:25;honor:-1","Send him back in chains","rel:20;honor:2","Take his secrets, then silence him","intel:300;net:10;honor:-3"},
        /*36*/ {"The Double Agent","Your best informant in %R has begun sending suspiciously perfect reports. Someone is paying him more than you.",5,true,
            "Execute him","net:-20;honor:-2","Turn him back with gold","gold:-80;intel:300","Pay him double","gold:-120;net:20"},
        /*37*/ {"The Poisoned Cup","Your cupbearer is seized with a vial of poison stamped with the seal of %R.",3,true,
            "Torture him for names","intel:300;rel:-10;honor:-4","Quietly execute him","honor:-1","Denounce %R before your court","rel:-30;honor:2;loy:5"},
        /*38*/ {"The Forged Letters","Letters bearing your seal appear in %R, urging its people to rebel. Someone is framing you.",5,true,
            "Send envoys to explain","gold:-100;rel:15","Forge some of your own","gold:-80;rel:-15;intel:200","Do nothing","rel:-20"},
        /*39*/ {"The Dying Adventurer","A knight lies beside the road, bleeding out. He presses a battered pack into your hands and tries to speak.",6,true,
            "Tend his wounds","heal;honor:3;xp:30","Take the pack and go","item:3;honor:-3","Bury him with his sword","honor:2;xp:20;relic:35;map:40"},
        /*40*/ {"The Crossroads Gambler","A hooded stranger rattles a cup of knucklebones at a lonely crossroads. 'Care to wager, traveller?'",6,true,
            "Play for a purse","wager:55","Play for something stranger","wager:35;relic:15","Decline politely","honor:1"},
        /*41*/ {"The Highway Duel","A veteran swordsman blocks the road in full armour and demands a duel for the right to pass.",6,true,
            "Accept the duel","spawn:2;xp:60;honor:1","Pay the toll","gold:-90","Cut him down without a word","spawn:3;xp:40;honor:-3"},
        /*42*/ {"The Lost Child","A small child, separated from her village in the storm, begs you to take her home.",6,true,
            "Carry her home","honor:4;xp:30;gold:30","Give her coin and directions","gold:-20;honor:1","Walk on","honor:-2"},
        /*43*/ {"The Wandering Hermit","An old hermit offers to share what he has learned, if you share your bread.",6,true,
            "Share your food and listen","food:-5;xp:80;honor:1","Ask for a remedy","potion:1;mod:blessing@600","Rob him","gold:80;honor:-4"},
        /*44*/ {"The Fey Crossroads","Lights dance at a crossroads that was not there yesterday. A soft voice offers a wish in exchange for a memory.",6,true,
            "Wish for strength","mod:blessing@900;honor:-1","Wish for fortune","wager:60;relic:10","Walk away","honor:1"},
        /*45*/ {"The Abandoned Camp","A smouldering camp, packs strewn about, no owners in sight. They may return, or may not.",6,true,
            "Search it carefully","item:2;gold:60;map:35","Take everything and burn it","item:3;gold:100;honor:-2;map:15","Leave it be","honor:1"},
        /*46*/ {"The Peddler's Curse","A bankrupt peddler offers his last treasure, an old trinket he swears is cursed, and begs you to buy it.",6,true,
            "Buy it","gold:-120;relic:40","Pay him generously","gold:-250;honor:2;relic:75","Refuse","honor:0"},
        /*47*/ {"The Toll Bridge","A troll-sized man with a very small sign has declared himself the owner of the only bridge for a mile.",6,true,
            "Pay the toll","gold:-40","Haggle him down","gold:-15;xp:20","Throw him in the river","honor:-2;xp:30;spawn:2"},
        /*48*/ {"The Travelling Bard","A bard offers to sing your deeds across the realm for a modest fee, or a story worth singing.",6,true,
            "Pay his fee","gold:-60;honor:2;xp:50","Tell him of your battles","xp:40;honor:1","Silence him","honor:-3"},
        /*49*/ {"The Wounded Wolf","A great grey wolf, caught in a poacher's trap, watches you with wary yellow eyes.",6,true,
            "Free it","honor:3;xp:40;mod:blessing@600","Put it out of its misery","honor:0;xp:15","Take the pelt","gold:70;honor:-3"},
        /*50*/ {"The Buried Chest","A farmer swears his grandfather buried a chest at the foot of the old oak, and will give you half if you dig.",6,true,
            "Dig for it","map:70;gold:50","Pay him for the secret","gold:-30;map:100","Ignore the tale","honor:0"},
        /*51*/ {"The Hungry Village","A village at the roadside has had no harvest. Gaunt faces watch your pack.",6,true,
            "Share your food","food:-10;honor:4;xp:40","Sell them grain at a fair price","food:-10;gold:60;honor:1","Say nothing and pass","honor:-2"},
        /*52*/ {"The Lonely Shrine","A mossy shrine stands in a clearing, its offering bowl empty.",6,true,
            "Leave a coin","gold:-20;mod:blessing@500;honor:1","Pray for guidance","xp:60","Steal from the bowl","gold:40;honor:-3"},
        /*53*/ {"The Rival Adventurer","A cocky young adventurer insists you share the same dungeon map, and the same glory.",6,true,
            "Share the map","map:60;honor:2;xp:30","Race him to it","spawn:2;xp:50","Rob him in the night","map:100;honor:-4"},
        /*54*/ {"The Strange Egg","A mottled egg the size of a melon sits in a nest of scorched grass. It is warm.",6,true,
            "Take it to a hatchery","gold:150;relic:12","Sell it to a merchant","gold:200","Smash it","honor:-1;xp:20"},
    };
    static final int COUNT=FIRST+NEW.length;
    static Object[] row(int id){ return NEW[id-FIRST]; }
    static String title(int id){ return id<FIRST?Morality.D_TITLE[id]:(String)row(id)[0]; }
    static String text(int id){ return id<FIRST?Morality.D_TEXT[id]:(String)row(id)[1]; }
    static int cond(int id){ return id<FIRST?(id==2?1:0):(Integer)row(id)[2]; }
    static boolean random(int id){ return id<FIRST||(Boolean)row(id)[3]; }
    static String label(int id,int opt){ return id<FIRST?Morality.D_OPT[id][opt]:(String)row(id)[4+opt*2]; }
    static String fx(int id,int opt){ return id<FIRST?null:(String)row(id)[5+opt*2]; }
    // permanent changes a flag brings
    static String flagText(String f){
        switch(f){ case "orphanage": return "an orphanage (volunteers and honour over time)"; case "thieves": return "dirty money (gold over time, honour drains)"; case "informants": return "informants (cheaper rumours)"; case "steward": return "a corrupt steward (-8% income)"; case "healer": return "a healer (your party slowly regenerates)"; default: return null; } }
    static String modText(String m){
        switch(m){ case "plague": return "plague"; case "blessing": return "a blessing"; case "unrest": return "unrest"; case "fear": return "fear"; case "curse": return "a curse"; case "safe_roads": return "safe roads"; case "famine": return "famine"; case "harvest": return "a bumper harvest"; default: return m; } }
}
