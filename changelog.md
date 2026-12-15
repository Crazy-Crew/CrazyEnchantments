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

**Fixes**
- HellForged not repairing held items, or any item, while the player wore enchanted armor without Angel.
- HellForged only repairing one item at a time when it was on several worn or held items.
- Nursery, Implants and Commander not working on armor worn above an enchanted piece without Angel.
- `Chance-System.Base` in Enchantments.yml being replaced by `Increase`, and `Increase` not being applied.
- Issue where /ce spawn was not working properly at all.
- Messages from Messages.yml were not updating due to invalid paths provided.