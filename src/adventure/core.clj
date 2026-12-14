(ns adventure.core
  (:require [clojure.string :as str]
            [adventure.world :as world]
            [adventure.save :as save]
            [adventure.parse :as parse]
            [adventure.dispatch :as dispatch]
            [adventure.actions :as actions]
            [adventure.input :as input]
            [adventure.assets :as assets]
            [adventure.logo :as logo]
            [adventure.render :as render]
            [adventure.typing :as typing]))

;; # Dead Air: the start screen and the main REPL.
;;
;; One turn:  prompt -> read -> parse -> respond -> tick -> recur

(defn pause
  "Wait for Enter, so the player reads one page at a time."
  []
  (println)
  (input/ask "(press Enter)")
  (println))

(defn choose-mode
  "Ask a new player for the difficulty.  Enter alone picks medium."
  [state]
  (typing/type-out assets/choose-mode)
  (let [line (str/trim (str/lower-case (or (input/ask "> ") "")))
        mode (if (str/blank? line) :medium (keyword line))]
    (if (contains? assets/modes mode)
      (do (render/clear)              ; the game starts on a clean screen
          (println (assets/modes mode))
          (assoc-in state [:adventurer :mode] mode))
      (recur state))))

(defn new-game
  "The pages for a new player: story, how to play, difficulty.
  The command list isn't forced on them: how-to-play points to help."
  []
  (println)
  (render/clear)                      ; the start screens are pages, redrawn
  (typing/type-out assets/story)
  (pause)
  (render/clear)
  (typing/type-out assets/how-to-play)
  (pause)
  (render/clear)
  (choose-mode world/init-state))

(defn start-state
  "Ask for a save code.  Enter alone starts a new game;
  a bad code asks again."
  []
  (typing/type-out "Press Enter for a new game, or paste a save code.")
  (let [line (input/ask "> ")]
    (if (or (nil? line) (str/blank? line))
      (new-game)
      (if-let [state (save/decode line)]
        (do (render/clear)
            (println "Save loaded.  help shows the commands.")
            state)
        (do (println "That save code doesn't work.")
            (println "Paste it again, or press Enter for a new game.")
            (recur))))))

(defn intro
  "The start screen: the logo, then a new game or a saved one.
  Returns the starting state."
  []
  (logo/show)
  (println)
  (let [state (start-state)]
    (println)
    state))

(defn -main
  "Start the game.  Run with `clojure -M:run`."
  [& args]
  (loop [state (actions/status (actions/start-clock (intro)))]
    (println)
    (let [line (input/ask "> ")]
      (if (nil? line)
        (save/quit state)
        (let [new-state (dispatch/respond state (parse/canonicalize line))]
          (when-not (:done new-state)
            (recur (update-in new-state [:adventurer :tick] inc)))))))
  ;; In the browser the page closes as soon as the game ends:
  ;; wait, so the last lines (save code, escape message) stay readable.
  (println)
  (input/ask "Press Enter to close."))
