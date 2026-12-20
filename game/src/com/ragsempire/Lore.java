package com.ragsempire;
import java.util.*;
import org.json.*;
/** v94: Runes (Magic) and Tech (Science). Heroes slot 10 Runes and 10 Techs; every recipe whose
 *  ingredients are all equipped becomes an ability, powered by the levels of those ingredients
 *  (core ingredient counts double). Runes need a Sanctum and Arcana skill to craft, Tech needs a Forge
 *  and Engineering skill. Magic spends Mana with cast times and backlash, Tech builds Heat and can misfire. */
public final class Lore {
    public static final int RUNE=0,TECH=1,SLOTS=10,MAXLV=15,SKILL_MAX=20,NATURAL_CAP=8;
    public static final String[] RUNE_NAME={"Ignis","Gelu","Fulgur","Terra","Vita","Umbra","Anima","Nihil","Sagitta","Orbis","Murus","Vinculum"};
    public static final String[] RUNE_DESC={"Fire","Frost","Storm","Earth","Life","Shadow","Spirit","Void","Dart: shapes a bolt","Sphere: spreads to an area","Ward: shields","Bind: links targets"};
    public static final int[] RUNE_COL={0xff7030,0x80d0ff,0xffe050,0xa08050,0x70e070,0x8050b0,0xe0e0ff,0x6030a0,0xd0d0d0,0xd0d0d0,0xd0d0d0,0xd0d0d0};
    public static final String[] TECH_NAME={"Saltpetre","Quicksilver","Mainspring","Ground Lens","Piston","Lodestone","Iron Casing","Fuse"};
    public static final String[] TECH_DESC={"Powder: black powder charge","Alchemy: volatile mercury","Clockwork: wound spring","Optics: ground crystal lens","Hydraulics: pressure ram","Galvanics: charged lodestone","Iron shell and housing","Slow-match fuse and trigger"};
    public static final int[] TECH_COL={0xc0a060,0xb0c0d0,0xd0a040,0x90e0e0,0x8090a0,0x7080ff,0x909090,0xe08040};
    public static final int FX_BOLT=0,FX_BLAST=1,FX_CHAIN=2,FX_HEAL=3,FX_WARD=4,FX_SUMMON=5,FX_TURRET=6,FX_SLAM=7,FX_DRAIN=8;
    public static final class R { public final int kind,fx,st; public final String name,desc; public final int[] ing; public final float base,cd,cost,rng,rad; public final boolean stag,dark;
        R(int kind,String name,int fx,int[] ing,float base,float cd,float cost,float rng,float rad,int st,boolean stag,boolean dark,String desc){ this.kind=kind;this.name=name;this.fx=fx;this.ing=ing;this.base=base;this.cd=cd;this.cost=cost;this.rng=rng;this.rad=rad;this.st=st;this.stag=stag;this.dark=dark;this.desc=desc; }
        public boolean offense(){ return fx==FX_BOLT||fx==FX_BLAST||fx==FX_CHAIN||fx==FX_DRAIN; } }
    static int[] a(int... x){ return x; }
    // rune ids: 0 Ignis 1 Gelu 2 Fulgur 3 Terra 4 Vita 5 Umbra 6 Anima 7 Nihil 8 Sagitta 9 Orbis 10 Murus 11 Vinculum
    // tech ids: 0 Saltpetre 1 Quicksilver 2 Mainspring 3 Lens 4 Piston 5 Lodestone 6 Casing 7 Fuse
    public static final R[] REC={
        new R(RUNE,"Firebolt",FX_BOLT,a(0,8),34,2f,10,24,0,Game.ST_BURN,false,false,"A burning dart."),
        new R(RUNE,"Fireball",FX_BLAST,a(0,8,9),55,5f,26,24,6f,Game.ST_BURN,false,false,"An exploding ball of fire."),
        new R(RUNE,"Frost Nova",FX_SLAM,a(1,9),26,7f,18,0,8f,Game.ST_CHILL,false,false,"A ring of killing cold around you."),
        new R(RUNE,"Chain Lightning",FX_CHAIN,a(2,11),30,4f,16,20,8f,Game.ST_SHOCK,false,false,"Lightning leaps from foe to foe."),
        new R(RUNE,"Stone Ward",FX_WARD,a(3,10),0,14f,20,0,12f,-1,false,false,"Allies nearby take far less damage for a time."),
        new R(RUNE,"Mending Light",FX_HEAL,a(4,9),0,9f,22,0,10f,-1,false,false,"Heals every ally near you."),
        new R(RUNE,"Soul Drain",FX_DRAIN,a(5,8,11),40,5f,18,18,0,-1,false,true,"Tears life from a foe and gives it to you. A dark art."),
        new R(RUNE,"Spirit Host",FX_SUMMON,a(6,11,4),0,22f,34,0,0,-1,false,false,"Calls spirit warriors to fight for you."),
        new R(RUNE,"Void Rend",FX_BLAST,a(7,8,9,5),150,16f,55,22,8f,-1,true,true,"Tears a hole in the world. Immense, and unwise."),
        new R(RUNE,"Steam Burst",FX_BLAST,a(1,0),40,8f,20,18,7f,Game.ST_CHILL,true,false,"Fire meets frost in a scalding, staggering cloud."),
        new R(RUNE,"Tempest",FX_BLAST,a(2,9,10),60,14f,40,22,9f,Game.ST_SHOCK,true,false,"A storm breaks over your foes."),
        new R(TECH,"Powder Bomb",FX_BLAST,a(0,6,7),60,4f,28,20,5.5f,-1,false,false,"A thrown iron charge of black powder."),
        new R(TECH,"Alchemist's Fire",FX_BLAST,a(1,7),24,6f,20,18,6f,Game.ST_BURN,false,false,"A flask of liquid fire that clings and burns."),
        new R(TECH,"Clockwork Turret",FX_TURRET,a(2,6,5),0,20f,40,0,0,-1,false,false,"Sets up a spring-driven crossbow turret."),
        new R(TECH,"Sniper's Lens",FX_BOLT,a(3,2),85,5f,26,34,0,-1,false,false,"A long, ground-glass-aimed shot."),
        new R(TECH,"Hydraulic Ram",FX_SLAM,a(4,6),50,6f,24,0,5f,-1,true,false,"A piston-driven blow that staggers all around you."),
        new R(TECH,"Galvanic Coil",FX_CHAIN,a(5,1),28,3f,22,18,8f,Game.ST_SHOCK,false,false,"An arc of charge jumps between foes."),
        new R(TECH,"Panacea Tonic",FX_HEAL,a(1,6),0,10f,18,0,8f,-1,false,false,"Heals nearby allies and cures their ailments."),
        new R(TECH,"Siege Mortar",FX_BLAST,a(0,4,3,6),170,15f,55,36,7.5f,-1,true,false,"A heavy shell lobbed a long way.")
    };
    public static final class Relic { public int id,kind,type,lvl; public Game.Unit holder;
        public String name(){ return (kind==RUNE?RUNE_NAME[type]+" Rune":TECH_NAME[type])+" Lv"+lvl; }
        public int color(){ return kind==RUNE?RUNE_COL[type]:TECH_COL[type]; } }
    final Game g; public final ArrayList<Relic> relics=new ArrayList<>(); int nextId=1;
    public Lore(Game g){ this.g=g; }
    public static String[] names(int kind){ return kind==RUNE?RUNE_NAME:TECH_NAME; }
    public static String[] descs(int kind){ return kind==RUNE?RUNE_DESC:TECH_DESC; }
    public static int skillOf(Game.Unit u,int kind){ return kind==RUNE?u.arc:u.eng; }

