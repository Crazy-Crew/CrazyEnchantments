### Database Changes
- Added SQLite which replaces Data.yml as the default database type.

If you have issues with the new database system. Submit a bug report!

**Changes**
- /crazyenchantments check now sends a message if the player has no valid equipment.
- Fixed aliases not working for sub commands.
- Registered aliases for the base command, so /ce works again!
- %cooldown% which can be used in Still-In-Cooldown in `Messages.yml` or in `GKitz.yml` where `Lore` is for the display item in the menu.
  - This outputs from the option `Cooldown-Format` handled per gkit section in `GKitz.yml`, and defaults to `%day%d, %hour%h, %minute%m, %second%s`
  - You can find an example of how to update your existing files by going to the `examples` directory.
  - Existing configurations should still work, so only do this if you want the extra customization when using PlaceholderAPI while not having to update the `Lore` manually.
- BlockList.yml has been moved to blocks/blast.yml (and should migrate on startup, and need no extra configuration.)

**Fixes**
- HellForged not repairing held items, or any item, while the player wore enchanted armor without Angel.
- HellForged only repairing one item at a time when it was on several worn or held items.
- Nursery, Implants and Commander not working on armor worn above an enchanted piece without Angel.
- `Chance-System.Base` in Enchantments.yml being replaced by `Increase`, and `Increase` not being applied.
- Issue where /ce spawn was not working properly at all.
- Messages from Messages.yml were not updating due to invalid paths provided.
- Slot Crystal was not applying to the item.
- Enchantment books when dust was applied would stack the lore.
- Creating an inventory using a string instead of a component would lead to the title not being colored.