package com.ragsempire;
import java.util.*;
import org.json.*;

/** Beast Tamer: tame wild beasts into the party, store, heal, breed and train them in settlement buildings. */
public final class Beasts {
    public static final int[] TAMEABLE={Defs.WOLF,Defs.BEAR,Defs.WYVERN,Defs.SPIDER,Defs.RAT,Defs.WASP,Defs.BULL,Defs.FOX,Defs.DEER,Defs.STAG,Defs.AUROCH,Defs.ALPACA};
    static final String[] NAMES={"Ash","Biscuit","Cinder","Dusk","Ember","Fang","Grim","Haze","Ivy","Juno","Kodo","Luna","Moss","Nibs","Onyx","Pebble","Quill","Rook","Sable","Thorn","Umber","Vex","Wren","Yarrow","Zeph"};
    public static final String[] BNAME={"Beast Vet","Beast Pen","Beast Breeder","Training Ground"};
    public static final int[] BUNLOCK={2,4,7,10}; // tamer skill points needed
    public static final String[] BDESC={"Heals beasts quickly, at your settlement and nearby.","Stores beasts (5 + 3 per level) and keeps them safe.","Pairs a male and female to raise young with better stats.","Training raises a beast's health, damage and armour."};
    public static boolean tameable(int cls){ for(int c:TAMEABLE) if(c==cls) return true; return false; }
    public static final class Rec { public int id,cls,level,xp,train; public String name,owner,loc; public float hpFrac=1f,bq,cd; public boolean female,dead; public Game.Unit u; }
    public static final class Breed { public String poi; public int a,b; public float t,total; }
    final Game g; public final ArrayList<Rec> list=new ArrayList<>(); public final ArrayList<Breed> breeds=new ArrayList<>(); int nextId=1; float syncT,slowT; public int tamed,lost,bred;
    public Beasts(Game g){ this.g=g; }
    // ---------- lookups ----------
    public Rec rec(int id){ for(Rec r:list) if(r.id==id) return r; return null; }
    public Rec of(Game.Unit u){ return u!=null&&u.beast?rec(u.bid):null; }
    public Game.Unit hero(String name){ if(name==null) return null; for(Game.Unit h:g.roster) if(h.name.equals(name)) return h; return null; }
    public String species(Rec r){ return Defs.FOE[r.cls].name; }
    public int points(Game.Unit h){ return h==null?0:g.treeSpent(h,Trees.TREE_BEAST); }
    public int bestPoints(){ int b=0; for(Game.Unit h:g.roster) b=Math.max(b,points(h)); return b; }
    public int cap(Game.Unit h){ return 3+3*points(h); }
    public int slots(Game.Unit h){ return h==null?0:h.sk[Trees.B_BOND]; }
    public int used(Game.Unit h){ int n=0; for(Rec r:list) if(r.loc==null&&h.name.equals(r.owner)) n++; return n; }
    public int free(Game.Unit h){ return Math.max(0,slots(h)-used(h)); }
    public int totalSlots(){ int n=0; for(Game.Unit h:g.roster) n+=slots(h); return n; }
    public int partyCount(){ int n=0; for(Rec r:list) if(r.loc==null) n++; return n; }
    public ArrayList<Rec> stored(String poi){ ArrayList<Rec> l=new ArrayList<>(); for(Rec r:list) if(poi.equals(r.loc)) l.add(r); return l; }
    // ---------- stats ----------
    public float hpOf(Game.Unit u){ Defs.Foe f=Defs.FOE[u.bc]; float h=f.hp*(1+0.25f*(u.level-1))*(1f+u.bq)*(1f+0.08f*u.btr); if(u.owner!=null) h*=1f+0.12f*u.owner.sk[Trees.B_VIGOR]+0.04f*u.owner.sk[Trees.B_PACK]; return h; }
    public float dmgOf(Game.Unit u){ Defs.Foe f=Defs.FOE[u.bc]; float d=f.dmg*(1+0.13f*(u.level-1))*(1f+u.bq)*(1f+0.08f*u.btr); if(u.owner!=null) d*=1f+0.10f*u.owner.sk[Trees.B_PACK]; if(u.bfury>0f) d*=1.5f; return d; }
    public float armorOf(Game.Unit u){ return 2f+u.level*1.2f+1.2f*u.btr+(u.owner!=null?2f*u.owner.sk[Trees.B_PACK]:0f); }
    // ---------- taming ----------
    public float tameChance(Game.Unit h,Game.Unit f){ float c=0.40f+0.10f*h.sk[Trees.B_LORE]+(1f-f.hp/f.maxhp)*0.4f-0.03f*Math.max(0,f.level-h.level); return Math.max(0.10f,Math.min(0.95f,c)); }
    public Game.Unit nearest(Game.Unit h,float r){ Game.Unit b=null; float bd=r*r; for(Game.Unit f:g.units){ if(f.dead||f.kind!=2||f.boss||f.nem>0||!tameable(f.cls)) continue; float d=Game.dist2xz(f.x,f.z,h.x,h.z); if(d<bd){ bd=d; b=f; } } return b; }
    public String tameBlock(Game.Unit h,Game.Unit f){ if(f==null) return "No tameable beast within reach."; if(free(h)<=0) return h.name.split(" ")[0]+" has no free beast slot ("+used(h)+"/"+slots(h)+")."; if(f.level>cap(h)) return "That "+Defs.FOE[f.cls].name+" (level "+f.level+") is too wild for you. Your limit is level "+cap(h)+"."; return null; }
    /** Returns false only if the attempt was blocked (no cooldown used). */
    public boolean tame(Game.Unit h){ Game.Unit f=nearest(h,9f); String b=tameBlock(h,f); if(b!=null){ g.say(b); return false; }
        float ch=tameChance(h,f); g.fx(2,f.x,f.y+1f,f.z,0,0,2.5f,0.8f,0x70d090);
        if(g.rng.nextFloat()<ch){ Rec r=new Rec(); r.id=nextId++; r.cls=f.cls; r.level=f.level; r.owner=h.name; r.hpFrac=Math.max(0.3f,f.hp/f.maxhp); r.female=g.rng.nextBoolean(); r.bq=0f; r.name=NAMES[g.rng.nextInt(NAMES.length)]+" the "+Defs.FOE[f.cls].name; f.dead=true; if(f.hp<=0f) f.hp=1f; list.add(r); tamed++; spawn(r,h);
            g.say(r.name+" accepts you. A new companion joins "+h.name.split(" ")[0]+"'s company."); g.floatText(f.x,f.y+2.6f,f.z,"TAMED",0x80ffa0); g.snd(Sfx.BUFF,f.x,f.z); return true; }
        f.target=h; f.alert=1f; g.say("The "+Defs.FOE[f.cls].name+" snarls and refuses ("+(int)(ch*100)+"% chance)!"); g.floatText(f.x,f.y+2.6f,f.z,"RESISTS",0xffa060); return true; }
    public Game.Unit spawn(Rec r,Game.Unit owner){ Game.Unit u=g.makeFoe(r.cls,r.level,owner.x+g.rng.nextFloat()*3-1.5f,owner.z+g.rng.nextFloat()*3-1.5f); u.kind=1; u.beast=true; u.bc=r.cls; u.cls=1; u.name=r.name; u.bq=r.bq; u.btr=r.train; u.bid=r.id; u.owner=owner; u.team=null; u.home=null; u.boss=false; u.target=null; u.level=r.level;
        u.maxhp=g.computeMaxHp(u); u.hp=Math.max(1f,u.maxhp*r.hpFrac); u.speed=Defs.FOE[r.cls].speed; u.y=g.world.height(u.x,u.z); r.u=u; if(owner.team!=null) g.addToTeam(owner.team,u); if(owner.inWorld) g.addUnit(u); return u; }
    // ---------- combat hooks ----------
    public void onKill(Game.Unit killer,Game.Unit t){ if(killer==null||!killer.beast||t==null) return; Rec r=of(killer); if(r==null) return; Game.Unit o=killer.owner; float m=1f+(o==null?0f:0.25f*o.sk[Trees.B_LORE]); r.xp+=(int)((2+t.level+(t.boss?10:0))*m); int need=8*r.level; int lcap=Math.min(40,(o==null?10:cap(o))+2);
        while(r.xp>=need&&r.level<lcap){ r.xp-=need; r.level++; killer.level=r.level; float f=killer.hp/killer.maxhp; killer.maxhp=g.computeMaxHp(killer); killer.hp=killer.maxhp*Math.min(1f,f+0.3f); g.floatText(killer.x,killer.y+2.8f,killer.z,"LEVEL "+r.level,0x80ffa0); g.say(r.name+" grows to level "+r.level+"."); need=8*r.level; } }
    public void onBeastDown(Game.Unit killer,Game.Unit u){ Rec r=of(u); if(r==null) return; Game.Unit o=u.owner; if(o!=null&&o.sk[Trees.B_SPIRIT]>0&&g.rng.nextFloat()<0.10f){ String v=vetPoi(); if(v!=null){ r.loc=v; r.hpFrac=0.25f; r.u=null; g.say("A spirit light carries "+r.name+" away - it wakes at the Beast Vet in "+(g.findPoi(v)==null?"a vet":g.findPoi(v).name)+"!"); g.floatText(u.x,u.y+2.6f,u.z,"SPIRIT BOND",0xa0e0ff); return; } }
        r.dead=true; lost++; g.say(r.name+" has fallen, and will not return."); }
    String vetPoi(){ for(Map.Entry<String,Game.Own> e:g.owned.entrySet()){ Game.Own o=e.getValue(); if(o.vet>0&&stored(e.getKey()).size()<capOf(o)) return e.getKey(); } return null; }
    // ---------- buildings ----------
    public int level(Game.Own o,int k){ return k==0?o.vet:k==1?o.pen:k==2?o.breeder:o.trainer; }
    public int capOf(Game.Own o){ return (o.pen>0?2+3*o.pen:0)+2*o.vet; }
    public boolean unlocked(int k){ return bestPoints()>=BUNLOCK[k]; }
    public int cost(World.Poi p,int k){ Game.Own o=g.owned.get(p.id); int l=o==null?0:level(o,k); return (int)((220+60*k)*Math.pow(1.8,l)*(1+p.level*0.2f)*(1f-0.05f*g.pk(Trees.T_FOREMAN))); }
    public int[] mat(World.Poi p,int k){ Game.Own o=g.owned.get(p.id); int l=o==null?0:level(o,k); return new int[]{0,12+10*l,6+6*l,k==3?2+3*l:0}; }
    public String block(World.Poi p,int k){ Game.Own o=g.owned.get(p.id); if(o==null) return "Not yours"; if(!unlocked(k)) return "Needs "+BUNLOCK[k]+" Beast Tamer points"; if(level(o,k)>=3) return "Max level"; if(g.gold<cost(p,k)) return "Need "+cost(p,k)+" gold"; if(!g.canPay(mat(p,k))) return "Need "+Game.costText(mat(p,k)); return null; }
    public boolean build(World.Poi p,int k){ if(block(p,k)!=null) return false; Game.Own o=g.owned.get(p.id); g.gold-=cost(p,k); g.pay(mat(p,k)); if(k==0) o.vet++; else if(k==1) o.pen++; else if(k==2) o.breeder++; else o.trainer++; g.say(p.name+": "+BNAME[k]+" level "+level(o,k)+" built."); return true; }
    // ---------- party / storage ----------
    public String storeBlock(Rec r,World.Poi p){ Game.Own o=p==null?null:g.owned.get(p.id); if(o==null) return "Open one of your settlements first"; if(capOf(o)<=0) return "Build a Beast Pen first"; if(r.loc!=null) return "Already stored"; if(stored(p.id).size()>=capOf(o)) return "The pens are full"; Game.Unit h=hero(r.owner); if(h==null||Game.dist2xz(h.x,h.z,p.x,p.z)>60f*60f) return "Bring the party to "+p.name; return null; }
    public boolean store(Rec r,World.Poi p){ if(storeBlock(r,p)!=null) return false; if(r.u!=null){ r.hpFrac=r.u.hp/Math.max(1f,r.u.maxhp); r.u.dead=true; if(r.u.team!=null) r.u.team.members.remove(r.u); g.removeUnit(r.u); r.u=null; } r.loc=p.id; g.say(r.name+" is settled in the pen at "+p.name+"."); return true; }
    public Game.Unit freeHero(Game.Unit prefer){ if(prefer!=null&&free(prefer)>0) return prefer; if(g.active!=null&&free(g.active)>0) return g.active; for(Game.Unit h:g.roster) if(free(h)>0&&!h.dead) return h; return null; }
    public String withdrawBlock(Rec r){ if(r.loc==null) return "Already with you"; if(freeHero(null)==null) return "No hero has a free beast slot"; return null; }
    public boolean withdraw(Rec r){ if(withdrawBlock(r)!=null) return false; Game.Unit h=freeHero(null); r.loc=null; r.owner=h.name; spawn(r,h); g.say(r.name+" joins "+h.name.split(" ")[0]+"."); return true; }
    public boolean reassign(Rec r){ if(r.loc!=null) return false; Game.Unit cur=hero(r.owner); int n=g.roster.size(); int s=Math.max(0,g.roster.indexOf(cur)); for(int i=1;i<=n;i++){ Game.Unit h=g.roster.get((s+i)%n); if(h!=cur&&free(h)>0&&!h.dead){ r.owner=h.name; if(r.u!=null){ r.u.owner=h; if(h.team!=null) g.addToTeam(h.team,r.u); float f=r.u.hp/r.u.maxhp; r.u.maxhp=g.computeMaxHp(r.u); r.u.hp=r.u.maxhp*f; } g.say(r.name+" now follows "+h.name.split(" ")[0]+"."); return true; } } return false; }
    public boolean release(Rec r){ if(r.u!=null){ r.u.dead=true; if(r.u.team!=null) r.u.team.members.remove(r.u); g.removeUnit(r.u); r.u=null; } r.dead=true; g.say(r.name+" is released into the wild."); return true; }
    // ---------- vet / training ----------
    boolean nearPoi(Rec r,World.Poi p){ if(r.loc!=null) return r.loc.equals(p.id); Game.Unit h=hero(r.owner); return h!=null&&Game.dist2xz(h.x,h.z,p.x,p.z)<=60f*60f; }
    public int healCost(Rec r){ return 10+3*r.level; }
    public String healBlock(Rec r,World.Poi p){ Game.Own o=g.owned.get(p.id); if(o==null||o.vet<=0) return "Needs a Beast Vet"; if(!nearPoi(r,p)) return "Too far from "+p.name; float f=r.u!=null?r.u.hp/r.u.maxhp:r.hpFrac; if(f>=0.99f) return "Already healthy"; if(g.gold<healCost(r)) return "Need "+healCost(r)+" gold"; return null; }
    public boolean heal(Rec r,World.Poi p){ if(healBlock(r,p)!=null) return false; g.gold-=healCost(r); r.hpFrac=1f; if(r.u!=null) r.u.hp=r.u.maxhp; g.say(r.name+" is tended by the vet and recovers."); return true; }
    public int trainCap(Game.Own o){ return 2*o.trainer; }
    public int trainCost(Rec r){ return (int)(100*(1+r.train)*(1+r.level/6f)); }
    public String trainBlock(Rec r,World.Poi p){ Game.Own o=g.owned.get(p.id); if(o==null||o.trainer<=0) return "Needs a Training Ground"; if(!nearPoi(r,p)) return "Too far from "+p.name; if(r.train>=trainCap(o)) return "Training maxed for this level ("+trainCap(o)+")"; if(g.gold<trainCost(r)) return "Need "+trainCost(r)+" gold"; return null; }
    public boolean train(Rec r,World.Poi p){ if(trainBlock(r,p)!=null) return false; g.gold-=trainCost(r); r.train++; if(r.u!=null){ r.u.btr=r.train; float f=r.u.hp/r.u.maxhp; r.u.maxhp=g.computeMaxHp(r.u); r.u.hp=r.u.maxhp*f; } g.say(r.name+" completes training (rank "+r.train+")."); return true; }
    // ---------- breeding ----------
    public int breedCost(Rec a,Rec b){ return 120+25*((a.level+b.level)/2); }
    public String breedBlock(Rec a,Rec b,World.Poi p){ Game.Own o=g.owned.get(p.id); if(o==null||o.breeder<=0) return "Needs a Beast Breeder"; if(a==null||b==null||a==b) return "Pick two beasts"; if(!p.id.equals(a.loc)||!p.id.equals(b.loc)) return "Both must be penned here"; if(a.cls!=b.cls) return "They must be the same species"; if(a.female==b.female) return "You need one male and one female"; if(a.level<3||b.level<3) return "Both must be at least level 3"; if(a.cd>0f||b.cd>0f) return "They need to rest first"; int act=0; for(Breed x:breeds) if(x.poi.equals(p.id)) act++; if(act>=o.breeder) return "The breeder is busy"; if(stored(p.id).size()+act>=capOf(o)) return "No room for the young"; if(g.gold<breedCost(a,b)) return "Need "+breedCost(a,b)+" gold"; return null; }
    public boolean breed(Rec a,Rec b,World.Poi p){ if(breedBlock(a,b,p)!=null) return false; Game.Own o=g.owned.get(p.id); g.gold-=breedCost(a,b); Breed x=new Breed(); x.poi=p.id; x.a=a.id; x.b=b.id; x.total=x.t=300f/(1f+0.3f*o.breeder); breeds.add(x); a.cd=b.cd=900f; g.say(a.name+" and "+b.name+" are paired. Young are expected soon."); return true; }
    void finishBreed(Breed x){ Game.Own o=g.owned.get(x.poi); Rec a=rec(x.a),b=rec(x.b); int cls=a!=null?a.cls:b!=null?b.cls:Defs.WOLF; float pq=(a==null?0f:a.bq)+(b==null?0f:b.bq); int lv=Math.max(1,((a==null?3:a.level)+(b==null?3:b.level))/6); Rec r=new Rec(); r.id=nextId++; r.cls=cls; r.level=lv; r.loc=x.poi; r.owner=g.roster.get(0).name; r.female=g.rng.nextBoolean(); r.bq=Math.min(1f,0.10f+0.05f*(o==null?0:o.breeder)+0.45f*(pq/2f)+g.rng.nextFloat()*0.05f); r.name=NAMES[g.rng.nextInt(NAMES.length)]+" the "+Defs.FOE[cls].name; r.hpFrac=1f; list.add(r); bred++; World.Poi p=g.findPoi(x.poi); g.say("A healthy "+Defs.FOE[cls].name+" is born in "+(p==null?"the pens":p.name)+": "+r.name+" (+"+(int)(r.bq*100)+"% stats)."); }
    // ---------- tick ----------
    public void tick(float dt){ if(g.active==null) return; syncT+=dt; if(syncT<0.5f) return; float s=syncT; syncT=0f;
        for(Iterator<Rec> it=list.iterator();it.hasNext();){ Rec r=it.next(); if(r.cd>0f) r.cd-=s;
            if(r.loc!=null){ Game.Own o=g.owned.get(r.loc); if(o==null){ g.say(r.name+" slips out of the abandoned pens and returns to the wild."); it.remove(); continue; } r.hpFrac=Math.min(1f,r.hpFrac+(0.008f+0.03f*o.vet)*s); continue; }
            if(r.dead){ it.remove(); continue; } Game.Unit h=hero(r.owner); if(h==null||h.dead){ h=g.roster.isEmpty()?null:g.roster.get(0); if(h==null) continue; r.owner=h.name; if(r.u!=null) r.u.owner=h; }
            Game.Unit u=r.u; if(u==null){ spawn(r,h); u=r.u; }
            if(u.dead){ it.remove(); lost++; continue; }
            r.hpFrac=u.hp/Math.max(1f,u.maxhp); u.level=r.level; u.bfury=Math.max(0f,u.bfury-s);
            if(h.team!=null&&u.team!=h.team) g.addToTeam(h.team,u);
            if(h.inWorld&&!u.inWorld){ u.x=h.x+g.rng.nextFloat()*3-1.5f; u.z=h.z+g.rng.nextFloat()*3-1.5f; u.y=g.world.height(u.x,u.z); g.addUnit(u); } else if(!h.inWorld&&u.inWorld) g.removeUnit(u);
            if(u.hp<u.maxhp&&u.inWorld){ float reg=0f; if(u.target==null&&h.sk[Trees.B_VIGOR]>0) reg+=0.004f*h.sk[Trees.B_VIGOR]; for(Map.Entry<String,Game.Own> e:g.owned.entrySet()){ if(e.getValue().vet<=0) continue; World.Poi p=g.findPoi(e.getKey()); if(p!=null&&Game.dist2xz(p.x,p.z,u.x,u.z)<60f*60f){ reg+=0.015f*e.getValue().vet; break; } } if(reg>0f) u.hp=Math.min(u.maxhp,u.hp+u.maxhp*reg*s); } }
        for(Iterator<Breed> it=breeds.iterator();it.hasNext();){ Breed x=it.next(); Game.Own o=g.owned.get(x.poi); if(o==null){ it.remove(); continue; } if(x.t>0f) x.t-=s; if(x.t<=0f&&stored(x.poi).size()<capOf(o)){ finishBreed(x); it.remove(); } } }
    public void roar(Game.Unit h){ int n=0; for(Rec r:list) if(r.loc==null&&r.u!=null&&!r.u.dead&&h.name.equals(r.owner)){ r.u.bfury=12f; r.u.hp=Math.min(r.u.maxhp,r.u.hp+r.u.maxhp*0.25f); r.u.warcry=Math.max(r.u.warcry,12f); g.floatText(r.u.x,r.u.y+2.6f,r.u.z,"FRENZY",0xff9040); n++; } g.fx(3,h.x,h.y,h.z,0,0,10f,0.6f,0xffa040); g.snd(Sfx.HORN,h.x,h.z); if(n==0) g.say("You have no beasts to rouse."); }
    // ---------- save ----------
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ JSONArray a=new JSONArray(); for(Rec r:list){ if(r.dead) continue; JSONObject j=new JSONObject(); j.put("i",r.id); j.put("c",r.cls); j.put("l",r.level); j.put("x",r.xp); j.put("t",r.train); j.put("n",r.name); j.put("o",r.owner==null?"":r.owner); j.put("p",r.loc==null?"":r.loc); j.put("h",(double)(r.u!=null?r.u.hp/Math.max(1f,r.u.maxhp):r.hpFrac)); j.put("q",(double)r.bq); j.put("cd",(double)r.cd); j.put("f",r.female); a.put(j); } o.put("list",a);
        JSONArray b=new JSONArray(); for(Breed x:breeds){ JSONArray q=new JSONArray(); q.put(x.poi); q.put(x.a); q.put(x.b); q.put((double)x.t); q.put((double)x.total); b.put(q); } o.put("breeds",b); o.put("next",nextId); o.put("tamed",tamed); o.put("lost",lost); o.put("bred",bred); }catch(Exception e){} return o; }
    public void load(JSONObject o){ list.clear(); breeds.clear(); nextId=1; tamed=lost=bred=0; if(o==null) return; try{ JSONArray a=o.optJSONArray("list"); if(a!=null) for(int i=0;i<a.length();i++){ JSONObject j=a.getJSONObject(i); Rec r=new Rec(); r.id=j.optInt("i"); r.cls=j.optInt("c"); if(!tameable(r.cls)) continue; r.level=Math.max(1,j.optInt("l",1)); r.xp=j.optInt("x"); r.train=j.optInt("t"); r.name=j.optString("n","Beast"); r.owner=j.optString("o",""); r.loc=j.optString("p",""); if(r.loc.length()==0) r.loc=null; r.hpFrac=(float)j.optDouble("h",1); r.bq=(float)j.optDouble("q",0); r.cd=(float)j.optDouble("cd",0); r.female=j.optBoolean("f"); list.add(r); }
        JSONArray b=o.optJSONArray("breeds"); if(b!=null) for(int i=0;i<b.length();i++){ JSONArray x=b.getJSONArray(i); Breed e=new Breed(); e.poi=x.getString(0); e.a=x.getInt(1); e.b=x.getInt(2); e.t=(float)x.getDouble(3); e.total=(float)x.getDouble(4); breeds.add(e); }
        nextId=Math.max(o.optInt("next",1),1); for(Rec r:list) nextId=Math.max(nextId,r.id+1); tamed=o.optInt("tamed"); lost=o.optInt("lost"); bred=o.optInt("bred"); }catch(Exception e){} }
    /** After teams load: bring party beasts back into their owners' squads. */
    public void rebuild(){ for(Rec r:list){ if(r.loc!=null||r.dead) continue; Game.Unit h=hero(r.owner); if(h==null&&!g.roster.isEmpty()){ h=g.roster.get(0); r.owner=h.name; } if(h!=null) spawn(r,h); } }
}
