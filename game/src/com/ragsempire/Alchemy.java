package com.ragsempire;
import java.util.*;
import org.json.*;

/** Alchemy: brew consumables from gold and materials, drink or throw them in the field. */
public final class Alchemy {
    public static final int N=5,MAX=9,MIGHT=0,STONE=1,VENOM=2,FLASK=3,PHOENIX=4;
    public static final String[] NAME={"Elixir of Might","Stoneskin Draught","Venom Oil","Fire Flask","Phoenix Draught"};
    public static final String[] DESC={"+25% damage dealt by your heroes for 2 minutes.","-25% damage taken by your heroes for 2 minutes.","Your heroes' next 20 hits deal +35% damage.","Thrown: 1.5x damage and burning to all foes within 7 m of you.","For 10 minutes, the first hero to fall is instantly raised again at half health (once)."};
    public static final int[] GOLD={60,50,40,30,250};
    public static final int[][] MAT={{4,0,0,2},{0,0,6,0},{0,0,0,3},{0,4,0,2},{2,0,0,8}};
    final Game g; public final int[] stock=new int[N]; public float mightT,stoneT,phoenixT; public int oil; public int brewed,used;
    public Alchemy(Game g){ this.g=g; }
    public String brewBlock(int k){ if(k<0||k>=N) return "?"; if(stock[k]>=MAX) return "Satchel full ("+MAX+")"; if(g.gold<GOLD[k]) return "Need "+GOLD[k]+" gold"; if(!g.canPay(MAT[k])) return "Need "+Game.costText(MAT[k]); return null; }
    public boolean brew(int k){ if(brewBlock(k)!=null) return false; g.gold-=GOLD[k]; g.pay(MAT[k]); stock[k]++; brewed++; g.snd(Sfx.POTION,g.active.x,g.active.z); g.say("Brewed: "+NAME[k]+"."); return true; }
    public String useBlock(int k){ if(k<0||k>=N||stock[k]<=0) return "None in the satchel"; if(g.active==null||g.active.dead||g.active.down) return "Cannot now"; if(k==MIGHT&&mightT>60f) return "Still strong"; if(k==STONE&&stoneT>60f) return "Still toughened"; if(k==VENOM&&oil>=10) return "Blades already oiled"; if(k==PHOENIX&&phoenixT>0f) return "Already ablaze"; if(k==FLASK){ boolean any=false; for(Game.Unit f:g.units) if(!f.dead&&f.kind==2&&Game.dist2xz(f.x,f.z,g.active.x,g.active.z)<=49f){ any=true; break; } if(!any) return "No foes within reach"; } return null; }
    public boolean use(int k){ if(useBlock(k)!=null) return false; Game.Unit h=g.active; stock[k]--; used++; g.snd(Sfx.POTION,h.x,h.z);
        if(k==MIGHT){ mightT=120f; g.floatText(h.x,h.y+2.8f,h.z,"MIGHT",0xff8040); } else if(k==STONE){ stoneT=120f; g.floatText(h.x,h.y+2.8f,h.z,"STONESKIN",0xc0c0c0); } else if(k==PHOENIX){ phoenixT=600f; g.floatText(h.x,h.y+2.8f,h.z,"PHOENIX",0xff9030); } else if(k==VENOM){ oil=20; g.floatText(h.x,h.y+2.8f,h.z,"VENOM",0x60e060); }
        else { float d=g.atkDamage(h)*1.5f; g.fx(3,h.x,h.y,h.z,0,0,8f,0.7f,0xff7030); for(Game.Unit f:new ArrayList<>(g.units)){ if(f.dead||f.kind!=2||Game.dist2xz(f.x,f.z,h.x,h.z)>49f) continue; g.hurt(h,f,d,0xff7030,false); g.applyStatus(h,f,Game.ST_BURN,d); } }
        return true; }
    /** damage multiplier hook for Game.hurt */
    public float mul(Game.Unit src,Game.Unit t){ float m=1f; if(t!=null&&t.kind==0&&stoneT>0f) m*=0.75f; if(src!=null&&src.kind==0){ if(mightT>0f) m*=1.25f; if(oil>0&&t!=null&&t.kind==2){ oil--; m*=1.35f; } } return m; }
    /** called when a hero would fall: raise them again if the draught is active */
    public boolean phoenixSave(Game.Unit t){ if(phoenixT<=0f||t==null||t.kind!=0) return false; phoenixT=0f; t.hp=Math.max(1f,t.maxhp*0.5f); t.down=false; t.dead=false; g.fx(3,t.x,t.y,t.z,0,0,10f,1.0f,0xff9030); g.floatText(t.x,t.y+2.8f,t.z,"REBORN",0xff9030); g.snd(Sfx.BUFF,t.x,t.z); g.say(t.name.split(" ")[0]+" rises from the ashes!"); return true; }
    public void tick(float dt){ if(phoenixT>0f) phoenixT=Math.max(0f,phoenixT-dt); if(mightT>0f) mightT=Math.max(0f,mightT-dt); if(stoneT>0f) stoneT=Math.max(0f,stoneT-dt); }
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ JSONArray a=new JSONArray(); for(int i=0;i<N;i++) a.put(stock[i]); o.put("st",a); o.put("m",(double)mightT); o.put("s",(double)stoneT); o.put("p",(double)phoenixT); o.put("o",oil); o.put("b",brewed); o.put("u",used); }catch(Exception e){} return o; }
    public void load(JSONObject o){ Arrays.fill(stock,0); mightT=stoneT=phoenixT=0f; oil=brewed=used=0; if(o==null) return; JSONArray a=o.optJSONArray("st"); if(a!=null) for(int i=0;i<N&&i<a.length();i++) stock[i]=Math.max(0,Math.min(MAX,a.optInt(i))); mightT=(float)o.optDouble("m",0); stoneT=(float)o.optDouble("s",0); phoenixT=(float)o.optDouble("p",0); oil=o.optInt("o"); brewed=o.optInt("b"); used=o.optInt("u"); }
}
