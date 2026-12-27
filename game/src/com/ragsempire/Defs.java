package com.ragsempire;

/** Static game definitions: classes, skills, enemies, weapon kinds. */
public final class Defs {
    /** non-negative modulo (Math.floorMod needs API 24) */
    public static int mod(int a,int b){ int r=a%b; return r<0?r+b:r; }
    public static long mod(long a,long b){ long r=a%b; return r<0?r+b:r; }

    private Defs() {}

    // ---- skills -------------------------------------------------------
    public static final int CLEAVE=0,CHARGE=1,GUARD=2,HEAL=3,VOLLEY=4,FIREBALL=5,BACKSTAB=6,SUMMON=7,DRAIN=8,WARCRY=9,POISON=10,STORM=11,SLAM=12,SMITE=13;
    public static final String[] SKILL_NAME={"Cleave","Charge","Guard","Heal","Volley","Fireball","Backstab","Summon Dead","Life Drain","War Cry","Poison Cloud","Chain Storm","Earth Slam","Smite"};
    public static final float[] SKILL_CD={6,8,14,12,7,8,8,25,9,18,10,11,9,7};

    // ---- weapons ------------------------------------------------------
    public static final String[] WTYPE={"Sword","Axe","Mace","Spear","Dagger","Bow","Staff"};
    public static final float[] WBASE={10,12,11,9,6,9,8};
    public static final float[] WSPEED={1f,1.15f,1.1f,1f,0.7f,1.05f,1.2f};
    public static final String[] MATERIAL={"Rusty","Wooden","Bronze","Iron","Steel","Silver","Mithril","Adamant","Dragonbone","Celestial","Void","Godforged"};
    public static final int[] MATERIAL_COLOR={0x7a5a40,0x9c7a4a,0xb87333,0x8a8f98,0xc0c8d0,0xdfe6ee,0x7fd6e8,0x4f7be0,0xe8e0c8,0xfff0a0,0x7a3fd0,0xffd24a};
    public static final String[] SLOT={"Weapon","Helm","Armor","Boots","Ring"};
    public static final String[] ARMOR_BASE={"","Cap","Tunic","Boots","Ring"};
    public static final String[] ARMOR_BASE_HEAVY={"","Helm","Cuirass","Greaves","Signet"};
    public static final String[] SUFFIX={"of the Wolf","of the Bear","of Embers","of the Fox","of Storms","of the Fallen","of Kings","of the Vale","of Dawn","of Dusk","of the Serpent","of Thorns","of Ruin","of the Lion","of the Deep","of the Phoenix"};
    public static final String[] RARITY={"Common","Uncommon","Rare","Epic","Legendary","Mythic"};
    public static final int[] RARITY_COLOR={0xcfcfcf,0x6fe06f,0x5aa0ff,0xc070ff,0xffa030,0xff4060};
    public static final float[] RARITY_MULT={1f,1.25f,1.6f,2.1f,2.8f,3.8f};

