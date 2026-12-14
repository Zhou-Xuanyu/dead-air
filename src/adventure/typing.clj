(ns adventure.typing
  (:require [clojure.string :as str]
            [adventure.input :as input]
            [adventure.logo :as logo])
  (:import [java.util Random]
           [org.jline.terminal Terminal]))

;; # Typing: story text arrives letter by letter, like a weak signal.
;;
;; Steady most of the time; now and then, between two words, the signal
;; stalls and a speck of static flashes.  Any key shows the rest at once.
;; Text is also wrapped at word boundaries to the terminal's width.
;;
;; Only on a real terminal (input/term).  Pipes, tests and Calva get the
;; text printed at once and unwrapped, exactly as before.

;; Tune these to change the feel.
(def char-ms      4)      ; per letter: faster than reading, so you never wait
(def stall-chance 0.07)   ; at each space: chance of a stall
(def stall-ms     120)    ; how long a stall lasts
(def max-width    80)     ; wrap at the terminal's width, but no wider

(defn wrap-line
  "Break one line at spaces so no piece is longer than width.  A word
  longer than width gets a line of its own.  Dashed names stay whole.
  An indented line keeps its indent on every piece."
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
  "Wrap every line of text; line breaks already in it are kept."
  [width text]
  (->> (str/split-lines text)
       (mapcat #(wrap-line width %))
       (str/join "\n")))

(defn width
  "Columns to wrap at: the terminal's, at most max-width."
  [^Terminal t]
  (let [w (.getWidth t)]
    (if (pos? w) (min max-width (dec w)) max-width)))

(defn say
  "Print text wrapped to the terminal, all at once (for text seen again)."
  [text]
  (if-let [t (input/term)]
    (println (wrap (width t) text))
    (println text)))

;; Keys are checked on System/in directly: JLine's own reader only notices
;; a key while it is reading, and its read with a timeout waits ~100 ms
;; whatever the timeout, far too slow for 12 ms letters.

(defn key-pressed?
  "Wait ms, then: has a key come in meanwhile?"
  [ms]
  (Thread/sleep (long ms))
  (pos? (.available System/in)))

(defn drain
  "Eat the keys typed meanwhile, so they don't end up in the next command."
  []
  (Thread/sleep 20)
  (while (pos? (.available System/in))
    (.read System/in)))

(defn type-out
  "Print text letter by letter, then a newline.  Any key shows the rest.

  The terminal goes into raw mode meanwhile, so a key arrives at once
  (without Enter) and isn't echoed.  Raw mode may also stop the terminal
  turning \\n into a new line at the left edge, so \\r\\n is printed instead.
  The terminal is put back afterwards, and by the shutdown hook if the
  game is stopped halfway (Ctrl+C)."
  [text]
  (if-let [^Terminal t (input/term)]
    (let [text    (str/replace (wrap (width t) text) "\n" "\r\n")
          before  (.enterRawMode t)
          restore #(do (print logo/reset) (flush) (.setAttributes t before))
          hook    (Thread. ^Runnable restore)
          rnd     (Random.)
          n       (count text)]
      (.addShutdownHook (Runtime/getRuntime) hook)
      (try
        (loop [i 0]
          (when (< i n)
            (let [c     (.charAt ^String text i)
                  stall (and (= c \space) (< (.nextDouble rnd) stall-chance))]
              (print c)
              (when stall                       ; a speck where the next letter goes
                (print (str (logo/grey (+ 0.3 (* 0.2 (.nextDouble rnd))))
                            (nth logo/static (.nextInt rnd (count logo/static)))
                            logo/reset "\b")))
              (flush)
              (if (key-pressed? (if stall stall-ms char-ms))
                (do (print (subs text (inc i)))  ; the rest at once
                    (drain))
                (recur (inc i))))))
        (print "\r\n")
        (flush)
        (finally
          (restore)
          (try (.removeShutdownHook (Runtime/getRuntime) hook)
               (catch IllegalStateException _ nil)))))
    (println text)))

(comment
  (wrap 20 "The studio is dead silent.  The only light comes from the keypad.")
  (type-out "Hello there.  This arrives letter by letter."))
