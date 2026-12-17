(ns adventure.input
  "Typed input.  With a real terminal, JLine gives history (up/down) and
  cursor keys; otherwise (pipes, Calva/nREPL) plain read-line."
  (:require [adventure.assets :as assets])
  (:import [org.jline.reader LineReader$Option LineReaderBuilder Highlighter
            EndOfFileException UserInterruptException]
           [org.jline.terminal Terminal TerminalBuilder]
           [org.jline.utils AttributedString AttributedStyle]))

(defn console?
  "Are stdin and stdout a terminal?  With a pipe JLine loads native code and
  new JDKs warn.  JDK 22+ has .isTerminal; before, System/console is nil."
  []
  (if-let [c (System/console)]
    (try (boolean (clojure.lang.Reflector/invokeInstanceMethod c "isTerminal" (object-array 0)))
         (catch Exception _ true))
    false))

;; ## Colors of the input line
;; JLine draws this line itself, so it is colored with JLine's styles.

(def prompt-style
  "Grey for the > prompt."
  (.foreground AttributedStyle/DEFAULT (int (:prompt assets/colors))))

(def input-style
  "Light blue for what the player types."
  (.foreground AttributedStyle/DEFAULT (int (:input assets/colors))))

(defn colored-prompt
  "The prompt as text with its color codes, for readLine."
  [prompt]
  (.toAnsi (AttributedString. ^String prompt prompt-style)))

(def input-color
  "JLine asks this how to color the typed text on every key."
  (reify Highlighter
    (highlight [_ _ buffer]
      (AttributedString. ^String buffer input-style))))

;; A delay: the terminal opens on the first read, not when the ns loads.
;; Dumb terminal or no JLine: nil, so ask falls back to read-line.
;; The exec provider uses stty: no native code.
(def reader
  (delay
    (when (console?)
      (try
        (let [terminal (-> (TerminalBuilder/builder)
                           (.provider "exec")
                           (.dumb true)
                           (.build))]
          (if (#{Terminal/TYPE_DUMB Terminal/TYPE_DUMB_COLOR} (.getType terminal))
            (do (.close terminal) nil)
            (-> (LineReaderBuilder/builder)
                (.terminal terminal)
                (.option LineReader$Option/DISABLE_EVENT_EXPANSION true)
                (.highlighter input-color)
                (.build))))
        (catch Exception _ nil)))))

(defn terminal?
  "A real terminal, so JLine, colors and animation work?  Not with pipes,
  nor in nREPL/Calva, where *in* is rebound."
  []
  (boolean (and (identical? *in* (.getRawRoot #'*in*)) @reader)))

(defn term
  "JLine's Terminal, or nil."
  []
  (when (terminal?) (.getTerminal ^org.jline.reader.LineReader @reader)))

(defn ask
  "Show prompt, read one line.  nil at end of input (Ctrl+D too);
  Ctrl+C exits, as it would without JLine."
  [prompt]
  (if-let [r (and (terminal?) @reader)]
    (try (.readLine r (colored-prompt prompt))
         (catch EndOfFileException _ nil)
         (catch UserInterruptException _ (System/exit 130)))
    (do (print prompt) (flush) (read-line))))
