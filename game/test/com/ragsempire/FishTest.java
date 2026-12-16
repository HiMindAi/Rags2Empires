package com.ragsempire;
public class FishTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){ Game g=Game.newGame(41); Game.Unit h=g.active;
  // find a shore point: land tile with water within 3m, scanning outward
  float sx=0,sz=0; boolean found=false;
  for(int r=20;r<3000&&!found;r+=6) for(int k=0;k<24&&!found;k++){ float a=k*0.2618f,px=(float)Math.cos(a)*r,pz=(float)Math.sin(a)*r; if(g.world.biome(px,pz)==World.B_WATER) continue; if(!g.world.walkable(px,pz)) continue; for(int q=0;q<12;q++){ float b=q*0.5236f; if(g.world.biome(px+(float)Math.cos(b)*3f,pz+(float)Math.sin(b)*3f)==World.B_WATER){ sx=px; sz=pz; found=true; break; } } }
  chk(found,"shore found"); if(!found){ System.out.println("FAILS="+f); return; }
  h.x=sx; h.z=sz; g.command=false; g.gatherTarget=g.nearestWater(sx,sz); chk(g.gatherTarget!=null&&g.gatherTarget.kind==Game.FISH,"water target"); chk("Fish".equals(g.gatherLabel()),"label "+g.gatherLabel());
  float food0=g.mat[0]; g.startGather(); chk(g.gathering,"gathering started");
  for(int i=0;i<40;i++) g.update(0.05f); chk(g.fished==1,"caught "+g.fished); chk(g.mat[0]>food0,"food up "+food0+"->"+g.mat[0]);
  g.gatherTarget=g.nearestWater(sx,sz); chk(g.gatherTarget==null,"cooldown blocks instant refish");
  for(int i=0;i<120;i++){ g.update(0.05f); } chk(g.nearestWater(sx,sz)!=null,"cooldown ends");
  int n=0; for(int t=0;t<200;t++){ g.fishCd=0; g.gatherTarget=g.nearestWater(sx,sz); if(g.gatherTarget==null) break; long gb=g.gold; int pb=g.potions; g.completeGather(g.gatherTarget); n++; } chk(n>=150,"repeat catches "+n);
  String s=g.save(); Game g2=Game.load(s); chk(g2.fished==g.fished,"save fished");
  System.out.println("fished="+g.fished+" FAILS="+f); } }
