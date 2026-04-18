# Space Invaders 2026

## Team
- Kripa Paudel
- Sajja Regmi

## Project Overview
An enhanced Space Invaders game built on top of the original codebase.
Adds a full menu bar, multiple game modes, threading architecture,
power-ups, shields, high scores, and exception handling.

## Features

### Game Modes
- Classic mode: vertical-falling invaders, no lives, no enemy fire
- Clusters mode: wave-based with difficulty, lives, power-ups, shields

### Menu Bar
- Shooter Image menu: 4 pre-defined images plus custom file or URL input
- Invader Image menu: 4 pre-defined images plus custom file or URL input
- Bullet Type menu: Triangle, Laser, Orb plus custom image input
- Audio menu: 3 background music tracks plus custom file or URL plus volume control
- Features menu: toggle power-ups
- High Scores menu: view and reset saved high scores
- About menu: game guide and keyboard shortcuts

### Threading Architecture
- ActorUpdate-Thread: position updates, firing, wave and vertical spawn at 50 Hz
- EntityCollision-Thread: bullets vs invaders and shooter at 60 Hz
- StructureCollision-Thread: shields, power-ups, score submission at 30 Hz
- UIEvent-Thread: explosions, screen shake, banners at 33 Hz
- BGM-Thread: background music loop on dedicated daemon thread
- Race condition between AWT-EventQueue-0 and game threads fixed using
  ReadWriteLock, volatile variables, and CopyOnWriteArrayList

### Exception Handling
- Non-existent or non-image files and URLs for shooter and invader images
- Non-music files or invalid streaming URLs for audio
- High score save and load I/O failures
- All exceptions handled with typed GameExceptions and user dialogs

## Directory Structure

src/spaceinvaders/
  core/           - GameState, GameCalculator, threading, input
  core/render/    - GameRenderer, EffectsRenderer, UIRenderer, MenuRenderer
  core/systems/   - One class per game system following SRP
  entities/       - Entity, Bullet, Invader, Shield, PowerUp, Explosion
  menu/           - GameMenuBar and all JMenu subclasses
  util/           - SoundManager, SpaceFont, HighScoreManager, GameExceptions
  resources/      - Images, Fonts, BGMusic

## Branch Structure

Kripa Paudel:
- feature/sound: SoundManager and audio resources
- feature/resources: Image and font resources
- feature/menu-screens: Menu screen interface and screen classes
- feature/systems: Game systems and collision handlers
- feature/core: GameState, renderers, and core logic
- feature/polish: Final polish, README, gitignore, smoke tests

Sajja Regmi:
- refactor: Entity classes, GameState, core package structure
- Renderer: GameRenderer
- Font: SpaceFont and Nasalization font integration
- Exceptions: Typed exception handlers for all menus
- feature/polish: Menu bar, game menus, threading, spawn systems

## Building

find src -name "*.java" > sources.txt
javac -d bin @sources.txt

## Running

java -cp "bin:src" spaceinvaders.Main

## Controls

- Arrow keys: move shooter left and right
- Space: shoot, hold for continuous fire
- P or Escape: pause
- Mouse: navigate menus
