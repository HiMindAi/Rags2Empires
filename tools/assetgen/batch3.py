import os,sys,time,torch
from diffusers import StableDiffusionPipeline, DPMSolverMultistepScheduler
torch.set_num_threads(2)
pipe=StableDiffusionPipeline.from_pretrained('/home/claude/models',torch_dtype=torch.float32,safety_checker=None,requires_safety_checker=False)
pipe.scheduler=DPMSolverMultistepScheduler.from_config(pipe.scheduler.config)
pipe.set_progress_bar_config(disable=True)
NEG="text, letters, watermark, blurry, photo, person, object, frame, border, perspective, horizon, shadow, gradient"
J=[("detail_a","seamless rough stone and packed dirt ground texture, top down, flat even lighting, fine grain, material texture",384,384,24),("detail_b","seamless grass and soil ground texture, top down, flat even lighting, fine detail, material texture",384,384,24),("detail_c","seamless weathered grey stone wall texture, flat even lighting, fine cracks and grain, material texture",384,384,24)]
for n,p,w,h,st in J:
    out=f"raw3/{n}.png"
    if os.path.exists(out): continue
    t=time.time(); g=torch.Generator().manual_seed(11)
    im=pipe(p,negative_prompt=NEG,num_inference_steps=st,height=h,width=w,guidance_scale=7.0,generator=g).images[0]; im.save(out); print(n,round(time.time()-t,1),flush=True)
print("ALLDONE",flush=True)