    // ---- items and slots ----
    public Relic give(int kind,int type,int lvl){ Relic r=new Relic(); r.id=nextId++; r.kind=kind; r.type=type; r.lvl=Math.max(1,Math.min(MAXLV,lvl)); relics.add(r); return r; }
    public ArrayList<Relic> stash(int kind){ ArrayList<Relic> l=new ArrayList<>(); for(Relic r:relics) if(r.holder==null&&r.kind==kind) l.add(r); return l; }
    public Relic[] slots(Game.Unit u,int kind){ return kind==RUNE?u.runes:u.techs; }
    public boolean equip(Game.Unit u,Relic r,int slot){ if(u==null||r==null||u.kind!=0||r.holder!=null||!relics.contains(r)) return false; Relic[] sl=slots(u,r.kind); if(slot<0){ for(int i=0;i<SLOTS;i++) if(sl[i]==null){ slot=i; break; } } if(slot<0||slot>=SLOTS) return false; if(sl[slot]!=null) unequip(u,r.kind,slot); sl[slot]=r; r.holder=u; return true; }
    public boolean unequip(Game.Unit u,int kind,int slot){ Relic[] sl=slots(u,kind); if(slot<0||slot>=SLOTS||sl[slot]==null) return false; sl[slot].holder=null; sl[slot]=null; return true; }
    public void unequipAll(Game.Unit u){ for(int k=0;k<2;k++) for(int i=0;i<SLOTS;i++) unequip(u,k,i); }
    Relic find(Relic[] sl,int type){ Relic best=null; for(Relic r:sl) if(r!=null&&r.type==type&&(best==null||r.lvl>best.lvl)) best=r; return best; }

