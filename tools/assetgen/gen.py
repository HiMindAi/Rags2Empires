import sys,time,torch
from diffusers import StableDiffusionPipeline, DPMSolverMultistepScheduler
torch.set_num_threads(2)
pipe=StableDiffusionPipeline.from_pretrained('/home/claude/models',torch_dtype=torch.float32,safety_checker=None,requires_safety_checker=False)
pipe.scheduler=DPMSolverMultistepScheduler.from_config(pipe.scheduler.config)
def gen(prompt,out,steps=20,size=512,seed=1,neg="blurry, text, watermark, photo, modern"):
    t=time.time(); g=torch.Generator().manual_seed(seed)
    im=pipe(prompt,negative_prompt=neg,num_inference_steps=steps,height=size,width=size,guidance_scale=7.0,generator=g).images[0]
    im.save(out); print(out,round(time.time()-t,1),'s',flush=True)
if __name__=='__main__':
    gen(sys.argv[1],sys.argv[2])
