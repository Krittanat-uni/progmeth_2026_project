# Graph Game

A JavaFX puzzle game for the Programming Methodology final project (2026). The player types a mathematical formula f(x) and fires a laser that is drawn as the graph of that formula. The goal is to shape the curve so it passes through every **target**, avoids every **obstacle**, and uses **portals** where a stage requires them. There are 10 stages, from a simple straight line to sine waves combined with portals and moving targets.

## Table of Contents

1. [How to Run](#how-to-run)
2. [How to Play](#how-to-play)
3. [Formula Syntax](#formula-syntax)
4. [Game Objects](#game-objects)
5. [Stage Guide](#stage-guide)
6. [Program Design](#program-design)
7. [UML Class Diagram](#uml-class-diagram)
8. [Class Reference](#class-reference)
9. [Testing](#testing)
10. [Javadoc](#javadoc)

## How to Run

The game needs a JDK with JavaFX (`javafx.controls` and `javafx.media`). The entry point is `graphgame.Launcher`.

```bash
java --module-path <path-to-javafx-lib> \
     --add-modules javafx.controls,javafx.media \
     -cp Progmeth_final_project-1_0-SNAPSHOT.jar graphgame.Launcher
```

Or open the project in an IDE (for example IntelliJ IDEA) and run `Launcher`.

## How to Play

| Control | What it does |
|---|---|
| Hint / status label | Shows the hint for the current stage and messages such as crash, miss or cleared. |
| Stage selector (drop-down) | Jump to any stage. |
| `f(x) =` text field | Type the formula. Default: `0.5*x + 1`. |
| **FIRE LASER** | Parses the formula and fires the laser. |
| **Reset** | Clears the laser and restores the current stage. |
| **Next Stage >>** | Disabled until every target is hit, then loads the next stage. |

1. Read the hint for the stage.
2. Type a formula and press **FIRE LASER**. The beam is drawn from the left edge (x = -10) to the right edge (x = 10).
3. The beam reacts to what it touches:
   - **Target:** marked as hit and a sound plays.
   - **Obstacle:** the beam crashes and the screen shakes. Adjust the formula and try again.
   - **Entry portal (orange):** the beam is teleported to the linked exit portal (blue) and continues from there.
4. If the beam finishes with targets missed, tweak the formula and fire again, or press **Reset**.
5. When all targets are hit, the stage is cleared and **Next Stage >>** is enabled. Clearing stage 10 wins the game.

## Formula Syntax

| Element | Supported |
|---|---|
| Variable | `x` |
| Numbers | integers and decimals, e.g. `2`, `1.5` |
| Operators | `+` `-` `*` `/` `^` (power) and unary `+` / `-` |
| Parentheses | `( )` |
| Functions | `sqrt`, `sin`, `cos`, `tan`, `abs` (trigonometry in radians) |

- Spaces are ignored and input is case-insensitive.
- Write multiplication explicitly: `2*sin(x)`, not `2sin(x)`.
- An empty formula, a missing `)`, an unknown function or an unexpected character shows an error and nothing is fired.
- Points where the result is NaN or infinite (for example `sqrt` of a negative number, or `1/x` at 0) are not drawn.

Examples: `0.5*x + 1`, `0.2*x^2 - 2`, `abs(x + 3) - 4`, `2.5*cos(x)`, `6/x`, `2*sqrt(x + 7) - 4`.

## Game Objects

| Object | Appearance | Behaviour |
|---|---|---|
| **Target** | gold circle (green when hit), radius 0.45 | Must be passed through. The stage is cleared when all targets are hit. |
| **Moving Target** | blue circle (green when hit) | A target that oscillates vertically (`y = baseY + amplitude * sin(t * speed)`). Time your shot. It freezes once hit. |
| **Obstacle** | red circle, radius set per stage | Touching it ends the shot. |
| **Portal** | rotating ring, radius 0.5 | The orange entry portal teleports the beam to its linked blue exit portal. |

## Stage Guide

| Stage | Theme | Formula family | Solution used in testing |
|---|---|---|---|
| 1 | Straight line | `m*x + c` | `0.5*x + 1` |
| 2 | Curve under the obstacle | `a*x^2 + c` | `0.2*x^2 - 2` |
| 3 | Portals | line into orange (-2, 1), warp to blue (2, -3) | `0.5*x + 2` |
| 4 | Portals + moving target | parabola into orange (-1, -2.8), blue (2, 1) | `0.2*x^2 - 3` |
| 5 | V-warp | `abs(x + 3) + c` into orange (-1, -2) | `abs(x + 3) - 4` |
| 6 | Wave gauntlet | `a*cos(x)` with moving gatekeepers | `2.5*cos(x)` |
| 7 | Cubic warp | `a*x^3 + b*x` into origin portal | `0.1*x^3 - 1.2*x` |
| 8 | Quadrant split | `k/x` with moving targets | `6/x` |
| 9 | Domain launch | `a*sqrt(x + 7) + c` plus portal | `2*sqrt(x + 7) - 4` |
| 10 | Final boss | `2*sin(x)` into origin portal, warp up | `2*sin(x)` |

## Program Design

```
graphgame
├── Launcher                 entry point
├── MainApp                  JavaFX UI, game loop, laser, rendering, sound
├── game
│   └── LevelManager         builds the 10 stages, win condition, hints
├── math
│   ├── MathFunction         interface: double evaluate(double x)
│   ├── ExpressionParser     text -> MathFunction (recursive descent)
│   └── CoordinateMapper     math coordinates -> screen pixels
└── model
    ├── Collidable           interface: checkCollision(x, y)
    ├── GridEntity           abstract base: position, radius, collision
    ├── Target
    │   └── MovingTarget
    ├── Obstacle
    └── Portal
```

### Object-oriented concepts

- **Interfaces / abstraction:** `Collidable` and `MathFunction` define behaviour without fixing an implementation. `GridEntity` is an abstract class with an abstract `render` method.
- **Inheritance:** `Target`, `Obstacle` and `Portal` extend `GridEntity`; `MovingTarget` extends `Target`; `MainApp` extends `javafx.application.Application`.
- **Polymorphism:** `LevelManager` and `MainApp` hold a `List<GridEntity>` and call `update()`, `render()` and `checkCollision()` without knowing the concrete type. `areAllTargetsHit()` uses `instanceof Target`, which also matches `MovingTarget`.
- **Encapsulation / access modifiers:** fields are `private` or `protected` and exposed through getters and setters such as `isHit()` and `setTriggered()`.
- **Math operations:** `ExpressionParser` parses `+ - * / ^`, parentheses and functions with correct precedence. `GridEntity` uses `Math.hypot` for circle collision, `MovingTarget` uses `Math.sin` for motion, and `CoordinateMapper` flips the y-axis.
- **Game loop:** an `AnimationTimer` calls `update(dt)` and `render()` every frame. While firing, the laser advances along x from -10 to 10, evaluates y = f(x), records the trail and tests every entity.

## UML Class Diagram

![UML class diagram](docs/UML.png)

## Class Reference

### graphgame

| Class | Member | Description |
|---|---|---|
| `Launcher` | `main(String[])` | Program entry point; calls `MainApp.main`. |
| `MainApp` | `start(Stage)` | Builds the window and starts the game loop. |
| | `fireLaser()` | Parses the formula and starts the laser. |
| | `resetCurrentLevel()` | Restores the stage and clears the laser. |
| | `update(double)` / `render(GraphicsContext)` | Per-frame logic and drawing. |
| | `drawLaserPath(GraphicsContext)` | Draws the laser trail. |
| | `loadSounds()` / `playHitSound()` | Pooled `MediaPlayer`s for the hit sound. |

### graphgame.game

| Class | Member | Description |
|---|---|---|
| `LevelManager` | `loadLevel(int)` | Clears old entities and builds the given stage (1-10). |
| | `areAllTargetsHit()` | True when every `Target` (including moving ones) is hit. |
| | `getEntities()`, `getCurrentLevel()`, `getMaxLevels()`, `getLevelHint()` | Accessors. |

### graphgame.math

| Class | Member | Description |
|---|---|---|
| `MathFunction` | `evaluate(double)` | Returns f(x). |
| `ExpressionParser` | `parse(String)` | Validates the text and returns a `MathFunction`; throws `IllegalArgumentException` for empty input and `RuntimeException` for syntax errors. |
| `CoordinateMapper` | `toScreenX`, `toScreenY`, `getScale` | Maps math coordinates to canvas pixels (canvas 900x600, 45 px per unit). |

### graphgame.model

| Class | Member | Description |
|---|---|---|
| `Collidable` | `checkCollision(double, double)` | Tests whether a point touches the object. |
| `GridEntity` | `checkCollision`, `update`, `render`, getters | Base class: position, radius, circle collision. |
| `Target` | `isHit()`, `setHit(boolean)` | A goal; radius 0.45. |
| `MovingTarget` | `update(double)` | Vertical oscillation around `baseY`. |
| `Obstacle` | constructor with radius | Hazard zone. |
| `Portal` | `linkTo`, `getLinkedPortal`, `isEntry`, `isTriggered`, `setTriggered` | Entry/exit teleport pair; radius 0.5. |

## Testing

JUnit 5 tests cover the non-UI logic: 68 tests in 8 test classes (`LevelManagerTest`, `CoordinateMapperTest`, `ExpressionParserTest`, `GridEntityTest`, `MovingTargetTest`, `ObstacleTest`, `PortalTest`, `TargetTest`). Each class begins with a "WHY WE TEST THIS CLASS" comment. Run them from your IDE or with your build tool (for example `mvn test`).

## Javadoc

The generated API documentation is in [`docs/javadoc/index.html`](docs/javadoc/index.html). GitHub shows HTML files as source, so to read it as a web page, download the repo and open that file in a browser, or enable GitHub Pages for the `docs` folder (Settings > Pages) and open `/javadoc/`.

To regenerate it:

```bash
javadoc -private -d docs/javadoc -sourcepath src/main/java \
        --module-path <path-to-javafx-lib> --add-modules javafx.controls,javafx.media \
        -subpackages graphgame
```

Adjust `-sourcepath` to your source folder.
