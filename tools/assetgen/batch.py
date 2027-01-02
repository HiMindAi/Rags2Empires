import os,sys,time,torch
from diffusers import StableDiffusionPipeline, DPMSolverMultistepScheduler
torch.set_num_threads(2)
pipe=StableDiffusionPipeline.from_pretrained('/home/claude/models',torch_dtype=torch.float32,safety_checker=None,requires_safety_checker=False)
pipe.scheduler=DPMSolverMultistepScheduler.from_config(pipe.scheduler.config)
pipe.set_progress_bar_config(disable=True)
ST="fantasy game icon, hand painted, rich colors, dramatic lighting, dark vignette background, centered, detailed"
NEG="text, letters, watermark, blurry, photo, modern, frame, border, ui, multiple"
J=[]  # (name, prompt, w, h, steps)
def add(n,p,w=256,h=256,s=16): J.append((n,p,w,h,s))
add("title_bg","epic medieval fantasy landscape at dusk, ruined castle on a hill, golden sky, misty valley, banners, painterly concept art, no people",640,384,20)
add("panel_dark","dark navy blue worn leather and stone texture, subtle engraved patterns, seamless, flat",384,256,16)
add("panel_parch","aged parchment paper texture, stains, faint ink, flat, seamless",384,256,16)
add("btn_wood","carved dark wood plank texture with iron edges, flat, seamless",384,128,14)
cl={"Urchin":"ragged orphan boy with torn clothes","Squire":"young warrior with sword and shield","Archer":"hooded archer drawing a longbow","Mage":"wizard with glowing fire staff and robes","Rogue":"masked rogue with twin daggers","Paladin":"holy knight in shining armor with glowing hammer","Necromancer":"dark robed necromancer with skull staff and green glow","Berserker":"fierce barbarian with huge axe war paint","Cleric":"priest in white robes with heavy mace and holy light","Ranger":"forest ranger with bow and cloak","Warlock":"warlock with purple hexes and horned staff","Monk":"bald monk with wooden staff in orange robes","Bard":"bard with lute and feathered cap","Knight":"armored knight with lance and plume helmet","Druid":"druid with antlers and nature magic vines","Duelist":"elegant duelist with rapier and cape","Sorcerer":"sorcerer calling lightning in blue robes","Warden":"stalwart warden with spear and round shield","Assassin":"hooded assassin with dagger in shadows","Warlord":"warlord in spiked armor raising a battle standard"}
for k,v in cl.items(): add("cls_"+k.lower(),"portrait of a "+v+", bust portrait")
it={"weapon_sword":"steel longsword","weapon_axe":"battle axe","weapon_mace":"spiked mace","weapon_bow":"wooden longbow","weapon_staff":"magic staff with glowing crystal","slot_helm":"knight helmet","slot_armor":"plate armor chestpiece","slot_boots":"leather boots","slot_ring":"golden ring with red gem","item_potion":"red healing potion bottle","item_gold":"pile of gold coins","item_scroll":"rolled scroll with wax seal"}
for k,v in it.items(): add(k,"a "+v+", single object item icon")
po={"poi_town":"medieval walled town with towers","poi_village":"small medieval village with thatched cottages","poi_camp":"bandit camp with tents and campfire","poi_ruin":"ancient crumbling stone ruins","poi_fort":"stone fortress with banners","poi_keep":"grand royal keep castle with flags"}
for k,v in po.items(): add(k,v+", isometric map icon")
if __name__=='__main__':
    for n,p,w,h,s in J:
        out=f"raw/{n}.png"
        if os.path.exists(out): continue
        t=time.time(); g=torch.Generator().manual_seed(abs(hash(n))%10000)
        im=pipe(p+", "+ST,negative_prompt=NEG,num_inference_steps=s,height=h,width=w,guidance_scale=7.0,generator=g).images[0]
        im.save(out); print(n,round(time.time()-t,1),flush=True)
    print("ALLDONE",flush=True)
