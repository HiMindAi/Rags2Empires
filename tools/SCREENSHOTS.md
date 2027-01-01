# Headless HUD screenshots
Draws the real HUD to PNG with an AWT-backed graphics shim (no phone needed).

    # build the AWT shim once (from repo root; game/shim is the normal test shim)
    cp -r game/shim shimv && rm shimv/android/graphics/*.java && cp game/shim_vis/android/graphics/*.java shimv/android/graphics/
    mkdir shim_vis_out && javac -nowarn -d shim_vis_out $(find shimv -name '*.java')
    # compile game + tests as usual (see tools/run_regression.sh), then:
    java -cp shim_vis_out:out:testlib:test com.ragsempire.Shots 1604 720 1.9 /tmp/shots 0 3 4 11
Args: width height density outDir screen-ids (0 = in-game HUD, others are HudView.S_* constants).
