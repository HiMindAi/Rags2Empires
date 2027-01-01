package com.ragsempire;
/** combat responsiveness: input buffering, soft-lock onto a nearby foe, lunge, combo swing counter, finisher shake */
public class FeelTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game fresh(){ Game g=Game.newGame(21); for(Game.Unit u:new java.util.ArrayList<>(g.units)) if(u.kind==2) u.dead=true; Game.Unit a=g.active; a.x=g.world.poiOfRegion(0,0).x+18; a.z=g.world.poiOfRegion(0,0).z+18; a.y=g.world.height(a.x,a.z); a.face=0f; g.update(0.02f); return g; }
 static Game.Unit foe(Game g,float x,float z){ Game.Unit e=g.makeFoe(Defs.BANDIT,1,x,z); e.hp=e.maxhp=100000; g.units.add(e); return e; }
 public static void main(String[] x){
  // 1. buffered tap during cooldown still swings
  Game g=fresh(); Game.Unit a=g.active; Game.Unit e=foe(g,a.x,a.z+1.6f); a.atkCd=0.2f; g.attackHeld=false; g.atkBuf=0.3f; float h0=e.hp; for(int i=0;i<16;i++) g.update(0.02f); chk(e.hp<h0,"buffered tap fired after cooldown");
  // tap with no cooldown gate and nothing buffered does nothing
  g=fresh(); a=g.active; e=foe(g,a.x,a.z+1.6f); a.atkCd=0f; for(int i=0;i<10;i++) g.update(0.02f); chk(e.hp==e.maxhp,"no input, no swing");
  // 2. soft lock: foe to the side, player faces away
  g=fresh(); a=g.active; e=foe(g,a.x+3.2f,a.z); a.face=3.14f; a.atkCd=0f; g.attackHeld=true; h0=e.hp; for(int i=0;i<40;i++) g.update(0.02f); g.attackHeld=false; chk(e.hp<h0,"soft-lock turned toward a side foe and hit it");
  chk(Math.abs(Game.angDiff(a.face,(float)Math.atan2(e.x-a.x,e.z-a.z)))<0.6f,"player ended up facing the foe");
  // 3. lunge closes distance on a far-ish target
  g=fresh(); a=g.active; e=foe(g,a.x,a.z+3.4f); a.face=0f; a.atkCd=0f; float d0=(float)Math.hypot(e.x-a.x,e.z-a.z); g.attackHeld=true; for(int i=0;i<6;i++) g.update(0.02f); g.attackHeld=false; float d1=(float)Math.hypot(e.x-a.x,e.z-a.z); chk(d1<d0-0.05f||e.hp<e.maxhp,"lunge or hit happened ("+d0+"->"+d1+")");
  // 4. combo counter, finisher shake
  g=fresh(); a=g.active; e=foe(g,a.x,a.z+1.5f); int s0=a.swingN; boolean fin=false; g.attackHeld=true; for(int i=0;i<400&&!fin;i++){ g.update(0.02f); if(a.finT>0) fin=true; } g.attackHeld=false; chk(a.swingN>=s0+2,"swing counter advances ("+a.swingN+")"); chk(fin,"finisher reached"); chk(g.shake>0.1f,"finisher shakes the camera ("+g.shake+")");
  e.dead=true; g.shake=0.3f; for(int i=0;i<120;i++) g.update(0.02f); chk(g.shake<=0.01f,"shake decays");
  System.out.println("FeelTest FAILS="+f); }
}
