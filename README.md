# TpRequest for Hytale

Player-to-player teleport requests with accept/deny flow.

## Commands

| Command | Description |
|---------|-------------|
| `/tpa <player>` | Request to teleport TO another player |
| `/tpahere <player>` | Request another player to teleport TO YOU |
| `/tpaccept` | Accept the pending teleport request |
| `/tpdeny` | Deny the pending teleport request |
| `/tpback` | Return to your location before the last teleport |

## Features
- **60-second expiry** — requests auto-expire if not answered
- **Two-way requests** — both `/tpa` (you go to them) and `/tpahere` (they come to you)
- **Back command** — `/tpback` saves your pre-teleport location; can toggle back and forth
- **Auto-cleanup** — expired requests purged every 30 seconds
- **Online check** — notifies if the requester went offline before acceptance
