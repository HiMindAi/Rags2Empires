package com.ragsempire;
import java.util.*;
import org.json.*;
/** v94: Runes (Magic) and Tech (Science). Heroes slot 10 Runes and 10 Techs; every recipe whose
 *  ingredients are all equipped becomes an ability, powered by the levels of those ingredients
 *  (core ingredient counts double). Runes need a Sanctum and Arcana skill to craft, Tech needs a Forge
 *  and Engineering skill. Magic spends Mana with cast times and backlash, Tech builds Heat and can misfire. */
public final class Lore {
    public static final int RUNE=0,TECH=1,SLOTS=10,MAXLV=15,SKILL_MAX=20,NATURAL_CAP=8;
    public static final String[] RUNE_NAME={"Ignis","Gelu","Fulgur","Terra","Vita","Umbra","Anima","Nihil","Sagitta","Orbis","Murus","Vinculum",
        "Lux","Ventus","Aqua","Sanguis","Tempus","Ferrum","Silva","Mors","Lancea","Nubes","Pulsus","Porta","Gladius","Cor","Oculus","Pluvia","Caelum","Radix"};
    public static final String[] RUNE_DESC={"Fire","Frost","Storm","Earth","Life","Shadow","Spirit","Void","Dart: shapes a bolt","Sphere: spreads to an area","Ward: shields","Bind: links targets",
        "Light","Wind","Water","Blood","Time","Iron","Wild","Death","Lance: a piercing line","Cloud: a lingering field","Pulse: bursts around you","Gate: steps through space","Blade: imbues your weapon","Heart: turns magic on yourself and allies","Eye: marks and seeks","Rain: many strikes","Sky: calls power down","Root: holds things fast"};
    public static final int[] RUNE_COL={0xff7030,0x80d0ff,0xffe050,0xa08050,0x70e070,0x8050b0,0xe0e0ff,0x6030a0,0xd0d0d0,0xd0d0d0,0xd0d0d0,0xd0d0d0,
        0xfff0a0,0xc0f0e0,0x4080ff,0xc02030,0xe0b0ff,0xb0b8c0,0x50a040,0x607060,0xd0d0d0,0xd0d0d0,0xd0d0d0,0xd0d0d0,0xd0d0d0,0xff90a0,0xffffff,0xd0d0d0,0xd0d0d0,0x908050};
    public static final String[] TECH_NAME={"Saltpetre","Quicksilver","Mainspring","Ground Lens","Piston","Lodestone","Iron Casing","Fuse",
        "Sulphur","Naphtha","Escapement","Mirror","Valve","Voltaic Pile","Gear Train","Ballista Arm","Cordage","Bellows","Retort","Caltrop Case","Rocket Tube","Smoke Pot","Lantern","Anvil Core"};
    public static final String[] TECH_DESC={"Powder: black powder charge","Alchemy: volatile mercury","Clockwork: wound spring","Optics: ground crystal lens","Hydraulics: pressure ram","Galvanics: charged lodestone","Iron shell and housing","Slow-match fuse and trigger",
        "Powder: brimstone","Alchemy: sticky burning oil","Clockwork: timing catch","Optics: polished mirror","Hydraulics: control valve","Galvanics: stacked plates","Clockwork: meshed gears","Ballistics: torsion arm","Rope, wire and netting","Hydraulics: forced air","Alchemy: glass vessel","Iron spikes in a spring case","Powder: sealed rocket tube","Alchemy: smoke-pot","Optics: shuttered lantern","Heavy forged core"};
    public static final int[] TECH_COL={0xc0a060,0xb0c0d0,0xd0a040,0x90e0e0,0x8090a0,0x7080ff,0x909090,0xe08040,
        0xe0d040,0xd09030,0xc09050,0xc0f0ff,0x6090b0,0x6090ff,0xb09060,0xa08060,0xb0a070,0xa0b0c0,0xa0d0a0,0x8a8a8a,0xe06040,0x909090,0xffe090,0x707078};
    public static final int FX_BOLT=0,FX_BLAST=1,FX_CHAIN=2,FX_HEAL=3,FX_WARD=4,FX_SUMMON=5,FX_TURRET=6,FX_SLAM=7,FX_DRAIN=8,
        FX_ZONE=9,FX_METEOR=10,FX_PULL=11,FX_BLINK=12,FX_BUFF=13,FX_FEAR=14,FX_REVIVE=15,FX_MINE=16,FX_SMOKE=17,FX_STUN=18,FX_EXECUTE=19,FX_BARRAGE=20,FX_IMBUE=21,FX_LINE=22,FX_FOCUS=23;
    public static final int F_STAG=1,F_DARK=2,F_HEAL=4,F_CLEAN=8,F_SELF=16,F_REFRESH=32;
    public static final class R { public final int kind,fx,st,flags; public final String name,desc; public final int[] ing; public final float base,cd,cost,rng,rad,x; public final boolean stag,dark;
        R(int kind,String name,int fx,int[] ing,float base,float cd,float cost,float rng,float rad,int st,int flags,float x,String desc){ this.kind=kind;this.name=name;this.fx=fx;this.ing=ing;this.base=base;this.cd=cd;this.cost=cost;this.rng=rng;this.rad=rad;this.st=st;this.flags=flags;this.x=x;this.stag=(flags&F_STAG)!=0;this.dark=(flags&F_DARK)!=0;this.desc=desc; }
        public boolean needsTarget(){ switch(fx){ case FX_BOLT: case FX_BLAST: case FX_CHAIN: case FX_DRAIN: case FX_LINE: case FX_METEOR: case FX_BARRAGE: case FX_EXECUTE: case FX_PULL: return true; case FX_ZONE: return rng>0&&(flags&(F_SELF|F_HEAL))==0; case FX_STUN: return rng>0; default: return false; } }
        public boolean offense(){ return needsTarget(); } }
    static int[] a(int... x){ return x; }
    static R m(String n,int fx,int[] ing,float base,float cd,float cost,float rng,float rad,int st,int fl,float x,String d){ return new R(RUNE,n,fx,ing,base,cd,cost,rng,rad,st,fl,x,d); }
    static R t(String n,int fx,int[] ing,float base,float cd,float cost,float rng,float rad,int st,int fl,float x,String d){ return new R(TECH,n,fx,ing,base,cd,cost,rng,rad,st,fl,x,d); }
    static final int BU=Game.ST_BURN,CH=Game.ST_CHILL,BL=Game.ST_BLEED,SH=Game.ST_SHOCK,SU=Game.ST_SUNDER,PO=Game.ST_POISON;
    // rune ids: 0 Ignis 1 Gelu 2 Fulgur 3 Terra 4 Vita 5 Umbra 6 Anima 7 Nihil 8 Sagitta 9 Orbis 10 Murus 11 Vinculum 12 Lux 13 Ventus 14 Aqua 15 Sanguis 16 Tempus 17 Ferrum 18 Silva 19 Mors
    //          20 Lancea 21 Nubes 22 Pulsus 23 Porta 24 Gladius 25 Cor 26 Oculus 27 Pluvia 28 Caelum 29 Radix
    // tech ids: 0 Saltpetre 1 Quicksilver 2 Mainspring 3 Lens 4 Piston 5 Lodestone 6 Casing 7 Fuse 8 Sulphur 9 Naphtha 10 Escapement 11 Mirror 12 Valve 13 Voltaic 14 Gears 15 Ballista 16 Cordage 17 Bellows 18 Retort 19 Caltrops 20 Rocket 21 Smoke 22 Lantern 23 Anvil
    public static final R[] REC={
        m("Firebolt",FX_BOLT,a(0,8),34,2f,10,24,0,BU,0,0,"A burning dart."),
        m("Fireball",FX_BLAST,a(0,8,9),55,5f,26,24,6f,BU,0,0,"An exploding ball of fire."),
        m("Frost Nova",FX_SLAM,a(1,9),26,7f,18,0,8f,CH,0,0,"A ring of killing cold around you."),
        m("Chain Lightning",FX_CHAIN,a(2,11),30,4f,16,20,8f,SH,0,0,"Lightning leaps from foe to foe."),
        m("Stone Ward",FX_WARD,a(3,10),0,14f,20,0,12f,-1,0,0,"Allies nearby take far less damage for a time."),
        m("Mending Light",FX_HEAL,a(4,9),0,9f,22,0,10f,-1,0,0,"Heals every ally near you."),
        m("Soul Drain",FX_DRAIN,a(5,8,11),40,5f,18,18,0,-1,F_DARK,0,"Tears life from a foe and gives it to you. A dark art."),
        m("Spirit Host",FX_SUMMON,a(6,11,4),0,22f,34,0,0,-1,0,0,"Calls spirit warriors to fight for you."),
        m("Void Rend",FX_BLAST,a(7,8,9,5),150,16f,55,22,8f,-1,F_STAG|F_DARK,0,"Tears a hole in the world. Immense, and unwise."),
        m("Steam Burst",FX_BLAST,a(1,0),40,8f,20,18,7f,CH,F_STAG,0,"Fire meets frost in a scalding, staggering cloud."),
        m("Tempest",FX_BLAST,a(2,9,10),60,14f,40,22,9f,SH,F_STAG,0,"A storm breaks over your foes."),
        t("Powder Bomb",FX_BLAST,a(0,6,7),60,4f,28,20,5.5f,-1,0,0,"A thrown iron charge of black powder."),
        t("Alchemist's Fire",FX_BLAST,a(1,7),24,6f,20,18,6f,BU,0,0,"A flask of liquid fire that clings and burns."),
        t("Clockwork Turret",FX_TURRET,a(2,6,5),0,20f,40,0,0,-1,0,0,"Sets up a spring-driven crossbow turret."),
        t("Sniper's Lens",FX_BOLT,a(3,2),85,5f,26,34,0,-1,0,0,"A long, ground-glass-aimed shot."),
        t("Hydraulic Ram",FX_SLAM,a(4,6),50,6f,24,0,5f,-1,F_STAG,0,"A piston-driven blow that staggers all around you."),
        t("Galvanic Coil",FX_CHAIN,a(5,1),28,3f,22,18,8f,SH,0,0,"An arc of charge jumps between foes."),
        t("Panacea Tonic",FX_HEAL,a(1,6),0,10f,18,0,8f,-1,0,0,"Heals nearby allies and cures their ailments."),
        t("Siege Mortar",FX_BLAST,a(0,4,3,6),170,15f,55,36,7.5f,-1,F_STAG,0,"A heavy shell lobbed a long way."),
        // ---- more runes: fire
        m("Flame Lance",FX_LINE,a(0,20),48,3f,14,22,0,BU,0,0,"A lance of fire through everything in a line."),
        m("Wall of Flame",FX_ZONE,a(0,10,21),18,12f,30,20,5f,BU,0,8f,"A lingering field of fire that burns all within."),
        m("Meteor",FX_METEOR,a(0,28,9),140,16f,48,28,8f,BU,F_STAG,0,"Calls a meteor down after a moment's warning."),
        m("Inferno Pulse",FX_SLAM,a(0,22),45,6f,20,0,6f,BU,0,0,"Flame bursts outward from you."),
        m("Flame Blade",FX_IMBUE,a(0,24),35,20f,16,0,0,BU,0,15f,"Your weapon blazes: bonus damage and burning."),
        m("Fire Rain",FX_BARRAGE,a(0,27),22,9f,28,24,0,BU,0,6f,"Embers fall on many foes at once."),
        m("Phoenix Heart",FX_REVIVE,a(0,4,25),0,40f,50,0,14f,-1,0,0.5f,"Fallen allies rise in flame, at half health."),
        m("Cinder Storm",FX_ZONE,a(0,13,21),22,12f,32,20,7f,BU,0,6f,"A swirling storm of cinders."),
        // frost
        m("Ice Lance",FX_LINE,a(1,20),45,3f,12,22,0,CH,0,0,"A spear of ice through a line of foes."),
        m("Blizzard",FX_ZONE,a(1,21,13),16,14f,34,22,9f,CH,0,8f,"A howling blizzard that chills and cuts."),
        m("Frozen Bulwark",FX_WARD,a(1,10,3),0,16f,26,0,10f,CH,0,1.3f,"Allies are warded and nearby foes chilled."),
        m("Glacial Spike",FX_BOLT,a(1,28,8),110,9f,30,26,0,CH,F_STAG,0,"A huge spike of ice from above."),
        m("Deep Freeze",FX_STUN,a(1,11,29),0,16f,30,0,8f,CH,0,3f,"Everything near you is frozen in place."),
        m("Rime Burst",FX_SLAM,a(1,22),38,6f,16,0,7f,CH,F_STAG,0,"A burst of killing frost."),
        // storm
        m("Thunderclap",FX_SLAM,a(2,22),42,6f,18,0,7f,SH,F_STAG,0,"A staggering crack of thunder."),
        m("Lightning Bolt",FX_BOLT,a(2,8),55,2.5f,14,26,0,SH,0,0,"A single bolt of lightning."),
        m("Storm Call",FX_ZONE,a(2,28,21),26,18f,42,26,10f,SH,0,8f,"A thundercloud that strikes all beneath it."),
        m("Ball Lightning",FX_BLAST,a(2,9,8),62,5f,24,24,5f,SH,0,0,"A crackling sphere of lightning."),
        m("Static Field",FX_ZONE,a(2,21,10),14,14f,24,0,6f,SH,F_SELF,10f,"A shocking field around you."),
        m("Overload",FX_IMBUE,a(2,25,24),45,20f,20,0,0,SH,0,15f,"Your weapon crackles with lightning."),
        // earth
        m("Stone Spike",FX_LINE,a(3,20),50,3f,14,22,0,-1,F_STAG,0,"Spikes burst from the ground in a line."),
        m("Earthquake",FX_SLAM,a(3,22,28),70,14f,36,0,10f,-1,F_STAG,0,"The ground heaves under your foes."),
        m("Rock Fall",FX_METEOR,a(3,28),90,9f,28,24,6f,-1,F_STAG,0,"Boulders crash down after a moment's warning."),
        m("Stone Grasp",FX_STUN,a(3,29,11),0,12f,22,20,6f,-1,0,2.5f,"The earth holds your foes fast."),
        m("Granite Skin",FX_WARD,a(3,25,10),0,18f,22,0,4f,-1,0,2f,"Turn your own skin to stone for a long time."),
        m("Iron Blade",FX_IMBUE,a(17,24),40,18f,14,0,0,SU,0,15f,"Your weapon is edged with iron, shredding armor."),
        // life
        m("Regrowth",FX_ZONE,a(4,21),0.07f,16f,28,0,8f,-1,F_HEAL,10f,"A field that mends all who stand in it."),
        m("Renew",FX_HEAL,a(4,8),0,4f,12,0,6f,-1,0,0.06f,"A quick small heal."),
        m("Resurrection",FX_REVIVE,a(4,6,12,25),0,90f,80,0,20f,-1,0,0.6f,"Raises every fallen ally nearby."),
        m("Sanctuary",FX_ZONE,a(4,10,12),0.05f,30f,45,0,8f,-1,F_HEAL|F_SELF,12f,"A holy ground that mends and protects."),
        m("Vigor",FX_BUFF,a(4,25),8f,18f,24,0,10f,-1,0,12f,"Allies are healed and fight harder."),
        m("Wild Growth",FX_HEAL,a(18,4,22),0,12f,30,0,12f,-1,0,0.2f,"A great wave of healing."),
        // shadow
        m("Shadow Step",FX_BLINK,a(5,23),0,6f,14,20,0,-1,0,0,"Step through shadow to a foe or ahead."),
        m("Night Veil",FX_SMOKE,a(5,25,21),0,20f,24,0,8f,-1,0,8f,"A veil of darkness hides you and your allies."),
        m("Dread",FX_FEAR,a(5,6),0,16f,22,0,10f,-1,0,6f,"Foes lose their nerve and stop fighting."),
        m("Umbral Blades",FX_BARRAGE,a(5,24,27),30,8f,24,14,0,-1,0,5f,"A storm of shadow blades."),
        m("Shadow Prison",FX_STUN,a(5,11,29),0,14f,26,20,5f,-1,0,4f,"Shadow binds foes in place."),
        m("Eclipse",FX_BLAST,a(5,12,9,7),160,20f,60,24,9f,-1,F_STAG|F_DARK,0,"Light and shadow collapse upon your enemies."),
        // spirit
        m("Ghost Wolves",FX_SUMMON,a(6,18,11),0,22f,32,0,0,-1,0,1f,"Spectral wolves hunt for you."),
        m("Soul Shield",FX_WARD,a(6,10,25),0,16f,24,0,8f,-1,0,1.4f,"A shield of spirit protects the company."),
        m("Banish",FX_EXECUTE,a(6,7,8),60,8f,24,22,0,-1,0,0,"Wounded foes are banished outright."),
        m("Rally of Souls",FX_BUFF,a(6,25,22),10f,22f,28,0,12f,-1,0,10f,"Allies are healed and driven on by the dead."),
        // void
        m("Black Hole",FX_PULL,a(7,9,11),18,20f,44,24,9f,-1,0,5f,"Drags everything toward a point of nothing."),
        m("Entropy",FX_ZONE,a(7,16),10,14f,30,22,8f,CH,0,8f,"A field where time slows and things decay."),
        m("Null Ward",FX_WARD,a(7,10),0,18f,24,0,10f,-1,F_CLEAN,1f,"A ward that also strips ailments."),
        m("Annihilate",FX_LINE,a(7,28,20,5),210,24f,70,30,0,-1,F_STAG|F_DARK,0,"A beam of unmaking through a line of foes."),
        // light
        m("Smite",FX_BOLT,a(12,8),50,3f,12,24,0,-1,0,0,"A bolt of pure light."),
        m("Radiance",FX_SLAM,a(12,22),36,7f,18,0,8f,-1,F_STAG,0,"Blinding light bursts around you."),
        m("Holy Ward",FX_WARD,a(12,10,25),0,20f,26,0,10f,-1,F_CLEAN,1.5f,"A blessing that guards and cleanses."),
        m("Sunbeam",FX_LINE,a(12,20,0),95,8f,30,30,0,BU,0,0,"A searing beam of sunlight."),
        m("Judgment",FX_METEOR,a(12,28,9),120,14f,40,26,7f,-1,F_STAG,0,"A pillar of light falls after a moment's warning."),
        // wind
        m("Gale Slash",FX_LINE,a(13,24),32,2f,8,10,0,-1,0,0,"A cutting blade of wind."),
        m("Wind Dash",FX_BLINK,a(13,23),0,5f,10,14,0,-1,0,0,"Rush forward on the wind."),
        m("Cyclone",FX_SLAM,a(13,22,9),35,8f,20,0,8f,-1,F_STAG,0,"A whirlwind throws foes about."),
        m("Tailwind",FX_BUFF,a(13,25),0,16f,18,0,12f,-1,0,10f,"Allies feel the wind at their backs."),
        // water
        m("Tidal Wave",FX_SLAM,a(14,22,28),58,12f,30,0,11f,-1,F_STAG,0,"A wave crashes outward from you."),
        m("Water Jet",FX_LINE,a(14,20),38,2f,8,18,0,-1,0,0,"A pressurised jet of water."),
        m("Purify",FX_HEAL,a(14,4),0,8f,18,0,10f,-1,F_CLEAN,0.08f,"Cleansing water heals and cures."),
        m("Drowning Grasp",FX_STUN,a(14,11),0,12f,20,20,4f,-1,0,2f,"Water coils round a foe and holds it."),
        // blood
        m("Blood Bolt",FX_DRAIN,a(15,8),55,3f,16,22,0,-1,F_DARK,0,"A bolt of blood that heals you."),
        m("Blood Rage",FX_IMBUE,a(15,25,24),60,25f,14,0,0,BL,F_DARK,12f,"Your weapon drinks blood; terrible damage."),
        m("Hemorrhage",FX_LINE,a(15,20,11),70,8f,26,22,0,BL,F_DARK,0,"Opens veins along a line of foes."),
        m("Crimson Tide",FX_ZONE,a(15,21,9),20,16f,34,22,7f,BL,F_DARK,8f,"A pool of blood that bleeds all within."),
        // time
        m("Haste",FX_BUFF,a(16,25),0,18f,20,0,10f,-1,F_REFRESH,12f,"Allies fight faster; their abilities recharge."),
        m("Stasis",FX_STUN,a(16,11,29),0,22f,36,0,6f,-1,0,4f,"Time stops for everything near you."),
        m("Rewind",FX_HEAL,a(16,4,6),0,40f,40,0,10f,-1,F_REFRESH,0.3f,"Wounds and cooldowns turn back."),
        m("Time Warp",FX_ZONE,a(16,21,7),22,24f,40,24,10f,CH,0,8f,"A field where time crawls."),
        // iron
        m("Steel Rain",FX_BARRAGE,a(17,27,8),24,9f,30,26,0,-1,0,8f,"Needles of steel fall on many foes."),
        m("Iron Skin",FX_WARD,a(17,10,25),0,18f,22,0,4f,-1,0,2.2f,"Your skin hardens to iron."),
        m("Shatter",FX_SLAM,a(17,22,3),64,8f,26,0,6f,SU,F_STAG,0,"A blow that shatters armor."),
        // wild
        m("Entangle",FX_STUN,a(18,29,11),0,14f,24,20,8f,-1,0,3f,"Roots drag at every foe."),
        m("Treant",FX_SUMMON,a(18,3,4),0,30f,40,0,0,-1,0,2f,"A great tree-guardian fights for you."),
        m("Thorn Volley",FX_BARRAGE,a(18,8,27),22,7f,22,24,0,PO,0,7f,"Poisoned thorns fall like rain."),
        m("Spore Cloud",FX_ZONE,a(18,21,19),18,12f,28,20,7f,PO,0,8f,"A cloud of choking spores."),
        m("Beast Call",FX_SUMMON,a(18,6,25),0,26f,34,0,0,-1,0,1f,"Wild wolves answer your call."),
        // death
        m("Raise Dead",FX_SUMMON,a(19,11,25),0,24f,36,0,0,-1,F_DARK,3f,"The dead rise to serve you."),
        m("Death Coil",FX_DRAIN,a(19,8,15),70,4f,20,22,0,-1,F_DARK,0,"A coil of death energy that feeds you."),
        m("Plague",FX_ZONE,a(19,21,9),24,18f,38,24,9f,PO,F_DARK,9f,"A pestilent cloud on your enemies."),
        m("Reaper's Touch",FX_EXECUTE,a(19,24),70,6f,18,8,0,-1,F_DARK,0,"A touch that finishes the wounded."),
        m("Finger of Death",FX_EXECUTE,a(19,26,20,7),220,22f,60,28,0,-1,F_DARK,0,"Points at a foe and ends it."),
        // marks, volleys, misc
        m("Hunter's Mark",FX_BOLT,a(26,8),20,5f,8,26,0,SU,0,0,"Marks a foe so it takes more damage."),
        m("Seeking Barrage",FX_BARRAGE,a(26,27,8,0),28,14f,44,28,0,BU,0,10f,"A swarm of homing fire."),
        m("Arcane Missiles",FX_BARRAGE,a(8,27),20,5f,16,24,0,-1,0,5f,"A handful of seeking bolts."),
        m("Arcane Burst",FX_SLAM,a(9,22),30,4f,12,0,6f,-1,0,0,"A plain burst of force."),
        m("Meditation",FX_FOCUS,a(6,16,25),0,45f,0,0,0,-1,0,0,"A moment of calm restores your mana."),
        // ---- more tech: powder
        t("Grenade Volley",FX_BARRAGE,a(0,6,16),38,8f,34,20,0,-1,0,4f,"A string of thrown grenades."),
        t("Hand Cannon",FX_BOLT,a(0,6,2),100,5f,30,18,0,-1,F_STAG,0,"A short, brutal iron cannon."),
        t("Rocket Barrage",FX_BARRAGE,a(20,0,7),36,10f,38,30,0,BU,0,6f,"A salvo of black-powder rockets."),
        t("Fire Pot",FX_ZONE,a(9,6),22,10f,24,18,5f,BU,0,8f,"A pot of burning naphtha."),
        t("Flamethrower",FX_LINE,a(9,17,12),60,3f,22,12,0,BU,0,0,"A hissing jet of burning oil."),
        t("Powder Keg Trap",FX_MINE,a(0,16,7),110,8f,26,0,5f,-1,F_STAG,1f,"A buried keg that blows when stepped on."),
        t("Sulphur Bomb",FX_ZONE,a(8,18),18,10f,24,20,6f,PO,0,8f,"A choking yellow cloud."),
        t("Black Powder Barrel",FX_BLAST,a(8,0,6,7),150,14f,50,20,8f,-1,F_STAG,0,"A whole barrel of powder, thrown."),
        t("Smoke Bomb",FX_SMOKE,a(21,7),0,18f,16,0,8f,-1,0,8f,"A smoke-pot that hides your company."),
        t("Flashbang",FX_STUN,a(11,8),0,12f,18,0,7f,-1,0,2f,"A flash and a bang that stuns."),
        // clockwork
        t("Spring Caltrops",FX_MINE,a(19,2),40,6f,14,0,4f,BL,0,3f,"Springs scatter spiked caltrops."),
        t("Clockwork Knight",FX_SUMMON,a(14,2,6,23),0,35f,55,0,0,-1,0,4f,"A heavy iron automaton to fight beside you."),
        t("Escapement Bomb",FX_METEOR,a(10,0),80,7f,22,22,6f,-1,0,0,"A timed charge that goes off after a moment."),
        t("Spring Boots",FX_BLINK,a(2,4,14),0,6f,14,16,0,-1,0,0,"A spring-driven leap."),
        t("Repeater Crossbow",FX_BARRAGE,a(15,2,10),30,5f,24,26,0,-1,0,5f,"A fast spring-loaded crossbow."),
        t("Ballista Turret",FX_TURRET,a(15,6,2,14),0,28f,50,0,0,-1,0,1f,"A heavy turret that hits hard."),
        // optics
        t("Death Ray",FX_LINE,a(3,11,13),120,8f,36,30,0,SH,0,0,"A focused beam through a line of foes."),
        t("Focus Beam",FX_BOLT,a(11,3),60,3f,18,28,0,BU,0,0,"Sunlight burnt through a lens."),
        t("Spyglass Mark",FX_BOLT,a(3,22),18,5f,10,34,0,SU,0,0,"Spots the weak point of a distant foe."),
        t("Blinding Lantern",FX_STUN,a(22,11),0,14f,16,0,9f,-1,0,2f,"A shuttered lantern opened in their faces."),
        // hydraulics
        t("Water Cannon",FX_LINE,a(12,4,17),45,4f,20,16,0,-1,F_STAG,0,"A hard jet of water."),
        t("Pressure Wave",FX_SLAM,a(12,4,6),70,9f,34,0,7f,-1,F_STAG,0,"A burst of compressed water."),
        t("Pneumatic Hammer",FX_EXECUTE,a(23,4),90,6f,24,6,0,-1,F_STAG,0,"A piston hammer that finishes the wounded."),
        t("Steam Vent",FX_ZONE,a(12,17),16,12f,22,0,6f,BU,F_SELF,6f,"Scalding steam vents around you."),
        // galvanics
        t("Tesla Turret",FX_TURRET,a(13,5,6,14),0,30f,52,0,0,-1,0,2f,"A coil turret that arcs lightning."),
        t("Arc Whip",FX_CHAIN,a(13,16),36,3f,18,18,10f,SH,0,0,"A crackling whip of charge."),
        t("Magnet Pull",FX_PULL,a(5,4),20,12f,24,20,9f,-1,0,3f,"A huge lodestone drags armored foes in."),
        t("Storm Capacitor",FX_SLAM,a(13,5),56,7f,24,0,7f,SH,0,0,"Stored charge released around you."),
        t("Static Net",FX_STUN,a(5,16,6),0,14f,28,0,7f,SH,0,2.5f,"A charged net holds foes fast."),
        // alchemy
        t("Elixir of Might",FX_BUFF,a(18,1),0,20f,20,0,10f,-1,0,14f,"A potion that makes allies hit harder."),
        t("Healing Draught",FX_HEAL,a(18,6),0,8f,16,0,8f,-1,0,0.22f,"A fast, strong potion."),
        t("Acid Flask",FX_BOLT,a(18,8,6),50,3f,14,20,0,SU,0,0,"An acid that eats armor."),
        t("Philosopher's Fire",FX_BLAST,a(18,9,1,7),140,14f,46,22,7f,BU,F_STAG,0,"The alchemist's masterwork fire."),
        t("Antidote Smoke",FX_HEAL,a(18,21),0,10f,14,0,10f,-1,F_CLEAN,0.05f,"A soothing smoke that cures ailments."),
        t("Caustic Mist",FX_ZONE,a(18,17),16,10f,20,18,7f,PO,0,8f,"A bellows-driven poison mist."),
        t("Quicksilver Tonic",FX_BUFF,a(1,2),0,20f,22,0,8f,-1,F_REFRESH,12f,"A tonic that quickens hands and recharges devices."),
        t("Revival Tonic",FX_REVIVE,a(18,1,13),0,60f,40,0,12f,-1,0,0.5f,"A galvanic jolt and a tonic raises the fallen."),
        t("Overclock",FX_IMBUE,a(14,13),40,25f,20,0,0,SH,0,12f,"Your weapon arm is wired for lightning."),
        t("Heat Vent",FX_FOCUS,a(17,12,6),0,30f,0,0,0,-1,0,0,"Vent heat at once."),
        t("Anvil Strike",FX_SLAM,a(23,6,4),80,10f,36,0,6f,-1,F_STAG,0,"A forged hammer blow on the ground."),
        t("Chain Shot",FX_LINE,a(16,15,6),55,5f,22,24,0,-1,F_STAG,0,"A weighted chain through a line of foes."),
        t("Net Launcher",FX_STUN,a(16,15),0,12f,20,22,4f,-1,0,3f,"A net fired from a ballista arm."),
        t("Minefield",FX_MINE,a(19,0,7),70,20f,40,0,4.5f,-1,F_STAG,3f,"Scatters several buried mines."),
        t("Smoke and Mirrors",FX_SMOKE,a(21,11),0,24f,20,0,10f,-1,0,10f,"A smokescreen lit to dazzle."),
        t("Iron Barricade",FX_WARD,a(6,23,16),0,20f,24,0,8f,-1,0,1.5f,"A bolt-down shield wall."),
        t("Oil Slick",FX_ZONE,a(9,12),6f,10f,16,18,7f,CH,0,10f,"A slippery pool of oil that slows foes."),
        t("Rocket Swarm",FX_BARRAGE,a(20,0,14,6),40,22f,60,34,0,BU,F_STAG,12f,"A siege rack of rockets."),
        t("Thunder Cannon",FX_BLAST,a(13,0,6,11),160,16f,56,30,7f,SH,F_STAG,0,"A galvanic cannon that cracks like a storm.")
    };
    // ---- discovery and affinity ----
    public static final int[] RUNE_TIER={1,1,1,1,1,2,2,3,1,1,1,1,2,2,2,3,4,2,2,3,2,2,2,3,2,3,3,3,4,3};
    public static final int[] TECH_TIER={1,1,1,1,1,1,1,1,2,2,3,2,2,3,3,3,2,2,2,2,3,2,2,4};
    public static final int[] AFF_MAGIC={0,0,0,2,0,1,2,0,2,1,2,1,1,0,2,0,2,0,0,0,0,0,0,0};
    public static final int[] AFF_TECH={0,1,2,0,2,0,0,0,0,2,0,0,1,1,0,1,0,1,2,0,0,0,0,0};
    public final boolean[] knownR=new boolean[RUNE_NAME.length],knownT=new boolean[TECH_NAME.length]; public int expFailsR,expFailsT;
    { for(int i=0;i<RUNE_TIER.length;i++) knownR[i]=RUNE_TIER[i]==1; for(int i=0;i<TECH_TIER.length;i++) knownT[i]=TECH_TIER[i]==1; }
    public boolean known(int kind,int type){ boolean[] k=kind==RUNE?knownR:knownT; return type>=0&&type<k.length&&k[type]; }
    public int tierOf(int kind,int type){ return kind==RUNE?RUNE_TIER[type]:TECH_TIER[type]; }
    public int affinity(Game.Unit u,int kind){ int[] t=kind==RUNE?AFF_MAGIC:AFF_TECH; return u.cls>=0&&u.cls<t.length?t[u.cls]:0; }
    public int naturalCap(Game.Unit u,int kind){ int a=affinity(u,kind); return NATURAL_CAP+(a==2?4:a==1?2:0); }
    public void initSkills(Game.Unit u){ u.arc=Math.max(1,1+affinity(u,RUNE)); u.eng=Math.max(1,1+affinity(u,TECH)); }
    public ArrayList<Integer> unknownTypes(int kind,int maxTier){ ArrayList<Integer> l=new ArrayList<>(); int n=names(kind).length; for(int i=0;i<n;i++) if(!known(kind,i)&&tierOf(kind,i)<=maxTier) l.add(i); return l; }
    public int expGold(int kind){ int k=0; boolean[] a=kind==RUNE?knownR:knownT; for(boolean b:a) if(b) k++; return (int)(120*Math.pow(1+k,1.25)); }
    public float expChance(Game.Unit u,int kind){ return Math.min(0.9f,0.3f+0.03f*skillOf(u,kind)+0.04f*affinity(u,kind)); }
    public String expBlock(Game.Unit u,int kind){ if(u==null||u.kind!=0) return "Heroes only"; if(near(kind)==null) return "Stand in a settlement with a "+(kind==RUNE?"Sanctum":"Forge"); if(unknownTypes(kind,nearLevel(kind)+1).isEmpty()) return unknownTypes(kind,99).isEmpty()?"Everything is known":"Needs a better "+(kind==RUNE?"Sanctum":"Forge"); if(g.gold<expGold(kind)) return "Not enough gold"; return null; }
    /** an experiment at the facility; returns the discovered type or -1 */
    public int experiment(Game.Unit u,int kind){ if(expBlock(u,kind)!=null) return -1; g.gold-=expGold(kind); ArrayList<Integer> c=unknownTypes(kind,nearLevel(kind)+1); int fails=kind==RUNE?expFailsR:expFailsT; boolean ok=fails>=2||g.rng.nextFloat()<expChance(u,kind);
        if(!ok){ if(kind==RUNE) expFailsR++; else expFailsT++; skillXp(u,kind,2); g.say("The experiment fails, but teaches something."); return -1; }
        if(kind==RUNE) expFailsR=0; else expFailsT=0; int t=c.get(g.rng.nextInt(c.size())); learn(kind,t,"discovers"); skillXp(u,kind,5); return t; }
    void learn(int kind,int type,String verb){ (kind==RUNE?knownR:knownT)[type]=true; g.say((verb.equals("discovers")?"Discovery! ":"")+"You learn to craft the "+(kind==RUNE?RUNE_NAME[type]+" rune":TECH_NAME[type])+"."); }
    /** slain bosses sometimes carry a tome or schematic */
    /** teaches a random undiscovered part of at most this tier; false if nothing is left to find */
    public boolean grantTome(int maxTier,String verb){ int kind=g.rng.nextBoolean()?RUNE:TECH; ArrayList<Integer> c=unknownTypes(kind,maxTier); if(c.isEmpty()){ kind=1-kind; c=unknownTypes(kind,maxTier); } if(c.isEmpty()) return false; learn(kind,c.get(g.rng.nextInt(c.size())),verb); return true; }
    /** a tome offered by a merchant: kind*100+type, or -1 if nothing suitable is unknown */
    public int pickTome(int maxTier){ int kind=g.rng.nextBoolean()?RUNE:TECH; ArrayList<Integer> c=unknownTypes(kind,maxTier); if(c.isEmpty()){ kind=1-kind; c=unknownTypes(kind,maxTier); } if(c.isEmpty()) return -1; return kind*100+c.get(g.rng.nextInt(c.size())); }
    public String tomeName(int arg){ int kind=arg/100,t=arg%100; return "Tome: "+(kind==RUNE?RUNE_NAME[t]+" rune":TECH_NAME[t]+" schematic"); }
    public int tomePrice(int arg){ int kind=arg/100,t=arg%100; int tier=tierOf(kind,t); return (int)(180*tier*tier*g.renownDisc()); }
    public boolean readTome(int arg){ int kind=arg/100,t=arg%100; if(known(kind,t)) return false; learn(kind,t,"tome"); return true; }
    public void bossLore(Game.Unit boss,Game.Unit killer){ if(g.rng.nextFloat()>0.4f) return; grantTome(Math.max(1,Math.min(4,1+(killer!=null?killer.level:1)/10)),"tome"); }

