# Changelog

## 2.0.0

- Now for Minecraft 26.3, 26.1.2, 1.21.1 and 1.20.1 (Fabric and NeoForge, Forge on 1.20.1), rebuilt on the new mod template.
- Requires TxniLib 2.0 and Immersive Messages 2.0 (and Fabric API on Fabric, which TxniLib needs). Forge Config API Port, Lombok and (on Forge and NeoForge) Forgified Fabric API are no longer used; the config file is still `config/immersivetips-client.toml`.
- Fixed: the first letter of a remote item tooltip that does not start with a formatting code was dropped.
- Fixed: medium priority tips were weighed by the number of high priority tips, and no tip was shown when the list the dice picked was empty.
- Fixed: a tip that was on screen when the screen closed finished instantly the next time.
- The remote list is downloaded with a timeout, and a failed download is one log line instead of an error.
- For developers: `CollectTips.register(listener)` and `ModifyTip.register(listener)` replace the Fabric events. Tips with translated text are made with `createTranslatedTip(title, key)`; `ImmersiveTip.translate` and the keys of `ImmersiveTips.ItemTooltips` are strings.

## 1.0.2

- Remove unnecessary FFAPI include, fixes crash with neoforge

## 1.0.0

- Initial release
