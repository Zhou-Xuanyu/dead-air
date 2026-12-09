(ns adventure.actions
  (:require [clojure.string :as str]
            [adventure.world :as world]))

;; # Actions: what the player does while walking around.
;;
;; | Function    |  Status |
;; |-------------+---------|
;; | status      |  done   |
;; | look        |  done   |
;; | inspect     |  done   |
;; | examine     |  done   |
;; | take-item   |  done   |
;; | drop-item   |  done   |
;; | inventory   |  done   |
;; | hint        |  done   |
;; | todo        |  done   |
;; | mode        |  done   |
;; | help        |  done   |
;; | options     |  done   |
;; | go          |  done   |
;; | jump        |  done   |
;; | cs225       |  done   |
;; | quit        |  done   |

;; ## Helpers (shared with tools)

(defn has?
  "Is the player carrying item?"
  [state item]
  (contains? (get-in state [:adventurer :inventory]) item))

(defn in-room?
  "Is item in the room the player is standing in?"
  [state item]
  (let [location (get-in state [:adventurer :location])]
    (contains? (get-in state [:rooms location :contents]) item)))

;; ## Looking

(defn highlight
  "Put [brackets] around each item the text names, as a whole word."
  [text items]
  (reduce (fn [text item]
            (str/replace text
                         (re-pattern (str "(?<![\\w-])" (name item)
                                          "(?![\\w-])"))
                         (str "[" (name item) "]")))
          text
          items))

(defn room-desc
  "The room's :desc; in easy mode, with the items in it marked."
  [state room]
  (if (= :easy (get-in state [:adventurer :mode]))
    (highlight (:desc room) (:contents room))
    (:desc room)))

