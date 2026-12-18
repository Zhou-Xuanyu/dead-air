(ns adventure.render
  "Drawing on the terminal: colors and clearing.  Escape codes only on a
  real terminal; pipes and Calva get plain text."
  (:require [clojure.string :as str]
            [adventure.input :as input]))

;; ## Escape codes
;; Each one is esc, then what to do, then a letter that names the command.

(def esc "\u001b[")
(def style-end "m")
(def move-up-end "A")
(def color-256 "Pick a color from the 256-color palette." "38;5;")

(def reset (str esc "0" style-end))
(def bold (str esc "1" style-end))
(def hide-cursor (str esc "?25l"))
(def show-cursor (str esc "?25h"))
(def clear-screen (str esc "2J"))
(def home "Cursor to the top left." (str esc "H"))

(defn up
  "Move the cursor up n lines."
  [n]
  (str esc n move-up-end))

(def escape-code
  "Matches one escape code: esc, digits and ; or ?, then the command letter."
  #"\u001b\[[0-9;?]*[A-Za-z]")

(defn visible-length
  "How many cells text takes on screen: escape codes take none."
  [text]
  (count (str/replace text escape-code "")))

;; ## Colors

(defn color
  "Switch to color n of the 256-color palette."
  [n]
  (str esc color-256 n style-end))

(defn grey
  "Switch to a grey: level 0 is black, 1 is white."
  [level]
  (color (+ 232 (Math/round (* 23.0 (max 0.0 (min 1.0 level)))))))

(def static "Characters that look like static." "░▒▓")

(defn paint
  "text in color n, and bold if bold?, on a terminal; plain otherwise."
  [n bold? text]
  (if (input/terminal?)
    (let [start (str (when bold? bold) (color n))]
      (str start text reset))
    text))

;; ## Screen

(defn clear
  "Wipe the screen and move to the top."
  []
  (when (input/terminal?)
    (print (str clear-screen home))
    (flush)))
