# Memory — The Ravine

> **Last Updated**: 2026-05-13  
> **Current Phase**: Phase 6 (Complete)

---

## Core Identity

- **Project**: The Ravine — First-person low-poly horror game
- **Language**: Java 17+
- **Build**: Maven
- **Engine**: LWJGL 3 (OpenGL 3.3), GLFW, JOML, OpenAL
- **Entry Point**: `com.theravine.core.Main`

---

## Key Architectural Decisions

| Date | Decision | Rationale |
|---|---|---|
| 2026-05-13 | Maven over Gradle | User preference — simpler, well-known |
| 2026-05-13 | LWJGL 3 + OpenGL 3.3 Core | Modern pipeline, no deprecated immediate-mode GL |
| 2026-05-13 | JOML for all math | Industry standard for Java OpenGL math; never hand-roll matrices |
| 2026-05-13 | JSON for level/dialogue data | Keeps game content out of Java code; easy to edit |
| 2026-05-13 | Key-based asset lookup | Enables texture/model swapping without code changes |
| 2026-05-13 | Fixed timestep game loop (60 UPS) | Consistent physics regardless of frame rate |
| 2026-05-13 | AABB collision only | Simple, fast, sufficient for low-poly block geometry |
| 2026-05-13 | Placeholder blocks for all models | User will add real models/textures later |

---

## Coding Constraints (Hard Rules)

- **No** `GL11.glBegin()` — use VBO/VAO only
- **No** `java.awt` or Swing — LWJGL/GLFW handles everything
- **No** `Thread.sleep()` — use `glfwGetTime()` delta
- **No** `System.out.println()` — use `java.util.logging.Logger`
- **No** hardcoded file paths with backslashes
- **No** static mutable state — pass through managers
- **No** magic numbers — use `Constants.java`
- **Every** GPU resource must have a `cleanup()` method
- **Every** entity must have an AABB bounding box
- **Renderer** is the only class making direct OpenGL calls

---

## Current Phase Progress

### Phase 1 — Core Engine ✅ Complete
- [x] Maven project + pom.xml with LWJGL deps
- [x] Window creation (GLFW, 1280×720)
- [x] Game loop (fixed timestep 60 UPS)
- [x] InputManager (key/mouse callbacks)
- [x] ShaderProgram (load .vert/.frag, compile, uniforms)
- [x] Renderer (clear, render mesh)
- [x] Camera (first-person, mouse look, pitch clamp)
- [x] Point light + fog in fragment shader

### Phase 2 — Player & World ✅ Complete
- [x] Player entity (WASD + mouse look + collision)
- [x] AABB collision detection
- [x] Wall sliding on collision
- [x] Level 1 geometry loaded from JSON
- [x] Mesh.createQuad() for HUD
- [x] HUD framework (orthographic overlay)
- [x] Health bar rendering
- [x] Crosshair rendering

### Phase 3 — Combat & Inventory ✅ Complete
- [x] Wand item (always in slot 1)
- [x] Fireball projectile (spawn, move, wall/enemy collide)
- [x] Torch mode toggle (right click)
- [x] Enemy Stalker AI (freeze when observed, frustum + raycast)
- [x] Health system (damage, heal, death)
- [x] Inventory system (3 slots, add/remove/select)
- [x] Inventory UI rendering (bottom-center colored slots)
- [x] Item pickups (health potion, E to collect)
- [x] Interaction system (range check, E key)

### Phase 4 — Levels 2 & 3 ✅ Complete
- [x] Level 2 maze JSON (12×12, 60×60m, 4 enemies, 2 potions)
- [x] Level 3 mineshaft JSON (16×8, 80×40m, 6 enemies, key + potions)
- [x] Level loader supports entities (enemies, items) and exits
- [x] Dialogue system (JSON loader, typewriter effect, node graph)
- [x] Level 1 dialogue script
- [x] Speech bubble HUD rendering
- [x] Level transition logic (walk to exit → next level)

### Phase 5 — Boss Fight ✅ Complete
- [x] Level 4 arena JSON (10×10, 50×50m, 2 health pickups)
- [x] Wizard boss entity with 3-phase AI
- [x] Phase 1: single fireballs, stationary
- [x] Phase 2: 3-fireball burst, teleport
- [x] Phase 3: rapid fire, frequent teleport
- [x] Boss health bar (top-center HUD)
- [x] Boss defeat detection
- [x] Victory sequence state

### Phase 6 — Polish ✅ Complete
- [x] Game state manager (MENU, PLAY, DEATH, VICTORY)
- [x] Main menu screen
- [x] Death screen (R to retry, ESC to menu)
- [x] Victory screen (golden, press Enter/ESC)
- [x] Mouse button support in InputManager
- [x] Fixed HUD depth-test issue
- [x] Fixed enemy NaN crash on player overlap

---

## Game Constants (Quick Reference)

| Constant | Value |
|---|---|
| Player speed | 4.0 m/s |
| Torch radius | 3.0 m |
| Fireball speed | 12.0 m/s |
| Fireball damage | 15 HP |
| Fireball cooldown | 0.8s |
| Enemy speed | 3.0 m/s |
| Enemy damage | 10 HP |
| Player max HP | 100 |
| Boss max HP | 300 |
| Boss fireball damage | 20 HP |
| Inventory slots | 3 |
| Interact range | 2.0 m |
| Ambient darkness | 0.05 |

