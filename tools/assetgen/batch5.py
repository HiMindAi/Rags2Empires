import os,sys,time,torch
from diffusers import StableDiffusionPipeline, DPMSolverMultistepScheduler
torch.set_num_threads(2)
pipe=StableDiffusionPipeline.from_pretrained('/home/claude/models',torch_dtype=torch.float32,safety_checker=None,requires_safety_checker=False)
pipe.scheduler=DPMSolverMultistepScheduler.from_config(pipe.scheduler.config)
pipe.set_progress_bar_config(disable=True)
NEGT="text, letters, watermark, blurry, person, object, frame, border, perspective, horizon, shadow, gradient, plants in rows"
J=[]  # name,prompt,w,h,steps,neg
def add(n,p,w,h,st,neg): J.append((n,p,w,h,st,neg))
add("bio_grass","extreme close-up of short grass blades and soil, top down, flat even lighting, material texture, seamless",384,384,24,NEGT)
add("bio_sand","extreme close-up of desert sand with fine ripples, top down, flat even lighting, material texture, seamless",384,384,24,NEGT)
add("bio_snow","extreme close-up of packed snow with ice crystals, top down, flat even lighting, material texture, seamless",384,384,24,NEGT)
add("sky_a","dramatic cloudscape, fluffy cumulus clouds in blue sky, wide panorama, no sun, no ground, painterly",512,256,24,"text, ground, trees, buildings, person, frame")
add("sky_b","soft layered stratocumulus clouds across whole sky, wide panorama, no ground, painterly",512,256,24,"text, ground, trees, buildings, person, frame")
NEG="text, letters, watermark, blurry, photo, modern, frame, border, ui, multiple"
ST="fantasy game character portrait, hand painted, dramatic lighting, dark background, centered, detailed"
npc={"alchemist":"alchemist with bubbling flasks","alewife":"cheerful tavern alewife","archmage":"old archmage with long beard and starry robes","armorer":"armorer with leather apron","artificer":"goggled artificer with brass gears","baker":"baker with flour-dusted apron","banker":"stern banker with gold chain","beastmaster":"beastmaster with fur cloak and hawk","beggar":"ragged beggar","brewer":"stout brewer","captain":"town guard captain in steel helmet","cartwright":"cartwright carpenter","chandler":"candle maker","chronicler":"chronicler with quill and book","ferryman":"ferryman with pole and hat","fishmonger":"fishmonger","fletcher":"fletcher with arrows","guildmaster":"guildmaster in rich robes","highpriest":"high priest in golden vestments","hunter":"hunter in green hood","jester":"jester in bright motley","jeweller":"jeweller with loupe","marshal":"grizzled marshal in plate armor","mason":"stonemason","merchant":"traveling merchant","midwife":"kind midwife","miller":"miller","noble":"noble lord in fine clothes","physician":"plague physician","potter":"potter","priest":"village priest","reformed":"reformed bandit","runewright":"runewright with glowing runes","scholar":"scholar with spectacles","scribe":"scribe with ink","sexton":"gravedigger sexton","shepherd":"shepherd with crook","shipmaster":"sea captain with tricorn hat","shipwright":"shipwright","singer":"singer with lute","smith":"blacksmith with hammer","spicer":"spice merchant","tanner":"tanner","techwright":"techwright inventor","trapper":"fur trapper","veteran":"one-eyed veteran soldier","weaver":"weaver","woodcutter":"woodcutter with axe"}
for k,v in npc.items(): add("npc_"+k,"portrait of a medieval "+v+", bust portrait, "+ST,256,256,18,NEG)
if __name__=='__main__':
    for n,p,w,h,st,ng in J:
        out=f"raw5/{n}.png"
        if os.path.exists(out): continue
        t=time.time(); g=torch.Generator().manual_seed(abs(sum(map(ord,n)))*17)
        im=pipe(p,negative_prompt=ng,num_inference_steps=st,height=h,width=w,guidance_scale=7.0,generator=g).images[0]
        im.save(out); print(n,round(time.time()-t,1),flush=True)
    print("ALLDONE",flush=True)
