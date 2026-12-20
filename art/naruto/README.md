# Naruto chakra tails

`tail-01.png` through `tail-09.png` are the nine transparent source sprites for the Naruto theme. The launcher loads their packed 3 × 3 atlas at `app/src/main/assets/naruto/tail_atlas.png`. Each atlas cell is 512 pixels wide; rows start at y = 0, 341 and 682 in the 1536 × 1024 image. The nine cells map to the nine moving meshes in `NarutoFireGame.java`.

The images were generated with the built-in image generation tool from this project prompt: "Create exactly nine separate individual fox chakra fire tail sprites in a clean 3 by 3 grid, one tail in each cell, no overlaps, no character, no background, no text. Long flowing curved tapers with distinct S-curves, hooks and tips. Hand-painted anime fantasy fire with dark red-orange outer edges, orange filaments, golden-yellow and near-white strands, ragged flame tongues and tiny sparks. Transparent outside the tails."

The source sprites are kept separate for later replacement or hand editing. Repack them into one atlas before changing the launcher asset. The launcher also uses the existing village and character artwork as separate layers.