---

## Level Summary

| Level | Environment | Size | Enemies | Puzzle | Key Items |
|---|---|---|---|---|---|
| 1 | Small cave chamber | 10×10m | None | None (intro) | Wand |
| 2 | Cave maze | 60×60m (12×12 grid) | 4-6 Stalkers | Navigate maze | Health potions |
| 3 | Mineshaft | 80×40m linear | 8-10 Stalkers | Stealth/maneuver | Key, mine carts |
| 4 | Wide cave arena | 30m diameter | Wizard Boss | Boss fight | Health pickups |

---

## Lessons Learned

_None yet — project hasn't started._

---

## Active Priorities

1. ✅ Phase 1 complete — core engine
2. ✅ Phase 2 complete — player & world
3. ✅ Phase 3 complete — combat & inventory
4. ✅ Phase 4 complete — levels 2 & 3 + dialogue
5. ✅ Phase 5 complete — boss fight
6. ✅ Phase 6 complete — menus, states, polish
7. **ALL PHASES COMPLETE — READY FOR FINAL TESTING**

---

## Files Created/Modified Log

| Date | File | Action |
|---|---|---|
| 2026-05-13 | `docs/agents.md` | Created — AI agent rules and project conventions |
| 2026-05-13 | `docs/PRD.md` | Created — Full project requirements |
| 2026-05-13 | `docs/TDD.md` | Created — Technical design with Maven |
| 2026-05-13 | `docs/memory.md` | Created — This file |
| 2026-05-13 | `pom.xml` | Created — Maven build with LWJGL 3.3.3, JOML 1.10.5, JUnit 5 |
| 2026-05-13 | `src/main/java/com/theravine/core/Main.java` | Created — Entry point |
| 2026-05-13 | `src/main/java/com/theravine/core/Window.java` | Created — GLFW window management |
| 2026-05-13 | `src/main/java/com/theravine/core/GameLoop.java` | Created — Fixed timestep game loop |
| 2026-05-13 | `src/main/java/com/theravine/core/Timer.java` | Created — GLFW-based timer |
| 2026-05-13 | `src/main/java/com/theravine/core/InputManager.java` | Created — Input callbacks & queries |
| 2026-05-13 | `src/main/java/com/theravine/graphics/Renderer.java` | Created — OpenGL rendering (only GL caller) |
| 2026-05-13 | `src/main/java/com/theravine/graphics/ShaderProgram.java` | Created — Shader loading & uniforms |
| 2026-05-13 | `src/main/java/com/theravine/graphics/Mesh.java` | Created — VAO/VBO/EBO mesh + cube factory |
| 2026-05-13 | `src/main/java/com/theravine/graphics/Camera.java` | Created — First-person camera |
| 2026-05-13 | `src/main/java/com/theravine/graphics/PointLight.java` | Created — Point light data |
| 2026-05-13 | `src/main/java/com/theravine/util/Constants.java` | Created — All game constants |
| 2026-05-13 | `src/main/resources/shaders/basic.vert` | Created — Vertex shader |
| 2026-05-13 | `src/main/resources/shaders/fog_lighting.frag` | Created — Fragment shader with fog + lighting |
| 2026-05-13 | `src/test/java/com/theravine/util/ConstantsTest.java` | Created — JUnit 5 constants tests |
| 2026-05-13 | `pom.xml` | Updated — Added org.json dependency |
| 2026-05-13 | `src/main/java/com/theravine/entity/Entity.java` | Created — Base entity class |
| 2026-05-13 | `src/main/java/com/theravine/entity/Player.java` | Created — Player with camera + collision |
| 2026-05-13 | `src/main/java/com/theravine/physics/AABB.java` | Created — Axis-aligned bounding box |
| 2026-05-13 | `src/main/java/com/theravine/physics/CollisionDetector.java` | Created — Wall sliding collision |
| 2026-05-13 | `src/main/java/com/theravine/world/Level.java` | Created — Level geometry container |
| 2026-05-13 | `src/main/java/com/theravine/world/LevelLoader.java` | Created — JSON level loader |
| 2026-05-13 | `src/main/java/com/theravine/ui/HUD.java` | Created — Health bar + crosshair |
| 2026-05-13 | `src/main/resources/shaders/hud.vert` | Created — HUD vertex shader |
| 2026-05-13 | `src/main/resources/shaders/hud.frag` | Created — HUD fragment shader |
| 2026-05-13 | `src/main/resources/levels/level_1.json` | Created — Level 1 chamber layout |
| 2026-05-13 | `src/test/java/com/theravine/physics/AABBTest.java` | Created — AABB intersection tests |
| 2026-05-13 | `src/test/java/com/theravine/physics/CollisionDetectorTest.java` | Created — Collision sliding tests |

---

## Known Risks

| Risk | Mitigation |
|---|---|
| LWJGL native library loading can be OS-specific | Use `lwjgl-natives` classifier in Maven per platform |
| Enemy view-cone detection may have edge cases | Extensive testing of frustum + raycast logic |
| JSON level files can get complex | Keep level format simple; validate on load |
| OpenAL setup varies by platform | Defer audio to Phase 6; test on all targets |