    public static final class Relic { public int id,kind,type,lvl; public Game.Unit holder;
        public String name(){ return (kind==RUNE?RUNE_NAME[type]+" Rune":TECH_NAME[type])+" Lv"+lvl; }
        public int color(){ return kind==RUNE?RUNE_COL[type]:TECH_COL[type]; } }
    final Game g; public final ArrayList<Relic> relics=new ArrayList<>(); int nextId=1;
    public Lore(Game g){ this.g=g; }
    public static String[] names(int kind){ return kind==RUNE?RUNE_NAME:TECH_NAME; }
    public static String[] descs(int kind){ return kind==RUNE?RUNE_DESC:TECH_DESC; }
    public static int skillOf(Game.Unit u,int kind){ return kind==RUNE?u.arc:u.eng; }

    // ---- items and slots ----
    public Relic give(int kind,int type,int lvl){ if(type>=0&&type<names(kind).length) (kind==RUNE?knownR:knownT)[type]=true; Relic r=new Relic(); r.id=nextId++; r.kind=kind; r.type=type; r.lvl=Math.max(1,Math.min(MAXLV,lvl)); relics.add(r); return r; }
    public ArrayList<Relic> stash(int kind){ ArrayList<Relic> l=new ArrayList<>(); for(Relic r:relics) if(r.holder==null&&r.kind==kind) l.add(r); return l; }
    public Relic[] slots(Game.Unit u,int kind){ return kind==RUNE?u.runes:u.techs; }
    public boolean equip(Game.Unit u,Relic r,int slot){ if(u==null||r==null||u.kind!=0||r.holder!=null||!relics.contains(r)) return false; Relic[] sl=slots(u,r.kind); if(slot<0){ for(int i=0;i<SLOTS;i++) if(sl[i]==null){ slot=i; break; } } if(slot<0||slot>=SLOTS) return false; if(sl[slot]!=null) unequip(u,r.kind,slot); sl[slot]=r; r.holder=u; return true; }
    public boolean unequip(Game.Unit u,int kind,int slot){ Relic[] sl=slots(u,kind); if(slot<0||slot>=SLOTS||sl[slot]==null) return false; sl[slot].holder=null; sl[slot]=null; return true; }
    public void unequipAll(Game.Unit u){ for(int k=0;k<2;k++) for(int i=0;i<SLOTS;i++) unequip(u,k,i); }
    Relic find(Relic[] sl,int type){ Relic best=null; for(Relic r:sl) if(r!=null&&r.type==type&&(best==null||r.lvl>best.lvl)) best=r; return best; }

