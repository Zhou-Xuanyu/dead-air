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
                :brief "I can’t see any signs on the door, but if there is one I bet it would say RF and not specify a thing."
                :desc "Related father, relatively far; realistically foolproof, regrettably fumbled; raging fool, reigning farce; ruminatingly faltered, rudimentary fetters. Radio Frequency, rf-filter. I had a dream once, in it I heard a sound from a radio singing: raining feathers, rain on my feathers kills me with fevers, with the haunting grating timbre of gramophones and I laughed when I woke up because what on earth can rain do to birds? It wouldn’t even scratch a feather."
                :dir {:north :stairs
                      :east  :studio}
                :contents #{:rf-filter}}
   :studio     {:title "in the studio"
                :brief "The dim on-air button that is the absent Sun, the flickering mixer indicators that are erratic fireflies, the silence that is simply silence, the person that counts as human existence. A tranquil summer night."
                :desc "I never knew whether my parents were presenters or technicians. Mostly I was just left to my own devices in the empty dressing rooms, looking down at my hands, and then my twiddling thumbs would spin my gaze out towards the closed studio door, and I would hear their voices behind it. I am in the silence behind the studio door when they clocked out and took me home, among the undiscernible sliders and buttons, beside the keypad that dimly shines blue, as blue as Earth and I look upwards to the slightly compromised darkness like the universe tracing a cable to a wall-jack to an antenna-feed to the antenna that disappears in sight, behind the obscuring ceiling and the blinding darkness."
                :dir {:north :hallway
                      :west  :rf-room
                      :east  :archive}
                :contents #{:wall-jack :antenna-feed :keypad}}
   :archive    {:title "in the archive"
                :brief "I had a reading lamp just like that in my room, and sometimes I went to bed with it left on. There really wasn’t much difference apart from the slight warm hue in my eyes when I closed them. Sometimes for no reason this hue made my eyes burn as if I was looking directly at the sun, but I just kept sleeping anyway, and I would eventually fall asleep just the same. The Sun would seep into the curtains in the morning, and the lamp light was just negligible by then."
                :desc "I never liked archives. The corridors between the shelves always make me claustrophobic, and this time is no different, but there is a reading lamp left on at the far end like a vanishing point, and the rays it emits make me realize how dusty this place actually is. I coughed my way through. I can almost feel the irregularities of the silhouettes of the tape reels and the logbooks on me, on my skin, like hives and rashes, but at least there are no echoes. I managed to go through, and under the lamp there is an open handbook, written in handsome italic. I tried to learn that when I was 13, but I just didn’t have much resolution in me. I have written in print capitals ever since to escape the impossible nuances of handwriting."
                :dir {:north :tuning
                      :west  :studio}
                :contents #{:handbook}}

   ;; --- floor 1, middle row ---
   :stairs     {:title "at the foot of the stairs"
                :brief "I see light from above."
                :desc "We take the stairs like we take ill, like we take a break like we take flight. What do we take when we take the stairs? Hearts and extremities and replaceable modules, such as bags, such as memories which come with the additional kit of joy or suffering or anything you like, but why do they matter? It’s just the intermeshing of two cogs, truncated and straightened, that hardly matters once it’s over."
                :dir {:up    :landing
                      :north :office
                      :east  :hallway
                      :south :rf-room}
                :contents #{}}
   :hallway    {:title "in the hallway"
                :brief "If I just remain stationary and think for a while, I’d be standing at the center of a compass rose, but hallways are for moving, and I am on the move."
                :desc "A tunnel through darkness made of darkness. And echoes as well, since I am setting foot in here now, loud and rippling echoes that sound like when a stone is thrown into a pond, except the pond is filled with wind and the wind splatters upon contact like water. I am way too slow for the Doppler effect to be perceptible, but it wasn’t like that when I was younger. I ran backwards into a hallway while a sine wave was playing in the room I was facing, and it went siiiiiiiiiiine – siiiiiiiiiiiiiiiiiiigh and I must have cried, I must have cried like kids being themselves or adults being sad, but all I actually remember was the burning brine at the corners of my lips that felt like blisters or ulcers, and I kept running and running until I hit the wall and I howled in pain and tears kept oozing out like the blood that should have to affirm the accident. My mother took me to one of the empty dressing rooms and said: shhhhhhhhhhh, as if she was trying to blow out a candle.\n\nSomething is on the wall, and it might be a map, as I feel something papery when running my palm across it. Then I feel the chill of a metal frame, illuminated by what remains of the lamp light in the archive. The writings in the frame seem to say “credits”."
                :dir {:north :scope-room
                      :south :studio
                      :west  :stairs
                      :east  :tuning}
                :contents #{:map :credits}}
   :tuning     {:title "in the tuning room"
                :brief "I would expect that something so many other things depend on should move on its own, should sort itself out. I’m too used to the revolution of planets, the implementation of gravity and the automatic occurrence of death to appreciate how a dial feels when I move it."
                :desc "Blinking status lights and their halos are the only source of light in this room, and halos only exist in your eyes and cannot be trusted, because they create an illusion of space, because I just knocked my shin hard on something thanks to that. It might be a bench or a table or a worktop, but I don’t really care at this point. Upon getting closer, I can see a conspicuous dark shade and some small ones beneath it among the status lights that look like a large tuner dial and its knobs, but nothing more apart from that, and it doesn’t bother me."
                :dir {:north :if-room
                      :west  :hallway
                      :south :archive}
                :contents #{:tuner}}

   ;; --- floor 1, top row ---
   :office     {:title "in the station office"
                :brief "And the hourglass renews itself with the turbulence I bring whenever I enter."
                :desc "It’s a still-life in here. Lights left on for shadows, an old receiver chassis for something to take the space outlined by the shelves. I sit behind the desk and kick my feet up, and my heels fall right within the coffee ring, then I see a plaque across the room like a scarred bronze mirror. I wish the office could be larger and the desk could be further away so that the plaque can look like a strange coin, or a lost medal, or a distant star. Everything that glows in the distance in the dark is a star, everything that is illuminated in the dark is a metaphor, and here I am framed by the light among the falling dust, and I’d call this room a snow globe if I smile, or an hourglass regardless of anything. How many seconds older have I been?"
                :dir {:east  :scope-room
                      :south :stairs}
                :contents #{:plaque :desk :chassis}}
   :scope-room {:title "in the scope room"
                :brief "I shout hello, echoes come roaring back at me, and the image of the oscilloscope remains perfectly still, the image of the line used by children to depict the earth."
                :desc "Only the image of the oscilloscope hovers in the darkness, a green, flat line. A scope that grants sight to nothing. What’s wrong, hi, buddy you’re as cool as a cucumber, hello, is anyone there, kiddo, aren’t you a bit too quiet, daddy’s worried about you, that’s the sequence of wording my father used to employ in the event of my sudden silence. Not silence, anti-sound, the sound of being alone in a hotel room. When he got to the worried part I would cry, I would silently contort my face and wet my eyes and he would be silent and would hold me in his arms, sometimes lifting me up, sometimes squatting down for me. Then I would stop crying, and we would call it a day."
                :dir {:west  :office
                      :east  :if-room
                      :south :hallway}
                :contents #{:scope}}
   :if-room    {:title "in the IF filter room"
                :brief "I see 455, I acknowledge 455, I’ll try to remember 455, but it’s too unimportant for the effort."
                :desc "The if-filter is fixed at 455 kHz. I’m not going to argue with that. My parents taught me to respect reality whenever they could."
                :dir {:west  :scope-room
                      :south :tuning}
                :contents #{:if-filter}}

   ;; --- floor 2 ---
   :landing      {:title "on the second-floor landing"
                  :brief "Another time I dreamt of opening a tattoo shop upstairs in a townhouse. I would put my patrons on a gramophone and put on a Venetian carnival mask, and then I would sing into the horn so that the needle would vibrate on their skins and they would get the patterns they wanted. One of them didn’t specify any patterns, they just told me what to sing. As the gramophone worked I saw curves, I saw a heart for Cupid, a heart for anatomy, a rugged boulder for Sisyphus, a solid circle like a full stop, and a solid rectangular bar like a redaction mark. Then I woke up to a lethal stomachache."
                  :desc "Away from the stairs fork three corridors. I dreamt of this place a lot, mostly nightmares, of being chased down the left, of limping down the right and leaving a trail of oily blood, of being frozen where the corridors fork. I dreamt of the middle corridor only once, with my chest open and my mother chasing me, let me get it stitched up, sometimes she said, and other times she said god what has the doctor done to you. I was more perplexed than afraid because I thought if I stick my hand into my chest and squeeze on my heart manually, I could get a more forceful blood circulation and might even run faster. I did run faster, I ran faster and faster until my feet felt like they were stepping on the carpets back home. Then I tripped over, there was a pair of children’s scissors on the ground. I woke up as my heart landed on it."
                  :dir {:down  :stairs
                        :north :osc-room
                        :east  :sampling-room
                        :south :diode-room}
                  :contents #{}}
   ;; north row: coherent path
   :osc-room     {:title "in the oscillator room"
                  :brief "The book said decay is only the second phase of a sound."
                  :desc "I wasn’t impressed even when I first encountered an actual oscillator as a child. It was just a microwave that lost its mind to me, and so were any other knob-operated electronics. Then I turned 15 and decided to try music production on a whim, and my mother put a book about its basics on my desk one evening. I remember reading the book until sunrise and how my eyelids felt like they were held up there by inertia or the suspension of entropy, but all I actually did was to write some nonsensical melodies, and disregarded this episode altogether soon after. I told my parents I’d found my life’s calling in making electronic music, asked them to imagine their child being the next Aphex Twin, and that must have been why they bought me this book at all. Except I don’t think they bought it one bit, I remember them responding to my proclamation in the same manner as calling spending the summer by the sea a good idea."
                  :dir {:south :landing
                        :east  :mixer-room}
                  :contents #{:oscillator}}
   :mixer-room   {:title "in the mixer room"
                  :brief "Why would a face leave apertures for eyes? Isn’t that the characteristic of a mask?"
                  :desc "This mixer that I am seeing is not the kind of mixer I’ve read about. I had been an aspiring DJ a few months after the Aphex Twin delusion, until I realized that I’d read all about mixers in that book already, with it the realization that it is too tired for a whim, and that tired whims are no whims at all, then I relinquished the idea altogether. My mother saw the look on my face at that instant, she said I’ve grown up while straining her voice to hold back her tears. I remember that I couldn’t take it anymore. I remember that I rushed to the mirror in the bathroom and the image of a heinous pimple caught my eye. My expression had changed to the old childish annoyed curiosity then, and that was all I saw in me. I thought disappointment was a fascist word because of the double s in the spelling."
                  :dir {:west :osc-room
                        :east :lowpass-room}
                  :contents #{:mixer}}
   :lowpass-room {:title "in the low-pass room"
                  :brief "Give me a blot of light whose shape comes with corners on the wall opposite the entrance, and I’ll call it a door, the way out, but I won’t take it, it just isn’t the sensible thing to do."
                  :desc "I’ve exhausted the recollection about my whim in the room before, nothing else comes into my mind. I see a shape that signifies a contraption that is called a low-pass. Names are for dying people or at least weary people. I am very weary now, but I appreciate my inadequacy."
                  :dir {:west :mixer-room}
                  :contents #{:low-pass}}
   ;; middle row: digital path
   :sampling-room {:title "in the sampling room"
                   :brief "Let me make the conversion, let me say I was a child once and turn the sentence into something that isn’t a sound, into silence, effectively."
                   :desc "The analog-to-digital converter, the adc, is in the sampling room. Am I noticing the clash between conversion and sampling or am I demonstrating my illiteracy? I retract this statement, I never wanted to make a ceremonious fool of myself. Let me preserve some dignity in untimely sadness, let me mourn the loss of the word to and the two hyphens although I am the culprit this time. Oh screw it, let me cry for something I know but never understand. But I won’t cry. And I can’t cry. And there goes the lethal question."
                   :dir {:west :landing
                         :east :computer-room}
                   :contents #{:adc}}
   :computer-room {:title "in the computer room"
                   :brief "The screen lights up and you can’t see yourself anymore, and nor I me."
                   :desc "A computer illuminates the room like an old TV. A computer’s keyboard clicks like a lock, a computer’s mouse clicks like a lock, a computer on which my fingers twitch like a heart. Digital rendezvous. Kraftwerk. What the Internet has infflicted upon me. ThankyOu, that was our old Wi-Fi password, so that there would be no more of that Father’s Day or Mother’s Day nonsense, said my parents, type it in on these days – you need to every day for your browsing anyways - and consider your obligation fulfilled. I said thank you to them."
                   :dir {:west :sampling-room}
                   :contents #{:computer}}
   ;; south row: envelope path
   :diode-room   {:title "in the diode room"
                  :brief "And the light from the bench lamp flounces around the diode like a monstrance."
                  :desc "I guess I don’t have to make sense of why there is an entire room dedicated to a diode. It could be anything ranging from obscure management decisions to cult-like worship, and anything would end up entangled in Therapese and be traced back to childhood trauma, and the speculation would subside, and the room would keep being the way it has been."
                  :dir {:north :landing
                        :east  :rc-room}
                  :contents #{:diode}}
   :rc-room      {:title "in the RC filter room"
                  :brief "I remember that the color of my hair has never changed so far."
                  :desc "I see the rc-filter, and the only way out is back. I don’t like back, I don’t miss back then. I just keep remembering, or maybe reciting, something that is neither poetry to enjoy nor law to govern. I guess it has to be classified as stand-up comedy then: few make me laugh, more make me smile, all make my lips bend."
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
                  :desc "A framed list:\n\n  Dead Air, a CS 225 honors project.\n  The idea comes from ECE 210, Analog Signal Processing.\n\n  Thanks to my dear friend Ermes W., who rewrote the whole text of the game, which I consider the soul of any text adventure game.  I totally enjoy playing the game like reading a novel.\n\n  Thanks to Prof. Wei He, my ECE 210 instructor: a very nice person and a great teacher, even though I missed too many lectures.\n\n  Thanks to Prof. Mattox Beckman, instructor of the CS 225 honors section, for introducing this interesting language.\n\n  And thanks to all my other friends who tried the game and gave me valuable feedback to make it better."}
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
   ;; Seconds played in earlier sessions (from a save).
   :time-before 0
   ;; Clock reading when this session began.
   :session-start nil})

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
