# Dead Air — Overview

Escape a locked AM radio station by building a receiver and decoding the
broadcast. The decoded message draws a picture that shows the door code.

Maps and flow only; the details are in `DESIGN.md`.

## Floor 1 — front end

```
 ┌───────────┐ ┌───────────┐ ┌───────────┐
 │ 7 OFFICE  │─│ 8 ANALYSIS│─│ 9 IF      │
 │ clues +   │ │ waveform +│ │   FILTER  │
 │ handbook  │ │ spectrum  │ │ precise,  │
 │           │ │           │ │ 455 kHz   │
 └─────┬─────┘ └─────┬─────┘ └─────┬─────┘
 ┌─────┴─────┐ ┌─────┴─────┐ ┌─────┴─────┐
 │ 4 STAIRS  │─│ 5 HALLWAY │─│ 6 TUNING  │
 │  up to    │ │ floor map │ │ LO + mixer│
 │  floor 2  │ │ + credits │ │           │
 └─────┬─────┘ └─────┬─────┘ └─────┬─────┘
 ┌─────┴─────┐ ┌─────┴─────┐ ┌─────┴─────┐
 │ 1 RF      │─│ 2 STUDIO  │─│ 3 SCOPE   │
 │   FILTER  │ │  ★ START  │ │   / ADC   │
 │ rough,    │ │ antenna   │ │ sampling  │
 │ ~1000 kHz │ │           │ │           │
 └───────────┘ └─────┬─────┘ └───────────┘
               ┌─────┴─────┐
               │  0 EXIT   │
               │  keypad   │
               └───────────┘
```

Numbered like a keyboard numpad: 1 at the bottom left, 0 (exit) below 2.
The signal path snakes through in order: 2 → 1 → 2 → 3 → 6 → 9.

## Floor 2 — demodulation

```
 ┌───────────┐   ┌───────────┐   ┌───────────┐
 │ A DIODE   │───│ B LANDING │───│ C OSCILLA-│
 │ rectifier │   │ stairs    │   │   TOR     │
 │           │   │ down      │   │ 455 kHz,  │
 │           │   │           │   │ phase     │
 └─────┬─────┘   └───────────┘   └─────┬─────┘
 ┌─────┴─────┐                   ┌─────┴─────┐
 │ D RC      │                   │ E MIXER   │
 │ FILTER    │                   │           │
 │ capacitor │                   │           │
 │ + resistor│                   │           │
 └───────────┘                   └─────┬─────┘
                                 ┌─────┴─────┐
                                 │ F LOW-PASS│
                                 │ FILTER    │
                                 └───────────┘

   envelope path  ← A → D        coherent path  C → E → F →
```

## Flow

```
        START: 2 Studio
             │
             ▼
   Explore for clues (any order)
   5 Hallway · 7 Office
             │
             ▼
   [1] RF FILTER      @ 1 RF filter
       antenna feed → filtered feed
             │
             ▼
   [2] SAMPLE         @ 3 Scope / ADC
       filtered feed → captured samples
             │
             ▼
   [3] TUNE           @ 6 Tuning
       captured samples → IF signal
             │
             ▼
   [4] IF FILTER      @ 9 IF filter
       IF signal → clean IF signal
             │
             ▼
   Upstairs: 4 Stairs → B Landing
             │
             ▼
   [5] DEMODULATE (pick one path)
       envelope:  A Diode → D RC filter
       coherent:  C Oscillator → E Mixer → F Low-pass
       clean IF signal → recovered message
             │
             ▼
   Downstairs → 8 Analysis: view message → picture → code
             │
             ▼
   0 EXIT: enter code → ESCAPED
```
