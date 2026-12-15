package com.ragsempire;
public class MountTest { static int fails=0; static void chk(boolean ok,String m){ if(!ok){ fails++; System.out.println("FAIL: "+m); } }
  static float run(Game g,Game.Unit h){ float x0=h.x,z0=h.z; for(int i=0;i<12;i++){ g.step(h,1f,0f,0.05f,1f); } return (float)Math.hypot(h.x-x0,h.z-z0); }
  public static void main(String[] a){
    Game g=Game.newGame(71); Game.Unit h=g.active; for(Game.Unit u:g.units) if(u.kind==2) u.dead=true; g.gold=0; chk(!g.buyMount(h),"bought broke"); chk(!g.toggleRide(h),"ride w/o mount");
    g.gold=100000; chk(g.mountCost(h)==200,"cost1"); chk(g.buyMount(h)&&h.mount==1,"pony"); chk(g.buyMount(h)&&g.buyMount(h)&&h.mount==3,"tiers"); chk(!g.buyMount(h)&&g.mountCost(h)<0,"over max");
    float sx=h.x,sz=h.z,sy=h.y; float base=run(g,h); h.x=sx;h.z=sz;h.y=sy; chk(base>1.5f,"base blocked "+base); chk(g.toggleRide(h)&&h.riding,"ride"); float fast=run(g,h); h.x=sx;h.z=sz;h.y=sy; chk(fast/base>1.6f&&fast/base<2.1f,"speed ratio "+fast/base);
    Game.Unit f=g.makeFoe(Defs.WOLF,2,h.x+2,h.z); g.units.add(f); g.hurt(f,h,5,1,false); chk(!h.riding&&h.dismountT>5,"not thrown"); chk(!g.toggleRide(h),"remount during cooldown"); for(int i=0;i<200;i++) g.mountTick(0.05f); chk(g.toggleRide(h)&&h.riding,"remount after cooldown");
    { g.hireSoldier(h); Game.Unit sd=null; for(Game.Unit u:h.team.members) if(u.kind==1) sd=u; chk(sd!=null,"no soldier"); if(sd!=null){ h.riding=false; float sx2=sd.x,sz2=sd.z; for(int i=0;i<12;i++) g.step(sd,1f,0f,0.05f,1f); float walk=(float)Math.hypot(sd.x-sx2,sd.z-sz2); sd.x=sx2;sd.z=sz2; h.riding=true; for(int i=0;i<12;i++) g.step(sd,1f,0f,0.05f,1f); float ride=(float)Math.hypot(sd.x-sx2,sd.z-sz2); chk(walk>0.5f,"soldier blocked"); if(walk>0.5f) chk(ride/walk>1.6f,"squad keeps pace "+ride/walk); h.riding=true; } }
    g.toggleRide(h); chk(!h.riding,"dismount"); g.renown=16; Game g2=Game.newGame(72); g2.renown=16; chk(g2.mountCost(g2.active)==(int)(200*0.85f),"renown discount");
    Game g3=Game.load(g.save()); chk(g3.roster.get(0).mount==3&&!g3.roster.get(0).riding,"save");
    System.out.println("FAILS="+fails); }
}
