import os,sys,time,torch
from diffusers import StableDiffusionPipeline, DPMSolverMultistepScheduler
torch.set_num_threads(2)
pipe=StableDiffusionPipeline.from_pretrained('/home/claude/models',torch_dtype=torch.float32,safety_checker=None,requires_safety_checker=False)
pipe.scheduler=DPMSolverMultistepScheduler.from_config(pipe.scheduler.config)
pipe.set_progress_bar_config(disable=True)
ST="fantasy game icon, hand painted, dramatic lighting, dark background, centered, detailed"
NEG="text, letters, watermark, blurry, photo, modern, frame, border, ui, multiple"
J=[]
def add(n,p,w=256,h=256,st=18,st2=ST): J.append((n,p,w,h,st,st2))
sk=["giant sword sweeping slash with red arc","charging warrior rushing forward with speed lines","glowing blue shield barrier","green healing light with cross and sparkles","volley of arrows raining down","fireball exploding in orange flames","dagger stabbing from shadows with purple mist","skeleton hand rising from ground with green ghostly light","red life force draining into a purple orb","warrior shouting battle cry with banner and gold rays","toxic green poison cloud with skull","blue lightning bolts chaining between targets","fist slamming ground with cracking earth and rocks","golden holy light smiting from heaven with a hammer"]
for i,v in enumerate(sk): add(f"skill_{i}",v+", magic ability icon")
fo={"wolf":"snarling grey wolf","bandit":"rough bandit with scarf and club","goblin":"green goblin with crude dagger","skeleton":"skeleton warrior with rusty sword","orc":"orc brute with axe","troll":"huge troll with club","bear":"angry brown bear","bandit_archer":"hooded bandit archer","dark_mage":"dark mage in black robes with purple magic","wyvern":"winged wyvern dragon","warlord":"spiked armored warlord","wraith":"ghostly wraith with glowing eyes","stone_golem":"stone golem made of boulders","royal_guard":"royal guard in golden armor with halberd","giant_spider":"giant black spider","giant_rat":"giant rat with red eyes","giant_wasp":"giant wasp","wild_bull":"charging wild bull","dire_fox":"dire fox with orange fur","red_deer":"red deer","great_stag":"great stag with huge antlers","wild_aurochs":"wild aurochs with horns","highland_alpaca":"fluffy highland alpaca"}
for k,v in fo.items(): add("foe_"+k,"portrait of "+v+", creature portrait",256,256,18)
bn={"town":"bustling medieval walled town with market and towers","village":"peaceful medieval village with thatched cottages and farm fields","fort":"stone fortress with banners on a hill","camp":"rough bandit camp with tents and campfire at night","ruin":"ancient overgrown stone ruins with mist"}
for k,v in bn.items(): add("banner_"+k,v+", wide landscape painting, painterly concept art, no people",640,256,20,"golden hour light, detailed")
if __name__=='__main__':
    for n,p,w,h,st,s2 in J:
        out=f"raw4/{n}.png"
        if os.path.exists(out): continue
        t=time.time(); g=torch.Generator().manual_seed(abs(sum(map(ord,n)))*31)
        im=pipe(p+", "+s2,negative_prompt=NEG,num_inference_steps=st,height=h,width=w,guidance_scale=7.0,generator=g).images[0]
        im.save(out); print(n,round(time.time()-t,1),flush=True)
    print("ALLDONE",flush=True)
