# Do not go out.

Minecraft **1.12.2 Forge** horror/survival mod.

Night is truly pitch black, and light is a protected zone.

## What it does

- **True darkness** - night sky light counts as zero, so going outside at night (or
  into an unlit cave) leaves you in near-total blackness.
- **Light is safety** - hostile mobs avoid lit areas, burn when the light level is
  above 6 and die instantly at light 15. Damage is 4 hearts per second at light 7 and
  scales with brightness.
- **AI override** - a hostile mob in the light loses its target, its path and its
  movement input, and gets pushed away from the light source every tick.
- **Cold light does not count** - sea lanterns, redstone lamps, end portals, end
  gateways and nether portals do not protect or burn. Torches, fire, lava, glowstone
  and everything else still do.
- **Gloom** - standing in total (or near total) darkness starts a hidden timer:
  - 13 s: voices
  - 18 s: your view stretches and ritual noises begin
  - 1 min 13 s: the **Soul** manifests at your exact position and attacks violently.
    It cannot be hurt by normal weapons - reach a lit area and it dissolves.

## Commands

- `/dngo soul` - summon the Soul at your position
- `/dngo gloom [seconds]` - fast-forward the gloom clock
- `/dngo light` - print the visual and safe light at your eyes

## Config

`config/donotgoout.json` is generated on first launch: darkness strength,
thresholds, damage, gloom timings, and the list of exempt light blocks.

## Build

CI only: `.github/workflows/build.yml` builds `1.12.2-forge/` on GitHub Actions.
The jar lands in `1.12.2-forge/build/libs/donotgoout-1.12.2-forge-1.0.0.jar`.
