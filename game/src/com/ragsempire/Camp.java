package com.ragsempire;

/** Campfire: rest anywhere, cook a meal for a lasting buff, and spend time with your companions. */
public final class Camp {
    public static final String[] MEAL={"Hearty Stew","Hunter's Roast","Herbal Broth"};
    public static final String[] MEAL_DESC={"+15% health","+10% damage","+8% kill-heal, +4% dodge"};
    public static final int[] COOK_FOOD={3,4,3};
    public static final float DURATION=120f,MEAL_TIME=900f,RANGE=14f;
    final Game g; public boolean active; public float x,z,t,cd,mealT; public int meal=-1,camps; float pulse,second;
    public Camp(Game g){ this.g=g; }
    public String block(){ if(g.active==null||g.active.dead||g.active.down) return "Nobody to rest"; if(active) return "Already camping"; if(g.delveFloor>0) return "Not in the depths"; if(g.arenaWave>0) return "A tournament is under way"; if(g.active.riding) return "Dismount first"; if(cd>0f) return "The ashes are still warm ("+(int)cd+"s)"; if(!g.calmNow()) return "Not now - enemies are near"; return null; }
    public boolean start(){ if(block()!=null) return false; active=true; x=g.active.x; z=g.active.z; t=DURATION; camps++; second=0f; g.say("You make camp and build a fire."); g.snd(Sfx.BUFF,x,z);
        boolean night=(float)Math.sin(g.dayFrac()*6.2832f-1.2f)<-0.15f; float r=g.rng.nextFloat();
        if(night&&r<0.2f){ g.spawnRaiders(2+g.active.level/6,Math.max(1,g.active.level),"Night raiders creep up on the camp!"); }
        else if(r<(night?0.4f:0.15f)){ visitor(); }
        return true; }
    void visitor(){ int lv=Math.max(1,g.active.level); g.say("A weary traveller joins your fire and shares tales of far-off lands."); g.gainXp(g.active,25L*lv); if(g.rng.nextFloat()<0.4f) g.giveItem(Item.gen(g.rng,lv+1,g.rng.nextInt(5),2)); for(Game.Unit h:g.roster) g.bonds.add(h,4f); }
    public void end(String why){ if(!active) return; active=false; cd=60f; g.say(why); }
    public boolean canCook(int k){ return active&&k>=0&&k<MEAL.length&&g.mat[0]+0.001f>=COOK_FOOD[k]; }
    public boolean cook(int k){ if(!canCook(k)) return false; g.mat[0]=Math.max(0,g.mat[0]-COOK_FOOD[k]); meal=k; mealT=MEAL_TIME; g.say("You cook "+MEAL[k].toLowerCase()+": "+MEAL_DESC[k]+" for "+(int)(MEAL_TIME/60)+" minutes."); g.snd(Sfx.BUFF,x,z); for(Game.Unit h:g.roster) g.bonds.add(h,2f); return true; }
    /** Meal bonus, added to every hero's augment array. */
    public void overlay(Game.Unit u){ if(u.kind!=0||mealT<=0f||meal<0) return; float[] a=u.am==Aug.ZERO?new float[Aug.NA]:u.am; switch(meal){ case 0: a[Aug.A_HP]+=0.15f; break; case 1: a[Aug.A_DMG]+=0.10f; break; default: a[Aug.A_KILLHEAL]+=0.08f; a[Aug.A_DODGE]+=0.04f; } u.am=a; }
    public void tick(float dt){ if(cd>0f) cd-=dt; if(mealT>0f){ mealT-=dt; if(mealT<=0f){ mealT=0f; meal=-1; g.say("The meal's warmth fades."); } }
        if(!active) return; if(g.active==null||g.active.dead){ active=false; return; }
        t-=dt; if(g.dist2xz(g.active.x,g.active.z,x,z)>RANGE*RANGE*2.2f){ end("You leave the fire behind."); return; } if(!g.calmNow()&&g.hostileNear(g.active,22f)){ end("The camp is overrun! You douse the fire."); return; }
        pulse+=dt; if(pulse>=0.5f){ pulse=0f; g.fx(5,x,g.world.height(x,z),z,0f,0f,0.9f,1.1f,0xff8020); }
        second+=dt; if(second>=1f){ second-=1f; for(Game.Unit h:g.roster) if(!h.dead&&!h.down&&h.inWorld&&g.dist2xz(h.x,h.z,x,z)<RANGE*RANGE){ h.hp=Math.min(h.maxhp,h.hp+h.maxhp*0.04f); if(h!=g.active) g.bonds.add(h,0.4f); } }
        if(t<=0f) end("The fire burns down. You feel rested."); }
}
