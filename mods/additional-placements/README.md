# Additional Placements - Gregstead Port

Part of [Gregstead](https://github.com/mmyllynen/gregstead).

Documentation, downloads, support and contributions are handled by the main Gregstead project.

## Macaw's roof regression (Minecraft 26.3)

The `macaw-heightmaps.gradle` material lists track Roofs 2.3.3 and Paths 1.1.1.
When updating either mod, check its blockstates against the generated
`additionalplacements:macaw_roof_supports` tag. The server repairs saved
heightmaps on chunk load without forcing nearby chunks to load.

Use the regression client from BUILDING.md. The permanent fixture at
(12–18, 175–182, 8–12) was installed once with `roof install` on gregstead.2.
Keep it in place. The first four lanes cover Macaw's roof halves, stacked
slabs and stairs. The remaining lanes are bricks, gravel over slabs and open sky.
The snowy biome patch at (12–15, 176–183, 8–11) supplies snow alongside rain.

Run `server weather rain 600s`, then `server tp GregsteadTest 15.5 176 10.5 0 -90`.
After the weather settles, run `shaders false` and `roof all-off`, then
`shaders true` and `roof all-on`, waiting for Iris after each switch.
Both reports must pass all 35 columns and include rain and snow.
Use `roof toggle` to check removing and replacing the first roof block.