    // ---- recipes ----
    /** weighted average ingredient level (core counts double), 0 if any ingredient is not equipped */
    public float power(Game.Unit u,R r){ if(u==null||u.kind!=0) return 0f; Relic[] sl=slots(u,r.kind); float sum=0,w=0; for(int k=0;k<r.ing.length;k++){ Relic f=find(sl,r.ing[k]); if(f==null) return 0f; float wt=k==0?2f:1f; sum+=f.lvl*wt; w+=wt; } return sum/w; }
    public float scale(Game.Unit u,R r){ float p=power(u,r); if(p<=0f) return 0f; int af=affinity(u,r.kind); return (1f+0.35f*(p-1f))*(1f+0.03f*skillOf(u,r.kind))*(af==2?1.2f:af==1?1.08f:1f); }
    public ArrayList<Integer> abilities(Game.Unit u){ ArrayList<Integer> l=new ArrayList<>(); if(u==null||u.kind!=0) return l; for(int i=0;i<REC.length;i++) if(power(u,REC[i])>0f) l.add(i); return l; }
    public float cooldownOf(Game.Unit u,R r){ return r.cd*Math.max(0.4f,1f-0.02f*skillOf(u,r.kind)); }

    // ---- resources ----
    public float maxMana(Game.Unit u){ return 30f+6f*u.arc+2f*u.level; }
    public float manaRegen(Game.Unit u){ return (2.5f+0.3f*u.arc+0.8f*facAt(u,RUNE))*g.folk.manaMul(u); }
    /** level of the Sanctum/Forge in an owned settlement within 60 m of this unit (ley-well and cooling perks) */
    public int facAt(Game.Unit u,int kind){ if(g.owned.isEmpty()) return 0; int best=0; for(Map.Entry<String,Game.Own> e:g.owned.entrySet()){ int lv=kind==RUNE?e.getValue().sanctum:e.getValue().forge; if(lv<=best) continue; World.Poi p=g.findPoi(e.getKey()); if(p!=null&&p.dist(u.x,u.z)<60f) best=lv; } return best; }
    public float heatDecay(Game.Unit u){ return 7f+0.4f*u.eng+1.5f*facAt(u,TECH); }
    public float heatCost(Game.Unit u,R r){ return r.cost*Math.max(0.5f,1f-0.015f*u.eng); }

