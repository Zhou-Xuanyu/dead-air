# Dead Air — Overview

Escape a locked AM radio station by building a receiver and decoding the
broadcast. The decoded message draws a staircase whose step heights are the
door code.

Maps and flow only. The game text is in `world.clj` (rooms, items,
handbook, hints) and `assets.clj` (logo, intro, help, ending).

## Floor 1 — front end (analog)

```
 ┌───────────┐ ┌───────────┐ ┌───────────┐
 │ 7 OFFICE  │─│ 8 SCOPE   │─│ 9 IF      │
 │ plaque +  │ │ time +    │ │   FILTER  │
 │ chassis   │ │ frequency │ │ precise,  │
 │ (clues)   │ │ domain    │ │ 455 kHz   │
 └─────┬─────┘ └─────┬─────┘ └─────┬─────┘
 ┌─────┴─────┐ ┌─────┴─────┐ ┌─────┴─────┐
 │ 4 STAIRS  │─│ 5 HALLWAY │─│ 6 TUNING  │
 │  up to    │ │ map +     │ │ LO + mixer│
 │  floor 2  │ │ credits   │ │           │
 └─────┬─────┘ └─────┬─────┘ └─────┬─────┘
 ┌─────┴─────┐ ┌─────┴─────┐ ┌─────┴─────┐
 │ 1 RF      │─│ 2 STUDIO  │─│ 3 ARCHIVE │
 │   FILTER  │ │  ★ START  │ │ handbook  │
 │ rough,    │ │ antenna,  │ │           │
 │ ~1000 kHz │ │ keypad    │ │           │
 └───────────┘ └───────────┘ └───────────┘
```

Numbered like a keyboard numpad: 1 at the bottom left. The exit keypad is
on the studio's locked door.
The signal path: 2 → 1 → 2 → 5 → 6 → 9, then up the stairs (4).

## Floor 2 — three ways to detect the message

The landing sits right above the stairs. Each row is one detector.

```
 ┌───────────┐   ┌───────────┐   ┌───────────┐
 │ OSCILLATOR│───│ MIXER     │───│ LOW-PASS  │   coherent (analog)
 │ 455 kHz,  │   │           │   │ FILTER    │
 │ phase     │   │           │   │           │
 └─────┬─────┘   └───────────┘   └───────────┘
 ┌─────┴─────┐   ┌───────────┐   ┌───────────┐
 │ LANDING   │───│ SAMPLING  │───│ COMPUTER  │   digital
 │ stairs    │   │ (ADC)     │   │ demod     │
 │ down      │   │           │   │ program   │
 └─────┬─────┘   └───────────┘   └───────────┘
 ┌─────┴─────┐   ┌───────────┐
 │ DIODE     │───│ RC FILTER │                   envelope (analog)
 │ rectifier │   │ capacitor │
 │           │   │ + resistor│
 └───────────┘   └───────────┘
```

## Flow

Each tool adds its output to the inventory; the inputs stay, so any stage
can be redone (a new result overwrites the old one).

```
        START: 2 Studio
             │
             ▼
   Explore for clues (any order)
   3 Archive (handbook) · 5 Hallway (map) · 7 Office (1000 kHz, IF 455)
             │
             ▼
   [1] RF FILTER      @ 1 RF filter
       antenna-feed → filtered-feed       (band must stop the 1910 kHz image)
             │
             ▼
   [2] TUNE           @ 6 Tuning
       filtered-feed → if-signal          (lo 1455 or lo 545)
             │
             ▼
   [3] IF FILTER      @ 9 IF filter
       if-signal → clean-if               (width 40 to 80)
             │
             ▼
   Upstairs: 4 Stairs → Landing
             │
             ▼
   [4] DETECT (pick one path)
       coherent:  Oscillator → Mixer → Low-pass
       digital:   Sampling (ADC) → Computer
       envelope:  Diode → RC filter
       clean-if → message
             │
             ▼
   Downstairs → 8 Scope: time message → staircase → code
             │
             ▼
   2 Studio keypad: enter code → ESCAPED
```

## Help commands and difficulty

- `hint` — the next hint for this room's puzzle (a ladder of four).
- `todo` — what to do next, judged by the latest signal carried.
- `mode easy | medium | hard` — easy: both work, and items in room
  descriptions are marked `[like-this]`; medium: only `todo`; hard:
  neither. Tool feedback, `examine` and the handbook work in every mode.
- A new game asks for the mode first; Enter picks medium. A loaded save
  keeps its mode.

## Saving

`save` prints a ~30-character code (Crockford base 32, with 2 check
characters). Paste it at the start screen to continue. Nothing is stored
on the server: the code packs mode, location, seen rooms, where each
movable item is, the RF band, the turn count, the hint counts and the
total time played (see `save.clj`). Changing rooms or movable items
means bumping `version`, and old codes stop loading.

`time` shows this session and the total.  Only the total goes into a
save; a session starts on the wall clock after the start screen.
