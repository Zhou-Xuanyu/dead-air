# Dead Air

A text adventure in Clojure. You are locked inside an AM radio station at
night. The door code is hidden in the station's own broadcast: build a
superheterodyne receiver, one stage per room, and decode it to get out.
Simple as that.

Final project for CS 225 honors (Fall 2026).

## Run

You need Java and the [Clojure CLI](https://clojure.org/guides/install_clojure).

```
clojure -M:run
```

You will figure out how to play once the game starts: every clue and
guide is inside it, though some are hidden.

## Play online

To make it easier for sharing and getting feedback, I also host the game
[online](https://deadair.sunnyrains.com) through `ttyd`.

## Project layout

```
src/adventure/
  core.clj       start screen and the main loop: read, parse, respond
  input.clj      typed input: line editing and history (JLine)
  parse.clj      typed line -> command vector
  dispatch.clj   command -> action or tool
  actions.clj    walking around: look, take, go, hint, todo, mode, time ...
  tools.clj      each tool's own prompt and the receiver physics
  save.clj       save codes: game state <-> 35-character code
  world.clj      all rooms, items, handbook pages and hints (data only)
  assets.clj     logo, start screens, help text (data only)
  render.clj     drawing on the terminal: colors, clearing the screen
  logo.clj       the logo's tune-in animation
  typing.clj     intro and ending typed out letter by letter
```

## A few words about saving

For easier sharing and resuming when played online, the game's saving
mechanism takes inspiration from [Falstad](https://www.falstad.com/circuit/).
Basically, the whole state of the game is encoded into a base32 code of 35
chars, and players can restore the state by entering this code, which I
think is actually quite nice.

## And the new logo

The animated logo and the typing effect are inspired by the video
[Terminal is All You Need](https://www.youtube.com/watch?v=hKXsGZGeOic)
from [Tsoding](https://www.youtube.com/@TsodingDaily). Lots of good coding
tricks and hacks. Also, unlike the video, where each frame is calculated at
runtime, I learned from the CS 225 mp_traversals way: first generate the
whole vector of frames (strings in this case), then use a helper to render
them, which is cleaner considering our animation is fairly short.

## The game

If you are an ECE student at UIUC and have taken ECE 210, this game may
look very familiar: it is inspired by the course, especially its five
labs. Everyone says the course is hard; I hope turning it into a game
makes learning it more fun.

If you don't have an electrical background, even better. Learning how an
AM radio works is one of the most satisfying experiences I have had in
ECE so far. Every component is fairly simple, and with some beautiful
math we can suddenly hear sound out of thin air. However, there is only
so much I could put into the game with my limited time during finals, so
working out exactly how everything works with zero background will be
challenging. I highly recommend keeping a browser open while you play, or
watching a YouTube video first to get the general picture of a
superheterodyne receiver. The game also covers sampling and aliasing, if
you end up on the digital path. Anyway, I hope you have fun.

## Thanks

- My dear friend Ermes W., who rewrote the whole text of the game, which I
  consider the soul of any text adventure game. I totally enjoy playing the
  game like reading a novel.
- Prof. Wei He, my ECE 210 instructor: a very nice person and a great
  teacher, even though I missed too many lectures.
- Prof. Mattox Beckman, instructor of the CS 225 honors section, for
  introducing this interesting language.
- All my other friends who tried the game and gave me valuable feedback to
  make it better.
