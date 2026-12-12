(ns adventure.save
  (:require [clojure.string :as str]
            [adventure.world :as world]
            [adventure.actions :as actions]))

;; # Save codes: the whole game state packed into 35 characters.
;;
;; Every changing part of the state is a *field* with a fixed number of
;; choices (its size).  A save is one big number built field by field,
;; like digits in a number whose every digit has its own base:
;;
;;   encode:  n = n * size + value        (for each field, in order)
;;   decode:  value = n mod size,  n = n / size   (in reverse order)
;;
;; The number is written in base 32, plus 2 check characters.  Nothing is
;; stored on the server: the code *is* the save.

(def version
  "Bump when rooms or movable items change: old codes then stop loading."
  2)

;; ## Lookup tables  (sorted, so the order is stable)

(def rooms      (vec (sort (keys world/init-rooms))))
(def hint-rooms (vec (sort (keys world/room-hints))))
(def modes      [:easy :medium :hard])

(def movable
  "Items that can move.  Fixed items never leave their room."
  (->> world/init-items
       (remove (comp :fixed val))
       (map key)
       sort
       vec))

;; Where an item can be: a room, the inventory, or nowhere (not made yet).
(def places (into rooms [:inventory :nowhere]))

(defn index-of [v x] (.indexOf v x))   ; -1 if absent

;; ## Encoders and decoders for the longer fields
;; encode-x: state -> number            (save)
;; decode-x: state, number -> state     (load)

;; Saved time stops at 2^22 - 1 seconds, about 48 days.
(def max-seconds (dec (bit-shift-left 1 22)))

(defn clamp [lo x hi] (max lo (min x hi)))

(defn room-holding
  "The room whose contents hold item, or nil."
  [state item]
  (some (fn [room]
          (when (contains? (get-in state [:rooms room :contents]) item)
            room))
        rooms))

(defn encode-item
  "Where item is, as an index into places."
  [state item]
  (let [inventory (get-in state [:adventurer :inventory])
        place     (if (contains? inventory item)
                    :inventory
                    (or (room-holding state item) :nowhere))]
    (index-of places place)))

(defn remove-item
  "Take item out of every room and the inventory."
  [state item]
  (-> (reduce (fn [s room] (update-in s [:rooms room :contents] disj item))
              state
              rooms)
      (update-in [:adventurer :inventory] disj item)))

(defn decode-item
  "Move item to place number n."
  [state item n]
  (let [place (places n)
        state (remove-item state item)]
    (case place
      :inventory (update-in state [:adventurer :inventory] conj item)
      :nowhere   state
      (update-in state [:rooms place :contents] conj item))))

(defn encode-seen
  "Seen rooms as a bitmask: bit i is 1 if room i was seen."
  [state]
  (let [seen (get-in state [:adventurer :seen])
        bit  (fn [i room] (if (seen room) (bit-shift-left 1 i) 0))]
    (reduce + (map-indexed bit rooms))))

(defn decode-seen [state n]
  (let [seen? (fn [i room] (when (bit-test n i) room))]
    (assoc-in state [:adventurer :seen] (set (keep-indexed seen? rooms)))))

(defn encode-band-lo
  "The band's low edge + 1, clamped to 0..1023.  0 means no band yet."
  [state]
  (if-let [[lo _] (get-in state [:items :filtered-feed :band])]
    (inc (clamp 0 lo 1023))
    0))

(defn decode-band-lo
  "Set the low edge.  The high edge is filled in by decode-band-hi next."
  [state n]
  (if (zero? n)
    state
    (assoc-in state [:items :filtered-feed :band] [(dec n) nil])))

(defn encode-band-hi
  "The band's high edge - 1020, clamped to 1020..5115.  The tuner only
  compares hi with 1910, so clamping changes nothing in the game."
  [state]
  (if-let [[_ hi] (get-in state [:items :filtered-feed :band])]
    (- (clamp 1020 hi 5115) 1020)
    0))

(defn decode-band-hi [state n]
  (if (get-in state [:items :filtered-feed :band])
    (assoc-in state [:items :filtered-feed :band 1] (+ n 1020))
    state))

;; ## The fields
;; Each field: its size (how many values it can take),
;;   :get  state -> 0..size-1          (save)
;;   :put  state, value -> state       (load)

