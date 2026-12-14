(ns adventure.render
  "Drawing on the terminal: colors and clearing.  Escape codes only on a
  real terminal; pipes and Calva get plain text."
  (:require [adventure.input :as input]))

(def esc "\u001b[")
(def reset (str esc "0m"))

(defn color
  "Escape code for color n of the 256-color palette."
  ([n] (color n false))
  ([n bold?] (str esc (when bold? "1;") "38;5;" n "m")))

(defn grey
  "Escape code for a grey: level 0 is black, 1 is white."
  [level]
  (color (+ 232 (Math/round (* 23.0 (max 0.0 (min 1.0 level)))))))

(def static "Characters that look like static." "░▒▓")

(defn paint
  "text in color n on a terminal, plain otherwise."
  ([n text] (paint n false text))
  ([n bold? text]
   (if (input/terminal?)
     (str (color n bold?) text reset)
     text)))

(defn clear
  "Wipe the screen and move to the top."
  []
  (when (input/terminal?)
    (print (str esc "2J" esc "H"))
    (flush)))
