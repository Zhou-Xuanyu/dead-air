(ns adventure.logo
  "The logo tunes in like a weak radio signal: static settles into the
  letters, but specks stay and the letters keep flickering."
  (:require [clojure.string :as str]
            [adventure.assets :as assets]
            [adventure.input :as input]
            [adventure.render :as render :refer [reset grey static hide-cursor show-cursor up]])
  (:import [java.util Random]))

(def settle-seconds "Static to letters." 3.5)
(def play-seconds "Settling, then the logo holds alone a while." 6.5)
(def static-rate "New static patterns per second." 10)
(def flicker-rate "New flicker patterns per second." 6)

(def width (count (first assets/logo)))

(defn base
  "Brightness of a clean character: blocks brighter than the ╔═╝ lines."
  [ch]
  (if (= ch \█) 0.62 0.30))

(defn frame
  "The logo at t seconds, one string per line.
  The randoms are seeded by time, so a pattern holds for a moment."
  [t]
  (let [settle  (min 0.97 (/ t settle-seconds))
        fade    (+ 0.4 (* 0.6 settle))
        noise   (Random. (long (* t static-rate)))
        flicker (Random. (+ 1000003 (long (* t flicker-rate))))
        strips  (vec (repeatedly (inc (quot width 4)) #(.nextDouble flicker)))
        dip     (if (< (.nextDouble flicker) 0.08) 0.18 0.0)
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
  "Play the logo for seconds, about 30 frames a second, redrawn in place.
  The cursor is hidden meanwhile; a shutdown hook brings it back on Ctrl+C."
  [seconds]
  (let [height (count assets/logo)
        show   #(do (print show-cursor) (flush))
        hook   (Thread. ^Runnable show)
        start  (System/currentTimeMillis)]
    (.addShutdownHook (Runtime/getRuntime) hook)
    (print hide-cursor)
    (try
      (loop [first? true]
        (let [t (/ (- (System/currentTimeMillis) start) 1000.0)]
          (when-not first?
            (print (up height)))
          (println (str/join "\n" (frame t)))
          (flush)
          (when (< t seconds)
            (Thread/sleep 33)
            (recur false))))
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
    (animate play-seconds)
    (println (str/join "\n" assets/logo)))
  (println assets/tagline))

(comment
  (show)
  (frame 0.0))
