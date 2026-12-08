(ns adventure.world)

;; # The world — data only, no functions.
;;
;; Prototype map (3 rooms):
;;
;;   OFFICE ─── STUDIO ★ ─── TUNING
;;           (keypad on the south door)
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
  {:studio {:title "in the studio"
            :desc "A small broadcast studio, dead silent.  A cable from the roof antenna ends in a wall-jack, and an antenna-feed hangs from it.  The heavy door to the south is locked; a keypad glows beside it.  Doorways lead west and east."
            :dir {:west :office
                  :east :tuning}
            :contents #{:wall-jack :antenna-feed :keypad}}
   :office {:title "in the station office"
            :desc "A cramped office.  A brass plaque hangs by the door, a cluttered desk fills the corner, and the gutted chassis of an old receiver sits on a shelf.  The studio is back to the east."
            :dir {:east :studio}
            :contents #{:plaque :desk :chassis}}
   :tuning {:title "in the tuning room"
            :desc "A narrow room lined with racks.  A tuner with a big frequency dial sits on the bench, its oscillator humming.  The studio is back to the west."
            :dir {:west :studio}
            :contents #{:tuner}}})

;; Every thing in the game, fixtures and items alike.
;;   :name        how it is shown (always the same as its key)
;;   :desc        what `examine` prints
;;   :fixed       true = can be examined but not taken
;;   :reveals     examining it adds this item to the room (once)
;;   :reveal-text printed when that happens
;;   :tool        true = can be `use`d (opens its own REPL)
;;   :carry       true = must be carried to use it
;;   :usage       printed on entering the tool: what to type there

(def init-items
  {;; --- studio ---
   :wall-jack    {:name "wall-jack" :fixed true
                  :desc "A coax socket labelled ANTENNA.  The antenna-feed is plugged into it: everything the roof antenna hears comes down this cable."}
   :antenna-feed {:name "antenna-feed"
                  :desc "A short patch cable carrying the raw antenna signal.  Every station on the dial is mixed together in it, a wall of hiss."}
   :keypad       {:name "keypad" :fixed true :tool true
                  :usage "Type the four-digit code."
                  :desc "A four-digit keypad beside the south door.  The display reads: - - - -"}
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
   ;; --- tuning room ---
   :tuner        {:name "tuner" :fixed true :tool true
                  :usage "Set the oscillator with: lo <kHz>"
                  :desc "A tuner: an input socket, a local oscillator (LO) dial marked in kHz, and an output marked IF.  You could use it."}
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
