package com.ragsempire;
import java.util.*;
public class SeaTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game g; static Sea s; static Game.Unit h;
 static float[] coast(World w,Sea sea){ for(int r=0;r<900;r+=12) for(int i=0;i<40;i++){ double a=i*0.157+r*0.01; float x=(float)Math.cos(a)*r,z=(float)Math.sin(a)*r; if(w.terrainHeight(x,z)>0.4f&&w.walkable(x,z)){ float[] ws=sea.waterSpot(x,z,40f); if(ws!=null&&Math.hypot(ws[0]-x,ws[1]-z)<26) return new float[]{x,z,ws[0],ws[1]}; } } return null; }
 static void tick(int n){ for(int i=0;i<n;i++) g.update(0.05f); }
 static Sea.Ship openSea(Sea s,int kind){ Sea.Ship r=null; for(int i=0;i<30&&r==null;i++) r=s.spawnLegend(kind); if(r!=null) return r; Sea.Ship f=s.flagship; float ox=f.x,oz=f.z; for(int gx=-1500;gx<=1500&&r==null;gx+=75) for(int gz=-1500;gz<=1500&&r==null;gz+=75){ if(!s.deep(ox+gx,oz+gz)) continue; f.x=ox+gx; f.z=oz+gz; for(int i=0;i<12&&r==null;i++) r=s.spawnLegend(kind); } return r; }
 public static void main(String[] a){ g=Game.newGame(31); s=g.sea; g.update(0.05f); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; h=g.active;
  float[] c=coast(g.world,s); chk(c!=null,"found a coast"); if(c==null){ System.out.println("FAILS="+f); return; }
  System.out.println("coast land "+c[0]+","+c[1]+" water "+c[2]+","+c[3]);
  // ---- quest flow
  World.Poi p=g.world.nearestPoi(26,26,400); g.owned.put(p.id,new Game.Own()); chk(s.qStage==0,"quest locked at start"); s.yards.put(p.id,1); s.onCityOwned(p); chk(s.qStage==1,"quest opens when a shipyard city is owned");
  s.questItem(0,3,"t"); s.questItem(1,9,"t"); chk(s.qStage==1&&s.qHave[1]==3,"quest items cap and wait"); s.questItem(0,9,"t"); s.questItem(2,9,"t"); chk(s.qStage==2,"quest ready after all items");
  g.gold=5000; g.mat[1]=2000; g.mat[3]=2000; chk(s.layKeel(p)&&s.hasFlagship&&s.qStage==3,"keel laid"); chk(!s.layKeel(p),"keel only once");
  // ---- summon
  h.x=h.team.x=c[0]; h.z=h.team.z=c[1]; g.update(0.05f); h.x=h.team.x=c[0]; h.z=h.team.z=c[1];
  chk(s.summon()&&s.flagship!=null&&s.flagship.alive(),"summon flagship"); chk(s.deep(s.flagship.x,s.flagship.z),"flagship in deep water");
  Sea.Ship fl=s.flagship; fl.x=c[2]; fl.z=c[3]; h.x=c[0]; h.z=c[1]; chk(s.takeHelm()||true,"helm attempt");
  if(!s.sailing){ h.x=fl.x+3; h.z=fl.z; chk(s.takeHelm(),"take helm"); }
  tick(2); chk(s.sailing,"sailing"); chk(Math.abs(h.x-fl.x)<5,"hero rides the ship");
  // steer: push joystick, ship should move and turn
  float x0=fl.x,z0=fl.z; g.camYaw=0f; g.inX=0f; g.inZ=1f; tick(120); float moved=(float)Math.hypot(fl.x-x0,fl.z-z0); chk(moved>5f,"ship sails "+moved); chk(s.deep(fl.x,fl.z),"ship stays in water"); chk(Math.abs(h.x-fl.x)<5&&Math.abs(h.z-fl.z)<5,"hero follows ship");
  g.inX=0; g.inZ=0;
  { float[] sp=s.waterSpot(fl.x,fl.z,60f); Sea.Ship tt=s.newShip(Sea.SLOOP,1,fl.x+20f,fl.z,3.14f); tt.maxhp=tt.hp=300; fl.hd=0; fl.sp=0; fl.cdL=0; fl.cdR=0; int nb=s.balls.size(); g.attackHeld=true; tick(2); g.attackHeld=false; chk(s.balls.size()>nb||fl.cdL>0||fl.cdR>0,"ATK button fires the guns while sailing"); tt.hp=0; tick(70); fl.cdL=fl.cdR=0; }
  // ---- cannons vs pirate
  float[] open=s.waterSpot(fl.x,fl.z,60f); fl.sp=0; fl.hd=0f; Sea.Ship e=s.newShip(Sea.SLOOP,1,fl.x+22f,fl.z,3.14f); e.lvl=3; e.maxhp=e.hp=300; e.sp=0;
  if(!s.deep(e.x,e.z)||!s.deep(e.x+8,e.z)) { e.x=fl.x-22f; }
  float hp0=e.hp; boolean fired=false; for(int i=0;i<30&&e.hp>=hp0;i++){ fl.cdL=0; fl.cdR=0; fired|=s.fireBroadside(); tick(10); e.sp=0; }
  chk(fired,"broadside fires"); chk(e.hp<hp0,"cannon balls hit the enemy "+hp0+"->"+e.hp);
  // ---- enemy shoots back
  float fh=fl.hp; e.cdL=0; e.cdR=0; e.hd=(float)Math.atan2(fl.x-e.x,fl.z-e.z)+1.5708f; for(int i=0;i<60&&fl.hp>=fh;i++){ e.cdL=0; e.cdR=0; s.fire(e,true,fl); s.fire(e,false,fl); tick(10); e.sp=0; fl.sp=0; }
  chk(fl.hp<fh,"enemy cannons damage the flagship");
  // ---- sink one for plunder
  int g0=g.gold; e.hp=1; s.hit(e,50,0,e.x,1,e.z); tick(80); chk(!s.ships.contains(e),"sunk ship removed"); chk(g.gold>g0,"plunder gold "+(g.gold-g0)); chk(s.shipsSunk>=1,"sunk counter");
  // ---- boarding
  fl.hp=fl.maxhp; fl.sp=0; Sea.Ship b=s.newShip(Sea.BRIG,1,fl.x+9f,fl.z,0f); b.lvl=4; b.maxhp=b.hp=400; chk(s.boardable()==b,"enemy in boarding range"); chk(!s.startBoarding(),"cannot board a healthy ship"); b.hp=b.maxhp*0.4f;
  chk(s.startBoarding()&&s.boarding!=null,"boarding starts"); chk(g.world.decks.length==2,"decks registered"); chk(g.world.walkable(fl.x,fl.z)&&g.world.walkable(b.x,b.z),"both decks walkable"); chk(Math.abs(g.world.height(b.x,b.z)-1.35f)<0.01f,"deck height");
  int crew=s.boarding.crew.size(); chk(crew>=5,"enemy crew spawned "+crew); chk(!s.boarding.marines.isEmpty(),"marines spawned");
  float gg=g.gold; int fs=s.fleet.size(); for(Game.Unit u:new ArrayList<>(s.boarding.crew)){ u.hp=1; g.hurt(h,u,100000,0xffffff,false); } tick(3);
  chk(s.boarding==null,"boarding ends after the crew falls"); chk(g.world.decks.length==0,"decks removed"); chk(g.gold>gg,"boarding loot"); chk(s.fleet.size()==fs+1&&s.fleet.contains(b)&&b.team==0,"prize joins fleet"); chk(s.shipsTaken==1,"taken counter");
  chk(Math.abs(h.x-fl.x)<5,"hero back on the flagship");
  // ---- cut loose
  Sea.Ship b2=s.newShip(Sea.SLOOP,1,fl.x-8f,fl.z,0f); b2.lvl=2; b2.maxhp=b2.hp=200; b2.hp=50; fl.sp=0; if(s.startBoarding()){ s.cutLoose(); chk(s.boarding==null&&g.world.decks.length==0,"cut loose clears decks"); } else chk(false,"second boarding");
  b2.hp=0; tick(70);
  // ---- flagship loss and resummon
  fl.hp=1; s.hit(fl,500,1,fl.x,1,fl.z); tick(5); chk(s.flagDown&&!s.sailing,"flagship lost, hero ashore"); chk(g.world.terrainHeight(h.x,h.z)>-0.6f,"washed ashore on land"); tick(70); chk(s.flagship==null,"wreck removed");
  chk(!s.summon(),"cooldown blocks immediate resummon"); s.flagCd=0; h.x=h.team.x=c[0]; h.z=h.team.z=c[1]; chk(s.summon()&&s.flagship!=null&&s.flagship.hp>=s.flagship.maxhp-1,"resummoned whole"); chk(!s.flagDown,"flag no longer down");
  // other ships cannot be resummoned
  Sea.Ship lost=s.fleet.get(0); int fz=s.fleet.size(); lost.hp=1; s.hit(lost,99,1,lost.x,1,lost.z); tick(70); chk(s.fleet.size()==fz-1,"fleet ship destroyed for good");
  // ---- upgrades & fleet
  float mh=s.flagship.maxhp; s.up[0]=0; g.gold=99999; g.mat[1]=3000; g.mat[3]=3000; s.yards.put(p.id,3); chk(s.upgradeFlag(0)&&s.up[0]==1&&s.flagship.maxhp>mh,"hull upgrade raises hp"); int gn=s.gunsOf(s.flagship); s.up[2]=2; chk(s.gunsOf(s.flagship)==gn+1,"cannon rank adds a gun");
  chk(s.fleetCap()==2+3,"fleet cap from yard"); World.Poi cp=p; chk(!s.canBuyShip(Sea.GALLEON,cp),"yard level gates ships"); s.fleet.clear(); chk(s.canBuyShip(Sea.FRIGATE,cp)||s.portWater(cp)==null,"frigate allowed at yard 3 (if port has water)");
  // ---- base ships -> camps
  h.x=h.team.x=c[0]; h.z=h.team.z=c[1]; String[] ty={"Cog","Hulk","Longship","Carrack","Ark"}; int[] bt={Sea.COG,Sea.HULK,Sea.LONGSHIP,Sea.CARRACK,Sea.ARK};
  // find a spot far from any poi on land for camps
  float[] land=null; for(int r=0;r<900&&land==null;r+=10) for(int i=0;i<36&&land==null;i++){ double aa=i*0.1745+r*0.02; float x=(float)Math.cos(aa)*r+300,z=(float)Math.sin(aa)*r+300; if(g.world.terrainHeight(x,z)>1f&&g.world.walkable(x,z)&&g.world.nearestPoi(x,z,60f)==null) land=new float[]{x,z}; }
  chk(land!=null,"found camp land"); int made=0; for(int k=0;k<5;k++){ float[] pt=null; for(int r=0;r<1500&&pt==null;r+=9) for(int i=0;i<30&&pt==null;i++){ double aa=i*0.209+r*0.03+k*1.3; float x=(float)Math.cos(aa)*r+300,z=(float)Math.sin(aa)*r+300; if(g.world.terrainHeight(x,z)>1f&&g.world.walkable(x,z)&&g.world.nearestPoi(x,z,60f)==null&&g.bases.nearCamp(x,z,60f)==null) pt=new float[]{x,z}; }
      chk(pt!=null,"land for "+ty[k]); if(pt==null) continue; h.x=h.team.x=pt[0]; h.z=h.team.z=pt[1];
      Sea.Ship bs=s.newShip(bt[k],0,h.x+10,h.z,0); s.fleet.add(bs); String blk=g.bases.deployBlock(bs); chk(blk==null,"deploy allowed "+ty[k]+" "+blk); if(blk!=null) continue; Bases.Camp cc=g.bases.deploy(bs); made++; chk(cc!=null&&cc.type==Sea.BASE[bt[k]],"deploy "+ty[k]+" -> camp type "+Sea.BASE[bt[k]]); chk(!s.fleet.contains(bs)&&!s.ships.contains(bs),"base ship consumed"); chk(g.bases.garrison(cc)>=2,"camp has a garrison "+g.bases.garrison(cc)); }
  int camps=g.bases.camps.size(); chk(camps>=1,"camps founded "+camps);
  int gold1=g.gold; float want=0; for(Bases.Camp q:g.bases.camps) want+=g.bases.income(q)[0]; for(int i=0;i<60;i++) g.bases.tick(1f); chk(camps==0||g.gold-gold1>=(int)(want*0.8f)-1,"camps earn income "+(g.gold-gold1)+" vs "+want); tick(1200); g.gold=99999; g.mat[1]=999; g.mat[2]=999; if(camps>0){ Bases.Camp c0=g.bases.camps.get(0); chk(g.bases.upgrade(c0)&&c0.lv==2,"camp upgrade"); chk(g.bases.cap(c0)>Bases.CAP_BASE[c0.type],"cap grows"); }
  // blocked deployments
  Sea.Ship bad=s.newShip(Sea.COG,0,h.x+5,h.z,0); s.fleet.add(bad); if(!g.bases.camps.isEmpty()){ Bases.Camp c0=g.bases.camps.get(0); h.x=c0.x+10; h.z=c0.z; chk(g.bases.deployBlock(bad)!=null,"cannot found next to another colony"); } h.x=c[0]; h.z=c[1]; chk(g.bases.deployBlock(bad)!=null,"cannot found beside a city or on a beach");
  // ---- churches and respawn
  g.bases.attuned.clear(); g.bases.churches.clear(); World.Poi ch=g.world.nearestPoi(26,26,300); h.x=h.team.x=ch.x+5; h.z=h.team.z=ch.z+5; g.bases.chapelT=0; tick(2); chk(g.bases.attuned.contains(ch.id)||!g.bases.hasChapel(ch),"walking up to a chapel attunes it");
  g.bases.attuned.add(ch.id); World.Poi far=null; for(int rx=-8;rx<=8;rx++)for(int rz=-8;rz<=8;rz++){ World.Poi q=g.world.poiOfRegion(rx,rz); if(q!=null&&q!=ch&&g.bases.hasChapel(q)&&Math.hypot(q.x-ch.x,q.z-ch.z)>300&&far==null) far=q; }
  if(far!=null){ g.bases.attuned.add(far.id); float[] r1=g.bases.respawnPoint(far.x+60,far.z); chk(Math.abs(r1[0]-(far.x+3))<1&&Math.abs(r1[1]-(far.z+3))<1,"respawn picks the nearest church"); }
  // build a church
  g.owned.put(ch.id,new Game.Own()); g.gold=9999; g.mat[1]=999; g.mat[2]=999; chk(g.bases.canBuildChurch(ch),"church affordable"); chk(g.bases.buildChurch(ch)&&g.bases.hasChurch(ch),"church built"); chk(!g.bases.buildChurch(ch),"one church per city");
  // wipe -> wake at a church
  for(Game.Unit u:g.roster){ u.hp=0; u.down=true; u.reviveT=60; } h.x=h.team.x=ch.x+80; h.z=h.team.z=ch.z+40; g.gold=1000; tick(3); chk(!h.down&&h.hp>0,"party revived after wipe"); chk(Math.hypot(h.x-ch.x,h.z-ch.z)<25,"woke at the church "+Math.hypot(h.x-ch.x,h.z-ch.z)); chk(g.gold==900,"tithe is 10% "+g.gold);
  // ---- treasure maps
  { s.treasures.clear(); g.active.team.x=h.x; chk(s.giveMap(2)&&s.treasures.size()==1,"treasure map found"); float[] tm=s.treasures.get(0); chk(g.world.walkable(tm[0],tm[1])&&g.world.nearestPoi(tm[0],tm[1],55f)==null,"treasure on dry land away from cities"); String sv0=g.save(); Game g3=Game.load(sv0); chk(g3.sea.treasures.size()==1&&Math.abs(g3.sea.treasures.get(0)[0]-tm[0])<0.01f,"treasure persists");
    boolean sw=s.sailing; s.sailing=false; int gd=g.gold; h.x=h.team.x=tm[0]; h.z=h.team.z=tm[1]; for(int i=0;i<80;i++){ s.treasureTick(0.05f); } chk(s.treasures.isEmpty()&&g.gold>gd,"digging up the chest pays out "+(g.gold-gd)); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; s.sailing=sw; }
  // ---- long naval sim: random steering, pirates keep coming, invariants hold
  { for(Game.Unit u:g.roster){ u.hp=u.maxhp; u.down=false; } s.fleet.clear(); for(Sea.Ship sh:new ArrayList<>(s.ships)) if(sh!=s.flagship) s.ships.remove(sh); float[] cw=coast(g.world,s); h.x=h.team.x=cw[0]; h.z=h.team.z=cw[1]; s.flagCd=0; s.sailing=false; s.flagship=null; chk(s.summon(),"re-summon for sim"); h.x=s.flagship.x+2; h.z=s.flagship.z; s.takeHelm();
    Random rr=new Random(3); boolean engaged=false,sawEnemy=false; float minD=1e9f; int viol=0; int sunk0=s.shipsSunk,taken0=s.shipsTaken; s.spawnT=1f; for(int i=0;i<24000;i++){ if(i%20==0){ Sea.Ship ne=null; float nd=1e9f; for(Sea.Ship q:s.ships) if(q.team!=0&&q.alive()&&s.flagship!=null){ float dd=(q.x-s.flagship.x)*(q.x-s.flagship.x)+(q.z-s.flagship.z)*(q.z-s.flagship.z); if(dd<nd){ nd=dd; ne=q; } } if(ne!=null&&nd>25f*25f){ float dx=ne.x-s.flagship.x,dz=ne.z-s.flagship.z,dl=(float)Math.sqrt(dx*dx+dz*dz); g.inX=dx/dl; g.inZ=-dz/dl; } else if(i%200==0){ g.inX=rr.nextFloat()*2-1; g.inZ=rr.nextFloat()*2-1; } } if(i%90==0&&s.sailing) s.fireBroadside(); if(s.boarding!=null&&i%50==0){ for(Game.Unit u:new ArrayList<>(s.boarding.crew)) if(rr.nextInt(4)==0){ u.hp=1; g.hurt(h,u,1e6f,0xffffff,false); } }
      if(s.sailing&&s.boarding==null&&i%120==0){ Sea.Ship tg=s.boardable(); if(tg!=null){ tg.hp=Math.min(tg.hp,tg.maxhp*0.3f); s.startBoarding(); } }
      if(!s.sailing&&s.boarding==null&&s.flagship!=null){ s.takeHelm(); } if(s.flagship==null||!s.flagship.alive()){ s.flagCd=0; if(s.flagship==null){ float[] c2=coast(g.world,s); h.x=h.team.x=c2[0]; h.z=h.team.z=c2[1]; s.summon(); if(s.flagship!=null){ h.x=s.flagship.x+2; h.z=s.flagship.z; s.takeHelm(); } } }
      for(Game.Unit u:g.roster){ if(u.hp<=0||u.down){ u.hp=u.maxhp; u.down=false; } }
      if(i%1500==700&&s.sailing) s.spawnPirates(1); g.update(0.05f); for(Sea.Ship sh:s.ships){ if(sh.team!=0){ sawEnemy=true; if(s.flagship!=null){ float dd=(float)Math.hypot(sh.x-s.flagship.x,sh.z-s.flagship.z); if(dd<minD) minD=dd; } } if(sh.team!=0&&sh.hp<sh.maxhp-1) engaged=true; if(Float.isNaN(sh.x)||Float.isNaN(sh.hp)||Float.isNaN(sh.hd)) viol++; if(sh.alive()&&sh.sink<=0&&g.world.terrainHeight(sh.x,sh.z)>-0.5f&&!(s.boarding!=null)){ viol++; if(viol<4) System.out.println("V1 ship "+sh.name+" team="+sh.team+" sp="+sh.sp+" hd="+sh.hd+" locked="+sh.locked+" boarding="+(s.boarding!=null)+" fleet="+s.fleet.contains(sh)+" at "+sh.x+","+sh.z+" h="+g.world.terrainHeight(sh.x,sh.z)+" clear="+s.clear(sh,sh.x,sh.z)+" hp="+sh.hp+" tick "+i+" taken="+s.shipsTaken+" last boarded tick"); } } if(g.world.decks.length>0&&s.boarding==null){ viol++; if(viol<4) System.out.println("V2 decks"); } if(s.sailing&&s.flagship!=null&&(Math.abs(h.x-s.flagship.x)>40||Math.abs(h.z-s.flagship.z)>40)&&s.boarding==null){ viol++; if(viol<4) System.out.println("V3 hero far: "+h.x+","+h.z+" ship "+s.flagship.x+","+s.flagship.z); } }
    chk(viol==0,"naval sim invariants held, violations="+viol); System.out.println("minD="+minD+" "); System.out.println("sim: sunk="+(s.shipsSunk-sunk0)+" taken="+(s.shipsTaken-taken0)+" ships="+s.ships.size()+" balls="+s.balls.size()); chk(!sawEnemy||engaged||s.shipsSunk-sunk0+s.shipsTaken-taken0>=1,"pirates were met and shot during the sim"); g.inX=g.inZ=0; }
  // ---- v83 sea legends and balance
  { if(s.boarding!=null) s.cutLoose(); for(Sea.Ship sh:new ArrayList<>(s.ships)) if(sh!=s.flagship&&sh.team!=0) s.ships.remove(sh); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; s.legendCd=0; Sea.Ship lv=openSea(s,2);
    chk(lv!=null&&lv.legend==2&&s.legendAlive()==lv,"leviathan spawns"); if(lv!=null){ chk(s.spawnLegend(1)==null,"only one legend at a time"); chk(Math.hypot(lv.x-s.flagship.x,lv.z-s.flagship.z)>70f,"legend spawns at distance");
      lv.hp=lv.maxhp*0.1f; chk(!s.canBoard(lv),"leviathan cannot be boarded"); lv.hp=lv.maxhp;
      lv.x=s.flagship.x+10f; lv.z=s.flagship.z; s.flagship.hp=s.flagship.maxhp; float fh9=s.flagship.hp; lv.slamT=0; boolean sw2=s.sailing; for(int i=0;i<40;i++){ for(Game.Unit u:g.roster){ u.hp=u.maxhp; u.down=false; u.dead=false; } s.tick(0.05f); } chk(s.flagship.hp<fh9,"leviathan crushes ships near it "+fh9+"->"+s.flagship.hp); s.flagship.hp=s.flagship.maxhp;
      int g9=g.gold,sl0=s.legendsSlain; lv.hp=0; for(int i=0;i<4;i++) s.tick(0.05f); chk(s.legendsSlain==sl0+1&&lv.paid&&g.gold>g9+2500,"leviathan slain pays out"); s.legendDown(lv); chk(s.legendsSlain==sl0+1,"legend reward paid once"); }
    s.legendCd=0; for(Sea.Ship sh:new ArrayList<>(s.ships)) if(sh!=s.flagship&&sh.team!=0&&sh.legend>0) s.ships.remove(sh); Sea.Ship ad=openSea(s,1);
    chk(ad!=null&&ad.legend==1&&ad.ghost&&ad.maxhp>Sea.HP[Sea.MOWAR]*1.8f,"ghost admiral spawns tough"); if(ad!=null){ ad.hp=ad.maxhp*0.5f; chk(s.canBoard(ad),"admiral can be boarded when wounded"); int sl1=s.legendsSlain; ad.hp=0; for(int i=0;i<4;i++) s.tick(0.05f); chk(s.legendsSlain==sl1+1,"ghost admiral slain pays out"); }
    Sea.Ship pr=s.newShip(Sea.BRIG,1,s.flagship.x+60f,s.flagship.z,0); pr.lvl=3; chk(s.dmgOf(pr)<22f*1.15f*0.8f,"pirate cannons toned down "+s.dmgOf(pr)); s.ships.remove(pr);
    Game gl=Game.load(g.save()); chk(gl!=null&&gl.sea.legendsSlain==s.legendsSlain,"legend kills persist"); }
  // ---- save / load
  s.flagship.hp=123; s.sailing=true; String sv=g.save(); Game g2=Game.load(sv); chk(g2!=null&&g2.sea.hasFlagship&&g2.sea.qStage==3,"save keeps the quest"); if(g2!=null){ chk(g2.sea.up[2]==2&&g2.sea.up[0]==1,"upgrades persist"); chk(g2.sea.sailing,"sailing state persists"); chk(g2.sea.flagship!=null&&Math.abs(g2.sea.flagship.hp-123)<1,"flagship persists"); chk(g2.bases.camps.size()==g.bases.camps.size(),"camps persist"); chk(g2.bases.churches.contains(ch.id),"churches persist"); chk(g2.sea.yardLevel(p)==3,"yards persist"); chk(g2.sea.shipsTaken==g.sea.shipsTaken,"counters persist"); }
  System.out.println("FAILS="+f); } }
