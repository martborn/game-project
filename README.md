# ITI0301-2025
## Killing the Princess Saving the Dragons
### Game description:

Action-adventure game, 2D online/offline game where players help princesses free their kingdom from dragons.

Objective in the game is to kill the dragons and help the Princess to protect her kingdom.
All gameplay based on missions to kill the dragon and fighting with them. AI will attack upon seeing a player and missions you will get from Princess.

### Keybindings:

W, A, S, D - moving.

Left mouse button - Attack

Q - Drink health potion.

Space - roll

Tab - to see current quest.

L - to see all Quests that you have.

M - to see the whole map

In case of death:

R - to respawn on the map.

M - to leave the game to the Main Screen.

In case of entry video:

Space - skip the video.

Enter - start the game.

### How to Play:
1. Start the game.
2. When the game starts, you will see main screen, press play button.
3. You will spawn on the island.
4. Engage in combat with AI enemies and exploring the world.

## Assets

Game assets (sprites, tilesets, maps, sounds, music, fonts and UI skin) are **not included** in this repository,
because some of them come from third-party packs whose licenses do not allow redistribution.
To run the game, place the assets into the `assets/` folder in the project root (the folder is git-ignored).

## How to start the server and client

### 1. Server:
- Navigate to server/src/main/java/ee.taltech.iti0301.game.server/
- Run ServerLauncher

### 2. Client:
- Navigate to lwjgl3/src/main/java/ee.taltech.iti0301.game.lwjgl3/
- Run Lwjgl3Launcher
- The main menu will be open, we recommend to change resolution in settings, now its hard to change with out it
- Press "Play" to start the game

### 2. Second Client:
- Navigate to the left corner of Intellij IDE
- Click on the "Terminal"
- Click Ctrl + Shift + T The new "Local" console will be created
- Write this command: ./gradlew lwjgl3:run 
NB! Java must be installed!!!
- It creates new game window, like you are playing online

### 3. Communication:
- Now you can see client and server movement updates in consoles.
## -----------------------------------------------------------

### Technologies Used:

- Java 23 - Programming language
- LibGDX 1.13.1 - Game development framework
- KryoNet 2.22.8 - Network communication
- Gradle 8.12.1 - Build automation tool

### Features:

| Feature                 | Description                                |
|-------------------------|--------------------------------------------|
| Multiplayer support     | From 1 - 4 players was tested               |
| AI enemies              | Bots attack players on sight               |
| Health potions          | Players can restore health                 |
| Map with collision detection | 10000x10000 map with working collision|
| In-game menu            | Pause and settings options                 |
| Quest system            | You can complete quests in the world       |
| Open world              | You are free to explore the map            |
| Dialogs with NPC        | Can speak with NPC                         |

### Authors:
- Mart Born
- Märt Kurvet
- Pjotr Gortšakov

This game was created as a team project for the course ITI0301 at TalTech (2025).

### Connecting to a remote server:
By default the client connects to `localhost` (TCP 8081, UDP 8082). To connect to a server running elsewhere, set the host
via the `GAME_SERVER_HOST` environment variable or the `-Dgame.server.host=<host>` JVM option before starting the client.

To run a packaged server:
```
java -cp "lib/*" ee.taltech.iti0301.game.server.ServerLauncher
```
