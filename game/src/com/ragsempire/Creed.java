package com.ragsempire;
import java.util.*;
import org.json.*;

/** Moral gameplay: companion approval, sworn Vows and Crown Edicts. Their numeric effects flow through Legacy.sum(key). */
public final class Creed {
    // ---------------- vows ----------------
    public static final String[] VOW_NAME={"Vow of Mercy","Vow of Honour","Vow of Charity","Vow of the Iron Crown"};
    public static final String[] VOW_RULE={"Never commit a cruel act (any deed of -3 shame or worse breaks it).","Never strike from the shadows, cheat at dice, or commit a vile act (-6 shame).","Never levy harsh taxes or commit a heavy shame (-5).","Never show kindness: any deed of +3 honour or more breaks it. Needs a conscience no higher than Pragmatic."};
    public static final String[] VOW_BOON={"You and your party regain 0.6% health every second.","+10% damage against enemies that have already noticed you, and 3% less damage taken.","Merchants sell for 6% less and your settlements grow content faster.","+10% damage and +8% settlement income, as the realm pays tribute out of fear."};
    static final String[] VOW_KEYS={"regen:0.006","taken:-0.03","price:-0.06,loy:0.03","dealt:0.10,income:0.08"};
    public final boolean[] vow=new boolean[4]; public float obT,cdT,keptT; boolean breaking;
    public int maxVows(){ return g.moralTier()>=5?3:2; }
    public int vowCount(){ int n=0; for(boolean b:vow) if(b) n++; return n; }
    /** null if the vow can be sworn, otherwise why not */
    public String swearBlock(int v){ if(vow[v]) return "Already sworn"; if(vowCount()>=maxVows()) return "At most "+maxVows()+" vows"; if(cdT>0f) return "The gods are not listening: "+(int)cdT+"s"; if(v==3&&(vow[0]||vow[2])) return "Cannot be sworn with Mercy or Charity"; if((v==0||v==2)&&vow[3]) return "Cannot be sworn with the Iron Crown"; if(v==3&&g.align>15f) return "Your conscience is too clean"; if(v==0&&g.align<=-40f) return "Too much blood on your hands"; if(v==2&&g.taxPolicy==2) return "End harsh taxes first"; return null; }
    public boolean swear(int v){ if(swearBlock(v)!=null) return false; vow[v]=true; g.say("You swear the "+VOW_NAME[v]+"."); return true; }
    public void renounce(int v){ if(!vow[v]) return; vow[v]=false; cdT=Math.max(cdT,120f); g.say("You set aside the "+VOW_NAME[v]+" before breaking it."); }
    void breakVow(int v,String why){ if(!vow[v]||breaking) return; breaking=true; vow[v]=false; obT=600f; cdT=300f; g.faith.onOathbreak(); g.deed(-8f,"Broke the "+VOW_NAME[v]+": "+why); g.say("Oathbreaker! Your damage and prices suffer for a time."); if(g.active!=null) g.snd(Sfx.FALL,g.active.x,g.active.z); breaking=false; }
    public void onDishonour(String why){ if(vow[1]) breakVow(1,why); }
    // ---------------- edicts ----------------
    // id|name|description|moral weight|effects (ad = honour drift per minute)
    public static final String[] ED={
        "alms|Alms Law|Poor relief from the treasury. Income -8%, contentment grows, kindness grows slowly.|1|income:-0.08,loy:0.04,ad:0.3",
        "levy|Great Levy|Compulsory service. Troops cost 25% less, contentment falls, cruelty grows slowly.|-1|troop:-0.25,loy:-0.04,ad:-0.25",
        "trade|Free Trade|Open roads and open markets. Income +6%, trade routes +15%, merchants 4% cheaper.|0|income:0.06,route:0.15,price:-0.04",
        "inquisition|The Inquisition|Zealots hunt dark magic. Undead hurt you 20% less, Rune mana -12%, cruelty grows.|-1|undead:-0.2,mana:-0.12,loy:0.03,ad:-0.3",
        "martial|Martial Law|Soldiers on every corner. You deal 5% more damage, income -5%, cruelty grows slightly.|-1|dealt:0.05,income:-0.05,ad:-0.1",
        "scholars|Patronage of Learning|Fund the scribes. Experience +8%, income -4%, kindness grows slightly.|1|xp:0.08,income:-0.04,ad:0.1",
        "tithe|The Heavy Tithe|Taxes from every hearth. Income +10%, contentment falls, cruelty grows.|-1|income:0.10,loy:-0.03,ad:-0.2",
        "amnesty|Amnesty|Forgive petty crimes. Notoriety fades three times faster, kindness grows, contentment rises.|1|loy:0.03,ad:0.25,forgive:2",
        "bounty|Bounty on Beasts|Pay for every pelt. Bonus coin per kill, income -4%.|0|gpk:0.4,income:-0.04,ad:-0.05",
        "pilgrim|Pilgrim Roads|Shrines along the road. Party regains 0.2% health per second, income -3%, kindness grows.|1|regen:0.002,income:-0.03,ad:0.15",
        "spymaster|Royal Spymaster|Whispers in every court. Enemies notice you 8% less, rumours cost 25% less, thieves' work is easier, cruelty grows slightly.|-1|detect:-0.08,rumor:-0.25,ad:-0.1",
        "cult|Cult of Personality|Statues, songs, and informers. Contentment rises, income -6%, cruelty grows quickly.|-1|loy:0.06,income:-0.06,ad:-0.35"};
    public static final int MAXED=3;
    public final boolean[] ed=new boolean[ED.length]; static final String[][] EDF=new String[ED.length][]; static{ for(int i=0;i<ED.length;i++) EDF[i]=ED[i].split("\\|"); }
    public int edictCount(){ int n=0; for(boolean b:ed) if(b) n++; return n; }
    public int edictCost(){ return 300*(1+edictCount())*(1+g.active.level/8); }
    public String enactBlock(int i){ if(ed[i]) return "Already in force"; if(edictCount()>=MAXED) return "At most "+MAXED+" edicts"; if(g.gold<edictCost()) return "Need "+edictCost()+" gold"; return null; }
    public boolean enact(int i){ if(enactBlock(i)!=null) return false; g.gold-=edictCost(); ed[i]=true; g.say("Edict proclaimed: "+EDF[i][1]+"."); g.folk.legacy.lastN=-1; return true; }
    public void repeal(int i){ if(!ed[i]) return; ed[i]=false; g.say("Edict repealed: "+EDF[i][1]+"."); }
    // ---------------- numeric effects ----------------
    public float sum(String key){ float s=0f; for(int v=0;v<4;v++) if(vow[v]) s+=part(VOW_KEYS[v],key); for(int i=0;i<ED.length;i++) if(ed[i]) s+=part(EDF[i][4],key); if(obT>0f){ if(key.equals("dealt")) s-=0.10f; else if(key.equals("price")) s+=0.08f; } if(key.equals("price")) s+=g.justice.priceAdd(); return s; }
    public static float part(String keys,String key){ for(String kv:keys.split(",")){ String[] p=kv.split(":"); if(p[0].equals(key)) return Float.parseFloat(p[1]); } return 0f; }
    float moralWeight(){ float w=0; for(int i=0;i<ED.length;i++) if(ed[i]) w+=Integer.parseInt(EDF[i][3]); return w; }
    // ---------------- companions ----------------
    public static final String[] MOOD={"Disillusioned","Uneasy","Content","Loyal","Devoted"};
    public static int tier(float a){ return a>=75f?4:a>=40f?3:a>-40f?2:a>-75f?1:0; }
    public static final int[] MOOD_COLOR={0xff6040,0xe0a040,0xc8c8c8,0x80d8ff,0xffe070};
    /** +1 idealist, -1 ruthless, 0 pragmatist */
    public int temper(Game.Unit h){ int l=Morality.lean(h.cls); if(l!=0) return l; return ((h.name.hashCode()&0x7fffffff)%3)-1; }
    public String temperName(Game.Unit h){ int t=temper(h); return t>0?"idealist":t<0?"hard-nosed":"pragmatist"; }
    public static float apprMul(float a){ int t=tier(a); return t==4?1.10f:t==3?1.04f:t==1?0.94f:t==0?0.85f:1f; }
    boolean companion(Game.Unit h){ return h!=null&&h.kind==0&&!g.roster.isEmpty()&&h!=g.roster.get(0); }
    void shift(Game.Unit h,float d){ float b=h.appr; h.appr=Math.max(-100f,Math.min(100f,h.appr+d)); int tb=tier(b),ta=tier(h.appr); if(ta<tb&&ta<=1) g.say(h.name+(ta==0?" has lost faith in your leadership.":" is growing uneasy about the way you lead.")); else if(ta>tb&&ta>=3) g.say(h.name+(ta==4?" is devoted to you.":" trusts you more now.")); }
    public void onDeed(float app){ if(breaking) return; g.faith.onDeed(app); if(app<=-3f&&vow[0]) breakVow(0,"cruelty"); if(app<=-6f&&vow[1]) breakVow(1,"a vile act"); if(app<=-5f&&vow[2]) breakVow(2,"a heavy shame"); if(app>=3f&&vow[3]) breakVow(3,"an act of kindness");
        for(Game.Unit h:g.roster){ if(!companion(h)) continue; int t=temper(h); shift(h,t!=0?app*t*0.9f:Math.abs(app)*0.05f); } }
    public void onKill(Game.Unit killer){ if(killer!=null&&killer.kind!=2) for(Game.Unit h:g.roster) if(companion(h)&&h.appr>-60f&&h.appr<60f) h.appr=Math.min(60f,h.appr+0.04f); }
    public float hit(Game.Unit src,Game.Unit t,float dmg){ if(src!=null&&src==g.active&&vow[1]&&t!=null&&t.kind==2&&t.target!=null) dmg*=1.10f; if(companion(src)&&t!=null&&t.kind==2) dmg*=apprMul(src.appr); if(companion(t)&&t.appr>=75f) dmg*=0.92f; return dmg; }
    static final String[][] TALK={
        {"I'll fight, but I'm starting to wonder what for.","Don't ask me to keep pretending this is right.","One of these days I may simply walk away."},
        {"Some of the things you have done sit badly with me.","I follow you, but my doubts are growing.","We should talk about the kind of ruler you are becoming."},
        {"Lead, and I will follow.","Nothing to complain about. Yet.","The road is long. Let us walk it."},
        {"I'd follow you through fire.","You are doing better than most would.","Proud to stand at your side."},
        {"I am yours, to the last breath.","Whatever comes, you will not face it alone.","You are the reason I still believe in anything."}};
    static final String[] TEMPER_LINE={"I like a leader who spares the weak. Do more of it.","Soft hearts lose wars. I admire a firm hand.","I judge by results. Win, and I will be happy."};
    public String talk(Game.Unit h){ int hs=(h.name+(int)(g.playTime/300f)).hashCode()&0x7fffffff; if(hs%4==3){ int t=temper(h); return TEMPER_LINE[t>0?0:t<0?1:2]; } return TALK[tier(h.appr)][hs%3]; }
    public int giftCost(Game.Unit h){ return 80+25*h.level; }
    public String giftBlock(Game.Unit h){ if(!companion(h)) return "Not a companion"; if(h.apprT>0f) return "They need time ("+(int)h.apprT+"s)"; if(g.gold<giftCost(h)) return "Need "+giftCost(h)+" gold"; if(h.appr>=95f) return "Already devoted"; return null; }
    public boolean gift(Game.Unit h){ if(giftBlock(h)!=null) return false; g.gold-=giftCost(h); h.apprT=300f; shift(h,10f); g.say("A thoughtful gift lifts "+h.name+"'s spirits."); return true; }
    // ---------------- tick ----------------
    final Game g; float minT,keepT; public Creed(Game g){ this.g=g; }
    public void tick(float dt){ if(g.active==null) return; if(obT>0f){ obT-=dt; if(obT<=0f) g.say("The stain of oathbreaking fades."); } if(cdT>0f) cdT=Math.max(0f,cdT-dt); for(Game.Unit h:g.roster) if(h.apprT>0f) h.apprT-=dt;
        if(vow[2]&&g.taxPolicy==2) breakVow(2,"harsh taxes"); if(vow[3]&&g.align>15f) breakVow(3,"too righteous");
        keepT+=dt; if(keepT>=600f){ keepT=0f; if(vow[0]||vow[1]||vow[2]) g.deed(0.8f,"Kept your sacred vows"); }
        minT+=dt; if(minT>=15f){ float s=minT; minT=0f; float ad=sum("ad"); if(ad!=0f){ g.align=Math.max(-100f,Math.min(100f,g.align+ad*s/60f)); } float w=moralWeight(); if(w!=0f) for(Game.Unit h:g.roster){ if(!companion(h)) continue; int t=temper(h); if(t!=0) shift(h,t*w*0.25f*s/15f); } } }
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ JSONArray v=new JSONArray(); for(boolean b:vow) v.put(b); o.put("v",v); JSONArray e=new JSONArray(); for(boolean b:ed) e.put(b); o.put("e",e); o.put("ob",(double)obT); o.put("cd",(double)cdT); }catch(Exception x){} return o; }
    public void load(JSONObject o){ Arrays.fill(vow,false); Arrays.fill(ed,false); obT=cdT=0f; if(o==null) return; JSONArray v=o.optJSONArray("v"),e=o.optJSONArray("e"); if(v!=null) for(int i=0;i<v.length()&&i<vow.length;i++) vow[i]=v.optBoolean(i); if(e!=null) for(int i=0;i<e.length()&&i<ed.length;i++) ed[i]=e.optBoolean(i); obT=(float)o.optDouble("ob",0); cdT=(float)o.optDouble("cd",0); g.folk.legacy.lastN=-1; }
}
