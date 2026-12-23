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
    static final LinkedHashMap<String,String[]> BY=new LinkedHashMap<>();
    static{ for(String s:DATA){ String[] f=s.split("\\|"); BY.put(f[0],f); } }
    final Game g; final Folk fk; int lastN=-1; final HashMap<String,Float> sums=new HashMap<>(); final ArrayList<String[]> active=new ArrayList<>();
    Legacy(Game g,Folk fk){ this.g=g; this.fk=fk; }
    void refresh(){ if(lastN==fk.done.size()) return; lastN=fk.done.size(); sums.clear(); active.clear(); for(String[] f:BY.values()){ if(!fk.done.contains("flag:"+f[0])) continue; active.add(f); for(String kv:f[3].split(",")){ String[] p=kv.split(":"); Float o=sums.get(p[0]); sums.put(p[0],(o==null?0f:o)+Float.parseFloat(p[1])); } } }
    public float sum(String key){ refresh(); Float v=sums.get(key); return v==null?0f:v; }
    public float mul(String key){ return Math.max(0.05f,1f+sum(key)); }
    public ArrayList<String[]> list(){ refresh(); return active; }
}
