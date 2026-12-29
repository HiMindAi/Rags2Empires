package com.ragsempire;
public class TreasureTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  Game g=Game.newGame(141); g.active.level=6; Treasure t=g.treasure; chk(t.hudLine()==null,"no hud line without maps");
  int given=0; for(int i=0;i<6;i++) if(t.give("test")) given++; chk(given==3&&t.maps.size()==3,"max 3 maps: "+given);
  for(Treasure.Map m:t.maps){ float d=(float)Math.sqrt(Game.dist2xz(m.x,m.z,g.active.x,g.active.z)); chk(d>=240f&&d<=710f&&g.world.walkable(m.x,m.z)&&g.world.nearestPoi(m.x,m.z,60)==null,"valid site "+d); }
  chk(t.hudLine()!=null&&t.hudLine().contains("paces")&&t.hudLine().contains("3 maps"),"hud "+t.hudLine());
  chk(Treasure.dirName(0f).equals("east")&&Treasure.dirName(1.5708f).equals("south")&&Treasure.dirName(-1.5708f).equals("north")&&Treasure.dirName(3.1416f).equals("west"),"compass");
  // walk to the nearest map and dig
  Treasure.Map m=t.nearest(); g.active.x=m.x; g.active.z=m.z; g.active.y=g.world.height(m.x,m.z); int u0=g.units.size(); for(int i=0;i<5&&m.state==0;i++){ t.tick(0.1f); }
  chk(m.state==1&&m.guards.size()>=3&&g.units.size()>u0,"dig spawns guardians: "+m.guards.size()); chk(t.hudLine().contains("guardians"),"hud shows guardians");
  chk(t.maps.contains(m),"map stays until guards die"); int gold0=g.gold,inv0=g.inv.size(),dug0=t.dug;
  for(Game.Unit u:m.guards) u.dead=true; t.tick(0.1f); chk(!t.maps.contains(m)&&t.dug==dug0+1&&g.gold>gold0&&g.inv.size()>=inv0+2,"hoard claimed: gold+="+(g.gold-gold0)+" items+="+(g.inv.size()-inv0));
  // far away maps do nothing; enemies near block digging
  Game h=Game.newGame(142); h.treasure.give("x"); Treasure.Map hm=h.treasure.maps.get(0); h.treasure.tick(5f); chk(hm.state==0,"not triggered from afar");
  h.active.x=hm.x; h.active.z=hm.z; Game.Unit foe=h.makeFoe(Defs.ORC,5,hm.x+10,hm.z); h.units.add(foe); h.treasure.tick(0.1f); chk(hm.state==0,"enemies near block the dig");
  // fx op
  Game o=Game.newGame(143); o.active.level=5; int c=0; for(int i=0;i<100;i++){ Game q=Game.newGame(500+i); q.active.level=5; q.applyFx("map:100","t"); if(q.treasure.maps.size()==1) c++; } chk(c>=95,"map:100 gives a map "+c); o.applyFx("map:0","t"); chk(o.treasure.maps.isEmpty(),"map:0 gives none"); chk(o.describeFx("map:35").contains("35%"),"describe");
  // trial
  Game tr=Game.newGame(144); for(int i=0;i<5;i++) tr.trials.onTreasure(); chk(tr.trials.done[14],"treasure hunter trial");
  // save/load keeps maps (guardian state resets)
  Game l=Game.load(h.save()); chk(l!=null&&l.treasure.maps.size()==1&&Math.abs(l.treasure.maps.get(0).x-hm.x)<0.01f&&l.treasure.maps.get(0).state==0,"saved maps");
  System.out.println("FAILS="+f); } }
