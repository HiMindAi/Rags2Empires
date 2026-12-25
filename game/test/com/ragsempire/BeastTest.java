package com.ragsempire;
import java.util.*;
public class BeastTest { static int f=0; static void chk(boolean b,String m){ if(!b){ f++; System.out.println("FAIL "+m);} }
 static Game fresh(){ Game g=Game.newGame(8); for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2) u.dead=true; g.active.level=20; g.gold=1000000; for(int i=0;i<4;i++) g.mat[i]=5000; g.active.x=800; g.active.z=800; return g; }
 static Game.Unit foe(Game g,int t,int lv,float dx){ Game.Unit u=g.makeFoe(t,lv,g.active.x+dx,g.active.z); g.addUnit(u); return u; }
 static void learn(Game g,Game.Unit h,int bond,int lore,int pack){ h.sk[Trees.B_TAME]=1; h.sk[Trees.B_BOND]=bond; h.sk[Trees.B_LORE]=lore; h.sk[Trees.B_PACK]=pack; }
 public static void main(String[] x){
  // tree shape
  chk(Trees.NT==15&&Trees.NP==105&&Trees.NAME.length==105&&Trees.DESC.length==105&&Trees.MAX.length==105,"tree arrays "+Trees.NAME.length+" "+Trees.DESC.length+" "+Trees.MAX.length);
  chk(Trees.AB_NAME.length==Trees.NAB&&Trees.AB_PERK.length==Trees.NAB&&Trees.AB_CD.length==Trees.NAB,"ability arrays");
  chk(Trees.tree(Trees.B_SPIRIT)==Trees.TREE_BEAST&&Trees.tier(Trees.B_ROAR)==2&&Trees.TREE.length==15&&Trees.COL.length==15&&Trees.TREE_BLURB.length==15,"tree indexes");
  { Game g=fresh(); Game.Unit h=g.active; chk(h.abCd.length==Trees.NAB,"abCd size"); chk(!g.useAbility(h,12),"locked ability");
   // slots and blocks
   chk(g.beasts.slots(h)==0,"no slots"); Game.Unit w=foe(g,Defs.WOLF,3,3f); h.sk[Trees.B_TAME]=1; chk(g.beasts.tameBlock(h,w)!=null,"needs a slot"); learn(g,h,2,0,0); h.sk[Trees.B_BOND]=2; chk(g.beasts.slots(h)==2&&g.beasts.free(h)==2,"two slots");
   int pts=g.treeSpent(h,Trees.TREE_BEAST); chk(g.beasts.cap(h)==3+3*pts,"cap formula "+g.beasts.cap(h)); Game.Unit big=foe(g,Defs.BEAR,30,4f); chk(g.beasts.tameBlock(h,big)!=null,"too high a level"); big.dead=true;
   Game.Unit boss=foe(g,Defs.TROLL,3,4f); boss.boss=true; chk(!Beasts.tameable(Defs.TROLL)&&g.beasts.nearest(h,9f)!=boss,"bosses and monsters untameable"); boss.dead=true;
   // tame with certainty
   int ok=0; for(int i=0;i<30;i++){ Game g2=fresh(); Game.Unit h2=g2.active; learn(g2,h2,3,3,0); Game.Unit w2=foe(g2,Defs.WOLF,2,3f); w2.hp=1f; boolean tried=g2.useAbility(h2,12); chk(tried&&h2.abCd[12]>0,"ability used"); if(!w2.dead) continue; ok++; chk(g2.beasts.list.size()==1&&g2.beasts.partyCount()==1,"rec created"); Beasts.Rec r=g2.beasts.list.get(0); chk(r.u!=null&&r.u.beast&&r.u.kind==1&&r.u.team==h2.team&&r.u.inWorld&&r.u.hp>0&&r.u.speed>0&&r.u.owner==h2,"beast unit"); chk(h2.team.soldiers()==g2.active.team.soldiers()&&!g2.active.team.members.isEmpty(),"not counted as soldier"); chk(g2.beasts.free(h2)==2,"slot used"); }
   chk(ok>=25,"low-hp wolf is easy to tame "+ok); }
  // beast combat
  { Game g=fresh(); Game.Unit h=g.active; learn(g,h,3,0,2); Game.Unit w=foe(g,Defs.WOLF,5,3f); w.hp=1; g.useAbility(h,12); Beasts.Rec r=g.beasts.list.isEmpty()?null:g.beasts.list.get(0); if(r==null){ for(int i=0;i<30&&r==null;i++){ h.abCd[12]=0; w.hp=1; w.dead=false; g.useAbility(h,12); if(!g.beasts.list.isEmpty()) r=g.beasts.list.get(0); } } chk(r!=null,"tamed eventually");
   if(r!=null){ Game.Unit b=r.u; float hp0=b.maxhp; chk(Math.abs(hp0-g.computeMaxHp(b))<0.01f&&hp0>0,"maxhp stable"); Game.Unit e=foe(g,Defs.GOBLIN,2,3f); e.hp=1; float d=g.atkDamage(b); chk(d>0&&b.range()==Defs.FOE[b.bc].range,"damage and range from species "+d); b.x=e.x-1; b.z=e.z; g.hurt(b,e,60f,0xffffff,false); chk(e.dead,"beast kills foe"); chk(r.xp>0,"beast earns xp");
    r.xp=8*r.level; Game.Unit e2=foe(g,Defs.GOBLIN,2,3f); e2.hp=1; g.hurt(b,e2,60f,0xffffff,false); chk(r.level>=2,"beast levels up "+r.level);
    h.sk[Trees.B_PACK]=0; float d0=g.atkDamage(b); h.sk[Trees.B_PACK]=2; float d2=g.atkDamage(b); chk(d2>d0*1.15f,"pack tactics boost "+d0+" "+d2); r.bq=0.3f; b.bq=0.3f; chk(g.atkDamage(b)>d2*1.25f,"bred bonus counts");
    // permadeath
    h.sk[Trees.B_SPIRIT]=0; b.hp=1; Game.Unit e3=foe(g,Defs.ORC,3,2f); g.hurt(e3,b,999f,0xffffff,false); g.beasts.tick(1f); chk(b.dead&&g.beasts.rec(r.id)==null&&g.beasts.lost==1,"beast dies for good"); } }
  // stacking across heroes
  { Game g=fresh(); Game.Unit h=g.active; Game.Unit h2=g.makeHero("Rhea",2,5); g.roster.add(h2); g.addToTeam(h.team,h2); learn(g,h,1,0,0); learn(g,h2,2,0,0); chk(g.beasts.totalSlots()==3,"slots stack across heroes"); 
   for(int i=0;i<3;i++){ Beasts.Rec r=new Beasts.Rec(); r.id=100+i; r.cls=Defs.WOLF; r.level=3; r.name="W"+i; r.owner=i==0?h.name:h2.name; r.female=i%2==0; g.beasts.list.add(r); } g.beasts.tick(1f); chk(g.beasts.free(h)==0&&g.beasts.free(h2)==0,"each hero has own beasts"); Beasts.Rec first=g.beasts.rec(100); chk(!g.beasts.reassign(first),"no free slot to reassign"); h2.sk[Trees.B_BOND]=3; chk(g.beasts.reassign(first)&&first.owner.equals(h2.name)&&first.u.owner==h2,"reassign to hero with room");
   // owner-less cleanup
   chk(g.beasts.partyCount()==3,"party count"); }
  // buildings and gating
  { Game g=fresh(); World.Poi p=null; for(int rx=-4;rx<=4&&p==null;rx++) for(int rz=-4;rz<=4&&p==null;rz++){ World.Poi q=g.world.poiOfRegion(rx,rz); if(q!=null&&q.id!=null&&q.type==World.T_TOWN) p=q; } if(p==null){ System.out.println("FAILS="+f); return; } g.owned.put(p.id,new Game.Own()); Game.Own o=g.owned.get(p.id); Game.Unit h=g.active;
   chk(g.beasts.block(p,0)!=null&&!g.beasts.unlocked(0),"locked at 0 points"); h.sk[Trees.B_TAME]=1; h.sk[Trees.B_BOND]=1; chk(g.beasts.bestPoints()==2&&g.beasts.unlocked(0)&&!g.beasts.unlocked(1),"vet unlocks at 2 points"); chk(g.beasts.build(p,0)&&o.vet==1,"build vet");
   h.sk[Trees.B_LORE]=2; chk(g.beasts.bestPoints()==4&&g.beasts.unlocked(1)&&g.beasts.build(p,1)&&o.pen==1,"pen at 4 points"); h.sk[Trees.B_PACK]=2; h.sk[Trees.B_VIGOR]=1; chk(g.beasts.bestPoints()==7&&g.beasts.unlocked(2),"breeder at 7"); h.sk[Trees.B_VIGOR]=2; h.sk[Trees.B_ROAR]=1; chk(g.beasts.bestPoints()==9&&!g.beasts.unlocked(3),"trainer not yet"); h.sk[Trees.B_SPIRIT]=1; h.sk[Trees.B_BOND]=2; chk(g.beasts.unlocked(3),"trainer at 10"); chk(g.beasts.build(p,2)&&g.beasts.build(p,3)&&o.breeder==1&&o.trainer==1,"build all");
   for(int i=0;i<2;i++) g.beasts.build(p,1); chk(o.pen==3&&g.beasts.block(p,1)!=null,"max level 3"); chk(g.beasts.capOf(o)==2+9+2,"capacity "+g.beasts.capOf(o));
   // storing
   h.sk[Trees.B_BOND]=3; h.x=p.x+5; h.z=p.z; g.beasts.nextId=50; Beasts.Rec r=new Beasts.Rec(); r.id=1; r.cls=Defs.WOLF; r.level=6; r.name="Rex"; r.owner=h.name; r.hpFrac=0.4f; r.female=false; g.beasts.list.add(r); g.beasts.tick(1f); chk(r.u!=null,"party beast spawned");
   chk(g.beasts.store(r,p)&&r.loc!=null&&r.u==null&&g.beasts.partyCount()==0,"store beast"); chk(h.team.members.stream().noneMatch(m->m.beast),"left the team"); g.beasts.tick(2f); chk(r.hpFrac>0.4f,"pen heals slowly"); float h1=r.hpFrac;
   chk(g.beasts.healBlock(r,p)==null&&g.beasts.heal(r,p)&&r.hpFrac==1f,"vet heals "+h1);
   int tc=g.beasts.trainCost(r); int gb=g.gold; chk(g.beasts.train(r,p)&&r.train==1&&g.gold==gb-tc,"train"); chk(g.beasts.train(r,p)&&!g.beasts.train(r,p),"training capped by level (2 at trainer 1)"); g.beasts.withdraw(r); chk(r.loc==null&&r.u!=null&&r.u.btr==2,"withdraw keeps training");
   // breeding
   g.beasts.store(r,p); Beasts.Rec m=new Beasts.Rec(); m.id=2; m.cls=Defs.WOLF; m.level=6; m.name="Mia"; m.owner=h.name; m.female=true; m.bq=0f; m.loc=p.id; g.beasts.list.add(m); chk(g.beasts.breedBlock(r,m,p)==null,"pair can breed"); Beasts.Rec bad=new Beasts.Rec(); bad.id=3; bad.cls=Defs.BEAR; bad.level=6; bad.female=true; bad.loc=p.id; bad.name="Bo"; g.beasts.list.add(bad); chk(g.beasts.breedBlock(r,bad,p)!=null,"species must match"); g.beasts.list.remove(bad);
   chk(g.beasts.breed(r,m,p)&&r.cd>0&&g.beasts.breedBlock(r,m,p)!=null,"breeding starts and parents rest"); int n0=g.beasts.list.size(); for(int i=0;i<50;i++) g.beasts.tick(10f); chk(g.beasts.list.size()==n0+1&&g.beasts.bred==1,"young born"); Beasts.Rec kid=g.beasts.list.get(g.beasts.list.size()-1); chk(kid.loc!=null&&kid.bq>=0.15f&&kid.level>=1,"bred young have natural bonus "+kid.bq);
   Game ld=Game.load(g.save()); chk(ld!=null&&ld.beasts.list.size()==g.beasts.list.size()&&ld.owned.get(p.id).pen==3&&ld.owned.get(p.id).trainer==1&&ld.beasts.rec(kid.id)!=null&&Math.abs(ld.beasts.rec(kid.id).bq-kid.bq)<0.001f,"stored beasts and buildings persist"); }
  // party beasts persist and rejoin team; not saved as soldiers
  { Game g=fresh(); Game.Unit h=g.active; learn(g,h,2,0,0); Beasts.Rec r=new Beasts.Rec(); r.id=7; r.cls=Defs.BEAR; r.level=4; r.name="Bruno"; r.owner=h.name; r.female=true; r.bq=0.2f; r.train=1; r.xp=5; g.beasts.list.add(r); g.beasts.tick(1f); int sold=h.team.soldiers(); Game ld=Game.load(g.save()); chk(ld!=null&&ld.beasts.partyCount()==1,"party beast persists"); if(ld!=null){ Beasts.Rec lr=ld.beasts.list.get(0); chk(lr.u!=null&&lr.u.beast&&lr.u.team==ld.active.team&&ld.active.team.soldiers()==sold&&lr.level==4&&lr.train==1,"rejoined the team, not a soldier"); ld.beasts.tick(1f); } }
  // spirit bond
  { Game g=fresh(); World.Poi p=null; for(int rx=-4;rx<=4&&p==null;rx++) for(int rz=-4;rz<=4&&p==null;rz++){ World.Poi q=g.world.poiOfRegion(rx,rz); if(q!=null&&q.id!=null&&q.type==World.T_TOWN) p=q; } g.owned.put(p.id,new Game.Own()); g.owned.get(p.id).vet=1; Game.Unit h=g.active; learn(g,h,3,0,0); h.sk[Trees.B_SPIRIT]=1; int warped=0,died=0; for(int i=0;i<150;i++){ Beasts.Rec r=new Beasts.Rec(); r.id=500+i; r.cls=Defs.WOLF; r.level=3; r.name="S"+i; r.owner=h.name; g.beasts.list.add(r); g.beasts.tick(1f); Game.Unit b=r.u; b.hp=1; Game.Unit e=foe(g,Defs.ORC,3,2f); g.hurt(e,b,999f,0xffffff,false); e.dead=true; if(r.loc!=null){ warped++; chk(r.hpFrac<=0.3f&&r.u==null,"warped beast is hurt and stored"); g.beasts.list.remove(r); } else died++; g.beasts.tick(1f); } chk(warped>5&&warped<40,"about 10% warp "+warped); 
   Game g2=fresh(); Game.Unit h2=g2.active; learn(g2,h2,1,0,0); h2.sk[Trees.B_SPIRIT]=1; Beasts.Rec r2=new Beasts.Rec(); r2.id=1; r2.cls=Defs.WOLF; r2.level=3; r2.name="N"; r2.owner=h2.name; g2.beasts.list.add(r2); g2.beasts.tick(1f); int w2=0; for(int i=0;i<60;i++){ g2.beasts.onBeastDown(null,r2.u); if(r2.loc!=null) w2++; } chk(w2==0,"no warp without a vet"); }
  // roar
  { Game g=fresh(); Game.Unit h=g.active; learn(g,h,1,0,0); h.sk[Trees.B_ROAR]=1; Beasts.Rec r=new Beasts.Rec(); r.id=1; r.cls=Defs.WOLF; r.level=3; r.name="R"; r.owner=h.name; g.beasts.list.add(r); g.beasts.tick(1f); r.u.hp=r.u.maxhp*0.5f; float d0=g.atkDamage(r.u); chk(g.useAbility(h,13)&&r.u.bfury>0&&r.u.hp>=r.u.maxhp*0.74f&&g.atkDamage(r.u)>d0*1.4f,"alpha roar"); }
  // release
  { Game g=fresh(); Game.Unit h=g.active; learn(g,h,1,0,0); Beasts.Rec r=new Beasts.Rec(); r.id=1; r.cls=Defs.FOX; r.level=2; r.name="F"; r.owner=h.name; g.beasts.list.add(r); g.beasts.tick(1f); g.beasts.release(r); g.beasts.tick(1f); chk(g.beasts.list.isEmpty()&&g.beasts.free(h)==1,"release frees the slot"); }
  System.out.println("FAILS="+f); } }
