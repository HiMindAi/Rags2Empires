package com.ragsempire;
import java.util.*;
public class AlchTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  Game g=Game.newGame(8); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; g.gold=100000; for(int i=0;i<4;i++) g.mat[i]=500; Game.Unit h=g.active; h.x=800; h.z=800; Alchemy a=g.alch;
  g.gold=0; chk(a.brewBlock(0)!=null&&!a.brew(0),"needs gold"); g.gold=100000;
  for(int k=0;k<4;k++){ int g0=g.gold; chk(a.brew(k)&&a.stock[k]==1&&g.gold==g0-Alchemy.GOLD[k],"brew "+k); }
  for(int i=0;i<12;i++) a.brew(1); chk(a.stock[1]==Alchemy.MAX&&a.brewBlock(1)!=null,"satchel cap");
  Game.Unit e=g.makeFoe(Defs.ORC,3,h.x+4,h.z); g.addUnit(e); e.maxhp=e.hp=100000f;
  float base=0; { float h0=e.hp; g.hurt(h,e,100f,0xffffff,false); base=h0-e.hp; } chk(base>0,"baseline");
  chk(a.use(Alchemy.MIGHT)&&a.mightT>100f,"might"); { float h0=e.hp; g.hurt(h,e,100f,0xffffff,false); float d=h0-e.hp; chk(d>base*1.2f,"might boosts "+d+" vs "+base); } chk(!a.use(Alchemy.MIGHT)||a.stock[0]==0,"cannot restack"); 
  a.use(Alchemy.VENOM); chk(a.oil==20,"oil"); { float h0=e.hp; g.hurt(h,e,100f,0xffffff,false); chk(a.oil==19,"oil decrements"); }
  a.mightT=0; a.oil=0; float h0=e.hp; g.hurt(h,e,100f,0xffffff,false); float plain=h0-e.hp; chk(Math.abs(plain-base)<base*0.2f,"plain back to baseline");
  Game.Unit t=h; t.hp=t.maxhp=1000f; g.hurt(e,t,100f,0xffffff,false); float lost=1000f-t.hp; t.hp=1000f; a.use(Alchemy.STONE); g.hurt(e,t,100f,0xffffff,false); float lost2=1000f-t.hp; chk(lost2<lost*0.85f,"stoneskin "+lost2+" vs "+lost);
  float eh=e.hp; chk(a.use(Alchemy.FLASK)&&e.hp<eh,"flask burns"); chk(a.useBlock(Alchemy.FLASK)==null?false:true,"flask used up"); 
  for(int i=0;i<2500;i++) a.tick(0.05f); chk(a.mightT==0&&a.stoneT==0,"timers expire");
  { Game.Unit h2=g.makeHero("Ph",1,4); g.units.add(h2); h2.x=h.x+3; h2.z=h.z; a.stock[4]=1; chk(a.use(4)&&a.phoenixT>500f,"phoenix"); g.hurt(e,h2,99999f,0xffffff,false); chk(!h2.down&&h2.hp>0&&a.phoenixT==0f,"phoenix saves hero once"); g.hurt(e,h2,99999f,0xffffff,false); chk(h2.down||h2.hp<=0,"second fall is real"); }
  a.stock[2]=3; a.oil=7; a.mightT=50; String sv=g.save(); Game l=Game.load(sv); chk(l!=null&&l.alch.stock[2]==3&&l.alch.oil==7&&l.alch.mightT>49f,"save/load");
  System.out.println("AlchTest FAILS="+f); } }
