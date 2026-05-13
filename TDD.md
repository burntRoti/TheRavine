# TDD — The Ravine: Technical Design Document

> **Version**: 1.0 | **Last Updated**: 2026-05-13 | **Build System**: Maven

---

## 1. Technology Stack

| Component | Technology |
|---|---|
| Language | Java 17+ (LTS) |
| Build | **Maven** (`pom.xml`) |
| Graphics | LWJGL 3 — OpenGL 3.3 Core Profile |
| Windowing/Input | GLFW (via LWJGL) |
| Math | JOML (Java OpenGL Math Library) |
| Audio | OpenAL (via LWJGL) |
| Model Loading | Assimp (via LWJGL) |
| Testing | JUnit 5 |

---

## 2. Project Structure

```
the-ravine/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/theravine/
│   │   │   ├── core/           # Main, GameLoop, Window, Timer, InputManager
│   │   │   ├── graphics/       # Renderer, ShaderProgram, Mesh, Camera, Light
│   │   │   ├── audio/          # AudioManager, SoundSource, SoundBuffer
│   │   │   ├── world/          # LevelLoader, MapData, Room, Tile
│   │   │   ├── entity/         # Entity, Player, Enemy, Wizard, Projectile
│   │   │   ├── physics/        # CollisionDetector, AABB, RayCaster
│   │   │   ├── ui/             # HUD, InventoryUI, HealthBar, SpeechBubble, InteractPrompt
│   │   │   ├── inventory/      # Inventory, Item, ItemRegistry
│   │   │   ├── dialogue/       # DialogueManager, DialogueScript, DialogueNode
│   │   │   ├── state/          # GameStateManager, MenuState, PlayState, BossState
│   │   │   ├── level/          # Level1, Level2, Level3, Level4
│   │   │   └── util/           # Constants, FileUtils, MathUtils
│   │   └── resources/
│   │       ├── shaders/        # .vert / .frag GLSL files
│   │       ├── models/         # .obj placeholder models
│   │       ├── textures/       # .png placeholder textures
│   │       ├── audio/          # .ogg / .wav sound files
│   │       ├── fonts/          # Bitmap font atlas
│   │       ├── dialogues/      # .json dialogue scripts
│   │       └── levels/         # .json level layout data
│   └── test/java/com/theravine/
│       ├── physics/            # Collision tests
│       ├── inventory/          # Inventory tests
│       └── dialogue/           # Dialogue parser tests
└── docs/
    ├── agents.md
    ├── PRD.md
    ├── TDD.md
    └── memory.md
```

---

## 3. Maven Configuration (pom.xml outline)

```xml
<project>
    <groupId>com.theravine</groupId>
    <artifactId>the-ravine</artifactId>
    <version>0.1.0</version>
    <packaging>jar</packaging>

    <properties>
        <java.version>17</java.version>
        <lwjgl.version>3.3.3</lwjgl.version>
        <joml.version>1.10.5</joml.version>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
    </properties>

    <dependencies>
        <!-- LWJGL Core, GLFW, OpenGL, OpenAL, Assimp, STB -->
        <!-- JOML -->
        <!-- JUnit 5 (test scope) -->
    </dependencies>
</project>
```

**Commands:**
```bash
mvn compile          # Compile
mvn exec:java        # Run game
mvn test             # Run tests
mvn package          # Build JAR
mvn clean            # Clean
```

---

## 4. Core Engine Architecture

### 4.1 Game Loop (`core/GameLoop.java`)

Fixed-timestep loop: 60 updates/sec, uncapped render.

```
while (running) {
    deltaTime = calculateDelta();
    accumulator += deltaTime;

    processInput();

    while (accumulator >= TICK_RATE) {
        update(TICK_RATE);       // Physics, AI, logic at 60 UPS
        accumulator -= TICK_RATE;
    }

    render(interpolation);       // Render at max FPS
    window.swapBuffers();
    window.pollEvents();
}
```

### 4.2 Window (`core/Window.java`)
- Creates GLFW window (1280×720 default, resizable)
- Manages OpenGL context
- Handles fullscreen toggle
- Captures/releases mouse cursor

