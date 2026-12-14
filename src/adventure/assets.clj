(ns adventure.assets)

;; # Assets: the logo and the longer screens of text.
;;
;; Data only, like world.clj.  world.clj holds the game itself (rooms,
;; items, handbook, scope views, hints); this file holds what is shown
;; around it: the logo, the start screens, the help and the replies to
;; commands nobody understands.  Short messages stay next to the code that
;; prints them.

;; ## Logo

(def logo
  "DEAD AIR in block letters, one string per line.  logo.clj animates it."
  ["██████╗ ███████╗ █████╗ ██████╗    █████╗ ██╗██████╗ "
   "██╔══██╗██╔════╝██╔══██╗██╔══██╗  ██╔══██╗██║██╔══██╗"
   "██║  ██║█████╗  ███████║██║  ██║  ███████║██║██████╔╝"
   "██║  ██║██╔══╝  ██╔══██║██║  ██║  ██╔══██║██║██╔══██╗"
   "██████╔╝███████╗██║  ██║██████╔╝  ██║  ██║██║██║  ██║"
   "╚═════╝ ╚══════╝╚═╝  ╚═╝╚═════╝   ╚═╝  ╚═╝╚═╝╚═╝  ╚═╝"])

(def tagline "             A text adventure in Clojure")

;; ## Colors
;; Numbers from the 256-color palette (232-255 are greys).  Only used on a
;; real terminal; pipes and Calva get plain text.

(def colors
  {:prompt 244     ; the > (and tuner> ...) before what you type: grey
   :input  117     ; what you type: light blue
   :room   179})   ; room names, == The studio ==: soft gold

;; ## Start screens

(def story
  "You are locked inside an AM radio station at night.  The door code is hidden in the station's own broadcast: build a superheterodyne receiver, one stage per room, and decode it to get out.

It is all dark and you can barely see, but you know there must be a blueprint hanging somewhere in a building like this, maybe in the hallway.  Then you realise it would be great fun to just explore and figure out the map yourself.")

(def how-to-play
  "How to play: read the text, then type a command and press Enter.
For example: look; n; take antenna-feed; use rf-filter
Type help any time for the list of commands.")

(def choose-mode
  "Choose a difficulty (change it later with mode):
  easy    items are marked [like-this]; hint and todo work
  medium  todo works: it says what to do next
  hard    no help but the handbook
Type easy, medium or hard (Enter for medium).")

(def modes
  "Each mode and what it says when chosen."
  {:easy   "Easy: items are marked [like-this]; hint and todo work."
   :medium "Medium: todo works; no hints, no marks."
   :hard   "Hard: no hint, todo or marks.  Tools still explain mistakes."})

;; ## Help
;; Keep it in step with dispatch/act.

(def help-text
  "Movement:
  n, s, e, w  (or north, go north, ...)   move
  u, d        (or up, down)               take the stairs
  options                                 list the exits
  jump <room>                             go to a room you have visited

Actions:
  l, look                                 describe the room again
  x, examine                              list what's here
  x, examine <thing>                      look closely at something
  take <thing> / drop <thing>             pick up / put down
  i, inventory                            what you're carrying
  use <thing>                             operate a tool or machine
  g, again                                repeat the last command

Help:
  help                                    this list
  hint                                    a clue for this room (easy mode only)
  todo                                    what to do next

Settings:
  mode                                    show the difficulty
  mode easy / medium / hard               easy: items marked, hint and todo
                                          medium: only todo works
                                          hard: no help
  time                                    time played: this session and total
  clear                                   clear the screen (or Ctrl+L)
  save                                    get a code; paste it at the start to continue
  quit                                    leave the game
Names are one word, with dashes: antenna-feed.")

;; ## Not understood

(def confused
  "Replies to a command nobody understands; one is picked at random."
  ["I don't understand."
   "The static swallows your words."
   "Nothing in the station responds to that."
   "You mutter it to yourself.  Nothing happens."
   "Dead air."])
