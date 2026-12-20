# RankedSMP — Paper 1.21.11

A Paper plugin adding three custom netherite swords and a matching resource pack.

## Swords

- **Dash Sword** — sneak + right-click to surge in the direction you face. 45-second cooldown.
- **Strike Sword** — +3 damage on hit; 15% chance to summon real lightning on a player target.
- **Lifestealer** — 20% chance on hit to restore 4 health (2 hearts).

All ability values are configurable in `plugins/RankedSMP/config.yml`.

## Requirements

- Minecraft **1.21.11** server running **Paper** (not vanilla; Spigot compatibility is not guaranteed).
- Java 21.

## Build

From this folder, run:

```bash
gradle build
```

The plugin JAR will be at `build/libs/RankedSMP-1.0.0.jar`.

## Install

1. Copy `build/libs/RankedSMP-1.0.0.jar` into your server's `plugins/` folder.
2. Restart the server.
3. Give yourself a sword using one of these commands (operator by default; tab completion is enabled):
   - `/rankedsmp give <player> dash`
   - `/rankedsmp give <player> strike`
   - `/rankedsmp give <player> lifestealer`
4. Copy the `resource-pack` folder's contents into a ZIP file (the `pack.mcmeta` file must be at the ZIP root), upload it to your resource-pack host, and set that pack as your server resource pack or install it client-side.

The swords still function without the pack, but their custom item artwork will not display. The pack uses the `item_model` component available in modern Minecraft versions and is intended for 1.21.11.

## Notes

- Strike's lightning is a real lightning strike and can damage the target and nearby entities.
- Lifestealer's 2-heart heal is the chosen completion for the cropped screenshot text; change `heal-amount` if you want a different value.

## GitHub build (automatic)

This repository includes a GitHub Actions workflow at `.github/workflows/build.yml`. Push the project to GitHub and the workflow will build the plugin whenever you push to `main`/`master` or manually run it from the Actions tab. Download the `RankedSMP-plugin` artifact from the completed workflow to get the JAR.

### Push this project to GitHub

1. Create a new empty GitHub repository.
2. Upload the contents of this project folder (`build.gradle`, `settings.gradle`, `src/`, `resource-pack/`, and `.github/`) to the repository root.
3. Commit and push to `main`.
4. Open the repository's **Actions** tab, select the build workflow, and download the artifact from a successful run.