    // ---- recipes ----
    /** weighted average ingredient level (core counts double), 0 if any ingredient is not equipped */
    public float power(Game.Unit u,R r){ if(u==null||u.kind!=0) return 0f; Relic[] sl=slots(u,r.kind); float sum=0,w=0; for(int k=0;k<r.ing.length;k++){ Relic f=find(sl,r.ing[k]); if(f==null) return 0f; float wt=k==0?2f:1f; sum+=f.lvl*wt; w+=wt; } return sum/w; }
    public float scale(Game.Unit u,R r){ float p=power(u,r); if(p<=0f) return 0f; return (1f+0.35f*(p-1f))*(1f+0.03f*skillOf(u,r.kind)); }
    public ArrayList<Integer> abilities(Game.Unit u){ ArrayList<Integer> l=new ArrayList<>(); if(u==null||u.kind!=0) return l; for(int i=0;i<REC.length;i++) if(power(u,REC[i])>0f) l.add(i); return l; }
    public float cooldownOf(Game.Unit u,R r){ return r.cd*Math.max(0.4f,1f-0.02f*skillOf(u,r.kind)); }

    // ---- resources ----
    public float maxMana(Game.Unit u){ return 30f+6f*u.arc+2f*u.level; }
    public float manaRegen(Game.Unit u){ return 2.5f+0.3f*u.arc; }
    public float heatDecay(Game.Unit u){ return 7f+0.4f*u.eng; }
    public float heatCost(Game.Unit u,R r){ return r.cost*Math.max(0.5f,1f-0.015f*u.eng); }

    public void tick(Game.Unit u,float dt){ if(u.kind!=0||u.dead) return; float mm=maxMana(u); if(u.mana<0f) u.mana=mm; u.mana=Math.min(mm,u.mana+manaRegen(u)*dt); if(u.heat>0f) u.heat=Math.max(0f,u.heat-heatDecay(u)*dt);
        if(u.loreGcd>0) u.loreGcd-=dt; for(int i=0;i<u.lcd.length;i++) if(u.lcd[i]>0) u.lcd[i]-=dt;
        if(u.castT>0f){ if(u.dead||u.down||u.stun>0f){ u.castT=0f; u.castTg=null; } else { u.castT-=dt; if(u.castT<=0f){ u.castT=0f; resolveRune(u,u.castId,u.castTg); u.castTg=null; } } }
        if(u!=g.active&&u.team!=null&&!u.team.crew&&u.castT<=0f&&!u.down){ u.loreAi-=dt; if(u.loreAi<=0f){ u.loreAi=0.9f+g.rng.nextFloat()*0.4f; aiCast(u); } } }

