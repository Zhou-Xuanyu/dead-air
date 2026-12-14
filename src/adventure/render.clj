(ns adventure.render
  (:require [adventure.input :as input]))

;; # Render: drawing on the terminal.
;;
;; Escape codes for colors and clearing, shared by the logo, the typing
;; effect and the game.  A terminal reads ESC [ ... as an instruction, not
;; text: ESC[38;5;Nm sets the text color to N of the 256-color palette,
;; ESC[0m resets it, ESC[2J wipes the screen.  Pipes, tests and Calva get
;; plain text: everything here checks input/terminal? or is only called
;; when it holds.

(def esc "\u001b[")
(def reset (str esc "0m"))

(defn color
  "Escape code for color n of the 256-color palette; bold too if asked."
  ([n] (str esc "38;5;" n "m"))
  ([n bold?] (str esc (when bold? "1;") "38;5;" n "m")))

(defn grey
  "Escape code for a grey, from the 24 greys of the palette (232-255);
  level 0 is black, 1 is white."
  [level]
  (color (+ 232 (Math/round (* 23.0 (max 0.0 (min 1.0 level)))))))

(def static "Characters that stand for static." "░▒▓")

(defn paint
  "text in color n (bold if asked), on a terminal; plain text otherwise."
  ([n text] (paint n false text))
  ([n bold? text]
   (if (input/terminal?)
     (str (color n bold?) text reset)
     text)))

(defn clear
  "Wipe the screen and start at the top, so a page is redrawn instead of
  pushed up.  Only on a terminal."
  []
  (when (input/terminal?)
    (print (str esc "2J" esc "H"))
    (flush)))
