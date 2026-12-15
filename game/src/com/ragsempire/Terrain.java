package com.ragsempire;

/** Per-biome gameplay rules. Index = World.B_* constant. */
public final class Terrain {
    public static final String[] NAME={"Shallows","Shore","Meadow","Woodland","Desert","Snowfield","Highlands","Bogmoor","Jungle","Savanna","Badlands","Ashlands","Glacier","Fey Glade"};
    /** movement speed multiplier (all creatures) */
    public static final float[] SPEED={0.60f,0.93f,1.00f,0.95f,0.88f,0.82f,0.90f,0.68f,0.78f,1.14f,0.96f,0.90f,1.06f,1.00f};
    /** multiplier on how far enemies notice units standing here */
    public static final float[] STEALTH={1.0f,1.0f,1.0f,0.75f,1.15f,1.10f,1.0f,0.80f,0.50f,1.25f,1.05f,1.20f,1.10f,0.85f};
    /** damage over time, fraction of max HP per second (player side only) */
    public static final float[] DOT={0,0,0,0,0.004f,0.003f,0,0.010f,0,0,0,0.015f,0.009f,0};
    /** healing, fraction of max HP per second (player side only) */
    public static final float[] HEAL={0,0,0,0,0,0,0,0,0,0,0,0,0,0.020f};
    /** kill XP multiplier */
    public static final float[] XP={1,1,1,1,1.0f,1.1f,1.1f,1.25f,1.2f,1.0f,1.15f,1.6f,1.3f,1.5f};
    /** kill gold multiplier */
    public static final float[] GOLD={1,1,1,1,1.2f,1,1.1f,0.9f,1.1f,1.3f,1.9f,1.2f,1,1.2f};
    /** extra loot-drop chance per kill */
    public static final float[] LOOT={0,0,0,0,0.02f,0.02f,0.04f,0.04f,0.05f,0.02f,0.10f,0.25f,0.10f,0.20f};
    public static final int[] COLOR={0x4a90d0,0xd8c88a,0x70c050,0x3a8a38,0xe0a040,0xa0d0f0,0x909090,0x80b040,0x30c060,0xc8b050,0xd06a30,0xff6a20,0x80d0ff,0xc080ff};
    public static final String[] TIP={
        "Wading slows you a lot.",
        "Soft sand - slightly slower.",
        "Open meadow.",
        "Trees hide you - enemies notice you from 25% less range.",
        "Heat saps health, slower in the dunes. Gold +20%. Fire gear helps.",
        "Biting cold: slower, slow chill damage. +10% XP. Frost gear helps.",
        "Rough ground, slightly slower. Better loot and +10% XP.",
        "Poison fog drains health and stops natural healing; slow going. +25% XP. Venom gear helps.",
        "Dense growth: very slow, but enemies barely see you. +20% XP.",
        "Open plains: you run 14% faster, but are easy to spot. Gold +30%.",
        "Prospector's land: gold from kills nearly doubled, richer loot.",
        "Scorching ash: heavy heat damage, lava blocks the way. +60% XP, best loot. Fire gear helps.",
        "Slippery ice: you slide when turning. Chill damage, +30% XP, good loot. Frost gear helps.",
        "Fey magic: heals you and quickens skills. +50% XP, rare loot."};
    public static String name(int b){ return b>=0&&b<NAME.length?NAME[b]:"?"; }
    public static final int[] FOG={-1,-1,-1,-1,0xd8c090,0xd8e8f8,-1,0x6a8a50,0x2a7040,-1,0xa86040,0x6a2a20,0xb0d8f0,0x9a60d0};
    public static final float[] FOGK={0,0,0,0,0.20f,0.18f,0,0.30f,0.22f,0,0.18f,0.34f,0.20f,0.28f};
}
