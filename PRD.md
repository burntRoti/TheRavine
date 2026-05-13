# PRD — The Ravine: Project Requirements Document

> **Version**: 1.0  
> **Last Updated**: 2026-05-13  
> **Status**: Draft  
> **Platform**: PC (Windows/Linux/macOS) — Java 17+

---

## 1. Executive Summary

**The Ravine** is a first-person, low-poly horror game built in Java. A boy falls into a ravine and encounters a seemingly helpful wizard who offers guidance toward the exit. As the boy ventures deeper into the cave system, he realizes the wizard is a malevolent entity luring him to his doom. Through four levels of escalating tension — from an introductory cave encounter to a climactic boss fight — the player must navigate dark mazes, solve puzzles, survive enemy encounters, and ultimately defeat the wizard. Upon victory, the freed souls of the wizard's previous victims guide the boy to the true exit.

---

## 2. Target Audience

- **Primary**: Horror game enthusiasts aged 16+ who enjoy atmospheric, puzzle-driven experiences (comparable to SCP: Containment Breach, Slender, or Amnesia-lite).
- **Secondary**: Indie game players who appreciate low-poly aesthetics and narrative-driven horror.

---

## 3. Game Overview

### 3.1 Genre & Perspective
- **Genre**: First-Person Horror / Puzzle / Action
- **Perspective**: First-Person (camera controlled by mouse)
- **Art Style**: Low-poly with dark, atmospheric lighting — placeholder blocks initially, with a modular asset system for later texture/model upgrades.

### 3.2 Core Fantasy
The player is a helpless boy trapped underground, with only a magic wand for light and defense. Every shadow could hide a monster that moves only when unseen. Trust is weaponized — the friendly wizard is the ultimate threat.

---

## 4. Narrative & Story

### 4.1 Story Synopsis

| Beat | Event |
|---|---|
| **Opening** | A boy trips and falls into a deep ravine. He lands in a dark cave, injured and alone. |
| **The Meeting** | He discovers a faintly lit chamber where a wizard stands beside a torch. The wizard speaks kindly, claiming to know the way out, and gives the boy his old magic wand. |
| **The Journey** | The wizard's voice guides the boy through a labyrinthine cave tunnel (Level 2) and into an abandoned mineshaft (Level 3). Monsters lurk in the darkness. |
| **The Betrayal** | The boy enters a wide, open cave. The wizard stands waiting — but his form shifts. He reveals his true nature: a monster who has been luring the boy deeper to consume his soul, just like all his previous victims. |
| **The Boss Fight** | The wizard attacks with powerful magic. The boy must use everything he's learned to survive and defeat him. |
| **The Freedom** | Upon the wizard's defeat, the captured souls of past victims are freed. Grateful, they illuminate the path and guide the boy to the true exit. The boy emerges from the ravine, forever changed. |

### 4.2 Tone & Atmosphere
- **Mood**: Dread, isolation, claustrophobia, paranoia.
- **Sound**: Dripping water, distant echoes, whispering winds, sudden silence before scares.
- **Visuals**: Near-total darkness pierced only by the wand's 3-meter light radius. Low-poly geometry with hard shadows.
- **Dialogue tone**: The wizard speaks in an overly calm, reassuring manner that becomes increasingly unsettling. Subtle inconsistencies in his guidance hint at the betrayal. 

### 4.3 Dialogue Scripts (Summary)

#### Level 1 — The Meeting
```
WIZARD: "Ah... another soul wanders into my chamber. Don't be afraid, child."
BOY:    "Who... who are you? Where am I?"
WIZARD: "I am but an old traveler, trapped here long before you. But I know the way out."
BOY:    "You do? Can you show me?"
WIZARD: "My legs are too old for the journey. But take this — my wand. 
         It will light your path... and protect you from what lurks in the dark."
BOY:    "What lurks in the dark?"
WIZARD: "Things best left unseen. Go now. Follow the tunnel. I will guide you with my voice."
```

#### Level 2 — Wizard's Guidance (Speech Bubbles During Maze)
```
WIZARD: "Left here, child. The walls have ears, but they cannot bite."
WIZARD: "Do you hear that? Keep moving. Don't look back."
WIZARD: "You're doing well. Deeper now. The exit is close... so close."
WIZARD: "Those creatures fear the light. But never let them see you flinch."
```

#### Level 3 — Growing Unease (Speech Bubbles in Mineshaft)
```
WIZARD: "This old mine... so many have walked these tracks before you."
WIZARD: "Can you feel them? The souls that linger here? They were... unlucky."
WIZARD: "Almost there, child. Just a little further. Trust me."
WIZARD: "Don't stop now. They're right behind you."
```

