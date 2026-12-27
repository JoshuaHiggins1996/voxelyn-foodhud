# Notice

Voxelyn Food HUD is a **modified version of AppleSkin** by squeek502 (Ryan Liptak) and its contributors.

- Original project: AppleSkin, https://github.com/squeek502/AppleSkin
- Version this was made from: branch `26.1-fabric`, commit `3768842` ("Bump version to 3.0.10")
- Original licence: The Unlicense (public domain dedication). The original `LICENSE` file is kept unchanged as
  `LICENSE` in this repository and in the mod jar.

This is a separate mod with its own name and mod id (`foodhud`). It is not AppleSkin, is not made or endorsed by
AppleSkin's authors, and they don't support it: don't report problems with this mod to them.

## What was changed

The mod was rewritten for the Voxelyn mod loader and its API (`net.voxelyn.api`) instead of Fabric:

- No Mixin. The HUD overlays are Voxelyn HUD layers placed before and after vanilla's hunger bar and hearts; the
  tooltip picture is a Voxelyn tooltip picture line; the server sync uses Voxelyn payloads and player tick events.
  The one private vanilla field needed (`FoodData.exhaustionLevel`, read on the server) is opened with an access
  widener.
- New package (`net.voxelyn.foodhud`), class layout, names and comments. The calculations kept from the original are
  the health estimate (`FoodValues.estimatedHealthIncrement`), the overlay drawing rules in `HudOverlays`, and the
  tooltip layout in `FoodTooltip`.
- Settings use Voxelyn's config system and Mods menu instead of Jankson, Cloth Config and Mod Menu, with new
  setting names and descriptions.
- Removed: AppleSkin's API for other mods (`squeek.appleskin.api`, its events and entry point), the JEI and REI
  integrations, the F3 debug screen line, and every translation except a newly written English file.

## Art

`assets/foodhud/textures/icons.png` and `assets/foodhud/textures/gui/sprites/tooltip_hunger_outline.png` are
AppleSkin's own textures, unchanged, from the same repository and under the same public domain dedication. The
other icons drawn (hunger, hearts) are Minecraft's own, taken from the game at run time and not included here.
AppleSkin's logo is not included.