(def fields
  (concat
   [{:size 8                                            ; version
     :get  (fn [_] version)
     :put  (fn [s _] s)}                                ; checked in decode

    {:size (count modes)
     :get  #(index-of modes (get-in % [:adventurer :mode]))
     :put  #(assoc-in %1 [:adventurer :mode] (modes %2))}

    {:size (count rooms)
     :get  #(index-of rooms (get-in % [:adventurer :location]))
     :put  #(assoc-in %1 [:adventurer :location] (rooms %2))}

    {:size (bit-shift-left 1 (count rooms))             ; one bit per room
     :get  encode-seen
     :put  decode-seen}

    {:size 1025
     :get  encode-band-lo
     :put  decode-band-lo}

    {:size 4096
     :get  encode-band-hi
     :put  decode-band-hi}

    {:size 65536                                         ; tick, wraps around
     :get  #(mod (get-in % [:adventurer :tick]) 65536)
     :put  #(assoc-in %1 [:adventurer :tick] %2)}

    {:size (inc max-seconds)                             ; total time played
     :get  #(min (actions/total-seconds %) max-seconds)
     :put  #(assoc-in %1 [:adventurer :time-before] %2)}]

   ;; one field per movable item
   (for [item movable]
     {:size (count places)
      :get  #(encode-item % item)
      :put  #(decode-item %1 item %2)})

   ;; hints asked per room, 0..7
   (for [room hint-rooms]
     {:size 8
      :get  #(min 7 (get-in % [:adventurer :hints room] 0))
      :put  (fn [s n]
              (if (zero? n) s (assoc-in s [:adventurer :hints room] n)))})))

;; ## Number <-> values

(defn pack
  "Field values -> one big number.  +' and *' grow into BigInts."
  [values]
  (reduce (fn [n [field v]] (+' (*' n (:size field)) v))
          0
          (map vector fields values)))

(defn unpack
  "One big number -> field values, or nil if the number is too big."
  [n]
  (loop [n n, fs (reverse fields), values ()]
    (if (empty? fs)
      (when (zero? n) values)
      (let [size (:size (first fs))]
        (recur (quot n size) (rest fs) (cons (long (mod n size)) values))))))

;; ## Number <-> digits: Crockford base 32 (no I L O U, case-insensitive)

(def alphabet "0123456789ABCDEFGHJKMNPQRSTVWXYZ")

(defn ->digits
  "Number -> list of base-32 digits (0..31), most significant first."
  [n]
  (loop [n n, out ()]
    (if (zero? n)
      out
      (recur (quot n 32) (cons (long (mod n 32)) out)))))

(defn digits->
  "List of base-32 digits -> number."
  [digits]
  (reduce #(+' (*' %1 32) %2) 0 digits))

(defn text->digits
  "Typed text -> digits, or nil on a bad character.  Read like Crockford:
  lowercase is fine, I and L mean 1, O means 0, dashes and spaces skipped."
  [text]
  (let [digits (->> (-> (str/upper-case text)
                        (str/replace #"[\s-]" "")
                        (str/replace #"[IL]" "1")
                        (str/replace "O" "0"))
                    (map #(str/index-of alphabet %)))]
    (when (every? some? digits) digits)))

;; ## Checksum: two extra characters that catch typos.
;; Like an ISBN: a weighted sum of the digits, mod the prime 1021.
;; One wrong character, or two neighbors swapped, changes the sum by
;; (weight x difference), and neither factor is a multiple of 1021.

(defn checksum [digits]
  (mod (reduce + (map-indexed #(* (inc %1) %2) digits)) 1021))

(defn add-check [digits]
  (let [c (checksum digits)]
    (concat digits [(quot c 32) (mod c 32)])))

(defn strip-check
  "Digits without the 2 check digits, or nil if they don't match."
  [digits]
  (let [n    (count digits)
        body (take (- n 2) digits)
        [hi lo] (drop (- n 2) digits)]
    (when (and (> n 2) (= (checksum body) (+ (* hi 32) lo)))
      body)))

;; ## Encode / decode

(defn encode
  "State -> save code, in groups of 5: 7K3QX-M2PAD-..."
  [state]
  (->> (map #((:get %) state) fields)
       pack
       ->digits
       add-check
       (map #(nth alphabet %))
       (partition-all 5)
       (map #(apply str %))
       (str/join "-")))

(defn decode
  "Save code -> state, or nil if the code is broken or from another version."
  [code]
  (let [values (some-> code text->digits strip-check digits-> unpack)]
    (when (and values (= version (first values)))
      (reduce (fn [s [field v]] ((:put field) s v))
              world/init-state
              (map vector fields values)))))

;; ## The save command

(defn save-game
  "Print a code for the current state."
  [state]
  (println "Your save code (select it to copy):")
  (println (encode state))
  (println "Paste it at the start screen to continue later.")
  (actions/show-time state)
  state)

(defn quit
  "Show the save code, say goodbye and mark the game as done, which stops
  the main loop.  Every way of quitting comes here, so progress is never
  lost."
  [state]
  (save-game state)
  (println "Goodbye!")
  (assoc state :done true))
