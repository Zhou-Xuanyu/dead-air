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

(def story
  "=============== DEAD AIR ===============
A text adventure in Clojure.

You are locked inside an AM radio station at night.  The door code is
hidden in the station's own broadcast: build a superheterodyne receiver,
one stage per room, and decode it to get out.

How to play: read the text, then type a command and press Enter.
For example:  look   n   take antenna-feed   use rf-filter")

(defn intro
  "The start screen: story, how to play, the command list.
  Waits for Enter so the list doesn't scroll away."
  []
  (println story)
  (println)
  (println actions/help-text)
  (println)
  (println "help shows this list again any time.")
  (println "Mode: hard (no hint, no todo).  Stuck?  Type mode easy.")
  (println)
  (print "Press Enter to begin.")
  (flush)
  (read-line)
  (println))

(defn -main
  "Start the game.  Run with `clojure -M:run`.
  Each iteration: prompt -> read -> parse -> respond -> tick -> recur
  ."
  [& args]
  (intro)
  (loop [state (actions/status world/init-state)]
    (print "\nNow what?\n> ")
    (flush)
    (let [line (read-line)]
      (if (nil? line)
        (actions/quit state)
        (let [new-state (dispatch/respond state (parse/canonicalize line))]
          (when-not (:done new-state)
            (recur (update-in new-state [:adventurer :tick] inc))))))))
