package com.ragsempire;
import java.util.*;

/** Lasting consequences of the choices made in story quests. Each flag set at a decision grants a permanent effect. */
public final class Legacy {
    // flag|title|description|key:value,...  (values are additive percentages unless noted: food, gpk and conq are flat per unit)
    public static final String[] DATA={
        "marta_kind|Anders' Light|Ships sail 8% faster, guided by the rebuilt lighthouse.|sea:0.08",
        "marta_truth|Wreckers' Redemption|Port families sell to you for 4% less.|price:-0.04",
        "silas_free|Silas's Network|Enemies notice you 10% less, thanks to a quiet network of friends.|detect:-0.10",
        "silas_turned|Crown's Favour|Settlement income +6% for helping the crown's law.|income:0.06",
        "ott_free|Valley Healers|Your party recovers 0.4% of its health every second.|regen:0.004",
        "ott_sold|Plague Profits|Settlement income +8%, but loyalty slowly sours.|income:0.08,loy:-0.03",
        "kaspar_steward|The Steward's Oath|Troops cost 10% less to hire.|troop:-0.10",
        "kaspar_taken|Usurper's Crown|Settlement income +10%, but loyalty slowly sours.|income:0.10,loy:-0.03",
        "agnes_rest|Hallowed Rest|Undead deal 15% less damage to you.|undead:-0.15",
        "agnes_bound|Bound Sentinel|Rune mana returns 20% faster.|mana:0.20",
        "tho_poor|Poacher's Gratitude|Every beast you kill leaves 3 food behind.|food:3",
        "tho_lord|Lord's Pardon|Every kill earns bonus coin, scaled to the foe's level.|gpk:0.5",
        "ilsa_break|The Thaw|Burning and chilling effects on your side are 25% weaker.|chill:-0.25",
        "ilsa_bind|Bound Winter|You deal 8% more damage.|dealt:0.08",
        "gun_spare|Gunnar's Respect|Your side takes 4% less damage.|taken:-0.04",
        "gun_win|Champion's Belt|You deal 6% more damage.|dealt:0.06",
        "perrin_seal|Trusted Courier|Trade routes pay 12% more.|route:0.12",
        "perrin_read|Spymaster's Ear|Tavern rumours cost half as much.|rumor:-0.5",
        "wulfric_burial|Veterans' Pride|Your soldiers deal 10% more damage.|soldier:0.10",
        "wulfric_sold|Collector's Gold|Every conquest pays bonus coin, scaled to your level.|conq:30",
        "sabine_burn|Free Spirit|Enemies notice you 8% less.|detect:-0.08",
        "sabine_keep|Leverage|Merchants sell to you for 6% less.|price:-0.06",
        "tobias_free|Fireworks for Children|Experience gained +5%.|xp:0.05",
        "tobias_paid|Royal Patronage|Settlement income +5%.|income:0.05"};
    // flag|remark townsfolk sometimes make about it
    static final String[] REMARK={
        "marta_kind|They say the light on the point is Anders' Light now. Sailors cross themselves when they pass it.",
        "marta_truth|The widow at the lighthouse speaks well of you. Honest folk are rare.",
        "silas_free|A man like Silas can vanish for good, with the right friends. Funny, that.",
        "silas_turned|The crown's collectors speak well of you. The rest of us keep our coins close.",
        "ott_free|The valley is healthier than it has been in years. Folk say it was you who shared the cure.",
        "ott_sold|They say the cure was sold dear. I do not say who sold it.",
        "kaspar_steward|The old banners fly again, for a steward and not a king. I think that is wiser.",
        "kaspar_taken|They say the last heir of the fallen crown left in a rage. The crown has a new owner.",
        "agnes_rest|The abbey bells are silent now. Midnight is a peaceful hour again.",
        "agnes_bound|There is something standing at the abbey gate that does not sleep. We do not look at it.",
        "tho_poor|The parish ate venison for a week. No one asks where it came from.",
        "tho_lord|The lord keeps the white stag's antlers over his fire. The poor remember who put them there.",
        "ilsa_break|They say the winter finally broke in the north. Ilsa's chimney smokes.",
        "ilsa_bind|They say the winter in the north has not left. They say it has a master now.",
        "gun_spare|Gunnar wears the belt and speaks of you with a strange respect.",
        "gun_win|They say you took the belt from Gunnar fairly. He has not been seen at the arena since.",
        "perrin_seal|Perrin delivers faithfully now. Sealed letters, no questions.",
        "perrin_read|There is a rumour about a letter and a man who read it. Not a loud one.",
        "wulfric_burial|There is a banner on a grave outside town. Old Wulfric salutes it every morning.",
        "wulfric_sold|A rich man hangs a faded banner above his fire. Wulfric does not talk about it.",
        "sabine_burn|A woman in a ruined wedding dress was seen laughing in the road. Free as a bird, they say.",
        "sabine_keep|They say a certain contract still exists, folded small. The wrong people would pay to see it.",
        "tobias_free|The children still talk about the puppet dragon. Some swear it breathed fire.",
        "tobias_paid|The king applauded a puppet show. Once. Folk talk of nothing else."};
    static final HashMap<String,String> REM=new HashMap<>(); static{ for(String r:REMARK){ String[] f=r.split("\\|",2); REM.put(f[0],f[1]); } }
    // landmarks: flag|npc home|kind  (kind drawn by the renderer)
    static final String[] LM={"marta_kind|marta|0","marta_truth|marta|1","wulfric_burial|wulfric|2","agnes_rest|agnes|3","agnes_bound|agnes|4","kaspar_steward|kaspar|5","tho_poor|thorn|6","ott_free|ottilie|7","gun_win|gunnar|8"};
    ArrayList<float[]> lmCache=new ArrayList<>(); float lmT; int lmN=-1;
    /** {x,y,z,kind,yaw} of the visible marks your choices left on the world */
    public ArrayList<float[]> landmarks(float dt){ lmT-=dt; if(lmT>0f&&lmN==fk.done.size()) return lmCache; lmT=3f; lmN=fk.done.size(); ArrayList<float[]> l=new ArrayList<>(); for(String s:LM){ String[] f=s.split("\\|"); if(!fk.done.contains("flag:"+f[0])) continue; Folk.Npc n=Folk.NBY.get(f[1]); World.Poi p=n==null?null:fk.home(n); if(p==null) continue; int h=Math.abs((f[0]+g.world.seed).hashCode()); float a=(h%628)/100f; float r=15f+(h/11%50)/10f; float x=p.x+(float)Math.cos(a)*r,z=p.z+(float)Math.sin(a)*r; l.add(new float[]{x,g.world.height(x,z),z,Integer.parseInt(f[2]),a}); } lmCache=l; return l; }
    float ilsaT;
    /** the north answers to what you chose for Ilsa */
    void ilsaTick(float dt){ ilsaT-=dt; if(ilsaT>0f) return; ilsaT=20f; boolean br=fk.done.contains("flag:ilsa_break"),bd=fk.done.contains("flag:ilsa_bind"); if(!br&&!bd) return; Folk.Npc n=Folk.NBY.get("ilsa"); World.Poi p=n==null?null:fk.home(n); if(p==null) return; int rx=Wonders.rx(p),rz=Wonders.rz(p); String key=Wonders.key(p); int cur=g.world.terraAt(p.x,p.z);
        if(bd){ if(cur<0){ g.world.setTerra(rx,rz,World.B_SNOW); g.wonders.dirtyRegion(rx,rz); g.say("Winter settles on the land around "+p.name+" and does not lift."); } if(g.weather.regionLeft(key)<200f) g.weather.setRegion(key,Weather.STORM,900f); }
        else { if(cur<0&&(p.biome==World.B_SNOW||p.biome==World.B_ICE)){ g.world.setTerra(rx,rz,World.B_GRASS); g.wonders.dirtyRegion(rx,rz); g.say("The ice around "+p.name+" melts. Green shoots push through the snow."); } if(g.weather.regionLeft(key)<200f) g.weather.setRegion(key,Weather.CLEAR,900f); } }
    public String remark(int h){ ArrayList<String[]> a=list(); if(a.isEmpty()) return null; return REM.get(a.get((h/3)%a.size())[0]); }
    static final LinkedHashMap<String,String[]> BY=new LinkedHashMap<>();
    static{ for(String s:DATA){ String[] f=s.split("\\|"); BY.put(f[0],f); } }
    final Game g; final Folk fk; int lastN=-1; final HashMap<String,Float> sums=new HashMap<>(); final ArrayList<String[]> active=new ArrayList<>();
    Legacy(Game g,Folk fk){ this.g=g; this.fk=fk; }
    void refresh(){ if(lastN==fk.done.size()) return; lastN=fk.done.size(); sums.clear(); active.clear(); for(String[] f:BY.values()){ if(!fk.done.contains("flag:"+f[0])) continue; active.add(f); for(String kv:f[3].split(",")){ String[] p=kv.split(":"); Float o=sums.get(p[0]); sums.put(p[0],(o==null?0f:o)+Float.parseFloat(p[1])); } } }
    public float sum(String key){ refresh(); Float v=sums.get(key); return (v==null?0f:v)+g.creed.sum(key)+g.faith.sum(key); }
    public float mul(String key){ return Math.max(0.05f,1f+sum(key)); }
    public ArrayList<String[]> list(){ refresh(); return active; }
}