#### Level 4 — The Reveal
```
WIZARD: "You've come so far, little one. I'm proud of you."
BOY:    "Where's the exit? You said it was here!"
WIZARD: "Exit? Oh child... there is no exit."
WIZARD: "Every soul that falls into my ravine follows the same path. 
         Your light, your hope — it makes the feast so much sweeter."
[Wizard transforms — boss fight begins]
```

#### Post-Boss Victory
```
[Freed souls appear as gentle lights]
SOUL:   "Thank you... you freed us."
SOUL:   "Follow our light. We know the true way."
SOUL:   "You are brave. Braver than any of us were."
[Souls guide the boy to the exit — game ends]
```

---

## 5. Level Design

### 5.1 Level 1 — The Introduction (The Wizard's Chamber)

| Property | Detail |
|---|---|
| **Environment** | Small circular cave chamber |
| **Size** | ~10m × 10m |
| **Lighting** | Single torch in the center (warm glow, 3m radius) |
| **NPCs** | Wizard (standing beside torch) |
| **Objective** | Speak with wizard, receive wand, proceed to cave exit |
| **Interactive elements** | Wizard (E to talk), Wand pickup (E to take), Exit tunnel (walk through) |
| **Enemies** | None |
| **Puzzle** | None — narrative-only |
| **Duration** | ~2 minutes |

**Map Layout:**
```
    ┌──────────────────┐
    │                  │
    │    ○ ← Torch     │
    │    ☆ ← Wizard    │
    │                  │
    │  ★ ← Player      │
    │    spawn         │
    │                  │
    └───────┬──────────┘
            │
      Exit to Level 2
```

### 5.2 Level 2 — The Labyrinth (Cave Maze)

| Property | Detail |
|---|---|
| **Environment** | Natural cave tunnel system forming a maze |
| **Size** | ~60m × 60m grid (12×12 cells, each 5m×5m) |
| **Lighting** | Only player's wand (3m radius); no ambient light |
| **NPCs** | Wizard (voice only — speech bubbles appear periodically) |
| **Objective** | Navigate the maze to reach the exit |
| **Interactive elements** | Treasure chests (contain health potions), crates (breakable, may hide items), dead-end signs (flavor text) |
| **Enemies** | 4-6 Stalker enemies (Weeping Angel mechanic — move when not observed) |
| **Puzzle** | The maze itself — find the correct path to the mineshaft entrance |
| **Duration** | ~10-15 minutes |
| **Transition** | Exit leads to Level 3 (mineshaft entrance) |

**Map Concept:**
```
    ┌─┬───┬─┬───┬─┬───┐
    │ │   │ │   │ │   │
    ├─┘ ┌─┘ └─┐ └─┘ ┌─┤
    │   │     │     │ │
    ├───┘ ┌─┐ └───┐ │ │
    │     │ │     │ │ │
    │ ┌───┘ └───┐ │ │ │
    │ │         │ │ │ │
    ├─┘ ┌─────┐ └─┘ └─┤
    │   │  C  │       │  C = Chest
    │ ┌─┘ ┌───┘ ┌───┐ │
    │ │   │     │ E │ │  E = Enemy
    ├─┘ ┌─┘ ┌─┐ └─┐ └─┤
    │   │   │ │   │   │
    │ ┌─┘ ┌─┘ └─┐ └─┐ │
    │ │   │     │   │ │
    └─┴───┴──┬──┴───┴─┘
             │
       Exit to Level 3
```

### 5.3 Level 3 — The Mineshaft (Stealth Gauntlet)

| Property | Detail |
|---|---|
| **Environment** | Abandoned mineshaft with wooden supports, rail tracks, and mine carts |
| **Size** | ~80m × 40m (linear with branching paths) |
| **Lighting** | Only player's wand; occasional flickering lanterns on walls (decorative, dim) |
| **NPCs** | Wizard (voice only — increasingly ominous speech bubbles) |
| **Objective** | Navigate through the mineshaft while avoiding/defeating enemies |
| **Interactive elements** | Mine carts (push to create distractions), lanterns (light up briefly), supply crates (contain health potion or key items), locked gates (require key from crate) |
| **Enemies** | 8-10 Stalker enemies in tight corridors — high density, forcing tactical movement |
| **Puzzle** | Spatial awareness puzzle — player must manage line-of-sight on multiple enemies simultaneously. Getting cornered = death. Use mine carts as mobile cover. |
| **Duration** | ~10-15 minutes |
| **Transition** | Exit leads to Level 4 (wide cave) |

