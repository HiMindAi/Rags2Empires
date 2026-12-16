package com.ragsempire;
import java.util.*;
public class MoralTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static World.Poi village(Game g){ for(int rx=-6;rx<=6;rx++)for(int rz=-6;rz<=6;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p!=null&&p.name!=null&&p.type==World.T_VILLAGE) return p; } return null; }
 static void run(Game g,int n){ for(int i=0;i<n;i++){ g.update(0.05f); for(Game.Unit u:g.roster){ u.hp=u.maxhp; u.down=false; u.dead=false; } for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2&&!u.prey()) u.dead=true; } }
 public static void main(String[] x) throws Exception {
  Game g=Game.newGame(77); g.gold=100000;
  // deeds
  chk(g.align==0f&&g.moralTier()==3,"start neutral");
  g.deed(10f,"a"); chk(g.align>9f&&g.align<=10f,"deed gain "+g.align); chk(g.deeds.size()==1,"logged");
  for(int i=0;i<200;i++) g.deed(5f,"x"); chk(g.align<=100f&&g.align>90f&&g.moralTier()==6,"cap near 100: "+g.align); chk(g.deeds.size()==16,"log capped");
  float before=g.align; g.deed(-5f,"y"); chk(g.align<before,"loss works");
  for(int i=0;i<400;i++) g.deed(-5f,"z"); chk(g.align>=-100f&&g.moralTier()==0,"bottom tier "+g.align);
  // perks monotonic
  chk(Morality.troopCostMul(100)<1f&&Morality.troopCostMul(-100)==1f,"troop mul"); chk(Morality.plunderMul(-100)>1.3f&&Morality.plunderMul(100)==1f,"plunder mul"); chk(Morality.vassalAfter(-80)==3&&Morality.vassalAfter(0)==5,"vassal");
  chk(Morality.dreadMul(-100)<1f&&Morality.virtueDmg(100)>1f,"dread/virtue");
  chk(Morality.refuses(5,-60f)&&!Morality.refuses(5,0f)&&Morality.refuses(6,60f)&&!Morality.refuses(6,-60f)&&!Morality.refuses(2,100f),"refusals");
  chk(Morality.resonance(5,100f)>1.05f&&Morality.resonance(5,-100f)<1f&&Morality.resonance(2,100f)==1f,"resonance");
  // recruit block
  g.align=-80f; Game.Offer of=new Game.Offer(); of.cls=5; of.level=1; of.name="Sir Test"; of.cost=10; chk(g.recruitBlock(of)!=null&&!g.recruit(of),"paladin refuses tyrant"); of.cls=6; chk(g.recruitBlock(of)==null,"necro accepts tyrant");
  // policies & loyalty & income
  g.align=0f; World.Poi v=village(g); g.capture(v,false); Game.Own o=g.owned.get(v.id); g.setTax(1); float i1=g.incomeOf(v,o); g.setTax(0); float i0=g.incomeOf(v,o); g.setTax(2); float i2=g.incomeOf(v,o); chk(i0<i1&&i1<i2,"tax income order "+i0+" "+i1+" "+i2);
  g.setTax(2); o.loy=60f; for(int i=0;i<20000;i++) g.moralTick(0.05f); chk(o.loy<45f,"harsh tax lowers loyalty "+o.loy); chk(g.align<0f,"harsh tax drifts evil "+g.align);
  g.setTax(0); g.align=0f; for(int i=0;i<30000;i++) g.moralTick(0.05f); chk(o.loy>60f,"low tax raises loyalty "+o.loy); chk(g.align>0f,"low tax drifts good "+g.align);
  // riots
  g.setTax(2); o.loy=10f; o.troops[1]=3; int gold0=g.gold; o.loy=5f; g.setTax(2); for(int i=0;i<1300;i++) g.moralTick(0.05f); chk(g.gold<gold0||o.troops[1]<3,"riot cost something "+g.gold+"/"+gold0+" t="+o.troops[1]+" loy="+o.loy); 
  // conquest conduct
  double[] gain=new double[3]; for(int c=0;c<3;c++){ Game h=Game.newGame(77); h.gold=0; World.Poi q=village(h); h.initRelations(); h.setConduct(c); int gb=h.gold; float ab=h.align; h.capture(q,true); gain[c]=h.gold-gb; Game.Own oq=h.owned.get(q.id); chk(Math.abs(oq.loy-Morality.CONDUCT_LOY[c])<0.01f,"conduct loy "+c); if(c==0) chk(h.align>ab,"merciful honour"); if(c==2) chk(h.align<ab,"ruthless shame"); if(c==1) chk(h.align==ab||Math.abs(h.align-ab)<0.001f,"pragmatic neutral"); }
  chk(gain[0]<gain[1]&&gain[1]<gain[2],"plunder order "+gain[0]+" "+gain[1]+" "+gain[2]);
  // unprovoked war
  { Game h=Game.newGame(78); World.Poi q=village(h); float ab=h.align; h.startConquest(q); chk(h.align<ab,"unprovoked war shames"); float a2=h.align; h.startConquest(q); chk(h.align==a2,"no repeat shame"); }
  // alms
  { Game h=Game.newGame(79); h.gold=1000; World.Poi q=village(h); float ab=h.align; chk(h.giveAlms(q)&&h.align>ab,"alms"); chk(!h.giveAlms(q),"alms cooldown"); for(int i=0;i<2500;i++) h.update(0.05f); chk(h.almsCd<=0f,"alms cd clears"); }
  // dilemmas: every option of every dilemma
  for(int id=0;id<Morality.D_COUNT;id++) for(int opt=0;opt<3;opt++){ Game h=Game.newGame(80+id); h.gold=5000; h.potions=3; h.mat[0]=50f; World.Poi q=village(h); h.capture(q,false); h.dilemma=id; float ab=h.align; int gb=h.gold; boolean ok=h.resolveDilemma(opt); chk(ok,"dilemma "+id+"/"+opt+" resolves"); chk(h.dilemma==-1,"dilemma cleared "+id+"/"+opt); chk(h.dilemmaT>=360f,"next dilemma scheduled"); chk(Morality.D_OPT[id].length==3&&h.dilemmaHint(id,opt).length()>3,"hint "+id+"/"+opt); if(opt==2&&id!=0&&id!=5&&id!=6||(id==1&&opt==0)) chk(h.align!=ab||id==1&&opt==1,"align moved "+id+"/"+opt); }
  { Game h=Game.newGame(90); h.gold=0; h.potions=0; h.mat[0]=0; h.dilemma=2; chk(!h.resolveDilemma(0),"cannot afford relief"); chk(h.dilemma==2,"stays pending"); chk(!h.resolveDilemma(7)&&!h.resolveDilemma(-1),"bad opt"); h.dilemma=5; chk(!h.resolveDilemma(0),"no potion no bind"); chk(h.resolveDilemma(1),"walk away ok"); }
  // dilemma trigger
  { Game h=Game.newGame(91); h.dilemmaT=1f; for(int i=0;i<400&&h.dilemma<0;i++) h.update(0.05f); chk(h.dilemma>=0,"dilemma fires when calm"); int id=h.dilemma; for(int i=0;i<100;i++) h.update(0.05f); chk(h.dilemma==id,"stays pending until chosen"); }
  // world events
  { Game h=Game.newGame(92); h.align=80f; h.moralWorldT=0.5f; int gb=h.gold; for(int i=0;i<60;i++) h.update(0.05f); chk(h.gold>gb,"gratitude gift"); }
  { Game h=Game.newGame(93); h.align=-90f; int found=0; for(int t=0;t<40;t++){ h.moralWorldT=0.1f; int ub=h.units.size(); int gb=h.gold; for(int i=0;i<30;i++) h.update(0.05f); if(h.units.size()>ub||h.gold>gb) found++; for(Game.Unit u:new ArrayList<>(h.units)) if(u.kind==2) u.dead=true; } chk(found>=10,"evil events fire "+found); }
  // realm drift
  { Game h=Game.newGame(94); h.initRelations(); int r=0; while(h.stance[r]!=Game.ST_NEUTRAL) r++; h.align=100f; int rb=h.rel[r]; for(int i=0;i<12000;i++) h.moralTick(0.05f); chk(h.rel[r]>rb,"good warms realms "+rb+"->"+h.rel[r]); h.align=-100f; for(int i=0;i<48000;i++){ h.moralTick(0.05f); if(i%5==0) h.align=-100f; } chk(h.rel[r]<rb+8,"evil cools realms"); }
  // combat multiplier
  { Game h=Game.newGame(95); Game.Unit hero=h.active; Game.Unit foe=h.makeFoe(Defs.BANDIT,1,hero.x+3,hero.z); h.align=100f; float m1=h.moralDmgMul(hero,foe); float m2=h.moralDmgMul(foe,hero); h.align=-100f; float m3=h.moralDmgMul(foe,hero); chk(m1>=1f&&m2==1f&&m3<1f,"dmg mul "+m1+" "+m2+" "+m3); }
  // save/load
  { Game h=Game.newGame(96); h.gold=9999; World.Poi q=village(h); h.capture(q,false); h.deed(7f,"saved deed"); h.setTax(2); h.setConduct(0); h.dilemma=4; h.owned.get(q.id).loy=33f; String s=h.save(); Game h2=Game.load(s); chk(Math.abs(h2.align-h.align)<0.01f,"align saved"); chk(h2.taxPolicy==2&&h2.conduct==0,"policies saved"); chk(h2.deeds.size()==h.deeds.size()&&h2.deeds.get(0).equals(h.deeds.get(0)),"deeds saved"); chk(h2.dilemma==4,"pending dilemma saved"); chk(Math.abs(h2.owned.get(q.id).loy-33f)<1f,"loyalty saved"); Game h3=Game.load(Game.newGame(97).save()); chk(h3.align==0f&&h3.taxPolicy==1&&h3.dilemma==-1,"defaults"); }
  System.out.println("FAILS="+f); } }
