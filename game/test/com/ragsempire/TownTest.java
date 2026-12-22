package com.ragsempire;
import java.util.*;
public class TownTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 public static void main(String[] x){
  chk(Townsfolk.ARCHS.size()>=40,"archetypes "+Townsfolk.ARCHS.size()); chk(Townsfolk.total()>=240,"templates "+Townsfolk.total());
  for(Townsfolk.Arch a:Townsfolk.ARCHS){ chk(a.pats.length==6,"six patterns "+a.id); for(int p:a.pats) chk(p>=0&&p<Townsfolk.PAT.length,"pattern index "+a.id); chk(Townsfolk.reqText(a).length()>0,"req text"); }
  Game g=Game.newGame(8); Folk fk=g.folk; for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; g.update(0.05f);
  // prebuilt settlements
  int towns=0,vill=0,res=0,tr=0,vr=0; for(int rx=-4;rx<=4;rx++) for(int rz=-4;rz<=4;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p==null||p.id==null) continue; ArrayList<Folk.Npc> l=fk.town.residentsAt(p); if(p.type==World.T_TOWN){ towns++; tr+=l.size(); chk(l.size()<=5,"town cap"); } else if(p.type==World.T_VILLAGE){ vill++; vr+=l.size(); chk(l.size()<=3,"village cap"); } else chk(l.isEmpty(),"no residents in camps/ruins"); for(Folk.Npc n:l){ res++; chk(n.res&&n.name!=null&&n.title!=null&&fk.questsOf(n).size()==6,"resident shape"); int[] lv=fk.town.levels(p); chk(Townsfolk.meets(Townsfolk.ABY.get(n.arch),lv),"prebuilt resident meets requirements "+n.arch); chk(fk.npcById(n.id)==n,"npcById"); } }
  chk(towns>0&&vill>0&&res>=20,"plenty of residents "+res+" towns="+towns+" vill="+vill+" tr="+tr+" vr="+vr);
  Game g2=Game.newGame(8); for(int rx=-2;rx<=2;rx++) for(int rz=-2;rz<=2;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p==null||p.id==null) continue; World.Poi p2=g2.world.poiOfRegion(rx,rz); ArrayList<Folk.Npc> a=g.folk.town.residentsAt(p),b=g2.folk.town.residentsAt(p2); chk(a.size()==b.size(),"deterministic count"); for(int i=0;i<a.size()&&i<b.size();i++) chk(a.get(i).id.equals(b.get(i).id)&&a.get(i).name.equals(b.get(i).name),"deterministic residents"); }
  // quest chain on a resident
  World.Poi hub=null; Folk.Npc rn=null; for(int rx=-4;rx<=4&&rn==null;rx++) for(int rz=-4;rz<=4&&rn==null;rz++){ World.Poi p=g.world.poiOfRegion(rx,rz); if(p!=null&&p.id!=null&&p.type==World.T_TOWN){ ArrayList<Folk.Npc> l=fk.town.residentsAt(p); if(!l.isEmpty()){ hub=p; rn=l.get(0); } } }
  chk(rn!=null,"found a town resident"); g.active.level=40; g.gold=1000000; ArrayList<Folk.Q> qs=fk.questsOf(rn); Folk.Q q0=qs.get(0),q1=qs.get(1); chk(fk.qby(q0.id)==q0,"qby resolves"); chk(fk.acceptBlock(q1)!=null,"chain gate on residents"); chk(fk.accept(q0),"accept resident quest"); chk(fk.npcMark(rn)>=1,"mark while a quest is open");
  { Folk.Active a=fk.act.get(q0.id); for(int i=0;i<a.q.objs.length;i++){ Folk.Obj o=a.q.objs[i]; a.prog[i]=o.n; if(o.type==Folk.M) g.mat[o.arg]=Math.max(g.mat[o.arg],o.n); if(o.type==Folk.GD) g.gold+=o.n; } chk(fk.npcMark(rn)==2,"hand-in mark"); chk(fk.turnIn(q0.id),"turn in"); }
  chk(fk.acceptBlock(q1)==null,"next in chain opens"); chk(fk.choiceOf(qs.get(3).id)!=null&&fk.choiceOf(qs.get(2).id)==null,"generic choice on slot 4 only"); chk(qs.get(2).who==Folk.WHO_PLAYER&&qs.get(4).who==Folk.WHO_CLASS,"restricted slots");
  // figures include residents
  { ArrayList<Game.Unit> fg=fk.figures(hub.x,hub.z,40f); boolean any=false; for(Game.Unit u:fg){ Folk.Npc n=fk.npcOf(u); if(n!=null&&n.res) any=true; } chk(any,"resident figures drawn"); }
  // owned settlement: requirements gate who moves in
  { Game g3=Game.newGame(8); Folk f3=g3.folk; World.Poi p=null; for(int rx=-4;rx<=4&&p==null;rx++) for(int rz=-4;rz<=4&&p==null;rz++){ World.Poi q=g3.world.poiOfRegion(rx,rz); if(q!=null&&q.id!=null&&q.type==World.T_CAMP) p=q; } chk(p!=null,"found a camp to own");
   g3.owned.put(p.id,new Game.Own()); Game.Own o=g3.owned.get(p.id); chk(f3.town.cap(p)==2,"bare cap "+f3.town.cap(p)); int none=0; for(Townsfolk.Arch a:Townsfolk.ARCHS) if(Townsfolk.meets(a,f3.town.levels(p))) none++; chk(none==0,"nothing moves into a settlement with no homes");
   for(int i=0;i<200;i++) f3.town.tick(21f); chk(f3.town.residentsAt(p).isEmpty(),"no residents without housing");
   o.homes=1; int h1=0; for(Townsfolk.Arch a:Townsfolk.ARCHS) if(Townsfolk.meets(a,f3.town.levels(p))) h1++; chk(h1>=5,"homes alone invite simple trades "+h1);
   for(int i=0;i<400;i++) f3.town.tick(21f); ArrayList<Folk.Npc> l=f3.town.residentsAt(p); chk(l.size()==f3.town.cap(p)&&l.size()>=1,"fills up to cap "+l.size()); for(Folk.Npc n:l) chk(Townsfolk.meets(Townsfolk.ABY.get(n.arch),f3.town.levels(p)),"owned resident meets requirements "+n.arch);
   boolean smith=false; for(Folk.Npc n:l) if(n.arch.equals("smith")||n.arch.equals("armorer")||n.arch.equals("banker")) smith=true; chk(!smith,"no smith without forge, no banker without market");
   o.homes=4; o.market=2; o.forge=1; o.workshop=1; o.keep=2; o.sanctum=2; o.barracks=1; o.walls=1; for(int i=0;i<2000;i++) f3.town.tick(21f); l=f3.town.residentsAt(p); chk(l.size()>=8,"a developed settlement hosts many people "+l.size()); HashSet<String> ar=new HashSet<>(); for(Folk.Npc n:l){ chk(ar.add(n.arch),"one of each trade"); }
   boolean adv=false; for(Folk.Npc n:l) if(Townsfolk.ABY.get(n.arch).tier>=2) adv=true; chk(adv,"advanced trades appear");
   // build homes through the game
   g3.gold=100000; g3.mat[1]=g3.mat[2]=500; o.homes=0; int hb=o.homes; chk(g3.buildHomes(p)&&o.homes==hb+1,"buildHomes"); g3.gold=0; chk(!g3.buildHomes(p),"homes need gold");
   // save / load keeps residents and an active resident quest
   g3.gold=100000; Folk.Npc keep=l.get(0); g3.active.level=40; f3.accept(f3.questsOf(keep).get(0)); Game ld=Game.load(g3.save()); chk(ld!=null,"load"); if(ld!=null){ World.Poi lp=ld.findPoi(p.id); ArrayList<Folk.Npc> l2=ld.folk.town.residentsAt(lp); chk(l2.size()==l.size(),"residents persist "+l2.size()+" vs "+l.size()); chk(ld.folk.act.containsKey(f3.questsOf(keep).get(0).id),"resident quest persists"); chk(ld.owned.get(p.id).homes==o.homes,"homes persist"); } }
  System.out.println("FAILS="+f); } }
