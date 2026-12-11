- Towny Support has been added back now!
- The /gkitz command do not run if the module is not enabled.
- Improved performance by no longer storing the Player object in a map.
- Updated to 26.3

**Fixes**
- Issue where lore was not being added to custom enchant books.
- HellForged not repairing held items, or any item, while the player wore enchanted armor without Angel.
- HellForged only repairing one item at a time when it was on several worn or held items.
- Nursery, Implants and Commander not working on armor worn above an enchanted piece without Angel.
- `Chance-System.Base` in Enchantments.yml being replaced by `Increase`, and `Increase` not being applied.
- `/ce migrate legacy_to_minimessage` only converting Messages.yml, the locale files and the prefix. It now also converts config.yml, Enchantments.yml, Enchantment-Types.yml, GKitz.yml and Tinker.yml, keeps their comments, saves each original as `<file>.legacy-backup` and reloads the plugin.