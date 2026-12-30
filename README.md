# GregTech 4 for Minecraft 1.12.2

This is a Minecraft 1.12.2 Forge port of Nukepowered GregTech 4 tag `4.16.44`.

- Mod id: `gregtech_addon`
- License: GPL-3.0

It needs Java 8, Forge 1.12.2, and IC2 Experimental `2.8.222-ex112`. It also runs on CleanroomMC `0.7.21-alpha` (Java 25) with Fugue (`0.25.5`).

## CleanroomMC

- Use Java 25 with CleanroomMC `0.7.21-alpha` and LWJGL `3.4.3`.
- Install Fugue (`+Fugue-0.25.5.jar`). Do not include standalone MixinBooter, since Cleanroom bundles it.
- On macOS, set `enabled=false` in `config/splash.properties` to avoid a deadlock between the Forge splash thread and `SDL_GL_SwapWindow` under `-XstartOnFirstThread`.
- Tested with HadEnoughItems `4.39.1`, NEI `2.4.3`, CraftTweaker2, Forestry, Thermal suite, Railcraft, BuildCraft, AE2, IC2, and EntityCulling (`vintagefix` was excluded on Cleanroom).

Phases 1 through 7 are ported. NEI, CraftTweaker, Forestry, and the Thermal mods have integration notes. Railcraft and the later addons are not finished.