    // ---- casting ----
    Game.Unit targetFor(Game.Unit u,R r){ if(!r.offense()) return null; Game.Unit t=u.target!=null&&!u.target.dead&&u.target.kind==2&&!u.target.prey()&&dist(u,u.target)<=r.rng?u.target:null; if(t==null) t=g.nearestHostile(u,r.rng); if(t!=null&&dist(u,t)>r.rng) t=null; return t; }
    static float dist(Game.Unit a,Game.Unit b){ float dx=a.x-b.x,dz=a.z-b.z; return (float)Math.sqrt(dx*dx+dz*dz); }
    public String castBlock(Game.Unit u,int id){ if(id<0||id>=REC.length) return "Unknown"; R r=REC[id]; if(u==null||u.dead||u.down) return "Down"; if(u.stun>0) return "Stunned"; if(u.castT>0) return "Casting"; if(power(u,r)<=0f) return "Not equipped"; if(u.lcd[id]>0) return "Recharging"; if(u.loreGcd>0) return "Wait";
        if(r.kind==RUNE&&u.mana<r.cost*0.5f) return "Not enough mana"; if(r.offense()&&targetFor(u,r)==null) return "No target in range"; return null; }
    public boolean cast(Game.Unit u,int id){ String why=castBlock(u,id); if(why!=null){ if(u==g.active&&!why.equals("Wait")&&!why.equals("Casting")) g.say(REC[id>=0&&id<REC.length?id:0].name+": "+why+"."); return false; }
        R r=REC[id]; Game.Unit tg=targetFor(u,r); u.loreGcd=0.45f;
        if(r.kind==RUNE){ u.castT=0.35f+r.cost/70f; u.castId=id; u.castTg=tg; if(tg!=null){ float dx=tg.x-u.x,dz=tg.z-u.z; u.face=(float)Math.atan2(dx,dz); } g.fx(1,u.x,u.y+1f,u.z,0,0,1.2f,u.castT,RUNE_COL[r.ing[0]]); return true; }
        float add=heatCost(u,r); if(u.heat+add>100f){ u.heat=70f; u.stun=Math.max(u.stun,1.5f); g.hurt(null,u,u.maxhp*0.05f,0xff8030,false); g.floatText(u.x,u.y+3f,u.z,"MISFIRE",0xff8030); g.snd(Sfx.HIT,u.x,u.z); u.lcd[id]=cooldownOf(u,r)*0.5f; return true; }
        u.heat+=add; u.lcd[id]=cooldownOf(u,r); effect(u,r,tg); practice(u,r.kind); return true; }
    void resolveRune(Game.Unit u,int id,Game.Unit tg){ R r=REC[id]; if(power(u,r)<=0f) return; if(r.offense()&&(tg==null||tg.dead||dist(u,tg)>r.rng+3f)){ tg=targetFor(u,r); if(tg==null){ g.floatText(u.x,u.y+3f,u.z,"fizzle",0xa0a0c0); return; } }
        float cost=r.cost; if(u.mana<cost){ float def=cost-u.mana; u.mana=0f; g.hurt(null,u,def*1.2f*(1f+0.05f*u.level),0xa060ff,false); if(def>cost*0.3f){ u.stun=Math.max(u.stun,1f); g.floatText(u.x,u.y+3f,u.z,"BACKLASH",0xc080ff); } } else u.mana-=cost;
        u.lcd[id]=cooldownOf(u,r); effect(u,r,tg); practice(u,r.kind); }
    void practice(Game.Unit u,int kind){ int sk=skillOf(u,kind); if(sk>=NATURAL_CAP) return; if(kind==RUNE){ u.arcXp++; if(u.arcXp>=8*(u.arc+1)){ u.arcXp=0; u.arc++; if(u==g.active||u.team==g.active.team) g.say(u.name+"'s Arcana grows to "+u.arc+"."); } } else { u.engXp++; if(u.engXp>=8*(u.eng+1)){ u.engXp=0; u.eng++; if(u==g.active||u.team==g.active.team) g.say(u.name+"'s Engineering grows to "+u.eng+"."); } } }

