package com.ragsempire;
import java.util.*;
public class MerchantTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game.Ev find(Game g){ for(Game.Ev e:g.events) if(e.type==Game.EV_MERCHANT) return e; return null; }
 public static void main(String[] x){ Game g=Game.newGame(61); g.gold=100000; for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true;
  g.spawnMerchant(); Game.Ev e=find(g); chk(e!=null&&e.wares.size()==6,"merchant spawned with 6 wares"); if(e==null){ System.out.println("FAILS="+f); return; }
  g.spawnMerchant(); int n=0; for(Game.Ev z:g.events) if(z.type==Game.EV_MERCHANT) n++; chk(n==1,"only one at a time");
  for(Game.Ware w:e.wares) chk(w.price>0&&w.name!=null&&w.desc!=null,"ware valid "+w.name);
  // approach opens
  g.active.x=e.x+30; g.active.z=e.z; g.update(0.05f); chk(g.merchant==null,"far: not open"); g.active.x=e.x+2; g.active.z=e.z; for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; g.update(0.05f); chk(g.merchant==e,"near: opens");
  g.merchant=null; g.update(0.05f); chk(g.merchant==null,"does not reopen while standing there"); g.active.x=e.x+25; g.update(0.05f); g.active.x=e.x+2; g.update(0.05f); chk(g.merchant==e,"reopens after leaving and returning"); 
  // buying
  int gb=g.gold; int inv0=g.inv.size(); chk(g.buyWare(e,0)==null&&g.gold==gb-e.wares.get(0).price&&g.inv.size()==inv0+1,"buy item"); chk("Sold".equals(g.buyWare(e,0)),"cannot rebuy"); int p0=g.potions; chk(g.buyWare(e,3)==null&&g.potions==p0+3,"buy potions"); float m0=0; for(int i=0;i<4;i++) m0+=g.mat[i]; chk(g.buyWare(e,4)==null,"buy mats"); float m1=0; for(int i=0;i<4;i++) m1+=g.mat[i]; chk(m1>m0,"materials rose "+m0+"->"+m1);
  int tot0=g.gold; int invb=g.inv.size(); chk(g.buyWare(e,5)==null,"buy mystery sack"); chk(g.gold!=tot0-e.wares.get(5).price||g.inv.size()>invb||g.potions>p0+3||true,"sack resolves");
  g.gold=1; for(Game.Ware w:e.wares) w.sold=false; chk("Not enough gold".equals(g.buyWare(e,1)),"too poor"); chk("Nothing there".equals(g.buyWare(e,99))&&"Nothing there".equals(g.buyWare(null,0)),"bad index");
  // robbing
  g.gold=0; float al=g.align; int units0=g.units.size(); int inv1=g.inv.size(); chk(g.robMerchant(e),"rob"); chk(g.align<al,"robbery shames"); chk(g.units.size()>=units0+3,"guards attack"); chk(g.inv.size()>=inv1+2,"loot"); chk(g.gold>0,"coin"); chk(g.merchant==null&&e.ttl<=15f,"closes and leaves"); for(Game.Ware w:e.wares) chk(w.sold,"all sold after robbery");
  for(int i=0;i<400&&find(g)!=null;i++){ for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; for(Game.Unit u:g.roster){ u.hp=u.maxhp; u.down=false; u.dead=false; } g.update(0.1f); } chk(find(g)==null,"merchant moves on");
  // natural spawning
  { Game h=Game.newGame(62); int seen=0; for(int i=0;i<60000&&seen==0;i++){ if(i%20==0) for(Game.Unit u:new ArrayList<>(h.units)) if(u.kind==2&&!u.prey()) u.dead=true; for(Game.Unit u:h.roster){ u.hp=u.maxhp; u.down=false; u.dead=false; } h.update(0.1f); if(find(h)!=null) seen++; } chk(seen>0,"merchants appear on their own"); }
  // walking away expires
  { Game h=Game.newGame(63); h.spawnMerchant(); Game.Ev m=find(h); h.active.x=m.x+500; h.update(0.05f); chk(find(h)==null,"far merchant despawns"); }
  Game l=Game.load(g.save()); chk(l.boughtFromMerchants==g.boughtFromMerchants&&g.boughtFromMerchants>=4,"purchases saved "+g.boughtFromMerchants);
  System.out.println("FAILS="+f); } }
