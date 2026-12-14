(ns adventure.input
  "Typed input.  With a real terminal, JLine gives history (up/down) and
  cursor keys; otherwise (pipes, Calva/nREPL) plain read-line."
  (:import [org.jline.reader LineReader$Option LineReaderBuilder
            EndOfFileException UserInterruptException]
           [org.jline.terminal Terminal TerminalBuilder]))

(def reader
  ;; delay: the terminal is opened on the first read, not when the ns loads.
  (delay
    (try
      (let [terminal (-> (TerminalBuilder/builder)
                         (.provider "exec")   ; via stty: no native code
                         (.dumb true)
                         (.build))]
        (if (#{Terminal/TYPE_DUMB Terminal/TYPE_DUMB_COLOR} (.getType terminal))
          (do (.close terminal) nil)
          (-> (LineReaderBuilder/builder)
              (.terminal terminal)
              (.option LineReader$Option/DISABLE_EVENT_EXPANSION true) ; "!" stays literal
              (.build))))
      (catch Exception _ nil)))) ; can't open JLine: plain read-line, as for dumb

(defn terminal?
  "Are we talking to a real terminal (so JLine, colors and animation work)?
  Not with pipes, and not in nREPL/Calva: there *in* is rebound and isn't
  this JVM's terminal, so JLine isn't even opened."
  []
  (boolean (and (identical? *in* (.getRawRoot #'*in*)) @reader)))

(defn ask
  "Show prompt, read one line.  nil at end of input (Ctrl+D too);
  Ctrl+C exits, as it would without JLine."
  [prompt]
  (if-let [r (and (terminal?) @reader)]
    (try (.readLine r prompt)
         (catch EndOfFileException _ nil)
         (catch UserInterruptException _ (System/exit 130))) ; 130 = default SIGINT exit
    (do (print prompt) (flush) (read-line))))