**Map Concept:**
```
    Entrance from Level 2
            │
    ┌───────┴───────┐
    │  Rails ═══════│──┐
    │               │  │
    ├──┐    ┌───────┘  │
    │  │  E │    E     │  E = Enemy
    │  └────┤          │
    │       │    ┌─────┤
    │  ┌────┘  MC│     │  MC = Mine Cart
    │  │        └┤     │
    │  │    E    │  C  │  C = Crate
    ├──┘ ┌───────┘     │
    │    │         E   │
    │    └──┐    ┌─────┤
    │       │  E │     │
    │  ┌────┘    │     │
    │  │    ┌────┘     │
    └──┴────┴──┬───────┘
               │
         Exit to Level 4
```

### 5.4 Level 4 — The Confrontation (Boss Arena)

| Property | Detail |
|---|---|
| **Environment** | Wide, circular cave chamber with stalactites and rock pillars |
| **Size** | ~30m diameter circular arena |
| **Lighting** | Dim ambient glow (supernatural); player's wand; wizard's fire attacks illuminate surroundings |
| **NPCs** | Wizard (transforms into boss) |
| **Objective** | Defeat the wizard boss |
| **Interactive elements** | Rock pillars (cover from fireballs), health pickups (spawn periodically at edges) |
| **Enemies** | Wizard Boss (sole enemy) |
| **Puzzle** | None — pure combat encounter |
| **Duration** | ~5-8 minutes |
| **Post-fight** | Freed souls appear, guide player to true exit — game ends |

**Map Concept:**
```
         ┌────────────────────┐
       ╱                        ╲
     ╱    P     P         P       ╲
    │                              │   P = Pillar (cover)
    │         ☆ ← Wizard           │
    │        (Boss Arena)          │
    │    P                    P    │
    │                              │
     ╲      ★ ← Player spawn    ╱
       ╲    (from Level 3)     ╱
         └────────┬───────────┘
                  │
           True Exit (post-fight)
```

---

## 6. Game Mechanics — Functional Requirements

### 6.1 Player Controls

| Input | Action |
|---|---|
| `W` | Move forward |
| `A` | Move left (strafe) |
| `S` | Move backward |
| `D` | Move right (strafe) |
| `Mouse Movement` | Look around (pitch + yaw) |
| `Left Click` | Attack (fire projectile from wand) |
| `Right Click` | Toggle torch mode (wand illumination) |
| `E` | Interact with nearby object |
| `1`, `2`, `3` | Select inventory slot |
| `ESC` | Pause menu |

### 6.2 Enemy AI — "Don't Blink" Mechanic

> [!IMPORTANT]
> This is the **core horror mechanic**. Enemies (Stalkers) behave like Weeping Angels from Doctor Who.

**Rules:**
1. **When NOT in the player's field of view**: Enemy moves toward the player at `ENEMY_SPEED`.
2. **When IN the player's field of view**: Enemy freezes completely — no movement, no animation.
3. **View cone**: Defined by the camera's forward vector and a configurable FOV angle (~60°).
4. **Line of sight check**: Must also pass a raycast — if a wall is between the player and enemy, the enemy is NOT considered "seen" and will move.
5. **Attack**: When an enemy reaches the player (within 1m), it deals `ENEMY_DAMAGE` per hit (1-second cooldown between hits).
6. **Visual cues**: Enemies have glowing eyes visible from a distance, even in darkness.

### 6.3 Magic Wand (Dual-Mode Weapon)

| Mode | Activation | Behavior |
|---|---|---|
| **Attack Mode** | Left Click | Fires a fireball projectile in the camera's forward direction. Fireball travels at `FIREBALL_SPEED` m/s, deals `FIREBALL_DAMAGE` on impact. Has a `FIREBALL_COOLDOWN` between shots. Fireball emits light while traveling. |
| **Torch Mode** | Right Click (toggle) | Emits a point light centered on the player with a `TORCH_RADIUS` of 3 meters. Illuminates surrounding geometry. Can be toggled on/off. |

**Visual Representation:**
- For now, the wand is rendered as a **colored block** held in the lower-right of the screen (FPS-weapon style).
- The asset system must support **swapping the block model for a proper wand model** by replacing a single file.

### 6.4 Inventory System

