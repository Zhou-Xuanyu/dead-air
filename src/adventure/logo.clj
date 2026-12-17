(ns adventure.logo
  "The logo tunes in like a weak radio signal: static settles into the
  letters, but specks stay and the letters keep flickering.
  All frames are built first, then played one by one."
  (:require [clojure.string :as str]
            [adventure.assets :as assets]
            [adventure.input :as input]
            [adventure.render :as render :refer [reset grey static hide-cursor show-cursor up]])
  (:import [java.util Random]))

;; ## Timing

(def fps "Frames per second." 30)
(def frame-ms (quot 1000 fps))
(def settle-frames "Frames from all static to letters." (* 3.5 fps))
(def frame-count "Settling, then the logo holds a while." (long (* 6.5 fps)))
(def noise-hold "Frames each static pattern stays." 3)
(def flicker-hold "Frames each brightness stays." 5)

;; ## Noise

(defn tuned
  "How tuned in frame i is: 0 is all static; it stops at 0.97 so a few
  specks always stay."
  [i]
  (min 0.97 (/ i settle-frames)))

(defn add-noise
  "Swap some characters of lines for static; fewer as the signal tunes in.
  Spaces get static only early on."
  [lines i]
  (let [rng   (Random. (quot i noise-hold))
        level (tuned i)]
    (for [line lines]
      (apply str
             (for [ch line]
               (let [limit (if (= ch \space) (+ level 0.6) level)]
                 (if (> (.nextDouble rng) limit)
                   (nth static (.nextInt rng (count static)))
                   ch)))))))

;; ## Flicker

(defn base
  "Brightness of a character: blocks brightest, static dimmer, the ╔═╝
  lines dimmest."
  [ch]
  (cond
    (= ch \█) 0.62
    (str/includes? static (str ch)) 0.40
    :else 0.30))

(defn brightness
  "How bright frame i is: it fades in while tuning in, and now and then
  the whole frame dips."
  [i]
  (let [rng  (Random. (+ 1000003 (quot i flicker-hold)))
        fade (+ 0.4 (* 0.6 (tuned i)))
        dip  (if (< (.nextDouble rng) 0.08) 0.7 1.0)]
    (* fade dip)))

(defn add-flicker
  "Color every character of lines at the brightness of frame i."
  [lines i]
  (let [b (brightness i)]
    (for [line lines]
      (str (apply str
                  (for [ch line]
                    (if (= ch \space)
                      " "
                      (str (grey (* b (base ch))) ch))))
           reset))))

;; ## Frames and playing

(def frames
  "Every frame: the logo, then noise, then flicker; one string each."
  (vec (for [i (range frame-count)]
         (str/join "\n" (-> assets/logo
                            (add-noise i)
                            (add-flicker i))))))

(defn play
  "Draw the frames one by one in the same place: after the first, move up
  and draw over it.  The cursor is hidden meanwhile; a shutdown hook
  brings it back on Ctrl+C."
  [frames]
  (let [height (count assets/logo)
        show   #(do (print show-cursor) (flush))
        hook   (Thread. ^Runnable show)]
    (.addShutdownHook (Runtime/getRuntime) hook)
    (print hide-cursor)
    (try
      (doseq [[i frame] (map-indexed vector frames)]
        (when (pos? i)
          (print (up height)))
        (println frame)
        (flush)
        (Thread/sleep frame-ms))
      (finally
        (show)
        ;; Removing the hook fails if we are already shutting down.
        (try (.removeShutdownHook (Runtime/getRuntime) hook)
             (catch IllegalStateException _ nil))))))

(defn show
  "The logo and tagline on a clean screen; animated on a terminal."
  []
  (render/clear)
  (if (input/terminal?)
    (play frames)
    (println (str/join "\n" assets/logo)))
  (println assets/tagline))
