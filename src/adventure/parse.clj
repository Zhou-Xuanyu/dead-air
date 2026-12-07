(ns adventure.parse
  (:require [clojure.string :as str]))

;; # Parsing: turn what the player typed into a command.
;;
;; A command is a vector of keywords, one per word.  Dashes stay inside a
;; word, so one-word names like antenna-feed survive.

(defn canonicalize
  "Turn an input line into a command vector.
  \"Take Antenna-Feed!\" => [:take :antenna-feed]

  Lowercase, split on anything that is not a letter, digit or dash, drop
  empty strings, turn each word into a keyword.
  
  Only modification is to add the - dash
  "
  [line]
  (->> (str/split (str/lower-case line) #"[^a-z0-9-]+")
       (remove str/blank?)
       (mapv keyword)))
