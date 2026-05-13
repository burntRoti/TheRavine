# AGENTS.md — The Ravine (Java Horror Game)

> **Project Identity**: A first-person low-poly horror game built in Java using LWJGL 3 + OpenGL.  
> A boy falls into a ravine, meets a deceptive wizard, fights through cave dungeons, and defeats the wizard in a boss fight.

---

## 1. Architecture & Tech Stack

| Layer | Technology | Notes |
|---|---|---|
| Language | **Java 17+** | LTS release, required minimum |
| Graphics | **LWJGL 3** (OpenGL 3.3+ Core Profile) | All rendering via modern OpenGL — no immediate mode (`GL11.glBegin`) |
| Windowing & Input | **GLFW** (via LWJGL) | Window creation, keyboard/mouse input |
| Math | **JOML** (Java OpenGL Math Library) | All vector/matrix operations — never hand-roll matrix math |
| Audio | **OpenAL** (via LWJGL) | 3D spatial audio for horror atmosphere |
| Model Loading | **Assimp** (via LWJGL bindings) | OBJ/glTF format support |
| Build System | **Maven** (`pom.xml`) | Dependency management, compile, run, package |
| GUI / HUD | Custom OpenGL quad rendering | No external GUI library; HUD drawn via textured quads + bitmap font |

---

## 2. Project Structure (Canonical)

```
the-ravine/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/theravine/
│   │   │       ├── core/           # Engine core: GameLoop, Window, Timer, Input
│   │   │       ├── graphics/       # Renderer, ShaderProgram, Mesh, Camera, Lighting
│   │   │       ├── audio/          # AudioManager, SoundSource, SoundBuffer
│   │   │       ├── world/          # Level, Map, Tile, Room — level geometry & loading
│   │   │       ├── entity/         # Entity, Player, Enemy, Wizard, Projectile
│   │   │       ├── physics/        # CollisionDetector, AABB, RayCaster
│   │   │       ├── ui/             # HUD, InventoryUI, HealthBar, SpeechBubble, InteractPrompt
│   │   │       ├── inventory/      # Inventory, ItemSlot, Item definitions
│   │   │       ├── dialogue/       # DialogueManager, DialogueScript, DialogueNode
│   │   │       ├── state/          # GameStateManager, states: MenuState, PlayState, BossState, EndState
│   │   │       ├── level/          # Level1Intro, Level2Maze, Level3Mineshaft, Level4Boss
│   │   │       └── util/           # FileUtils, MathUtils, Constants
│   │   └── resources/
│   │       ├── shaders/            # .vert / .frag GLSL files
│   │       ├── models/             # .obj / .gltf low-poly models
│   │       ├── textures/           # .png textures (placeholder blocks for now)
│   │       ├── audio/              # .ogg / .wav sound files
│   │       ├── fonts/              # Bitmap font atlas .png + .fnt
│   │       ├── dialogues/          # .json dialogue scripts per level
│   │       └── levels/             # .json level layout data
│   └── test/java/com/theravine/    # JUnit 5 tests
├── docs/
│   ├── PRD.md
│   ├── TDD.md
│   ├── agents.md
│   └── memory.md
└── .gitignore
```

### Strict Rules
- **One public class per file.** File name matches class name.
- **Group by architectural layer**, NOT by level. Level-specific logic lives in `level/` and references shared systems.
- **No circular package dependencies.** Dependency flows: `level → entity → physics → core`.

---

## 3. Coding Conventions

### Naming
| Element | Convention | Example |
|---|---|---|
| Classes | PascalCase | `ShaderProgram`, `EnemyStalker` |
| Methods | camelCase | `loadShader()`, `updatePosition()` |
| Constants | UPPER_SNAKE_CASE | `MAX_INVENTORY_SLOTS = 3` |
| Packages | lowercase, dot-separated | `com.theravine.entity` |
| Shader files | snake_case | `fog_fragment.frag` |
| Resource files | snake_case | `cave_wall_01.png` |

### Style
- **4-space indentation.** No tabs.
- **Braces on same line** (K&R style).
- **Max line length: 120 characters.**
- Every public method and class **must have a Javadoc comment.**
- Use `final` for fields that shouldn't change after initialization.
- Prefer composition over inheritance for entity behavior.

### Logging
- Use `java.util.logging.Logger` — one logger per class.
- Log levels: `SEVERE` for crashes, `WARNING` for recoverable errors, `INFO` for lifecycle events, `FINE` for debug.
- **Never use `System.out.println()` for logging.**

---

## 4. Commands & Workflows

```bash
# Compile the project
mvn compile

# Run the game
mvn exec:java -Dexec.mainClass="com.theravine.core.Main"

# Run tests
mvn test

# Package as JAR
mvn package

# Clean build artifacts
mvn clean
```

---

## 5. Forbidden Patterns / AI Stoppers

> [!CAUTION]
> The following patterns are **strictly forbidden**. Violating these will break the project.

