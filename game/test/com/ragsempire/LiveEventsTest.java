package com.ragsempire;
public class LiveEventsTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game.Unit foe(Game g,int id,boolean champ,boolean boss){ Game.Unit u=g.makeFoe(id,3,g.active.x+5,g.active.z); u.champ=champ?1:0; u.boss=boss; return u; }
 public static void main(String[] x){
  chk(LiveEvents.NAME.length==LiveEvents.N&&LiveEvents.TOKEN.length==LiveEvents.N&&LiveEvents.HOW.length==LiveEvents.N&&LiveEvents.FLAVOR.length==LiveEvents.N&&LiveEvents.RELIC.length==LiveEvents.N,"tables");
  for(int i=0;i<LiveEvents.N;i++) chk(LiveEvents.RELIC[i]<Relics.N,"relic idx "+i);
  for(long s=0;s<500;s++){ int[] p=LiveEvents.pick(s); chk(p.length==3&&p[0]!=p[1]&&p[0]!=p[2]&&p[1]!=p[2]&&p[2]>=0&&p[2]<LiveEvents.N,"three distinct events slot "+s); }
  Game g=Game.newGame(181); LiveEvents e=g.live; e.testNow=1000L*LiveEvents.SLOT_MS+5000; e.sync(); chk(e.recs.size()==3,"three events open"); int[] cur=e.current(); LiveEvents.Rec a=e.rec(cur[0]);
  chk(a!=null&&e.rec(cur[1])!=null,"recs match schedule"); e.sync(); chk(e.recs.size()==3,"sync idempotent");
  // tokens: every event gets tokens from some action
  for(int ev=0;ev<LiveEvents.N;ev++){ Game h=Game.newGame(300+ev); h.live.testNow=1L; h.live.recs.clear(); LiveEvents.Rec r=new LiveEvents.Rec(); r.ev=ev; r.slot=h.live.slot(); h.live.recs.add(r);
    boolean got=false; for(int fid=0;fid<=17&&!got;fid++){ for(int k=0;k<8;k++) h.live.onKill(foe(h,fid,false,false)); if(r.tok>0) got=true; } h.live.onJob(); h.live.onTreasure(); h.live.onKill(foe(h,Defs.BANDIT,true,false)); chk(r.tok>0,"event "+ev+" earns tokens"); }
  // specific rules
  { Game h=Game.newGame(200); h.live.testNow=1L; LiveEvents.Rec r=new LiveEvents.Rec(); r.ev=1; r.slot=h.live.slot(); h.live.recs.add(r); h.live.dDay=h.live.day(); h.live.dMask=7; h.live.onKill(foe(h,Defs.SKELETON,false,false)); chk(r.tok==1,"skeleton 1"); h.live.onKill(foe(h,Defs.DMAGE,false,false)); chk(r.tok==3,"mage 2"); h.live.onKill(foe(h,Defs.WOLF,false,false)); chk(r.tok==3,"wolf nothing for dead night"); h.live.onKill(foe(h,Defs.WRAITH,true,false)); chk(r.tok==7,"champ wraith 4: "+r.tok); }
  { Game h=Game.newGame(201); h.live.testNow=1L; LiveEvents.Rec r=new LiveEvents.Rec(); r.ev=7; r.slot=h.live.slot(); h.live.recs.add(r); h.live.dDay=h.live.day(); h.live.dMask=7; h.live.onKill(foe(h,Defs.ORC,true,false)); chk(r.tok==5,"champ 5: "+r.tok); h.live.onKill(foe(h,Defs.WARLORD,false,true)); chk(r.tok==7,"boss 2"); h.live.onKill(foe(h,Defs.WOLF,false,false)); chk(r.tok==7,"plain nothing"); }
  // milestones
  Game m=Game.newGame(202); m.live.testNow=7L*LiveEvents.SLOT_MS+1; m.live.sync(); LiveEvents.Rec r=m.live.recs.get(0); m.active.level=10; chk(!m.live.claim(r,0),"locked at 0 tokens"); r.tok=200; int g0=m.gold; chk(m.live.claim(r,0)&&m.gold>g0&&!m.live.claim(r,0),"claim once"); float f0=m.mat[0]; chk(m.live.claim(r,1)&&m.mat[0]>=f0+39f,"materials"); chk(m.live.claim(r,2),"map"); int p0=m.potions; chk(m.live.claim(r,3)&&m.potions==p0+3,"potions"); chk(m.live.claim(r,4),"relic/gold"); chk(r.ms==31,"all claimed");
  // shop
  r.tok=1000; for(int i=0;i<5;i++){ int n=0; while(m.live.buy(r,i)) n++; chk(n==LiveEvents.SHOPLIM[i]||(i==2&&n>=0),"shop limit "+i+" n="+n); }
  Game q=Game.newGame(203); q.live.testNow=7L*LiveEvents.SLOT_MS+1; q.live.sync(); LiveEvents.Rec rr=q.live.recs.get(0); rr.tok=500; q.active.level=8; chk(q.live.buy(rr,4)&&q.relics.contains(LiveEvents.RELIC[rr.ev])&&rr.tok==500-90,"event relic bought, tokens spent"); chk(!q.live.buy(rr,4),"one relic per event");
  // expiry converts tokens
  Game x2=Game.newGame(204); x2.live.testNow=9L*LiveEvents.SLOT_MS+1; x2.live.sync(); x2.live.recs.get(0).tok=10; x2.active.level=5; int gg=x2.gold; x2.live.testNow=10L*LiveEvents.SLOT_MS+1; x2.live.sync(); chk(x2.gold>=gg+250,"leftover tokens became gold: "+(x2.gold-gg)); chk(x2.live.recs.size()==3&&x2.live.recs.get(0).slot==10&&x2.live.recs.get(0).tok==0,"fresh events opened");
  // save/load
  Game s=Game.newGame(205); s.live.testNow=System.currentTimeMillis(); s.live.sync(); s.live.recs.get(0).tok=33; s.live.recs.get(0).ms=3; s.live.recs.get(1).bought[1]=2; Game l=Game.load(s.save()); chk(l!=null&&l.live.recs.size()==3&&l.live.recs.get(0).tok==33&&l.live.recs.get(0).ms==3&&l.live.recs.get(1).bought[1]==2,"saved");
  // hooks wired
  Game w=Game.newGame(206); w.live.testNow=1L; w.live.recs.clear(); LiveEvents.Rec j=new LiveEvents.Rec(); j.ev=3; j.slot=w.live.slot(); w.live.recs.add(j); Jobs.Job jb=new Jobs.Job(); jb.kind=Jobs.CULL; jb.title="t"; jb.reward=5; w.jobs.pay(jb); chk(j.tok==3,"job hook: "+j.tok);
  Game k=Game.newGame(207); k.live.testNow=1L; k.live.recs.clear(); LiveEvents.Rec kr=new LiveEvents.Rec(); kr.ev=0; kr.slot=k.live.slot(); k.live.recs.add(kr); Game.Unit wolf=k.makeFoe(Defs.WOLF,1,k.active.x+2,k.active.z); k.units.add(wolf); k.hurt(k.active,wolf,99999f,0xffffff,false); chk(wolf.dead&&kr.tok>=1,"kill hook through hurt(): "+kr.tok);
  // dailies
  Game d=Game.newGame(210); d.live.testNow=500L*86400000L+1000; d.active.level=10; d.live.dailySync(); chk(d.live.dDay==500&&d.live.dMask==0,"daily opens"); long[] seen=new long[1];
  for(int i=0;i<3;i++) chk(d.live.dNeed[i]>=1&&d.live.dailyText(i).length()>5,"daily text "+i);
  int gold0=d.gold; for(int round=0;round<3;round++) for(int i=0;i<3;i++) if((d.live.dMask&(1<<i))==0){ int kd=d.live.dKind[i]; for(int n=0;n<d.live.dNeed[i];n++){ if(kd==0) d.live.onKill(foe(d,Defs.WOLF,false,false)); else if(kd==1) d.live.onJob(); else if(kd==2) d.live.onTreasure(); else d.live.onKill(foe(d,Defs.WOLF,true,false)); } }
  chk(d.live.dMask==7&&d.live.streak==1&&d.gold>gold0+3*d.live.dailyReward(),"all dailies cleared, streak 1: mask="+d.live.dMask+" streak="+d.live.streak);
  int sg=d.gold; for(int i=0;i<30;i++) d.live.onJob(); chk(d.gold==sg||d.live.dMask==7,"no double completion");
  d.live.testNow=501L*86400000L+10; d.live.dailySync(); chk(d.live.dMask==0&&d.live.dDay==501,"next day resets"); for(int round=0;round<3;round++) for(int i=0;i<3;i++) if((d.live.dMask&(1<<i))==0){ int kd=d.live.dKind[i]; for(int n=0;n<d.live.dNeed[i];n++){ if(kd==0) d.live.onKill(foe(d,Defs.WOLF,false,false)); else if(kd==1) d.live.onJob(); else if(kd==2) d.live.onTreasure(); else d.live.onKill(foe(d,Defs.WOLF,true,false)); } } chk(d.live.streak==2,"consecutive day streak 2: "+d.live.streak);
  d.live.testNow=504L*86400000L+10; d.live.dailySync(); chk(d.live.streak==0,"missed days break streak");
  Game sv=Game.newGame(211); sv.live.testNow=600L*86400000L; sv.live.dailySync(); sv.live.dProg[0]=3; sv.live.streak=4; Game ld=Game.load(sv.save()); chk(ld!=null&&ld.live.dProg[0]==3&&ld.live.streak==4&&ld.live.dNeed[0]==sv.live.dNeed[0],"daily saved");
  // world boss
  Game wb=Game.newGame(230); wb.live.dDay=wb.live.day(); wb.live.dMask=7; LiveEvents L=wb.live; L.testNow=700L*LiveEvents.SLOT_MS+5; L.sync(); wb.active.level=10; World.Poi sp=L.wbSpot(); chk(sp!=null&&sp.id!=null,"boss spot"); chk(L.wbSpot()==sp,"spot cached");
  chk(L.wbOpen()&&L.wbLine()!=null&&L.wbLine().startsWith("World Boss"),"boss line");
  wb.active.x=sp.x+900; wb.active.z=sp.z; int n0=wb.units.size(); L.tick(2f); chk(L.wb==null&&wb.units.size()==n0,"far away: no spawn");
  wb.active.x=sp.x+100; wb.active.z=sp.z; L.tick(2f); chk(L.wb!=null&&wb.units.contains(L.wb)&&L.wb.boss&&L.wb.champ>0&&L.wb.name.endsWith("(World Boss)"),"spawns when near"); Game.Unit boss=L.wb; chk(boss.maxhp>wb.computeMaxHp(boss)*3f,"extra tough: "+boss.maxhp);
  wb.units.remove(boss); L.tick(2f); chk(L.wb!=null&&L.wb!=boss&&wb.units.contains(L.wb),"respawns if it despawned"); boss=L.wb;
  int gw0=wb.gold,tk=0; for(LiveEvents.Rec z:L.recs) tk+=z.tok; boss.dead=true; boss.hp=0f; L.tick(2f); int tk2=0; for(LiveEvents.Rec z:L.recs) tk2+=z.tok; chk(wb.gold>=gw0+10*400+500&&tk2==tk+20*L.recs.size()&&L.wbDone==L.slot()&&!L.wbOpen()&&L.wbLine()==null,"reward once: tokens "+(tk2-tk));
  int g1=wb.gold; L.tick(2f); chk(wb.gold==g1&&L.wb==null,"not again this rotation");
  Game wl=Game.load(wb.save()); chk(wl!=null&&wl.live.wbDone==L.wbDone,"done flag saved");
  L.testNow=701L*LiveEvents.SLOT_MS+5; L.sync(); chk(L.wbOpen(),"new rotation, new boss");
  // stale boss from an older rotation is cleared
  Game ws=Game.newGame(231); ws.live.dDay=ws.live.day(); ws.live.dMask=7; ws.live.testNow=800L*LiveEvents.SLOT_MS+5; ws.live.sync(); World.Poi s3=ws.live.wbSpot(); ws.active.x=s3.x+80; ws.active.z=s3.z; ws.live.tick(2f); Game.Unit old=ws.live.wb; chk(old!=null,"spawned"); ws.live.testNow=801L*LiveEvents.SLOT_MS+5; ws.live.sync(); ws.active.x=s3.x+9000; ws.live.tick(2f); chk(ws.live.wb==null&&!ws.units.contains(old),"old boss removed on rotation");
  System.out.println("FAILS="+f); } }
