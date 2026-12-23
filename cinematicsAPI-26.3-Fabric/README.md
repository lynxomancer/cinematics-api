# Cinematics API

library mod for camera effects, for fabric 26.3

it can do shake, focus, soft focus, orbit, zoom and roll

```java
Cinematics.shake(1.2f, 20).play(player);

Cinematics.sequence()
        .then(Cinematics.orbit(boss).hold(80))
        .then(Cinematics.focus(boss).hold(60), Cinematics.zoom(2f).hold(60))
        .thenRun(() -> startFight())
        .skippable()
        .play(player);
```

numbers are in ticks. what is in same `then` plays in same time

## who needs the mod

| server has mod | client has mod | works? | what happens |
|--|--|--|--|
| yes | yes | yes | everything works, camera is smooth |
| yes | no | yes but vanilla | you can still join, you get vanilla version. its more bad but it works |
| no | yes | yes | only effects from your client mods |
| no | no | no | nothing, you dont have the mod |

what you see without the mod (server needs to have it)

| effect | with mod | without mod | why |
|---|:-:|---|---|
| shake | yes | yes | turns your head for real, you can still walk |
| soft focus | yes | yes | same as shake |
| focus | yes | yes | moves your camera, you cant walk until it ends |
| orbit | yes | yes | same as focus |
| zoom | yes | Yes | changes your fov. if FOV Effects is 0% in settings it does nothing |
| roll | yes | NO | vanilla cant do it |

put `.modOnly()` if you dont want the vanilla version

## datapacks and commands

you can make them also in datapack, `data/yourmod/cinematics/whatever.json`

```json
{
  "skippable": true,
  "timeline": [
    { "effect": "focus", "target": "source", "hold": "3s" },
    { "with": true, "effect": "shake", "strength": 0.5, "ease_out": 60 }
  ]
}
```

`with` means it starts togheter with the one before. after that `/cinematics play yourmod:whatever @s <entity>`, or `Cinematics.get("yourmod:whatever").source(boss).play(player)`

there is also demo, `/cinematics play cinematics:demo @s @e[type=pig,limit=1]`

every effect has it's own comand too, for example `/cinematics shake @s 2`

players can make shake and zoom weaker from `/cinematicsclient settings`

## adding it to your mod

its not on any maven for now, so you need to run `gradlew publishToMavenLocal` and after add this. it is neccessary to do it again when the mod updates

```groovy
repositories {
    mavenLocal()
}
dependencies {
    implementation "com.ashalex:cinematics-api:0.1.0"
}
```
