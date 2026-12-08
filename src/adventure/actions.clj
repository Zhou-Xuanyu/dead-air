(ns adventure.actions
  (:require [clojure.string :as str]))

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
;; | help        |  done   |
;; | go          |  done   |
;; | quit        |  done   |

;; ## Looking

(defn status
  "Print \"You are <title>.\"; add the long :desc on the first visit.
  Marks the room as seen."
  [state]
  (let [location (get-in state [:adventurer :location])
        room     (get-in state [:rooms location])
        seen?    (contains? (get-in state [:adventurer :seen]) location)]
    ;; if seen print title only else pritn title and description
    (if seen?
      (println (str "You are " (:title room) "."))
      (println (str "You are " (:title room) ".\n\n" (:desc room))))
    ;; update seen
    (update-in state [:adventurer :seen] conj location)))

(defn look
  "Print the room's full description again."
  [state]
  (let [location (get-in state [:adventurer :location])
        desc     (get-in state [:rooms location :desc])]
    (println desc)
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
        here?     (contains? (get-in state [:rooms location :contents]) item)
        carrying? (contains? (get-in state [:adventurer :inventory]) item)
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
        here?     (contains? (get-in state [:rooms location :contents]) item)
        carrying? (contains? (get-in state [:adventurer :inventory]) item)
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
        carrying? (contains? (get-in state [:adventurer :inventory]) item)]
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
  n, s, e, w  (or north, go north, ...)   move
  u, d        (or up, down)               take the stairs
  look                                    describe the room again
  inspect                                 list what's here
  examine <thing>                         look closely at something
  take <thing> / drop <thing>             pick up / put down
  i, inventory                            what you're carrying
  use <thing> / read <thing>              operate a tool, read a book
  help                                    this list
  quit                                    leave the game
Names are one word, with dashes: antenna-feed.")

(defn help
  "Print the list of commands.  Keep help-text in step with dispatch/respond."
  [state]
  (println help-text)
  state)

;; ## Moving and quitting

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

(defn quit
  "Say goodbye and mark the game as done, which stops the main loop."
  [state]
  (println "Goodbye!")
  (assoc state :done true))