| ❌ NEVER | ✅ INSTEAD |
|---|---|
| Use `GL11.glBegin()` / immediate-mode OpenGL | Use VBO/VAO with `GL30`+ |
| Use `java.awt` or Swing for game rendering | Use LWJGL/GLFW for all graphics |
| Import `javax.vecmath` or write custom matrix classes | Use **JOML** exclusively |
| Use `Thread.sleep()` for timing | Use GLFW `glfwGetTime()` or delta-time accumulator |
| Hard-code file paths with backslashes | Use `getClass().getResourceAsStream()` or `Paths.get()` |
| Store game state in static mutable fields | Pass state through `GameStateManager` or method injection |
| Use `float[]` arrays for positions/rotations | Use JOML `Vector3f`, `Matrix4f`, `Quaternionf` |
| Create OpenGL resources without cleanup | Always implement `cleanup()` / `dispose()` and call on shutdown |
| Load resources on the render thread without caching | Use `AssetManager` with lazy-loading and caching |

---

## 6. Abstraction & Protocol Boundaries

### Renderer Abstraction
The `Renderer` class is the **only** class allowed to make direct OpenGL calls. Game logic classes (entities, levels, UI) must interact with rendering through `Renderer` or `Mesh` abstractions.

### Input Abstraction
Raw GLFW callbacks are handled **only** in `InputManager`. Other systems query `InputManager` for key/mouse state — they never register callbacks directly.

### Level Loading
Levels are defined by **JSON data files** in `resources/levels/`. The `LevelLoader` reads JSON and instantiates geometry, entities, and triggers. **Levels must never hard-code geometry in Java code** — all spatial data lives in JSON.

### Dialogue System
Dialogue scripts live in `resources/dialogues/` as **JSON files** with a node-graph structure. The `DialogueManager` reads these files. **Dialogue text must never be hard-coded in Java source files.**

### Texture / Model Swappability
All models and textures are referenced by **resource key strings** (e.g., `"wand"`, `"cave_wall"`). The `AssetManager` resolves keys to file paths. This allows the user to **swap any asset by replacing a single file** without touching Java code.

---

## 7. Proof of Work Requirements

When generating code, the AI agent must:
1. **Provide cleanup methods** — Every class that allocates GPU resources (VBOs, VAOs, textures, shaders) must have a `cleanup()` method.
2. **Include collision bounds** — Every physical entity must define an AABB or collision shape at creation time.
3. **Write unit tests** — For non-rendering logic (inventory, health, dialogue parsing, collision math), provide JUnit 5 tests.
4. **Document shader uniforms** — Every shader file must have a header comment listing all uniforms and their expected types.
5. **Log lifecycle events** — `INFO`-level log on init, load, and dispose of major systems.

---

## 8. Phase-Aware Development

The project is built in **6 phases** (see TDD.md). The AI agent must:
- **Check the current phase** in `memory.md` before generating code.
- **Never jump ahead** — do not implement Phase 4 systems while Phase 2 is incomplete.
- **Mark phase completion** in `memory.md` when all acceptance criteria are met.
- **Validate against the TDD** — every generated class must correspond to a component listed in the TDD for the current phase.

---

## 9. Game-Specific Constants

These are defined in `com.theravine.util.Constants` and must be used everywhere — never magic numbers.

```java
public final class Constants {
    // Player
    public static final float PLAYER_HEIGHT = 1.8f;          // meters
    public static final float PLAYER_SPEED = 4.0f;           // m/s
    public static final float MOUSE_SENSITIVITY = 0.15f;
    public static final int   MAX_HEALTH = 100;
    public static final int   MAX_INVENTORY_SLOTS = 3;

    // Lighting
    public static final float TORCH_RADIUS = 3.0f;           // meters — player vision radius
    public static final float TORCH_INTENSITY = 1.0f;
    public static final float AMBIENT_DARKNESS = 0.05f;       // near-total darkness

    // Combat
    public static final float FIREBALL_SPEED = 12.0f;         // m/s
    public static final int   FIREBALL_DAMAGE = 15;
    public static final float FIREBALL_COOLDOWN = 0.8f;        // seconds
    public static final int   ENEMY_DAMAGE = 10;
    public static final float ENEMY_SPEED = 3.0f;             // m/s (when not observed)

    // Boss
    public static final int   BOSS_MAX_HEALTH = 300;
    public static final float BOSS_FIREBALL_SPEED = 8.0f;
    public static final int   BOSS_FIREBALL_DAMAGE = 20;

    // Interaction
    public static final float INTERACT_RANGE = 2.0f;          // meters
    public static final float DIALOGUE_TRIGGER_RANGE = 3.0f;  // meters

    private Constants() {} // prevent instantiation
}
```

---

## 10. Quick Reference Card

| Concern | File / Package | Notes |
|---|---|---|
| Game entry point | `com.theravine.core.Main` | Initializes everything, starts game loop |
| Game loop | `com.theravine.core.GameLoop` | Fixed timestep: 60 UPS, uncapped FPS |
| Rendering | `com.theravine.graphics.Renderer` | Only class that calls `GL*` methods |
| Level data | `resources/levels/level_X.json` | Geometry, spawn points, triggers |
| Dialogue data | `resources/dialogues/level_X_dialogue.json` | Node-graph dialogue trees |
| Swap a texture | Replace file in `resources/textures/` | Key name stays the same |
| Swap a model | Replace file in `resources/models/` | Key name stays the same |
| Add an item | Define in `inventory/ItemRegistry` | Register key + properties |
