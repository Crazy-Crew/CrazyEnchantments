### Database Changes
- Added 3 new database types with SQLite replacing Data.yml as the default database type, You can configure this in the config.yml!
  - Postgres
  - MariaDB
  - SQLite (default)

*You will need to migrate using the /crazyenchantments migrate -mt DataBaseMigration command!*

Do not delete your Data.yml!

If you have any issues with migrating, or issues with the new database system. Submit a bug report!

**Changes**
- /crazyenchantments check now sends a message if the player has no valid equipment.
- Fixed aliases not working for sub commands.
- Registered aliases for the base command, so /ce works again!
- %cooldown% which can be used in Still-In-Cooldown in `Messages.yml` or in `GKitz.yml` where `Lore` is for the display item in the menu.
  - This outputs from the option `Cooldown-Format` handled per gkit section in `GKitz.yml`, and defaults to `%day%d, %hour%h, %minute%m, %second%s`
  - You can find an example of how to update your existing files by going to the `examples` directory.
  - Existing configurations should still work, so only do this if you want the extra customization when using PlaceholderAPI while not having to update the `Lore` manually.

**Fixes**
- HellForged not repairing held items, or any item, while the player wore enchanted armor without Angel.
- HellForged only repairing one item at a time when it was on several worn or held items.
- Nursery, Implants and Commander not working on armor worn above an enchanted piece without Angel.
- `Chance-System.Base` in Enchantments.yml being replaced by `Increase`, and `Increase` not being applied.
- Issue where /ce spawn was not working properly at all.
- Messages from Messages.yml were not updating due to invalid paths provided.