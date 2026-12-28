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
