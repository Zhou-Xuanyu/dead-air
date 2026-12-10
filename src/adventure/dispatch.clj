(ns adventure.dispatch
  (:require [clojure.string :as str]
            [clojure.core.match :refer [match]]
            [adventure.actions :as actions]
            [adventure.tools :as tools]
            [adventure.save :as save]))

;; # Dispatch: decide which action a command means.
;;
;; Matches the command against the normal verbs and calls the right function
;; in actions (or tools/use-item for `use`).  Commands typed while using a
;; tool never come here: the tool's own REPL handles them (see tools).

;; Every word the player may use for a direction, mapped to the real one.
(def directions
  {:n :north, :north :north
   :s :south, :south :south
   :e :east,  :east  :east
   :w :west,  :west  :west
   :u :up,    :up    :up
   :d :down,  :down  :down})

;; Verbs that need exactly one thing after them (take antenna-feed).
(def object-verbs #{:take :drop :use :jump})

(def shortcuts
  "Short or other verbs and the command they stand for.  Only examine and
  use are in the help; the rest just work."
  {:l :look, :x :examine, :inspect :examine, :check :examine,
   :read :use, :operate :use, :get :take})

(def filler
  "Words dropped from a command: look at the map => look map."
  #{:at :the :a :an})

(defn expand
  "Drop filler words and replace a shortcut in the first word:
  [:x :the :map] => [:examine :map]."
  [command]
  (let [[verb & more] (remove filler command)]
    (into [(shortcuts verb verb)] more)))

;; Replies to a command nobody understands; one is picked at random.
(def confused
  ["I don't understand."
   "The static swallows your words."
   "Nothing in the station responds to that."
   "You mutter it to yourself.  Nothing happens."
   "Dead air."])

(defn act
  "Carry out command and return the new state.
  `match` tries the patterns top to bottom; the first one that fits wins."
  [state command]
  (match (expand command)
    ;; --- moving ---
    [(d :guard directions)]      (actions/go state (directions d))
    [:go (d :guard directions)]  (actions/go state (directions d))
    [:options]                   (actions/options state)
    [:jump r]                    (actions/jump state r)

    ;; --- looking ---
    [:look]                      (actions/look state)
    [:look x]                    (actions/examine state x)
    [:examine]                   (actions/inspect state)
    [:examine x]                 (actions/examine state x)

    ;; --- items ---
    [:take x]                    (actions/take-item state x)
    [:drop x]                    (actions/drop-item state x)
    [:i]                         (actions/inventory state)
    [:inventory]                 (actions/inventory state)

    ;; --- tools ---
    [:use x]                     (tools/use-item state x)

    [:hint]                      (actions/hint state)
    [:todo]                      (actions/todo state)
    [:mode]                      (actions/mode state nil)
    [:mode m]                    (actions/mode state m)
    [:save]                      (save/save-game state)
    [:time]                      (actions/show-time state)
    [:help]                      (actions/help state)
    [:h]                         (actions/help state)
    [:quit]                      (actions/quit (save/save-game state))
    [:cs225]                     (actions/cs225 state)   ; cheat, not in help

    ;; --- errors ---
    ;; a verb with nothing after it: "take"
    [(v :guard object-verbs)]
    (do (println (str (str/capitalize (name v)) " what?")) state)
    ;; a verb with 2+ words after it: "take antenna feed"
    [(v :guard object-verbs) _ _ & _]
    (do (println "Names are one word, with dashes: e.g. antenna-feed.") state)

    :else
    (do (println (rand-nth confused))
        (println "(Type help for the list of commands.)")
        state)))

(defn respond
  "g (or again) repeats the last command.  Any other command is carried
  out and remembered as the last one."
  [state command]
  (let [last (get-in state [:adventurer :last])]
    (cond
      (not (#{[:g] [:again]} command))
      (act (cond-> state
             (seq command) (assoc-in [:adventurer :last] command))
           command)

      last
      (act state last)

      :else
      (do (println "Nothing to repeat yet.")
          state))))
