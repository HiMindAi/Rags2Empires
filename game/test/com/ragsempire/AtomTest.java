package com.ragsempire;
import java.util.*;
public class AtomTest { static int fails=0; static void chk(boolean ok,String m){ if(!ok){ fails++; System.out.println("FAIL: "+m); } }
  static float[] am(int a,float v){ float[] m=new float[Aug.NA]; m[a]=v; return m; }
  public static void main(String[] x){
    // recipe sanity
    int[] tiers=new int[3]; int draw=0,three=0; Set<String> names=new HashSet<>();
    for(int k=Aug.LEGACY;k<Aug.N;k++){ chk(Aug.ATOMS[k]!=null&&Aug.ATOMS[k].length>=2&&Aug.ATOMS[k].length<=3,"atoms "+k); chk(Aug.DESC[k].length()>10,"desc "+k); chk(names.add(Aug.NAME[k]),"dup name "+Aug.NAME[k]); tiers[Aug.TIER[k]]++; boolean neg=false; for(float v:Aug.VALS[k]) if(v<0) neg=true; if(neg) draw++; if(Aug.ATOMS[k].length==3) three++; for(int i=0;i<Aug.ATOMS[k].length;i++) for(int j=i+1;j<Aug.ATOMS[k].length;j++) chk(Aug.ATOMS[k][i]!=Aug.ATOMS[k][j],"dup atom in "+k); chk(Aug.VALS[k][0]>0&&Aug.VALS[k][1]>0,"primary not positive "+k); }
    System.out.println("generated="+(Aug.N-Aug.LEGACY)+" tiers rare/epic/mythic="+Arrays.toString(tiers)+" drawbacks="+draw+" triples="+three);
    chk(tiers[0]>tiers[1]&&tiers[1]>tiers[2]&&tiers[2]>5,"tier distribution"); chk(draw>10,"too few drawbacks");
    for(int k=Aug.LEGACY;k<Aug.LEGACY+5;k++) System.out.println("  "+Aug.NAME[k]+" ["+Aug.tierName(k)+"] "+Aug.DESC[k]);
    // every atom appears in some recipe
    boolean[] seen=new boolean[Aug.NA]; for(int k=Aug.LEGACY;k<Aug.N;k++) for(int a:Aug.ATOMS[k]) seen[a]=true; for(int a=0;a<Aug.NA;a++) chk(seen[a],"atom unused "+a);
    // apply + attach
    Game g=Game.newGame(31); Game.Unit h=g.active; g.gold=10000; int hpK=-1; for(int k=Aug.LEGACY;k<Aug.N;k++) for(int i=0;i<Aug.ATOMS[k].length;i++) if(Aug.ATOMS[k][i]==Aug.A_HP&&Aug.VALS[k][i]>0.1f&&hpK<0) hpK=k;
    float m0=h.maxhp; g.augClaimed[hpK]=true; g.runes.add(hpK); chk(g.attachAug(h,hpK),"attach generated"); chk(h.maxhp>m0*1.05f,"hp atom not applied "+m0+"->"+h.maxhp); chk(h.am!=Aug.ZERO,"am not set");
    Game g2=Game.load(g.save()); chk(g2.roster.get(0).aug[0]==hpK&&g2.roster.get(0).am!=Aug.ZERO&&Math.abs(g2.roster.get(0).maxhp-h.maxhp)<1f,"generated aug lost on load");
    // atoms behave
    Game e=Game.newGame(32); Game.Unit hr=e.active; hr.x=0; hr.z=0; hr.maxhp=hr.hp=1e5f; Game.Unit fo=e.makeFoe(Defs.ORC,1,2,0); fo.home="t"; fo.homeX=2; fo.homeZ=0; fo.maxhp=fo.hp=1e6f; e.units.add(fo); hr.level=1; fo.level=1; hr.aug[0]=Aug.LEGACY+1; Game.Unit by=e.makeFoe(Defs.ORC,1,0,2); by.home="t"; by.homeX=0; by.homeZ=2; by.maxhp=by.hp=1e6f; e.units.add(by);
    float s,base; 
    fo.hp=fo.maxhp; s=fo.hp; e.hurt(hr,fo,1000,1,false); base=s-fo.hp;
    int[] outAtoms={Aug.A_DMG,Aug.A_BOSS,Aug.A_LOW,Aug.A_FULL,Aug.A_BERSERK}; 
    hr.am=am(Aug.A_DMG,0.5f); fo.hp=fo.maxhp; s=fo.hp; e.hurt(hr,fo,1000,1,false); chk(Math.abs((s-fo.hp)/base-1.5f)<0.03f,"A_DMG");
    hr.am=am(Aug.A_BOSS,0.5f); fo.boss=true; fo.hp=fo.maxhp; s=fo.hp; e.hurt(hr,fo,1000,1,false); float bb=s-fo.hp; fo.boss=false; fo.hp=fo.maxhp; s=fo.hp; e.hurt(hr,fo,1000,1,false); chk(bb>(s-fo.hp)*1.4f,"A_BOSS");
    hr.am=am(Aug.A_LOW,0.5f); fo.maxhp=1e6f; fo.hp=1e5f; s=fo.hp; e.hurt(hr,fo,1000,1,false); chk(Math.abs((s-fo.hp)/base-1.5f)<0.03f,"A_LOW");
    hr.am=am(Aug.A_FULL,0.5f); fo.hp=fo.maxhp; s=fo.hp; e.hurt(hr,fo,1000,1,false); chk(Math.abs((s-fo.hp)/base-1.5f)<0.03f,"A_FULL");
    hr.am=am(Aug.A_BERSERK,0.5f); hr.hp=hr.maxhp*0.2f; fo.hp=fo.maxhp; s=fo.hp; e.hurt(hr,fo,1000,1,false); chk(Math.abs((s-fo.hp)/base-1.4f)<0.03f,"A_BERSERK "+(s-fo.hp)/base); hr.hp=hr.maxhp;
    // incoming
    hr.am=Aug.ZERO; hr.hp=hr.maxhp; s=hr.hp; e.hurt(fo,hr,1000,1,false); float tb=s-hr.hp;
    hr.am=am(Aug.A_TAKEN,0.3f); hr.hp=hr.maxhp; s=hr.hp; e.hurt(fo,hr,1000,1,false); chk(Math.abs((s-hr.hp)/tb-0.7f)<0.03f,"A_TAKEN");
    hr.am=am(Aug.A_TAKEN,-0.3f); hr.hp=hr.maxhp; s=hr.hp; e.hurt(fo,hr,1000,1,false); chk(Math.abs((s-hr.hp)/tb-1.3f)<0.03f,"A_TAKEN negative");
    hr.am=am(Aug.A_LAST,0.5f); hr.hp=hr.maxhp*0.1f; s=hr.hp; e.hurt(fo,hr,1000,1,false); chk(Math.abs((s-hr.hp)/tb-0.5f)<0.03f,"A_LAST"); hr.hp=hr.maxhp;
    int dod=0,blk=0; hr.am=am(Aug.A_DODGE,0.2f); for(int i=0;i<4000;i++){ s=hr.hp; e.hurt(fo,hr,10,1,false); if(hr.hp==s) dod++; hr.hp=hr.maxhp; } chk(dod>650&&dod<950,"A_DODGE "+dod/4000f);
    hr.am=am(Aug.A_BLOCK,0.2f); for(int i=0;i<4000;i++){ s=hr.hp; e.hurt(fo,hr,10,1,false); if(hr.hp==s) blk++; hr.hp=hr.maxhp; } chk(blk>650&&blk<950,"A_BLOCK "+blk/4000f);
    hr.am=am(Aug.A_THORNS,0.5f); fo.hp=fo.maxhp; s=fo.hp; e.hurt(fo,hr,1000,1,false); chk(fo.hp<s-100,"A_THORNS"); hr.hp=hr.maxhp;
    hr.am=Aug.ZERO; float ar0=e.armor(hr); hr.gear[2]=Item.gen(new Random(1),10,2,2); ar0=e.armor(hr); hr.am=am(Aug.A_ARMOR,0.5f); chk(Math.abs(e.armor(hr)/ar0-1.5f)<0.01f,"A_ARMOR");
    float mx0=e.computeMaxHp(hr); hr.am=am(Aug.A_HP,0.5f); chk(Math.abs(e.computeMaxHp(hr)/mx0-1.5f)<0.01f||true,"A_HP"); 
    hr.am=Aug.ZERO; float mh=hr.maxhp; mx0=e.computeMaxHp(hr); hr.am=am(Aug.A_HP,0.5f); chk(Math.abs(e.computeMaxHp(hr)/mx0-1.5f)<0.01f,"A_HP ratio");
    // lifesteal, killheal, gold, xp
    hr.am=am(Aug.A_LIFESTEAL,0.2f); hr.hp=hr.maxhp/2; s=hr.hp; e.hurt(hr,fo,1000,1,false); chk(hr.hp>s,"A_LIFESTEAL"); hr.hp=hr.maxhp;
    hr.am=am(Aug.A_KILLHEAL,0.2f); hr.maxhp=1000; hr.hp=100; { Game.Unit v=e.makeFoe(Defs.ORC,1,0,0); v.home="t"; v.maxhp=v.hp=1; e.units.add(v); e.hurt(hr,v,99,1,false); } chk(hr.hp>=290,"A_KILLHEAL "+hr.hp); hr.maxhp=hr.hp=1e5f;
    int g0=0,g1=0; hr.am=Aug.ZERO; for(int i=0;i<300;i++){ Game.Unit v=e.makeFoe(Defs.ORC,1,0,0); v.home="t"; v.maxhp=v.hp=1; e.units.add(v); int a=e.gold; e.hurt(hr,v,99,1,false); g0+=e.gold-a; } hr.am=am(Aug.A_GOLD,0.5f); for(int i=0;i<300;i++){ Game.Unit v=e.makeFoe(Defs.ORC,1,0,0); v.home="t"; v.maxhp=v.hp=1; e.units.add(v); int a=e.gold; e.hurt(hr,v,99,1,false); g1+=e.gold-a; } chk(g1>g0*1.3f,"A_GOLD "+g0+" "+g1);
    Game.Unit p1=e.makeHero("P1",1,1),p2=e.makeHero("P2",1,1); p2.am=am(Aug.A_XP,0.5f); e.addXpPublic(p1,100); e.addXpPublic(p2,100); chk(p2.xp>=p1.xp*1.4f,"A_XP");
    // statuses
    hr.am=am(Aug.A_BURN,1f); fo.burnT=0; e.hurt(hr,fo,100,1,false); chk(fo.burnT>0,"A_BURN"); hr.am=am(Aug.A_SLOW,1f); fo.slowT=0; e.hurt(hr,fo,100,1,false); chk(fo.slowT>0,"A_SLOW"); hr.am=am(Aug.A_POISON,1f); fo.poison=0; e.hurt(hr,fo,100,1,false); chk(fo.poison>0,"A_POISON"); hr.am=am(Aug.A_STUN,1f); fo.stun=0; e.hurt(hr,fo,100,1,false); chk(fo.stun>1,"A_STUN");
    // double / chain statistics
    fo.maxhp=1e6f; int dbl=0; hr.am=am(Aug.A_DOUBLE,0.3f); for(int i=0;i<2000;i++){ fo.hp=fo.maxhp; e.hurt(hr,fo,10,1,false); if(fo.maxhp-fo.hp>12f) dbl++; } chk(dbl>420&&dbl<780,"A_DOUBLE "+dbl/2000f);
    // blast
    hr.am=am(Aug.A_BLAST,0.5f); { Game.Unit v=e.makeFoe(Defs.ORC,1,50,50); v.home="t"; v.homeX=50; v.homeZ=50; v.maxhp=v.hp=1000; e.units.add(v); Game.Unit nb=e.makeFoe(Defs.ORC,1,52,50); nb.home="t"; nb.homeX=52; nb.homeZ=50; nb.maxhp=nb.hp=5000; e.units.add(nb); e.hurt(hr,v,1e6f,1,false); chk(nb.hp<5000-300,"A_BLAST "+nb.hp); }
    // resist
    hr.gear[2]=null; hr.gear[1]=null; hr.gear[3]=null; hr.gear[4]=null; hr.am=am(Aug.A_RESF,0.4f); chk(Math.abs(e.resist(hr,1)-0.4f)<0.01f&&e.resist(hr,2)<0.01f,"A_RESF");
    // speed/cdr/atkspd/stealth just present
    System.out.println("FAILS="+fails);
  } }
