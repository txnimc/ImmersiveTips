# Immersive Tips

![banner](banner.png)

Rich-text tips on the loading, pause and death screens and in item tooltips, crowdsourced and updated without
updating the mod.

*Immersive Tips* is an accessibility mod that makes the game easier for new players. When the game starts, the latest
tips are pulled from [tooltips.json](tooltips.json) in this repository, which reviewers update from suggestions made
with the [Immersive Tips Discord bot](https://discord.gg/WvDQYaKtS5).

![demo](demo.png)

- **Screen tips**: one at a time in the bottom left corner of the loading, connecting, pause and death screens.
- **Item tooltips**: extra lines when you hover over an item.
- Replaces [Tips by DarkhaxDev](https://www.curseforge.com/minecraft/mc-mods/tips): its tip format still works
  (`assets/tipsmod/tips/*.json`) and its default tips are included (can be switched off).
- Client side only.

![demo2](demo2.png)

## Requirements

| | |
|---|---|
| Minecraft | 26.4.1, 26.1.2, 1.21.1 (Fabric, NeoForge), 1.20.1 (Fabric, Forge) |
| Required | [TxniLib](https://modrinth.com/mod/txnilib) 2.0, [Immersive Messages API](https://modrinth.com/mod/immersive-messages-api) 2.0, Fabric API on Fabric |

## For modpack authors

Put tips in a resource pack as `assets/immersivetips/tips/<anything>.json` ([example.json](example.json)): lists named
`immediate`, `high`, `medium` and `low`.

```json
{
  "immediate": [
    {
      "title": "Check Out the Quest Book!",
      "literal": "Quests are accessible from the button in the top left corner of your inventory!",
      "multiplier": 5,
      "duration": 20
    }
  ]
}
```

| field | |
|---|---|
| `title` | the underlined heading, "Tip" when left out |
| `literal` | the text |
| `translate` | a translation key, used instead of `literal` when the language has it |
| `duration` | seconds on screen, 15 when left out |
| `multiplier` | how many times the tip is shown before it never comes back; left out for always. `immediate` tips are shown first and at least once |
| `condition` | read, but not used yet |

`config/immersivetips-client.toml` switches the built-in tips, the remote tips, and the loading, pause and death
screens on and off, and adds or removes screens by class name (`Whitelisted Screens`, `Blacklisted Screens`).

## For developers

```java
CollectTips.register(tips -> tips.createTip("Tip", "Text of the tip").rainbow());
ModifyTip.register(message -> message.shadow(false));   // every tip's ImmersiveMessage
ImmersiveTipsClient.addEnabledScreen(MyLoadingScreen.class);
```

## License

LGPL 2.1, see [LICENSE.md](LICENSE.md). The default tips and their translations are from Tips by DarkhaxDev.