    // ---- hero classes ------------------------------------------------
    public static final class Cls {
        public final String name,desc; public final float hp,dmg,range,cd; public final int style,pref,s1,s2,color;
        Cls(String n,String d,float hp,float dmg,float range,float cd,int style,int pref,int s1,int s2,int color){
            name=n;desc=d;this.hp=hp;this.dmg=dmg;this.range=range;this.cd=cd;this.style=style;this.pref=pref;this.s1=s1;this.s2=s2;this.color=color;}
    }
    // style: 0 melee, 1 arrows, 2 magic bolts
    public static final Cls[] CLASS={
        new Cls("Urchin","Scrappy survivor of the gutters.",60,0.8f,1.8f,0.9f,0,4,CHARGE,GUARD,0x8a7a62),
        new Cls("Squire","Sword and shield fighter.",100,1.0f,2.0f,1.0f,0,0,CLEAVE,GUARD,0x6a8fcf),
        new Cls("Archer","Long-range bowman.",75,0.95f,13f,1.1f,1,5,VOLLEY,POISON,0x4faa5a),
        new Cls("Mage","Glass cannon of fire and lightning.",60,1.2f,12f,1.3f,2,6,FIREBALL,STORM,0x9060e0),
        new Cls("Rogue","Fast blade, deadly backstabs.",70,1.0f,1.8f,0.6f,0,4,BACKSTAB,POISON,0x555566),
        new Cls("Paladin","Holy warrior who smites and heals.",120,0.95f,2.0f,1.1f,0,2,SMITE,HEAL,0xf0e090),
        new Cls("Necromancer","Raises the dead, drains the living.",65,1.1f,11f,1.3f,2,6,SUMMON,DRAIN,0x502a70),
        new Cls("Berserker","Reckless axe-wielding charger.",110,1.2f,2.0f,1.15f,0,1,CHARGE,CLEAVE,0xc04030),
        new Cls("Cleric","Healer with a heavy mace.",80,0.8f,11f,1.2f,2,2,HEAL,SMITE,0xf4f4f4),
        new Cls("Ranger","Hunter who guards the wild.",80,1.0f,14f,1.0f,1,5,VOLLEY,GUARD,0x2f7a3a),
        new Cls("Warlock","Dark pacts and burning hexes.",65,1.25f,11f,1.4f,2,6,DRAIN,FIREBALL,0x802040),
        new Cls("Monk","Unarmed-style staff master.",90,1.0f,1.8f,0.55f,0,6,SLAM,CHARGE,0xe0a040),
        new Cls("Bard","Inspires allies with song and steel.",70,0.85f,2.0f,1.0f,0,0,WARCRY,HEAL,0xe060a0),
        new Cls("Knight","Armored lancer, stalwart front line.",130,1.0f,2.2f,1.1f,0,3,GUARD,SLAM,0xb0b8c8),
        new Cls("Druid","Nature magic: poison and mending.",75,1.0f,11f,1.2f,2,6,POISON,HEAL,0x6a9a40),
        new Cls("Duelist","Precise, quick, relentless.",80,1.05f,2.0f,0.7f,0,0,BACKSTAB,CHARGE,0xc0a040),
        new Cls("Sorcerer","Storm-caller of terrible power.",60,1.3f,13f,1.5f,2,6,STORM,FIREBALL,0x40a0e0),
        new Cls("Warden","Immovable spear-wall.",140,0.9f,2.2f,1.2f,0,3,GUARD,WARCRY,0x6a7a58),
        new Cls("Assassin","Silent killer of kings.",65,1.1f,1.8f,0.55f,0,4,BACKSTAB,POISON,0x2a2a34),
        new Cls("Warlord","Commander who drives the charge.",120,1.15f,2.2f,1.1f,0,1,WARCRY,CHARGE,0x8a2030),
    };

