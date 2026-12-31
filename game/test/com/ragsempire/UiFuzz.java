package com.ragsempire;
import android.graphics.*; import java.lang.reflect.*; import java.util.*;
public class UiFuzz {
 static void fixMerchant(Game g){ if(g.merchant==null||g.merchant.wares==null){ g.spawnMerchant(); for(Game.Ev e:g.events) if(e.type==Game.EV_MERCHANT){ g.merchant=e; for(Game.Ware w:e.wares) w.sold=false; } } }
  static int errors=0; static Set<String> seen=new TreeSet<>();
  static void err(String ctx,Throwable t){ errors++; String k=t.toString()+" @ "+(t.getStackTrace().length>0?t.getStackTrace()[0]:""); if(seen.add(k)){ System.out.println("UI ERROR ["+ctx+"] "+t); StackTraceElement[] st=t.getStackTrace(); for(int i=0;i<Math.min(6,st.length);i++) System.out.println("     at "+st[i]); } }
  static Game richGame(long seed){
    Game g=Game.newGame(seed); g.gold=500000; World.Poi home=g.world.poiOfRegion(0,0); g.claimByGold(home); Random r=new Random(seed);
    for(int i=0;i<3;i++) g.upgrade(home,i); for(int i=0;i<4;i++) g.recruit(g.recruitOffers(home)[i%3]);
    for(int i=0;i<25;i++) g.inv.add(Item.gen(r,1+r.nextInt(40),r.nextInt(5),-1)); for(int i=-3;i<=3;i++)for(int j=-3;j<=3;j++){ World.Poi p=g.world.poiOfRegion(i,j); if(p!=null&&p.name!=null&&!g.isOwned(p)&&r.nextInt(3)==0) g.capture(p,false); }
    for(String id:new ArrayList<>(g.owned.keySet())){ World.Poi p=g.findPoi(id); for(int k=0;k<4;k++) g.recruitTroop(p,1+k%3); }
    for(String id:new ArrayList<>(g.owned.keySet())){ World.Poi p=g.findPoi(id); g.formArmy(p); break; }
    g.heroOwnTeam(g.roster.get(1)); g.revealAround(0,0,600);
    for(int i=0;i<200;i++) g.update(0.05f); return g; }
  public static void main(String[] a) throws Exception {
    HudView.Host host=new HudView.Host(){ public void newGame(){} public void continueGame(){} public boolean hasSave(){ return true; } public void saveNow(){} public void toTitle(){} public void launchAtlas(){} };
    Renderer rend=new Renderer(); android.content.Context ctx=new android.content.Context(); HudView hv=new HudView(ctx,rend,host);
    Field fRegs=HudView.class.getDeclaredField("regs"); fRegs.setAccessible(true); Class<?> regC=Class.forName("com.ragsempire.HudView$Reg"); Field fr=regC.getDeclaredField("r"); fr.setAccessible(true);
    Method mDown=HudView.class.getDeclaredMethod("down",int.class,float.class,float.class); mDown.setAccessible(true); Method mUp=HudView.class.getDeclaredMethod("up",int.class,float.class,float.class,boolean.class); mUp.setAccessible(true);
    Method mMove=HudView.class.getDeclaredMethod("move",int.class,float.class,float.class); mMove.setAccessible(true); Method mOnDraw=HudView.class.getDeclaredMethod("onDraw",Canvas.class); mOnDraw.setAccessible(true);
    Method mOpen=HudView.class.getDeclaredMethod("open",int.class); mOpen.setAccessible(true); Field fHud=Renderer.class.getDeclaredField("hud"); fHud.setAccessible(true);
    Canvas cv=new Canvas(); Random r=new Random(5); long draws=0,clicks=0;
    for(int round=0;round<6;round++){
      Game g=richGame(round+10); for(Game.Unit hh:g.roster){ hh.level=Math.max(hh.level,30); for(int ti=0;ti<Trees.NP;ti++) if(ti%2==0||Trees.isActive(ti)) hh.sk[ti]=1; } hv.game=g; rend.game=g; rend.titleMode=false;
      { World.Poi home=g.world.poiOfRegion(0,0); g.sea.qStage=3; g.sea.hasFlagship=true; g.sea.yards.put(home.id,3); Sea.Ship fl=g.sea.newShip(Sea.FLAG,0,g.active.x+6,g.active.z,0.5f); fl.flag=true; fl.name=g.sea.flagName; fl.maxhp=g.sea.maxHpOf(fl); fl.hp=fl.maxhp*0.8f; g.sea.flagship=fl; g.sea.fleet.add(g.sea.newShip(Sea.COG,0,g.active.x+12,g.active.z,0)); g.sea.fleet.add(g.sea.newShip(Sea.GALLEON,0,g.active.x+18,g.active.z,0)); Sea.Ship en=g.sea.newShip(Sea.BRIG,1,g.active.x+14,g.active.z+6,2f); en.hp=en.maxhp*0.4f; en.lvl=3;
        { for(int q=0;q<8;q++){ g.lore.give(q%2,q%8,1+q); } for(Game.Own ow:g.owned.values()){ ow.sanctum=1+round%3; ow.forge=1+round%2; } for(Game.Unit hh:g.roster){ hh.arc=3+round; hh.eng=4+round; g.lore.equip(hh,g.lore.give(0,round%8,3),-1); g.lore.equip(hh,g.lore.give(0,8,2),-1); g.lore.equip(hh,g.lore.give(1,1,2),-1); g.lore.equip(hh,g.lore.give(1,7,2),-1); } }
        Bases.Camp cc=new Bases.Camp(); cc.id=1; cc.type=round%5; cc.lv=1+round%3; cc.x=g.active.x+30; cc.z=g.active.z; cc.name="Test Camp"; g.bases.camps.add(cc); hv.portPoi=home; hv.campSel=cc; g.bases.attuned.add(home.id); if(g.roster.size()>1&&g.sea.flagship!=null){ g.sea.assign(g.roster.get(1),g.sea.flagship); } hv.crewSel=g.sea.flagship; if(round%2==1){ g.sea.sailing=true; } }
      int[] sizes={1280,640, 2400,1080, 800,360, 1080,2400, 720,1600, 1600,2560, 2560,1600}; int si=round%7; hv.w=sizes[si*2]; hv.h=sizes[si*2+1];
      { g.nemesis.legends.add("Brann Orcbane|13|Orc Warlord"); for(int q=0;q<3;q++){ Game.Unit f0=g.makeFoe(q==0?Defs.WOLF:Defs.ORC,5+q,g.active.x+5,g.active.z); Nemesis.Nem n0=g.nemesis.promote(f0,2,"Aldric"); n0.known=q==1; n0.scarred=q==2; if(q==2) n0.state=Nemesis.SLAIN; } for(int q=0;q<4;q++){ Game.Unit so=g.makeSoldier(1,3,g.active.x,g.active.z); so.vk=Nemesis.RANK_AT[q+1]+1; so.rank=q+1; g.addToTeam(g.active.team,so); } }
      // title first
      hv.game=null; mOpen.invoke(hv,HudView.S_TITLE); hv.game=null; try{ mOnDraw.invoke(hv,cv); mOpen.invoke(hv,HudView.S_HELP); mOnDraw.invoke(hv,cv); }catch(InvocationTargetException e){ err("title",e.getCause()); }
      hv.game=g; mOpen.invoke(hv,HudView.S_NONE);
      // exhaustive: every screen, click every region once
      for(int screen=0;screen<=46;screen++){ if(screen==HudView.S_TITLE||screen==HudView.S_HELP) continue;
        { java.lang.reflect.Field fh=HudView.class.getDeclaredField("hubPoi"); fh.setAccessible(true); fh.set(hv,g.world.poiOfRegion(0,0)); if(screen==HudView.S_BEAST){ World.Poi pp=g.world.poiOfRegion(0,0); if(pp!=null&&pp.id!=null){ g.owned.put(pp.id,new Game.Own()); Game.Own bo=g.owned.get(pp.id); bo.vet=1+round%3; bo.pen=1+round%3; bo.breeder=round%2+1; bo.trainer=1+round%3; g.active.sk[Trees.B_TAME]=1; g.active.sk[Trees.B_BOND]=3; g.active.sk[Trees.B_LORE]=3; g.active.sk[Trees.B_PACK]=2; g.active.sk[Trees.B_VIGOR]=2; g.active.sk[Trees.B_ROAR]=1; g.active.sk[Trees.B_SPIRIT]=1; g.active.x=pp.x; g.active.z=pp.z; for(int q=0;q<6;q++){ Beasts.Rec br=new Beasts.Rec(); br.id=900+q; br.cls=Beasts.TAMEABLE[q%Beasts.TAMEABLE.length]; br.level=3+q; br.name="Fuzz"+q; br.owner=g.active.name; br.female=q%2==0; br.bq=0.1f*q; br.train=q%3; if(q>=3) br.loc=pp.id; g.beasts.list.add(br); } g.beasts.nextId=1000; g.beasts.tick(1f); } } if(screen==HudView.S_FEATS){ for(int q=0;q<Feats.NAME.length;q+=1+round%3) g.feats.done[q]=true; } if(screen==HudView.S_COURT){ g.empire=round%2==0; g.court.cd[round%4]=30f; } if(screen==HudView.S_ALCH){ for(int q=0;q<4;q++) g.alch.stock[q]=q+round%3; g.alch.mightT=30f; g.alch.oil=5; } if(screen==HudView.S_NECRO){ World.Poi pp=g.world.poiOfRegion(0,0); if(pp!=null&&pp.id!=null){ Game.Own no=new Game.Own(); no.altar=round%2; no.troops[1]=3; no.homes=2; no.depop=round*10f; g.owned.put(pp.id,no); } g.active.sk[Trees.R_THRALL]=1; g.active.sk[Trees.R_TIDE]=2; g.active.sk[Trees.R_ALTAR]=1; g.active.sk[Trees.K_RIP]=1; g.active.sk[Trees.K_SHIFT]=1; for(int q=0;q<4;q++){ Necro.Shape sp=new Necro.Shape(); sp.cls=q; sp.level=2+q; sp.boss=q==3; g.necro.shapesOf(g.active).add(sp); } if(round%2==1) g.necro.shift(g.active); g.necro.raiseAt(g.active.team,Defs.ORC,1,3,g.active.x,g.active.z,null); } if(screen==HudView.S_POP){ World.Poi pp=g.world.poiOfRegion(0,0); if(pp!=null&&pp.id!=null){ g.owned.put(pp.id,new Game.Own()); g.owned.get(pp.id).homes=3; g.owned.get(pp.id).market=2; g.folk.town.residentsAt(pp); } } if(screen==HudView.S_FOLK||screen==HudView.S_JOURNAL){ Folk fk=g.folk; Folk.Npc nn=Folk.NPCS.get(round%Folk.NPCS.size()); World.Poi hp=fk.home(nn); fh.set(hv,hp); g.active.level=1+(round*3)%25; if(round%3==0){ for(Folk.Q q:Folk.QUESTS) if(!q.npc.startsWith("@")&&fk.act.size()<5&&fk.acceptBlock(q)==null) fk.accept(q); } if(round%4==1){ for(Folk.Q q:Folk.QUESTS) if(q.prev==null&&q.npc.equals(nn.id)) fk.done.add(q.id); fk.unlocked.add(Folk.HEROES.get(round%8).id); } if(round%5==2){ for(Folk.Active ac:fk.act.values()) for(int i=0;i<ac.prog.length;i++) ac.prog[i]=ac.q.objs[i].n; } if(round%6==3){ for(Folk.Hero hd:Folk.HEROES) if(g.roster.size()<6) fk.join(hd); } } if(screen==HudView.S_WONDER){ World.Poi pw=g.world.poiOfRegion(0,0); Game.Own ow=new Game.Own(); ow.harp=round%2; ow.terra=(round/2)%2; ow.forge=5; ow.sanctum=5; g.owned.put(pw.id,ow); g.active.eng=g.active.arc=(round%3==0)?Lore.SKILL_MAX:3; if(round%4==1) g.world.setTerra(0,0,World.B_SNOW); } if(screen==HudView.S_GAMES){ g.tavern.reset(); g.gold=5000; World.Poi pp=g.world.poiOfRegion(0,0); int md=round%3; if(md==1) g.tavern.diceStart(pp,10); else if(md==2) g.tavern.armStart(pp,10); } }
        synchronized(g){ mOpen.invoke(hv,screen); } 
        // HUD data needed for minimap/bars: publish a plausible one
        Renderer.HudData hd=new Renderer.HudData(); hd.mini=new int[1600]; hd.mw=40;hd.mh=40; hd.mScale=6; hd.miniCx=g.active.x; hd.miniCz=g.active.z; Renderer.Bar b=new Renderer.Bar(); b.x=100;b.y=100;b.frac=0.5f;b.name="Orc";b.level=3; hd.bars.add(b); Renderer.TextP tp=new Renderer.TextP(); tp.x=50;tp.y=50;tp.s="12";tp.color=0xffffff; hd.texts.add(tp); Renderer.Mark mk=new Renderer.Mark(); mk.x=g.active.x+10;mk.y=g.active.z;mk.kind=2;mk.color=0xff0000; hd.marks.add(mk); fHud.set(rend,hd);
        for(int pass=0;pass<2;pass++){
          if(screen==HudView.S_DILEMMA) synchronized(g){ g.dilemma=r.nextInt(Morality.D_COUNT); } if(screen==HudView.S_MERCHANT) synchronized(g){ fixMerchant(g); }
          try{ mOnDraw.invoke(hv,cv); draws++; }catch(InvocationTargetException e){ err("draw screen "+screen,e.getCause()); continue; }
          ArrayList<?> regs=new ArrayList<>((ArrayList<?>)fRegs.get(hv));
          for(Object reg:regs){ RectF rr=(RectF)fr.get(reg); float cx=rr.centerX(),cy=rr.centerY(); if(Float.isNaN(cx)) { err("nan reg",new RuntimeException("NaN region")); continue; }
            try{ int sc=hv.screen; mDown.invoke(hv,1,cx,cy); mUp.invoke(hv,1,cx,cy,false); clicks++; mOnDraw.invoke(hv,cv); draws++; if(r.nextInt(8)==0){ g.update(0.05f); } if(hv.screen!=screen){ synchronized(g){ mOpen.invoke(hv,screen); } } }catch(InvocationTargetException e){ err("click screen "+screen,e.getCause()); synchronized(g){ mOpen.invoke(hv,screen); } } } } }
      // random walk across screens
      for(int step=0;step<4000;step++){
        try{ if(r.nextInt(15)==0){ synchronized(g){ mOpen.invoke(hv,new int[]{0,2,3,4,5,6,7,8,9,11,17,18,19,20,21,22}[r.nextInt(16)]); } }
          if(hv.game==null) hv.game=g; if(hv.screen==HudView.S_DILEMMA) synchronized(g){ g.dilemma=r.nextInt(Morality.D_COUNT); g.align=r.nextInt(201)-100; g.mercyN[r.nextInt(12)]=r.nextInt(5); g.terrorN[r.nextInt(12)]=r.nextInt(5); } if(hv.screen==HudView.S_MERCHANT) synchronized(g){ fixMerchant(g); }
          mOnDraw.invoke(hv,cv); draws++; ArrayList<?> regs=new ArrayList<>((ArrayList<?>)fRegs.get(hv)); int kind=r.nextInt(10);
          if(kind<6&&!regs.isEmpty()){ RectF rr=(RectF)fr.get(regs.get(r.nextInt(regs.size()))); mDown.invoke(hv,1,rr.centerX(),rr.centerY()); mUp.invoke(hv,1,rr.centerX(),rr.centerY(),false); clicks++; }
          else if(kind<8){ float x=r.nextInt(hv.w),y=r.nextInt(hv.h); mDown.invoke(hv,2,x,y); for(int k=0;k<3;k++) mMove.invoke(hv,2,x+r.nextInt(80)-40,y+r.nextInt(120)-60); mUp.invoke(hv,2,x,y,false); }
          else { float x=r.nextInt(hv.w),y=r.nextInt(hv.h); mDown.invoke(hv,3,x,y); mUp.invoke(hv,3,x,y,false); }
          if(hv.game==null){ hv.game=g; }
          synchronized(g){ for(int i=0;i<r.nextInt(30);i++) g.update(0.05f); }
        }catch(InvocationTargetException e){ err("walk step "+step+" screen "+hv.screen,e.getCause()); synchronized(g){ mOpen.invoke(hv,HudView.S_NONE); } }
      }
    }
    System.out.println("draw calls="+draws+" clicks="+clicks+" errors="+errors);
  }
}
