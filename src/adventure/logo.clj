(ns adventure.logo
  (:require [clojure.string :as str]
            [adventure.assets :as assets]
            [adventure.input :as input])
  (:import [java.util Random]))

;; # Logo: the title tunes in like a weak radio signal.
;;
;; Static settles into the letters over a few seconds, but never quite
;; clears: a few specks stay and the letters keep flickering.  Only greys,
;; from the 24 greys of the 256-color palette (232 = black .. 255 = white).
;;
;; An animation is just frames: draw the logo, move the cursor back up to
;; its first line, draw the next frame over it, wait 1/30 s, repeat.
;; Pipes, tests and Calva get the plain logo, without escape codes.

(def esc "\u001b[")
(def reset (str esc "0m"))

(defn grey
  "Escape code for a grey; level 0 is black, 1 is white."
  [level]
  (str esc "38;5;" (+ 232 (Math/round (* 23.0 (max 0.0 (min 1.0 level))))) "m"))

(def static "░▒▓")

(defn base
  "How bright a character is when the signal is clean: the solid blocks
  brighter than the thin ╔═╝ lines, which gives the letters depth."
  [ch]
  (if (= ch \█) 0.62 0.30))

(def width (count (first assets/logo)))

;; Timing: tune these to change the feel.
(def settle-seconds 3.5)   ; static -> letters
(def play-seconds   6.5)   ; whole animation: settling, then the logo holds
                           ; on its own a while before the start screen
(def static-rate    10)    ; new static pattern per second
(def flicker-rate   6)     ; new flicker pattern per second

(defn frame
  "The logo at t seconds, as one string per line.
  settle goes 0 -> 0.97: the chance that a letter shows itself, not static.
  The random generators are seeded by time, so a pattern holds for a
  moment (see static-rate and flicker-rate) instead of changing
  every frame; that reads as flicker, not noise."
  [t]
  (let [settle  (min 0.97 (/ t settle-seconds))
        fade    (+ 0.4 (* 0.6 settle))               ; dim at first
        noise   (Random. (long (* t static-rate)))
        flicker (Random. (+ 1000003 (long (* t flicker-rate))))
        strips  (vec (repeatedly (inc (quot width 4)) #(.nextDouble flicker)))
        dip     (if (< (.nextDouble flicker) 0.08) 0.18 0.0)  ; the whole signal sags
        speck   #(str (grey (+ 0.25 (* 0.3 (.nextDouble noise))))
                      (nth static (.nextInt noise (count static))))]
    (for [line assets/logo]
      (str (str/join
            (for [[x ch] (map-indexed vector line)]
              (let [roll (.nextDouble noise)]
                (cond
                  (and (not= ch \space) (> roll settle))  (speck)
                  (and (= ch \space) (> roll (+ settle 0.6))) (speck)
                  (= ch \space) " "
                  :else (str (grey (- (+ (* fade (base ch))
                                         (* 0.10 (- (strips (quot x 4)) 0.5)))
                                      dip))
                             ch)))))
           reset))))

(defn animate
  "Play the logo for seconds, then leave the last frame on screen.
  The cursor is hidden meanwhile; it comes back even if the game is
  stopped halfway (Ctrl+C), through the shutdown hook."
  [seconds]
  (let [height  (count assets/logo)
        show    #(do (print (str esc "?25h")) (flush))
        hook    (Thread. ^Runnable show)
        start   (System/currentTimeMillis)]
    (.addShutdownHook (Runtime/getRuntime) hook)
    (print (str esc "?25l"))
    (try
      (loop [first? true]
        (let [t (/ (- (System/currentTimeMillis) start) 1000.0)]
          (when-not first?
            (print (str esc height "A")))             ; back up to line one
          (println (str/join "\n" (frame t)))
          (flush)
          (when (< t seconds)
            (Thread/sleep 33)                          ; ~30 frames a second
            (recur false))))
      (finally
        (show)
        (try (.removeShutdownHook (Runtime/getRuntime) hook)
             (catch IllegalStateException _ nil))))))     ; already shutting down

(defn clear
  "Wipe the screen and start at the top, so a page is redrawn instead of
  pushed up.  Only on a terminal."
  []
  (when (input/terminal?)
    (print (str esc "2J" esc "H"))
    (flush)))

(defn show
  "The logo and the tagline on a fresh screen: animated on a terminal,
  plain otherwise."
  []
  (clear)
  (if (input/terminal?)
    (animate play-seconds)
    (println (str/join "\n" assets/logo)))
  (println assets/tagline))

(comment
  ;; Try it from the REPL (Calva/Conjure shows the plain logo):
  (show)
  (frame 0.0)
  (frame 5.0))
