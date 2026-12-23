# Cinematics API

library mod for minecraft that makes camera effects easy. shake the camera when boss lands, orbit around him, zoom on something

I made it because I didnt want to write same camera code again in every mod

you can use it in java code as a dependency for your mod, from datapack or just with commands on a server as long as it has the mod installed. If the server has it but player doesnt, they still get a vanilla version (more simple, but it works 90%)

```java
Cinematics.shake(1.2f, 20).play(player);
```

## versions (so far)

-every minecraft version has it's own folder-

| minecraft | loader | folder |
|--|--|--|
| 26.3 | fabric | [cinematicsAPI-26.3-Fabric](cinematicsAPI-26.3-Fabric) |

How its used is explained in the readme from the individual folders in case of differences between versions but should generally be the same.

## whats in it

For now only camera: shake, focus, soft focus, orbit, zoom, roll
More will be added later depending on what I need particularly.


if you find a bug open an issue and write what version you use
