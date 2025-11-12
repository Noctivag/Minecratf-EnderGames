# EnderGames - Next Level Minecraft Plugin

A feature-rich, Ender-themed Battle Royale/Hunger Games style plugin for Minecraft 1.21.10 Paper servers.

## Features

### Core Gameplay
- **Multiple Arenas**: Support for multiple customizable arenas
- **Game States**: WAITING → STARTING → GRACE_PERIOD → ACTIVE → ENDING
- **Smart Matchmaking**: Auto-start countdown when minimum players join
- **Dynamic World Border**: Shrinking border mechanic to force player encounters
- **Spectator Mode**: Eliminated players become spectators

### Ender Theme
- **Enderpearl Mechanics**: Cooldown-based enderpearl usage with configurable damage
- **Teleportation Abilities**: Special teleportation powers with cooldowns
- **Ender Chests**: Special supply chests throughout the arena
- **Dragon Egg Powerups**: Collectible power-ups for special abilities

### Combat & Survival
- **Grace Period**: Configurable grace period at game start (no PvP)
- **Supply Chests**: Three-tier loot system (Basic, Medium, Epic)
- **Auto-Refill**: Chests refill at configured intervals
- **Elimination System**: Automatic player elimination and kill tracking
- **Health & Hunger**: Configurable regeneration and hunger settings

### Administration
- **Full Setup Commands**: Easy arena creation and configuration
- **Multiple Arenas**: Manage multiple arenas simultaneously
- **Live Configuration**: Reload config without restarting
- **Permissions System**: Granular permission control

### Visual Features
- **Custom Scoreboard**: Real-time game statistics
- **Colored Messages**: Fully customizable chat messages
- **Sound Effects**: Immersive sound effects for game events
- **Progress Tracking**: Kill counter and player statistics

## Requirements

- **Minecraft Version**: 1.21.10 (1.21.1)
- **Server Software**: Paper (or Paper-based forks)
- **Java Version**: Java 21 or higher

## Installation

1. Download the latest `EnderGames-1.0.0.jar` from releases
2. Place the JAR file in your server's `plugins/` folder
3. Restart or reload your server
4. Configure the plugin using `/eg` commands

## Quick Start Guide

### 1. Create an Arena

```bash
/eg arena create myarena
```

### 2. Setup the Arena

```bash
# Set the lobby spawn point (where players wait)
/eg setup myarena setlobby

# Add spawn points for players (add as many as you want)
/eg setup myarena addspawn

# Set the center point for world border
/eg setup myarena setcenter

# Set arena boundaries (optional but recommended)
/eg setup myarena addbounds -200 200 -200 200

# Add supply chest locations
/eg setup myarena addchest
```

### 3. Enable the Arena

```bash
/eg arena enable myarena
```

### 4. Join the Game

```bash
/eg join
```

## Commands

### Player Commands
| Command | Description | Permission |
|---------|-------------|------------|
| `/eg join` | Join the game | `endergames.join` |
| `/eg leave` | Leave the game | `endergames.leave` |
| `/eg list` | List all arenas | - |

### Admin Commands
| Command | Description | Permission |
|---------|-------------|------------|
| `/eg arena create <name>` | Create a new arena | `endergames.admin` |
| `/eg arena delete <name>` | Delete an arena | `endergames.admin` |
| `/eg arena enable <name>` | Enable an arena | `endergames.admin` |
| `/eg arena disable <name>` | Disable an arena | `endergames.admin` |
| `/eg setup <arena> setlobby` | Set lobby spawn | `endergames.setup` |
| `/eg setup <arena> addspawn` | Add player spawn | `endergames.setup` |
| `/eg setup <arena> clearspawns` | Clear all spawns | `endergames.setup` |
| `/eg setup <arena> setcenter` | Set border center | `endergames.setup` |
| `/eg setup <arena> addbounds <minX> <maxX> <minZ> <maxZ>` | Set arena bounds | `endergames.setup` |
| `/eg setup <arena> addchest` | Add chest location | `endergames.setup` |
| `/eg reload` | Reload configuration | `endergames.admin` |

## Permissions

```yaml
endergames.admin       # Full admin access
endergames.join        # Join games (default: true)
endergames.leave       # Leave games (default: true)
endergames.setup       # Setup arenas (default: op)
endergames.manage      # Manage games (default: op)
```

## Configuration

The plugin generates two main configuration files:

### config.yml
Main configuration for game settings, ender features, combat rules, rewards, and messages.

### arenas.yml
Stores all arena configurations (automatically managed).

### Key Configuration Options

```yaml
game:
  min-players: 2              # Minimum players to start
  max-players: 24             # Maximum players per game
  countdown-seconds: 30       # Countdown duration
  grace-period-seconds: 15    # Grace period (no PvP)
  game-duration-minutes: 30   # Maximum game duration
  border-shrink-enabled: true # Enable border shrinking
  border-shrink-start-minutes: 10  # When to start shrinking
  border-final-size: 50       # Final border size

ender-features:
  enderpearl-cooldown-seconds: 3    # Enderpearl cooldown
  enderpearl-damage: 0              # Damage from enderpearls
  teleport-ability-enabled: true    # Enable teleport ability
  teleport-cooldown-seconds: 60     # Teleport cooldown

supply-chests:
  enabled: true
  refill-interval-minutes: 5
  tier1-percentage: 60        # 60% basic loot
  tier2-percentage: 30        # 30% medium loot
  tier3-percentage: 10        # 10% epic loot

combat:
  friendly-fire: false
  keep-inventory: false
  natural-regeneration: false
  fall-damage: true
```

## Loot Tiers

### Tier 1 (Basic) - 60% Chance
- Stone Sword
- Bread
- Leather Armor
- Arrows

### Tier 2 (Medium) - 30% Chance
- Iron Sword
- Cooked Beef
- Iron Armor
- Bow & Arrows
- Enderpearls

### Tier 3 (Epic) - 10% Chance
- Diamond Sword
- Golden Apples
- Diamond Armor
- Bow & Arrows
- Multiple Enderpearls
- Enchanted Golden Apple

## Game Flow

1. **WAITING**: Players can join with `/eg join`
2. **STARTING**: Countdown begins when minimum players reached
3. **GRACE_PERIOD**: Players spawn, PvP disabled for 15s (configurable)
4. **ACTIVE**: Full PvP enabled, border begins shrinking after X minutes
5. **ENDING**: Winner announced, rewards distributed, game resets

## Scoreboard

The plugin displays a live scoreboard showing:
- Players alive / total players
- Current game state
- Your kill count
- Game time

## Troubleshooting

### Game won't start
- Ensure minimum players requirement is met
- Check that the arena is enabled: `/eg arena enable <name>`
- Verify arena is fully setup with lobby, spawns, and center point

### Players can't join
- Check if game is already in progress
- Verify arena is enabled and properly configured
- Ensure player has `endergames.join` permission

### Border not working
- Ensure center point is set: `/eg setup <arena> setcenter`
- Check `border-shrink-enabled` in config.yml

### Chests not filling
- Verify chest locations are added: `/eg setup <arena> addchest`
- Check `supply-chests.enabled` in config.yml

## Building from Source

```bash
git clone <repository-url>
cd Minecratf-EnderGames
mvn clean package
```

The compiled JAR will be in `target/EnderGames-1.0.0.jar`

## Support

For issues, feature requests, or contributions, please visit the GitHub repository.

## License

This plugin is open source. Feel free to modify and distribute as needed.

## Credits

Developed for Minecraft 1.21.10 Paper servers.

---

**Enjoy your next-level EnderGames experience!**
