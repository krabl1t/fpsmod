# FPS Overdrive 0.1.0

## Status
| Item | State |
|---|---|
| FrameStats (FPS, lows, percentiles, spikes) | Compiled and tested without Minecraft |
| Gradle project, mixin, HUD, commands, CSV | Written, **never compiled or run** |
| Heap and GC readout | Written, untested |
| CPU, chunk and render workload metrics, config UI | Not started |
| Item/XP orb culling beyond 24 blocks (`/fpso cull`, off by default) | Written, **never compiled or run**. No gain claimed |

Phases 1 and 2 are **not** complete.

## Build
Needs JDK 21, Gradle 9.2+ and internet: `gradle build`. The JAR appears in `build/libs/`.
Install it with Fabric Loader 0.18.1+ and Fabric API. If the build fails, send the full error.

## Use
`/fpso hud`, `/fpso record`, `/fpso stop` (CSV in the game folder, up to 1,000,000 frames).

## Testing the culling
In a test world, make a large pile of dropped items and stand more than 24 blocks away, looking at it.
Record with culling off, then `/fpso cull` and record again from the same spot, soon enough that the items have not despawned (5 minutes).
Distant items and orbs disappear from view while it is on.

## Baseline
Turn VSync off and FPS unlimited. Use the same world, spot, route and settings.
Warm up 2 minutes, record 3 minutes, repeat 3 times with your normal mod set.
The HUD covers the last 10,000 frames; heap is used memory, GC time is as reported by the JVM.

## Test the core
    javac -d out src/main/java/dev/fpsoverdrive/core/*.java test/*.java && java -cp out FrameStatsTest
