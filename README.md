# Voxelyn Food HUD

A mod for the [Voxelyn](https://voxelyn.net) mod loader (Minecraft Java Edition 26.4.1) that shows what food does
before you eat it.

- **On the hunger bar:** the hunger and saturation the food in your hand would restore (flashing), your current
  saturation as an outline, and your exhaustion as a bar behind the icons.
- **On the hearts:** the health that food is expected to restore.
- **In item tooltips:** a food's hunger and saturation as icons.

![The hunger bar and hearts with the overlays, enlarged](screenshots/hud-enlarged.png)

Top row: saturation as a gold outline and exhaustion as the dark band behind the hunger bar. The rows under it hold
a steak, rotten flesh and a golden carrot: the food and health they would restore flash on the bars.
More in [screenshots](screenshots).

## Credit and licence

This is a modified version of **AppleSkin** by squeek502 and contributors
(https://github.com/squeek502/AppleSkin), which is in the public domain under The Unlicense. It is a separate mod:
it is not AppleSkin and AppleSkin's authors don't support it. [NOTICE.md](NOTICE.md) says exactly what was changed
and where the textures come from. This mod is released under the same terms: see [LICENSE](LICENSE).

## Installing

Put `voxelyn-foodhud-<version>.jar` in the pack's `mods` folder.

- It works on the **client alone**, on any server. Without the mod on the server you still get the tooltip, the
  held-food overlays and the saturation outline (using the saturation the game itself sends, which is only updated
  when your health or hunger changes). The exhaustion bar stays hidden, and the health estimate assumes no
  exhaustion and that natural regeneration is on.
- With the mod on the **server too**, the server sends each player their exact saturation and exhaustion and the
  natural regeneration game rule. Players without the mod can still join.

Settings are in the game's Mods menu (and `config/foodhud-client.toml`): each overlay can be turned off, the
tooltip can be limited to while Shift is held, and the flash strength can be changed.

## Differences from AppleSkin

- No API for other mods to change food values or the overlays.
- No JEI or REI integration, and no line on the F3 debug screen.
- English only.

## Building

The mod builds against a checkout of the Voxelyn loader repository (`voxelynDir` in `gradle.properties`).

```powershell
.\gradlew.bat build
```

The jar is written to `build/libs`. The build runs the unit tests: the health estimate ends for any numbers a server
can send, and gives the same answers as before for ordinary ones. `.\gradlew.bat runClient` starts the game with the mod.

## Checking it in the game

`tools/tour.txt` is a script for the loader's dev client: it makes a survival world, wears the player's hunger
down, holds different foods and opens the inventory, taking screenshots at each step. From the loader repository:

```powershell
.\gradlew.bat :loader:runClient -PclientDir=run/foodhud -Pinspector=false -PuiTour=D:\Projects\voxelyn-foodhud\tools\tour.txt -PextraMods=D:\Projects\voxelyn-foodhud\build\libs\voxelyn-foodhud-0.1.1.jar
```

In a new `run/foodhud` folder the game opens on its first-run accessibility screen and the script never starts: run
once, close the game, set `onboardAccessibility:false` and `pauseOnLostFocus:false` in `run/foodhud/options.txt`, and
run again.
