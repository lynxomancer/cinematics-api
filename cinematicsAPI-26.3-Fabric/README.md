# Cinematics API

library mod for camera effects, for fabric 26.3

it can do shake, focus, soft focus, orbit, zoom, roll and typewriter dialogue

```java
Cinematics.shake(1.2f, 20).play(player);

Cinematics.sequence()
        .then(Cinematics.orbit(boss).hold(80))
        .then(Cinematics.focus(boss).hold(60), Cinematics.zoom(2f).hold(60))
        .thenRun(() -> startFight())
        .skippable()
        .play(player);
```

Numbers are in ticks. What is in same `then` plays in same time. All happen in a sequence.

## who needs the mod:

| server has mod | client has mod | works? | what happens                                                           |
|--|--|--|------------------------------------------------------------------------|
| yes | yes | yes | everything works, camera is smooth                                     |
| yes | no | yes but vanilla | you can still join, you get vanilla version. its more bad but it works |
| no | yes | yes | only effects from your client mods                                     |
| no | no | no | nothing, neither have the mod lol                                      |

what you see without the mod (server needs to have it)

| effect | with mod | without mod | why                                                                                                   |
|---|:-:|-------------|-------------------------------------------------------------------------------------------------------|
| shake | yes | yes         | turns your head for real, you can still walk                                                          |
| soft focus | yes | yes         | same as shake                                                                                         |
| focus | yes | yes         | moves your camera, you cant walk until it ends                                                        |
| orbit | yes | yes         | same as focus                                                                                         |
| zoom | yes | Yes kind of | changes your fov. if FOV Effects is 0% in settings it does nothing                                    |
| roll | yes | NO          | vanilla cant do it lol                                                                                |
| dialogue | yes | yes         | types in the action bar. But longer text scrolls because the vanilla action bar has a character limit |
| dialogue in chat | yes | kinda       | the whole message comes at once, it doesnt type. Vanilla cant change a message after its sent |

put `.modOnly()` if you dont want the vanilla version

## dialogue

```java
Cinematics.dialogue("Who goes there?").play(player);

Cinematics.sequence()
        .then(Cinematics.focus(boss).hold(100), Cinematics.dialogue("You again...").speed(15).pitch(0.7f))
        .then(Cinematics.dialogue("Get out of my cave").voice(Identifier.parse("minecraft:entity.villager.ambient")))
        .play(player);
```

speed is letters per second (25 normaly). it stays until all is typed and 2 more seconds so you can read it, or you put your own `hold`. `.silent()` is for no sound

It can type in the chat too, like a real message. ONLY that player sees it

```java
Cinematics.chat("psst, over here").play(player);
Cinematics.dialogue("Get out of my cave").inChat().play(player);
```

First one is only in chat, second one is on screen AND in chat. In datapack it is `"place": "chat"` or `"place": "both"`

in datapack: `{ "effect": "dialogue", "text": "Who goes there?", "speed": 15, "voice": "...", "pitch": 0.7, "volume": 0.3 }`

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

every effect has it's own comand too, for example `/cinematics shake @s 2` or `/cinematics dialogue @s Hello there` or `/cinematics chat @s Hello there`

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