(defn header
  "\"in the archive\" => \"== The archive ==\""
  [room]
  (let [title (str/replace (:title room) #"^(in|at|on) " "")]
    (str "== " (str/upper-case (subs title 0 1)) (subs title 1) " ==")))

(defn status
  "Print the room's header; add the long :desc on the first visit.
  Marks the room as seen."
  [state]
  (let [location (get-in state [:adventurer :location])
        room     (get-in state [:rooms location])
        seen?    (contains? (get-in state [:adventurer :seen]) location)]
    (println (header room))
    (when-not seen?
      (println (str "\n" (room-desc state room))))
    (update-in state [:adventurer :seen] conj location)))

(defn look
  "Print the room's header and full description again."
  [state]
  (let [room (get-in state [:rooms (get-in state [:adventurer :location])])]
    (println (str (header room) "\n\n" (room-desc state room)))
    state))

(defn inspect
  "List the names of everything in the room you can interact with."
  [state]
  (let [location (get-in state [:adventurer :location])
        contents (get-in state [:rooms location :contents])]
    (if (empty? contents)
      (println "There's nothing here.")
      (println (str "You notice: "
                    (->> contents
                         (map name)          ; :wall-jack -> "wall-jack"
                         sort                ; sets have no order; sort it
                         (str/join ", "))    ; "antenna-feed, keypad, wall-jack"
                    ".")))
    state))

(defn examine
  "Print one thing's :desc.  If it :reveals something, add that to the room
  (only once)."
  [state item]
  (let [location  (get-in state [:adventurer :location])
        here?     (in-room? state item)
        carrying? (has? state item)
        {:keys [desc reveals reveal-text]} (get-in state [:items item])]
    (cond
      (not (or here? carrying?))
      (do (println "You are hallucinating. You don't see that here.")
          state)

      (nil? reveals)
      (do (println desc)
          state)

      :else
      (do (println desc)
          (println reveal-text)
          (-> state
              (update-in [:rooms location :contents] conj reveals)
              (update-in [:items item] dissoc :reveals))))))

;; ## Items

(defn take-item
  "Move item from the room to the inventory.  Fixed things refuse."
  [state item]
  (let [location  (get-in state [:adventurer :location])
        here?     (in-room? state item)
        carrying? (has? state item)
        fixed?    (get-in state [:items item :fixed])]
    (cond
      carrying?
      (do (println "You already have it.")
          state)

      (not here?)
      (do (println "You are hallucinating. You don't see that here.")
          state)

      fixed?
      (do (println "That stays where it is.")
          state)

      :else
      (do (println (str "You picked up the " (name item) "."))
          (-> state
              (update-in [:rooms location :contents] disj item)
              (update-in [:adventurer :inventory] conj item))))))

(defn drop-item
  "Move item from the inventory to the current room."
  [state item]
  (let [location  (get-in state [:adventurer :location])
        carrying? (has? state item)]
    (cond
      (not carrying?)
      (do (println "It's funny that you want to drop something that you do not have.")
          state)

      :else
      (do (println (str "You dropped the " (name item) "."))
          (-> state
              (update-in [:rooms location :contents] conj item)
              (update-in [:adventurer :inventory] disj item))))))

(defn inventory
  "List what the player is carrying."
  [state]
  (let [carried (get-in state [:adventurer :inventory])]
    (if (empty? carried)
      (println "Looks like you don't have anything at all.")
      (println (str "You are carrying: "
                    (->> carried
                         (map name)
                         sort
                         (str/join ", "))
                    "."))))
  state)

;; ## Help

(def help-text
  "Commands:
  help                                    this list
  n, s, e, w  (or north, go north, ...)   move
  u, d        (or up, down)               take the stairs
  options                                 list the exits
  jump <room>                             go to a room you have visited
  l, look                                 describe the room again
  inspect                                 list what's here
  x, examine <thing>                      look closely at something
  take <thing> / drop <thing>             pick up / put down
  i, inventory                            what you're carrying
  use <thing> / read <thing>              operate a tool, read a book
  hint                                    a clue for this room (easy mode only)
  todo                                    what to do next
  mode                                    show the difficulty
  mode easy / medium / hard               easy: items marked, hint and todo
                                          medium: only todo works
                                          hard: no help
  time                                    time played: this session and total
  save                                    get a code; paste it at the start to continue
  quit                                    leave the game
Names are one word, with dashes: antenna-feed.")

(defn help
  "Print the list of commands.  Keep help-text in step with dispatch/respond."
  [state]
  (println help-text)
  state)

;; ## Hints

(defn next-step
  "Where to go next, judged by the signal form the player carries."
  [state]
  (let [carried (get-in state [:adventurer :inventory])
        step    (first (filter #(contains? carried (first %)) world/next-steps))]
    (if step
      (second step)
      world/first-step)))

(defn hint
  "The next hint of this room's ladder (the last one repeats).
  Easy mode only."
  [state]
  (let [location (get-in state [:adventurer :location])
        mode     (get-in state [:adventurer :mode])
        ladder   (get world/room-hints location)
        given    (get-in state [:adventurer :hints location] 0)]
    (cond
      (not= mode :easy)
      (do (println (str "No hints in " (name mode) " mode. (mode easy turns them on.)"))
          state)

      (nil? ladder)
      (do (println "No hints for this room. Try todo.")
          state)

      :else
      (let [last-i (dec (count ladder))
            i      (min given last-i)]           ; past the end: repeat the last
        (println (str "Hint " (inc i) "/" (count ladder) ": " (nth ladder i)))
        (assoc-in state [:adventurer :hints location] (inc given))))))

(defn todo
  "What to do next, judged by the signal the player carries.
  Easy and medium mode."
  [state]
  (if (= (get-in state [:adventurer :mode]) :hard)
    (println "No todo in hard mode. (mode medium turns it on.)")
    (println (next-step state)))
  state)

;; ## Difficulty

(def modes
  "Each mode and what it says when chosen."
  {:easy   "Easy: items are marked [like-this]; hint and todo work."
   :medium "Medium: todo works; no hints, no marks."
   :hard   "Hard: no hint, todo or marks.  Tools still explain mistakes."})

(defn mode
  "mode        -- show the current mode.
  mode hard   -- change it."
  [state new-mode]
  (let [current (get-in state [:adventurer :mode])]
    (cond
      (nil? new-mode)
      (do (println (str "Mode: " (name current) ". Change it with: mode easy, mode medium or mode hard."))
          state)

      (contains? modes new-mode)
      (do (println (get modes new-mode))
          (assoc-in state [:adventurer :mode] new-mode))

      :else
      (do (println "Modes: easy, medium, hard.")
          state))))

;; ## Time played (wall clock)
;; Only :time-before (earlier sessions) and :session-start are stored;
;; everything else is computed, so nothing can get out of sync.

(defn now-seconds [] (quot (System/currentTimeMillis) 1000))

(defn start-clock
  "Mark the start of this session.  Called once, after the start screen."
  [state]
  (assoc-in state [:adventurer :session-start] (now-seconds)))

(defn session-seconds [state]
  (if-let [start (get-in state [:adventurer :session-start])]
    (- (now-seconds) start)
    0))

(defn total-seconds [state]
  (+ (get-in state [:adventurer :time-before]) (session-seconds state)))

(defn format-time
  "3725 -> \"1h 02m 05s\",  125 -> \"2m 05s\""
  [secs]
  (let [h (quot secs 3600)
        m (quot (mod secs 3600) 60)
        s (mod secs 60)]
    (if (pos? h)
      (format "%dh %02dm %02ds" h m s)
      (format "%dm %02ds" m s))))

(defn show-time
  "time -- this session and the total, saves included."
  [state]
  (println (str "This session: " (format-time (session-seconds state))
                ".  Total: " (format-time (total-seconds state)) "."))
  state)

;; ## Moving and quitting

(defn options
  "List the exits: direction and the room behind it."
  [state]
  (let [location (get-in state [:adventurer :location])]
    (doseq [[dir dest] (get-in state [:rooms location :dir])]
      (println (str (name dir) ": "
                    ;; "in the hallway" -> "the hallway"
                    (str/replace (get-in state [:rooms dest :title]) #"^(in|at|on) " ""))))
    state))

(defn go
  "Move in direction dir if the room has an exit that way, then show the new
  room with `status`."
  [state dir]
  (let [location (get-in state [:adventurer :location])
        dest     (get-in state [:rooms location :dir dir])]   ; nil = no exit
    (if (nil? dest)
      (do (println "You can't go that way.")
          state)
      (status (assoc-in state [:adventurer :location] dest)))))

(defn jump
  "Go straight to a room the player has already visited, by its one-word
  name (as on the map: jump scope-room)."
  [state room]
  (let [location (get-in state [:adventurer :location])
        seen     (get-in state [:adventurer :seen])
        visited  (str/join ", " (sort (map name seen)))]
    (cond
      (= room location)
      (do (println "You are already there.")
          state)

      (not (contains? seen room))
      (do (if (contains? (:rooms state) room)
            (println "You haven't been there yet. Walk there first.")
            (println "There's no room by that name."))
          (println (str "You can jump to: " visited "."))
          state)

      :else
      (status (assoc-in state [:adventurer :location] room)))))

;; ## Cheat (for debugging; not in help)

(defn cs225
  "Mark every room as visited, so `jump` can go anywhere, and give the
  player the map and the handbook."
  [state]
  (let [rooms (keys (:rooms state))
        gifts #{:map :handbook}
        ;; take the gifts out of whichever room holds them
        state (reduce (fn [s r] (update-in s [:rooms r :contents] #(apply disj % gifts)))
                      state
                      rooms)]
    (println "Cheat on: every room counts as visited.")
    (println "You now carry the map and the handbook.")
    (-> state
        (assoc-in [:adventurer :seen] (set rooms))
        (update-in [:adventurer :inventory] into gifts))))

(defn quit
  "Say goodbye and mark the game as done, which stops the main loop."
  [state]
  (println "Goodbye!")
  (assoc state :done true))
