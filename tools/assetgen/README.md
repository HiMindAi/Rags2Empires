Asset generation: model nota-ai/bk-sdm-tiny (CreativeML OpenRAIL-M, commercial use allowed), fetched with MyTools WebBox get_hf, run on CPU with diffusers.
batch.py / batch2.py write raw images; post.py grades and resizes them into game/art_out, which patch_build.py packs into the APK as assets/art/*.png.
Art.java loads them lazily and every call site falls back to the vector look when an image is missing.
