package com.ragsempire;
/** Static tables and formulas for the conscience (morality) system. The state itself lives in Game. */
public final class Morality {
    private Morality(){}
    public static final String[] TIER={"Tyrant","Despot","Ruthless","Pragmatic","Fair","Just","Paragon"};
    public static final String[] EPITHET={"the Tyrant","the Cruel","the Ruthless","","the Fair","the Just","the Paragon"};
    public static final int[] COLOR={0xc02020,0xd04a2a,0xd08a40,0xc8c8c8,0x90d890,0x60c8f0,0xffe070};
    public static int tier(float a){ return a<=-70?0:a<=-40?1:a<=-15?2:a<15?3:a<40?4:a<70?5:6; }
    public static float good(float a){ return Math.max(0f,a)/100f; }
    public static float evil(float a){ return Math.max(0f,-a)/100f; }

    // ---- policies ----
    public static final String[] TAX_NAME={"Low taxes","Fair taxes","Harsh taxes"};
    public static final String[] TAX_DESC={"Gold -20%. Contentment +14. Kindness grows slowly (+0.25/min).","Normal gold. Contentment unchanged.","Gold +30%. Contentment -22. Cruelty grows slowly (-0.3/min)."};
    public static final float[] TAX_GOLD={0.8f,1f,1.3f};
    public static final float[] TAX_LOY={14f,0f,-22f};
    public static final float[] TAX_DRIFT={0.25f,0f,-0.3f};
    public static final String[] CONDUCT_NAME={"Merciful","Pragmatic","Ruthless"};
    public static final String[] CONDUCT_DESC={"Conquered towns are spared: plunder halved, +3 conscience, grateful and loyal (75).","Conquered towns are looted and left alone: normal plunder, contentment 55.","Conquered towns are sacked: plunder +60%, -5 conscience, bitter and restless (25)."};
    public static final float[] CONDUCT_PLUNDER={0.5f,1f,1.6f};
    public static final float[] CONDUCT_DEED={3f,0f,-5f};
    public static final float[] CONDUCT_LOY={75f,55f,25f};

    // ---- class leanings: +1 good, -1 dark, 0 neither (index = class id) ----
    static final int[] LEAN={0,1,0,0,0,1,-1,-1,1,1,-1,1,1,1,1,0,0,1,-1,0};
    public static int lean(int cls){ return cls>=0&&cls<LEAN.length?LEAN[cls]:0; }
    /** Heroes of a strongly opposed leaning will not follow you. */
    public static boolean refuses(int cls,float align){ int l=lean(cls); return (l>0&&align<=-45f)||(l<0&&align>=45f); }
    /** Damage multiplier for a hero acting in line with, or against, the kingdom's conscience. */
    public static float resonance(int cls,float align){ int l=lean(cls); if(l==0) return 1f; float s=l*align; if(s>0) return 1f+0.0006f*s; if(s<=-30f) return 1f+0.0004f*s; return 1f; }

    // ---- perks ----
    public static float troopCostMul(float a){ return 1f-0.12f*good(a); }
    public static float itemPriceMul(float a){ return (1f-0.08f*good(a))*(1f+0.06f*evil(a)); }
    public static float allianceCostMul(float a){ return 1f-0.25f*good(a); }
    public static float giftCostMul(float a){ return 1f-0.20f*good(a); }
    public static float plunderMul(float a){ return 1f+0.40f*evil(a); }
    public static float tributeMul(float a){ return 1f+0.35f*evil(a); }
    public static float virtueDmg(float a){ return 1f+0.08f*good(a); }
    public static float dreadMul(float a){ return 1f-0.10f*evil(a); }
    public static int vassalAfter(float a){ return a<=-70f?3:a<=-40f?4:5; }
    public static String[] perkLines(float a){
        java.util.ArrayList<String> L=new java.util.ArrayList<>(); float g=good(a),e=evil(a);
        if(g>0.02f){ L.add(String.format("Troops cost %d%% less to raise.",Math.round(12*g))); L.add(String.format("Merchants and tributes cost %d%% less; allies %d%% cheaper.",Math.round(8*g),Math.round(25*g))); L.add(String.format("Your side deals +%d%% damage (virtue).",Math.round(8*g))); L.add("Neutral realms slowly warm to you."); L.add("Settlements grow more content."); if(a>=40f) L.add("Grateful villagers sometimes press gifts on you."); }
        if(e>0.02f){ L.add(String.format("Conquests and plunder yield +%d%%.",Math.round(40*e))); L.add(String.format("Vassals pay +%d%% tribute.",Math.round(35*e))); L.add(String.format("Foes deal -%d%% damage (dread).",Math.round(10*e))); L.add("Lords kneel after "+vassalAfter(a)+" lost towns, not 5."); L.add("Neutral realms grow wary. Merchants overcharge."); L.add("Settlements grow restless."); if(a<=-40f) L.add("Cowed villagers deliver tribute... and bounty hunters follow your trail."); }
        if(L.isEmpty()) L.add("No strong reputation either way. Your deeds will define you.");
        return L.toArray(new String[0]); }

    // ---- dilemmas ----
    public static final int D_COUNT=Dilemmas.COUNT;
    public static final String[] D_TITLE={"A Hungry Boy","The Captured Chief","Petition of the Starving","The Grain Thief","The Smuggler's Cargo","Mercy on the Field","The Priest's Plea"};
    public static final String[] D_TEXT={
        "A ragged boy lingers at the edge of your fire, eyeing your food. He is thin as a rail. He reminds you of someone you used to be.",
        "Your soldiers drag a bound bandit chief before you. His men have robbed travellers for years. The crowd awaits your verdict.",
        "Villagers kneel in the mud outside your hall. The harvest failed, and they beg you to lighten the levy before their children starve.",
        "A man is caught stealing grain from your stores. He says his family is hungry. The guards look to you for judgement.",
        "A hooded merchant offers you ore and stone at half price. No guild stamp. No questions. Just don't ask where it came from.",
        "A wounded enemy soldier crawls toward you, begging for mercy. His comrades have fled. Nobody is watching.",
        "A village priest asks for alms to rebuild the chapel that burned in the last raid. The people are watching to see what their lord will do."};
    public static final String[][] D_OPT={
        {"Share your food","Send him away","Take his last coin"},
        {"Hang him","Hold him for ransom","Let him go"},
        {"Grant relief","Refuse","Double the levy"},
        {"Forgive him and feed him","Fine him","Hang him"},
        {"Buy it","Report him to the guard","Seize the cargo"},
        {"Bind his wounds","Walk away","Finish him"},
        {"Donate to the chapel","Decline politely","Take the offering box"}};
}
