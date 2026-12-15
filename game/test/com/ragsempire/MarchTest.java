package com.ragsempire;
import java.util.*;
public class MarchTest { public static int fails=0; static void chk(boolean ok,String m){ if(!ok){ fails++; System.out.println("FAIL: "+m); } }
  static World.Poi village(Game g){ for(int rx=-4;rx<=4;rx++)for(int rz=-4;rz<=4;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p!=null&&p.name!=null&&p.type==World.T_VILLAGE) return p; } return null; }
  static Game setup(long seed,float heroDist){ Game g=Game.newGame(seed); g.gold=100000; World.Poi q=village(g); g.capture(q,false); Game.Own o=g.owned.get(q.id); o.walls=1; o.troops[1]=6; o.troops[2]=3; g.units.removeIf(u->u.kind==2); g.active.x=q.x+heroDist; g.active.z=q.z; g.active.y=g.world.height(g.active.x,g.active.z); g.active.maxhp=g.active.hp=1e6f; return g; }
  static void tick(Game g,float sec,boolean keepFoes){ for(int i=0;i<(int)(sec/0.05f);i++){ g.update(0.05f); g.active.hp=g.active.maxhp; g.active.down=false; g.active.dead=false; } }
  public static void main(String[] a){
    // A: march spawns ~150m out, advances, converts to siege with the same units
    { Game g=setup(5,20); World.Poi q=village(g); g.scheduleRaid(); Game.Ev e=null; for(Game.Ev x:g.events) if(x.type==Game.EV_RAID) e=x; chk(e!=null&&e.march!=null&&e.march.size()>=3,"no marching warband"); 
      if(e!=null&&e.march!=null){ float d0=1e9f; for(Game.Unit u:e.march) d0=Math.min(d0,(float)Math.hypot(u.x-q.x,u.z-q.z)); chk(d0>110f&&d0<200f,"spawn dist "+d0); ArrayList<Game.Unit> mine=new ArrayList<>(e.march); g.active.x=q.x+60; g.attackHeld=false;
        boolean closer=false; tick(g,20f,false); float d1=1e9f; for(Game.Unit u:mine) if(!u.dead) d1=Math.min(d1,(float)Math.hypot(u.x-q.x,u.z-q.z)); closer=d1<d0-4f; chk(closer,"warband not marching "+d0+"->"+d1);
        boolean sieged=false; for(int t=0;t<20*170&&!sieged;t++){ tick(g,0.05f,false); if(!g.sieges.isEmpty()) sieged=true; } chk(sieged,"warband never began siege"); if(sieged){ Game.Siege s=g.sieges.get(0); int shared=0; for(Game.Unit u:s.raiders) if(mine.contains(u)) shared++; chk(shared>=1&&shared==s.raiders.size(),"siege did not adopt marching units "+shared+"/"+s.raiders.size()); System.out.println("siege began with "+s.raiders.size()+" raiders (warband "+e.marchN0+")"); } } }
    // B: hero intercepts and wipes out the warband -> routed, no siege
    { Game g=setup(6,150); World.Poi q=village(g); int before=g.gold; g.scheduleRaid(); Game.Ev e=null; for(Game.Ev x:g.events) if(x.type==Game.EV_RAID) e=x; chk(e!=null&&e.march!=null,"B: no march"); if(e!=null&&e.march!=null){ for(Game.Unit u:e.march){ u.hp=1; u.maxhp=1; } for(Game.Unit u:new ArrayList<>(e.march)) g.hurt(g.active,u,1e6f,1,false); tick(g,1f,false); chk(g.events.isEmpty()&&g.sieges.isEmpty(),"B: not resolved events="+g.events.size()+" sieges="+g.sieges.size()); chk(g.gold>before,"B: no spoils"); chk(g.owned.containsKey(q.id),"B: settlement lost"); } }
    // C: hero far away -> abstract (no marching units)
    { Game g=setup(7,900); g.scheduleRaid(); for(Game.Ev x:g.events) if(x.type==Game.EV_RAID) chk(x.march==null,"C: far raid spawned units"); }
    // D: hero leaves mid-march -> still resolves cleanly, no orphan units/events
    { Game g=setup(8,40); World.Poi q=village(g); g.scheduleRaid(); Game.Ev ev0=null; for(Game.Ev x:g.events) if(x.type==Game.EV_RAID) ev0=x; tick(g,5f,false); g.active.x=q.x+700; g.active.y=g.world.height(g.active.x,g.active.z); tick(g,900f,false); { Game.Ev e9=null; for(Game.Ev x:g.events) if(x.type==Game.EV_RAID&&x==ev0) e9=x; chk(e9==null,"D: raid unresolved"+(e9==null?"":" ttl="+e9.ttl+" sieging="+e9.sieging+" march="+(e9.march==null?-1:e9.march.size())+" alive="+e9.raidAlive+" sieges="+g.sieges.size()+" owned="+g.owned.containsKey(e9.poiId)+" t="+g.playTime)); } chk(g.sieges.isEmpty(),"D: siege left over"); int orphans=0; for(Game.Unit u:g.units) if(u.kind==2&&!u.dead&&u.home!=null&&(u.home.startsWith("march:")||u.home.startsWith("siege:"))) orphans++; chk(orphans==0,"D: orphan raiders "+orphans); }
    // E: settlement lost mid-march (e.g. captured elsewhere) cleans up
    { Game g=setup(9,40); World.Poi q=village(g); g.scheduleRaid(); g.owned.remove(q.id); tick(g,2f,false); chk(g.events.stream().noneMatch(x->x.type==Game.EV_RAID),"E: event stays"); int orphans=0; for(Game.Unit u:g.units) if(u.kind==2&&!u.dead&&u.home!=null&&u.home.startsWith("march:")) orphans++; chk(orphans==0,"E: orphans "+orphans); }
    // F: save during march doesn't corrupt
    { Game g=setup(10,40); g.scheduleRaid(); tick(g,3f,false); Game g2=Game.load(g.save()); chk(g2!=null,"F: load"); if(g2!=null){ tick(g2,5f,false); } }
    System.out.println("FAILS="+fails);
  } }
