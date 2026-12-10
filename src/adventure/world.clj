(ns adventure.world)

;; # The world — data only, no functions.
;;
;; Floor 1 (numpad layout, 1 at the bottom left):
;;
;;   7 OFFICE ─── 8 SCOPE-ROOM ─ 9 IF-ROOM
;;      │             │              │
;;   4 STAIRS ─── 5 HALLWAY ──── 6 TUNING
;;      │             │              │
;;   1 RF-ROOM ── 2 STUDIO ★ ─── 3 ARCHIVE
;;              (keypad on the locked south door)
;;
;; Floor 2 (up from the stairs; the landing sits right above them):
;; three ways to detect the message, one per row.
;;
;;   OSC-ROOM ──── MIXER-ROOM ───── LOWPASS-ROOM     coherent (analog)
;;      │
;;   LANDING ───── SAMPLING-ROOM ── COMPUTER-ROOM    digital
;;      │
;;   DIODE-ROOM ── RC-ROOM                           envelope (analog)
;;
;; Naming: every thing has a ONE-WORD name, with dashes if needed
;; (antenna-feed).  Descriptions show it exactly as the player must type it.

;; Rooms.
;;   :title     short name, shown as the header: "== The studio =="
;;   :desc      long description, shown on the first visit and by `look`
;;   :brief     one sentence with the exits, shown on later visits
;;   :dir       exits: direction -> room key (a labelled, directed edge)
;;   :contents  keys of everything in the room, fixtures included;
;;              hidden things are not listed until something reveals them
(def init-rooms
  {;; --- floor 1, bottom row ---
   :rf-room    {:title "in the RF filter room"
                :brief "The bench lamp still lights the rf-filter; the stairwell is north, the studio east."
                :desc "A bench lamp throws a small yellow circle onto the bench; beyond it, coils and tuning capacitors crowd the walls, catching the light in copper glints.  In the circle sits an rf-filter (radio frequency filter): a rough band-pass for the raw antenna signal.  The stairwell is a darker shape to the north; the studio lies east."
                :dir {:north :stairs
                      :east  :studio}
                :contents #{:rf-filter}}
   :studio     {:title "in the studio"
                :brief "The silent studio, the keypad glowing blue by the locked door; the hallway is north, the RF filter room west, the archive east."
                :desc "The studio is dead silent.  The only light comes from the keypad beside the heavy door, the way out, locked; its digits glow a faint blue.  In that glow you make out a cable from the roof antenna, ending in a wall-jack, and an antenna-feed hanging from it.  The hallway opens into darkness to the north, a side door west leads to the RF (radio frequency) filter room, and from the east drifts the smell of old paper: the archive."
                :dir {:north :hallway
                      :west  :rf-room
                      :east  :archive}
                :contents #{:wall-jack :antenna-feed :keypad}}
   :archive    {:title "in the archive"
                :brief "Dusty shelves in the dark, one reading lamp still on; the tuning room is north, the studio west."
                :desc "You feel your way between shelves of old logbooks and tape reels, the air thick with dust.  At the far end a single reading lamp is still on, and under it a handbook lies open on its stand, as if someone left it for you.  The studio door is behind you to the west; to the north, the hum of the tuning room leaks through a doorway."
                :dir {:north :tuning
                      :west  :studio}
                :contents #{:handbook}}

   ;; --- floor 1, middle row ---
   :stairs     {:title "at the foot of the stairs"
                :brief "The dark stairwell; the steps lead up to the landing, and the office is north, the hallway east, the RF filter room south."
                :desc "A narrow stairwell, almost pitch black.  A faint glow from the landing on the second floor shows where the steps lead up.  At the bottom are three doors: the office to the north, the hallway to the east, and the RF (radio frequency) filter room to the south."
                :dir {:up    :landing
                      :north :office
                      :east  :hallway
                      :south :rf-room}
                :contents #{}}
   :hallway    {:title "in the hallway"
                :brief "The dark central hallway; the scope room is north, the studio south, the stairwell west, the tuning room east."
                :desc "The station's central hallway, long and dark.  As your eyes adjust, you find a map of the station pinned to the wall next to a framed list of credits.  Green light spills from the scope room to the north, the studio is back south, the stairwell opens to the west, and blue status lights blink in the tuning room to the east."
                :dir {:north :scope-room
                      :south :studio
                      :west  :stairs
                      :east  :tuning}
                :contents #{:map :credits}}
   :tuning     {:title "in the tuning room"
                :brief "Blue lights blink on the racks around the tuner; the IF filter room is north, the hallway west, the archive south."
                :desc "Racks line both walls, their blue status lights blinking in a slow rhythm, the only light in the room.  A tuner with a big frequency dial sits on the bench, humming quietly.  The racks lead north into the IF (intermediate frequency) filter room; the hallway is west, and the dusty archive south."
                :dir {:north :if-room
                      :west  :hallway
                      :south :archive}
                :contents #{:tuner}}

   ;; --- floor 1, top row ---
   :office     {:title "in the station office"
                :brief "The cramped office, green light on the plaque by its door; the scope room is east, the stairs south."
                :desc "A cramped office, lit only by green light leaking through the door to the east, from the scope room.  In it you make out a brass plaque by the door, a cluttered desk in the corner, and the gutted chassis of an old receiver on a shelf.  The stairs are to the south."
                :dir {:east  :scope-room
                      :south :stairs}
                :contents #{:plaque :desk :chassis}}
   :scope-room {:title "in the scope room"
                :brief "The scope glows green in the dim room; the office is west, the IF filter room east, the hallway south."
                :desc "A dim room lit by one green screen.  A digital scope sits on the bench, its trace drawing a flat, patient line: it shows any signal you bring, in the time domain or, with its FFT (fast Fourier transform), in the frequency domain.  Through a door to the west you glimpse a cluttered office; to the east lies the quieter IF (intermediate frequency) filter room.  The hallway is back south."
                :dir {:west  :office
                      :east  :if-room
                      :south :hallway}
                :contents #{:scope}}
   :if-room    {:title "in the IF filter room"
                :brief "The if-filter waits in its shielded box; the scope room is west, the tuning room south."
                :desc "A clean, quiet room, almost cold.  A shielded box on the bench glows a steady blue: inside, a precise if-filter (intermediate frequency filter), fixed at 455 kHz.  The green glow of the scope room shows through the door to the west, and the racks of the tuning room hum to the south."
                :dir {:west  :scope-room
                      :south :tuning}
                :contents #{:if-filter}}

   ;; --- floor 2 ---
   :landing      {:title "on the second-floor landing"
                  :brief "The top of the stairs, where three wings split: the oscillator room north, the sampling room east, the diode room south.  The stairs lead down."
                  :desc "The top of the stairs.  Three dark corridors split here, each with a faint light at its end: the coherent-detector wing starts at the oscillator room to the north, the digital wing at the sampling room to the east, and the envelope-detector wing at the diode room to the south.  Behind you, the stairs lead back down."
                  :dir {:down  :stairs
                        :north :osc-room
                        :east  :sampling-room
                        :south :diode-room}
                  :contents #{}}
   ;; north row: coherent path
   :osc-room     {:title "in the oscillator room"
                  :brief "The oscillator hums on the bench; the mixer room is east, the landing south."
                  :desc "The first stop on the coherent path.  On the bench an oscillator hums, its frequency dial and phase knob lit by a small blue display.  Its cable runs east through the wall into the mixer room; the landing is back south, in the dark."
                  :dir {:south :landing
                        :east  :mixer-room}
                  :contents #{:oscillator}}
   :mixer-room   {:title "in the mixer room"
                  :brief "The mixer sits between its cables; the oscillator room is west, the low-pass room east."
                  :desc "Under a single dim lamp, a mixer squats on the bench: two inputs, one output, and it multiplies whatever you feed it.  One input cable comes in from the oscillator room to the west; the output runs east, to the low-pass room."
                  :dir {:west :osc-room
                        :east :lowpass-room}
                  :contents #{:mixer}}
   :lowpass-room {:title "in the low-pass room"
                  :brief "The low-pass filter at the end of the coherent path; the mixer room is back west."
                  :desc "The end of the coherent path, a small room where the hum of the building fades.  A low-pass filter sits on the bench, its pilot light glowing blue; it keeps only the slow part of a signal.  The only door leads back west, to the mixer room."
                  :dir {:west :mixer-room}
                  :contents #{:low-pass}}
   ;; middle row: digital path
   :sampling-room {:title "in the sampling room"
                   :brief "The adc waits on the bench; the landing is west, the computer room east."
                   :desc "The first stop on the digital path, the border between analog and digital.  An adc (analog-to-digital converter) blinks blue on the bench, ready to turn a signal into numbers.  The landing is back west; a thick data cable runs east into the computer room."
                   :dir {:west :landing
                         :east :computer-room}
                   :contents #{:adc}}
   :computer-room {:title "in the computer room"
                   :brief "The computer hums under its desk; the sampling room is back west."
                   :desc "The end of the digital path.  The room is lit only by a monitor: a computer hums under a desk, its screen showing a demodulation program waiting for samples.  The only door leads back west, to the sampling room."
                   :dir {:west :sampling-room}
                   :contents #{:computer}}
   ;; south row: envelope path
   :diode-room   {:title "in the diode room"
                  :brief "The diode sits on the bench; the landing is north, the RC filter room east."
                  :desc "The first stop on the envelope path.  A bench lamp flickers over a diode that lets current through one way only.  Back north is the landing; to the east, the RC (resistor-capacitor) filter room."
                  :dir {:north :landing
                        :east  :rc-room}
                  :contents #{:diode}}
   :rc-room      {:title "in the RC filter room"
                  :brief "The rc-filter sits on the bench at the end of the envelope path; the diode room is back west."
                  :desc "The end of the envelope path.  In the light of a single bench lamp sits an rc-filter (resistor-capacitor filter).  The only door leads back west, to the diode room."
                  :dir {:west :diode-room}
                  :contents #{:rc-filter}}})

;; Every thing in the game, fixtures and items alike.
;;   :name        how it is shown (always the same as its key)
;;   :desc        what `examine` prints
;;   :fixed       true = can be examined but not taken
;;   :reveals     examining it adds this item to the room (once)
;;   :reveal-text printed when that happens
;;   :tool        true = can be `use`d
;;   :carry       true = must be carried to use it
;;   :usage       printed on entering the tool's REPL: what to type there.
;;                A tool without :usage has no knobs: `use` acts at once.
;;   :band        set while playing (filtered-feed): the RF band [lo hi]
;;                that made it

(def init-items
  {;; --- studio ---
   :wall-jack    {:name "wall-jack" :fixed true
                  :desc "A coax socket labelled ANTENNA.  The antenna-feed is plugged into it: everything the roof antenna hears comes down this cable."}
   :keypad       {:name "keypad" :fixed true :tool true
                  :usage "Type the four-digit code."
                  :desc "A four-digit keypad beside the locked door.  A sticker under it: \"code in the radio\"  The display reads: - - - -  You could use it, if you knew the code."}
   ;; --- RF filter room ---
   :rf-filter    {:name "rf-filter" :fixed true :tool true
                  :usage "Set the pass band with: band <low kHz> <high kHz>"
                  :desc "A rough band-pass filter.  Two dials set its low and high edges in kHz.  It removes far-away junk, including the image, before the mixer.  Use it to set the dials."}
   ;; --- hallway ---
   :map          {:name "map"
                  :desc "A hand-drawn map of the station:

  FLOOR 1                                       FLOOR 2

  OFFICE ---- SCOPE-ROOM -- IF-ROOM     OSC-ROOM ---- MIXER-ROOM ---- LOWPASS-ROOM
  |           |             |           |
  STAIRS ---- HALLWAY ----- TUNING      LANDING ----- SAMPLING-ROOM - COMPUTER-ROOM
  |           |             |           |
  RF-ROOM --- STUDIO ------ ARCHIVE     DIODE-ROOM -- RC-ROOM

  STAIRS (up) <-> LANDING (down)"}
   :credits      {:name "credits" :fixed true
                  :desc "A framed list:\n\n  Dead Air, a CS 225 honors project.\n  The idea comes from ECE 210, Analog Signal Processing.\n  Thanks to Prof. Wei He, my ECE 210 instructor: a very nice person and a\n  great teacher, even though I missed too many lectures.\n  Thanks to Prof. Mattox Beckman, instructor of the CS 225 honors section,\n  for introducing this interesting language."}
   ;; --- tuning room ---
   :tuner        {:name "tuner" :fixed true :tool true
                  :usage "Set the oscillator with: lo <kHz>"
                  :desc "A tuner: a local oscillator (LO) and a mixer in one box.  An input for the filtered-feed, an LO dial marked in kHz, and an output marked IF (intermediate frequency).  Use it to turn the dial."}
   ;; --- office ---
   :plaque       {:name "plaque" :fixed true
                  :desc "A brass plaque: \"Licensed to broadcast on 1000 kHz.\""}
   :chassis      {:name "chassis" :fixed true
                  :desc "The bare metal frame of an old receiver.  A stamped label reads: \"IF 455 kHz\".  IF stands for intermediate frequency."}
   :desk         {:name "desk" :fixed true
                  :desc "A desk buried in old logbooks and coffee rings."}
   ;; --- archive ---
   :handbook     {:name "handbook" :tool true :carry true
                  :usage "Type a topic, or contents for the list."
                  :desc "A worn Radio Operator's Handbook.  It looks portable; you could take it and read it."}
   ;; --- scope room ---
   :scope        {:name "scope" :fixed true :tool true
                  :usage "Show a signal you carry: time <signal> or freq <signal>"
                  :desc "A digital oscilloscope.  time <signal> draws a carried signal in the time domain; freq <signal> runs an FFT (fast Fourier transform) and draws it in the frequency domain.  Use it to look at what you carry."}
   ;; --- IF filter room ---
   :if-filter    {:name "if-filter" :fixed true :tool true
                  :usage "Set the bandwidth with: width <kHz>"
                  :desc "A precise band-pass filter, fixed at 455 kHz.  One dial sets its bandwidth in kHz.  Use it to set the dial."}
   ;; --- floor 2: envelope path ---
   :diode        {:name "diode" :fixed true :tool true
                  :desc "A diode.  It passes the positive half of a signal and blocks the negative half.  No knobs: just use it."}
   :rc-filter    {:name "rc-filter" :fixed true :tool true
                  :usage "Set the time constant with: rc <microseconds>"
                  :desc "A capacitor and a resistor.  The capacitor charges to each peak; the resistor lets it drain slowly, so the output traces the outline of the signal.  A dial sets the time constant RC (resistance times capacitance).  Use it to set the dial."}
   ;; --- floor 2: coherent path ---
   :oscillator   {:name "oscillator" :fixed true :tool true
                  :usage "Set it with: osc <kHz> <phase degrees>"
                  :desc "An oscillator that makes a copy of the carrier.  Two knobs: frequency (kHz) and phase (degrees).  Use it to set the knobs."}
   :mixer        {:name "mixer" :fixed true :tool true
                  :desc "A mixer: it multiplies its two inputs together.  No knobs: just use it."}
   :low-pass     {:name "low-pass" :fixed true :tool true
                  :usage "Set the cutoff with: cutoff <kHz>"
                  :desc "A low-pass filter.  It keeps the slow message and removes the high-frequency leftover.  Use it to set the cutoff."}
   ;; --- floor 2: digital path ---
   :adc          {:name "adc" :fixed true :tool true
                  :usage "Sample with: sample <rate kHz> <window microseconds>"
                  :desc "An analog-to-digital converter.  Two knobs: sample rate (kHz) and capture window (microseconds).  Use it to set the knobs."}
   :computer     {:name "computer" :fixed true :tool true
                  :desc "A computer running a demodulation program.  Feed it samples and it finds the carrier and recovers the message on its own.  No knobs: just use it."}

   ;; --- the signal: one item that changes form at each stage ---
   :antenna-feed  {:name "antenna-feed"
                   :desc "A short patch cable carrying the raw antenna signal.  Every station on the dial is mixed together in it; imagine the noise if you could plug it into a speaker."}
   :filtered-feed {:name "filtered-feed"
                   :desc "The antenna signal after the RF (radio frequency) filter.  Far-away junk is gone; your station and its close neighbors remain."}
   :samples       {:name "samples"
                   :desc "A memory card of captured samples: the clean-if, now as numbers."}
   :if-signal     {:name "if-signal"
                   :desc "Your station, moved to 455 kHz.  Its neighbors still whisper on either side."}
   :clean-if      {:name "clean-if"
                   :desc "Your station alone at 455 kHz.  The carrier still hides the message: it has to be detected upstairs."}
   :rectified-if  {:name "rectified-if"
                   :desc "The clean-if with its negative half cut off.  Still a fast blur, but every peak is now above zero."}
   :carrier-copy  {:name "carrier-copy"
                   :desc "A steady copy of the carrier, at the frequency and phase you set."}
   :mixed-signal  {:name "mixed-signal"
                   :desc "The clean-if times the carrier-copy: the message, plus a fast leftover part."}
   :message       {:name "message"
                   :desc "The recovered message.  To your ears it is a low buzz.  Look at it on the scope."}})

;; The player.
;;   :location   key of the current room
;;   :inventory  keys of the items being carried
;;   :tick       number of commands entered so far
;;   :seen       keys of the rooms already visited
;;   :hints      room -> how many hints were already given there
;;   :mode       :easy, :medium or :hard: which help commands work
(def init-adventurer
  {:location :studio
   :inventory #{}
   :tick 0
   :seen #{}
   :hints {}
   :mode :medium
   :time-before 0          ; seconds played in earlier sessions (from a save)
   :session-start nil})    ; clock reading when this session began

;; Handbook pages, in receiver order: [topic page] pairs.
;; A vector, not a map, so `contents` lists them in this order.
;; Examples use a made-up station (700 kHz, IF 100 kHz), never the game's.
(def handbook-pages
  [[:overview
    "OVERVIEW
The idea of radio is to transmit voices through radio waves. The simplest idea could be: they are all just waves, only based on different materials, so why not just directly convert whatever signal is in the sound into a radio wave, and that will be all done. But the reality is that voice signals are relatively low frequency, and receiving them as radio waves would need a huge, long antenna. So the idea of modulation comes in: basically, how to transmit low-frequency information with a high-frequency signal.

AM modulation is simple: basically, multiply our original signal by a cosine. Imagine what will happen: the original signal will fluctuate at a specific high frequency. Think about shading the area under the original signal with the cosine. Then we can transmit it.

What about decoding it? Simple. As we said, it is just like shading, so we can use a simple diode and capacitor to trace out the outer shape of the signal, using the property that a capacitor can delay the voltage drop a bit. That is the idea behind RC filter demodulation, or the envelope detector. You may also notice that with a diode we can only trace the upper half of the signal, which is true, so a real AM signal is shifted to make sure it only has positive values. Yes, there are fancier ways to demodulate it that need more knowledge about the Fourier transform, such as coherent detection, or sampling it and letting a computer do the work, so you can search for it if you are interested. That is basically the second part of the game.

Another problem for radio is that there are so many different radio stations in the air. How do we select what we want to hear? The idea is simple: just filter out the specific frequency that contains what we want to hear, and each station modulates with a different frequency. That works, but what makes it hard is when we want to make it adjustable: a precise filter that can change frequency is technically hard to build. So instead of building a frequency-shiftable filter, we can first build a precise filter at a fixed frequency and shift various signals into that range. But what can do it? Actually, it is something very similar to the modulation we just learned. We just looked at what happens when we multiply a signal by a cosine in the time domain; what about the frequency domain? The Fourier transform tells us that it will shift the signal both left and right by the cosine's frequency. So we can use this shifting property to shift the signal to our fixed filter, which is called the IF (intermediate frequency) filter. The cosine comes from a local oscillator, and the multiplication process is called mixing.

Another problem you may notice is that I just said it will shift the signal both right and left. That means if the IF is to the right of a signal, some other station may also end up there by being shifted left. So before mixing with the local oscillator, we need a preselector filter that is variable but not precise, to make sure no overlapping can happen. And that is basically the whole picture and the first part of the game: we build a superheterodyne receiver and choose the way we are interested in to demodulate the radio."]

   [:carrier
    "CARRIER
A station sends a steady sine wave at its licensed frequency f_c:

    c(t) = cos(2 pi f_c t)

Every station on the dial has its own f_c."]

   [:am
    "AM (amplitude modulation)
The message x(t) rides on the carrier's amplitude:

    s(t) = (1 + m x(t)) cos(2 pi f_c t)

m is the modulation index.  Stations keep m <= 1, so 1 + m x(t) never goes negative and the outline of the wave is the message itself."]

   [:spectrum
    "SPECTRUM
A spectrum shows how much of each frequency a signal holds.  An AM station is a spike at f_c with two sidebands, one on each side:

    f_c - B  ...  f_c  ...  f_c + B

Why: multiplying by a cosine in the time domain shifts the spectrum left and right by the cosine's frequency (modulation property):

    x(t) cos(2 pi f_c t)  <->  1/2 X(f - f_c) + 1/2 X(f + f_c)

B is the message bandwidth, so the station is 2B wide.
The scope (freq <signal>) shows the spectrum of anything you carry."]

   [:rf-filter
    "RF FILTER (radio frequency filter)
A rough band-pass filter on the raw antenna signal, before anything else.  It keeps a wide band around your station and removes far-away junk, including the image (see: image).  It does not need to be exact; the IF (intermediate frequency) filter does the fine work later.
Rule: the band must hold the whole station, f_c - B to f_c + B, and must stop the image.
Example: station 700 kHz, B = 5, image at 900: band 680 to 750 works; 650 to 950 lets the image in."]

   [:if
    "IF (intermediate frequency)
A receiver does not re-tune its filters for every station.  It moves the station to one fixed frequency, the IF, and filters it there with one excellent fixed filter.  Why: a sharp filter that can also be re-tuned is hard to build.  So instead of moving the filter, move the signal to the frequency the filter is built for.
The IF is printed on the receiver."]

   [:mixing
    "MIXING
Multiplying a signal at f by a local oscillator at f_LO makes two copies:

    f_LO + f   and   |f_LO - f|

(Why the absolute value: cos is even, cos(-x) = cos(x), so a frequency of -300 kHz is the same as +300 kHz.) To land a station on the IF (intermediate frequency), pick:

    f_LO = f_c + f_IF   or   f_LO = f_c - f_IF

Example: station 700 kHz, IF 100 kHz -> f_LO = 800 or 600 kHz."]

   [:image
    "IMAGE
Mixing cannot tell f_LO - f from f - f_LO.  So a second station, on the other side of the LO (local oscillator), also lands on the IF (intermediate frequency):

    f_image = f_LO + f_IF = f_c + 2 f_IF   (when f_LO = f_c + f_IF)

Example: station 700, IF 100, f_LO = 800 -> the image is at 900 kHz.
Remove it with the RF (radio frequency) filter, before the mixer."]

   [:if-filter
    "IF FILTER (intermediate frequency filter)
A narrow band-pass fixed at the IF.  Its bandwidth decides what survives:

    too narrow  (< 2B)   cuts off the edges of the message
    just right  (>= 2B)  keeps the whole station
    too wide             lets the neighbors in

The neighbor's own sideband reaches B toward you, so:

    2B  <=  width  <=  2 (d - B)

d is the distance from your station to its nearest neighbor.
Example: B = 5, neighbors 30 kHz away: width from 10 to 50.
Look at the spectrum to see how wide the station is."]

   [:envelope
    "ENVELOPE DETECTOR (upstairs, south wing)
1. diode: keeps only the positive half of the wave.
2. rc-filter: the capacitor charges to each peak and the resistor lets
   it drain slowly, so the output follows the outline:

       1/f_IF  <<  RC  <<  1/B

f_IF is the intermediate frequency, RC the resistance times the capacitance, B the message bandwidth.
Too small an RC: the capacitor empties between carrier peaks, and the output still wiggles at f_IF.  Too large: it can't drain fast enough to follow the message down.  \"<<\" means a few times smaller; pick a value near the middle.
Example: f_IF = 100 kHz (10 us) and B = 5 kHz (200 us): RC = 45 us.
Simple and phase-free.  Works only when m <= 1 (see: am)."]

   [:coherent
    "COHERENT DETECTOR (upstairs, north wing)
1. oscillator: a copy of the carrier, now at the IF (intermediate
   frequency), with phase phi.
2. mixer: multiplies the signal by the copy:

       (1 + m x(t)) cos(phi) / 2   +   a part at 2 f_IF

3. low-pass: removes the part at 2 f_IF; the message is left.
cos(0) = 1 is the strongest; cos(90 deg) = 0 is silence.
The copy must match the carrier's frequency exactly: off by df, the output wobbles at df.  The low-pass must keep the message and stop the part at 2 f_IF:

    B  <=  cutoff  <  2 f_IF

Example: B = 5 kHz, IF 100 kHz: any cutoff from 5 up to just below 200 kHz."]

   [:sampling
    "SAMPLING
An adc (analog-to-digital converter) measures a signal fs times per second.  To capture a signal without damage (Nyquist):

    fs > 2 f_max

f_max is the highest frequency that reaches the adc.  That is the carrier, not the slow message: here the clean-if, whose top edge is the IF (intermediate frequency) plus the message bandwidth.
Capture at least one full cycle of the message: one period T = 1/f.
In the game's units, T (us) = 1000 / f (kHz).
Example: a band at 100 +- 5 kHz has f_max = 105, so fs > 210 kHz; a message repeating at 2 kHz needs a window of at least 500 us."]

   [:aliasing
    "ALIASING
Sampled too slowly, a frequency f shows up at a false place:

    f_alias = |f - k fs|   (k = the whole number that gets it closest to 0)

Example: fs = 1000 kHz turns a 1700 kHz signal into 300 kHz.
Once sampled, an alias looks exactly like a real signal, so no later filter can remove it.  Filter BEFORE you sample.

A narrow band far from 0 Hz can be sampled slower than 2 f_max (bandpass sampling).  Sampling folds the frequency axis at every multiple of fs/2; the band survives if no fold lands inside it:

    2 f_hi / n  <=  fs  <=  2 f_lo / (n - 1)    for some n >= 2

Example: a band at 700-720 kHz.  fs = 500 folds at 250, 500, 750: none is inside 700-720, so it works.  fs = 470 folds at 235, 470, 705: 705 is inside, so the band lands on itself."]

   [:digital
    "DIGITAL DETECTOR (upstairs, east wing)
1. adc: samples the clean-if (see: sampling, aliasing).
2. computer: a program finds the carrier and takes the envelope in
   software: the size |x| of every sample, then an average that
   smooths out the carrier.
No phase to match and no capacitor to pick: the hard part is sampling right."]])


;; What the scope shows for each signal: predrawn, since the player only
;; ever holds this fixed set of signals.  Not to scale.
(def scope-views
  {:antenna-feed
   {:wave "
  ,|;:|!.;|:!|;,:|!;|.:;|!:|;.|!:;|,!:|;:.|!;|:
  ;|:!,|;.:|!;|:,|!.;:|!;|.:|!,;|:!|.;:|,!;|:!.
A wall of noise: every station on the dial on top of each other."
    :spectrum "
        #          #          #                  #
       ###        ###        ###                 #
  ------+----------+----------+--------//--------+----> kHz
       940       1000       1060               1910
      polka       ???       talk              beacon
Each station is a carrier spike with sidebands 20 kHz to each side.
The beacon is far away, but it is strong."}

   :filtered-feed
   {:wave "
  ################################################
  ################################################
Three carriers beat against each other.  The outline is a mess."
    :spectrum "
        #          #          #
       ###        ###        ###
  ------+----------+----------+---------------> kHz
       940       1000       1060
      polka       ours      talk
Your station spans 980 to 1020 kHz."}

   :samples
   {:wave "
  . . . . . . . . . . . . . . . . . . . . . . . .
 . . . . . . . . . . . . . . . . . . . . . . . . .
Dots: the clean-if, measured at the sample rate you chose."
    :spectrum "
                   #
                  ###
  ------+----------+----------+---------------> kHz
       395        455        515
                  ours
The same as the clean-if: nothing folded on top of it."}

   :if-signal
   {:wave "
  ################################################
  ################################################
A fast blur at 455 kHz, still crowded by neighbors."
    :spectrum "
        #          #          #
       ###        ###        ###
  ------+----------+----------+---------------> kHz
       395        455        515
     neighbor     ours     neighbor
Your station is at the IF.  The neighbors sit 60 kHz away on each side."}

   :clean-if
   {:wave "
  ################################################
  ################################################
A fast blur: the carrier wiggles 455,000 times a second.
The message is hidden in its outline; detect it upstairs.
The outline repeats every 333 microseconds."
    :spectrum "
                   #
                  ###
  ------+----------+----------+---------------> kHz
       395        455        515
                  ours
Only your station is left: 435 to 475 kHz."}

   :rectified-if
   {:wave "
  ################################################
  ________________________________________________
Only the top half is left.  Still a blur at this speed."
    :spectrum "
   #               #                     #
   #              ###                   ###
  -+---------------+---------------------+----> kHz
   0-20           455                   910
  message
The message has appeared down near 0 kHz, among faster parts."}

   :carrier-copy
   {:wave "
   _     _     _     _     _     _     _     _
  / '._.' '._.' '._.' '._.' '._.' '._.' '._.' '.
A steady sine wave, the same every cycle."
    :spectrum "
                   #
                   #
  -----------------+--------------------------> kHz
                  455
One pure spike."}

   :mixed-signal
   {:wave "
  ################################################
  ''''''''''''''''''''''''''''''''''''''''''''''''
A blur riding on a slower shape."
    :spectrum "
   #                                     #
   #                                    ###
  -+-------------------------------------+----> kHz
   0-20                                 910
  message                            leftover
The message near 0 kHz, and a leftover at twice the IF."}

   :message
   {:wave "
 9 |
 8 |
 7 |        ########
 6 |        ########
 5 |        ########
 4 |################
 3 |################
 2 |########################
 1 |################################
   +--------------------------------> time
    0                       333 us
One cycle of the message: a staircase of four steps.
It repeats every 333 microseconds."
    :spectrum "
   #  #  #  #  #  #
   #  #  #  #  #  #
  -+--+--+--+--+--+---------------------------> kHz
   3  6  9 12 15 18
A 3 kHz tone and its harmonics, all below 20 kHz."}})

;; Hints, a ladder per puzzle room: nudge -> idea -> formula -> answer.
;; Each `hint` in that room gives the next one; the last one repeats.
(def room-hints
  {:rf-room
   ["You study the filter.  It decides what reaches the tuner's mixer... so what should it keep, and what must it stop?"
    "You realise it should keep your station whole and drop the far-away signals.  Maybe the antenna-feed's spectrum in the scope room would show what is out there."
    "It clicks: the band has to cover 980 to 1020 kHz and stay below the 1910 kHz beacon."
    "You're sure of it now: band 950 1050"]
   :tuning
   ["An idea comes to mind: your station has to land on the receiver's IF (intermediate frequency).  Weren't there two numbers in the office?"
    "You remember that mixing makes copies at f_LO + f and |f_LO - f|.  The handbook page on mixing might help."
    "It adds up: f_LO = f_c + f_IF  or  f_LO = f_c - f_IF, with f_c = 1000 and f_IF = 455."
    "You're sure of it now: lo 1455  (or lo 545)"]
   :if-room
   ["You wonder: how do you keep your station and drop the neighbors?"
    "Maybe the if-signal's spectrum would tell you: how wide is your station, and how far away are the neighbors?"
    "It adds up: your station needs 2B = 40 kHz, and the neighbors start 40 kHz from the center, so the width must stay at or below 80."
    "You're sure of it now: width 60"]
   :scope-room
   ["An idea comes to mind: you could bring any signal you carry and look at it: time <signal>, freq <signal>."
    "You realise the spectra would show how wide your station is and where its neighbors are."
    "It clicks: the message's waveform is a picture.  You just need to read the height of each step."
    "You're sure of it now: recover the message, then time message"]
   :diode-room
   ["An idea comes to mind: what if you brought the clean-if here and used the diode?"
    "You realise the diode keeps the positive half, so the outline could be followed."
    "After that, the rc-filter to the east must be next."
    "You're sure of it now: use diode, then go east."]
   :rc-room
   ["You wonder: the capacitor should follow the outline, not the carrier... but how?"
    "You realise: too short and it follows every carrier wiggle; too long and it can't follow the message."
    "It adds up: 1/f_IF << RC << 1/B, and 1/455 kHz is about 2 us, 1/20 kHz is 50 us."
    "You're sure of it now: rc 10"]
   :osc-room
   ["An idea comes to mind: you need a copy of the carrier, as it is now."
    "You realise the carrier is at the IF (intermediate frequency) now, not 1000 kHz, and its phase must match too."
    "It adds up: output = cos(phi)/2 times the message.  Which phi makes cos(phi) biggest?"
    "You're sure of it now: osc 455 0"]
   :mixer-room
   ["You wonder: the mixer needs two inputs... the clean-if and the carrier-copy?"
    "You realise the carrier-copy comes from the oscillator room to the west; then you could use the mixer."
    "It's simple, really: use mixer"
    "You're sure of it now: use mixer, then go east."]
   :lowpass-room
   ["An idea comes to mind: keep the message, remove the leftover."
    "You realise the message is below 20 kHz, while the leftover sits at twice the IF (intermediate frequency)."
    "It adds up: 20 <= cutoff < 2 x 455 = 910."
    "You're sure of it now: cutoff 100"]
   :sampling-room
   ["You wonder: how fast, and for how long, do you need to sample?"
    "You remember Nyquist: the rate must be above twice the highest frequency reaching the adc, and the window must hold one whole cycle of the message."
    "It adds up: the clean-if spans 435 to 475 kHz, so fs > 2 x 475 = 950, and the window >= one message period = 1 / 3 kHz, about 333 us."
    "You're sure of it now: sample 1000 400"]
   :computer-room
   ["An idea comes to mind: what if you brought the samples and used the computer?"
    "You realise the program does the detection for you: it needs samples, nothing else."
    "It's simple, really: use computer"
    "You're sure of it now: use computer, then read the message on the scope."]})

;; Where to go next, by the signal form the player carries.  Used by `todo`
;; and by tools refusing the wrong signal.  Checked in this order.
(def next-steps
  [[:message        "You realise the message should be readable on the scope (scope room); then the code goes into the studio keypad."]
   [:mixed-signal   "Maybe the leftover could be removed in the low-pass room, east of the mixer room."]
   [:rectified-if   "You wonder if the RC (resistor-capacitor) filter room, east of the diode room, could trace the outline."]
   [:carrier-copy   "An idea comes to mind: mix it with the clean-if in the mixer room, east of the oscillator room."]
   [:samples        "Maybe the computer room, east of the sampling room, could run the program on these."]
   [:clean-if       "You realise the message has to be detected upstairs: the oscillator room (north), the sampling room (east) or the diode room (south)."]
   [:if-signal      "You wonder if the IF (intermediate frequency) filter room, north of the tuning room, could remove the neighbors."]
   [:filtered-feed  "An idea comes to mind: move your station to the IF (intermediate frequency) in the tuning room, east of the hallway."]
   [:antenna-feed   "Maybe it should be filtered first: the RF (radio frequency) filter room, west of the studio."]])

;; Said when the player carries no signal at all.
(def first-step
  "You wonder where to start.  Maybe the antenna-feed in the studio?  And the plaque and chassis in the office might hold two numbers you will need.")

;; The whole game state: one map.
(def init-state
  {:rooms init-rooms
   :items init-items
   :adventurer init-adventurer})
