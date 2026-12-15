package com.ragsempire;
import java.util.*;
public class AugTest { static int fails=0; static void chk(boolean ok,String m){ if(!ok){ fails++; System.out.println("FAIL: "+m); } }
  static Game.Unit foe(Game g,float x,float z){ Game.Unit f=g.makeFoe(Defs.ORC,5,x,z); f.maxhp=f.hp=100000; g.units.add(f); return f; }
  public static void main(String[] a){
    Game g=Game.newGame(11); g.gold=1000; Game.Unit h=g.active; 
    // carrier spawns when approached, only once
    float[] p=g.augPos(0); chk(!g.carrierAlive(0),"carrier before approach"); h.x=p[0]; h.z=p[1]; g.update(0.05f); for(int i=0;i<80;i++) g.update(0.05f); chk(g.carrierAlive(0),"carrier did not spawn near pos "+p[0]+","+p[1]);
    Game.Unit c=g.augCarrier[0]; chk(c!=null&&c.boss&&c.aug[0]==0&&c.name.contains(Aug.NAME[0]),"carrier setup"); int n0=g.units.size(); for(int i=0;i<80;i++) g.update(0.05f); chk(g.units.size()<=n0+8,"carrier spawned repeatedly");
    // kill -> rune; unique
    g.hurt(h,c,1e9f,0xffffff,false); chk(c.dead,"carrier survives"); chk(g.runes.contains(0)&&g.augClaimed[0],"no rune on kill"); for(int i=0;i<100;i++) g.update(0.05f); chk(!g.carrierAlive(0)&&g.augCarrier[0].dead,"carrier respawned after claim"); int cnt=0; for(int k:g.runes) if(k==0) cnt++; chk(cnt==1,"duplicate rune");
    // attach rules
    chk(g.attachAug(h,0)&&h.aug[0]==0&&!g.runes.contains(0),"attach failed"); chk(!g.attachAug(h,0),"re-attach same");
    g.runes.add(3); g.runes.add(5); chk(g.attachAug(h,3),"second attach"); chk(!g.attachAug(h,5)&&g.runes.contains(5),"third augment allowed"); chk(h.aug[0]==0&&h.aug[1]==3,"slots wrong "+Arrays.toString(h.aug));
    g.recruit(g.recruitOffers(g.world.poiOfRegion(0,0))[0]); Game.Unit h2=g.roster.get(1); chk(g.attachAug(h2,5)&&h2.aug[0]==5,"hero2 attach");
    // titan hp
    
    System.out.println("FAILS pre="+fails);
    // effects
    Game e=Game.newGame(12); Game.Unit hero=e.active; hero.x=0;hero.z=0; Game.Unit f=foe(e,2,0); 
    // stone
    float a1=f.hp; Game.Unit h3=hero; float base=100; float before=h3.hp; h3.maxhp=h3.hp=100000; float start=h3.hp; e.hurt(f,h3,1000,1,false); float d1=start-h3.hp; h3.hp=start; h3.aug[0]=Aug.STONE; e.hurt(f,h3,1000,1,false); float d2=start-h3.hp; chk(Math.abs(d2/d1-0.75f)<0.02f,"stone ratio "+d2/d1); h3.aug[0]=-1;
    // titan
    float m0=e.computeMaxHp(hero); hero.aug[0]=Aug.TITAN; chk(Math.abs(e.computeMaxHp(hero)/m0-1.4f)<0.01f,"titan hp"); hero.aug[0]=-1;
    // ember burn
    hero.maxhp=hero.hp=100000; hero.aug[0]=Aug.EMBER; f.hp=f.maxhp; e.hurt(hero,f,200,1,false); chk(f.burnT>0,"no burn"); float hb=f.hp; for(int i=0;i<80;i++) e.update(0.05f); chk(f.hp<hb-1,"burn did no damage"); hero.aug[0]=-1;
    // frost slow
    f.slowT=0; hero.aug[0]=Aug.FROST; e.hurt(hero,f,50,1,false); chk(f.slowT>0,"no slow"); hero.aug[0]=-1;
    // venom
    f.poison=0; hero.aug[0]=Aug.VENOM; e.hurt(hero,f,50,1,false); chk(f.poison>0,"no poison"); hero.aug[0]=-1;
    // vamp
    hero.hp=hero.maxhp/2; float hh=hero.hp; hero.aug[0]=Aug.VAMP; e.hurt(hero,f,1000,1,false); chk(hero.hp>hh,"no lifesteal"); hero.aug[0]=-1;
    // phoenix
    Game.Unit w=e.roster.get(0); w.hp=1; w.maxhp=100; w.aug[0]=Aug.PHOENIX; w.phoenixCd=0; e.hurt(f,w,1e6f,1,false); chk(!w.down&&!w.dead&&w.hp>=39,"phoenix failed hp="+w.hp); e.hurt(f,w,1e6f,1,false); chk(w.down||w.dead||w.hp<=0,"phoenix twice"); w.down=false; w.dead=false; w.aug[0]=-1; w.maxhp=w.hp=100000;
    // dodge statistics
    int dodged=0; hero.aug[0]=Aug.GALE; hero.aug[1]=Aug.WRAITH; for(int i=0;i<4000;i++){ float s=hero.hp; e.hurt(f,hero,10,1,false); if(hero.hp==s) dodged++; hero.hp=hero.maxhp; } chk(dodged>800&&dodged<1200,"dodge rate "+dodged/4000f); hero.aug[0]=hero.aug[1]=-1;
    // berserk
    hero.maxhp=hero.hp=1000; hero.aug[0]=Aug.BERSERK; f.hp=f.maxhp=1e7f; hero.hp=1000; float full; { float s=f.hp; e.hurt(hero,f,100,1,false); full=s-f.hp; } hero.hp=100; { float s=f.hp; e.hurt(hero,f,100,1,false); chk((s-f.hp)>full*1.4f,"berserk no scaling"); } hero.aug[0]=-1; hero.hp=hero.maxhp=100000;
    // banner
    { float s=f.hp; e.hurt(hero,f,100,1,false); float nb=s-f.hp; hero.aug[0]=Aug.BANNER; s=f.hp; e.hurt(hero,f,100,1,false); chk(Math.abs((s-f.hp)/nb-1.2f)<0.02f,"banner"); hero.aug[0]=-1; }
    // midas / soul / sage
    f.hp=f.maxhp=1; int gl=0; for(int i=0;i<200;i++){ Game.Unit v=foe(e,3,3); v.hp=v.maxhp=1; int g0=e.gold; e.hurt(hero,v,99,1,false); gl+=e.gold-g0; } int gm=0; hero.aug[0]=Aug.MIDAS; for(int i=0;i<200;i++){ Game.Unit v=foe(e,3,3); v.hp=v.maxhp=1; int g0=e.gold; e.hurt(hero,v,99,1,false); gm+=e.gold-g0; } chk(gm>gl*1.25f,"midas "+gl+" vs "+gm); hero.aug[0]=-1;
    hero.hp=500; hero.maxhp=1000; hero.sk1=hero.sk2=9; hero.aug[0]=Aug.SOUL; { Game.Unit v=foe(e,3,3); v.hp=v.maxhp=1; e.hurt(hero,v,99,1,false); } chk(hero.hp>=640&&hero.sk1==0,"soul harvest hp="+hero.hp); hero.aug[0]=-1;
    long x0=hero.xp; int lv0=hero.level; e.addXpPublic(hero,100); long gain1=(hero.level-lv0)*1000000L+hero.xp-x0; 
    hero.aug[0]=Aug.SAGE; Game.Unit hs=e.makeHero("Sage",1,1); hs.aug[0]=Aug.SAGE; Game.Unit hn=e.makeHero("Plain",1,1); e.addXpPublic(hs,100); e.addXpPublic(hn,100); chk(hs.xp>=hn.xp*1.4f||hs.level>hn.level,"sage xp "+hs.xp+" vs "+hn.xp); hero.aug[0]=-1;
    // echo / storm statistics
    int hits=0; hero.aug[0]=Aug.ECHO; Game.Unit f2=foe(e,0,3); f2.hp=f2.maxhp=1e6f; for(int i=0;i<2000;i++){ float s=f2.hp; e.hurt(hero,f2,10,1,false); if(s-f2.hp>12f) hits++; f2.hp=1e6f; } chk(hits>150&&hits<450,"echo rate "+hits/2000f); hero.aug[0]=-1;
    int arcs=0; hero.aug[0]=Aug.STORM; Game.Unit f3=foe(e,2,3); f3.hp=f3.maxhp=1e6f; for(int i=0;i<1500;i++){ float s=f3.hp; e.hurt(hero,f2,10,1,false); if(f3.hp<s) { arcs++; f3.hp=1e6f; } } chk(arcs>120&&arcs<350,"storm rate "+arcs/1500f); hero.aug[0]=-1;
    // wraith stealth
    // ---- augments 16..31 ----
    { Game e2=Game.newGame(13); Game.Unit hr=e2.active; hr.x=0;hr.z=0; hr.maxhp=hr.hp=100000; Game.Unit fo=foe(e2,2,0); fo.maxhp=fo.hp=1e6f; Game.Unit by=e2.makeFoe(Defs.ORC,5,0,2); by.maxhp=by.hp=1e6f; e2.units.add(by); fo.home="t"; by.home="t"; fo.homeX=0; fo.homeZ=0; by.homeX=0; by.homeZ=2;
      // thorn
      hr.aug[0]=Aug.THORN; float s=fo.hp; e2.hurt(fo,hr,1000,1,false); chk(fo.hp<s-50,"thorn no reflect"); hr.aug[0]=-1; hr.hp=hr.maxhp;
      // exec
      float q1,q2; fo.hp=fo.maxhp; hr.aug[0]=Aug.EXEC; s=fo.hp; e2.hurt(hr,fo,100,1,false); q1=s-fo.hp; fo.hp=fo.maxhp*0.2f; s=fo.hp; e2.hurt(hr,fo,100,1,false); q2=s-fo.hp; chk(q2>q1*1.4f,"exec "+q1+" "+q2); hr.aug[0]=-1;
      // giant (boss)
      hr.aug[0]=Aug.GIANT; fo.level=1; hr.level=1; fo.hp=fo.maxhp; fo.boss=false; s=fo.hp; e2.hurt(hr,fo,100,1,false); q1=s-fo.hp; fo.boss=true; fo.hp=fo.maxhp; s=fo.hp; e2.hurt(hr,fo,100,1,false); q2=s-fo.hp; fo.boss=false; chk(q2>q1*1.3f,"giantslayer"); hr.aug[0]=-1;
      // regrow
      hr.x=6000; hr.z=6000; fo.x=0; fo.z=0; hr.aug[0]=Aug.REGROW; hr.hp=hr.maxhp*0.5f; hr.lastDmgT=5; float hp0=hr.hp; for(int i=0;i<40;i++) e2.update(0.05f); chk(hr.hp>hp0+hr.maxhp*0.02f,"regrow"); hr.aug[0]=-1; hr.hp=hr.maxhp; hr.x=0; hr.z=0;
      // bulwark
      hr.aug[0]=Aug.BULWARK; hr.bulwarkCd=0; s=hr.hp; e2.hurt(fo,hr,500,1,false); chk(hr.hp==s,"bulwark first hit"); e2.hurt(fo,hr,500,1,false); chk(hr.hp<s,"bulwark second hit"); hr.aug[0]=-1; hr.hp=hr.maxhp;
      // glass
      hr.aug[0]=Aug.GLASS; fo.hp=fo.maxhp; s=fo.hp; e2.hurt(hr,fo,100,1,false); float dg=s-fo.hp; hr.aug[0]=-1; fo.hp=fo.maxhp; s=fo.hp; e2.hurt(hr,fo,100,1,false); float dn=s-fo.hp; chk(Math.abs(dg/dn-1.45f)<0.03f,"glass out"); hr.aug[0]=Aug.GLASS; hr.hp=hr.maxhp; s=hr.hp; e2.hurt(fo,hr,100,1,false); float tg=s-hr.hp; hr.aug[0]=-1; hr.hp=hr.maxhp; s=hr.hp; e2.hurt(fo,hr,100,1,false); float tn=s-hr.hp; chk(Math.abs(tg/tn-1.25f)<0.03f,"glass in"); 
      // ambush: full health bonus
      hr.aug[0]=Aug.AMBUSH; fo.maxhp=1e4f; fo.hp=fo.maxhp; s=fo.hp; e2.hurt(hr,fo,100,1,false); q1=s-fo.hp; s=fo.hp; e2.hurt(hr,fo,100,1,false); q2=s-fo.hp; chk(q1>q2*1.7f,"ambusher"); hr.aug[0]=-1;
      // quickhand present, verdant heals allies
      { float sx=6000; while(Terrain.DOT[e2.world.biome(sx,6000)]>0||!e2.world.walkable(sx,6000)) sx+=37; hr.x=sx; hr.z=6000; } hr.aug[0]=Aug.VERDANT; Game.Unit al=e2.makeHero("Ally",1,1); al.x=hr.x+3; al.z=hr.z; e2.units.add(al); al.inWorld=true; al.maxhp=1000; al.hp=500; for(int i=0;i<100;i++){ e2.update(0.05f); final Game.Unit f1=fo,f2b=by; e2.units.removeIf(u2->u2.kind==2&&u2!=f1&&u2!=f2b); al.hp=Math.max(al.hp,1); } chk(al.hp>520,"verdant "+al.hp+" dead="+al.dead+" down="+al.down+" inW="+al.inWorld+" maxhp="+al.maxhp+" hrhp="+hr.hp+" dist="+Math.sqrt((al.x-hr.x)*(al.x-hr.x)+(al.z-hr.z)*(al.z-hr.z))); e2.units.remove(al); hr.aug[0]=-1; hr.x=0; hr.z=0;
      // conduit, hex, thunder, fury
      hr.aug[0]=Aug.CONDUIT; hr.sk1=hr.sk2=10; e2.hurt(hr,fo,10,1,false); chk(hr.sk1<=9.01f,"conduit"); hr.aug[0]=Aug.HEX; e2.hurt(hr,fo,10,1,false); chk(fo.markT>0,"hex mark"); hr.aug[0]=-1; fo.markT=4; fo.hp=fo.maxhp; s=fo.hp; e2.hurt(by,fo,100,1,false); float dm=s-fo.hp; fo.markT=0; fo.hp=fo.maxhp; s=fo.hp; e2.hurt(by,fo,100,1,false); chk(Math.abs(dm/(s-fo.hp)-1.1f)<0.03f,"hex dmg"); 
      int st=0; fo.maxhp=1e6f; hr.aug[0]=Aug.THUNDER; for(int i=0;i<1500;i++){ fo.hp=fo.maxhp; fo.stun=0; e2.hurt(hr,fo,5,1,false); if(fo.stun>1) st++; } chk(st>120&&st<250,"thunder rate "+st/1500f); hr.aug[0]=Aug.FURY; int fr=0; for(int i=0;i<1500;i++){ fo.hp=fo.maxhp; hr.warcry=0; e2.hurt(hr,fo,5,1,false); if(hr.warcry>3) fr++; } chk(fr>90&&fr<220,"fury rate "+fr/1500f); hr.aug[0]=-1;
      // laststand
      hr.aug[0]=Aug.LASTSTAND; hr.hp=hr.maxhp*0.1f; s=hr.hp; e2.hurt(fo,hr,100,1,false); float dl=s-hr.hp; hr.hp=hr.maxhp; s=hr.hp; e2.hurt(fo,hr,100,1,false); chk(Math.abs(dl/(s-hr.hp)-0.8f)<0.03f,"laststand"); hr.aug[0]=-1; hr.hp=hr.maxhp;
      // blast
      hr.aug[0]=Aug.BLAST; Game.Unit v=foe(e2,0,0); v.hp=v.maxhp=1000; Game.Unit nb=foe(e2,2,0); nb.maxhp=nb.hp=5000; e2.hurt(hr,v,1e6f,1,false); chk(nb.hp<5000-300,"blast "+nb.hp); hr.aug[0]=-1;
      // treasure
      int lg=0,lt=0; e2.inv.clear(); for(int i=0;i<6000;i++){ if(e2.inv.size()>50) e2.inv.clear(); Game.Unit ww=foe(e2,0,0); ww.hp=ww.maxhp=1; int nn0=e2.inv.size(); e2.hurt(hr,ww,99,1,false); lg+=e2.inv.size()-nn0; } hr.aug[0]=Aug.TREASURE; for(int i=0;i<6000;i++){ if(e2.inv.size()>50) e2.inv.clear(); Game.Unit ww=foe(e2,0,0); ww.hp=ww.maxhp=1; int nn0=e2.inv.size(); e2.hurt(hr,ww,99,1,false); lt+=e2.inv.size()-nn0; } chk(lt>lg*1.15f,"treasure "+lg+" vs "+lt); hr.aug[0]=-1;
    }
    // every augment has data, uniqueness of names/colors
    { Set<String> ns=new HashSet<>(); for(int k=0;k<Aug.N;k++){ chk(Aug.NAME[k]!=null&&Aug.DESC[k]!=null&&!Aug.DESC[k].isEmpty(),"aug data "+k); ns.add(Aug.NAME[k]); } chk(ns.size()==Aug.N,"duplicate names"); chk(Aug.NAME.length==Aug.N&&Aug.DESC.length==Aug.N&&Aug.COLOR.length==Aug.N,"array sizes"); Set<String> ps=new HashSet<>(); Game gz=Game.newGame(5); for(int k=0;k<Aug.N;k++){ float[] pp=gz.augPos(k); chk(ps.add((int)pp[0]/50+","+(int)pp[1]/50),"carrier positions overlap "+k); } }
    // save/load
    g.restAt(g.world.poiOfRegion(0,0)); Game g2=Game.load(g.save()); chk(g2!=null&&g2.roster.get(0).aug[0]==0&&g2.roster.get(0).aug[1]==3&&g2.roster.get(1).aug[0]==5,"aug lost on save"); chk(g2.augClaimed[0]&&g2.runes.contains(5)==g.runes.contains(5),"claims lost");
    // titan maxhp survives load
    chk(Math.abs(g2.roster.get(0).maxhp-g2.computeMaxHp(g2.roster.get(0)))<1f,"maxhp load");
    // gale speed
    System.out.println("FAILS="+fails);
  } }