### 4.3 InputManager (`core/InputManager.java`)
- Registers GLFW key/mouse callbacks
- Provides query methods: `isKeyDown(key)`, `isKeyPressed(key)`, `getMouseDelta()`
- Mouse delta calculated per frame, reset after read
- Only class that touches GLFW input functions

### 4.4 Timer (`core/Timer.java`)
- Uses `glfwGetTime()` for high-precision timing
- Provides `getDeltaTime()`, `getFPS()`, `getUPS()`

---

## 5. Graphics System

### 5.1 Renderer (`graphics/Renderer.java`)
- **Only class that makes direct GL calls**
- Methods: `init()`, `clear()`, `renderMesh(mesh, shader, transform)`, `renderHUD()`, `cleanup()`
- Manages projection and view matrices
- Applies fog shader globally

### 5.2 ShaderProgram (`graphics/ShaderProgram.java`)
- Loads `.vert` + `.frag` from resources
- Compiles, links, validates
- Provides `setUniform(name, value)` for mat4, vec3, float, int
- `cleanup()` deletes program

### 5.3 Mesh (`graphics/Mesh.java`)
- Stores VAO, VBO, EBO references
- Created from vertex data (positions, normals, texCoords, indices)
- `render()` binds VAO and draws
- `cleanup()` deletes GPU resources
- **Placeholder meshes**: Cubes/blocks for all objects initially

### 5.4 Camera (`graphics/Camera.java`)
- First-person camera attached to player position
- `updateRotation(mouseDX, mouseDY)` — yaw/pitch from mouse
- `getViewMatrix()` — returns JOML Matrix4f
- Pitch clamped to ±89°
- FOV: 70°

### 5.5 Lighting (`graphics/Light.java`)
- `PointLight`: position, color, radius, intensity, attenuation
- Player torch = PointLight at player pos, radius 3m, warm orange
- Fireball = PointLight moving with projectile, radius 1.5m
- All lighting computed in fragment shader (per-fragment Phong)
- Ambient set to 0.05 (near-black)

### Shader: `fog_lighting.frag` (core shader)
```glsl
// Uniforms
uniform vec3 playerPos;
uniform float torchRadius;     // 3.0
uniform float ambientLevel;    // 0.05
uniform float fogDensity;      // 0.15
uniform vec3 fogColor;         // black (0,0,0)
uniform PointLight pointLights[MAX_LIGHTS];

// Logic: Calculate distance from fragment to each light source.
// If distance > light radius, fragment gets ambient only.
// Apply exponential fog based on camera distance.
```

---

## 6. Entity System

### 6.1 Entity Base (`entity/Entity.java`)
```java
public class Entity {
    protected Vector3f position;
    protected Vector3f rotation;
    protected Vector3f scale;
    protected AABB boundingBox;
    protected Mesh mesh;
    protected boolean active;

    public void update(float dt) {}
    public void render(Renderer renderer) {}
    public void cleanup() {}
}
```

### 6.2 Player (`entity/Player.java`)
- Extends Entity
- Fields: `health`, `inventory`, `wand`, `isAlive`
- `processInput(InputManager)` — WASD movement, mouse look
- `attack()` — spawns Projectile if cooldown elapsed
- `toggleTorch()` — switches wand light on/off
- `interact()` — raycasts forward, triggers nearest interactable within 2m
- `takeDamage(int)` — reduces health, triggers damage effects
- Movement speed: 4 m/s

### 6.3 Enemy / Stalker (`entity/Enemy.java`)
- Extends Entity
- Fields: `health`, `speed`, `isObserved`, `target`
- **Core AI loop:**
  1. Check if in player's view frustum AND line-of-sight raycast passes
  2. If NOT observed → move toward player at `ENEMY_SPEED`
  3. If observed → freeze (no position update)
  4. If within 1m of player → attack (deal damage, 1s cooldown)
- Glowing eyes: Small emissive quad, visible in darkness regardless of torch