- **Slots**: 3 slots, displayed at bottom-center of screen.
- **Selection**: Number keys `1`, `2`, `3`.
- **Item types**:
  - Health Potion — restores 25 HP
  - Key — used to open locked gates
  - Wand — always occupies slot 1 (cannot be dropped)
- **Pickup**: Walk near item + press `E` when prompt appears.
- **Overflow**: If inventory is full, display message "Inventory Full" briefly.

### 6.5 Health System

#### Player Health
- **Max HP**: 100
- **Damage sources**: Enemy melee attacks (10 HP), Boss fireballs (20 HP)
- **Healing**: Health potions (+25 HP), health pickups in boss arena (+15 HP)
- **Death**: HP reaches 0 → screen fades to red → "You Died" message → respawn at level checkpoint
- **HUD**: Red health bar in top-left corner

#### Boss Health
- **Max HP**: 300
- **Damage sources**: Player fireballs (15 HP per hit)
- **HUD**: Large red health bar at top-center of screen (only visible during boss fight)
- **Phases**: Boss gains new attack patterns at 66% and 33% HP thresholds

### 6.6 Collision System

- **Method**: AABB (Axis-Aligned Bounding Box) collision detection.
- **Applies to**: Player ↔ Walls, Player ↔ Entities, Projectiles ↔ Entities, Projectiles ↔ Walls.
- **Wall clipping prevention**: Player cannot pass through walls, floors, or ceilings.
- **Sliding**: When colliding with a wall at an angle, the player slides along it (not hard stop).

### 6.7 Interaction System

- **Range**: 2 meters from player to interactable object.
- **Prompt**: When within range, display a floating `[E]` letter near the object on screen.
- **Interactable objects**:
  - Treasure Chests → Opens, reveals item
  - Crates → Breaks apart, may reveal item
  - Wizard NPC → Initiates dialogue
  - Doors/Gates → Opens (if player has key)
  - Mine Carts → Pushes forward along rails
  - Wand Pickup → Adds to inventory
  - Health Pickups → Adds to HP

### 6.8 Dialogue System

