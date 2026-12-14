# FAQ and troubleshooting

**A placeholder shows as text (`%gub_…%`).**
- `/gub status`: is the module active? If not, its plugin isn't installed/enabled or the module is off in config.
- Is the placeholder inside quotes in a GameUI expression? GameUI only fills placeholders outside quotes —
  see [Using it in a screen](Using-it-in-a-screen#placeholders).
- `/papi parse me %gub_…%` shows the raw value.

**A placeholder is empty.**
The player isn't online, the plugin hasn't loaded their data yet (right after joining), or the number/id doesn't exist
(e.g. the 5th quest when they have 3). Hide rows with the count placeholder.

**A command does nothing.**
Check that the screen runs it as the player (no `asConsole: true`) and that the player has `gameuibridge.use`.
Most commands also send a message on failure — see [messages](Configuration#messages).

**Do I still need `actions.consoleCommands: true` in GameUI?**
Not for the bridge: every `/gub` action runs as the player. Your own screens may still use console commands for other
things.

**A pet disappears right after summoning.**
Close the screen in the same click (see [MCPets](MCPets)) and make sure the pet's MythicMob isn't a monster on a
peaceful world.

**Does it change the other plugins' configs or data?**
No. It only calls their own API, the same way their menus do.

**Which plugins need no module?**
BankPlus, BetterRTP, MythicCosmetics, PlayerPoints, Vault, LuckPerms…: their own commands and placeholders already work
in GameUI.
