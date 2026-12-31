package com.ragsempire;

/** Campfire: rest anywhere, cook a meal for a lasting buff, and spend time with your companions. */
public final class Camp {
    public static final String[] MEAL={"Hearty Stew","Hunter's Roast","Herbal Broth","Traveller's Bread","Fisherman's Feast","Feast of Kings"};
    public static final String[] MEAL_DESC={"+15% health","+10% damage","+8% kill-heal, +4% dodge","+8% speed, +5% experience","+14% experience, +6% health","+10% damage, +10% health, +6% armor"};
    public static final int[] COOK_FOOD={3,4,3,2,4,8};
    public static final float DURATION=120f,MEAL_TIME=900f,RANGE=14f;
    final Game g; public boolean active; public float x,z,t,cd,mealT; public int meal=-1,camps; float pulse,second,edgeT; public boolean storyUsed,sharpUsed,sparUsed;
    public Camp(Game g){ this.g=g; }
    public String block(){ if(g.active==null||g.active.dead||g.active.down) return "Nobody to rest"; if(active) return "Already camping"; if(g.delveFloor>0) return "Not in the depths"; if(g.arenaWave>0) return "A tournament is under way"; if(g.active.riding) return "Dismount first"; if(cd>0f) return "The ashes are still warm ("+(int)cd+"s)"; if(!g.calmNow()) return "Not now - enemies are near"; return null; }
    public boolean start(){ if(block()!=null) return false; active=true; storyUsed=sharpUsed=sparUsed=false; x=g.active.x; z=g.active.z; t=DURATION; camps++; second=0f; g.say("You make camp and build a fire."); g.snd(Sfx.BUFF,x,z);
        boolean night=(float)Math.sin(g.dayFrac()*6.2832f-1.2f)<-0.15f; float r=g.rng.nextFloat();
        if(night&&r<0.2f){ g.spawnRaiders(2+g.active.level/6,Math.max(1,g.active.level),"Night raiders creep up on the camp!"); }
        else if(r<(night?0.4f:0.15f)){ visitor(); }
        return true; }
    void visitor(){ int lv=Math.max(1,g.active.level); g.say("A weary traveller joins your fire and shares tales of far-off lands."); g.gainXp(g.active,25L*lv); if(g.rng.nextFloat()<0.4f) g.giveItem(Item.gen(g.rng,lv+1,g.rng.nextInt(5),2)); for(Game.Unit h:g.roster) g.bonds.add(h,4f); }
    public void end(String why){ if(!active) return; active=false; cd=60f; g.say(why); }
    public boolean canCook(int k){ return active&&k>=0&&k<MEAL.length&&g.mat[0]+0.001f>=COOK_FOOD[k]; }
    public boolean cook(int k){ if(!canCook(k)) return false; g.mat[0]=Math.max(0,g.mat[0]-COOK_FOOD[k]); meal=k; mealT=MEAL_TIME; g.say("You cook "+MEAL[k].toLowerCase()+": "+MEAL_DESC[k]+" for "+(int)(MEAL_TIME/60)+" minutes."); g.snd(Sfx.BUFF,x,z); for(Game.Unit h:g.roster) g.bonds.add(h,2f); return true; }
    /** Meal bonus, added to every hero's augment array. */
    public void overlay(Game.Unit u){ if(u.kind!=0) return; if(edgeT>0f){ float[] e=u.am==Aug.ZERO?new float[Aug.NA]:u.am; e[Aug.A_DMG]+=0.05f; u.am=e; } if(mealT<=0f||meal<0) return; float[] a=u.am==Aug.ZERO?new float[Aug.NA]:u.am; switch(meal){ case 0: a[Aug.A_HP]+=0.15f; break; case 1: a[Aug.A_DMG]+=0.10f; break; case 2: a[Aug.A_KILLHEAL]+=0.08f; a[Aug.A_DODGE]+=0.04f; break; case 3: a[Aug.A_SPEED]+=0.08f; a[Aug.A_XP]+=0.05f; break; case 4: a[Aug.A_XP]+=0.14f; a[Aug.A_HP]+=0.06f; break; default: a[Aug.A_DMG]+=0.10f; a[Aug.A_HP]+=0.10f; a[Aug.A_ARMOR]+=0.06f; } u.am=a; }
    public boolean canStory(){ return active&&!storyUsed; }
    public boolean story(){ if(!canStory()) return false; storyUsed=true; int lv=Math.max(1,g.active.level); for(Game.Unit h:g.roster) g.bonds.add(h,6f); g.gainXp(g.active,20L*lv); g.say("You trade stories by the fire. Your companions grow closer."); return true; }
    public boolean canSharpen(){ return active&&!sharpUsed&&g.mat[3]+0.001f>=3f; }
    public boolean sharpen(){ if(!canSharpen()) return false; sharpUsed=true; g.mat[3]=Math.max(0f,g.mat[3]-3f); edgeT=300f; g.say("You hone your blades: +5% damage for 5 minutes."); return true; }
    public boolean canSpar(){ return active&&!sparUsed&&g.roster.size()>1; }
    public boolean spar(){ if(!canSpar()) return false; sparUsed=true; int lv=Math.max(1,g.active.level); for(Game.Unit h:g.roster) g.bonds.add(h,9f); g.gainXp(g.active,30L*lv); g.say("A friendly bout by the fire. Bruises, laughter, and a stronger bond."); return true; }
    public void tick(float dt){ if(edgeT>0f) edgeT=Math.max(0f,edgeT-dt); if(cd>0f) cd-=dt; if(mealT>0f){ mealT-=dt; if(mealT<=0f){ mealT=0f; meal=-1; g.say("The meal's warmth fades."); } }
        if(!active) return; if(g.active==null||g.active.dead){ active=false; return; }
        t-=dt; if(g.dist2xz(g.active.x,g.active.z,x,z)>RANGE*RANGE*2.2f){ end("You leave the fire behind."); return; } if(!g.calmNow()&&g.hostileNear(g.active,22f)){ end("The camp is overrun! You douse the fire."); return; }
        pulse+=dt; if(pulse>=0.5f){ pulse=0f; g.fx(5,x,g.world.height(x,z),z,0f,0f,0.9f,1.1f,0xff8020); }
        second+=dt; if(second>=1f){ second-=1f; for(Game.Unit h:g.roster) if(!h.dead&&!h.down&&h.inWorld&&g.dist2xz(h.x,h.z,x,z)<RANGE*RANGE){ h.hp=Math.min(h.maxhp,h.hp+h.maxhp*0.04f); if(h!=g.active) g.bonds.add(h,0.4f); } }
        if(t<=0f) end("The fire burns down. You feel rested."); }
}