    void effect(Game.Unit u,R r,Game.Unit tg){ float s=scale(u,r); float dmg=r.base*s*(1f+0.04f*u.level); int col=r.kind==RUNE?RUNE_COL[r.ing[0]]:TECH_COL[r.ing[0]]; if(r.dark) g.deed(-0.5f,"used "+r.name);
        switch(r.fx){
            case FX_BOLT: { g.hurt(u,tg,dmg,col,true); status(u,tg,r,s); g.fx(2,tg.x,tg.y+1f,tg.z,0,0,2f,0.4f,col); break; }
            case FX_DRAIN: { float hp0=tg.hp; g.hurt(u,tg,dmg,col,true); float got=Math.max(0f,hp0-Math.max(0f,tg.hp)); u.hp=Math.min(u.maxhp,u.hp+got*0.5f); g.fx(2,u.x,u.y+1f,u.z,0,0,2f,0.5f,col); break; }
            case FX_BLAST: { blast(u,r,tg.x,tg.z,dmg,s,col); break; }
            case FX_SLAM: { blast(u,r,u.x,u.z,dmg,s,col); break; }
            case FX_CHAIN: { int n=3+(int)(s/2f); if(n>8) n=8; HashSet<Game.Unit> hit=new HashSet<>(); Game.Unit cur=tg; float d=dmg; for(int i=0;i<n&&cur!=null;i++){ hit.add(cur); g.hurt(u,cur,d,col,false); status(u,cur,r,s); g.fx(2,cur.x,cur.y+1f,cur.z,0,0,1.6f,0.3f,col); d*=0.9f; Game.Unit nx=null; float bd=r.rad*r.rad; for(Game.Unit o:g.units){ if(o.dead||o.down||o.kind!=2||o.prey()||hit.contains(o)) continue; float dx=o.x-cur.x,dz=o.z-cur.z; float dd=dx*dx+dz*dz; if(dd<bd){ bd=dd; nx=o; } } cur=nx; } break; }
            case FX_HEAL: { float frac=Math.min(0.9f,0.12f*s); for(Game.Unit o:g.units){ if(o.kind==2||o.dead||dist(u,o)>r.rad) continue; if(o.down){ continue; } float add=o.maxhp*frac; o.hp=Math.min(o.maxhp,o.hp+add); if(r.kind==TECH) g.cleanse(o); g.floatText(o.x,o.y+2.4f,o.z,"+"+(int)add,0x80ff80); } g.fx(2,u.x,u.y,u.z,0,0,r.rad,0.8f,col); break; }
            case FX_WARD: { float dur=5f+0.6f*s; for(Game.Unit o:g.units){ if(o.kind==2||o.dead||dist(u,o)>r.rad) continue; o.guard=Math.max(o.guard,dur); } g.fx(2,u.x,u.y,u.z,0,0,r.rad,0.9f,col); g.floatText(u.x,u.y+2.8f,u.z,"WARD",col); break; }
            case FX_SUMMON: { int n=Math.min(5,1+(int)(s/3f)); for(int i=0;i<n;i++){ int before=g.units.size(); g.spawnRisen(u,u.x+(i-n/2f)*1.5f,u.z+2f,20f+2f*s); if(g.units.size()>before){ Game.Unit sp=g.units.get(g.units.size()-1); sp.name="Spirit Warrior"; sp.level=u.level+(int)(s); sp.maxhp*=0.7f+0.3f*s; sp.hp=sp.maxhp; } } break; }
            case FX_TURRET: { Game.Unit t=g.makeFoe(Defs.BARCHER,Math.max(1,u.level+(int)(1.5f*s)),u.x+1.5f,u.z+1.5f); t.kind=3; t.owner=u; t.name="Clockwork Turret"; t.boss=false; t.target=null; t.life=25f+2f*s; t.team=null; t.home=null; t.speed=0.2f; t.maxhp*=1.5f+0.2f*s; t.hp=t.maxhp; g.units.add(t); g.fx(2,t.x,t.y+0.5f,t.z,0,0,2f,0.6f,col); break; }
        }
        g.snd(Sfx.BUFF,u.x,u.z); }
    void status(Game.Unit u,Game.Unit t,R r,float s){ if(r.st>=0&&t!=null&&!t.dead) g.applyStatus(u,t,r.st,Math.max(1f,r.base*s*0.5f)); }
    void blast(Game.Unit u,R r,float cx,float cz,float dmg,float s,int col){ for(Game.Unit o:new ArrayList<>(g.units)){ if(o.dead||o.down||o.kind!=2||o.prey()) continue; float dx=o.x-cx,dz=o.z-cz,d=(float)Math.sqrt(dx*dx+dz*dz); if(d>r.rad+o.radius()) continue; g.hurt(u,o,dmg*(1f-0.3f*d/Math.max(1f,r.rad)),col,false); if(o.dead) continue; status(u,o,r,s); if(r.stag){ if(o.boss) g.poiseHit(o,g.poiseMax(o)*0.4f); else { o.staggerImm=0f; g.stagger(o); } } }
        g.fx(3,cx,g.world.height(cx,cz)+0.5f,cz,0,0,r.rad,0.5f,col); }
    void aiCast(Game.Unit u){ ArrayList<Integer> ab=abilities(u); if(ab.isEmpty()) return; int best=-1; float bv=-1f;
        boolean foes=g.nearestHostile(u,16f)!=null; if(!foes) { for(int id:ab){ R r=REC[id]; if(r.fx!=FX_HEAL) continue; if(castBlock(u,id)!=null) continue; if(needHeal(u,r)){ cast(u,id); return; } } return; }
        for(int id:ab){ R r=REC[id]; if(castBlock(u,id)!=null) continue; if(r.kind==TECH&&u.heat+heatCost(u,r)>85f) continue; if(r.kind==RUNE&&u.mana<r.cost) continue; float v=r.fx==FX_HEAL?(needHeal(u,r)?100f:-1f):r.fx==FX_WARD?(u.guard<=0?40f:-1f):(r.fx==FX_SUMMON||r.fx==FX_TURRET)?30f:r.base*scale(u,r); if(v>bv){ bv=v; best=id; } }
        if(best>=0&&bv>0f) cast(u,best); }
    boolean needHeal(Game.Unit u,R r){ for(Game.Unit o:g.units){ if(o.kind==2||o.dead||o.down||dist(u,o)>r.rad) continue; if(o.hp<o.maxhp*0.55f) return true; } return false; }

