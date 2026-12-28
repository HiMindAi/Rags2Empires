package com.ragsempire;
import java.util.*;

/** 28 one-of-a-kind relics. Item.legend 7..34 = relic index+7. Each can be found once per game. */
public final class Relics {
    public static final int FIRST=7;
    // name, slot, weapon type, min item level, lore, then atom/value pairs
    static final Object[][] R={
        {"Dawnbreaker",0,0,10,"Forged to end a long night; the blade still remembers the sun.",Aug.A_DMG,0.15f,Aug.A_BOSS,0.25f},
        {"Widowmaker",0,4,8,"Every cut is a quiet one.",Aug.A_AMBUSH,0.5f,Aug.A_LOW,0.2f},
        {"Stormcaller's Spear",0,3,12,"It hums before the thunder does.",Aug.A_CHAIN,0.15f,Aug.A_STUN,0.06f},
        {"Bonesplitter",0,1,10,"Heavy, ugly, and perfectly honest.",Aug.A_LOW,0.35f,Aug.A_BERSERK,0.3f},
        {"Hearthwarden",0,2,6,"A farmer's mace, blessed by a hundred winters.",Aug.A_TAKEN,0.08f,Aug.A_HP,0.15f,Aug.A_REGEN,0.008f},
        {"Whisper",0,5,10,"No one ever hears the second arrow.",Aug.A_SILENT,0.5f,Aug.A_SNEAKSPD,0.2f,Aug.A_AMBUSH,0.6f},
        {"Staff of the Withered King",0,6,14,"The king is dead. The staff has not noticed.",Aug.A_POISON,0.3f,Aug.A_LIFESTEAL,0.05f},
        {"Emberfall",0,0,12,"Quenched once, in a dragon's blood.",Aug.A_BURN,0.4f,Aug.A_BLAST,0.2f},
        {"Rimebite",0,1,12,"Frost creeps up the haft in your sleep.",Aug.A_SLOW,0.4f,Aug.A_FULL,0.3f},
        {"Kingsbane",0,3,16,"Thrown once, it ended a dynasty.",Aug.A_BOSS,0.5f},
        {"Gravetongue",0,4,10,"It drinks, and gives a little back.",Aug.A_KILLHEAL,0.1f,Aug.A_LIFESTEAL,0.04f},
        {"Crown of Thorns",1,0,8,"Heavy is the head, and so are the thorns.",Aug.A_THORNS,0.25f,Aug.A_ARMOR,0.1f},
        {"Helm of the Lion",1,0,8,"A mane of bronze. It does not flinch.",Aug.A_HP,0.2f,Aug.A_BLOCK,0.06f},
        {"Cowl of Shadows",1,0,10,"Stitched from a night with no moon.",Aug.A_STEALTH,0.3f,Aug.A_DODGE,0.06f},
        {"Sage's Circlet",1,0,10,"The ideas come faster than you can act on them.",Aug.A_CDR,0.15f,Aug.A_XP,0.2f},
        {"The Greedy Mask",1,0,6,"It smiles at the sound of coin.",Aug.A_GOLD,0.35f,Aug.A_LOOT,0.15f},
        {"Aegis of the Last Stand",2,0,12,"Worn by the last of three hundred.",Aug.A_LAST,0.3f,Aug.A_ARMOR,0.15f},
        {"Phoenix Plate",2,0,16,"Warm to the touch, always.",Aug.A_REGEN,0.012f,Aug.A_HP,0.12f,Aug.A_KILLHEAL,0.08f},
        {"Wolfhide Cloak",2,0,6,"Still smells faintly of the pack.",Aug.A_SPEED,0.12f,Aug.A_DODGE,0.05f},
        {"Mantle of Embers",2,0,12,"A cloak of cinders that never go out.",Aug.A_AURADMG,0.1f,Aug.A_BURN,0.2f},
        {"Vestments of Dawn",2,0,10,"Light gathers in the folds.",Aug.A_AURAREGEN,0.006f,Aug.A_TAKEN,0.06f},
        {"Boots of the Wanderer",3,0,6,"They have walked further than you have.",Aug.A_SPEED,0.2f,Aug.A_XP,0.1f},
        {"Treads of Thunder",3,0,12,"The ground remembers every step.",Aug.A_STUN,0.06f,Aug.A_BLAST,0.15f},
        {"Silent Steps",3,0,8,"Made for walking where one should not.",Aug.A_SNEAKSPD,0.25f,Aug.A_SUSP,0.2f},
        {"Ring of Tithes",4,0,6,"Every coin you touch leaves a little behind.",Aug.A_GOLD,0.3f,Aug.A_MATS,0.2f},
        {"Signet of the Bloodmoon",4,0,12,"The stone is always a little wet.",Aug.A_LIFESTEAL,0.06f,Aug.A_DMG,0.1f},
        {"Loop of Ten Lives",4,0,16,"Nine are spent. It will not say which one you are on.",Aug.A_DOUBLE,0.08f,Aug.A_LAST,0.15f},
        {"Band of the Forge",4,0,8,"Still warm from the anvil.",Aug.A_MATS,0.35f,Aug.A_ATKSPD,0.08f}};
    public static final int N=R.length;
    /** Relic sets: wearing 2 or 3 pieces adds bonuses. {name, pieces, 2-piece atom/value pairs, 3-piece atom/value pairs} */
    static final String[] SET_NAME={"Emberlord","Shadowstep","Warden's Vow","Bloodmoon Pact","Wanderer's Road","Tempest"};
    static final int[][] SET_PIECES={{7,19,27},{1,13,23},{4,12,16},{10,25,11},{21,18,5},{2,22,26}};
    static final Object[][] SET_2={{Aug.A_BURN,0.2f},{Aug.A_SNEAKSPD,0.2f},{Aug.A_ARMOR,0.1f},{Aug.A_LIFESTEAL,0.04f},{Aug.A_SPEED,0.08f},{Aug.A_STUN,0.04f}};
    static final Object[][] SET_3={{Aug.A_AURADMG,0.15f,Aug.A_BLAST,0.2f},{Aug.A_AMBUSH,0.5f,Aug.A_STEALTH,0.3f},{Aug.A_HP,0.25f,Aug.A_BLOCK,0.08f},{Aug.A_KILLHEAL,0.1f,Aug.A_BERSERK,0.2f},{Aug.A_XP,0.15f,Aug.A_SNEAKSPD,0.15f},{Aug.A_CHAIN,0.15f,Aug.A_SLOW,0.2f}};
    /** Which set (index) a relic belongs to, or -1. */
    public static int setOf(int legend){ int i=legend-FIRST; if(i<0||i>=N) return -1; for(int s=0;s<SET_PIECES.length;s++) for(int p:SET_PIECES[s]) if(p==i) return s; return -1; }
    public static int worn(Item[] gear,int set){ int n=0; for(Item it:gear) if(it!=null&&setOf(it.legend)==set) n++; return n; }
    static void addPairs(float[] am,Object[] pr){ for(int k=0;k+1<pr.length;k+=2) am[(Integer)pr[k]]+=(Float)pr[k+1]; }
    /** Add the set bonuses earned by the hero's equipped relics. */
    public static void applySets(float[] am,Item[] gear){ for(int s=0;s<SET_PIECES.length;s++){ int n=worn(gear,s); if(n>=2) addPairs(am,SET_2[s]); if(n>=3) addPairs(am,SET_3[s]); } }
    static String pairsText(Object[] pr){ StringBuilder b=new StringBuilder(); for(int k=0;k+1<pr.length;k+=2){ if(k>0) b.append(", "); b.append(fmt((Integer)pr[k],(Float)pr[k+1])); } return b.toString(); }
    public static String setStatus(Item[] gear,int s){ int n=worn(gear,s); return SET_NAME[s]+" "+n+"/3 — "+(n>=2?"[on] ":"")+"2pc: "+pairsText(SET_2[s])+"; "+(n>=3?"[on] ":"")+"3pc: "+pairsText(SET_3[s]); }
    /** The six legendary forge items form a collection: more worn at once, bigger bonuses. {atom,value,...} per tier 2..5 */
    static final Object[][] COLL={{Aug.A_DMG,0.05f,Aug.A_HP,0.08f},{Aug.A_XP,0.1f,Aug.A_ARMOR,0.05f},{Aug.A_DODGE,0.04f,Aug.A_SPEED,0.06f},{Aug.A_DOUBLE,0.05f}};
    public static int legendsWorn(Item[] gear){ int n=0; for(Item it:gear) if(it!=null&&it.legend>=1&&it.legend<FIRST) n++; return n; }
    public static void applyCollection(float[] am,Item[] gear){ int n=legendsWorn(gear); for(int t=0;t<COLL.length&&t+2<=n;t++) addPairs(am,COLL[t]); }
    public static String collectionLine(Item[] gear){ int n=legendsWorn(gear); StringBuilder b=new StringBuilder("Forged Legends "+n+"/5 - "); for(int t=0;t<COLL.length;t++){ if(t>0) b.append("; "); b.append(t+2).append("pc ").append(n>=t+2?"[on] ":"").append(pairsText(COLL[t])); } return b.toString(); }
    /** One-line set description for item cards, with progress for the given gear. */
    public static String setLine(int legend,Item[] gear){ int s=setOf(legend); if(s<0) return ""; int n=gear==null?0:worn(gear,s); return "Set "+SET_NAME[s]+" ("+n+"/3): 2pc "+pairsText(SET_2[s])+"; 3pc "+pairsText(SET_3[s]); }
    /** Unique in-game appearance of a relic or legendary item. m = weapon model (null for armour), s scale, c tint, k tint strength, g glow multiplier, aura = ground glow rgb (0 none). */
    public static final class Look { public final String m; public final float s,k,g; public final int c,aura; Look(String m,float s,int c,float k,float g,int aura){ this.m=m; this.s=s; this.c=c; this.k=k; this.g=g; this.aura=aura; } }
    static final Look[] RL={
        new Look("qw_sword_golden",0.29f,0xffe9a0,0.35f,1.9f,0xffd870),
        new Look("qw_dagger_2",0.45f,0x2a2a3a,0.7f,1f,0),
        new Look("qw_spear",0.32f,0x80c8ff,0.6f,2f,0x70b8ff),
        new Look("qw_axe_double",0.26f,0xd8d0b8,0.6f,1f,0),
        new Look("qw_hammer_small",0.3f,0xd0a060,0.45f,1.3f,0),
        new Look("k_crossbow_1handed",1f,0x405060,0.7f,1.3f,0),
        new Look("k_staff",1f,0x70b050,0.85f,1.9f,0x60c040),
        new Look("qw_claymore",0.24f,0xff6a20,0.6f,2.1f,0xff6a20),
        new Look("qw_axe",0.28f,0x9ee0ff,0.7f,1.8f,0x9ee0ff),
        new Look("qw_spear",0.4f,0x601020,0.7f,1.6f,0),
        new Look("qw_dagger",0.45f,0x58d070,0.7f,1.6f,0x40d060),
        new Look(null,1f,0x8a6a20,0.7f,1f,0),
        new Look(null,1f,0xd89a30,0.7f,1f,0),
        new Look(null,1f,0x1a1a28,0.8f,1f,0),
        new Look(null,1f,0x6aa0ff,0.7f,1f,0x6aa0ff),
        new Look(null,1f,0xffd830,0.8f,1f,0),
        new Look(null,1f,0xc8d0e0,0.85f,1f,0),
        new Look(null,1f,0xff5a1a,0.85f,1f,0xff7020),
        new Look(null,1f,0x8a7a68,0.85f,1f,0),
        new Look(null,1f,0x501810,0.85f,1f,0xff4010),
        new Look(null,1f,0xfff0b0,0.85f,1f,0xffe890),
        new Look(null,1f,0x6a4a28,0.85f,1f,0),
        new Look(null,1f,0x4a78c8,0.85f,1f,0),
        new Look(null,1f,0x22222a,0.85f,1f,0),
        new Look(null,1f,0xffd840,0f,1f,0xffd840),
        new Look(null,1f,0xc01830,0f,1f,0xc01830),
        new Look(null,1f,0x60e0a0,0f,1f,0x60e0a0),
        new Look(null,1f,0xff8830,0f,1f,0xff8830)};
    static final Look[] LL={
        new Look(null,1f,0xa8e0ff,0.85f,1f,0x9ee0ff),
        new Look("qw_sword_big",0.24f,0xf0e060,0.55f,1.9f,0xf0e060),
        new Look(null,1f,0xe8d8f8,0.85f,1f,0),
        new Look(null,1f,0xe0b020,0f,1f,0xe0b020),
        new Look(null,1f,0xffc860,0.7f,1f,0xffd080),
        new Look(null,1f,0xe05a20,0.85f,1f,0xff6020)};
    /** Appearance for an item's legend code, or null for ordinary gear. */
    public static Look look(int legend){ if(legend>=1&&legend<FIRST) return legend-1<LL.length?LL[legend-1]:null; int i=legend-FIRST; return i>=0&&i<RL.length?RL[i]:null; }
    /** Ground-aura colour of the hero's equipped uniques (0 if none). */
    public static int auraOf(Item[] gear){ int[] ord={2,1,0,4,3}; for(int s:ord){ Item it=gear[s]; if(it==null) continue; Look l=look(it.legend); if(l!=null&&l.aura!=0) return l.aura; } return 0; }
    public static String name(int i){ return (String)R[i][0]; }
    public static String lore(int i){ return (String)R[i][4]; }
    public static int slot(int i){ return (Integer)R[i][1]; }
    public static int minLevel(int i){ return (Integer)R[i][3]; }
    static int atoms(int i){ return (R[i].length-5)/2; }
    public static String effect(int legend){ int i=legend-FIRST; if(i<0||i>=N) return ""; StringBuilder b=new StringBuilder(); for(int k=0;k<atoms(i);k++){ if(k>0) b.append(" · "); b.append(fmt((Integer)R[i][5+2*k],(Float)R[i][6+2*k])); } return b.toString(); }
    static final String[] STXT={"+%d%% sneak speed","%d%% of strikes are silent","+%d%% ambush damage","foes grow suspicious %d%% slower","%d%% chance for silent kills","+%d%% gold from ambushes"};
    static String fmt(int a,float v){ return a<Aug.GEN_NA?Aug.fmtAtom(a,v):String.format(STXT[a-Aug.GEN_NA],Math.round(v*100)); }
    public static void apply(float[] am,int legend){ int i=legend-FIRST; if(i<0||i>=N) return; for(int k=0;k<atoms(i);k++) am[(Integer)R[i][5+2*k]]+=(Float)R[i][6+2*k]; }
    public static Item make(Random rng,int i,int lv){ Item it=Item.gen(rng,Math.max(lv,minLevel(i)),slot(i),5); if(it.slot==0) it.wtype=(Integer)R[i][2]; it.legend=FIRST+i; it.name=name(i); it.power*=1.1f; it.value*=3; it.res=0; it.resv=0f; return it; }
}