    public void tick(Game.Unit u,float dt){ if(u.kind==1){ specTick(u,dt); return; } if(u.kind!=0||u.dead) return; float mm=maxMana(u); if(u.mana<0f) u.mana=mm; u.mana=Math.min(mm,u.mana+manaRegen(u)*dt); if(u.heat>0f) u.heat=Math.max(0f,u.heat-heatDecay(u)*dt);
        if(u.loreGcd>0) u.loreGcd-=dt; if(u.loreImbT>0) u.loreImbT-=dt; for(int i=0;i<u.lcd.length;i++) if(u.lcd[i]>0) u.lcd[i]-=dt;
        if(u.castT>0f){ if(u.dead||u.down||u.stun>0f){ u.castT=0f; u.castTg=null; } else { u.castT-=dt; if(u.castT<=0f){ u.castT=0f; resolveRune(u,u.castId,u.castTg,u.castShip); u.castTg=null; u.castShip=null; } } }
        if(u!=g.active&&u.team!=null&&!u.team.crew&&u.castT<=0f&&!u.down){ u.loreAi-=dt; if(u.loreAi<=0f){ u.loreAi=0.9f+g.rng.nextFloat()*0.4f; aiCast(u); } } }

    // ---- casting ----
    Game.Unit targetFor(Game.Unit u,R r){ if(!r.needsTarget()) return null; Game.Unit t=u.target!=null&&!u.target.dead&&u.target.kind==2&&!u.target.prey()&&dist(u,u.target)<=r.rng?u.target:null; if(t==null) t=g.nearestHostile(u,r.rng); if(t!=null&&dist(u,t)>r.rng) t=null; return t; }
    // ---- spells and devices against ships ----
    /** an officer's equipped runes and tech lend the ship {gun dmg, reload cut, speed, hull, repair/s}: tech arms the guns, runes ward and drive the hull */
    public float[] shipBonus(Game.Unit h){ float rs=0f,ts=0f; if(h!=null){ for(Relic r:h.runes) if(r!=null) rs+=r.lvl; for(Relic r:h.techs) if(r!=null) ts+=r.lvl; } return new float[]{0.003f*ts,0.0015f*ts,0.0015f*rs,0.002f*rs,0.00004f*rs}; }
    boolean atSea(){ return g.sea!=null&&(g.sea.sailing||g.sea.arenaActive); }
    Sea.Ship shipTargetFor(Game.Unit u,R r){ if(!atSea()||!r.needsTarget()) return null; Sea.Ship best=null; float bd=Float.MAX_VALUE; for(Sea.Ship s:g.sea.ships){ if(s.team==0||!s.alive()) continue; float dx=s.x-u.x,dz=s.z-u.z,d=(float)Math.sqrt(dx*dx+dz*dz)-s.len()*0.4f; if(d<=r.rng&&d<bd){ bd=d; best=s; } } return best; }
    Game.Unit proxyAt(Sea.Ship s){ Game.Unit p=g.makeFoe(Defs.ORC,1,s.x,s.z); p.maxhp=p.hp=1e9f; p.kind=2; return p; }
    void shipDamage(Game.Unit u,R r,float s,float dmg,float cx,float cz,Sea.Ship st,float dx,float dz){ if(!atSea()) return; float d=dmg*0.9f; switch(r.fx){
            case FX_BOLT: case FX_DRAIN: case FX_EXECUTE: if(st!=null) g.sea.hit(st,d,0,st.x,2f,st.z); break;
            case FX_BARRAGE: if(st!=null){ int n=Math.min(16,(int)(r.x>0f?r.x:5f)+(int)(s/3f)); for(int i=0;i<n;i++) g.sea.hit(st,d,0,st.x+g.rng.nextFloat()*4-2f,2f,st.z+g.rng.nextFloat()*4-2f); } break;
            case FX_CHAIN: { int n=3+(int)(s/2f); int done=0; if(st!=null){ g.sea.hit(st,d,0,st.x,2f,st.z); done=1; for(Sea.Ship o:new ArrayList<>(g.sea.ships)){ if(done>=n) break; if(o==st||o.team==0||!o.alive()) continue; float ex=o.x-st.x,ez=o.z-st.z; if(ex*ex+ez*ez<30f*30f){ d*=0.9f; g.sea.hit(o,d,0,o.x,2f,o.z); done++; } } } break; }
            case FX_LINE: { float len=Math.min(r.rng,40f),dl=(float)Math.sqrt(dx*dx+dz*dz); if(dl<0.01f) break; dx/=dl; dz/=dl; for(Sea.Ship o:new ArrayList<>(g.sea.ships)){ if(o.team==0||!o.alive()) continue; float ox=o.x-u.x,oz=o.z-u.z,along=ox*dx+oz*dz; if(along<0||along>len+o.len()*0.5f) continue; if(Math.abs(ox*dz-oz*dx)<o.len()*0.35f+2f) g.sea.hit(o,d,0,o.x,2f,o.z); } break; }
            case FX_BLAST: case FX_METEOR: case FX_SLAM: { float rad=r.rad; for(Sea.Ship o:new ArrayList<>(g.sea.ships)){ if(o.team==0||!o.alive()) continue; float ex=o.x-cx,ez=o.z-cz; float dd=(float)Math.sqrt(ex*ex+ez*ez); if(dd<=rad+o.len()*0.4f) g.sea.hit(o,d*(1f-0.3f*Math.min(1f,dd/Math.max(1f,rad+o.len()*0.4f))),0,o.x,2f,o.z); } break; }
            default: break; } }
    static float dist(Game.Unit a,Game.Unit b){ float dx=a.x-b.x,dz=a.z-b.z; return (float)Math.sqrt(dx*dx+dz*dz); }
    public String castBlock(Game.Unit u,int id){ if(id<0||id>=REC.length) return "Unknown"; R r=REC[id]; if(u==null||u.dead||u.down) return "Down"; if(u.stun>0) return "Stunned"; if(u.castT>0) return "Casting"; if(power(u,r)<=0f) return "Not equipped"; if(u.lcd[id]>0) return "Recharging"; if(u.loreGcd>0) return "Wait";
        if(r.kind==RUNE&&u.mana<r.cost*0.5f) return "Not enough mana"; if(r.needsTarget()&&targetFor(u,r)==null&&shipTargetFor(u,r)==null) return "No target in range"; return null; }
    public boolean cast(Game.Unit u,int id){ String why=castBlock(u,id); if(why!=null){ if(u==g.active&&!why.equals("Wait")&&!why.equals("Casting")) g.say(REC[id>=0&&id<REC.length?id:0].name+": "+why+"."); return false; }
        R r=REC[id]; Game.Unit tg=targetFor(u,r); Sea.Ship sh=tg==null?shipTargetFor(u,r):null; u.loreGcd=0.45f; if(sh!=null) tg=null;
        if(r.kind==RUNE){ u.castT=0.35f+r.cost/70f; u.castId=id; u.castTg=tg; u.castShip=sh; if(tg!=null||sh!=null){ float dx=(tg!=null?tg.x:sh.x)-u.x,dz=(tg!=null?tg.z:sh.z)-u.z; u.face=(float)Math.atan2(dx,dz); } g.fx(1,u.x,u.y+1f,u.z,0,0,1.2f,u.castT,RUNE_COL[r.ing[0]]); return true; }
        float add=heatCost(u,r); if(r.fx==FX_FOCUS) add=0f; if(u.heat+add>100f){ u.heat=70f; u.stun=Math.max(u.stun,1.5f); g.hurt(null,u,u.maxhp*0.05f,0xff8030,false); g.floatText(u.x,u.y+3f,u.z,"MISFIRE",0xff8030); g.snd(Sfx.HIT,u.x,u.z); u.lcd[id]=cooldownOf(u,r)*0.5f; return true; }
        u.heat+=add; u.lcd[id]=cooldownOf(u,r); effectAt(u,r,tg,sh); practice(u,r.kind); return true; }
    void resolveRune(Game.Unit u,int id,Game.Unit tg,Sea.Ship sh){ R r=REC[id]; if(power(u,r)<=0f) return; if(sh!=null&&(!sh.alive()||!atSea())) sh=null; if(r.needsTarget()&&sh==null&&(tg==null||tg.dead||dist(u,tg)>r.rng+3f)){ tg=targetFor(u,r); if(tg==null) sh=shipTargetFor(u,r); if(tg==null&&sh==null){ g.floatText(u.x,u.y+3f,u.z,"fizzle",0xa0a0c0); return; } }
        float cost=r.cost; if(u.mana<cost){ float def=cost-u.mana; u.mana=0f; g.hurt(null,u,def*1.2f*(1f+0.05f*u.level),0xa060ff,false); if(def>cost*0.3f){ u.stun=Math.max(u.stun,1f); g.floatText(u.x,u.y+3f,u.z,"BACKLASH",0xc080ff); } } else u.mana-=cost;
        u.lcd[id]=cooldownOf(u,r); effectAt(u,r,tg,sh); practice(u,r.kind); }
    void practice(Game.Unit u,int kind){ g.folk.onCast(u); int sk=skillOf(u,kind); if(sk>=naturalCap(u,kind)) return; if(kind==RUNE){ u.arcXp+=affinity(u,kind)==2?2:1; if(u.arcXp>=8*(u.arc+1)){ u.arcXp=0; u.arc++; if(u==g.active||u.team==g.active.team) g.say(u.name+"'s Arcana grows to "+u.arc+"."); } } else { u.engXp+=affinity(u,kind)==2?2:1; if(u.engXp>=8*(u.eng+1)){ u.engXp=0; u.eng++; if(u==g.active||u.team==g.active.team) g.say(u.name+"'s Engineering grows to "+u.eng+"."); } } }