    // ---- facilities ----
    public int facLevel(int kind){ int m=0; for(Game.Own o:g.owned.values()) m=Math.max(m,kind==RUNE?o.sanctum:o.forge); return m; }
    /** the owned settlement the active hero stands in that has this facility, or null */
    public World.Poi near(int kind){ if(g.active==null) return null; World.Poi best=null; for(Map.Entry<String,Game.Own> e:g.owned.entrySet()){ int lv=kind==RUNE?e.getValue().sanctum:e.getValue().forge; if(lv<1) continue; World.Poi p=g.findPoi(e.getKey()); if(p!=null&&p.dist(g.active.x,g.active.z)<60f&&(best==null||lv>0)) best=p; } return best; }
    public int nearLevel(int kind){ World.Poi p=near(kind); if(p==null) return 0; Game.Own o=g.owned.get(p.id); return kind==RUNE?o.sanctum:o.forge; }
    public int facCost(World.Poi p,int kind){ Game.Own o=g.owned.get(p.id); int lv=kind==RUNE?o.sanctum:o.forge; return (int)(400*Math.pow(2.0,lv)*(1f+0.2f*p.level)); }
    public int[] facMats(int kind,int lv){ double m=Math.pow(1.6,lv); return kind==RUNE?new int[]{0,(int)(40*m),(int)(60*m),0}:new int[]{0,(int)(40*m),(int)(20*m),(int)(50*m)}; }
    public String facBlock(World.Poi p,int kind){ Game.Own o=g.owned.get(p.id); if(o==null) return "Not yours"; int lv=kind==RUNE?o.sanctum:o.forge; if(lv>=5) return "Fully built"; if(g.gold<facCost(p,kind)) return "Not enough gold"; if(!g.canPay(facMats(kind,lv))) return "Not enough materials"; return null; }
    public boolean buildFac(World.Poi p,int kind){ if(p==null||facBlock(p,kind)!=null) return false; Game.Own o=g.owned.get(p.id); int lv=kind==RUNE?o.sanctum:o.forge; g.gold-=facCost(p,kind); g.pay(facMats(kind,lv)); if(kind==RUNE) o.sanctum++; else o.forge++; g.say(p.name+" now has a "+(kind==RUNE?"Sanctum":"Forge")+" of level "+(lv+1)+"."); return true; }