### 6.4 Wizard (`entity/Wizard.java`)
- Extends Entity
- **NPC mode** (Levels 1-3): Stationary, triggers dialogue
- **Boss mode** (Level 4): Moves, attacks with fireballs
- Boss AI phases:
  - **Phase 1 (100%-66% HP)**: Fires single fireballs, 2s cooldown, stands still
  - **Phase 2 (66%-33% HP)**: Fires 3-fireball burst, 1.5s cooldown, teleports between positions
  - **Phase 3 (33%-0% HP)**: Rapid fire, 0.8s cooldown, summons 2 stalker enemies, teleports frequently

### 6.5 Projectile (`entity/Projectile.java`)
- Extends Entity
- Fields: `direction`, `speed`, `damage`, `owner`, `lifetime`
- Moves in straight line each frame
- On collision with entity → apply damage, destroy self
- On collision with wall → destroy self
- Emits point light while alive

---

## 7. Physics & Collision

### 7.1 AABB (`physics/AABB.java`)
```java
public class AABB {
    Vector3f min, max;
    boolean intersects(AABB other);
    boolean containsPoint(Vector3f point);
    AABB offset(Vector3f position);  // returns world-space box
}
```

### 7.2 CollisionDetector (`physics/CollisionDetector.java`)
- `checkPlayerWalls(Player, List<AABB> walls)` → corrects player position, allows wall sliding
- `checkProjectileHits(Projectile, List<Entity>)` → returns first hit entity
- `checkEnemyReach(Enemy, Player)` → returns true if within attack range

### 7.3 RayCaster (`physics/RayCaster.java`)
- `castRay(origin, direction, maxDist, walls)` → returns hit point or null
- Used for: line-of-sight checks (enemy visibility), interaction detection

---

## 8. UI / HUD System

### 8.1 HUD (`ui/HUD.java`)
- Renders 2D quads over the 3D scene (orthographic projection)
- Components: HealthBar, BossHealthBar, InventoryUI, Crosshair, InteractPrompt, SpeechBubble

### 8.2 InventoryUI (`ui/InventoryUI.java`)
- 3 slots rendered at bottom-center
- Selected slot highlighted with border
- Shows item icon in each occupied slot
- Listens for keys 1/2/3 to switch selection

### 8.3 HealthBar (`ui/HealthBar.java`)
- Red bar, top-left corner
- Width proportional to `currentHP / maxHP`
- Flashes when taking damage

### 8.4 InteractPrompt (`ui/InteractPrompt.java`)
- Floating `[E]` text rendered when player is within 2m of an interactable
- Positioned in screen-space near crosshair

### 8.5 SpeechBubble (`ui/SpeechBubble.java`)
- Semi-transparent background quad with text
- Typewriter text animation (character by character)
- Positioned above wizard or floating in screen-space for voice guidance

---

## 9. Dialogue System

### 9.1 Data Format (`resources/dialogues/level_1.json`)
```json
{
  "nodes": [
    { "id": 0, "speaker": "WIZARD", "text": "Ah... another soul wanders into my chamber.", "next": 1 },
    { "id": 1, "speaker": "BOY", "text": "Who... who are you?", "next": 2 },
    { "id": 2, "speaker": "WIZARD", "text": "Take this — my wand.", "next": -1, "action": "GIVE_WAND" }
  ]
}
```

### 9.2 DialogueManager (`dialogue/DialogueManager.java`)
- Loads JSON dialogue files
- Tracks current node, advances on input
- Triggers actions (e.g., `GIVE_WAND` → adds wand to inventory)
- Signals game state to lock/unlock player controls during conversations

---

## 10. Level System

### 10.1 Level Data Format (`resources/levels/level_2.json`)
```json
{
  "name": "The Labyrinth",
  "width": 12, "height": 12,
  "cellSize": 5.0,
  "grid": [
    [1,1,1,1,1,1,1,1,1,1,1,1],
    [1,0,0,0,1,0,0,0,1,0,0,1],
    "... (1 = wall, 0 = floor)"
  ],
  "playerSpawn": { "x": 1, "z": 1 },
  "entities": [
    { "type": "ENEMY", "x": 5, "z": 3 },
    { "type": "CHEST", "x": 8, "z": 7, "item": "HEALTH_POTION" }
  ],
  "exit": { "x": 6, "z": 11 }
}
```

