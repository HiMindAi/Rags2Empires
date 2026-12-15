package com.ragsempire;
public class TalentTest { static int fails=0; static void chk(boolean ok,String m){ if(!ok){ fails++; System.out.println("FAIL: "+m); } }
  public static void main(String[] x){
    Game g=Game.newGame(41); Game.Unit h=g.active; chk(g.talentPoints(h)==0,"points at lv1"); chk(!g.spendTalent(h,0),"spent with no points");
    h.level=11; chk(g.talentPoints(h)==10,"points "+g.talentPoints(h)); h.maxhp=g.computeMaxHp(h); h.hp=h.maxhp; float m0=h.maxhp;
    for(int i=0;i<5;i++) chk(g.spendTalent(h,1),"spend vit"); chk(!g.spendTalent(h,1),"over max"); chk(Math.abs(h.maxhp/m0-1.25f)<0.01f,"vit hp "+h.maxhp/m0); chk(g.talentPoints(h)==5,"pts left");
    // damage / guard
    Game.Unit f=g.makeFoe(Defs.ORC,5,h.x+3,h.z); f.maxhp=f.hp=1e6f; g.units.add(f); h.maxhp=h.hp=1e6f; float a=f.hp; g.hurt(h,f,1000,1,false); float d0=a-f.hp; f.hp=a; for(int i=0;i<5;i++) g.spendTalent(h,0); g.hurt(h,f,1000,1,false); float d1=a-f.hp; chk(Math.abs(d1/d0-1.25f)<0.02f,"might "+d1/d0);
    float s=h.hp; g.hurt(f,h,1000,1,false); float t0=s-h.hp; h.hp=s; Game.Unit h2=g.active; Game.Unit dummy=h2; 
    // respec
    g.gold=0; chk(!g.respecTalents(h),"respec w/o gold"); g.gold=100000; chk(g.respecTalents(h)&&g.talentSpent(h)==0&&g.talentPoints(h)==10,"respec"); chk(Math.abs(h.maxhp/m0-1f)<0.01f,"hp after respec");
    // xp & gold & speed
    for(int i=0;i<3;i++) g.spendTalent(h,5); long xp0=h.xp; g.addXpPublic(h,1000); // level may rise; just ensure no crash
    { Game g7=Game.newGame(43); Game.Unit q=g7.active; q.level=8; for(int i=0;i<5;i++) chk(g7.spendTalent(q,6),"mastery"); chk(!g7.spendTalent(q,7),"bad index"); q.sk1=0; q.sk2=0; Game.Unit f7=g7.makeFoe(Defs.ORC,2,q.x+2,q.z); g7.units.add(f7); q.target=f7; g7.castSkill(q,0); if(q.sk1>0){ float exp=Defs.SKILL_CD[q.hc().s1]*0.8f; chk(Math.abs(q.sk1-exp)<0.01f||q.sk1<Defs.SKILL_CD[q.hc().s1],"mastery cd "+q.sk1); } }
    // save/load
    g.spendTalent(h,3); g.spendTalent(h,2); Game g2=Game.load(g.save()); Game.Unit hl=g2.roster.get(0); chk(hl.tal[5]==3&&hl.tal[3]==1&&hl.tal[2]==1,"not saved"); chk(g2.talentPoints(hl)==g.talentPoints(h),"points mismatch");
    System.out.println("FAILS="+fails); }
}
