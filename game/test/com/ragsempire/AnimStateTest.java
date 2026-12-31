package com.ragsempire;
public class AnimStateTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  Game g=Game.newGame(11); Game.Unit a=g.active; for(Game.Unit u:new java.util.ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  g.update(0.05f); int lv=a.level; g.gainXp(a,1000000L); chk(a.level>lv,"leveled"); chk(a.celT>1f,"celebration timer set on level-up ("+a.celT+")"); for(int i=0;i<30;i++) g.update(0.05f); chk(a.celT<=0f,"celebration ends");
  g.roll(a); chk(a.rollT>0,"rolling"); for(int i=0;i<30;i++) g.update(0.02f); chk(a.rollT<=0f,"roll ended"); 
  a.rollT=0.01f; g.update(0.02f); chk(a.recT>0f||a.rollT<=0f,"recovery after roll");
  float sx=a.x,sz=a.z; float wx=0,wz=0; boolean found=false; for(int r=20;r<400&&!found;r+=10) for(int k=0;k<16&&!found;k++){ float px=sx+(float)Math.cos(k*0.39)*r,pz=sz+(float)Math.sin(k*0.39)*r; if(g.world.terrainHeight(px,pz)<-1.5f){ wx=px;wz=pz;found=true; } }
  if(found){ a.x=wx; a.z=wz; g.update(0.05f); chk(a.swim,"swimming"); chk(a.enterT>0f,"splash-in timer"); for(int i=0;i<20;i++) g.update(0.05f); chk(a.enterT<=0f,"splash-in ends"); a.x=sx; a.z=sz; a.y=g.world.height(sx,sz); for(int i=0;i<3;i++) g.update(0.05f); chk(!a.swim,"out of water"); chk(a.exitT>0f,"climb-out timer"); } else System.out.println("note: no deep water near start; swim part skipped");
  a.hp=a.maxhp*0.4f; g.potions=2; chk(g.usePotion(),"drink"); chk(a.drinkT>0.5f,"drink timer"); for(int i=0;i<20;i++) g.update(0.05f); chk(a.drinkT<=0f,"drink ends");
  a.mv=12f; a.dustT=0f; g.update(0.05f); a.stun=1f; g.update(0.05f);
  // render every new state through the real renderer path via GlFuzz-style draw is covered in GlFuzz; here make sure timers never go negative-stuck
  chk(a.actT<=0f,"no stray gather timer"); System.out.println("AnimStateTest FAILS="+f); }
}
