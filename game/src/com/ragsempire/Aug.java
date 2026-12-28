package com.ragsempire;
/** Augments: unique, permanent runes. One of each exists in the world; each character may bear two. */
public final class Aug {
    public static final int GEN_N=400, N=408, LEGACY=32;
    public static final int EMBER=0,FROST=1,GALE=2,TITAN=3,VAMP=4,STONE=5,WRAITH=6,STORM=7,SOUL=8,BANNER=9,MIDAS=10,PHOENIX=11,BERSERK=12,SAGE=13,VENOM=14,ECHO=15,THORN=16,EXEC=17,GIANT=18,REGROW=19,BULWARK=20,GLASS=21,TREASURE=22,QUICK=23,AMBUSH=24,VERDANT=25,CONDUIT=26,THUNDER=27,HEX=28,LASTSTAND=29,FURY=30,BLAST=31;
    static final String[] LNAME={"Ember Heart","Frostbound","Gale Step","Titan's Sinew","Vampiric Thorn","Stoneskin","Wraith Veil","Stormcaller","Soul Harvest","Warlord's Banner","Midas Touch","Phoenix Ash","Berserker Blood","Sage's Eye","Venomfang","Echo Strike","Thornmail","Executioner","Giantslayer","Regrowth","Bulwark","Glass Cannon","Treasure Sense","Quickhand","Ambusher","Verdant Aura","Arcane Conduit","Thunderfist","Hex Brand","Last Stand","Battle Fury","Death Blast"};
    static final String[] LDESC={
        "Strikes ignite foes with burning. +10% damage. Immune to fire.",
        "Strikes chill and slow foes. Immune to cold.",
        "+25% movement speed and a 10% chance to dodge.",
        "+40% maximum health and +10% damage.",
        "Heals you for 12% of the damage you deal.",
        "You take 25% less damage from all sources.",
        "Foes notice you from half as far. 15% chance to dodge.",
        "15% chance per hit: lightning arcs to two more foes.",
        "Each kill heals 15% health and resets your skills.",
        "Allies within 25 m deal +20% damage.",
        "+50% gold from every kill.",
        "When slain, rise again at 40% health (once per 3 min).",
        "Up to +60% damage as your health falls.",
        "+50% experience. Skills recharge 25% faster.",
        "Strikes poison foes. Immune to venom.",
        "15% chance to strike twice.",
        "Reflect 20% of damage you take back at the attacker.",
        "+50% damage against foes below 30% health.",
        "+40% damage against bosses and champions.",
        "Regenerate 1.5% health per second when not hit for 2 s.",
        "Blocks the first hit every 8 seconds completely.",
        "+45% damage dealt, but +25% damage taken.",
        "+30% loot chance and +30% material drops.",
        "+30% attack speed.",
        "+80% damage against foes at full health (the opening strike).",
        "Allies within 20 m regenerate 1% health per second.",
        "Every hit shaves 1 second off your skill cooldowns.",
        "12% chance on hit to stun the foe for 1.2 s.",
        "Foes you hit take +10% damage from everyone for 4 s.",
        "Below 25% health: +30% speed and 20% less damage taken.",
        "10% chance on hit to enter a battle fury (+35% damage, 4 s).",
        "Slain foes explode for 40% of their health to nearby foes."};
    static final int[] LCOLOR={0xff6a20,0x80d8ff,0xc8ffd0,0xd0a060,0xc02040,0xa0a0a8,0x9060d0,0x80a0ff,0x60ffb0,0xffd040,0xffe060,0xff9040,0xff3030,0x70c0ff,0x60d040,0xe0e0ff,0xb04060,0xc0c0c0,0xd08030,0x40e060,0x6080c0,0xff60a0,0xf0d020,0xffff80,0xa0ffa0,0x60a0ff,0xffd8a0,0xc060ff,0xa0c0ff,0xff8040,0xff5000,0xd0d0ff};
    public static boolean has(Game.Unit u,int id){ return u!=null&&(u.aug[0]==id||u.aug[1]==id); }
    public static boolean any(Game.Unit u){ return u!=null&&(u.aug[0]>=0||u.aug[1]>=0||u.am!=ZERO); }
    public static int count(Game.Unit u){ return (u.aug[0]>=0?1:0)+(u.aug[1]>=0?1:0); }
    // ---------- generated augments (ids 32..N-1): recipes of stat "atoms" ----------
    public static final int A_DMG=0,A_BOSS=1,A_LOW=2,A_FULL=3,A_BERSERK=4,A_AURADMG=5,A_TAKEN=6,A_LAST=7,A_DODGE=8,A_BLOCK=9,A_THORNS=10,A_ARMOR=11,A_HP=12,A_SPEED=13,A_ATKSPD=14,A_CDR=15,A_LIFESTEAL=16,A_REGEN=17,A_AURAREGEN=18,A_KILLHEAL=19,A_XP=20,A_GOLD=21,A_LOOT=22,A_MATS=23,A_BURN=24,A_SLOW=25,A_POISON=26,A_STUN=27,A_CHAIN=28,A_BLAST=29,A_STEALTH=30,A_RESF=31,A_RESC=32,A_RESV=33,A_DOUBLE=34,A_SNEAKSPD=35,A_SILENT=36,A_AMBUSH=37,A_SUSP=38,A_QUIETKILL=39,A_FILCH=40,GEN_NA=35,NA=41;
    public static final float[] ZERO=new float[NA];
    static final float[] BASE={0.12f,0.25f,0.30f,0.45f,0.35f,0.10f,0.10f,0.20f,0.07f,0.06f,0.12f,0.20f,0.18f,0.12f,0.12f,0.15f,0.06f,0.012f,0.006f,0.06f,0.20f,0.25f,0.20f,0.25f,0.15f,0.20f,0.20f,0.06f,0.10f,0.25f,0.20f,0.20f,0.20f,0.20f,0.08f};
    static final String[] TXT={"+%d%% damage","+%d%% damage to bosses and champions","+%d%% damage to foes below 35%% health","+%d%% damage to foes at full health","up to +%d%% damage as health falls","allies within 20 m deal +%d%% damage","%d%% less damage taken","%d%% less damage taken below 30%% health","%d%% chance to dodge","%d%% chance to block a hit","reflect %d%% of damage taken","+%d%% armor","+%d%% max health","+%d%% movement speed","+%d%% attack speed","skills recharge %d%% faster","heal %d%% of damage dealt","regenerate %.1f%% health/s when unhurt","allies within 20 m regenerate %.1f%% health/s","kills heal %d%% health","+%d%% experience","+%d%% gold from kills","+%d%% loot chance","+%d%% material drops","%d%% chance to ignite on hit","%d%% chance to chill on hit","%d%% chance to poison on hit","%d%% chance to stun on hit","%d%% chance for lightning to arc","kills explode for %d%% of the foe's health","foes notice you from %d%% less far","+%d%% fire resistance","+%d%% cold resistance","+%d%% venom resistance","%d%% chance to strike twice"};
    static final String[][] NOUN={{"Wrath","Fury","Edge"},{"Crownbreaker","Tyrant's Bane","Giant's Fall"},{"Reaper","Mercy","Final Blow"},{"Opening Gambit","First Strike","Ambush"},{"Bloodrage","Frenzy","Red Mist"},{"Banner","Rallying Cry","War Drum"},{"Bulwark","Aegis","Ward"},{"Last Stand","Defiance","Hold-Fast"},{"Mirage","Phantom","Sidestep"},{"Parry","Shieldwall","Deflection"},{"Thorn","Briar","Barbed Hide"},{"Plating","Carapace","Ironhide"},{"Vitality","Heartwood","Lifeblood"},{"Swiftness","Windstride","Fleetfoot"},{"Flurry","Quicksilver","Haste"},{"Focus","Attunement","Rhythm"},{"Leech","Bloodthirst","Hunger"},{"Renewal","Mending","Bloom"},{"Sanctuary","Hearth","Grove"},{"Feast","Reaver","Harvest"},{"Insight","Wisdom","Lore"},{"Fortune","Avarice","Tithe"},{"Scavenger","Plunder","Bounty"},{"Forge","Quarry","Foundry"},{"Cinder","Pyre","Wildfire"},{"Rime","Glacier","Hoarfrost"},{"Viper","Blight","Nightshade"},{"Thunderclap","Hammer","Concussion"},{"Tempest","Arc","Stormfork"},{"Detonation","Cataclysm","Powder Heart"},{"Shroud","Whisper","Umbra"},{"Ashen Ward","Salamander","Hearthstone"},{"Frostward","Winter Pelt","Snowshroud"},{"Antivenom","Bogwalker","Toadskin"},{"Echo","Twin Fang","Duality"}};
    static final String[][] ADJ={{"Wrathful","Savage","Keen"},{"Regicidal","Titan-Slaying","Colossal"},{"Merciless","Reaping","Grim"},{"Opening","Predatory","Stalking"},{"Frenzied","Bloodied","Raging"},{"Rallying","Commanding","Martial"},{"Warded","Stalwart","Shielded"},{"Defiant","Unyielding","Dying"},{"Elusive","Spectral","Slippery"},{"Parrying","Bracing","Deflecting"},{"Thorned","Barbed","Briar-Bound"},{"Plated","Carapaced","Iron"},{"Vital","Hearty","Robust"},{"Swift","Windborne","Fleet"},{"Hasty","Quicksilver","Flickering"},{"Focused","Attuned","Rhythmic"},{"Leeching","Hungering","Sanguine"},{"Renewing","Mending","Blooming"},{"Hallowed","Sheltering","Verdant"},{"Feasting","Reaving","Harvesting"},{"Insightful","Learned","Sagacious"},{"Gilded","Avaricious","Golden"},{"Scavenging","Plundering","Bountiful"},{"Forged","Quarried","Smelting"},{"Cindered","Smoldering","Blazing"},{"Rimed","Glacial","Frostbitten"},{"Venomous","Blighted","Toxic"},{"Stunning","Thundering","Crushing"},{"Storming","Arcing","Crackling"},{"Exploding","Cataclysmic","Volatile"},{"Shrouded","Whispering","Umbral"},{"Ashen","Salamander","Cinderproof"},{"Winterborn","Frostproof","Snowbound"},{"Bogborn","Antitoxic","Toadskinned"},{"Echoing","Twinned","Dual"}};
    static final int[] ACOL={0xff5040,0xffb030,0xc04060,0xa0ffa0,0xff3030,0xffd040,0xa0a0a8,0xc0c0ff,0xc8ffd0,0x80a0ff,0xb04060,0xc0c0c0,0x40e060,0xc8ffd0,0xffff80,0x70c0ff,0xc02040,0x60ffa0,0xa0ffa0,0x60ffb0,0x70c0ff,0xffe060,0xf0d020,0xd08030,0xff6a20,0x80d8ff,0x60d040,0xffe080,0x80a0ff,0xff5000,0x9060d0,0xff7040,0x90d8ff,0x70c050,0xe0e0ff};
    static final String[] TIER_NAME={"Rare","Epic","Mythic","Legendary"};
    public static final int[] TIER=new int[N]; public static final int[][] ATOMS=new int[N][]; public static final float[][] VALS=new float[N][];
    public static final String[] NAME=new String[N]; public static final String[] DESC=new String[N]; public static final int[] COLOR=new int[N];
    static String fmtAtom(int a,float v){ boolean pct1=(a==A_REGEN||a==A_AURAREGEN); if(v<0){ if(a==A_TAKEN) return String.format("%d%% more damage taken",Math.round(-v*100)); if(a==A_HP) return String.format("-%d%% max health",Math.round(-v*100)); if(a==A_SPEED) return String.format("-%d%% movement speed",Math.round(-v*100)); } return pct1?String.format(TXT[a],v*100):String.format(TXT[a],Math.round(v*100)); }
    /** Class signature talent: per class a name and an atom; each rank grants BASE*0.22 of that atom. */
    public static final String[] SIG_NAME={"Street Cunning","Shield Wall","Eagle Eye","Arcane Surge","Shadowstep","Holy Light","Grave Pact","Blood Rage","Mending Hands","Wild Bond","Hex Mastery","Inner Focus","Rousing Song","Iron Bulwark","Living Thorns","Perfect Form","Tempest","Unbreakable","Killing Edge","Warlord's Will"};
    public static final int[] SIG_ATOM={A_DODGE,A_BLOCK,A_FULL,A_CHAIN,A_DOUBLE,A_AURAREGEN,A_KILLHEAL,A_BERSERK,A_REGEN,A_POISON,A_BURN,A_ATKSPD,A_AURADMG,A_ARMOR,A_THORNS,A_DOUBLE,A_STUN,A_TAKEN,A_LOW,A_AURADMG};
    public static float sigVal(int cls,int rank){ return BASE[SIG_ATOM[cls%SIG_ATOM.length]]*0.22f*rank; }
    public static String sigDesc(int cls){ int a=SIG_ATOM[cls%SIG_ATOM.length]; return fmtAtom(a,sigVal(cls,1))+" per rank"; }
    static String roman(int n){ String[] r={"","II","III","IV","V","VI","VII","VIII","IX","X","XI","XII"}; return n<r.length?r[n]:"#"+n; }
    static {
        for(int k=0;k<LEGACY;k++){ NAME[k]=LNAME[k]; DESC[k]=LDESC[k]; COLOR[k]=LCOLOR[k]; TIER[k]=3; }
        java.util.HashSet<String> used=new java.util.HashSet<>(); for(int k=0;k<LEGACY;k++) used.add(LNAME[k]);
        for(int k=LEGACY;k<GEN_N;k++){
            java.util.Random r=new java.util.Random(9001L*k+17L); int a=r.nextInt(GEN_NA),b=r.nextInt(GEN_NA-1); if(b>=a) b++;
            float x=r.nextFloat(); int tier=x<0.55f?0:x<0.87f?1:2; float mult=tier==0?1f:tier==1?1.4f:1.9f; TIER[k]=tier;
            boolean third=tier==2||r.nextFloat()<0.25f; boolean drawback=!third&&r.nextFloat()<0.30f; int c=-1; if(third||drawback){ c=r.nextInt(GEN_NA-2); while(c==a||c==b) c=(c+1)%NA; }
            int n=2+(c>=0?1:0); ATOMS[k]=new int[n]; VALS[k]=new float[n];
            ATOMS[k][0]=a; VALS[k][0]=BASE[a]*mult*(0.85f+0.3f*r.nextFloat()); ATOMS[k][1]=b; VALS[k][1]=BASE[b]*mult*(0.85f+0.3f*r.nextFloat());
            if(drawback){ int[] dbs={A_TAKEN,A_HP,A_SPEED}; int d=-1; int st=r.nextInt(3); for(int z=0;z<3;z++){ int cand=dbs[(st+z)%3]; if(cand!=a&&cand!=b){ d=cand; break; } } if(d>=0){ ATOMS[k][2]=d; VALS[k][2]=-BASE[d]*0.9f*mult; } else { n=2; ATOMS[k]=java.util.Arrays.copyOf(ATOMS[k],2); VALS[k]=java.util.Arrays.copyOf(VALS[k],2); } }
            else if(third){ ATOMS[k][2]=c; VALS[k][2]=BASE[c]*mult*(0.85f+0.3f*r.nextFloat()); }
            String nm=ADJ[b][r.nextInt(3)]+" "+NOUN[a][r.nextInt(3)]; String base=nm; int q=1; while(!used.add(nm)){ q++; nm=base+" "+roman(q); }
            NAME[k]=(tier==2?"Mythic ":"")+nm; StringBuilder d=new StringBuilder(); for(int i=0;i<n;i++){ if(i>0) d.append(" · "); String t=fmtAtom(ATOMS[k][i],VALS[k][i]); d.append(i==0?Character.toUpperCase(t.charAt(0))+t.substring(1):t); } DESC[k]=d.toString(); COLOR[k]=ACOL[a];
        }
        // ---- stealth family (ids GEN_N..N-1): hand-built recipes ----
        String[] sn={"Cloak of Hush","Assassin's Mark","Cutpurse's Kiss","Nightshade Veil","Viper's Patience","Smoke Vestige","Ghost Walk","Hollow Fang"};
        int[] stier={1,2,1,2,1,1,2,1}; int[] scol={0x706090,0xb03050,0xe0c040,0x604080,0x60c060,0xa0a0b0,0xc0c0ff,0xd0d0d0};
        int[][] sat={{A_SILENT,A_SNEAKSPD},{A_AMBUSH,A_QUIETKILL},{A_FILCH,A_SUSP},{A_SILENT,A_SUSP,A_DODGE},{A_AMBUSH,A_POISON},{A_DODGE,A_SNEAKSPD},{A_SILENT,A_SNEAKSPD,A_QUIETKILL},{A_AMBUSH,A_LOW}};
        float[][] sv={{0.30f,0.25f},{1.5f,0.5f},{1.0f,0.20f},{0.40f,0.35f,0.10f},{0.8f,0.30f},{0.12f,0.40f},{0.50f,0.50f,0.30f},{1.0f,0.25f}};
        String[] sd={"While sneaking, foes notice you from 30% less far and you move 25% faster.","Ambush strikes deal +150% damage, and half of all stealth strikes are silent.","Ambushes also pick the foe's pockets (gold). Foes grow suspicious 20% slower.","While sneaking, 40% harder to spot; suspicion builds 35% slower; 10% chance to dodge.","Ambush strikes deal +80% damage. Strikes poison foes (30% chance).","12% chance to dodge. Sneak at nearly full walking speed (+40%).","50% harder to spot while sneaking, +50% sneak speed, 30% of strikes are silent.","Ambush strikes deal +100% damage. +25% damage to foes below 35% health."};
        for(int i=0;i<8;i++){ int k=GEN_N+i; NAME[k]=sn[i]; DESC[k]=sd[i]; COLOR[k]=scol[i]; TIER[k]=stier[i]; ATOMS[k]=sat[i]; VALS[k]=sv[i]; }
    }
    public static String tierName(int k){ return k<LEGACY?"Legendary":TIER[k]==0?"Rare":TIER[k]==1?"Epic":"Mythic"; }
    public static void apply(Game.Unit u){ float[] am=null; for(int s=0;s<2;s++){ int k=u.aug[s]; if(k>=LEGACY&&k<N){ if(am==null) am=new float[NA]; for(int i=0;i<ATOMS[k].length;i++) am[ATOMS[k][i]]+=VALS[k][i]; } } if(u.kind==0) for(int g=0;g<5;g++){ Item it=u.gear[g]; if(it==null||it.legend<=0) continue; if(am==null) am=new float[NA];
            if(it.legend>=Relics.FIRST){ Relics.apply(am,it.legend); continue; }
            switch(it.legend){ case 1: am[A_TAKEN]+=0.12f; break; case 2: am[A_DMG]+=0.25f; break; case 3: am[A_SPEED]+=0.15f; break; case 4: am[A_LIFESTEAL]+=0.05f; break; case 5: am[A_REGEN]+=0.015f; am[A_XP]+=0.15f; break; default: am[A_BURN]+=0.35f; } }
        if(u.kind==0){ boolean any=false; for(Item it:u.gear) if(it!=null&&Relics.setOf(it.legend)>=0) any=true; if(any){ if(am==null) am=new float[NA]; Relics.applySets(am,u.gear); } }
        if(u.kind==0&&Relics.legendsWorn(u.gear)>=2){ if(am==null) am=new float[NA]; Relics.applyCollection(am,u.gear); }
        if(u.kind==0&&u.tal[7]>0){ if(am==null) am=new float[NA]; am[SIG_ATOM[u.cls%SIG_ATOM.length]]+=sigVal(u.cls,u.tal[7]); }
        u.am=am==null?ZERO:am; }
}
