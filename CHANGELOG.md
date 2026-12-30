# What changed

Every version of JQuanta Music, newest first. The version on top, with "Not released yet", is the one that is being made: add a line there for every change that you notice when you use it. Start a version with one sentence that sums it up: the page Development shows it on the line of that version.

## 0.3.0

Not released yet.

### The exercises

- On many exercise pages, the names of data and of ready-made code are links now. One click shows you the numbers or the code on GitHub.
- Every exercise page is clearer. You begin with a guess between three answers, and later on the page you see if you were right.
- "How sure is this?" now tells you for each part if it's exact, comes from a real source, or is our own choice. It also says what we left out.
- Every extra challenge has its own answer right below it, and more of them have an answer now. For example: how much smoother do four voices get if the bass is free, and what happens if the tones of a string are changed?

### Uses

- JQuanta Common 0.7.0. The sheet music sounds and looks as before.

## 0.2.0 (29 December 2026)

Ten new exercises, and whole pieces of music that you can hear, see and change.

### The exercises

- [Three violins, one melody](https://jquanta.dev/music/exercises/docs/level-1/3_three_violins/three_violins.html): in Pachelbel's Canon, three violins play the same melody at different times. Why does it still fit?
- [One pattern, a whole piece](https://jquanta.dev/music/exercises/docs/level-2/4_one_pattern/one_pattern.html): one of Bach's best-known pieces is made of one simple pattern. How can that be enough for a whole piece?
- [How far can you get with four notes?](https://jquanta.dev/music/exercises/docs/level-2/5_four_notes/four_notes.html): let a program find the most famous motif in the world, in the opening of Beethoven's Fifth
- [Can dice write a waltz?](https://jquanta.dev/music/exercises/docs/level-2/6_dice_waltz/dice_waltz.html): play a game of more than 200 years old, count its 46 quadrillion waltzes, and find the secret plan
- [Sad in tiny steps](https://jquanta.dev/music/exercises/docs/level-3/3_tiny_steps/tiny_steps.html): follow the chords of a famous prelude by Chopin, do an experiment about sad music, and find one of 3 billion slides
- [Two hands that disagree](https://jquanta.dev/music/exercises/docs/level-1/4_two_hands/two_hands.html): the rhythm 3 against 2. Why is it so hard to tap, and what do you hear if it goes very fast?
- [Twelve bars](https://jquanta.dev/music/exercises/docs/level-1/5_twelve_bars/twelve_bars.html): build a small blues band, and play a solo with five notes
- [From a whisper to a storm](https://jquanta.dev/music/exercises/docs/level-1/6_whisper_to_storm/whisper_to_storm.html): listen to the Allegretto from Beethoven's Seventh, look at its map, find out what makes it exciting, and make a storm of your own. You only change a few words in a program. If you like to program, [build it yourself](https://jquanta.dev/music/exercises/docs/level-1/6_whisper_to_storm/build_the_storm.html)
- [Cherry blossoms](https://jquanta.dev/music/exercises/docs/level-1/7_cherry_blossoms/cherry_blossoms.html): a Japanese song with only five different notes. Change its notes, its rhythm or its order, find out what makes it that song, and make a tune of your own
- [Four chords](https://jquanta.dev/music/exercises/docs/level-1/1_four_chords/four_chords.html) is new: you get a program that works, listen to two rows of chords, look at them, change one, and make your own row. The old exercise is now an extra page, [Build the four chords yourself](https://jquanta.dev/music/exercises/docs/level-1/1_four_chords/build_the_chords.html)
- [The song machine](https://jquanta.dev/music/exercises/docs/level-3/4_song_machine/song_machine.html): a program learns from eight old folk songs, and invents new ones

### The pages

- [For teachers](https://jquanta.dev/music/docs/for_teachers.html) shows which topics the exercises cover, and which ones are not there yet. What is the same for every subject moved to [For teachers and parents](https://jquanta.dev/docs/for_teachers.html).
- [The homepage](https://jquanta.dev/music/#time) has a history of music now, from 1100 until today: eight ideas that changed what you hear, with the people who used them, and why we chose them. You can play eleven pieces right there, from Hildegard von Bingen to Scott Joplin, and listen for one idea. The exercises are also grouped by what you want to know, and the parts for programmers are at the end.
- [What do you learn with music?](https://jquanta.dev/music/docs/learning.html): the goal, four moments to learn from, and the ideas that the exercises are about.
- [Add a piece](https://jquanta.dev/music/docs/add_a_piece.html): how to add a piece of your own, as one text file.
- [Making your own music](https://jquanta.dev/music/exercises/docs/making_music.html) has three new examples that you can run, one for each picture that moves with the music: `ChordAnimationExample`, `TonnetzAnimationExample` and `PieceSheetExample`. The last one plays the Allegretto from Beethoven's Seventh.

### The library

- `Pieces` has whole pieces of music, by composer and by genre: Bach's Prelude in C, the opening of Beethoven's Fifth, the Allegretto from his Seventh until the whole orchestra plays, a prelude by Chopin, the opening of Debussy's *Prélude à l'après-midi d'un faune*, 176 bars for a dice waltz, eight folk songs, a song by Hildegard von Bingen from about 1175, the first part of Josquin's *Ave Maria … virgo serena* for four voices, the opening of Mozart's *Eine kleine Nachtmusik* for strings, *Sakura* for a singer and a koto, the first part of a song by Barbara Strozzi, and the first part of Joplin's *The Entertainer*. Each piece is one text file in abc, and `AbcReader` tells you the line if there is a mistake in it.
- `PieceSound` plays a whole piece, with all its voices.
- A piece can be soft and loud. A file has the signs from `!pp!` to `!ff!`, and `!<(!` and `!>(!` for louder and softer. You hear them in `PieceSound`, and you see them in `PieceSheet`.
- `PieceMap` shows a whole piece at once, with a row for every voice, how many notes there are, and how loud it is. It moves along while the piece plays. You can switch voices off, jump to another bar, and mark a tune or a rhythm wherever it comes back.
- `Motif` finds a tune or a rhythm in a whole piece, also if it is higher or lower.
- `Layers` makes a piece out of a few chords and a plan with signs, such as `"..x*"`: which voice plays when, and what it does.
- `Remix` changes one thing in a piece: other notes, the same lengths, another order, or backwards. So you can hear what that one thing does.
- `Tune` makes a tune out of a few short parts and a plan, such as `"ABBA"`.
- `Chord.named("Am")` gives you a chord by its name.
- `PieceSheet` shows a piece as sheet music, or only its first bars. Four exercises have a picture of it.
- `ChordQuality` has 23 more kinds of chords, so 34 in total: such as Esus4, Csus2, C5, C6, Cadd9, C9, C7♭9 and C13. [Making your own music](https://jquanta.dev/music/exercises/docs/making_music.html) has the whole list.
- `setDirection(Direction.DOWN)` makes the voices of `ChordAnimation` and `TonnetzAnimation` go down from chord to chord, and `Direction.UP` makes them go up.
- `addArpeggio` plays a chord one note at a time, on the chord wheel and on Euler's map: up, down, or there and back. You can choose the notes for both hands, and `Chord.notesFrom` helps with that.
- `addScore` opens a second window with the same music as sheet music. The notes that sound are red, on the wheel or the map and on paper at the same time.
- `addKeySignatures` puts a ring around the circle of fifths, with the sharps or flats that every key has on paper.
- C♯ major works. Before, asking for its last chord was an error, and so was a `ChordAnimation` in that key.
- `play()` plays the music of `ChordAnimation` or `TonnetzAnimation` without a picture. So you can listen first, and look later.
- `addAt` plays notes together with the chords of an animation, such as a melody. On the map, the note of now has a bigger dot.
- On the circle of fifths, the ball waits during a chord that has no place on the wheel, such as Esus4. Before, it went away.
- The upper voices of an animation always stay above the lowest one.

### Uses

- JQuanta Common 0.6.0, for the sheet music, and for loud and soft.
- You no longer need to install Maven. `./mvnw test`, or `.\mvnw test` on Windows, gets it for you and checks that everything works.

## 0.1.0 (25 December 2026)

The first version: seven exercises about harmony, and three pictures that move with the music.

### The exercises

- [Four chords](https://jquanta.dev/music/exercises/docs/level-1/1_four_chords/four_chords.html): why do the four chords of many pop songs sound so good together?
- [Bright or dark?](https://jquanta.dev/music/exercises/docs/level-1/2_bright_or_dark/bright_or_dark.html): only one key is different. Why does one chord sound bright, and the other one dark?
- [The chord that wants to go home](https://jquanta.dev/music/exercises/docs/level-2/1_going_home/going_home.html): how can a chord make you wait for the end?
- [A walk over Euler's map](https://jquanta.dev/music/exercises/docs/level-2/2_eulers_map/eulers_map.html): how do you go to another key, without a bump?
- [Why 12 keys?](https://jquanta.dev/music/exercises/docs/level-2/3_twelve_keys/twelve_keys.html): why do the notes start again after 12 keys, and not after 10 or 20?
- [Four voices, like Bach](https://jquanta.dev/music/exercises/docs/level-3/1_four_voices/four_voices.html): can Java write music for four singers, as smoothly as possible?
- [Why do some chords clash?](https://jquanta.dev/music/exercises/docs/level-3/2_why_clash/why_clash.html): can you calculate which notes melt together, and which ones fight?

### The pages

- [Making your own music](https://jquanta.dev/music/exercises/docs/making_music.html): small, complete examples for a melody, a row of chords and a walk over the map.
- [For teachers](https://jquanta.dev/music/docs/for_teachers.html): which exercise fits your lesson, what to do for real, and questions to discuss.

### The library

- Notes, scales, chords and rows of chords, that know their names and their sounds. `VoiceLeading` finds the smallest steps from one chord to the next.
- `ChordAnimation` plays chords, and shows them on the circle of fifths and as lines, one for every voice. `setTension` adds a curve below them, with your own idea of tension.
- `TonnetzAnimation` plays chords, and shows how they walk over Euler's map of notes. Click a triangle to hear its chord.

### Uses

- Java 25, and JQuanta Common 0.4.0 for the sound.