    // ---- ground fields, mines and delayed strikes ----
    public static final class Zone { float x,z,r,life,t,dmg,arm,heal; int st,kind,col; boolean stag,clean; Game.Unit owner; }
    public final ArrayList<Zone> zones=new ArrayList<>();
    Zone zone(Game.Unit u,int kind,float x,float z,float r,float life,float dmg,int st,int col){ Zone q=new Zone(); q.owner=u; q.kind=kind; q.x=x; q.z=z; q.r=r; q.life=life; q.dmg=dmg; q.st=st; q.col=col; if(zones.size()>60) zones.remove(0); zones.add(q); return q; }
    // ---- enemy sorcery: dark mages and wraiths ground-mark a blast you can step out of ----
    public static final class FoeBlast { public float x,z,t,rad,dmg; public int col; public Game.Unit owner; }
    public final ArrayList<FoeBlast> foeBlasts=new ArrayList<>();
    public static boolean caster(Game.Unit u){ return u.cls==Defs.DMAGE||(u.boss&&u.cls==Defs.WRAITH); }
    void foeTick(Game.Unit u,float dt){ if(!caster(u)||u.dead||u.down||u.stun>0f) return; u.specT-=dt; if(u.specT>0f) return;
        Game.Unit tg=g.nearestHostile(u,24f); if(tg==null||dist(u,tg)<4f){ u.specT=1.2f; return; }
        u.specT=(u.boss?5f:8f)*(0.85f+0.3f*g.rng.nextFloat()); int n=u.boss?3:1; for(int i=0;i<n;i++){ if(foeBlasts.size()>=12) break; FoeBlast b=new FoeBlast(); float ox=i==0?0f:(g.rng.nextFloat()-0.5f)*10f,oz=i==0?0f:(g.rng.nextFloat()-0.5f)*10f; b.x=tg.x+tg.vx*0.6f+ox; b.z=tg.z+tg.vz*0.6f+oz; b.t=1.5f; b.rad=u.boss?5.5f:4.2f; b.dmg=g.atkDamage(u)*(u.boss?1.8f:2.4f); b.col=u.cls==Defs.WRAITH?0x60d0ff:0xff6030; b.owner=u; foeBlasts.add(b); g.fx(1,b.x,g.world.height(b.x,b.z)+0.2f,b.z,0,0,b.rad,b.t,b.col); }
        u.face=(float)Math.atan2(tg.x-u.x,tg.z-u.z); g.snd(Sfx.ZAP,u.x,u.z); g.floatText(u.x,u.y+3f,u.z,"casting",0xc0a0ff); }
    public void foeBlastTick(float dt){ for(int i=foeBlasts.size()-1;i>=0;i--){ FoeBlast b=foeBlasts.get(i); b.t-=dt; if(b.owner==null||b.owner.dead){ foeBlasts.remove(i); continue; } if(b.t>0f) continue; foeBlasts.remove(i);
            g.fx(1,b.x,g.world.height(b.x,b.z)+0.3f,b.z,0,0,b.rad*1.3f,0.45f,b.col); g.fx(5,b.x,g.world.height(b.x,b.z),b.z,0,0,b.rad,0.8f,b.col); g.snd(Sfx.HIT,b.x,b.z);
            for(Game.Unit o:new ArrayList<>(g.units)){ if(o.dead||o.down||o.kind==2||o.prey()) continue; float dx=o.x-b.x,dz=o.z-b.z; if(dx*dx+dz*dz>(b.rad+o.radius())*(b.rad+o.radius())) continue; g.hurt(b.owner,o,b.dmg,b.col,false); } } }
    public void worldTick(float dt){ foeBlastTick(dt); if(zones.isEmpty()) return; for(int i=zones.size()-1;i>=0;i--){ Zone q=zones.get(i); q.life-=dt; q.t+=dt; Game.Unit ow=q.owner; if(ow==null||ow.dead) { zones.remove(i); continue; }
            switch(q.kind){
                case 0: case 2: { if(q.kind==2) for(Game.Unit o:g.units){ if(o.dead||o.down||o.kind!=2||o.boss||o.prey()) continue; float dx=q.x-o.x,dz=q.z-o.z,d=(float)Math.sqrt(dx*dx+dz*dz); if(d>q.r||d<0.8f) continue; float k=Math.min(d,5f*dt)/d; o.x+=dx*k; o.z+=dz*k; o.y=g.world.height(o.x,o.z); }
                    if(q.t>=0.5f){ q.t=0f; g.fx(1,q.x,g.world.height(q.x,q.z)+0.4f,q.z,0,0,q.r*0.6f,0.5f,q.col); g.fx(q.kind==2?9:5,q.x,g.world.height(q.x,q.z),q.z,0,0,q.r*0.9f,0.6f,q.col); for(Game.Unit o:new ArrayList<>(g.units)){ if(o.dead||o.down||o.kind!=2||o.prey()) continue; float dx=o.x-q.x,dz=o.z-q.z; if(dx*dx+dz*dz>(q.r+o.radius())*(q.r+o.radius())) continue; g.hurt(ow,o,q.dmg*0.5f,q.col,false); if(!o.dead&&q.st>=0) g.applyStatus(ow,o,q.st,Math.max(1f,q.dmg)); } } break; }
                case 1: { if(q.t>=0.5f){ q.t=0f; g.fx(1,q.x,g.world.height(q.x,q.z)+0.3f,q.z,0,0,q.r*0.6f,0.5f,0x80ff90); g.fx(5,q.x,g.world.height(q.x,q.z),q.z,0,0,q.r*0.9f,0.8f,0x80ff90); for(Game.Unit o:g.units){ if(o.kind==2||o.dead||o.down) continue; float dx=o.x-q.x,dz=o.z-q.z; if(dx*dx+dz*dz>q.r*q.r) continue; o.hp=Math.min(o.maxhp,o.hp+o.maxhp*q.heal*0.5f); if(q.clean) g.cleanse(o); if(q.dmg>0) o.guard=Math.max(o.guard,1.2f); } } break; }
                case 3: { if(q.arm>0f){ q.arm-=dt; break; } for(Game.Unit o:g.units){ if(o.dead||o.down||o.kind!=2||o.prey()) continue; float dx=o.x-q.x,dz=o.z-q.z; if(dx*dx+dz*dz<(q.r*0.6f)*(q.r*0.6f)){ boom(ow,q); q.life=0; break; } } break; }
                case 4: { if(q.life<=0f) boom(ow,q); else if(q.t>=0.3f){ q.t=0f; g.fx(3,q.x,g.world.height(q.x,q.z)+0.3f,q.z,0,0,q.r,0.3f,q.col); } break; }
            }
            if(q.life<=0f) zones.remove(i); } }
    void boom(Game.Unit ow,Zone q){ for(Game.Unit o:new ArrayList<>(g.units)){ if(o.dead||o.down||o.kind!=2||o.prey()) continue; float dx=o.x-q.x,dz=o.z-q.z,d=(float)Math.sqrt(dx*dx+dz*dz); if(d>q.r+o.radius()) continue; g.hurt(ow,o,q.dmg*(1f-0.3f*d/Math.max(1f,q.r)),q.col,false); if(o.dead) continue; if(q.st>=0) g.applyStatus(ow,o,q.st,Math.max(1f,q.dmg*0.5f)); if(q.stag){ if(o.boss) g.poiseHit(o,g.poiseMax(o)*0.4f); else { o.staggerImm=0f; g.stagger(o); } } }
        g.fx(3,q.x,g.world.height(q.x,q.z)+0.5f,q.z,0,0,q.r,0.5f,q.col); g.fx(5,q.x,g.world.height(q.x,q.z),q.z,0,0,q.r*0.9f,0.8f,q.col); g.snd(Sfx.CANNON,q.x,q.z); }

