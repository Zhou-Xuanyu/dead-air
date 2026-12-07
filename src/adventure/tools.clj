(ns adventure.tools)

;; # Tools: each tool has its own small REPL.
;;
;; `use tuner` (in the main REPL) calls use-item, which runs tool-loop until
;; `back`, then returns the state to the main loop.  Using a tool counts as
;; one move.  Only stubs so far.

(defn tool-respond
  "Handle one command typed inside tool's REPL.  Returns the new state."
  [state tool command]
  (println "TODO tool-respond" tool command)
  state)

(defn tool-loop
  "The tool's REPL.  Runs until `back`, `quit` or end of input, then returns
  the state."
  [state tool]
  (println "TODO tool-loop" tool)
  state)

(defn use-item
  "If item is a tool the player can use here, run its REPL (tool-loop) and
  return the state it ends with.  Otherwise say why not."
  [state item]
  (println "TODO use-item" item)
  state)
