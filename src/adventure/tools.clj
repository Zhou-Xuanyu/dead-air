(ns adventure.tools
  (:require [clojure.string :as str]
            [clojure.core.match :refer [match]]
            [adventure.world :as world]
            [adventure.parse :as parse]
            [adventure.actions :as actions]))

;; # Tools: each tool has its own small REPL.
;;
;; `use tuner` (in the main REPL) calls use-item, which starts tool-loop:
;;
;;   main REPL                       tool REPL
;;   > use tuner  -> use-item -> tool-loop
;;                                   tuner> lo 1455
;;                                   tuner> back     -> returns the state
;;   > (main loop continues with that state)
;;
;; - The main loop only sees ONE command (`use tuner`), so using a tool
;;   counts as one move (:tick + 1), however many commands are typed inside.
;; - Inside, only the tool's own commands, `back` and `quit` work.
;; - quit inside a tool returns a state with :done true; the main loop sees
;;   it and ends the game.
;;
;; Specific tools (tuner, keypad, handbook) come later.  This file only has
;; the generic part.

;; ## One respond function per tool

(defn keypad-respond
  "keypad> 4721  -- the right code wins the game (:done true)."
  [state command]
  (let [moves (get-in state [:adventurer :tick])]
    (if (= command [:4721])
      (do (println "The lock clicks. You step out into the night.")
          (println (str "*** You escaped in " moves " moves. ***"))
          (assoc state :done true))
      (do (println "Wrong code. Stop guessing around, you are not that lucky.")
          state))))

(defn handbook-respond
  "handbook> mixing  -- print that topic's page."
  [state command]
  (let [page   (get world/handbook-topics (first command))
        topics (str/join ", " (map name (keys world/handbook-topics)))]
    (if page
      (println page)
      (do (println "No such page.")
          (println (str "Topics: " topics))))
    state))

(defn explain-lo
  "Print why a wrong LO setting (in kHz) does not land the 1000 kHz station
  on the 455 kHz IF."
  [lo]
  (let [sum  (+ lo 1000)
        diff (abs (- lo 1000))]
    (cond
      (= lo 1000)
      (do (println "The LO equals the station.")
          (println "It mixes down to 0 kHz, not to the IF."))

      (= lo 455)
      (do (println "455 is the IF itself.")
          (println "The LO has to sit 455 kHz away from the station."))

      :else
      (do (println (str "The station lands at " sum " kHz and " diff " kHz."))
          (println "Neither is the 455 kHz IF.")))))

(defn set-lo
  "Set the oscillator to lo kHz.  The right value turns the antenna-feed
  into an if-signal."
  [state lo]
  (let [carried (get-in state [:adventurer :inventory])]
    (cond
      (nil? lo)
      (do (println "The dial is marked in kHz. Try: lo 1000")
          state)

      (contains? carried :if-signal)
      (do (println "You already have the station at the IF.")
          state)

      (not (contains? carried :antenna-feed))
      (do (println "The tuner's input is empty. Bring the antenna-feed.")
          state)

      (contains? #{1455 545} lo)              ; 1000 + 455 or 1000 - 455
      (do (println "A clear signal appears at 455 kHz.")
          (println "The antenna-feed becomes an if-signal.")
          (-> state
              (update-in [:adventurer :inventory] disj :antenna-feed)
              (update-in [:adventurer :inventory] conj :if-signal)))

      :else
      (do (explain-lo lo)
          state))))

(defn tuner-respond
  "tuner> lo 1455  -- set the oscillator; the right value turns the
  antenna-feed into an if-signal, a wrong one explains why."
  [state command]
  (match command
    [:lo n] (set-lo state (parse-long (name n)))   ; :1455 -> 1455, :abc -> nil
    :else   (do (println "The tuner takes: lo <kHz>")
                state)))

(defn tool-respond
  "Send a command typed inside a tool's REPL to that tool's respond
  function.  Returns the new state."
  [state tool command]
  (case tool
    :keypad   (keypad-respond state command)
    :handbook (handbook-respond state command)
    :tuner    (tuner-respond state command)
    (do (println "Nothing happens.")
        state)))

(defn tool-loop
  "The tool's REPL.  Runs until `back`, `quit` or end of input, then returns
  the state to whoever called it."
  [state tool]
  (loop [state state]
    (print (str (name tool) "> "))
    (flush)
    (let [line (read-line)]
      (if (nil? line)
        (actions/quit state)
        (let [command (parse/canonicalize line)]
          (cond (= command [:back]) state
                (= command [:quit]) (actions/quit state)
                :else (let [new-state (tool-respond state tool command)]
                        (if (:done new-state)
                          new-state
                          (recur new-state)))))))))

(defn use-item
  "If item is a tool the player can use here, run its REPL (tool-loop) and
  return the state it ends with.  Otherwise say why not."
  [state item]
  (let [location  (get-in state [:adventurer :location])
        here?     (contains? (get-in state [:rooms location :contents]) item)
        carrying? (contains? (get-in state [:adventurer :inventory]) item)
        {:keys [tool carry usage]} (get-in state [:items item])]
    (cond
      (not (or here? carrying?))
      (do (println "You don't see that here.")
          state)

      (not tool)
      (do (println "You can't use that.")
          state)

      (and carry (not carrying?))
      (do (println "Pick it up first.")
          state)

      :else
      (do (println usage)
          (println "(back to leave)")
          (tool-loop state item)))))
