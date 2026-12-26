package com.ragsempire;
import java.util.*;
import org.json.*;

/** Imperial Court: decrees only an Emperor can issue. */
public final class Court {
    public static final int N=4,LEVY=0,TRIBUTE=1,AMNESTY=2,TRIUMPH=3;
    public static final String[] NAME={"Imperial Levy","Grand Tribute","Imperial Amnesty","Triumph"};
    public static final String[] DESC={"Every settlement you own musters 2 more troops (up to its garrison limit). Costs 200 gold per settlement.","Collect three minutes of income at once. Every settlement's loyalty falls by 10.","Wipe your crimes from every realm: all Wanted heat is cleared. Costs 1000 gold.","A victory parade: heal and cleanse your whole party and receive a 150 s blessing."};
    public static final float[] CD={300f,600f,900f,480f};
    final Game g; public final float[] cd=new float[N]; public int issued;
    public Court(Game g){ this.g=g; }
    public String block(int k){ if(!g.empire) return "Only an Emperor holds court"; if(k<0||k>=N) return "?"; if(cd[k]>0f) return "Ready in "+(int)cd[k]+"s";
        if(k==LEVY){ if(g.owned.isEmpty()) return "No settlements"; if(g.gold<200*g.owned.size()) return "Need "+200*g.owned.size()+" gold"; } if(k==AMNESTY&&g.gold<1000) return "Need 1000 gold"; return null; }
    public boolean issue(int k){ if(block(k)!=null) return false; int n=0;
        if(k==LEVY){ g.gold-=200*g.owned.size(); for(Game.Own o:g.owned.values()){ int cap=Game.resCap(o); for(int i=0;i<2&&o.stock()<cap;i++){ o.troops[1+(o.stock()%3)]++; n++; } } g.say("The Emperor's levy musters "+n+" troops across the realm."); }
        else if(k==TRIBUTE){ int gold=(int)(g.incomePerMin*3f); g.gold+=gold; for(Game.Own o:g.owned.values()) o.loy=Math.max(0f,o.loy-10f); g.say("The provinces send "+gold+" gold in grand tribute, and mutter."); }
        else if(k==AMNESTY){ g.gold-=1000; for(int i=0;i<g.justice.heat.length;i++) g.justice.heat[i]=0f; g.say("By imperial decree, all crimes are forgiven."); }
        else { for(Game.Unit h:g.roster){ if(h.dead||h.down) continue; h.hp=h.maxhp; g.cleanse(h); } g.blessT=Math.max(g.blessT,150f); g.say("A triumph is held in your honour. Your party is renewed."); }
        cd[k]=CD[k]; issued++; g.snd(Sfx.HORN,g.active.x,g.active.z); return true; }
    public void tick(float dt){ for(int i=0;i<N;i++) if(cd[i]>0f) cd[i]=Math.max(0f,cd[i]-dt); }
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ JSONArray a=new JSONArray(); for(int i=0;i<N;i++) a.put((double)cd[i]); o.put("cd",a); o.put("n",issued); }catch(Exception e){} return o; }
    public void load(JSONObject o){ Arrays.fill(cd,0f); issued=0; if(o==null) return; JSONArray a=o.optJSONArray("cd"); if(a!=null) for(int i=0;i<N&&i<a.length();i++) cd[i]=(float)a.optDouble(i,0); issued=o.optInt("n"); }
}
