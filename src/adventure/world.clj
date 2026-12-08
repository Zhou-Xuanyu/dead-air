(ns adventure.world)

;; # The world — data only, no functions.
;;
;; Floor 1 (numpad layout, 1 at the bottom left):
;;
;;   7 OFFICE ─── 8 ANALYSIS ─── 9 IF-ROOM
;;      │             │              │
;;   4 STAIRS ─── 5 HALLWAY ──── 6 TUNING
;;      │             │              │
;;   1 RF-ROOM ── 2 STUDIO ★ ─── 3 SCOPE-ROOM
;;              (keypad on the locked south door)
;;
;; Floor 2 (up from the stairs):
;;
;;   A DIODE-ROOM ─── B LANDING ─── C OSC-ROOM
;;      │                              │
;;   D RC-ROOM                      E MIXER-ROOM
;;                                     │
;;                                  F LOWPASS-ROOM
;;
;; Naming: every thing has a ONE-WORD name, with dashes if needed
;; (antenna-feed).  Descriptions show it exactly as the player must type it.

;; Rooms.
;;   :title     short name, used every turn ("You are <title>.")
;;   :desc      long description, shown on the first visit and by `look`
;;   :dir       exits: direction -> room key (a labelled, directed edge)
;;   :contents  keys of everything in the room, fixtures included;
;;              hidden things are not listed until something reveals them
(def init-rooms
  {;; --- floor 1, bottom row ---
   :rf-room    {:title "in the RF filter room"
                :desc "Coils and tuning capacitors cover the walls.  An rf-filter sits on the bench: a rough band-pass for the raw antenna signal.  The stairs are north, the studio east."
                :dir {:north :stairs
                      :east  :studio}
                :contents #{:rf-filter}}
   :studio     {:title "in the studio"
                :desc "A small broadcast studio, dead silent.  A cable from the roof antenna ends in a wall-jack, and an antenna-feed hangs from it.  The hallway is north, the RF filter room west, the scope room east.  The way out, a heavy door, is locked; a keypad glows beside it."
                :dir {:north :hallway
                      :west  :rf-room
                      :east  :scope-room}
                :contents #{:wall-jack :antenna-feed :keypad}}
   :scope-room {:title "in the scope room"
                :desc "A dim room lit by one green screen.  A digital scope waits on the bench, ready to sample a signal.  The tuning room is north, the studio west."
                :dir {:north :tuning
                      :west  :studio}
                :contents #{:scope}}

   ;; --- floor 1, middle row ---
   :stairs     {:title "at the foot of the stairs"
                :desc "A narrow stairwell.  The steps lead up to the landing on the second floor.  The office is north, the hallway east, the RF filter room south."
                :dir {:up    :landing
                      :north :office
                      :east  :hallway
                      :south :rf-room}
                :contents #{}}
   :hallway    {:title "in the hallway"
                :desc "The station's central hallway.  A floor-map is pinned to the wall next to a framed list of credits.  The analysis room is north, the studio south, the stairs west, the tuning room east."
                :dir {:north :analysis
                      :south :studio
                      :west  :stairs
                      :east  :tuning}
                :contents #{:floor-map :credits}}
   :tuning     {:title "in the tuning room"
                :desc "A narrow room lined with racks.  A tuner with a big frequency dial sits on the bench, humming quietly.  The IF filter room is north, the hallway west, the scope room south."
                :dir {:north :if-room
                      :west  :hallway
                      :south :scope-room}
                :contents #{:tuner}}

   ;; --- floor 1, top row ---
   :office     {:title "in the station office"
                :desc "A cramped office.  A brass plaque hangs by the door, a cluttered desk fills the corner, and the gutted chassis of an old receiver sits on a shelf.  The analysis room is east, the stairs south."
                :dir {:east  :analysis
                      :south :stairs}
                :contents #{:plaque :desk :chassis}}
   :analysis   {:title "in the analysis room"
                :desc "Two big screens fill the wall: a waveform display and a spectrum display.  An analyzer below them shows any signal you bring.  The office is west, the IF filter room east, the hallway south."
                :dir {:west  :office
                      :east  :if-room
                      :south :hallway}
                :contents #{:analyzer}}
   :if-room    {:title "in the IF filter room"
                :desc "A clean, quiet room.  A precise if-filter, fixed at 455 kHz, sits in a shielded box.  The analysis room is west, the tuning room south."
                :dir {:west  :analysis
                      :south :tuning}
                :contents #{:if-filter}}

   ;; --- floor 2 ---
   :landing      {:title "on the second-floor landing"
                  :desc "The top of the stairs.  Two paths split here: the envelope path starts at the diode room to the west, the coherent path at the oscillator room to the east.  The stairs lead down."
                  :dir {:down :stairs
                        :west :diode-room
                        :east :osc-room}
                  :contents #{}}
   :diode-room   {:title "in the diode room"
                  :desc "The first stop on the envelope path.  A diode on the bench lets current through one way only.  The RC filter room is south, the landing east."
                  :dir {:east  :landing
                        :south :rc-room}
                  :contents #{:diode}}
   :rc-room      {:title "in the RC filter room"
                  :desc "The end of the envelope path.  An rc-filter, a capacitor and a resistor, sits on the bench.  The diode room is north."
                  :dir {:north :diode-room}
                  :contents #{:rc-filter}}
   :osc-room     {:title "in the oscillator room"
                  :desc "The first stop on the coherent path.  An oscillator with a frequency dial and a phase knob hums on the bench.  The landing is west, the mixer room south."
                  :dir {:west  :landing
                        :south :mixer-room}
                  :contents #{:oscillator}}
   :mixer-room   {:title "in the mixer room"
                  :desc "A mixer with two inputs and one output multiplies whatever you feed it.  The oscillator room is north, the low-pass room south."
                  :dir {:north :osc-room
                        :south :lowpass-room}
                  :contents #{:mixer}}
   :lowpass-room {:title "in the low-pass room"
                  :desc "The end of the coherent path.  A low-pass filter keeps only the slow part of a signal.  The mixer room is north."
                  :dir {:north :mixer-room}
                  :contents #{:low-pass}}})

;; Every thing in the game, fixtures and items alike.
;;   :name        how it is shown (always the same as its key)
;;   :desc        what `examine` prints
;;   :fixed       true = can be examined but not taken
;;   :reveals     examining it adds this item to the room (once)
;;   :reveal-text printed when that happens
;;   :tool        true = can be `use`d (opens its own REPL)
;;   :carry       true = must be carried to use it
;;   :usage       printed on entering the tool: what to type there
;;
;; The instruments for steps [1], [2], [4], [5] and the analyzer are only
;; described for now; they become tools when their REPLs are written.

(def init-items
  {;; --- studio ---
   :wall-jack    {:name "wall-jack" :fixed true
                  :desc "A coax socket labelled ANTENNA.  The antenna-feed is plugged into it: everything the roof antenna hears comes down this cable."}
   :antenna-feed {:name "antenna-feed"
                  :desc "A short patch cable carrying the raw antenna signal.  Every station on the dial is mixed together in it, a wall of hiss."}
   :keypad       {:name "keypad" :fixed true :tool true
                  :usage "Type the four-digit code."
                  :desc "A four-digit keypad beside the locked door.  The display reads: - - - -"}
   ;; --- RF filter room ---
   :rf-filter    {:name "rf-filter" :fixed true
                  :desc "A rough band-pass filter.  Two dials set its low and high edges in kHz.  It removes far-away junk before sampling."}
   ;; --- scope room ---
   :scope        {:name "scope" :fixed true
                  :desc "A digital scope.  Two knobs: sample rate (kHz) and capture window (microseconds)."}
   ;; --- hallway ---
   :floor-map    {:name "floor-map"
                  :desc "A hand-drawn map of the station:

  FLOOR 1                                   FLOOR 2

  OFFICE ---- ANALYSIS -- IF-ROOM           DIODE-ROOM -- LANDING --- OSC-ROOM
  |           |           |                 |                         |
  STAIRS ---- HALLWAY --- TUNING            RC-ROOM                   MIXER-ROOM
  |           |           |                                           |
  RF-ROOM --- STUDIO ---- SCOPE-ROOM                                  LOWPASS-ROOM

  STAIRS (up) <-> LANDING (down)"}
   :credits      {:name "credits" :fixed true
                  :desc "A framed list: \"Dead Air — a CS 296 final project.\""}
   ;; --- tuning room ---
   :tuner        {:name "tuner" :fixed true :tool true
                  :usage "Set the oscillator with: lo <kHz>"
                  :desc "A tuner: an input socket, a local oscillator (LO) dial marked in kHz, and an output marked IF.  You could use it."}
   ;; --- office ---
   :plaque       {:name "plaque" :fixed true
                  :desc "A brass plaque: \"WDAR — licensed to broadcast on 1000 kHz.\""}
   :chassis      {:name "chassis" :fixed true
                  :desc "The bare metal frame of an old receiver.  A stamped label reads: \"IF 455 kHz\"."}
   :desk         {:name "desk" :fixed true
                  :desc "A desk buried in old logbooks and coffee rings."
                  :reveals :handbook
                  :reveal-text "Under a pile of logbooks you find a handbook."}
   :handbook     {:name "handbook" :tool true :carry true
                  :usage "Type a topic: carrier, if, mixing."
                  :desc "A worn Radio Operator's Handbook.  It looks portable; you could take it and read it."}
   ;; --- analysis room ---
   :analyzer     {:name "analyzer" :fixed true
                  :desc "A waveform display and a spectrum display, side by side.  It can show any signal you carry."}
   ;; --- IF filter room ---
   :if-filter    {:name "if-filter" :fixed true
                  :desc "A precise band-pass filter, fixed at 455 kHz.  One dial sets its bandwidth in kHz."}
   ;; --- floor 2: envelope path ---
   :diode        {:name "diode" :fixed true
                  :desc "A diode.  It passes the positive half of a signal and blocks the negative half."}
   :rc-filter    {:name "rc-filter" :fixed true
                  :desc "A capacitor and a resistor.  The capacitor charges to each peak; the resistor lets it drain slowly, so the output traces the outline of the signal."}
   ;; --- floor 2: coherent path ---
   :oscillator   {:name "oscillator" :fixed true
                  :desc "An oscillator that makes a copy of the carrier.  Two knobs: frequency (kHz) and phase (degrees)."}
   :mixer        {:name "mixer" :fixed true
                  :desc "A mixer: it multiplies its two inputs together."}
   :low-pass     {:name "low-pass" :fixed true
                  :desc "A low-pass filter.  It keeps the slow message and removes the high-frequency leftover."}
   ;; --- created by the tuner (not in any room at the start) ---
   :if-signal    {:name "if-signal"
                  :desc "The station, moved to 455 kHz and finally clear of the hiss.  A calm voice repeats: \"...four... seven... two... one...\""}})

;; The player.
;;   :location   key of the current room
;;   :inventory  keys of the items being carried
;;   :tick       number of commands entered so far
;;   :seen       keys of the rooms already visited
(def init-adventurer
  {:location :studio
   :inventory #{}
   :tick 0
   :seen #{}})

;; Handbook pages, read inside the handbook's REPL.
(def handbook-topics
  {:carrier "CARRIER: every AM station sends a steady sine wave at its licensed frequency. The message rides on the carrier's amplitude."
   :if      "IF: a receiver does not re-tune its filters for every station. It moves the station to one fixed intermediate frequency (IF) and filters it there."
   :mixing  "MIXING: multiplying a station by a local oscillator (LO) makes two copies, at LO + station and at |LO - station|. To land the station on the IF: LO = station + IF, or LO = station - IF."})

;; The whole game state: one map.
(def init-state
  {:rooms init-rooms
   :items init-items
   :adventurer init-adventurer})
