package com.ragsempire;
import java.util.*;
import org.json.*;

/** Settlement job board and tavern: odd jobs for coin and a game of dice. The board refreshes every ten minutes. */
public final class Jobs {
    public static final int COURIER=0,CULL=1,HUNT=2,SUPPLY=3,WANTED=4,MAX_ACTIVE=3;
    public static final String[] KIND={"Courier","Pest Control","Game Hunt","Supply Run","Wanted"}; static final int[] OUTLAW={Defs.BANDIT,Defs.ORC,Defs.WARLORD,Defs.DMAGE,Defs.BARCHER,Defs.TROLL};
    public static final float NEAR=45f,EPOCH=600f;
    public static final int[] BETS={50,100,250,500};
    public static final class Job { public int kind,need,prog,reward,base; public String from,to,title; public float timer; public int mat; public boolean fresh; public float wx,wz; public int ft; public Game.Unit tgt; }
    final Game g; public final ArrayList<Job> active=new ArrayList<>(); public int done; public final HashSet<String> takenKeys=new HashSet<>(); public int diceWon,diceLost; public int lastDie1,lastDie2,lastHouse1,lastHouse2; public String diceMsg="";
    public Jobs(Game g){ this.g=g; }
    public boolean near(World.Poi p){ return g.active!=null&&p!=null&&p.dist(g.active.x,g.active.z)<NEAR; }
    public int epoch(){ return (int)(g.playTime/EPOCH); }
    static boolean settled(World.Poi p){ return p!=null&&p.id!=null&&p.name!=null&&(p.type==World.T_TOWN||p.type==World.T_VILLAGE); }
    /** Other settlements within reach of a poi, nearest first. */
    public ArrayList<World.Poi> neighbours(World.Poi p){ final float px=p.x,pz=p.z; String[] id=p.id.split(","); int rx=Integer.parseInt(id[0]),rz=Integer.parseInt(id[1]); ArrayList<World.Poi> out=new ArrayList<>();
        for(int i=rx-3;i<=rx+3;i++) for(int j=rz-3;j<=rz+3;j++){ if(i==rx&&j==rz) continue; World.Poi q=g.world.poiOfRegion(i,j); if(settled(q)) out.add(q); }
        Collections.sort(out,(a,b)->Float.compare(a.dist(px,pz),b.dist(px,pz))); return out; }
    /** The posted jobs for a settlement this epoch. Stable until the board refreshes. */
    public ArrayList<Job> board(World.Poi p){ ArrayList<Job> out=new ArrayList<>(); if(!settled(p)) return out; Random r=new Random((p.id.hashCode()*31L+epoch())*7919L+13); int lv=Math.max(1,Math.max(p.level,g.active!=null?g.active.level/2:1)); ArrayList<World.Poi> nb=neighbours(p);
        for(int k=0;k<4;k++){ Job j=new Job(); j.kind=k==3?SUPPLY:r.nextInt(4); if(j.kind==COURIER&&nb.isEmpty()) j.kind=CULL; if(k==2&&lv>=3&&new Random(p.id.hashCode()*131L+epoch()*17L).nextInt(3)==0) j.kind=WANTED; j.from=p.id; j.fresh=true;
            switch(j.kind){
                case COURIER: { World.Poi d=nb.get(r.nextInt(Math.min(4,nb.size()))); float dist=d.dist(p.x,p.z); j.to=d.id; j.reward=(int)((30+dist*0.22f)*(1f+lv/6f)); j.timer=dist/3.5f+60f; j.title="Deliver a sealed parcel to "+d.name; j.need=1; break; }
                case CULL: { j.need=5+lv/2+r.nextInt(4); j.reward=(int)(j.need*(14+lv*3)); j.title="Slay "+j.need+" hostile foes in the wilds"; break; }
                case WANTED: { int n=Math.min(OUTLAW.length,lv>=10?6:lv>=6?5:4); j.ft=OUTLAW[r.nextInt(n)]; float ang=r.nextFloat()*6.2832f,dd=150f+r.nextFloat()*110f; j.wx=p.x+(float)Math.cos(ang)*dd; j.wz=p.z+(float)Math.sin(ang)*dd; j.need=1; j.reward=(int)(260+lv*110); j.title="WANTED: a notorious "+Defs.FOE[j.ft].name.toLowerCase()+" ("+Treasure.dirName(ang)+" of "+p.name+")"; break; }
                case HUNT: { j.need=3+r.nextInt(4); j.reward=(int)(j.need*(18+lv*2)); j.title="Bring in "+j.need+" game animals"; break; }
                default: { j.mat=r.nextInt(4); j.need=15+r.nextInt(4)*5; j.reward=(int)(j.need*(5+lv*0.4f)*(j.mat==3?2.2f:j.mat==2?1.4f:1f)); j.title="Deliver "+j.need+" "+Game.MAT_NAMES[j.mat]; break; } }
            out.add(j); }
        return out; }
    public String key(World.Poi p,int idx){ return p.id+"#"+epoch()+"#"+idx; }
    public boolean taken(World.Poi p,int idx){ return takenKeys.contains(key(p,idx)); }
    public boolean accept(World.Poi p,int idx){ ArrayList<Job> b=board(p); if(idx<0||idx>=b.size()||!near(p)||taken(p,idx)) return false; Job j=b.get(idx);
        if(j.kind==SUPPLY){ if(g.mat[j.mat]+0.001f<j.need) return false; g.mat[j.mat]-=j.need; takenKeys.add(key(p,idx)); pay(j); return true; }
        if(active.size()>=MAX_ACTIVE) return false; takenKeys.add(key(p,idx)); j.fresh=false; j.base=j.kind==CULL?g.kills:g.hunted; if(j.kind==WANTED) spawnTarget(j); active.add(j); g.say("Job taken: "+j.title+" ("+j.reward+" gold)."); return true; }
    void pay(Job j){ int lv=g.active!=null?g.active.level:1; g.gold+=j.reward; if(g.active!=null) g.gainXp(g.active,8L*lv+j.reward/4); done++; g.say("JOB DONE: "+j.title+". +"+j.reward+" gold."); g.trials.onJob(); g.live.onJob();
        if(done%5==0){ if(g.rng.nextFloat()<0.5f) g.treasure.give("a grateful client's tip"); else if(g.rng.nextFloat()<0.3f) g.rollRelic(lv); } }
    void spawnTarget(Job j){ int lv=Math.max(3,g.active!=null?g.active.level:3); Game.Unit u=g.makeFoe(j.ft,lv,j.wx,j.wz); g.champs.promote(u,1+g.rng.nextInt(7)); j.title=u.name+" ("+Defs.FOE[j.ft].name+")"; g.units.add(u); j.tgt=u; }
    public void abandon(int i){ if(i>=0&&i<active.size()){ Job d=active.get(i); if(d.tgt!=null&&!d.tgt.dead) g.units.remove(d.tgt); g.say("You drop the job: "+active.get(i).title+"."); active.remove(i); } }
    public String hudLine(){ if(active.isEmpty()) return null; Job j=active.get(0); String t=KIND[j.kind]+": ";
        switch(j.kind){ case WANTED: { if(g.active==null) return t; float dx=j.wx-g.active.x,dz=j.wz-g.active.z; return t+j.title+" - "+(int)Math.sqrt(dx*dx+dz*dz)+"m "+Treasure.dirName((float)Math.atan2(dz,dx)); } case COURIER: { World.Poi d=g.findPoi(j.to); return t+"to "+(d==null?"?":d.name)+" "+(int)Math.max(0,j.timer)+"s"; } case CULL: return t+Math.max(0,g.kills-j.base)+"/"+j.need+" foes"; default: return t+Math.max(0,g.hunted-j.base)+"/"+j.need+" animals"; } }
    public void tick(float dt){ if(g.active==null||active.isEmpty()) return;
        for(int i=active.size()-1;i>=0;i--){ Job j=active.get(i);
            if(j.kind==COURIER){ j.timer-=dt; World.Poi d=g.findPoi(j.to); if(d!=null&&d.dist(g.active.x,g.active.z)<14f){ active.remove(i); pay(j); continue; } if(j.timer<=0f){ g.say("Too late: the parcel for "+(d==null?"the recipient":d.name)+" is spoiled. Job failed."); active.remove(i); } }
            else if(j.kind==WANTED){ if(j.tgt!=null&&j.tgt.dead){ active.remove(i); pay(j); if(g.rng.nextFloat()<0.25f) g.rollRelic(Math.max(1,g.active.level)); } else if(j.tgt==null||!g.units.contains(j.tgt)){ spawnTarget(j); } else { j.wx=j.tgt.x; j.wz=j.tgt.z; } }
            else if(j.kind==CULL){ if(g.kills-j.base>=j.need){ active.remove(i); pay(j); } }
            else if(j.kind==HUNT){ if(g.hunted-j.base>=j.need){ active.remove(i); pay(j); } } } }
    /** Tavern dice: both roll two dice, high total wins. Doubles beat anything of equal total. */
    public boolean play(int bet){ if(bet<=0||g.gold<bet) { diceMsg="You cannot cover that wager."; return false; } lastDie1=1+g.rng.nextInt(6); lastDie2=1+g.rng.nextInt(6); lastHouse1=1+g.rng.nextInt(6); lastHouse2=1+g.rng.nextInt(6);
        int me=lastDie1+lastDie2,hs=lastHouse1+lastHouse2; boolean md=lastDie1==lastDie2,hd=lastHouse1==lastHouse2; int cmp=Integer.compare(me,hs); if(cmp==0) cmp=Boolean.compare(md,hd);
        if(cmp>0){ g.gold+=bet; diceWon+=bet; diceMsg="You roll "+me+" against "+hs+". You win "+bet+"!"; } else if(cmp<0){ g.gold-=bet; diceLost+=bet; diceMsg="You roll "+me+" against "+hs+". You lose "+bet+"."; } else diceMsg="You both roll "+me+". A push.";
        return true; }
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ JSONArray a=new JSONArray(); for(Job j:active){ JSONObject q=new JSONObject(); q.put("k",j.kind); q.put("n",j.need); q.put("r",j.reward); q.put("b",j.base); q.put("f",j.from); if(j.to!=null) q.put("t",j.to); q.put("ti",j.title); q.put("tm",(double)j.timer); q.put("wx",(double)j.wx); q.put("wz",(double)j.wz); q.put("ft",j.ft); a.put(q); } o.put("a",a); o.put("d",done); JSONArray tk=new JSONArray(); for(String s:takenKeys) tk.put(s); o.put("tk",tk); o.put("dw",diceWon); o.put("dl",diceLost); }catch(Exception e){} return o; }
    public void load(JSONObject o){ active.clear(); takenKeys.clear(); done=0; diceWon=diceLost=0; if(o==null) return; JSONArray a=o.optJSONArray("a"); if(a!=null) for(int i=0;i<a.length()&&i<MAX_ACTIVE;i++){ JSONObject q=a.optJSONObject(i); if(q==null) continue; Job j=new Job(); j.kind=Math.max(0,Math.min(4,q.optInt("k"))); j.wx=(float)q.optDouble("wx",0); j.wz=(float)q.optDouble("wz",0); j.ft=Math.max(0,Math.min(Defs.FOE.length-1,q.optInt("ft"))); j.need=q.optInt("n",1); j.reward=q.optInt("r"); j.base=q.optInt("b"); j.from=q.optString("f",null); j.to=q.optString("t",null); j.title=q.optString("ti","Job"); j.timer=(float)q.optDouble("tm",0); active.add(j); }
        done=o.optInt("d"); diceWon=o.optInt("dw"); diceLost=o.optInt("dl"); JSONArray tk=o.optJSONArray("tk"); if(tk!=null) for(int i=0;i<tk.length();i++){ String s=tk.optString(i); if(s!=null&&s.length()>0) takenKeys.add(s); } }
}