    // ---- enemies ------------------------------------------------------
    public static final class Foe {
        public final String name; public final float hp,dmg,speed,range,scale; public final int style,color,xp; public final boolean quad;
        Foe(String n,float hp,float dmg,float speed,float range,int style,float scale,int color,int xp,boolean quad){
            name=n;this.hp=hp;this.dmg=dmg;this.speed=speed;this.range=range;this.style=style;this.scale=scale;this.color=color;this.xp=xp;this.quad=quad;}
    }
    public static final int WOLF=0,BANDIT=1,GOBLIN=2,SKELETON=3,ORC=4,TROLL=5,BEAR=6,BARCHER=7,DMAGE=8,WYVERN=9,WARLORD=10,WRAITH=11,GOLEM=12,GUARD_UNIT=13,SPIDER=14,RAT=15,WASP=16,BULL=17,FOX=18,DEER=19,STAG=20,AUROCH=21,ALPACA=22,LEG0=23;
    public static boolean isPrey(int c){ return c>=DEER&&c<=ALPACA; }
    public static boolean isLegend(int c){ return c>=LEG0; }
    public static final String[] RARE_NAME={"Frostfang Pelt","Thunderhorn","Venom Silk","Royal Jelly","Dawn Antler","Ember Brush"};
    public static final int[] RARE_COLOR={0xa0c8ff,0xd0b070,0xb070e0,0xffe060,0xfff0c0,0xff7030};
    public static final String[] LEG_BEAST={"Frostfang the Pale Wolf","Thunderhorn the Storm Bull","Silkweaver Queen","The Hivemother","The Dawn Stag","Ember-Tail the Fire Fox"};
    public static final String[] SPECIAL_NAME={"Frostfang Lodge","Thunderhorn Hall","Silkweaver Loom","Royal Apiary","Dawn Shrine","Emberforge"};
    public static final String[] SPECIAL_DESC={"+70 defense, +4 reserve","-30% troop cost, +45 defense","+55% settlement gold","+70% food, heals heroes nearby","Heroes regen fast nearby, +20% XP","+50% iron, +30% stone, +15 defense"};
    public static final String[] LEG_ITEM={"Frostfang Mantle","Thunderhorn Blade","Silkweave Boots","Hivemother Signet","Dawn Antler Crown","Emberbrush Greaves"};
    public static final int[] LEG_SLOT={2,0,3,4,1,3};
    public static final String[] LEG_EFFECT={"takes 12% less damage","+25% damage","+15% move speed","5% life steal","+1.5%/s regen, +15% XP","ignites foes"};
    public static final Foe[] FOE={
        new Foe("Wolf",40,6,5.5f,1.6f,0,0.8f,0x6a6a70,10,true),
        new Foe("Bandit",60,8,3.6f,1.8f,0,1.0f,0x7a5a3a,14,false),
        new Foe("Goblin",40,6,4.0f,1.6f,0,0.75f,0x4f8f3a,10,false),
        new Foe("Skeleton",55,9,3.2f,1.8f,0,1.0f,0xe8e4d0,14,false),
        new Foe("Orc",110,14,3.3f,2.0f,0,1.25f,0x3f6a30,26,false),
        new Foe("Troll",220,22,2.8f,2.4f,0,1.7f,0x7a7a80,60,false),
        new Foe("Bear",130,16,4.5f,1.9f,0,1.2f,0x5a3a20,30,true),
        new Foe("Bandit Archer",45,7,3.4f,12f,1,1.0f,0x6a4a2a,16,false),
        new Foe("Dark Mage",40,12,3.0f,11f,2,1.0f,0x5a2a8a,24,false),
        new Foe("Wyvern",300,26,5.0f,3.0f,0,1.8f,0x3a7a60,110,true),
        new Foe("Warlord",400,24,3.6f,2.4f,0,1.5f,0x902028,200,false),
        new Foe("Wraith",80,14,4.5f,1.8f,0,1.0f,0x7090c0,30,false),
        new Foe("Stone Golem",350,30,2.2f,2.5f,0,2.0f,0x908880,120,false),
        new Foe("Royal Guard",90,11,3.4f,2.0f,0,1.1f,0x8090b0,20,false),
        new Foe("Giant Spider",70,10,4.6f,1.7f,0,1.0f,0x3a3040,18,true),
        new Foe("Giant Rat",25,4,5.0f,1.3f,0,0.6f,0x6a5a4a,6,true),
        new Foe("Giant Wasp",30,7,6.0f,1.5f,0,0.6f,0xd0b020,12,true),
        new Foe("Wild Bull",160,18,4.8f,2.0f,0,1.3f,0x6a4a30,34,true),
        new Foe("Dire Fox",35,5,5.5f,1.4f,0,0.7f,0xc86a30,8,true),
        new Foe("Red Deer",30,0,5.4f,0f,0,0.95f,0xb08050,4,true),
        new Foe("Great Stag",60,0,5.6f,0f,0,1.2f,0x9a6a40,10,true),
        new Foe("Wild Aurochs",120,12,4.6f,1.8f,0,1.25f,0x6a5a4a,14,true),
        new Foe("Highland Alpaca",40,0,5.0f,0f,0,0.9f,0xe0d8c0,5,true),
        new Foe("Frostfang",180,14,7.0f,2.2f,0,1.9f,0xa0c0ff,120,true),
        new Foe("Thunderhorn",220,18,5.6f,2.6f,0,2.0f,0xc0a060,140,true),
        new Foe("Silkweaver",160,13,5.4f,2.2f,0,1.8f,0x8040a0,120,true),
        new Foe("Hivemother",140,12,6.5f,1.8f,0,1.6f,0xffe040,120,true),
        new Foe("Dawn Stag",170,11,8.0f,2.0f,0,1.8f,0xfff0c0,130,true),
        new Foe("Ember-Tail",130,15,7.0f,2.0f,0,1.5f,0xff6020,110,true),
    };

    public static final String[] TITLE={"Street Urchin","Sellsword","Landed Knight","Lord","Baron","Duke","King","High King","Emperor"};
    public static final String[] REALM={"Ironmark","Valdoria","Thornwall","Aurelia","Karthos","Eldermere","Stormhold","Ashenvale","Drakenfell","Silverreach","Blackmoor","Highcrest"};
}
