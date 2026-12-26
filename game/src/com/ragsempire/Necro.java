package com.ragsempire;
import java.util.*;
import org.json.*;

/** Necromancy: Resurrection (undead troops, Dead Tide, Dark Altar) and Skinwalker (steal shapes, shapeshift). */
public final class Necro {
    public static final class Shape { public int cls,level; public boolean boss,ally; public String name; }
    final Game g; public final HashMap<String,ArrayList<Shape>> shapes=new HashMap<>(); public final HashMap<String,Integer> sel=new HashMap<>();
    float syncT,hunterT=60f,callerT=6f; public int hunted; public int raised,converted,ripped,citizensTaken;
    public Necro(Game g){ this.g=g; }
    // ---------- shared lookups ----------
    int rank(int perk){ int m=0; for(Game.Unit h:g.roster) m=Math.max(m,h.sk[perk]); return m; }
    public int points(Game.Unit h,int tree){ return g.treeSpent(h,tree); }
    /** corpses linger (18 s instead of 3.6 s) while a necromancer or skinwalker needs them, or an enemy Grave-Caller is about */
    public boolean keepsCorpses(){ for(Game.Unit h:g.roster) if(h.sk[Trees.R_THRALL]>0||h.sk[Trees.K_RIP]>0) return true; for(Game.Unit u:g.units) if(!u.dead&&u.kind==2&&"Grave-Caller".equals(u.name)) return true; return false; }
    public boolean hasRes(){ for(Game.Unit h:g.roster) if(h.sk[Trees.R_THRALL]>0||points(h,Trees.TREE_RES)>0) return true; return false; }
    public boolean hasSkin(){ for(Game.Unit h:g.roster) if(points(h,Trees.TREE_SKIN)>0) return true; return false; }
    public boolean altarUnlocked(){ return rank(Trees.R_ALTAR)>0; }
    // ---------- undead ----------
    public int undeadTotal(){ int n=0; for(Game.Team t:g.teams) for(Game.Unit m:t.members) if(m.undead) n++; return n; }
    public int cap(){ int c=0; for(Game.Unit h:g.roster) if(h.sk[Trees.R_THRALL]>0) c+=4+3*h.sk[Trees.R_BOND]+2*h.sk[Trees.R_TIDE]; return c; }
    public float tideChance(){ int r=rank(Trees.R_TIDE); return r<=0?0f:r==1?0.20f:r==2?0.35f:0.50f; }
    public float bondMul(){ return 1f+0.08f*rank(Trees.R_BOND); }
    /** townsfolk fear a necromancer: up to +20% prices while the dead walk in your armies */
    public float dread(){ int n=undeadTotal(); return Math.min(0.20f,0.02f*n); }
    public static boolean raisable(int cls){ return cls>=0&&cls<Defs.LEG0&&cls!=Defs.GUARD_UNIT; }
    /** Raise a risen troop into a team. foeCls<0 means a plain soldier class (1..3). */
    public Game.Unit raiseAt(Game.Team t,int foeCls,int soldierCls,int level,float x,float z,String nm){
        Game.Unit u=g.makeSoldier(foeCls>=0?1:soldierCls,Math.max(1,level),x,z); u.undead=true; u.fcls=foeCls; u.name="Risen "+(nm!=null?nm:foeCls>=0?Defs.FOE[foeCls].name:u.hc().name);
        u.maxhp=g.computeMaxHp(u); u.hp=u.maxhp; if(foeCls>=0) u.speed=Defs.FOE[foeCls].speed; u.y=g.world.height(x,z); g.addToTeam(t,u); boolean inW=false; for(Game.Unit m:t.members) if(m!=u&&m.inWorld){ inW=true; break; } if(inW) g.addUnit(u);
        raised++; g.fx(2,x,u.y+1f,z,0,0,2.5f,0.8f,0x60d080); g.floatText(x,u.y+2.6f,z,"RISEN",0x70e090); g.snd(Sfx.BUFF,x,z); return u; }
    public Game.Team teamNear(float x,float z){ Game.Team best=null; float bd=1e18f; for(Game.Team t:g.teams){ boolean has=false; for(Game.Unit m:t.members) if(m.kind==0){ has=true; break; } if(!has) continue; float d=Game.dist2xz(t.x,t.z,x,z); if(d<bd){ bd=d; best=t; } } return best; }
    Game.Corpse nearestCorpse(float x,float z,float r,boolean excludeUndead){ Game.Corpse b=null; float bd=r*r; for(Game.Corpse c:g.corpses){ Game.Unit u=c.u; if(u==null||u.kind==0||u.kind==3) continue; if(excludeUndead&&u.undead&&false) continue; float d=Game.dist2xz(u.x,u.z,x,z); if(d<bd){ bd=d; b=c; } } return b; }
    boolean raiseCorpse(Game.Unit h,Game.Corpse c){ Game.Unit u=c.u; int foe=-1,sc=1; String nm=null; int lv=u.level;
        if(u.kind==2){ if(!raisable(u.cls)) return false; foe=u.cls; if(u.nem>0&&g.nemesis.of(u)!=null) nm=g.nemesis.of(u).name; }
        else if(u.beast) foe=u.bc; else if(u.fcls>=0) foe=u.fcls; else sc=Math.max(1,Math.min(3,u.cls));
        if(h.team==null) return false; raiseAt(h.team,foe,sc,lv,u.x,u.z,nm); g.corpses.remove(c); if(u.kind!=2&&!u.beast) g.deed(-1f,"Raised a fallen comrade as undead"); return true; }
    public boolean raiseThrall(Game.Unit h){ if(undeadTotal()>=cap()){ g.say("Your dead are many enough ("+undeadTotal()+"/"+cap()+")."); return false; } Game.Corpse c=nearestCorpse(h.x,h.z,14f,false); if(c==null){ g.say("There is no corpse within reach."); return false; } if(!raiseCorpse(h,c)){ g.say("That body cannot be raised."); return false; } return true; }
    public boolean massRaise(Game.Unit h){ int n=0; for(int i=0;i<8&&undeadTotal()<cap();i++){ Game.Corpse c=nearestCorpse(h.x,h.z,18f,false); if(c==null) break; if(raiseCorpse(h,c)) n++; else { g.corpses.remove(c); } } if(n==0){ g.say(undeadTotal()>=cap()?"Your dead are many enough ("+undeadTotal()+"/"+cap()+").":"There are no corpses to raise."); return false; } g.say("The dead answer: "+n+" rise."); g.fx(3,h.x,h.y,h.z,0,0,16f,0.8f,0x50c070); return true; }
    public boolean corpseBurst(Game.Unit h){ Game.Corpse c=nearestCorpse(h.x,h.z,12f,false); if(c==null){ g.say("There is no corpse to detonate."); return false; } Game.Unit u=c.u; g.corpses.remove(c); float dmg=g.atkDamage(h)*2.5f*(1f+0.1f*rank(Trees.R_BOND)); g.fx(3,u.x,u.y,u.z,0,0,8f,0.7f,0x80ff50); g.snd(Sfx.THUNDER,u.x,u.z); int n=0; for(Game.Unit f:new ArrayList<>(g.units)){ if(f.kind!=2||f.dead||Game.dist2xz(f.x,f.z,u.x,u.z)>7f*7f) continue; g.hurt(h,f,dmg,0x80ff50,false); n++; } g.say("The corpse bursts, hitting "+n+" foes."); return true; }
    // ---- combat hooks ----
    public void onKill(Game.Unit killer,Game.Unit t){ if(killer==null||!killer.undead||t==null||t.kind!=2||killer.team==null||!raisable(t.cls)||t.prey()) return; float ch=tideChance(); if(ch<=0f||undeadTotal()>=cap()||g.rng.nextFloat()>=ch) return;
        String nm=t.nem>0&&g.nemesis.of(t)!=null?g.nemesis.of(t).name:null; raiseAt(killer.team,t.cls,1,t.level,t.x,t.z,nm); t.hp=Math.max(t.hp,1f); }
    /** enemy Grave-Callers raise slain foes as hostile skeletons; killing the caller breaks the spell */
    public int graveCallers(){ if(g.active==null) return 0; int made=0; for(Game.Unit c:new ArrayList<>(g.units)){ if(c.dead||c.kind!=2||!"Grave-Caller".equals(c.name)||Game.dist2xz(c.x,c.z,g.active.x,g.active.z)>45f*45f) continue;
            int minions=0; for(Game.Unit m:g.units) if(!m.dead&&m.kind==2&&m.name!=null&&m.name.startsWith("Risen ")&&Game.dist2xz(m.x,m.z,c.x,c.z)<30f*30f) minions++; if(minions>=5) continue;
            Game.Corpse best=null; float bd=14f*14f; for(Game.Corpse k:g.corpses){ if(k.u==null||k.u.kind!=2||k.u==c||!raisable(k.u.cls)) continue; float d=Game.dist2xz(k.u.x,k.u.z,c.x,c.z); if(d<bd){ bd=d; best=k; } }
            if(best==null) continue; Game.Unit s=g.makeFoe(Defs.SKELETON,Math.max(1,best.u.level),best.u.x,best.u.z); s.name="Risen "+best.u.name; s.target=g.active; g.addUnit(s); g.corpses.remove(best); made++; g.fx(2,s.x,s.y+1f,s.z,0,0,3f,0.7f,0x80ff80); g.floatText(s.x,s.y+2.4f,s.z,"RISES",0x80ff80); }
        if(made>0) g.say("A Grave-Caller raises the fallen against you!"); return made; }
    /** bounty for the zealots sent against you */
    public void onFoeKilled(Game.Unit killer,Game.Unit t){ if(t==null||t.kind!=2||t.name==null) return; if("Grave-Caller".equals(t.name)){ int n=0; for(Game.Unit m:new ArrayList<>(g.units)){ if(!m.dead&&m.kind==2&&m.name!=null&&m.name.startsWith("Risen ")&&Game.dist2xz(m.x,m.z,t.x,t.z)<30f*30f){ g.hurt(killer,m,m.hp+9999f,0x80ff80,false); n++; } } if(n>0) g.say("The Grave-Caller falls and "+n+" of his dead crumble to dust."); return; } boolean inq="Inquisitor".equals(t.name); if(!inq&&!"Witch Hunter".equals(t.name)) return; if(killer==null||killer.kind==2) return; int gold=(inq?120:25)*Math.max(1,t.level); g.gold+=gold; g.floatText(t.x,t.y+2.5f,t.z,"+"+gold+"g",0xffd24a); if(inq) g.say("The Inquisitor falls. His purse holds "+gold+" gold."); }
    public void onSoldierDown(Game.Unit t){ if(t==null||t.kind!=1||t.undead||t.beast||t.team==null) return; int r=rank(Trees.R_RITES); if(r<=0||undeadTotal()>=cap()||g.rng.nextFloat()>=0.15f*r) return; boolean lead=false; for(Game.Unit m:t.team.members) if(m.kind==0&&m.sk[Trees.R_THRALL]>0) lead=true; if(!lead) return;
        Game.Unit u=raiseAt(t.team,-1,Math.max(1,Math.min(3,t.cls)),t.level,t.x,t.z,t.name); u.hp=u.maxhp*0.6f; g.say(t.name+" rises again, bound to your will."); }
    /** Atlas battle: undead in the winning force convert fallen enemies. */
    public void atlasConvert(Game.Team t,List<Game.Unit> foes){ float ch=tideChance(); if(ch<=0f) return; int und=0; for(Game.Unit m:t.members) if(m.undead&&!m.dead&&m.hp>0) und++; if(und==0) return; int n=0;
        for(Game.Unit f:foes){ if(f.hp>0||!raisable(f.cls)||f.prey()||undeadTotal()>=cap()) continue; if(g.rng.nextFloat()<ch){ Game.Unit u=raiseAt(t,f.kind==2?f.cls:-1,Math.max(1,Math.min(3,f.cls)),f.level,t.x,t.z,null); n++; } }
        if(n>0) g.say("Your dead rise again after the battle: "+n+" new undead join "+t.name+"."); }
    // ---------- Dark Altar ----------
    public int altarGold(){ return 1500; }
    public int[] altarMat(){ return new int[]{0,30,20,10}; }
    public String altarBlock(World.Poi p){ Game.Own o=p==null?null:g.owned.get(p.id); if(o==null) return "Not yours"; if(o.altar>0) return "Already built"; if(!altarUnlocked()) return "Needs the Dark Altar perk (Resurrection capstone)"; if(g.gold<altarGold()) return "Need "+altarGold()+" gold"; if(!g.canPay(altarMat())) return "Need "+Game.costText(altarMat()); return null; }
    public boolean buildAltar(World.Poi p){ if(altarBlock(p)!=null) return false; g.gold-=altarGold(); g.pay(altarMat()); g.owned.get(p.id).altar=1; g.say("A Dark Altar rises in "+p.name+"."); g.snd(Sfx.THUNDER,p.x,p.z); return true; }
    public String garrisonBlock(World.Poi p){ Game.Own o=g.owned.get(p.id); if(o==null||o.altar<=0) return "Needs a Dark Altar"; if(o.stock()<=0) return "No garrison to convert"; return null; }
    public int citizenCount(World.Poi p){ Game.Own o=g.owned.get(p.id); int res=0; for(Folk.Npc n:g.folk.town.residentsAt(p)) if(n.res) res++; return Math.min(40,res+3*(o==null?0:o.homes)+2*p.level); }
    public String citizenBlock(World.Poi p){ Game.Own o=g.owned.get(p.id); if(o==null||o.altar<=0) return "Needs a Dark Altar"; if(citizenCount(p)<=0) return "No one left to take"; return null; }
    Game.Team legion(World.Poi p){ Game.Team a=g.newTeam("Legion "+(g.armySeq++)); a.x=p.x+4; a.z=p.z+4; return a; }
    void finishLegion(Game.Team a,World.Poi p){ a.real=Game.dist2xz(a.x,a.z,g.active.x,g.active.z)<120*120; if(a.real) g.materialize(a); }
    public static final int RITE_N=5,RITE_COST=60;
    public String riteBlock(World.Poi p){ Game.Own o=g.owned.get(p.id); if(o==null||o.altar<=0) return "Needs a Dark Altar"; int room=cap()-undeadTotal(); if(room<=0) return "Your dead are many enough ("+undeadTotal()+"/"+cap()+")"; if(g.gold<RITE_COST*Math.min(RITE_N,room)) return "Need "+RITE_COST*Math.min(RITE_N,room)+" gold"; return null; }
    /** pay gold at the altar to call up fresh undead from the earth, up to the cap */
    public boolean riteOfBones(World.Poi p){ if(riteBlock(p)!=null) return false; Game.Own o=g.owned.get(p.id); int n=Math.min(RITE_N,cap()-undeadTotal()); g.gold-=RITE_COST*n; int lv=Math.max(1,p.level+o.barracks*2); Game.Team a=legion(p); for(int i=0;i<n;i++){ int c=i%4==0?3:i%2==0?2:1; Game.Unit u=g.makeSoldier(c,lv,a.x,a.z); u.undead=true; u.name="Risen "+u.hc().name; u.maxhp=g.computeMaxHp(u); u.hp=u.maxhp; g.addToTeam(a,u); } raised+=n; finishLegion(a,p); g.say("Bones claw out of the earth at "+p.name+": "+n+" undead join "+a.name+"."); g.fx(3,p.x,p.y,p.z,0,0,12f,1.0f,0x50c070); return true; }
    public boolean convertGarrison(World.Poi p){ if(garrisonBlock(p)!=null) return false; Game.Own o=g.owned.get(p.id); int lv=Math.max(1,p.level+o.barracks*2); Game.Team a=legion(p); int n=0; for(int c=1;c<=3;c++){ for(int i=0;i<o.troops[c];i++){ Game.Unit u=g.makeSoldier(c,lv,a.x,a.z); u.undead=true; u.name="Risen "+u.hc().name; u.maxhp=g.computeMaxHp(u); u.hp=u.maxhp; g.addToTeam(a,u); n++; } o.troops[c]=0; } converted+=n; finishLegion(a,p); g.say("The garrison of "+p.name+" is raised as undead: "+n+" troops form "+a.name+"."); g.fx(3,p.x,p.y,p.z,0,0,14f,1.2f,0x50c070); return true; }
    public boolean convertCitizens(World.Poi p){ if(citizenBlock(p)!=null) return false; Game.Own o=g.owned.get(p.id); int n=citizenCount(p); ArrayList<Folk.Npc> l=g.folk.town.residentsAt(p); for(int i=l.size()-1;i>=0;i--) if(l.get(i).res) l.remove(i);
        Game.Team a=legion(p); int lv=Math.max(1,p.level+2); for(int i=0;i<n;i++){ int c=i%5==0?3:i%3==0?2:1; Game.Unit u=g.makeSoldier(c,lv,a.x,a.z); u.undead=true; u.name="Risen citizen"; u.maxhp=g.computeMaxHp(u); u.hp=u.maxhp; g.addToTeam(a,u); }
        o.loy=3f; o.depop=900f; converted+=n; citizensTaken+=n; g.deed(-20f,"Raised the living of "+p.name+" as undead"); g.justice.crime(g.world.realmAt(p.x,p.z),30f,"Murdered the people of "+p.name); g.creed.onDishonour("Turned the townsfolk into undead"); finishLegion(a,p); g.say("The people of "+p.name+" rise as undead: "+n+" troops form "+a.name+". The town is empty and afraid."); g.fx(3,p.x,p.y,p.z,0,0,16f,1.4f,0x40a060); return true; }
    // ---------- Skinwalker ----------
    public ArrayList<Shape> shapesOf(Game.Unit h){ ArrayList<Shape> l=shapes.get(h.name); if(l==null){ l=new ArrayList<>(); shapes.put(h.name,l); } return l; }
    public int maxShapes(Game.Unit h){ return 3+3*h.sk[Trees.K_WARD]; }
    public float threshold(Game.Unit h){ return Math.min(0.6f,0.25f+0.10f*h.sk[Trees.K_EDGE]); }
    public Shape selected(Game.Unit h){ ArrayList<Shape> l=shapesOf(h); if(l.isEmpty()) return null; Integer i=sel.get(h.name); return l.get(Math.max(0,Math.min(l.size()-1,i==null?0:i))); }
    public void select(Game.Unit h,int i){ sel.put(h.name,i); }
    public boolean learnable(Game.Unit h,Game.Unit f){ if(f==null||f.kind!=2||!raisable(f.cls)) return false; if((f.boss||Defs.isLegend(f.cls))&&h.sk[Trees.K_MIMIC]<=0) return false; return true; }
    boolean addShape(Game.Unit h,int cls,int level,boolean boss,boolean ally,String nm){ ArrayList<Shape> l=shapesOf(h);
        for(Shape s:l) if(s.cls==cls&&s.boss==boss){ if(level>s.level){ s.level=level; g.say("You refine your "+Defs.FOE[cls].name+" skin (level "+level+")."); return true; } g.say("You already carry a "+Defs.FOE[cls].name+" skin."); return false; }
        Shape ns=new Shape(); ns.cls=cls; ns.level=level; ns.boss=boss; ns.ally=ally; ns.name=nm;
        if(l.size()>=maxShapes(h)){ int wi=0; for(int i=1;i<l.size();i++) if(l.get(i).level<l.get(wi).level) wi=i; if(l.get(wi).level>=level){ g.say("Your wardrobe is full ("+l.size()+"/"+maxShapes(h)+")."); return false; } g.say("You discard your weakest skin ("+Defs.FOE[l.get(wi).cls].name+") for the new one."); l.remove(wi); }
        l.add(ns); ripped++; g.say("You have stolen the shape of a "+(boss?"mighty ":"")+Defs.FOE[cls].name+" (level "+level+")."); return true; }
    public boolean rip(Game.Unit h){ Game.Unit best=null; float bd=6.5f*6.5f; for(Game.Unit f:g.units){ if(f.dead||f.kind!=2) continue; float d=Game.dist2xz(f.x,f.z,h.x,h.z); if(d<bd){ bd=d; best=f; } }
        if(best!=null){ Game.Unit f=best; if(!learnable(h,f)){ g.say(f.boss?"Only a Perfect Mimic can steal such a shape.":"That creature has no shape to steal."); return false; } float fr=f.hp/Math.max(1f,f.maxhp); float th=threshold(h);
            if(fr<=th){ g.fx(2,f.x,f.y+1f,f.z,0,0,3f,0.6f,0xd04040); g.floatText(f.x,f.y+2.8f,f.z,"SKINNED",0xff6060); if(!addShape(h,f.cls,f.level,f.boss,false,f.name)){ g.say("You would gain nothing from this one."); return false; } g.hurt(h,f,f.hp+9999f,0xd04040,false); return true; }
            float dmg=g.atkDamage(h)*1.5f*(1f+0.1f*h.sk[Trees.K_EDGE]); g.hurt(h,f,dmg,0xd04040,false); g.say("The skin will not come yet: it must be below "+(int)(th*100)+"% health ("+(int)(fr*100)+"% now). You slash it instead."); return true; }
        Game.Corpse c=nearestCorpse(h.x,h.z,6f,false); if(c==null){ g.say("Nothing to skin nearby."); return false; } Game.Unit u=c.u; int cls=u.kind==2?u.cls:u.beast?u.bc:u.fcls>=0?u.fcls:u.cls==2?Defs.BARCHER:u.cls==3?Defs.DMAGE:Defs.BANDIT; if(!raisable(cls)||Defs.isLegend(cls)) return false; boolean boss=u.kind==2&&u.boss; if(boss&&h.sk[Trees.K_MIMIC]<=0){ g.say("Only a Perfect Mimic can steal such a shape."); return false; }
        if(addShape(h,cls,u.level,boss,u.kind!=2,u.name)) g.corpses.remove(c); return true; }
    public boolean inForm(Game.Unit h){ return h.fcls>=0&&h.kind==0; }
    public float formLevel(Game.Unit h){ Shape s=shapeFor(h); return Math.max(h.level,s==null?h.level:s.level); }
    Shape shapeFor(Game.Unit h){ ArrayList<Shape> l=shapes.get(h.name); if(l==null) return null; for(Shape s:l) if(s.cls==h.fcls) return s; return null; }
    public float formHpMul(Game.Unit h){ float L=formLevel(h); float foe=Defs.FOE[h.fcls].hp*(1+0.25f*(L-1)); float base=h.hc().hp*(1+0.16f*(h.level-1)); return Math.max(0.8f,Math.min(2.5f,foe/base*h.formMul)); }
    public float formDmg(Game.Unit h){ float L=formLevel(h); return Defs.FOE[h.fcls].dmg*(1+0.13f*(L-1))*h.formMul; }
    public boolean shift(Game.Unit h){ if(inForm(h)){ revert(h); return true; } Shape s=selected(h); if(s==null){ g.say("You carry no skins. Use Skin Ripper on a weakened foe or a fresh corpse."); return false; } if(h.down||h.dead) return false;
        float f=h.hp/Math.max(1f,h.maxhp); h.speed0=h.speed; h.fcls=s.cls; h.formMul=(s.boss?1.4f:1f)*(1f+0.10f*h.sk[Trees.K_LAST]); h.formT=h.sk[Trees.K_MIMIC]>0?1e9f:45f+30f*h.sk[Trees.K_LAST]; h.speed=Defs.FOE[s.cls].speed; h.maxhp=g.computeMaxHp(h); h.hp=Math.max(1f,h.maxhp*f);
        g.fx(2,h.x,h.y+1f,h.z,0,0,4f,0.8f,0xa0ff80); g.floatText(h.x,h.y+2.8f,h.z,"SHIFT: "+Defs.FOE[s.cls].name,0xa0ff80); g.snd(Sfx.BUFF,h.x,h.z); g.say(h.name.split(" ")[0]+" takes the shape of a "+Defs.FOE[s.cls].name+"."); return true; }
    public void revert(Game.Unit h){ if(h.fcls<0||h.kind!=0) return; float f=h.hp/Math.max(1f,h.maxhp); h.fcls=-1; h.formT=0f; h.formMul=1f; if(h.speed0>0f) h.speed=h.speed0; h.maxhp=g.computeMaxHp(h); h.hp=Math.max(1f,h.maxhp*f); g.fx(2,h.x,h.y+1f,h.z,0,0,3f,0.6f,0xc0c0ff); g.say(h.name.split(" ")[0]+" returns to human shape."); }
    /** quietly turn shifted heroes human so a save stores their true stats; resume() puts the forms back */
    public ArrayList<float[]> suspend(){ ArrayList<float[]> l=new ArrayList<>(); for(int i=0;i<g.roster.size();i++){ Game.Unit h=g.roster.get(i); if(h.fcls<0||h.kind!=0) continue; float f=h.hp/Math.max(1f,h.maxhp); l.add(new float[]{i,h.fcls,h.formT,h.formMul,h.speed0,f}); h.fcls=-1; h.formT=0f; h.formMul=1f; if(h.speed0>0f) h.speed=h.speed0; h.maxhp=g.computeMaxHp(h); h.hp=Math.max(1f,h.maxhp*f); } return l; }
    public void resume(ArrayList<float[]> l){ for(float[] r:l){ int i=(int)r[0]; if(i<0||i>=g.roster.size()) continue; Game.Unit h=g.roster.get(i); float f=h.hp/Math.max(1f,h.maxhp); h.fcls=(int)r[1]; h.formT=r[2]; h.formMul=r[3]; h.speed0=r[4]; h.speed=Defs.FOE[h.fcls].speed; h.maxhp=g.computeMaxHp(h); h.hp=Math.max(1f,h.maxhp*f); } }
    public void revertAll(){ for(Game.Unit h:g.roster) if(h.fcls>=0&&h.kind==0) revert(h); }
    public boolean surge(Game.Unit h){ if(!inForm(h)){ g.say("Feral Surge needs a stolen shape."); return false; } float dmg=g.atkDamage(h)*2.2f; int n=0; g.fx(3,h.x,h.y,h.z,0,0,12f,0.7f,0xffa040); g.snd(Sfx.THUNDER,h.x,h.z); for(Game.Unit f:new ArrayList<>(g.units)){ if(f.kind!=2||f.dead||Game.dist2xz(f.x,f.z,h.x,h.z)>6f*6f) continue; g.hurt(h,f,dmg,0xffa040,false); f.stun=Math.max(f.stun,1.2f); n++; } h.hp=Math.min(h.maxhp,h.hp+h.maxhp*0.10f); g.say("A feral surge batters "+n+" foes."); return true; }
    // ---------- tick ----------
    public void tick(float dt){ if(g.active==null) return; syncT+=dt; if(syncT<0.5f) return; float s=syncT; syncT=0f; for(Game.Own o:g.owned.values()) if(o.depop>0f) o.depop=Math.max(0f,o.depop-s);
        for(Game.Unit h:g.roster){ if(h.fcls>=0&&h.kind==0){ if(h.down||h.dead){ revert(h); continue; } if(h.formT<1e8f){ h.formT-=s; if(h.formT<=0f) revert(h); } } }
        callerT-=s; if(callerT<=0f){ callerT=6f; graveCallers(); }
        hunterT-=s; if(hunterT<=0f){ hunterT=150f; witchHunters(); }
        for(Game.Team t:g.teams) for(Game.Unit m:t.members) if(m.undead&&m.hp<m.maxhp&&!m.dead&&rank(Trees.R_BOND)>0&&m.target==null) m.hp=Math.min(m.maxhp,m.hp+m.maxhp*0.003f*rank(Trees.R_BOND)*s); }
    /** zealots ride out against a necromancer seen near a settlement that is not yours */
    public boolean witchHunters(){ if(undeadTotal()<6||g.active==null) return false; World.Poi tp=g.world.nearestPoi(g.active.x,g.active.z,45f); if(tp==null||(tp.type!=World.T_TOWN&&tp.type!=World.T_VILLAGE)||g.owned.containsKey(tp.id)) return false;
        int alive=0; for(Game.Unit u:g.units) if(!u.dead&&u.kind==2&&"Witch Hunter".equals(u.name)) alive++; if(alive>=4) return false;
        for(int i=0;i<3;i++){ float a=g.rng.nextFloat()*6.28f; Game.Unit w=g.makeFoe(Defs.BANDIT,Math.max(2,g.active.level+1),g.active.x+(float)Math.cos(a)*22f,g.active.z+(float)Math.sin(a)*22f); w.name="Witch Hunter"; w.target=g.active; g.addUnit(w); }
        if((hunted+1)%3==0){ Game.Unit q=g.makeFoe(Defs.ORC,Math.max(3,g.active.level+2),g.active.x+24f,g.active.z); q.name="Inquisitor"; q.boss=true; q.maxhp=q.maxhp*1.8f; q.hp=q.maxhp; q.target=g.active; g.addUnit(q); g.say("An Inquisitor leads them, wreathed in holy fire!"); }
        hunted++; g.say("Witch hunters from "+tp.name+" have come to burn your abomination of an army!"); g.snd(Sfx.HORN,g.active.x,g.active.z); return true; }
    // ---------- save ----------
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ JSONObject sh=new JSONObject(); for(Map.Entry<String,ArrayList<Shape>> e:shapes.entrySet()){ JSONArray a=new JSONArray(); for(Shape s:e.getValue()){ JSONArray q=new JSONArray(); q.put(s.cls); q.put(s.level); q.put(s.boss?1:0); q.put(s.ally?1:0); q.put(s.name==null?"":s.name); a.put(q); } sh.put(e.getKey(),a); } o.put("shapes",sh); JSONObject sl=new JSONObject(); for(Map.Entry<String,Integer> e:sel.entrySet()) sl.put(e.getKey(),(int)e.getValue()); o.put("sel",sl); o.put("raised",raised); o.put("conv",converted); o.put("rip",ripped); o.put("cit",citizensTaken); }catch(Exception e){} return o; }
    public void load(JSONObject o){ shapes.clear(); sel.clear(); raised=converted=ripped=citizensTaken=0; if(o==null) return; try{ JSONObject sh=o.optJSONObject("shapes"); if(sh!=null) for(Iterator<String> it=sh.keys();it.hasNext();){ String k=it.next(); JSONArray a=sh.getJSONArray(k); ArrayList<Shape> l=new ArrayList<>(); for(int i=0;i<a.length();i++){ JSONArray q=a.getJSONArray(i); Shape s=new Shape(); s.cls=q.getInt(0); if(!raisable(s.cls)) continue; s.level=q.getInt(1); s.boss=q.getInt(2)==1; s.ally=q.getInt(3)==1; s.name=q.optString(4,""); l.add(s); } shapes.put(k,l); }
        JSONObject sl=o.optJSONObject("sel"); if(sl!=null) for(Iterator<String> it=sl.keys();it.hasNext();){ String k=it.next(); sel.put(k,sl.getInt(k)); } raised=o.optInt("raised"); converted=o.optInt("conv"); ripped=o.optInt("rip"); citizensTaken=o.optInt("cit"); }catch(Exception e){} }
}
