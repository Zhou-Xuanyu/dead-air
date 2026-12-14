(ns adventure.typing
  "Word wrap for long text, and the typing effect for the intro and ending:
  letter by letter, like a weak signal, now and then a stall and a speck of
  static.  Any key shows the rest.  Pipes and Calva get the text as is."
  (:require [clojure.string :as str]
            [adventure.input :as input]
            [adventure.render :as render])
  (:import [java.util Random]
           [org.jline.terminal Terminal]))

(def char-ms "Per letter." 4)
(def stall-chance "Chance of a stall at each space." 0.07)
(def stall-ms "Length of a stall." 120)

(defn wrap-line
  "Break line at spaces into pieces no longer than width, keeping its indent."
  [width line]
  (let [indent (re-find #"^ *" line)]
    (loop [words (re-seq #"\S+ *" line), current indent, done []]
      (if-let [word (first words)]
        (if (or (= current indent)
                (<= (count (str current (str/trimr word))) width))
          (recur (rest words) (str current word) done)
          (recur (rest words) (str indent word) (conj done (str/trimr current))))
        (conj done (str/trimr current))))))

(defn wrap
  "Wrap each line of text."
  [width text]
  (->> (str/split-lines text)
       (mapcat #(wrap-line width %))
       (str/join "\n")))

(defn width
  "Columns to wrap at: one less than the terminal's, as the last column
  can add a blank line."
  [^Terminal t]
  (let [w (.getWidth t)]
    (if (> w 1) (dec w) 80)))

(defn say
  "Print text wrapped to the terminal."
  [text]
  (if-let [t (input/term)]
    (println (wrap (width t) text))
    (println text)))

(defn key-pressed?
  "Wait ms; has a key come in?  Reads System/in directly: JLine's reader
  waits ~100 ms whatever the timeout."
  [ms]
  (Thread/sleep (long ms))
  (pos? (.available System/in)))

(defn drain
  "Drop keys typed meanwhile, so they don't reach the next command."
  []
  (Thread/sleep 20)
  (while (pos? (.available System/in))
    (.read System/in)))

(defn speck
  "A grey speck of static."
  [^Random rnd]
  (str (render/grey (+ 0.3 (* 0.2 (.nextDouble rnd))))
       (nth render/static (.nextInt rnd (count render/static)))
       render/reset))

(defn type-out
  "Print text letter by letter.  The terminal is in raw mode meanwhile, so
  a key arrives without Enter; raw mode may not move \\n to the left edge,
  hence \\r\\n.  A shutdown hook restores the terminal on Ctrl+C."
  [text]
  (if-let [^Terminal t (input/term)]
    (let [text    (str/replace (wrap (width t) text) "\n" "\r\n")
          before  (.enterRawMode t)
          restore #(do (print render/reset) (flush) (.setAttributes t before))
          hook    (Thread. ^Runnable restore)
          rnd     (Random.)
          cols    (max 1 (.getWidth t))
          n       (count text)]
      (.addShutdownHook (Runtime/getRuntime) hook)
      (try
        (loop [i 0, col 0]
          (when (< i n)
            (let [c     (.charAt ^String text i)
                  col   (if (#{\return \newline} c) 0 (inc col))
                  ;; The speck goes in the next cell, never at a line's edge:
                  ;; \b misbehaves there.
                  stall (and (= c \space)
                             (< 0 (mod col cols) (dec cols))
                             (< (.nextDouble rnd) stall-chance))]
              (print c)
              (when stall
                (print (str (speck rnd) "\b")))
              (flush)
              (if (key-pressed? (if stall stall-ms char-ms))
                (do (print (subs text (inc i)))
                    (drain))
                (recur (inc i) col)))))
        (print "\r\n")
        (flush)
        (finally
          (restore)
          (try (.removeShutdownHook (Runtime/getRuntime) hook)
               (catch IllegalStateException _ nil)))))
    (println text)))

(comment
  (type-out "Hello there.  This arrives letter by letter."))
