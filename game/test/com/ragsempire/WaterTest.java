package com.ragsempire;
public class WaterTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  for(int s=1;s<=80;s++){ Game g=Game.newGame(s*104729L+7); float h=g.world.height(g.active.x,g.active.z); chk(h>3f&&g.world.biome(g.active.x,g.active.z)!=World.B_WATER,"start dry on seed "+s+" h="+h); World.Poi o=g.world.poiOfRegion(0,0); chk(o!=null&&o.y>2.5f,"origin village on land "+s+" y="+(o==null?0:o.y)); }
  // find deep-ish water that has shore within 70 units along some ray (every sample swimmable)
  Game g=Game.newGame(31337); g.live.dDay=g.live.day(); g.live.dMask=7; float wx=0,wz=0,dirx=0,dirz=0; boolean found=false;
  outer: for(int r=300;r<3000&&!found;r+=13) for(int k=0;k<60&&!found;k++){ float a0=k*0.1047f,px=(float)Math.cos(a0)*r,pz=(float)Math.sin(a0)*r; float th=g.world.terrainHeight(px,pz); if(th>-2.4f||th<-3.0f) continue;
      for(int d=0;d<16&&!found;d++){ float ang=d*0.3927f,cx=(float)Math.cos(ang),cz=(float)Math.sin(ang); boolean ok=false,clear=true; for(int t=1;t<=70;t++){ float h2=g.world.terrainHeight(px+cx*t,pz+cz*t); if(h2<=-3.3f){ clear=false; break; } if(h2>0.5f){ ok=true; break; } } if(ok&&clear){ wx=px; wz=pz; dirx=cx; dirz=cz; found=true; } } }
  chk(found,"deep water with a nearby shore found");
  if(found){ Game.Unit a=g.active; a.x=wx; a.z=wz; for(Game.Unit u:new java.util.ArrayList<>(g.units)) if(u.kind==2) u.dead=true; for(int i=0;i<80;i++) g.update(0.05f); chk(a.swim,"swimming in deep water"); chk(Math.abs(a.y+0.7f)<0.3f,"floats at the surface: y="+a.y);
    int steps=0; for(;steps<1500;steps++){ if(g.world.terrainHeight(a.x,a.z)>0.3f) break; g.step(a,dirx,dirz,0.05f,1f); g.update(0.05f); }
    chk(g.world.terrainHeight(a.x,a.z)>0.3f,"swam to the shore in "+steps+" steps (th="+g.world.terrainHeight(a.x,a.z)+")"); chk(steps<400,"in reasonable time: "+steps); for(int i=0;i<80;i++) g.update(0.05f); chk(!a.swim&&Math.abs(a.y-g.world.height(a.x,a.z))<0.6f,"on land, not clipping: y="+a.y+" ground="+g.world.height(a.x,a.z));
    // a hero stranded in water too deep to swim can always move uphill
    a.x=wx+dirx*0f; a.z=wz; } 
  // stranded in water far too deep to swim: stepping uphill must still work
  { Game d=Game.newGame(31337); float sx=0,sz=0; boolean fd=false; for(int r=300;r<4000&&!fd;r+=11) for(int k=0;k<60&&!fd;k++){ float a0=k*0.1047f,px=(float)Math.cos(a0)*r,pz=(float)Math.sin(a0)*r; if(d.world.terrainHeight(px,pz)<-5f){ sx=px; sz=pz; fd=true; } } chk(fd,"abyss found");
    if(fd){ Game.Unit a=d.active; a.x=sx; a.z=sz; float t0=d.world.terrainHeight(sx,sz); float bd=-1e9f,bx=0,bz=0; for(int k=0;k<24;k++){ float ang=k*0.2618f,px=sx+(float)Math.cos(ang)*3f,pz=sz+(float)Math.sin(ang)*3f; float hh=d.world.terrainHeight(px,pz); if(hh>bd){ bd=hh; bx=px-sx; bz=pz-sz; } } boolean moved=bd>t0&&d.step(a,bx,bz,0.1f,1f); chk(!(bd>t0)||moved,"can climb out of the abyss"); } }
  // foes stay out of the water
  chk(!g.world.walkable(wx,wz)&&g.world.swimmable(wx,wz)||!found,"foes cannot enter deep water but swimmers can");
  // stuck in deep water can always move uphill
  // roll is a timed dash
  Game r=Game.newGame(7777); Game.Unit a=r.active; for(Game.Unit u:new java.util.ArrayList<>(r.units)) if(u.kind==2) u.dead=true; a.x=26; a.z=26; float x0=a.x,z0=a.z; chk(r.rollDir(a,1f,0f)&&a.rollT>0f&&a.x==x0,"roll starts without teleporting"); r.update(0.05f); chk(a.x>x0&&a.x<x0+2f,"moves a little per frame: "+(a.x-x0)); for(int i=0;i<12;i++) r.update(0.05f); chk(a.rollT<=0f&&a.x-x0>4.5f&&a.x-x0<7f,"roll covers ~6 units: "+(a.x-x0));
  System.out.println("FAILS="+f); } }
