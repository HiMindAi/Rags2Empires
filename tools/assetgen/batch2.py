import os,sys,time,torch
from diffusers import StableDiffusionPipeline, DPMSolverMultistepScheduler
torch.set_num_threads(2)
pipe=StableDiffusionPipeline.from_pretrained('/home/claude/models',torch_dtype=torch.float32,safety_checker=None,requires_safety_checker=False)
pipe.scheduler=DPMSolverMultistepScheduler.from_config(pipe.scheduler.config)
pipe.set_progress_bar_config(disable=True)
ST="single object centered on plain black background, detailed fantasy painting, soft rim lighting, high detail, game item"
NEG="text, letters, watermark, blurry, photo, modern, frame, border, ui, multiple objects, hands, person, face"
J=[]
def add(n,p,w=320,h=320,s=22): J.append((n,p,w,h,s))
it={"weapon_sword":"steel longsword with crossguard","weapon_axe":"double bladed battle axe","weapon_mace":"spiked iron mace","weapon_spear":"long wooden spear with steel tip","weapon_dagger":"curved dagger","weapon_bow":"wooden longbow with string","weapon_staff":"wizard staff with glowing crystal","slot_helm":"steel knight helmet","slot_armor":"steel plate breastplate","slot_boots":"pair of leather boots","slot_ring":"gold ring with ruby","item_potion":"red potion in glass flask","item_gold":"pile of gold coins","item_scroll":"rolled parchment scroll"}
for k,v in it.items():
    for sd in (1,2): add(f"{k}__{sd}","a "+v)
if __name__=='__main__':
    for n,p,w,h,st in J:
        out=f"raw2/{n}.png"
        if os.path.exists(out): continue
        t=time.time(); g=torch.Generator().manual_seed(int(n[-1])*7919)
        im=pipe(p+", "+ST,negative_prompt=NEG,num_inference_steps=st,height=h,width=w,guidance_scale=7.5,generator=g).images[0]
        im.save(out); print(n,round(time.time()-t,1),flush=True)
    print("ALLDONE",flush=True)
