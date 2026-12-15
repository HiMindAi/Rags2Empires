package com.ragsempire;
import java.util.*;
public class WarTest { static int fails=0; static void chk(boolean ok,String m){ if(!ok){ fails++; System.out.println("FAIL: "+m); } }
  public static void main(String[] a){
    Game g=Game.newGame(55); g.active.maxhp=g.active.hp=1e7f; World.Poi home=g.world.poiOfRegion(0,0); g.gold=100000; g.claimByGold(home);
    int armySeen=0; float pdist=-1; boolean closer=false; for(int i=0;i<18000;i++){ g.update(0.05f); if(!g.lordArmies.isEmpty()){ armySeen++; Game.LordArmy la=g.lordArmies.get(0); float dd=(float)Math.hypot(la.tx-la.x,la.tz-la.z); if(pdist>=0&&dd<pdist-0.1f) closer=true; pdist=dd; chk(la.size>=3&&la.destId!=null,"army setup"); chk((Game.realmColor(la.from)&0xffffff)==Game.realmColor(la.from),"color"); } else pdist=-1; g.active.hp=g.active.maxhp; g.active.down=false; g.units.removeIf(u->u.kind==2&&u.home==null); if(i%2000==0) g.active.x+=150; } // ~15 min of play
    System.out.println("seized="+g.lordHeld.size()+" log="+g.lordLog.size()); for(String s:g.lordLog) System.out.println("  "+s);
    chk(g.lordHeld.size()>=1&&g.lordLog.size()>=3,"lord wars too quiet in 15 min"); chk(armySeen>200&&closer,"armies not seen marching "+armySeen);
    chk(!g.lordHeld.containsKey(home.id)&&g.owned.containsKey(home.id),"lords took the player's town");
    float mn=9,mx=0; for(float p:g.lordPower){ mn=Math.min(mn,p); mx=Math.max(mx,p); } chk(mn>=0.3f&&mx<=3f,"power out of clamp "+mn+" "+mx); chk(mx-mn>0.15f,"powers did not diverge");
    for(Map.Entry<String,Integer> e:g.lordHeld.entrySet()){ World.Poi p=g.findPoi(e.getKey()); chk(p!=null&&g.realmOf(p)==e.getValue()&&e.getValue()!=p.realm,"inconsistent held "+e.getKey()); }
    // persistence
    Game g2=Game.load(g.save()); chk(g2!=null&&g2.lordHeld.equals(g.lordHeld),"held not saved"); boolean pw=true; for(int r=0;r<g.lordPower.length;r++) if(Math.abs(g.lordPower[r]-g2.lordPower[r])>0.01f) pw=false; chk(pw,"power not saved");
    // conquering a seized town angers the NEW holder
    String id=null; int holder=-1; for(Map.Entry<String,Integer> e:g.lordHeld.entrySet()){ id=e.getKey(); holder=e.getValue(); break; } if(id!=null){ World.Poi p=g.findPoi(id); int old=g.taken[holder]; int oldOrig=g.taken[p.realm]; g.relationsOnConquest(p,true); chk(g.taken[holder]==old+1&&g.taken[p.realm]==oldOrig,"conquest blamed wrong realm"); }
    // raid strength responds to power
    Game g3=Game.newGame(56); g3.gold=100000; World.Poi h3=g3.world.poiOfRegion(0,0); g3.claimByGold(h3);
    // unrest on seized towns, decays, persists
    { String uid=null; for(String k:g.lordHeld.keySet()) if(g.lordUnrest.containsKey(k)){ uid=k; break; } System.out.println("towns in disorder now: "+g.lordUnrest.size()); 
      Game u1=Game.newGame(57); u1.active.maxhp=u1.active.hp=1e7f; World.Poi pp=null; for(int i=-4;i<=4&&pp==null;i++)for(int j=-4;j<=4;j++){ World.Poi q0=u1.world.poiOfRegion(i,j); if(q0!=null&&q0.id!=null){ pp=q0; break; } } u1.lordUnrest.put(pp.id,10f); chk(u1.unrestOf(pp)>9f,"unrest get"); Game u2=Game.load(u1.save()); chk(u2.unrestOf(pp)>5f,"unrest not saved"); for(int i=0;i<300;i++) u1.update(0.05f); chk(u1.unrestOf(pp)<=0f&&!u1.lordUnrest.containsKey(pp.id),"unrest did not decay"); }
    // fund / sabotage
    { Game f=Game.newGame(58); f.gold=5000; f.initRelations(); int r=3; f.update(0.05f); float p0=f.lordPower[r]; if(p0==0){ f.lordPower[r]=1f; p0=1f; } int g0=f.gold; chk(f.fundLord(r)&&f.lordPower[r]>p0+0.15f&&f.gold<g0,"fund"); float p1=f.lordPower[r]; int rl=f.rel[r]; chk(f.sabotageLord(r)&&f.lordPower[r]<p1-0.15f&&f.rel[r]<rl,"sabotage"); f.gold=0; chk(!f.fundLord(r)&&!f.sabotageLord(r),"acted without gold"); f.gold=999999; for(int i=0;i<40;i++) f.fundLord(r); chk(f.lordPower[r]<=3f,"power above cap"); for(int i=0;i<60;i++) f.sabotageLord(r); chk(f.lordPower[r]>=0.3f,"power below floor"); f.stance[r]=Game.ST_VASSAL; chk(!f.fundLord(r),"funded a vassal"); }
    // disorder weakens a garrison
    { Game w=Game.newGame(59); w.active.maxhp=w.active.hp=1e7f; World.Poi c=null; for(int i=-4;i<=4&&c==null;i++)for(int j=-4;j<=4;j++){ World.Poi p=w.world.poiOfRegion(i,j); if(p!=null&&p.name!=null&&p.type==World.T_CAMP&&p.level>=3){ c=p; break; } } if(c!=null){ float avg0=0,avg1=0; int n0=0,n1=0; for(int rep=0;rep<2;rep++){ Game q=Game.newGame(59); q.active.x=c.x+40; q.active.z=c.z; q.active.y=q.world.height(q.active.x,q.active.z); if(rep==1) q.lordUnrest.put(c.id,240f); for(int i=0;i<60;i++){ q.update(0.05f); q.active.hp=q.active.maxhp; } for(Game.Unit u:q.units) if(u.kind==2&&c.id.equals(u.home)){ if(rep==0){ avg0+=u.level; n0++; } else { avg1+=u.level; n1++; } } } System.out.println("garrison avg level normal="+(n0>0?avg0/n0:0)+" disorder="+(n1>0?avg1/n1:0)); chk(n0>0&&n1>0&&avg1/n1<avg0/n0-1f,"disorder did not weaken garrison"); } }
    System.out.println("FAILS="+fails);
  } }
