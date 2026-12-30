package com.ragsempire;
public class JobsTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static World.Poi town(Game g){ for(int i=-6;i<=6;i++) for(int j=-6;j<=6;j++){ World.Poi p=g.world.poiOfRegion(i,j); if(p!=null&&p.id!=null&&p.name!=null&&p.type==World.T_TOWN) return p; } return null; }
 public static void main(String[] x){
  Game g=Game.newGame(171); g.live.dDay=g.live.day(); g.live.dMask=7; World.Poi p=town(g); chk(p!=null,"town found"); if(p==null){ System.out.println("FAILS="+f); return; }
  java.util.ArrayList<Jobs.Job> b=g.jobs.board(p); chk(b.size()==4&&b.get(3).kind==Jobs.SUPPLY,"4 jobs, last supply"); java.util.ArrayList<Jobs.Job> b2=g.jobs.board(p); chk(b.get(0).title.equals(b2.get(0).title)&&b.get(2).reward==b2.get(2).reward,"stable in epoch");
  g.playTime+=Jobs.EPOCH+1; java.util.ArrayList<Jobs.Job> b3=g.jobs.board(p); boolean diff=false; for(int i=0;i<4;i++) if(!b3.get(i).title.equals(b.get(i).title)) diff=true; chk(diff,"board changes next epoch");
  // near rules
  g.active.x=p.x+500; g.active.z=p.z; chk(!g.jobs.accept(p,0),"must be near"); g.active.x=p.x+5; g.active.z=p.z; chk(g.jobs.near(p),"near");
  // supply
  g.mat[0]=g.mat[1]=g.mat[2]=g.mat[3]=0f; Jobs.Job s=g.jobs.board(p).get(3); chk(!g.jobs.accept(p,3),"supply needs goods"); g.mat[s.mat]=s.need+2; int gold=g.gold; chk(g.jobs.accept(p,3)&&g.gold==gold+s.reward&&Math.abs(g.mat[s.mat]-2f)<0.01f&&g.jobs.done==1,"supply pays and consumes"); chk(g.jobs.taken(p,3)&&!g.jobs.accept(p,3),"cannot retake");
  // accept up to 3
  int acc=0; for(int i=0;i<3;i++) if(g.jobs.accept(p,i)) acc++; chk(acc==3&&g.jobs.active.size()==3,"3 active"); chk(g.jobs.hudLine()!=null,"hud line");
  // complete each by kind
  for(int i=g.jobs.active.size()-1;i>=0;i--){ Jobs.Job j=g.jobs.active.get(i); int gd=g.gold; int dn=g.jobs.done; if(j.kind==Jobs.CULL) g.kills+=j.need; else if(j.kind==Jobs.HUNT) g.hunted+=j.need; else { World.Poi d=g.findPoi(j.to); g.active.x=d.x; g.active.z=d.z; } g.jobs.tick(0.1f); chk(g.jobs.done==dn+1&&g.gold==gd+j.reward,"kind "+j.kind+" completed"); }
  chk(g.jobs.active.isEmpty(),"all done"); chk(g.trials.might()>=0f,"trials ok");
  // courier timeout + abandon
  Game c=Game.newGame(172); World.Poi q=town(c); c.active.x=q.x; c.active.z=q.z; Jobs.Job cj=new Jobs.Job(); cj.kind=Jobs.COURIER; cj.to=c.jobs.neighbours(q).get(0).id; cj.timer=1f; cj.title="t"; cj.reward=10; c.jobs.active.add(cj); c.jobs.tick(2f); chk(c.jobs.active.isEmpty()&&c.jobs.done==0,"courier fails on timeout");
  c.jobs.active.add(cj); c.jobs.abandon(0); chk(c.jobs.active.isEmpty(),"abandon");
  // trials
  Game t=Game.newGame(173); for(int i=0;i<12;i++) t.trials.onJob(); chk(t.trials.done[15],"Odd Jobber after 12 jobs");
  // dice
  Game d=Game.newGame(174); d.gold=10; chk(!d.jobs.play(50)&&d.gold==10,"cannot cover"); d.gold=1000000; long start=d.gold; for(int i=0;i<2000;i++) d.jobs.play(50); long net=d.gold-start; chk(net==d.jobs.diceWon-d.jobs.diceLost,"ledger matches"); chk(Math.abs(net)<12000,"roughly fair: "+net);
  // save/load
  Game s2=Game.newGame(175); World.Poi w=town(s2); s2.active.x=w.x; s2.active.z=w.z; s2.jobs.accept(w,0); s2.jobs.accept(w,1); s2.jobs.diceWon=7; Game l=Game.load(s2.save()); chk(l!=null&&l.jobs.active.size()==2&&l.jobs.diceWon==7&&l.jobs.taken(w,0)&&l.jobs.taken(w,1),"saved");
  // wanted outlaws
  Game wg=Game.newGame(176); wg.live.dDay=wg.live.day(); wg.live.dMask=7; wg.active.level=8; World.Poi wt=town(wg); wg.active.x=wt.x+3; wg.active.z=wt.z; int wi=-1; for(int ep=0;ep<60&&wi<0;ep++){ wg.playTime=ep*Jobs.EPOCH+1; java.util.ArrayList<Jobs.Job> bb=wg.jobs.board(wt); for(int i=0;i<bb.size();i++) if(bb.get(i).kind==Jobs.WANTED) wi=i; }
  chk(wi>=0,"a wanted poster appears within 60 epochs"); if(wi>=0){ Jobs.Job pj=wg.jobs.board(wt).get(wi); chk(pj.reward>200&&pj.wx!=0f&&Defs.FOE[pj.ft]!=null&&pj.title.startsWith("WANTED"),"poster fields"); int before=wg.units.size(); chk(wg.jobs.accept(wt,wi),"accept wanted"); Jobs.Job aj=wg.jobs.active.get(0); chk(aj.tgt!=null&&wg.units.contains(aj.tgt)&&aj.tgt.champ>0&&wg.units.size()==before+1,"outlaw spawned as a champion"); chk(wg.jobs.hudLine().startsWith("Wanted: "),"hud: "+wg.jobs.hudLine());
    float dd=(float)Math.hypot(aj.tgt.x-wt.x,aj.tgt.z-wt.z); chk(dd>120&&dd<290,"spawned 150-260 away: "+dd);
    wg.jobs.tick(1f); chk(wg.jobs.active.size()==1,"still hunting"); wg.units.remove(aj.tgt); wg.jobs.tick(1f); chk(aj.tgt!=null&&wg.units.contains(aj.tgt)&&!aj.tgt.dead,"respawns if despawned");
    Game l2=Game.load(wg.save()); chk(l2!=null&&l2.jobs.active.size()==1&&l2.jobs.active.get(0).kind==Jobs.WANTED&&l2.jobs.active.get(0).ft==aj.ft,"saved wanted"); l2.jobs.tick(1f); chk(l2.jobs.active.get(0).tgt!=null&&l2.units.contains(l2.jobs.active.get(0).tgt),"loaded outlaw respawns");
    int gd=wg.gold,dn=wg.jobs.done; aj.tgt.dead=true; aj.tgt.hp=0f; wg.jobs.tick(1f); chk(wg.jobs.done==dn+1&&wg.gold>=gd+aj.reward&&wg.jobs.active.isEmpty(),"paid on death");
    wg.playTime=0f; for(int ep=0;ep<60;ep++){ wg.playTime=ep*Jobs.EPOCH+1; java.util.ArrayList<Jobs.Job> bb=wg.jobs.board(wt); for(int i=0;i<bb.size();i++) if(bb.get(i).kind==Jobs.WANTED&&!wg.jobs.taken(wt,i)){ wg.jobs.accept(wt,i); i=99; ep=99; } } int n0=wg.units.size(); if(!wg.jobs.active.isEmpty()){ Jobs.Job z=wg.jobs.active.get(0); wg.jobs.abandon(0); chk(!wg.units.contains(z.tgt)&&wg.units.size()==n0-1,"abandon removes the outlaw"); } }
  System.out.println("FAILS="+f); } }
