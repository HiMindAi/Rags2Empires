import com.ragsempire.*; import java.util.*;
public class Soak {
  static int bad=0; static Set<String> seen=new TreeSet<>();
  static void fail(String m){ bad++; if(seen.add(m)&&seen.size()<25) System.out.println("INVARIANT: "+m); }
  static void check(Game g,String ctx){
    if(g.active==null){ fail("active null "+ctx); return; }
    if(g.active.team==null) fail("active has no team "+ctx);
    for(Game.Unit h:g.roster){ if(h.team==null) fail("hero w/o team "+ctx); else if(!h.team.members.contains(h)) fail("hero not in own team list "+ctx); int c=0; for(Game.Team t:g.teams) if(t.members.contains(h)) c++; if(c!=1) fail("hero in "+c+" teams "+ctx); }
    for(Game.Team t:g.teams){ if(t.members.isEmpty()) fail("empty team "+ctx); if(t.leader!=null&&!t.members.contains(t.leader)) fail("leader not member "+ctx); if(Float.isNaN(t.x)||Float.isNaN(t.z)) fail("team NaN "+ctx);
      for(Game.Unit m:t.members){ if(m.team!=t) fail("member.team mismatch "+ctx); if(t.real&&!m.dead&&!m.inWorld) fail("real team member not in world "+ctx); if(!t.real&&m.inWorld) fail("abstract team member in world "+ctx); } }
    for(Game.Unit u:g.units){ if(Float.isNaN(u.x)||Float.isNaN(u.z)||Float.isNaN(u.hp)) fail("unit NaN "+ctx); if(u.kind!=2&&u.kind!=3&&u.team==null&&!u.dead) fail("ally unit without team "+ctx); if(u.kind==0&&!u.inWorld) fail("hero in units but flag false "+ctx); }
    if(!g.active.inWorld&&!g.active.dead) fail("active not in world "+ctx);
    if(g.gold<0) fail("negative gold "+ctx);
    for(Game.Team t:g.teams) for(Game.Unit m:t.members) if(m.undead&&(m.kind!=1||m.beast)) fail("undead wrong kind "+ctx);
    if(g.necro.undeadTotal()<0) fail("neg undead "+ctx);
    Set<Game.Team> ts=new HashSet<>(g.teams); if(!ts.contains(g.active.team)) fail("active team not registered "+ctx);
  }
  public static void main(String[] a) throws Exception {
    long totalSteps=0;
    for(int seed=1;seed<=12;seed++){
      Random r=new Random(seed*977L); Game g=Game.newGame(seed*31L); g.gold=300000;
      World.Poi home=g.world.poiOfRegion(0,0); g.claimByGold(home);
      for(int step=0;step<900;step++){
        int act=r.nextInt(30); Game.Team any=g.teams.get(r.nextInt(g.teams.size()));
        try{
        switch(act){
          case 0: g.command=r.nextBoolean(); break;
          case 1: { World.Poi p=g.world.poiOfRegion(r.nextInt(7)-3,r.nextInt(7)-3); if(p!=null&&p.name!=null) g.orderAttack(any,p); break; }
          case 2: g.orderMove(any,any.x+r.nextInt(300)-150,any.z+r.nextInt(300)-150); break;
          case 3: g.orderHold(any); break;
          case 4: g.orderJoinPlayer(any); break;
          case 5: if(!g.owned.isEmpty()){ World.Poi p=g.findPoi(new ArrayList<>(g.owned.keySet()).get(r.nextInt(g.owned.size()))); g.orderGarrison(any,p);} break;
          case 6: g.takeControl(any); break;
          case 7: g.switchHero(r.nextBoolean()?1:-1); break;
          case 8: if(!g.owned.isEmpty()){ World.Poi p=g.findPoi(new ArrayList<>(g.owned.keySet()).get(r.nextInt(g.owned.size()))); g.recruitTroop(p,1+r.nextInt(3)); } break;
          case 9: if(!g.owned.isEmpty()){ World.Poi p=g.findPoi(new ArrayList<>(g.owned.keySet()).get(r.nextInt(g.owned.size()))); g.formArmy(p);} break;
          case 10: if(g.roster.size()<8){ g.recruit(g.recruitOffers(home)[r.nextInt(3)]); } break;
          case 11: g.assignHero(g.roster.get(r.nextInt(g.roster.size())),any); break;
          case 12: g.heroOwnTeam(g.roster.get(r.nextInt(g.roster.size()))); break;
          case 13: g.splitTeam(any,0.5f); break;
          case 14: if(g.teams.size()>1){ Game.Team b=g.teams.get(r.nextInt(g.teams.size())); if(b!=any) g.mergeTeams(any,b);} break;
          case 15: g.hireSoldier(g.roster.get(r.nextInt(g.roster.size()))); break;
          case 16: { String s=g.save(); Game g2=Game.load(s); if(g2==null){ fail("load returned null"); } else { g=g2; g.gold=Math.max(g.gold,100000); } break; }
          case 17: g.castSkill(g.active,r.nextInt(2)); break;
          case 18: g.restAt(home); break;
          case 19: { World.Poi p=g.world.poiOfRegion(r.nextInt(5)-2,r.nextInt(5)-2); if(p!=null&&p.name!=null) g.claimByGold(p); break; }
          case 20: g.simSpeed=1+r.nextInt(4); break;
          case 21: { Game.Unit h=g.roster.get(r.nextInt(g.roster.size())); Item it=r.nextBoolean()&&!g.inv.isEmpty()?g.inv.get(r.nextInt(g.inv.size())):h.gear[r.nextInt(5)]; if(it!=null){ int k=r.nextInt(5); if(k==3){ int q=r.nextInt(Aug.N); if(!g.augClaimed[q]){ g.augClaimed[q]=true; g.runes.add(q); } g.attachAug(h,q); } else if(k==4){ float[] pp=g.augPos(r.nextInt(Aug.N)); g.active.x=pp[0]; g.active.z=pp[1]; g.active.y=g.world.height(pp[0],pp[1]); if(g.active.team!=null){ g.active.team.x=pp[0]; g.active.team.z=pp[1]; } } else if(k==0) g.reforge(it); else if(k==1) g.imbue(it,1+r.nextInt(3)); else g.salvage(it); } break; }
          case 22: { Game.Unit h=g.roster.get(r.nextInt(g.roster.size())); int[] ps={Trees.R_THRALL,Trees.R_BOND,Trees.R_RITES,Trees.R_BURST,Trees.R_MASS,Trees.R_TIDE,Trees.R_ALTAR,Trees.K_RIP,Trees.K_EDGE,Trees.K_SHIFT,Trees.K_LAST,Trees.K_WARD,Trees.K_SURGE,Trees.K_MIMIC}; for(int q=0;q<3;q++){ int pk=ps[r.nextInt(ps.length)]; h.sk[pk]=1+r.nextInt(Trees.MAX[pk]); } break; }
          case 23: { Game.Unit h=g.roster.get(r.nextInt(g.roster.size())); g.useAbility(h,14+r.nextInt(6)); for(int q=0;q<6;q++) h.abCd[14+q]=0; break; }
          case 24: if(!g.owned.isEmpty()){ World.Poi p=g.findPoi(new ArrayList<>(g.owned.keySet()).get(r.nextInt(g.owned.size()))); if(p!=null){ int k=r.nextInt(4); if(k==0) g.necro.buildAltar(p); else if(k==1) g.necro.convertGarrison(p); else if(k==2) g.necro.convertCitizens(p); else g.necro.riteOfBones(p); } } break;
          case 25: { Game.Unit h=g.roster.get(r.nextInt(g.roster.size())); g.necro.rip(h); g.necro.shift(h); break; }
          case 26: g.necro.witchHunters(); break;
          case 27: g.intrigue.recruit(r.nextInt(Defs.REALM.length)); break;
          case 28: g.intrigue.run(r.nextInt(Defs.REALM.length),r.nextInt(Intrigue.N_OPS)); break;
          case 29: g.gold+=500; break;
          default: break; }
        g.inX=r.nextFloat()-0.5f; g.inZ=r.nextFloat()-0.5f; g.attackHeld=r.nextInt(4)==0;
        int n=40+r.nextInt(120); for(int i=0;i<n;i++){ g.update(0.05f); if((i&15)==0) for(int q=0;q<4;q++) g.mat[q]=Math.max(g.mat[q],200); } totalSteps+=n;
        g.update(0.001f); check(g,"seed"+seed+" step"+step+" act"+act);
        }catch(Throwable t){ fail("EXCEPTION act"+act+": "+t); StackTraceElement[] st=t.getStackTrace(); for(int i=0;i<Math.min(4,st.length);i++) System.out.println("   at "+st[i]); }
      }
      System.out.printf("seed %d done: lvl=%d heroes=%d teams=%d owned=%d gold=%d kills=%d explored=%d%n",seed,g.active.level,g.roster.size(),g.teams.size(),g.ownedCount(),g.gold,g.kills,g.explored.size());
    }
    System.out.println("sim ticks="+totalSteps+" violations="+bad);
  }
}
