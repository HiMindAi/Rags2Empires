package com.ragsempire;
import java.util.*;

/** Tavern games: Twenty-One dice (press your luck, with cheating) and arm-wrestling. Each town's house has a limited purse that refills over time. */
public final class Tavern {
    final Game g;
    public Tavern(Game g){ this.g=g; }
    public static final int[] BETS={10,50,200,1000};
    public static final String[] STANCE={"Power","Patience","Feint"};
    final HashMap<String,float[]> purses=new HashMap<>();
    public int mode,stage; // mode 0 menu,1 dice,2 arm; stage 0 betting,1 playing,2 finished
    public int bet,mine,house,oppLv,myWins,oppWins,lastDie,net; public boolean cheated,cheatUsed; public String msg="";
    public int played,won;

    public float purseMax(World.Poi p){ return 150f+60f*(p==null?1:p.level); }
    public float purse(World.Poi p){ if(p==null) return 0f; float max=purseMax(p); float[] a=purses.get(p.id); if(a==null){ a=new float[]{max,g.playTime}; purses.put(p.id,a); } a[0]=Math.min(max,a[0]+(g.playTime-a[1])*max/600f); a[1]=g.playTime; return a[0]; }
    void addPurse(World.Poi p,float d){ purse(p); purses.get(p.id)[0]=Math.max(0f,purses.get(p.id)[0]+d); }
    public String betBlock(World.Poi p,int b){ if(p==null||g.active==null) return "Nobody here"; if(stage==1) return "A game is under way"; if(g.gold<b) return "Not enough gold"; if(b>purse(p)) return "The house cannot cover that"; if(g.hostileNear(g.active,25f)) return "Not with enemies about"; return null; }
    public void reset(){ mode=0; stage=0; msg=""; mine=house=bet=myWins=oppWins=0; cheated=cheatUsed=false; }
    int d6(){ return 1+g.rng.nextInt(6); }
    // ---- dice
    public boolean diceStart(World.Poi p,int b){ if(betBlock(p,b)!=null) return false; g.gold-=b; bet=b; mode=1; stage=1; mine=0; house=0; cheated=false; cheatUsed=false; lastDie=d6(); mine=lastDie; msg="You roll a "+lastDie+". Roll again or hold."; return true; }
    public boolean diceRoll(World.Poi p){ if(mode!=1||stage!=1) return false; lastDie=d6(); mine+=lastDie; if(mine>21){ finish(p,-1,"You rolled a "+lastDie+" and bust on "+mine+"."); } else msg="You roll a "+lastDie+": "+mine+"."; return true; }
    public boolean diceHold(World.Poi p){ if(mode!=1||stage!=1) return false; house=0; int n=0; while(house<18&&n<12){ house+=d6(); n++; }
        if(house>21) finish(p,1,"The house busts on "+house+"! You held "+mine+".");
        else if(mine>house) finish(p,1,"You hold "+mine+" against the house's "+house+".");
        else if(mine==house) finish(p,0,"Both on "+mine+": a push, your stake is returned.");
        else finish(p,-1,"The house makes "+house+" against your "+mine+"."); return true; }
    public float caughtChance(){ int c=g.active.cls; boolean slick=c==4||c==18||c==12||c==15; return Math.max(0.05f,(slick?0.18f:0.4f)-0.015f*g.active.level); }
    public String cheatBlock(){ return mode!=1||stage!=1||cheatUsed||lastDie<=0||mine>21?"No":null; }
    /** swap the last die for a fresh roll, trying for a better one; risky */
    public boolean diceCheat(World.Poi p){ if(cheatBlock()!=null) return false; cheatUsed=true; g.creed.onDishonour("Loaded the dice");
        if(g.rng.nextFloat()<caughtChance()){ g.deed(-0.5f,"Caught loading the dice"); g.floatText(g.active.x,g.active.y+3f,g.active.z,"CAUGHT!",0xff6040); finish(p,-1,"A hand clamps your wrist: loaded dice! You forfeit your stake."); brawl(p); return true; }
        g.deed(-0.1f,"Loaded the dice"); cheated=true; int old=lastDie; mine-=old; int best=old; for(int i=0;i<2;i++) best=Math.max(best,d6()); if(mine+best>21) best=Math.max(1,21-mine); if(best<old&&mine+old<=21) best=old; lastDie=best; mine+=best; msg="A quick hand: your last die becomes a "+best+". You stand on "+mine+"."; return true; }
    void brawl(World.Poi p){ int lv=Math.max(1,p==null?g.active.level:p.level); for(int i=0;i<3;i++){ float a=i*2.1f; Game.Unit u=g.makeFoe(Defs.BANDIT,lv,g.active.x+(float)Math.cos(a)*3f,g.active.z+(float)Math.sin(a)*3f); u.name="Angry Gambler"; g.units.add(u); } g.say("The gamblers leap up: a tavern brawl!"); }
    // ---- arm wrestling
    public float armChance(){ Game.Unit h=g.active; int c=h.cls; float might=(c==7?0.12f:c==13?0.1f:c==5?0.08f:c==1||c==17?0.05f:0f); return Math.max(0.15f,Math.min(0.85f,0.5f+0.035f*(h.level-oppLv)+might+0.0015f*(h.maxhp/10f>50?50:h.maxhp/10f))); }
    public boolean armStart(World.Poi p,int b){ if(betBlock(p,b)!=null) return false; g.gold-=b; bet=b; mode=2; stage=1; oppLv=Math.max(1,(p==null?1:p.level))+1+g.rng.nextInt(4); myWins=oppWins=0; msg="A burly local sits across from you (level "+oppLv+"). Pick a stance."; return true; }
    /** stance 0 power beats 2 feint beats 1 patience beats 0 power */
    public boolean armPush(World.Poi p,int st){ if(mode!=2||stage!=1||st<0||st>2) return false; int os=g.rng.nextInt(3); float pr=armChance(); String how; if(st==os){ how="You lock up evenly"; } else if((st==0&&os==2)||(st==2&&os==1)||(st==1&&os==0)){ pr+=0.25f; how="Your "+STANCE[st]+" beats his "+STANCE[os]; } else { pr-=0.25f; how="His "+STANCE[os]+" beats your "+STANCE[st]; }
        pr=Math.max(0.05f,Math.min(0.95f,pr)); if(g.rng.nextFloat()<pr){ myWins++; msg=how+": the arm moves your way."; } else { oppWins++; msg=how+": the arm slips against you."; }
        if(myWins>=2) finish(p,1,"You slam his hand to the table!"); else if(oppWins>=2) finish(p,-1,"He pins your hand. The crowd laughs."); return true; }
    void finish(World.Poi p,int res,String m){ stage=2; played++; msg=m; if(res>0){ int win=bet; g.gold+=bet*2; addPurse(p,-win); net+=win; won++; msg+="  +"+win+"g."; }
        else if(res==0){ g.gold+=bet; } else { addPurse(p,bet); net-=bet; msg+="  -"+bet+"g."; } }
    public void again(){ stage=0; msg=""; mode=mode; }
}
