> **This branch is archived.**  It is my solo version, as graded for
> CS 225 honors.  Active development is on
> [`main`](https://github.com/Zhou-Xuanyu/dead-air/tree/main).
>
> As introduced below, the whole game started as a final project for
> CS 225 honors.  I really like the idea of the game, and things are
> growing.  At first I only shared the project with my friends for
> feedback.  Some of them gave very good ideas that I had never thought
> of, and some of them are programmers who gave very good technical
> advice.  So I thought: instead of taking their thoughts and hiding a
> thanks page in the game, why not let them contribute directly through
> PRs?  We can work together to make the game better and more fun.
>
> However, this game started as "homework", so I am keeping my solo
> version archived here for easier grading.  Without the course
> requirements, we can also change the game more freely.
>
> So this is it.  Thanks again to Prof. Mattox Beckman and all the
> course staff; I really enjoyed CS 225 this semester.  I hope you will
> try our later work too: friends who study English literature are
> rewriting the text, so it reads more like a novel.

# Dead Air

A text adventure in Clojure. You are locked inside an AM radio station at
night. The door code is hidden in the station's own broadcast: build a
superheterodyne receiver, one stage per room, and decode it to get out.
Simple as that.

Final project for CS 225 honors (Fall 2026).

## Run

You need Java and the [Clojure CLI](https://clojure.org/guides/install_clojure).
This is not the default branch.  To run this version:

```
git clone -b solo https://github.com/Zhou-Xuanyu/dead-air.git
cd dead-air
clojure -M:run
```

Already cloned?  Run `git switch solo` first.

You will figure out how to play once the game starts: every clue and
guide is inside it, though some are hidden.

## Play online

To make it easier for sharing and getting feedback, I also host the game
[online](https://deadair.sunnyrains.com) through `ttyd`.

Note: the online version runs the active branch (`main`), so it may
differ from this one.

## Project layout

```
src/adventure/
  core.clj       start screen and the main loop: read, parse, respond
  parse.clj      typed line -> command vector
  dispatch.clj   command -> action or tool
  actions.clj    walking around: look, take, go, hint, todo, mode, time ...
  tools.clj      each tool's own prompt and the receiver physics
  save.clj       save codes: game state <-> 35-character code
  world.clj      all rooms, items, handbook pages and hints (data only)
```

## A few words about saving

For easier sharing and resuming when played online, the game's saving
mechanism takes inspiration from [Falstad](https://www.falstad.com/circuit/).
Basically, the whole state of the game is encoded into a base32 code of 35
chars, and players can restore the state by entering this code, which I
think is actually quite nice.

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
