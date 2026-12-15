package com.ragsempire;
import java.util.*;
public class GatherTest { static int fails=0; static void chk(boolean ok,String m){ if(!ok){ fails++; System.out.println("FAIL: "+m); } }
  static World.Feature find(Game g,int kind){ for(int cx=-6;cx<=6;cx++) for(int cz=-6;cz<=6;cz++){ World.Feature[] fs=g.world.features(cx,cz); if(fs!=null) for(World.Feature f:fs) if(f!=null&&f.kind==kind&&g.world.walkable(f.x+1.5f,f.z)) return f; } return null; }
  static void run(Game g,float sec){ for(int i=0;i<(int)(sec/0.05f);i++){ g.update(0.05f); g.active.hp=g.active.maxhp; g.units.removeIf(u->u.kind==2); } }
  public static void main(String[] a){
    Game g=Game.newGame(21); g.active.maxhp=g.active.hp=1e6f;
    Set<Integer> kinds=new HashSet<>(); for(int cx=-8;cx<=8;cx++) for(int cz=-8;cz<=8;cz++){ World.Feature[] fs=g.world.features(cx,cz); if(fs!=null) for(World.Feature f:fs) if(f!=null&&Game.harvestable(f.kind)) kinds.add(f.kind); } System.out.println("harvestable kinds near origin: "+kinds); chk(kinds.size()>=3,"few harvestable kinds");
    World.Feature t=find(g,World.K_TREE); if(t==null) t=find(g,World.K_PINE); chk(t!=null,"no tree"); g.active.x=t.x+1.5f; g.active.z=t.z; g.active.y=g.world.height(g.active.x,g.active.z);
    run(g,0.6f); chk(g.gatherTarget!=null,"no gather target near tree"); chk("Chop".equals(g.gatherLabel()),"label "+g.gatherLabel());
    float before=g.mat[1]; g.startGather(); chk(g.gathering,"did not start"); run(g,0.5f); chk(g.gathering&&g.gatherProg>0.2f&&g.mat[1]==before,"mid-gather state");
    run(g,1.2f); chk(!g.gathering&&g.mat[1]>before+4,"no timber after gather: "+before+"->"+g.mat[1]); chk(g.spent.containsKey(Game.fkey(t)),"node not spent"); { int[] dq=g.chunkDirty.poll(); chk(dq!=null&&dq[0]==World.floorDiv(t.x,World.CH)&&dq[1]==World.floorDiv(t.z,World.CH),"no dirty chunk on spend"); g.chunkDirty.clear(); } 
    run(g,0.6f); chk(g.gatherTarget==null||g.gatherTarget!=t,"depleted node still targetable");
    // cancel by moving
    World.Feature r=find(g,World.K_ROCK); if(r!=null){ g.active.x=r.x+0.3f; g.active.z=r.z; run(g,0.6f); chk(g.gatherTarget!=null&&g.gatherLabel().equals("Mine"),"rock target"); float s0=g.mat[2]; g.startGather(); run(g,0.4f); g.active.x+=4f; run(g,1.5f); chk(!g.gathering&&g.mat[2]==s0,"moving did not cancel"); g.active.x-=4f; run(g,0.6f); g.startGather(); run(g,1.5f); chk(g.mat[2]>s0+3,"rock stone"); chk(g.mat[3]>=0,"iron"); }
    // cap respected
    for(int i=0;i<4;i++) g.mat[i]=g.matCap(); World.Feature t2=find(g,World.K_BUSH); if(t2!=null){ g.active.x=t2.x+1.5f; g.active.z=t2.z; run(g,0.6f); g.startGather(); run(g,1.5f); chk(g.mat[0]<=g.matCap()+0.01f,"cap exceeded"); }
    // regrow
    int n0=g.spent.size(); chk(n0>=1,"spent empty"); Game g2=Game.load(g.save()); chk(g2.spent.size()==g.spent.size(),"spent not saved "+g2.spent.size()+" vs "+g.spent.size()); run(g,250f); chk(g.spent.isEmpty()||g.spent.size()<n0,"nodes did not regrow");
    // command mode disables
    g.active.x=t.x+1.5f; g.active.z=t.z; run(g,0.6f); g.command=true; run(g,0.3f); chk(g.gatherTarget==null&&!g.gathering,"gather in command mode"); g.command=false;
    // death cancels
    run(g,0.6f); g.startGather(); g.active.down=true; run(g,0.3f); chk(!g.gathering,"gather while down"); g.active.down=false;
    System.out.println("FAILS="+fails);
  } }