### 10.2 LevelLoader (`world/LevelLoader.java`)
- Reads JSON → creates wall Meshes (cubes), places entities, sets spawn
- Generates AABB list for all walls
- Returns a `Level` object with all geometry and entity references

---

## 11. Game State Management

```
GameStateManager
├── MENU_STATE      → Main menu screen
├── PLAY_STATE      → Active gameplay (Level 1-4)
├── DIALOGUE_STATE  → Player controls locked, dialogue active
├── BOSS_STATE      → Level 4 boss fight (special HUD)
├── DEATH_STATE     → Death screen, retry option
└── VICTORY_STATE   → Victory screen, freed souls
```

Each state implements: `enter()`, `update(dt)`, `render()`, `exit()`, `handleInput()`

---

## 12. Asset Swappability

All visual assets use a key-based lookup:

```java
// AssetManager resolves keys to file paths
Mesh wand = AssetManager.getMesh("wand");        // → models/wand.obj
Texture tex = AssetManager.getTexture("cave_wall"); // → textures/cave_wall.png
```

**To swap an asset**: Replace the file at the expected path. No code changes needed. Placeholder blocks are used initially — the user uploads real models/textures later.

---

## 13. Implementation Phases

### Phase 1 — Core Engine (Week 1-2)
- [ ] Maven project setup with LWJGL dependencies
- [ ] Window creation (GLFW)
- [ ] Game loop (fixed timestep)
- [ ] InputManager (keyboard + mouse)
- [ ] ShaderProgram (load, compile, uniform setting)
- [ ] Renderer (clear, basic mesh rendering)
- [ ] Camera (first-person, mouse look)
- [ ] Basic lighting (single point light in fragment shader)
- [ ] Fog shader

### Phase 2 — Player & World (Week 3-4)
- [ ] Player entity (WASD movement, mouse look)
- [ ] AABB collision detection
- [ ] Wall sliding on collision
- [ ] Level 1 geometry (small cave room from JSON)
- [ ] Mesh class (cube primitives)
- [ ] HUD framework (orthographic overlay)
- [ ] Health bar rendering
- [ ] Crosshair

### Phase 3 — Combat & Inventory (Week 5-6)
- [ ] Wand item (block placeholder)
- [ ] Fireball projectile (spawn, move, collide)
- [ ] Torch mode (toggle point light)
- [ ] Enemy entity (stalker AI — freeze when observed)
- [ ] Enemy line-of-sight check (frustum + raycast)
- [ ] Health system (damage, death)
- [ ] Inventory system (3 slots, key selection)
- [ ] Inventory UI rendering
- [ ] Item pickups (health potion, key)
- [ ] Interaction system (E prompt, range check)

### Phase 4 — Levels 2 & 3 (Week 7-8)
- [ ] Level 2 maze (JSON grid → geometry)
- [ ] Multiple enemy spawning
- [ ] Treasure chests, crates (interactables)
- [ ] Dialogue system (JSON loader, speech bubbles, typewriter text)
- [ ] Wizard voice guidance (floating speech bubbles in Levels 2-3)
- [ ] Level 3 mineshaft layout
- [ ] Mine cart interaction (push mechanic)
- [ ] Locked gate + key mechanic
- [ ] Level transitions

### Phase 5 — Boss Fight (Week 9-10)
- [ ] Level 4 arena geometry
- [ ] Wizard boss entity (3-phase AI)
- [ ] Boss health bar (top-center HUD)
- [ ] Boss fireball attacks
- [ ] Boss teleportation
- [ ] Phase transitions (66%, 33% HP)
- [ ] Victory sequence (freed souls, guide to exit)
- [ ] Victory screen

### Phase 6 — Polish (Week 11-12)
- [ ] Audio system (OpenAL integration)
- [ ] Ambient sounds per level
- [ ] Sound effects (footsteps, fireballs, damage, UI)
- [ ] Main menu screen
- [ ] Pause menu
- [ ] Death screen + retry
- [ ] Settings (sensitivity, volume, fullscreen)
- [ ] Performance optimization
- [ ] Bug fixing and playtesting
