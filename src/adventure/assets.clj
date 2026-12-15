(ns adventure.assets
  "Data only: the logo, colors and longer screens of text.  The game itself
  is in world.clj; short messages stay next to the code that prints them.")

;; ## Logo

(def logo
  "DEAD AIR in block letters, one string per line."
  ["██████╗ ███████╗ █████╗ ██████╗    █████╗ ██╗██████╗ "
   "██╔══██╗██╔════╝██╔══██╗██╔══██╗  ██╔══██╗██║██╔══██╗"
   "██║  ██║█████╗  ███████║██║  ██║  ███████║██║██████╔╝"
   "██║  ██║██╔══╝  ██╔══██║██║  ██║  ██╔══██║██║██╔══██╗"
   "██████╔╝███████╗██║  ██║██████╔╝  ██║  ██║██║██║  ██║"
   "╚═════╝ ╚══════╝╚═╝  ╚═╝╚═════╝   ╚═╝  ╚═╝╚═╝╚═╝  ╚═╝"])

(def tagline "             A text adventure in Clojure")

;; ## Ending

(def ending
  "Typed out when the door opens."
  "Which one should I pay regard to? The abrasive electronic sound indication, or the click of the latch bolt? And of course I would step out into the light, but what light? Moonlight, starlight, or the LED light of an empty dressing room, the brightest of all? I remember that LED light. I have never seen light this cold, light getting further away from me so readily. Regardless, I’m outside, or out, or out of it. My parents aren’t working in radio stations anymore, they’ve retired, and after this day there is no more reason to come back, that’s the only thing I’m certain of.")

;; ## Colors

(def colors
  "256-color palette numbers: prompt grey, input light blue, room names gold."
  {:prompt 244
   :input  117
   :room   179})

;; ## Start screens

(def story
  "In some ways there is no difficulty in this situation: I know I’m in an AM radio station because my parents used to work there, and more often than not, they took me with them, thus an obsession arose. In some ways there is no confusion in this situation: I need to get out, and the only door that leads outside is locked by a keypad lock, and naturally I need the code. There is a note on a wall under the only light left on around me: Dear employees, if, for whatever reason, you still remain in the station after the gates are locked at 6 p.m., please do not panic. The emergency exit code is broadcast on loop on the station’s own frequency after that and you only need to recover the exit code from the AM radio station’s signal to know how to get out. You advised this, and we listened! You have the fun puzzles, and we don’t give the password away to intruders! Thank you for this amazing Idea! This I can do, and I guess it retrospectively means that I am not a trespasser, I said to myself, or the empty space, and a polyphony of echoes replied, glaringly, brushingly like sirens, like alarms. Time to get to work, I thought.")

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
  memory                                  list the exits
  revisit <room>                          go to a room you have visited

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