- **Display**: Speech bubbles above the wizard NPC (or floating in the direction of the wizard's voice).
- **Format**: Text appears character-by-character (typewriter effect) at a configurable speed.
- **Progression**: Player presses `E` or `Space` to advance to next dialogue line.
- **Cutscene behavior**: During wizard dialogue, player controls are **disabled** (no movement/look). This is the ONLY time a "cutscene" occurs.
- **Voice-only guidance**: In Levels 2-3, wizard guidance appears as floating speech bubbles — player retains full control.

### 6.9 Lighting & Visibility

- **Base ambient**: Near-total darkness (`AMBIENT_DARKNESS = 0.05`).
- **Player torch**: Point light at player position, 3-meter radius, warm orange color.
- **Fireball light**: Each fireball emits a small light (1.5m radius) while in flight.
- **Boss attacks**: Boss fireballs emit bright red-orange light.
- **Environmental**: Occasional decorative lanterns (Level 3) with dim, flickering light (1m radius).
- **Fog**: Distance fog that fades geometry to black beyond ~5 meters. Hides draw distance and adds atmosphere.

### 6.10 Camera

- **Type**: First-person, attached to player's head position.
- **Mouse control**: Yaw (horizontal) and Pitch (vertical) rotation.
- **Pitch clamp**: -89° to +89° to prevent camera flip.
- **Sensitivity**: Configurable via `MOUSE_SENSITIVITY` constant.
- **FOV**: 70° (configurable).

---

## 7. Interactive Elements — Complete List

| Element | Location | Interaction | Effect |
|---|---|---|---|
| Torch (environmental) | Level 1 center | Visual only | Provides initial light |
| Wizard NPC | Level 1, Level 4 | `E` to talk | Triggers dialogue |
| Magic Wand (pickup) | Level 1 (from wizard) | `E` to take | Adds to inventory slot 1 |
| Treasure Chest | Levels 2, 3 | `E` to open | Reveals health potion or key |
| Crate (breakable) | Levels 2, 3 | `E` to break or attack | May reveal item |
| Health Potion (pickup) | Levels 2, 3, 4 | `E` to collect | +25 HP, goes to inventory |
| Key (pickup) | Level 3 | `E` to collect | Used on locked gate |
| Locked Gate | Level 3 | `E` with key | Opens passage |
| Mine Cart | Level 3 | `E` to push | Rolls forward, creates noise distraction for enemies |
| Rock Pillar | Level 4 | Passive (cover) | Blocks boss fireballs |
| Health Pickup (arena) | Level 4 | Walk over to collect | +15 HP, direct heal |
| Wall Torch / Lantern | Level 3 | Visual only (decorative) | Dim flickering light |
| Dead-End Sign | Level 2 | `E` to read | Flavor text: "Turn back." / "Wrong way." |
| Bones / Skulls | Levels 2, 3 | `E` to examine | Flavor text: "Someone wasn't so lucky." |

---

## 8. Audio Requirements

| Category | Sounds Needed | Notes |
|---|---|---|
| **Ambient** | Cave dripping, wind howling, distant rumble | Loop continuously, vary per level |
| **Player** | Footsteps (stone), footsteps (wood/metal for mineshaft), damage grunt | Triggered by movement/damage |
| **Wand** | Fireball cast (whoosh), fireball impact (explosion), torch ignite/extinguish | Attack and mode-switch |
| **Enemies** | Breathing/growling (ambient), movement scrape (when unobserved), attack sound | Spatial 3D audio |
| **Wizard** | Ambient hum (when near), reveal roar (transformation), boss attack cast | Dramatic moments |
| **Boss** | Phase transition sound, death scream, arena rumble | Epic encounter feel |
| **UI** | Inventory open/select, item pickup, health potion drink, chest open, interaction prompt | Feedback sounds |
| **Music** | Minimal — low drone ambient tracks. No melodic music. Silence is scarier. | Atmospheric only |

---

## 9. UI / HUD Requirements

### 9.1 In-Game HUD

```
┌──────────────────────────────────────────────────────┐
│  [██████████] ← Health Bar (top-left)                │
│                                                      │
│                                                      │
│              [Boss HP Bar] ← (top-center, Level 4)   │
│                                                      │
│                                                      │
│                        +  ← Crosshair (center)       │
│                                                      │
│                                                      │
│           "Press [E] to interact" ← Prompt           │
│                                                      │
│              [1] [2] [3] ← Inventory (bottom-center) │
└──────────────────────────────────────────────────────┘
```

### 9.2 Menus
- **Main Menu**: Title screen with "New Game", "Settings", "Quit"
- **Pause Menu**: "Resume", "Settings", "Quit to Menu"
- **Settings**: Mouse sensitivity, volume sliders, fullscreen toggle
- **Death Screen**: "You Died" + "Retry" / "Quit to Menu"
- **Victory Screen**: "You Escaped" + freed souls animation + "Quit"

---

## 10. Non-Functional Requirements

| Requirement | Target |
|---|---|
| **Frame Rate** | 60 FPS minimum on mid-range hardware |
| **Resolution** | 1280×720 minimum, 1920×1080 recommended |
| **Load Time** | < 3 seconds per level |
| **Memory** | < 512 MB RAM usage |
| **Java Version** | 17+ (LTS) |
| **OS Support** | Windows 10+, Linux (X11/Wayland), macOS 12+ |
| **Input** | Keyboard + Mouse (no gamepad required) |
| **Save System** | Not required for v1.0 (levels are short) |

---

## 11. Out of Scope (v1.0)

- Multiplayer / co-op
- Save/load game system
- Procedurally generated levels
- Advanced particle systems
- Ray tracing
- Gamepad/controller support
- Level editor
- Voice acting
- Achievement system

---

## 12. Success Criteria

1. Player can complete all 4 levels from start to finish without crashes.
2. Enemy "Don't Blink" mechanic is clearly perceptible and creates genuine tension.
3. Player vision is limited to 3-meter wand radius — darkness feels oppressive.
4. Boss fight has clear attack patterns and feels fair but challenging.
5. All interactive elements respond with visual and audio feedback.
6. Dialogue system conveys the story without traditional cutscenes.
7. Asset swap system works — replacing a texture/model file updates the game without code changes.
8. Frame rate stays above 60 FPS in all levels.

---

## 13. Phased Delivery

| Phase | Focus | Deliverables |
|---|---|---|
| **Phase 1** | Core Engine | Maven project setup, window, game loop, renderer, camera, input, basic lighting |
| **Phase 2** | Player & World | Player controller, collision, Level 1 geometry, basic HUD |
| **Phase 3** | Combat & Enemies | Wand weapon, fireball, enemy AI, health system, inventory |
| **Phase 4** | Levels 2 & 3 | Maze generation, mineshaft layout, interactables, dialogue |
| **Phase 5** | Level 4 & Boss | Boss arena, wizard boss AI, boss health bar, victory sequence |
| **Phase 6** | Polish | Audio integration, menus, death/victory screens, bug fixing, optimization |