    // ---- crafting and study ----
    public int craftCap(int kind){ return Math.min(MAXLV,3*nearLevel(kind)); }
    public int craftGold(int lvl){ return (int)(35*Math.pow(lvl,1.5)); }
    public int[] craftMats(int kind,int lvl){ return kind==RUNE?new int[]{0,0,2*lvl,lvl}:new int[]{0,2*lvl,0,2*lvl}; }
    public String craftBlock(Game.Unit u,int kind,int type,int lvl){ if(u==null) return "No crafter"; if(lvl<1||lvl>MAXLV) return "Bad level"; if(type<0||type>=names(kind).length) return "Unknown"; if(near(kind)==null) return "You must stand in a settlement with a "+(kind==RUNE?"Sanctum":"Forge"); if(lvl>craftCap(kind)) return "The "+(kind==RUNE?"Sanctum":"Forge")+" only allows level "+craftCap(kind); if(skillOf(u,kind)<lvl) return (kind==RUNE?"Arcana ":"Engineering ")+lvl+" needed"; if(g.gold<craftGold(lvl)) return "Not enough gold"; if(!g.canPay(craftMats(kind,lvl))) return "Not enough materials"; return null; }
    public Relic craft(Game.Unit u,int kind,int type,int lvl){ if(craftBlock(u,kind,type,lvl)!=null) return null; g.gold-=craftGold(lvl); g.pay(craftMats(kind,lvl)); Relic r=give(kind,type,lvl); g.say(u.name+" crafts "+r.name()+"."); skillXp(u,kind,lvl); return r; }
    public String upgradeBlock(Game.Unit u,Relic r){ if(r==null||!relics.contains(r)) return "Unknown"; return craftBlock(u,r.kind,r.type,r.lvl+1); }
    public boolean upgrade(Game.Unit u,Relic r){ if(upgradeBlock(u,r)!=null) return false; int nl=r.lvl+1; g.gold-=craftGold(nl); g.pay(craftMats(r.kind,nl)); r.lvl=nl; g.say(r.name()+" is reforged."); skillXp(u,r.kind,nl); return true; }
    void skillXp(Game.Unit u,int kind,int amt){ if(kind==RUNE) u.arcXp+=amt; else u.engXp+=amt; }
    public int studyCost(Game.Unit u,int kind){ return (int)(120*Math.pow(skillOf(u,kind)+1,1.7)); }
    public String studyBlock(Game.Unit u,int kind){ int sk=skillOf(u,kind); if(u==null||u.kind!=0) return "Heroes only"; if(sk>=SKILL_MAX) return "Mastered"; int need=(sk+4)/4; if(nearLevel(kind)<need) return "Needs a level "+need+" "+(kind==RUNE?"Sanctum":"Forge")+" here"; if(g.gold<studyCost(u,kind)) return "Not enough gold"; return null; }
    public boolean study(Game.Unit u,int kind){ if(studyBlock(u,kind)!=null) return false; g.gold-=studyCost(u,kind); if(kind==RUNE){ u.arc++; u.arcXp=0; } else { u.eng++; u.engXp=0; } g.say(u.name+" studies and reaches "+(kind==RUNE?"Arcana ":"Engineering ")+skillOf(u,kind)+"."); return true; }
    public void starter(Game.Unit u){ equip(u,give(RUNE,0,1),-1); equip(u,give(RUNE,8,1),-1); equip(u,give(TECH,1,1),-1); equip(u,give(TECH,7,1),-1); }

    // ---- save / load ----
    public JSONArray save() throws JSONException { JSONArray a=new JSONArray(); for(Relic r:relics){ JSONArray j=new JSONArray(); j.put(r.id); j.put(r.kind); j.put(r.type); j.put(r.lvl); a.put(j); } return a; }
    public void load(JSONArray a){ relics.clear(); nextId=1; if(a==null) return; for(int i=0;i<a.length();i++){ try{ JSONArray j=a.getJSONArray(i); Relic r=new Relic(); r.id=j.getInt(0); r.kind=j.getInt(1); r.type=j.getInt(2); r.lvl=j.getInt(3); if(r.kind<0||r.kind>1||r.type<0||r.type>=names(r.kind).length) continue; relics.add(r); nextId=Math.max(nextId,r.id+1); }catch(JSONException e){} } }
    public void saveHero(Game.Unit h,JSONObject j) throws JSONException { for(int k=0;k<2;k++){ JSONArray a=new JSONArray(); Relic[] sl=slots(h,k); for(int i=0;i<SLOTS;i++) a.put(sl[i]==null?-1:sl[i].id); j.put(k==RUNE?"rn":"tc",a); } j.put("arc",h.arc); j.put("eng",h.eng); j.put("ax",h.arcXp); j.put("ex",h.engXp); }
    public void loadHero(Game.Unit h,JSONObject j){ h.arc=j.optInt("arc",h.arc); h.eng=j.optInt("eng",h.eng); h.arcXp=j.optInt("ax",0); h.engXp=j.optInt("ex",0);
        for(int k=0;k<2;k++){ JSONArray a=j.optJSONArray(k==RUNE?"rn":"tc"); if(a==null) continue; for(int i=0;i<SLOTS&&i<a.length();i++){ int id=a.optInt(i,-1); if(id<0) continue; for(Relic r:relics) if(r.id==id&&r.holder==null&&r.kind==k){ slots(h,k)[i]=r; r.holder=h; break; } } } }
}
