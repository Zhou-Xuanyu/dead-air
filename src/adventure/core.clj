(ns adventure.core
  (:require [adventure.world :as world]
            [adventure.parse :as parse]
            [adventure.dispatch :as dispatch]
            [adventure.actions :as actions]))

;; # Dead Air — the main REPL.
;;
;; This file only runs the loop.  Everything else lives in:
;;   world     the data: rooms, items, starting state
;;   parse     typed text -> command
;;   dispatch  command -> which action
;;   actions   what you do while walking around
;;   tools     using an instrument: its own small REPL
;;
;; One turn:  prompt -> read -> parse -> respond -> tick -> recur

(defn -main
  "Start the game.  Run with `clojure -M:run`.
  Each iteration: prompt -> read -> parse -> respond -> tick -> recur
  ."
  [& args]
  (println "Type help for a list of commands.")
  (println "Mode: hard (no hint, no todo). Stuck? Type mode easy.\n")
  (loop [state (actions/status world/init-state)]
    (print "\nNow what?\n> ")
    (flush)
    (let [line (read-line)]
      (if (nil? line)
        (actions/quit state)
        (let [new-state (dispatch/respond state (parse/canonicalize line))]
          (when-not (:done new-state)
            (recur (update-in new-state [:adventurer :tick] inc))))))))