    void effectAt(Game.Unit u,R r,Game.Unit tg,Sea.Ship sh){ float s=scale(u,r); float dmg=r.base*s*(1f+0.04f*u.level); if(sh!=null&&tg==null){ Game.Unit px=proxyAt(sh); effect(u,r,px,s); shipDamage(u,r,s,dmg,sh.x,sh.z,sh,sh.x-u.x,sh.z-u.z); return; }
        effect(u,r,tg,s); if(atSea()){ float cx=tg!=null?tg.x:u.x,cz=tg!=null?tg.z:u.z; Sea.Ship near=null; if(tg!=null&&r.needsTarget()){ near=shipTargetFor(u,r); } float dx=tg!=null?tg.x-u.x:(float)Math.sin(u.face),dz=tg!=null?tg.z-u.z:(float)Math.cos(u.face); if(r.fx==FX_SLAM||r.fx==FX_BLAST||r.fx==FX_METEOR||r.fx==FX_LINE) shipDamage(u,r,s,dmg,cx,cz,null,dx,dz); } }
    void effect(Game.Unit u,R r,Game.Unit tg){ effect(u,r,tg,scale(u,r)); }
    void effect(Game.Unit u,R r,Game.Unit tg,float s){ float dmg=r.base*s*(1f+0.04f*u.level); int col=r.kind==RUNE?RUNE_COL[r.ing[0]]:TECH_COL[r.ing[0]]; if(r.dark) g.deed(-0.5f,"used "+r.name);
        float cx=tg!=null?tg.x:u.x,cz=tg!=null?tg.z:u.z;
        switch(r.fx){
            case FX_BOLT: { g.hurt(u,tg,dmg,col,true); if(r.stag&&!tg.dead){ if(tg.boss) g.poiseHit(tg,g.poiseMax(tg)*0.3f); else { tg.staggerImm=0f; g.stagger(tg); } } status(u,tg,r,s); g.fx(10,u.x,u.y+1.4f,u.z,tg.x,tg.z,1f,0.3f,col); g.fx(1,tg.x,tg.y+0.2f,tg.z,0,0,2.4f,0.5f,col); g.fx(5,tg.x,tg.y,tg.z,0,0,1.4f,0.6f,col); break; }
            case FX_DRAIN: { float hp0=tg.hp; g.hurt(u,tg,dmg,col,true); float got=Math.max(0f,hp0-Math.max(0f,tg.hp)); u.hp=Math.min(u.maxhp,u.hp+got*0.5f); g.fx(6,tg.x,tg.y+1.2f,tg.z,u.x,u.z,1f,0.45f,col); g.fx(5,u.x,u.y,u.z,0,0,1.2f,0.7f,col); break; }
            case FX_BLAST: { blast(u,r,tg.x,tg.z,dmg,s,col); break; }
            case FX_SLAM: { blast(u,r,u.x,u.z,dmg,s,col); break; }
            case FX_CHAIN: { int n=3+(int)(s/2f); if(n>8) n=8; HashSet<Game.Unit> hit=new HashSet<>(); Game.Unit cur=tg,prevC=null; float d=dmg; for(int i=0;i<n&&cur!=null;i++){ hit.add(cur); g.hurt(u,cur,d,col,false); status(u,cur,r,s); g.fx(2,cur.x,cur.y+1f,cur.z,0,0,1.6f,0.3f,col); d*=0.9f; if(prevC!=null) g.fx(4,prevC.x,prevC.y+1.2f,prevC.z,cur.x,cur.z,1f,0.35f,col); else g.fx(4,u.x,u.y+1.4f,u.z,cur.x,cur.z,1f,0.35f,col); prevC=cur; Game.Unit nx=null; float bd=r.rad*r.rad; for(Game.Unit o:g.units){ if(o.dead||o.down||o.kind!=2||o.prey()||hit.contains(o)) continue; float dx=o.x-cur.x,dz=o.z-cur.z; float dd=dx*dx+dz*dz; if(dd<bd){ bd=dd; nx=o; } } cur=nx; } break; }
            case FX_HEAL: { float frac=Math.min(0.9f,(r.x>0f?r.x:0.12f)*s); for(Game.Unit o:g.units){ if(o.kind==2||o.dead||dist(u,o)>r.rad) continue; if(o.down) continue; float add=o.maxhp*frac; o.hp=Math.min(o.maxhp,o.hp+add); if(r.kind==TECH||(r.flags&F_CLEAN)!=0) g.cleanse(o); if((r.flags&F_REFRESH)!=0) refresh(o,3f+s); g.floatText(o.x,o.y+2.4f,o.z,"+"+(int)add,0x80ff80); g.fx(5,o.x,o.y,o.z,0,0,1.2f,0.9f,0x80ff90); } g.fx(1,u.x,u.y+0.2f,u.z,0,0,r.rad,0.7f,0x80ff90); break; }
            case FX_WARD: { float dur=(5f+0.6f*s)*(r.x>0f?r.x:1f); for(Game.Unit o:g.units){ float d=dist(u,o); if(o.kind==2){ if(r.st>=0&&!o.dead&&!o.prey()&&d<=r.rad) g.applyStatus(u,o,r.st,Math.max(1f,5f*s)); continue; } if(o.dead||d>r.rad) continue; o.guard=Math.max(o.guard,dur); if((r.flags&F_CLEAN)!=0) g.cleanse(o); } g.fx(8,u.x,u.y,u.z,0,0,r.rad,1.1f,col); g.floatText(u.x,u.y+2.8f,u.z,"WARD",col); break; }
            case FX_SUMMON: { summon(u,r,s); break; }
            case FX_TURRET: { Game.Unit t=g.makeFoe(r.x>=2f?Defs.DMAGE:Defs.BARCHER,Math.max(1,u.level+(int)((r.x>=1f?2.2f:1.5f)*s)),u.x+1.5f,u.z+1.5f); t.kind=3; t.owner=u; t.name=r.name; t.boss=false; t.target=null; t.life=25f+2f*s; t.team=null; t.home=null; t.speed=0.2f; t.maxhp*=(1.5f+0.2f*s)*(r.x>=1f?1.5f:1f); t.hp=t.maxhp; g.units.add(t); g.fx(2,t.x,t.y+0.5f,t.z,0,0,2f,0.6f,col); break; }
            case FX_ZONE: { float life=(r.x>0f?r.x:8f)+0.2f*s; if((r.flags&F_HEAL)!=0){ Zone q=zone(u,1,((r.flags&F_SELF)!=0?u.x:cx),((r.flags&F_SELF)!=0?u.z:cz),r.rad,life,(r.flags&F_SELF)!=0?1f:0f,-1,col); q.heal=Math.min(0.5f,r.base*s); q.clean=true; } else zone(u,0,((r.flags&F_SELF)!=0||tg==null?u.x:cx),((r.flags&F_SELF)!=0||tg==null?u.z:cz),r.rad,life,dmg,r.st,col); g.fx(3,cx,g.world.height(cx,cz)+0.5f,cz,0,0,r.rad,0.6f,col); g.fx(5,cx,g.world.height(cx,cz),cz,0,0,r.rad,0.8f,col); break; }
            case FX_METEOR: { Zone q=zone(u,4,tg.x,tg.z,r.rad,1.2f,dmg,r.st,col); q.stag=r.stag; g.floatText(tg.x,tg.y+3f,tg.z,"!",0xff4030); g.fx(1,tg.x,tg.y+0.2f,tg.z,0,0,r.rad,1.2f,0xff4030); g.fx(7,tg.x,tg.y,tg.z,0,0,r.rad,1.2f,col); break; }
            case FX_PULL: { Zone q=zone(u,2,tg.x,tg.z,r.rad,(r.x>0f?r.x:4f)+0.2f*s,dmg,r.st,col); g.fx(9,tg.x,tg.y,tg.z,0,0,r.rad,Math.max(1f,r.x>0f?r.x:4f),col); break; }
            case FX_MINE: { int n=Math.max(1,Math.min(6,(int)(r.x>0f?r.x:1f))); for(int i=0;i<n;i++){ float ang=u.face+(i-(n-1)/2f)*0.9f; float d=2.5f+i%2*1.5f; Zone q=zone(u,3,u.x+(float)Math.sin(ang)*d,u.z+(float)Math.cos(ang)*d,r.rad,30f,dmg,r.st,col); q.arm=0.8f; q.stag=r.stag; } g.floatText(u.x,u.y+2.8f,u.z,"armed",col); break; }
            case FX_SMOKE: { float dur=(r.x>0f?r.x:8f)+0.3f*s; for(Game.Unit o:g.units){ if(o.dead||dist(u,o)>r.rad) continue; if(o.kind!=2) o.smokeT=Math.max(o.smokeT,dur); else if(!o.prey()&&!o.boss){ o.target=null; o.alert=0f; } } g.fx(5,u.x,u.y,u.z,0,0,r.rad*0.8f,1.6f,0x909098); g.fx(1,u.x,u.y+0.3f,u.z,0,0,r.rad,1.2f,0x909098); g.floatText(u.x,u.y+2.8f,u.z,"HIDDEN",0xc0c0d0); break; }
            case FX_STUN: { float dur=(r.x>0f?r.x:2.5f)+0.1f*s; float sx=r.rng>0f&&tg!=null?tg.x:u.x,sz=r.rng>0f&&tg!=null?tg.z:u.z; for(Game.Unit o:new ArrayList<>(g.units)){ if(o.dead||o.down||o.kind!=2||o.prey()) continue; float dx=o.x-sx,dz=o.z-sz; if(dx*dx+dz*dz>(r.rad+o.radius())*(r.rad+o.radius())) continue; if(o.boss) g.poiseHit(o,g.poiseMax(o)*0.35f); else o.stun=Math.max(o.stun,dur); status(u,o,r,s); } g.fx(3,sx,g.world.height(sx,sz)+0.5f,sz,0,0,r.rad,0.5f,col); break; }
            case FX_FEAR: { float dur=(r.x>0f?r.x:5f)+0.2f*s; for(Game.Unit o:g.units){ if(o.dead||o.kind!=2||o.boss||o.prey()||dist(u,o)>r.rad) continue; o.pacT=Math.max(o.pacT,dur); o.target=null; } g.fx(3,u.x,u.y+0.5f,u.z,0,0,r.rad,0.6f,col); g.floatText(u.x,u.y+2.8f,u.z,"DREAD",col); break; }
            case FX_REVIVE: { int n=0; for(Game.Unit o:g.roster){ if(!o.down||o.dead||dist(u,o)>r.rad) continue; o.down=false; o.reviveT=0f; o.hp=o.maxhp*Math.min(1f,(r.x>0f?r.x:0.5f)*(0.7f+0.15f*s)); n++; g.floatText(o.x,o.y+2.8f,o.z,"RISEN",0xfff0a0); } g.fx(2,u.x,u.y,u.z,0,0,r.rad,0.9f,col); if(n==0) g.floatText(u.x,u.y+2.8f,u.z,"none fallen",0xa0a0a0); break; }
            case FX_BUFF: { float dur=(r.x>0f?r.x:10f)+0.4f*s; for(Game.Unit o:g.units){ if(o.kind==2||o.dead||o.down||dist(u,o)>r.rad) continue; o.warcry=Math.max(o.warcry,dur); if(r.base>0f) o.hp=Math.min(o.maxhp,o.hp+o.maxhp*Math.min(0.5f,r.base*0.01f*s)); if((r.flags&F_REFRESH)!=0) refresh(o,3f+s); } g.fx(2,u.x,u.y,u.z,0,0,r.rad,0.8f,col); g.floatText(u.x,u.y+2.8f,u.z,r.name.toUpperCase(),col); break; }
            case FX_EXECUTE: { float frac=tg.hp/Math.max(1f,tg.maxhp); float d=dmg*(1f+2f*(1f-frac)); if(frac<0.2f&&!tg.boss) d=tg.hp+tg.maxhp; g.hurt(u,tg,d,col,true); if(r.stag&&!tg.dead&&!tg.boss){ tg.staggerImm=0f; g.stagger(tg); } g.fx(2,tg.x,tg.y+1f,tg.z,0,0,2.4f,0.5f,col); break; }
            case FX_BARRAGE: { int n=Math.min(16,(int)(r.x>0f?r.x:5f)+(int)(s/3f)); ArrayList<Game.Unit> pool=new ArrayList<>(); for(Game.Unit o:g.units){ if(o.dead||o.down||o.kind!=2||o.prey()) continue; if(dist(u,o)<=r.rng) pool.add(o); } if(pool.isEmpty()) break; for(int i=0;i<n;i++){ Game.Unit o=pool.get(g.rng.nextInt(pool.size())); if(o.dead) continue; g.hurt(u,o,dmg,col,false); if(!o.dead&&r.st>=0&&g.rng.nextFloat()<0.3f) status(u,o,r,s); g.fx(7,o.x,o.y,o.z,0,0,1f,0.35f,col); g.fx(1,o.x,o.y+0.2f,o.z,0,0,1.6f,0.35f,col); } break; }
            case FX_IMBUE: { u.loreImbT=(r.x>0f?r.x:15f)+0.5f*s; u.loreImbMul=Math.min(3f,r.base*0.01f*s); u.loreImbSt=r.st; g.fx(2,u.x,u.y+1f,u.z,0,0,2f,0.8f,col); g.floatText(u.x,u.y+2.8f,u.z,r.name.toUpperCase(),col); break; }
            case FX_LINE: { float dx=(tg!=null?tg.x:u.x+(float)Math.sin(u.face))-u.x,dz=(tg!=null?tg.z:u.z+(float)Math.cos(u.face))-u.z,dl=(float)Math.sqrt(dx*dx+dz*dz); if(dl<0.01f){ dx=0; dz=1; dl=1; } dx/=dl; dz/=dl; int hit=0; for(Game.Unit o:new ArrayList<>(g.units)){ if(o.dead||o.down||o.kind!=2||o.prey()) continue; float ox=o.x-u.x,oz=o.z-u.z; float along=ox*dx+oz*dz; if(along<0||along>r.rng) continue; float perp=Math.abs(ox*dz-oz*dx); if(perp>1.6f+o.radius()) continue; g.hurt(u,o,dmg,col,false); hit++; if(!o.dead){ status(u,o,r,s); if(r.stag){ if(o.boss) g.poiseHit(o,g.poiseMax(o)*0.25f); else { o.staggerImm=0f; g.stagger(o); } } } } float len=Math.min(r.rng,26f); g.fx(6,u.x,u.y+1.2f,u.z,u.x+dx*len,u.z+dz*len,1f,0.4f,col); break; }
            case FX_FOCUS: { if(r.kind==RUNE){ u.mana=Math.min(maxMana(u),u.mana+maxMana(u)*Math.min(0.9f,0.35f+0.05f*s)); } else u.heat=Math.max(0f,u.heat-(60f+5f*s)); g.fx(2,u.x,u.y,u.z,0,0,2f,0.8f,col); g.floatText(u.x,u.y+2.8f,u.z,r.kind==RUNE?"FOCUS":"VENTED",col); break; }
            case FX_BLINK: { float ang=u.face; Game.Unit bt=tg!=null?tg:g.nearestHostile(u,r.rng); if(bt!=null){ ang=(float)Math.atan2(bt.x-u.x,bt.z-u.z); } float d=bt!=null?Math.max(1f,dist(u,bt)-1.8f):r.rng; d=Math.min(d,r.rng); float nx=u.x,nz=u.z; for(int k=0;k<5;k++){ float tx=u.x+(float)Math.sin(ang)*d,tz=u.z+(float)Math.cos(ang)*d; if(g.world.height(tx,tz)>0.3f){ nx=tx; nz=tz; break; } d*=0.6f; } g.fx(6,u.x,u.y+1f,u.z,nx,nz,1f,0.4f,col); g.fx(1,u.x,u.y+1f,u.z,0,0,2f,0.4f,col); u.x=nx; u.z=nz; u.y=g.world.height(nx,nz); u.hasGoal=false; u.iframe=Math.max(u.iframe,0.5f); u.face=ang; g.fx(1,u.x,u.y+1f,u.z,0,0,2f,0.4f,col); break; }
        }
        g.snd(Sfx.BUFF,u.x,u.z); }
    void refresh(Game.Unit o,float secs){ for(int i=0;i<o.lcd.length;i++) if(o.lcd[i]>0) o.lcd[i]=Math.max(0f,o.lcd[i]-secs); for(int i=0;i<o.abCd.length;i++) if(o.abCd[i]>0) o.abCd[i]=Math.max(0f,o.abCd[i]-secs); }
    void summon(Game.Unit u,R r,float s){ int var=(int)r.x; String[] nm={"Spirit Warrior","Spirit Wolf","Treant","Risen Skeleton","Clockwork Knight"}; float[] hpm={0.7f,0.6f,3f,0.8f,4f};
        if(var==1){ int n=Math.min(5,2+(int)(s/3f)); for(int k=0;k<n;k++){ Game.Unit w=g.makeFoe(Defs.WOLF,Math.max(1,u.level+(int)s),u.x+g.rng.nextFloat()*4-2f,u.z+g.rng.nextFloat()*4-2f); w.kind=3; w.owner=u; w.name=nm[1]; w.boss=false; w.target=null; w.life=24f+2f*s; w.team=null; w.home=null; w.maxhp*=1.2f+0.2f*s; w.hp=w.maxhp; g.units.add(w); } return; }
        int n=var==0?Math.min(5,1+(int)(s/3f)):var==3?Math.min(5,2+(int)(s/3f)):1; for(int i=0;i<n;i++){ int before=g.units.size(); g.spawnRisen(u,u.x+(i-n/2f)*1.5f,u.z+2f,20f+2f*s); if(g.units.size()>before){ Game.Unit sp=g.units.get(g.units.size()-1); sp.name=nm[Math.min(var,4)]; sp.level=u.level+(int)(s); sp.maxhp*=(0.7f+0.3f*s)*hpm[Math.min(var,4)]/0.7f; sp.hp=sp.maxhp; } } }
    void status(Game.Unit u,Game.Unit t,R r,float s){ if(r.st>=0&&t!=null&&!t.dead) g.applyStatus(u,t,r.st,Math.max(1f,r.base*s*0.5f+4f)); }
    void blast(Game.Unit u,R r,float cx,float cz,float dmg,float s,int col){ for(Game.Unit o:new ArrayList<>(g.units)){ if(o.dead||o.down||o.kind!=2||o.prey()) continue; float dx=o.x-cx,dz=o.z-cz,d=(float)Math.sqrt(dx*dx+dz*dz); if(d>r.rad+o.radius()) continue; g.hurt(u,o,dmg*(1f-0.3f*d/Math.max(1f,r.rad)),col,false); if(o.dead) continue; status(u,o,r,s); if(r.stag){ if(o.boss) g.poiseHit(o,g.poiseMax(o)*0.4f); else { o.staggerImm=0f; g.stagger(o); } } }
        g.fx(3,cx,g.world.height(cx,cz)+0.5f,cz,0,0,r.rad,0.5f,col); g.fx(5,cx,g.world.height(cx,cz),cz,0,0,r.rad*0.9f,0.8f,col); }
    void aiCast(Game.Unit u){ ArrayList<Integer> ab=abilities(u); if(ab.isEmpty()) return; int best=-1; float bv=-1f;
        boolean foes=g.nearestHostile(u,16f)!=null; if(!foes){ for(int id:ab){ R r=REC[id]; if(r.fx!=FX_HEAL&&r.fx!=FX_REVIVE&&r.fx!=FX_FOCUS) continue; if(castBlock(u,id)!=null) continue; if(r.fx==FX_FOCUS?(r.kind==RUNE?u.mana<maxMana(u)*0.4f:u.heat>50f):r.fx==FX_REVIVE?needRevive(u,r):needHeal(u,r)){ cast(u,id); return; } } return; }
        for(int id:ab){ R r=REC[id]; if(castBlock(u,id)!=null) continue; if(r.kind==TECH&&u.heat+heatCost(u,r)>85f) continue; if(r.kind==RUNE&&u.mana<r.cost) continue; float sc=scale(u,r); float v;
            switch(r.fx){ case FX_HEAL: v=needHeal(u,r)?100f:-1f; break; case FX_REVIVE: v=needRevive(u,r)?110f:-1f; break; case FX_WARD: v=u.guard<=0?40f:-1f; break; case FX_SUMMON: case FX_TURRET: v=30f; break; case FX_BUFF: v=u.warcry<=0?35f:-1f; break; case FX_STUN: case FX_FEAR: v=35f; break; case FX_IMBUE: v=u.loreImbT<=0?38f:-1f; break; case FX_FOCUS: v=(r.kind==RUNE?u.mana<maxMana(u)*0.3f:u.heat>60f)?90f:-1f; break; case FX_BLINK: case FX_SMOKE: v=-1f; break; case FX_ZONE: v=(r.flags&F_HEAL)!=0?(needHeal(u,r)?60f:-1f):r.base*sc*0.8f; break; case FX_MINE: case FX_PULL: v=r.base*sc*0.6f; break; case FX_BARRAGE: v=r.base*sc*Math.max(3f,r.x*0.6f); break; default: v=r.base*sc; }
            if(v>bv){ bv=v; best=id; } }
        if(best>=0&&bv>0f) cast(u,best); }
    boolean needHeal(Game.Unit u,R r){ float rad=Math.max(6f,r.rad); for(Game.Unit o:g.units){ if(o.kind==2||o.dead||o.down||dist(u,o)>rad) continue; if(o.hp<o.maxhp*0.55f) return true; } return false; }
    boolean needRevive(Game.Unit u,R r){ for(Game.Unit o:g.roster) if(o.down&&!o.dead&&dist(u,o)<=r.rad) return true; return false; }
    /** the quick-cast bar: pinned abilities if any are pinned, otherwise the first twelve available */
    public ArrayList<Integer> bar(Game.Unit u){ ArrayList<Integer> all=abilities(u),out=new ArrayList<>(); if(!u.pins.isEmpty()){ for(int id:u.pins) if(all.contains(id)&&out.size()<12) out.add(id); return out; } for(int id:all){ if(out.size()>=12) break; out.add(id); } return out; }
    public boolean pinned(Game.Unit u,int id){ return u.pins.contains(id); }
    public void togglePin(Game.Unit u,int id){ int ix=u.pins.indexOf(id); if(ix>=0) u.pins.remove(ix); else if(u.pins.size()<12) u.pins.add(id); }

