package com.ragsempire;
import java.util.*;
import org.json.*;

/** Feats: milestones that unlock automatically and give a permanent income bonus. */
public final class Feats {
    public static final String[] NAME={
        "First Blood","Slayer","Warlord of the Wilds","Wanderer","Cartographer","Landlord","Realm Builder","Crowned","Emperor",
        "Warband","Seasoned","Veteran","Champion","Arena Victor","Delver","Angler","Hunter","Brewer","Master Alchemist",
        "Beastmaster","Necromancer","Legion Lord","Skinwalker","Grave Tithe","Tycoon","Decreed","Reformer","Devout","Spymaster","Counter-Intelligence","Relic Hunter","Merchant League","Open Roads","Sworn Friend","Fellowship"};
    public static final String[] DESC={
        "Defeat 1 foe.","Defeat 100 foes.","Defeat 1000 foes.","Explore 100 tiles.","Explore 600 tiles.","Own 3 settlements.","Own 12 settlements.","Be crowned king.","Proclaim the Empire.",
        "Have 4 heroes.","Reach level 10.","Reach level 25.","Reach level 40.","Win an arena tournament.","Delve a ruin.","Catch 10 fish.","Hunt 10 animals.","Brew 5 potions.","Brew 30 potions.",
        "Tame a beast.","Raise 10 undead.","Raise or convert 100 undead.","Steal 5 shapes.","Convert a settlement's citizens.","Hold 100000 gold.","Issue 5 imperial decrees.","Have 3 edicts active.","Choose a patron god.","Run 10 covert operations.","Catch 5 enemy spies.","Find 10 relics.","Link 5 settlements into one trade network.","Keep 6 trade routes open at once.","Bond a companion to level 5.","Have 3 companions at bond level 3 or higher."};
    final Game g; public final boolean[] done=new boolean[NAME.length]; float t;
    public Feats(Game g){ this.g=g; }
    public int count(){ int n=0; for(boolean b:done) if(b) n++; return n; }
    /** permanent income bonus: +1% per feat */
    public float incomeMul(){ return 1f+0.01f*count(); }
    int value(int i){ switch(i){
        case 0: return g.kills>=1?1:0; case 1: return g.kills; case 2: return g.kills; case 3: return g.explored.size(); case 4: return g.explored.size(); case 5: case 6: return g.ownedCount();
        case 7: return g.crowned?1:0; case 8: return g.empire?1:0; case 9: return g.roster.size(); case 10: case 11: case 12: return g.active==null?0:g.active.level;
        case 13: return g.arenaWins; case 14: return g.delves; case 15: return g.fished; case 16: return g.hunted; case 17: case 18: return g.alch.brewed;
        case 19: return g.beasts.tamed; case 20: return g.necro.raised; case 21: return g.necro.raised+g.necro.converted; case 22: return g.necro.ripped;
        case 23: return g.necro.citizensTaken>0?1:0; case 24: return g.gold; case 25: return g.court.issued; case 26: return g.creed.edictCount(); case 27: return g.faith.god>=0?1:0; case 28: return g.intrigue.ops; case 29: return g.intrigue.caught; case 30: return g.relics.size(); case 31: { int m=0; for(Game.Route r:g.routes) m=Math.max(m,g.networkSize(r.a)); return m; } case 32: return g.routes.size(); case 33: return g.bonds.sworn(); case 34: return g.bonds.bonded3(); default: return 0; } }
    static final int[] NEED={1,100,1000,100,600,3,12,1,1,4,10,25,40,1,1,10,10,5,30,1,10,100,5,1,100000,5,3,1,10,5,10,5,6,1,3};
    public int progress(int i){ return Math.min(NEED[i],value(i)); }
    public int need(int i){ return NEED[i]; }
    public void tick(float dt){ t+=dt; if(t<4f) return; t=0f; for(int i=0;i<NAME.length;i++){ if(done[i]||value(i)<NEED[i]) continue; done[i]=true; g.say("FEAT: "+NAME[i]+" - permanent +1% income ("+count()+"/"+NAME.length+")."); g.snd(Sfx.HORN,g.active.x,g.active.z); } }
    public JSONArray save(){ JSONArray a=new JSONArray(); for(int i=0;i<done.length;i++) if(done[i]) a.put(i); return a; }
    public void load(JSONArray a){ Arrays.fill(done,false); if(a==null) return; for(int i=0;i<a.length();i++){ int k=a.optInt(i,-1); if(k>=0&&k<done.length) done[k]=true; } }
}
