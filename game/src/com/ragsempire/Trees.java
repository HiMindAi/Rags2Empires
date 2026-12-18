package com.ragsempire;
/** Skill trees: six trees of seven perks. Perks change what a hero can do and how they lead troops. */
public final class Trees {
    public static final int NT=6,PER=7,NP=NT*PER;
    public static final String[] TREE={"Shadow","Warcraft","Command","Wilds","Silver Tongue","Mysticism"};
    public static final String[] TREE_BLURB={"Sneak, ambush and slip your company past enemies.","Duelling, poise and battle drills.","Lead soldiers: bigger squads, tougher troops, rallying cries.","Hunting, foraging and moving a party through wild country.","Coin, diplomacy and bribery.","Elemental statuses and spell mastery."};
    public static final int[] COL={0x9070d0,0xe05040,0xe0c040,0x50b060,0xd0a050,0x60a0e0};
    // perk ids
    public static final int S_LIGHT=0,S_EYES=1,S_CUT=2,S_COMPANY=3,S_DISTRACT=4,S_SMOKE=5,S_ASSASSIN=6,
        C_MASTERY=7,C_POISE=8,C_PARRY=9,C_COMBO=10,C_FORMATION=11,C_WALL=12,C_CRY=13,
        L_DRILL=14,L_QUARTER=15,L_PRESENCE=16,L_WARBAND=17,L_VANGUARD=18,L_BANNER=19,L_RALLY=20,
        W_FORAGE=21,W_TRAIL=22,W_HERB=23,W_PATH=24,W_CAMP=25,W_PRED=26,W_CALL=27,
        D_HAGGLE=28,D_FORTUNE=29,D_TONGUE=30,D_TAX=31,D_INFORM=32,D_BRIBE=33,D_PRINCE=34,
        M_FOCUS=35,M_WARD=36,M_PYRO=37,M_FROST=38,M_LINK=39,M_MASTERY=40,M_SURGE=41;
    public static final String[] NAME={
        "Light Step","Shadow Eyes","Cutthroat","Silent Company","Distraction Expert","Smoke Bomb","Assassin's Creed",
        "Weapon Mastery","Iron Resolve","Riposte","Combo Artist","Formation Drill","Shield Wall","Battle Cry",
        "Drillmaster","Quartermaster","Inspiring Presence","Warband","Vanguard","Last Stand Banner","Rally",
        "Forager","Trailwise","Herbalist","Pathfinder","Camp Master","Predator","Wild Call",
        "Haggler","Fortune's Favour","Smooth Talker","Taxman","Informant Network","Bribe","Merchant Prince",
        "Focus","Warding","Pyromancy","Frostbinding","Spirit Link","Elemental Mastery","Arcane Surge"};
    public static final int[] MAX={3,3,3,2,2,1,1, 3,3,2,2,2,1,1, 3,3,2,2,2,1,1, 3,3,2,2,2,1,1, 3,3,2,2,2,1,1, 3,3,2,2,2,1,1};
    public static final String[] DESC={
        "+10% sneak speed per rank. Companions share it with Silent Company.",
        "Foes notice you from 8% less far while sneaking per rank.",
        "+30% ambush damage per rank.",
        "Your companions and troops share your stealth bonuses (rank 2: in full). Unlocks the AMBUSH stance: your team creeps and holds fire until foes are aware.",
        "Toss cooldown -0.8 s and lure range +3 m per rank.",
        "ACTIVE: vanish with your whole team for 6 s. Foes lose track of you. (45 s)",
        "Ambush strikes from behind execute non-boss foes up to 2 levels above you and refresh your roll and toss.",
        "+4% damage dealt per rank.",
        "+12% poise per rank: harder to stagger.",
        "Parry window +0.08 s per rank.",
        "Rank 1: finishers hit +15% harder. Rank 2: finisher on the second hit, +30%.",
        "Your soldiers and companions deal +8% damage per rank.",
        "While you Block, allies within 7 m also guard. Unlocks the SHIELD WALL stance: your team guards constantly while holding.",
        "ACTIVE: a shout staggers foes within 9 m and fires up allies. (40 s)",
        "Your soldiers deal +6% damage per rank.",
        "Troops and hires cost 5% less per rank.",
        "Allies within 20 m regenerate +0.5% health per second per rank.",
        "+2 soldiers per rank in the squad you may lead.",
        "Your soldiers take 8% less damage per rank.",
        "When you fall below 30% health, your soldiers deal +30% damage.",
        "ACTIVE: heal allies within 25 m by 25% and rouse them. (60 s)",
        "+15% materials from gathering and hunting per rank.",
        "Your whole party moves +3% faster per rank.",
        "Potions heal +15% more per rank.",
        "Your party loses 25% less speed to rough terrain per rank.",
        "Allies out of combat for 4 s regenerate +0.4% health per second per rank while you lead.",
        "+35% damage against beasts.",
        "ACTIVE: call three wolves to fight for you for 30 s. (90 s)",
        "Prices are 4% lower per rank.",
        "+6% gold from kills per rank.",
        "Gifts and alliances cost 8% less per rank.",
        "+5% settlement income per rank.",
        "Rumours cost 20% less per rank.",
        "ACTIVE: pay gold to pacify non-boss foes within 16 m for 20 s. (60 s)",
        "+10% settlement income.",
        "-3% skill cooldowns per rank.",
        "Statuses on you last 12% shorter per rank.",
        "Burn deals +25% damage per rank.",
        "Chill lasts +0.75 s longer and shatter hits +25% harder per rank.",
        "Heal your most wounded ally for 4% of the damage you deal per rank.",
        "Weapon status procs are far more likely (25%).",
        "ACTIVE: for 8 s your skills have no cooldown. (90 s)"};
    public static final String[] AB_NAME={"Smoke","Cry","Rally","Wolves","Bribe","Surge"};
    public static final int[] AB_PERK={S_SMOKE,C_CRY,L_RALLY,W_CALL,D_BRIBE,M_SURGE};
    public static final float[] AB_CD={45f,40f,60f,90f,60f,90f};
    public static int tree(int perk){ return perk/PER; }
    public static int idx(int perk){ return perk%PER; }
    public static int tier(int perk){ int i=idx(perk); return i<2?0:i<5?1:2; }
    public static final int[] TIER_REQ={0,3,7};
    public static boolean isActive(int perk){ for(int p:AB_PERK) if(p==perk) return true; return false; }
}