    // ---- special forces trained at barracks, powered by Sanctum and Forge level ----
    public static final class Spec { public final String name,rec,desc; public final int kind,minFac,cls; public final float hp,cd,rng,cost; Spec(String name,int kind,int minFac,int cls,float hp,String rec,float cd,float rng,float cost,String desc){ this.name=name;this.kind=kind;this.minFac=minFac;this.cls=cls;this.hp=hp;this.rec=rec;this.cd=cd;this.rng=rng;this.cost=cost;this.desc=desc; } }
    public static final Spec[] SPEC={ null,
        new Spec("Battle-Mage",RUNE,1,3,1f,"Firebolt",4f,20f,2.5f,"Hurls firebolts from behind the line."),
        new Spec("Mender",RUNE,2,3,1f,"Mending Light",8f,10f,3f,"Heals wounded comrades."),
        new Spec("Rune Knight",RUNE,3,1,1.8f,"Stone Ward",14f,12f,4f,"A warded knight who shields those beside him."),
        new Spec("Storm-Caller",RUNE,4,3,1f,"Chain Lightning",5f,20f,5f,"Calls lightning that leaps between foes."),
        new Spec("Arch-Mage",RUNE,5,3,1.2f,"Tempest",9f,22f,8f,"Breaks storms upon the enemy."),
        new Spec("Grenadier",TECH,1,2,1f,"Powder Bomb",6f,18f,2.5f,"Throws iron powder charges."),
        new Spec("Sapper",TECH,2,1,1.2f,"Powder Keg Trap",14f,20f,3f,"Buries powder kegs in the enemy's path."),
        new Spec("Alchemist",TECH,3,1,1f,"Healing Draught",9f,8f,4f,"Tends the wounded with potions."),
        new Spec("Clockwork Knight",TECH,4,1,3f,"Hydraulic Ram",8f,6f,6f,"An iron automaton that staggers foes."),
        new Spec("Siege Engineer",TECH,5,2,1.1f,"Siege Mortar",10f,34f,8f,"Lobs mortar shells from afar.") };
    static int recIndex(String n){ for(int i=0;i<REC.length;i++) if(REC[i].name.equals(n)) return i; return -1; }
    public void makeSpec(Game.Unit so,int spec,int lv){ if(spec<=0||spec>=SPEC.length) return; Spec sp=SPEC[spec]; so.spec=spec; so.specLv=Math.max(1,lv); so.cls=sp.cls; so.name=sp.name; so.maxhp=g.computeMaxHp(so)*sp.hp*(1f+0.1f*so.specLv); so.hp=so.maxhp; so.specT=2f+g.rng.nextFloat()*2f; }
    public int specLevel(int spec){ if(spec<=0||spec>=SPEC.length) return 0; return nearLevel(SPEC[spec].kind); }
    public int specGold(Game.Unit h,int spec){ return (int)(g.hireCost(h)*SPEC[spec].cost); }
    public int[] specMats(int spec){ Spec sp=SPEC[spec]; return sp.kind==RUNE?new int[]{0,0,2+sp.minFac,sp.minFac}:new int[]{0,sp.minFac,0,2+sp.minFac}; }
    public String specBlock(Game.Unit h,int spec){ if(h==null||h.team==null||h.dead||h.down||h.kind!=0) return "No leader"; if(spec<=0||spec>=SPEC.length) return "Unknown"; Spec sp=SPEC[spec]; World.Poi p=near(sp.kind); if(p==null) return "Stand in a settlement with a "+(sp.kind==RUNE?"Sanctum":"Forge"); Game.Own o=g.owned.get(p.id); if(o.barracks<1) return "Needs a barracks in "+p.name; int fl=sp.kind==RUNE?o.sanctum:o.forge; if(fl<sp.minFac) return "Needs "+(sp.kind==RUNE?"Sanctum":"Forge")+" level "+sp.minFac; if(g.soldierCount(h)>=g.squadCap(h)) return "Squad is full"; if(g.gold<specGold(h,spec)) return "Not enough gold"; if(!g.canPay(specMats(spec))) return "Not enough materials"; return null; }
    public Game.Unit train(Game.Unit h,int spec){ if(specBlock(h,spec)!=null) return null; Spec sp=SPEC[spec]; World.Poi p=near(sp.kind); Game.Own o=g.owned.get(p.id); int fl=sp.kind==RUNE?o.sanctum:o.forge; g.gold-=specGold(h,spec); g.pay(specMats(spec)); Game.Unit so=g.makeSoldier(sp.cls,h.level,h.x+g.rng.nextFloat()*2,h.z+g.rng.nextFloat()*2); makeSpec(so,spec,fl); g.addToTeam(h.team,so); if(h.team.real&&h.inWorld) g.addUnit(so); g.say(sp.name+" joins "+h.team.name+"."); return so; }
    public void siegeDefenders(Game.Team t,ArrayList<Game.Unit> defs,Game.Own o,World.Poi p,int lv){ if(o==null) return; for(int k=0;k<2;k++){ int fl=k==0?o.sanctum:o.forge; if(fl<1) continue; int n=Math.min(4,fl); for(int i=0;i<n;i++){ int spec=0,seen=-1; for(int q=1;q<SPEC.length;q++) if(SPEC[q].kind==k&&SPEC[q].minFac<=fl){ seen++; spec=q; if(seen==i%Math.max(1,fl)) break; } float a=g.rng.nextFloat()*6.28f,d=3+g.rng.nextFloat()*5; Game.Unit so=g.makeSoldier(SPEC[spec].cls,lv+o.barracks,p.x+(float)Math.cos(a)*d,p.z+(float)Math.sin(a)*d); makeSpec(so,spec,fl); g.addToTeam(t,so); g.addUnit(so); defs.add(so); } } }
    void specTick(Game.Unit u,float dt){ if(u.spec<=0||u.spec>=SPEC.length||u.dead||u.down||u.stun>0f) return; u.specT-=dt; if(u.specT>0f) return; Spec sp=SPEC[u.spec]; int id=recIndex(sp.rec); if(id<0){ u.specT=5f; return; } R r=REC[id]; u.specT=sp.cd*(0.9f+0.2f*g.rng.nextFloat());
        float s=1f+0.35f*(2f*u.specLv); Game.Unit tg=null; boolean go=false;
        if(r.fx==FX_HEAL){ for(Game.Unit o:g.units){ if(o.kind==2||o.dead||o.down||dist(u,o)>Math.max(6f,r.rad)) continue; if(o.hp<o.maxhp*0.6f){ go=true; break; } } }
        else if(r.fx==FX_WARD||r.fx==FX_SLAM||r.fx==FX_MINE){ go=g.nearestHostile(u,sp.rng)!=null; }
        else { tg=g.nearestHostile(u,sp.rng); go=tg!=null&&dist(u,tg)<=r.rng; }
        if(!go){ u.specT=1f; return; } if(r.needsTarget()&&tg==null) return; if(tg!=null){ float dx=tg.x-u.x,dz=tg.z-u.z; u.face=(float)Math.atan2(dx,dz); } effect(u,r,tg,s); }

