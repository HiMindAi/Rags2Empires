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
  for(int id=0;id<7;id++) for(int opt=0;opt<3;opt++){ Game h=Game.newGame(80+id); h.gold=5000; h.potions=3; h.mat[0]=50f; World.Poi q=village(h); h.capture(q,false); h.dilemma=id; float ab=h.align; int gb=h.gold; boolean ok=h.resolveDilemma(opt); chk(ok,"dilemma "+id+"/"+opt+" resolves"); chk(h.dilemma==-1,"dilemma cleared "+id+"/"+opt); chk(h.dilemmaT>=240f,"next dilemma scheduled"); chk(Morality.D_OPT[id].length==3&&h.dilemmaHint(id,opt).length()>3,"hint "+id+"/"+opt); if(opt==2&&id!=0&&id!=5&&id!=6||(id==1&&opt==0)) chk(h.align!=ab||id==1&&opt==1,"align moved "+id+"/"+opt); }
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
  // ---- data-driven dilemmas ----
  chk(Dilemmas.COUNT>=30,"many dilemmas "+Dilemmas.COUNT);
  for(int id=7;id<Dilemmas.COUNT;id++){ chk(Dilemmas.title(id).length()>2&&Dilemmas.text(id).length()>20,"text "+id); for(int opt=0;opt<3;opt++){ chk(Dilemmas.label(id,opt)!=null&&Dilemmas.label(id,opt).length()>2,"label "+id+"/"+opt);
      Game h=Game.newGame(200+id); h.gold=100000; h.potions=5; for(int m=0;m<4;m++) h.mat[m]=200f; World.Poi q=village(h); h.capture(q,false); h.owned.get(q.id).troops[1]=3; h.active.level=6; h.crowned=true; h.initRelations(); h.dRealm=2; h.dilemma=id; String hint=h.dilemmaHint(id,opt); chk(hint!=null&&hint.length()>3,"hint "+id+"/"+opt); chk(h.dilemmaText(id).indexOf('%')<0,"placeholders replaced "+id);
      boolean ok=false; try{ ok=h.resolveDilemma(opt); }catch(Throwable t){ System.out.println("EXC "+id+"/"+opt+" "+t); t.printStackTrace(System.out); f++; } chk(ok,"new dilemma "+id+"/"+opt+" resolves"); chk(h.dilemma==-1,"cleared "+id+"/"+opt);
      for(int i=0;i<200;i++){ h.moralTick(0.5f); } } }
  // eligibility
  { Game h=Game.newGame(210); h.active.level=1; HashSet<Integer> seen=new HashSet<>(); for(int i=0;i<1500;i++){ h.dilemma=-1; h.lastDilemma=-1; h.dilemmaT=0f; h.tryDilemma(); if(h.dilemma>=0) seen.add(h.dilemma); }
    for(int id:new int[]{10,11,13,16,24}) chk(!seen.contains(id),"follow-only never random "+id); chk(!seen.contains(23),"heir needs crown"); chk(!seen.contains(22),"warlord needs level 5"); chk(!seen.contains(12)&&!seen.contains(28)&&!seen.contains(2),"owned-gated ones need settlements"); chk(seen.size()>=14,"variety "+seen.size());
    h.crowned=true; h.active.level=9; World.Poi q=village(h); h.capture(q,false); seen.clear(); for(int i=0;i<2500;i++){ h.dilemma=-1; h.lastDilemma=-1; h.tryDilemma(); if(h.dilemma>=0) seen.add(h.dilemma); } chk(seen.contains(23)&&seen.contains(22)&&seen.contains(12)&&seen.contains(28),"gated ones appear when eligible "+seen.size()); }
  // affordability
  { Game h=Game.newGame(211); h.gold=10; h.dilemma=8; chk(!h.dilemmaCan(8,0)&&h.dilemmaCan(8,1)&&h.dilemmaCan(8,2),"orphanage unaffordable"); chk(!h.resolveDilemma(0),"cannot build orphanage broke"); h.dilemma=27; h.potions=0; chk(!h.dilemmaCan(27,0),"needs potion to tend beast"); }
  // follow-up chains
  { Game h=Game.newGame(212); h.dilemma=1; h.gold=0; chk(h.resolveDilemma(2),"release chief"); chk(h.follows.size()==1&&(int)h.follows.get(0)[0]==11,"chief follow scheduled"); h.moralWorldT=1e9f; int g0=0; for(int i=0;i<20000&&h.dilemma<0;i++){ h.moralTick(0.5f); h.dilemmaT=1e9f; } chk(h.dilemma==11,"chief returns after delay "+h.dilemma); chk(h.follows.isEmpty(),"follow consumed"); chk(h.resolveDilemma(0),"hire gang"); }
  { Game h=Game.newGame(213); h.dilemma=9; h.dRealm=1; chk(h.resolveDilemma(2),"hold envoy"); boolean has=false; for(float[] fo:h.follows) if((int)fo[0]==10&&(int)fo[2]==1) has=true; chk(has,"vengeance follow keeps the realm"); }
  // soldiers join
  { Game h=Game.newGame(214); int n0=h.playerTeam().members.size(); h.applyFx("soldiers:4","t"); chk(h.playerTeam().members.size()==n0+4,"soldiers join"); }
  // diplomacy ops
  { Game h=Game.newGame(215); h.initRelations(); h.dRealm=3; h.stance[3]=Game.ST_NEUTRAL; h.rel[3]=0; h.applyFx("war","t"); chk(h.stance[3]==Game.ST_WAR,"war op"); h.applyFx("peace","t"); chk(h.stance[3]==Game.ST_NEUTRAL,"peace op"); h.rel[3]=30; h.applyFx("ally","t"); chk(h.stance[3]==Game.ST_ALLY,"ally op"); h.stance[3]=Game.ST_VASSAL; h.applyFx("war","t"); chk(h.stance[3]==Game.ST_VASSAL,"vassals unaffected by war op"); h.stance[3]=Game.ST_NEUTRAL; h.rel[3]=0; h.applyFx("rel:-40","t"); chk(h.rel[3]==-40,"rel op"); }
  // timed modifiers
  { Game h=Game.newGame(216); World.Poi q=village(h); h.capture(q,false); Game.Own oo=h.owned.get(q.id); float base=h.incomeOf(q,oo); float f0=h.yieldOf(q,oo)[0];
    h.applyFx("mod:plague@60","t"); float pl=h.incomeOf(q,oo); h.mods.clear(); h.applyFx("mod:blessing@60","t"); float bl=h.incomeOf(q,oo); h.mods.clear(); chk(pl<base&&base<bl,"plague/blessing income "+pl+" "+base+" "+bl);
    h.applyFx("mod:famine@60","t"); float fa=h.yieldOf(q,oo)[0]; h.mods.clear(); h.applyFx("mod:harvest@60","t"); float ha=h.yieldOf(q,oo)[0]; h.mods.clear(); chk(fa<f0&&f0<ha,"famine/harvest food "+fa+" "+f0+" "+ha);
    h.applyFx("mod:unrest@30","t"); chk(h.modLoy()<0,"unrest lowers contentment target"); for(int i=0;i<100;i++) h.moralTick(1f); chk(h.mods.isEmpty(),"mods expire");
    Game.Unit foe=h.makeFoe(Defs.BANDIT,1,h.active.x+3,h.active.z); float m0=h.moralDmgMul(foe,h.active); h.applyFx("mod:fear@60","t"); float m1=h.moralDmgMul(foe,h.active); h.mods.clear(); h.applyFx("mod:curse@60","t"); float m2=h.moralDmgMul(foe,h.active); chk(m1<m0&&m0<m2,"fear/curse damage "+m1+" "+m0+" "+m2); }
  // permanent flags
  { Game h=Game.newGame(217); World.Poi q=village(h); h.capture(q,false); Game.Own oo=h.owned.get(q.id); h.flags.add("orphanage"); int s0=oo.stock(); for(int i=0;i<30*60&&oo.stock()<=s0;i++) h.moralTick(1f); chk(oo.stock()>s0,"orphanage adds troops"); 
    h.flags.clear(); h.flags.add("thieves"); int g0=h.gold; for(int i=0;i<200;i++) h.moralTick(1f); chk(h.gold>g0,"thieves pay"); 
    h.flags.clear(); float inc0=h.incomeOf(q,oo); h.flags.add("steward"); chk(h.incomeOf(q,oo)<inc0,"steward skims"); h.flags.clear();
    h.flags.add("healer"); h.active.hp=1f; for(int i=0;i<30;i++) h.moralTick(1f); chk(h.active.hp>1f+h.active.maxhp*0.05f,"healer regenerates"); h.flags.clear();
    int rc0=h.rumorCost(); h.flags.add("informants"); chk(h.rumorCost()<rc0,"informants cheaper rumours"); }
  // save/load of world-state
  { Game h=Game.newGame(218); h.flags.add("orphanage"); h.flags.add("thieves"); h.applyFx("mod:plague@500","t"); h.dRealm=4; h.scheduleFollow(13,321f); h.lastDilemma=9; String sv=h.save(); Game h2=Game.load(sv); chk(h2.flags.contains("orphanage")&&h2.flags.contains("thieves")&&h2.flags.size()==2,"flags saved"); chk(h2.mods.containsKey("plague")&&Math.abs(h2.mods.get("plague")-500f)<1f,"mods saved"); chk(h2.follows.size()==1&&(int)h2.follows.get(0)[0]==13&&Math.abs(h2.follows.get(0)[1]-321f)<1f&&(int)h2.follows.get(0)[2]==4,"follows saved"); chk(h2.dRealm==4&&h2.lastDilemma==9,"realm saved"); }
  // realm memory
  { int[] relAfter=new int[3]; for(int c=0;c<3;c++){ if(c==1){ Game h=Game.newGame(300); h.initRelations(); World.Poi q=village(h); h.setConduct(1); h.capture(q,true); relAfter[1]=h.rel[h.realmOf(q)]; continue; } Game h=Game.newGame(300); h.gold=0; h.initRelations(); World.Poi q=village(h); int r=h.realmOf(q); World.Poi other=null; for(int rx=-8;rx<=8&&other==null;rx++)for(int rz=-8;rz<=8&&other==null;rz++){ World.Poi z=h.world.poiOfRegion(rx,rz); if(z!=null&&z!=q&&z.name!=null&&(z.type==World.T_VILLAGE||z.type==World.T_TOWN)&&h.realmOf(z)==r) other=z; }
      if(other==null) { System.out.println("no sibling poi for realm test"); continue; } int c0=h.claimCost(other); int rb=h.rel[r]; h.setConduct(c); h.capture(q,true); chk(c==0?h.mercyN[r]==1:h.terrorN[r]==1,"realm memory "+c); relAfter[c]=h.rel[r]; chk(h.claimCost(other)<c0,"claim cheaper after "+(c==0?"mercy":"terror")+" "+c0+"->"+h.claimCost(other)); h.gold=10000000; h.capture(other,false); float ol=h.owned.get(other.id).loy; chk(c==0?ol>60f:ol<60f,"peaceful claim contentment "+ol+" c="+c); Game h2=Game.load(h.save()); chk(h2.mercyN[r]==h.mercyN[r]&&h2.terrorN[r]==h.terrorN[r],"memory saved"); } chk(relAfter[0]>relAfter[1]&&relAfter[1]>relAfter[2],"conduct shifts realm relations "+relAfter[0]+" "+relAfter[1]+" "+relAfter[2]); }
  System.out.println("FAILS="+f); } }
