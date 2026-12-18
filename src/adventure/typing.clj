(ns adventure.typing
  "Word wrap for long text, and the typing effect for the intro and ending:
  letter by letter, like a weak signal, now and then a stall and a speck of
  static.  Pipes and Calva get the text as is."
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
                (<= (render/visible-length (str current (str/trimr word))) width))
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

(defn speck
  "A grey speck of static."
  [^Random rnd]
  (str (render/grey (+ 0.3 (* 0.2 (.nextDouble rnd))))
       (nth render/static (.nextInt rnd (count render/static)))
       render/reset))

(def letter-or-code
  "One escape code, or else one letter."
  (re-pattern (str render/escape-code "|(?s).")))

(defn type-out
  "Print text letter by letter: print, flush, wait.  At some spaces a
  longer wait, with a speck of static in the next cell.  An escape code
  goes out whole, with no wait."
  [text]
  (if-let [^Terminal t (input/term)]
    (let [text (wrap (width t) text)
          rnd  (Random.)
          cols (max 1 (.getWidth t))]
      (loop [pieces (re-seq letter-or-code text), col 0]
        (when-let [piece (first pieces)]
          (if (re-matches render/escape-code piece)
            (do (print piece)
                (recur (rest pieces) col))
            (let [col   (if (= piece "\n") 0 (inc col))
                  ;; The speck goes in the next cell, never at a line's edge:
                  ;; \b misbehaves there.
                  stall (and (= piece " ")
                             (< 0 (mod col cols) (dec cols))
                             (< (.nextDouble rnd) stall-chance))]
              (print piece)
              (when stall
                (print (str (speck rnd) "\b")))
              (flush)
              (Thread/sleep (long (if stall stall-ms char-ms)))
              (recur (rest pieces) col)))))
      (println))
    (println text)))