    // ---- facilities ----
    public int facLevel(int kind){ int m=0; for(Game.Own o:g.owned.values()) m=Math.max(m,kind==RUNE?o.sanctum:o.forge); return m; }
    /** the owned settlement the active hero stands in that has this facility, or null */
    public World.Poi near(int kind){ if(g.active==null) return null; World.Poi best=null; for(Map.Entry<String,Game.Own> e:g.owned.entrySet()){ int lv=kind==RUNE?e.getValue().sanctum:e.getValue().forge; if(lv<1) continue; World.Poi p=g.findPoi(e.getKey()); if(p!=null&&p.dist(g.active.x,g.active.z)<60f&&(best==null||lv>0)) best=p; } return best; }
    public int nearLevel(int kind){ World.Poi p=near(kind); if(p==null) return 0; Game.Own o=g.owned.get(p.id); return kind==RUNE?o.sanctum:o.forge; }
    public int facCost(World.Poi p,int kind){ Game.Own o=g.owned.get(p.id); int lv=kind==RUNE?o.sanctum:o.forge; return (int)(400*Math.pow(2.0,lv)*(1f+0.2f*p.level)); }
    public int[] facMats(int kind,int lv){ double m=Math.pow(1.6,lv); return kind==RUNE?new int[]{0,(int)(40*m),(int)(60*m),0}:new int[]{0,(int)(40*m),(int)(20*m),(int)(50*m)}; }
    public String facBlock(World.Poi p,int kind){ Game.Own o=g.owned.get(p.id); if(o==null) return "Not yours"; int lv=kind==RUNE?o.sanctum:o.forge; if(lv>=5) return "Fully built"; if(g.gold<facCost(p,kind)) return "Not enough gold"; if(!g.canPay(facMats(kind,lv))) return "Not enough materials"; return null; }
    public boolean buildFac(World.Poi p,int kind){ if(p==null||facBlock(p,kind)!=null) return false; Game.Own o=g.owned.get(p.id); int lv=kind==RUNE?o.sanctum:o.forge; g.gold-=facCost(p,kind); g.pay(facMats(kind,lv)); if(kind==RUNE) o.sanctum++; else o.forge++; g.say(p.name+" now has a "+(kind==RUNE?"Sanctum":"Forge")+" of level "+(lv+1)+"."); return true; }

    // ---- crafting and study ----
    public int craftCap(int kind){ return Math.min(MAXLV,3*nearLevel(kind)); }
    public int craftGold(int lvl){ return (int)(35*Math.pow(lvl,1.5)); }
    public int[] craftMats(int kind,int lvl){ return kind==RUNE?new int[]{0,0,2*lvl,lvl}:new int[]{0,2*lvl,0,2*lvl}; }
    public String craftBlock(Game.Unit u,int kind,int type,int lvl){ if(u==null) return "No crafter"; if(lvl<1||lvl>MAXLV) return "Bad level"; if(type<0||type>=names(kind).length) return "Unknown"; if(!known(kind,type)) return "Not yet discovered"; if(near(kind)==null) return "You must stand in a settlement with a "+(kind==RUNE?"Sanctum":"Forge"); if(lvl>craftCap(kind)) return "The "+(kind==RUNE?"Sanctum":"Forge")+" only allows level "+craftCap(kind); if(skillOf(u,kind)<lvl) return (kind==RUNE?"Arcana ":"Engineering ")+lvl+" needed"; if(g.gold<craftGold(lvl)) return "Not enough gold"; if(!g.canPay(craftMats(kind,lvl))) return "Not enough materials"; return null; }
    public Relic craft(Game.Unit u,int kind,int type,int lvl){ if(craftBlock(u,kind,type,lvl)!=null) return null; g.gold-=craftGold(lvl); g.pay(craftMats(kind,lvl)); Relic r=give(kind,type,lvl); g.say(u.name+" crafts "+r.name()+"."); skillXp(u,kind,lvl); g.folk.onCraft(); return r; }
    public String upgradeBlock(Game.Unit u,Relic r){ if(r==null||!relics.contains(r)) return "Unknown"; return craftBlock(u,r.kind,r.type,r.lvl+1); }
    public boolean upgrade(Game.Unit u,Relic r){ if(upgradeBlock(u,r)!=null) return false; int nl=r.lvl+1; g.gold-=craftGold(nl); g.pay(craftMats(r.kind,nl)); r.lvl=nl; g.say(r.name()+" is reforged."); skillXp(u,r.kind,nl); return true; }
    void skillXp(Game.Unit u,int kind,int amt){ if(kind==RUNE) u.arcXp+=amt; else u.engXp+=amt; }
    public int studyCost(Game.Unit u,int kind){ return (int)(120*Math.pow(skillOf(u,kind)+1,1.7)); }
    public String studyBlock(Game.Unit u,int kind){ int sk=skillOf(u,kind); if(u==null||u.kind!=0) return "Heroes only"; if(sk>=SKILL_MAX) return "Mastered"; int need=(sk+4)/4; if(nearLevel(kind)<need) return "Needs a level "+need+" "+(kind==RUNE?"Sanctum":"Forge")+" here"; if(g.gold<studyCost(u,kind)) return "Not enough gold"; return null; }
    public boolean study(Game.Unit u,int kind){ if(studyBlock(u,kind)!=null) return false; g.gold-=studyCost(u,kind); if(kind==RUNE){ u.arc++; u.arcXp=0; } else { u.eng++; u.engXp=0; } g.say(u.name+" studies and reaches "+(kind==RUNE?"Arcana ":"Engineering ")+skillOf(u,kind)+"."); return true; }
    public void starter(Game.Unit u){ equip(u,give(RUNE,0,1),-1); equip(u,give(RUNE,8,1),-1); equip(u,give(TECH,1,1),-1); equip(u,give(TECH,7,1),-1); }

    // ---- save / load ----
    public JSONObject saveKnown() throws JSONException { JSONObject o=new JSONObject(); JSONArray r=new JSONArray(),t=new JSONArray(); for(int i=0;i<knownR.length;i++) if(knownR[i]) r.put(i); for(int i=0;i<knownT.length;i++) if(knownT[i]) t.put(i); o.put("r",r); o.put("t",t); o.put("fr",expFailsR); o.put("ft",expFailsT); return o; }
    public void loadKnown(JSONObject o){ if(o==null){ Arrays.fill(knownR,true); Arrays.fill(knownT,true); return; } Arrays.fill(knownR,false); Arrays.fill(knownT,false); JSONArray r=o.optJSONArray("r"),t=o.optJSONArray("t"); if(r!=null) for(int i=0;i<r.length();i++){ int k=r.optInt(i,-1); if(k>=0&&k<knownR.length) knownR[k]=true; } if(t!=null) for(int i=0;i<t.length();i++){ int k=t.optInt(i,-1); if(k>=0&&k<knownT.length) knownT[k]=true; } expFailsR=o.optInt("fr",0); expFailsT=o.optInt("ft",0); }
    public JSONArray save() throws JSONException { JSONArray a=new JSONArray(); for(Relic r:relics){ JSONArray j=new JSONArray(); j.put(r.id); j.put(r.kind); j.put(r.type); j.put(r.lvl); a.put(j); } return a; }
    public void load(JSONArray a){ relics.clear(); nextId=1; if(a==null) return; for(int i=0;i<a.length();i++){ try{ JSONArray j=a.getJSONArray(i); Relic r=new Relic(); r.id=j.getInt(0); r.kind=j.getInt(1); r.type=j.getInt(2); r.lvl=j.getInt(3); if(r.kind<0||r.kind>1||r.type<0||r.type>=names(r.kind).length) continue; relics.add(r); nextId=Math.max(nextId,r.id+1); }catch(JSONException e){} } }
    public void saveHero(Game.Unit h,JSONObject j) throws JSONException { try{ j.put("uq",h.uniq); j.put("ap",(double)h.appr); }catch(Exception e){} for(int k=0;k<2;k++){ JSONArray a=new JSONArray(); Relic[] sl=slots(h,k); for(int i=0;i<SLOTS;i++) a.put(sl[i]==null?-1:sl[i].id); j.put(k==RUNE?"rn":"tc",a); } JSONArray pn=new JSONArray(); for(int id:h.pins) pn.put(id); j.put("pn",pn); j.put("arc",h.arc); j.put("eng",h.eng); j.put("ax",h.arcXp); j.put("ex",h.engXp); }
    public void loadHero(Game.Unit h,JSONObject j){ h.uniq=j.optInt("uq",0); h.appr=(float)j.optDouble("ap",0); h.pins.clear(); JSONArray pn=j.optJSONArray("pn"); if(pn!=null) for(int i=0;i<pn.length()&&i<12;i++){ int id=pn.optInt(i,-1); if(id>=0&&id<REC.length) h.pins.add(id); } h.arc=j.optInt("arc",h.arc); h.eng=j.optInt("eng",h.eng); h.arcXp=j.optInt("ax",0); h.engXp=j.optInt("ex",0);
        for(int k=0;k<2;k++){ JSONArray a=j.optJSONArray(k==RUNE?"rn":"tc"); if(a==null) continue; for(int i=0;i<SLOTS&&i<a.length();i++){ int id=a.optInt(i,-1); if(id<0) continue; for(Relic r:relics) if(r.id==id&&r.holder==null&&r.kind==k){ slots(h,k)[i]=r; r.holder=h; break; } } } }
}
