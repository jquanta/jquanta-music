# For teachers: choose a music exercise

**Seventeen exercises in which students discover how music works, by listening, looking and programming. This page helps you choose one, prepare it and discuss it.**

**Read first:** [For teachers and parents](https://jquanta.dev/docs/for_teachers.html) has everything that is the same for every subject: how you can help, how to install it, and what the three levels mean.

**On this page:** [Where to start](#where-to-start) · [What is different in music](#what-is-different-in-music) · [What it covers](#what-it-covers) · [Choose an exercise](#choose-an-exercise) · [Do it for real](#do-it-for-real) · [Questions to discuss](#questions-to-discuss) · [Solutions and tests](#solutions-and-tests)

## Where to start

- **They don't want to program:** choose Four chords, From a whisper to a storm or Cherry blossoms. The program works already, and students only change a few words in it.
- **They are new to Java:** begin with [The race](https://jquanta.dev/physics/exercises/docs/level-1/1_the_race/the_race.html) in JQuanta Physics. After that, do Four chords, and then its extra page, [Build the four chords yourself](../exercises/docs/level-1/1_four_chords/build_the_chords.md): it starts with an empty file, but the page helps with every step. [Making your own music](../exercises/docs/making_music.md) has small programs that are complete.

**The maths:** most exercises only need counting. Some use chance and percentages, and Why 12 keys? uses powers and logarithms.

## What is different in music

**The goal is to hear more.** Students can listen to a piece, point out what happens, explain why it works, and use that idea in music of their own. [What do you learn with music?](learning.md) shows how, and which exercise is about which idea.

**Nobody has to play an instrument or read music.** A note is the number of a piano key, and Java plays it. The names come later, when students need them. And you don't have to be a musician yourself. In a class with musicians, let them explain what they hear.

**Most exercises are about harmony:** which notes sound good together, and why one chord leads to the next. A few are about rhythm and melody. How sound itself works, with waves and vibrating strings, belongs to physics. Only *Two hands that disagree*, *Why 12 keys?* and *Why do some chords clash?* need a little of that, and they explain it.

**You need sound.** Give every student headphones, or one pair for two. Without them, a class with thirty different songs is hard to work in. The computer needs no other software: the sounds are in Java already.

**There are two kinds of answers.** That four chords fit in one scale is a fact, and a program can prove it. That they are beautiful is something that people decide, and not everybody decides the same. Every page tells which is which, under *How sure is this?*

## What it covers

Curricula for music differ a lot, so this table follows the parts that music is made of. [What do you learn with music?](learning.md) sorts the same exercises by idea.

| Topic | Exercises | In the library |
|---|---|---|
| Chords and harmony | [Four chords](../exercises/docs/level-1/1_four_chords/four_chords.md), [The chord that wants to go home](../exercises/docs/level-2/1_going_home/going_home.md), [A walk over Euler's map](../exercises/docs/level-2/2_eulers_map/eulers_map.md), [Four voices, like Bach](../exercises/docs/level-3/1_four_voices/four_voices.md), [Sad in tiny steps](../exercises/docs/level-3/3_tiny_steps/tiny_steps.md) | `Chord`, `Progression`, `VoiceLeading` |
| Scales, major and minor | [Bright or dark?](../exercises/docs/level-1/2_bright_or_dark/bright_or_dark.md), [Twelve bars](../exercises/docs/level-1/5_twelve_bars/twelve_bars.md), [Cherry blossoms](../exercises/docs/level-1/7_cherry_blossoms/cherry_blossoms.md) | `Scale`, `ScaleKind`, `Interval` |
| Melody | [Cherry blossoms](../exercises/docs/level-1/7_cherry_blossoms/cherry_blossoms.md), [The song machine](../exercises/docs/level-3/4_song_machine/song_machine.md) | `Tune`, `Remix` |
| Rhythm | [Two hands that disagree](../exercises/docs/level-1/4_two_hands/two_hands.md), [Twelve bars](../exercises/docs/level-1/5_twelve_bars/twelve_bars.md) | `Meter`, `TimedNotes` |
| Voices together | [Three violins, one melody](../exercises/docs/level-1/3_three_violins/three_violins.md), [From a whisper to a storm](../exercises/docs/level-1/6_whisper_to_storm/whisper_to_storm.md), [Four voices, like Bach](../exercises/docs/level-3/1_four_voices/four_voices.md) | `Voice`, `Layers` |
| How a piece is built | [One pattern, a whole piece](../exercises/docs/level-2/4_one_pattern/one_pattern.md), [How far can you get with four notes?](../exercises/docs/level-2/5_four_notes/four_notes.md), [Can dice write a waltz?](../exercises/docs/level-2/6_dice_waltz/dice_waltz.md) | `Arpeggio`, `Motif`, `Piece` |
| Sound and tuning | [Why 12 keys?](../exercises/docs/level-2/3_twelve_keys/twelve_keys.md), [Why do some chords clash?](../exercises/docs/level-3/2_why_clash/why_clash.md) |  |
| **Not yet** | Playing an instrument, singing from sheet music, recording and mixing, music with other tones than those of a piano, most music from outside Europe and America |  |

## Choose an exercise

Short on time? After the step in the last column, students have the answer to the main question, or the largest part of it.

### Level 1: from about 13 years old

| Exercise | Music | Java | Stop after |
|---|---|---|---|
| [1. Four chords](../exercises/docs/level-1/1_four_chords/four_chords.md) | Chords that belong together, major and minor, keys | Running a program, changing a few words. [An extra page](../exercises/docs/level-1/1_four_chords/build_the_chords.md) is for programmers | Step 3 |
| [2. Bright or dark?](../exercises/docs/level-1/2_bright_or_dark/bright_or_dark.md) | Major and minor | Lists, random numbers, `record`. Is it luck? | Step 4 |
| [3. Three violins, one melody](../exercises/docs/level-1/3_three_violins/three_violins.md) | A canon, a bass that repeats, notes of a chord | Arrays, loops, `%`, counting, a chart | Step 5 |
| [4. Two hands that disagree](../exercises/docs/level-1/4_two_hands/two_hands.md) | Rhythm, 3 against 2, from rhythm to tone | Loops, text, `%`, whole numbers and numbers with a point, a chart | Step 5 |
| [5. Twelve bars](../exercises/docs/level-1/5_twelve_bars/twelve_bars.md) | The blues, a bass, the shuffle, the minor pentatonic scale | Arrays, loops, `%`, counting, random numbers | Step 4 |
| [6. From a whisper to a storm](../exercises/docs/level-1/6_whisper_to_storm/whisper_to_storm.md) | A tune with more and more voices, an orchestra, loud and soft | Running a program, changing a few words. [An extra page](../exercises/docs/level-1/6_whisper_to_storm/build_the_storm.md) is for programmers | Step 3 |
| [7. Cherry blossoms](../exercises/docs/level-1/7_cherry_blossoms/cherry_blossoms.md) | What makes a melody, five notes, the plan of a song | Running a program, changing a few words | Step 3 |

### Level 2: from about 15 years old

| Exercise | Music | Java | Stop after |
|---|---|---|---|
| [1. The chord that wants to go home](../exercises/docs/level-2/1_going_home/going_home.md) | The chord V7, the leading note, the tritone | Types from a library, streams, giving a method to another method | Step 3 |
| [2. A walk over Euler's map](../exercises/docs/level-2/2_eulers_map/eulers_map.md) | Changing key, chords that share notes | `Map`, `Queue`, finding the shortest way | Step 3 |
| [3. Why 12 keys?](../exercises/docs/level-2/3_twelve_keys/twelve_keys.md) | Octaves and fifths, tuning. Powers and logarithms | Loops, `Math`, a chart | Step 4 |
| [4. One pattern, a whole piece](../exercises/docs/level-2/4_one_pattern/one_pattern.md) | Broken chords, tension in a whole piece, a pedal point | Arrays, going through pairs, charts | Step 5 |
| [5. How far can you get with four notes?](../exercises/docs/level-2/5_four_notes/four_notes.md) | A motif, rhythm, voices that take turns | Lists of records, finding a pattern, counting | Step 4 |
| [6. Can dice write a waltz?](../exercises/docs/level-2/6_dice_waltz/dice_waltz.md) | A waltz, a row of chords under every melody | A table with two dimensions, chance, big numbers, an experiment | Step 4 |

### Level 3: from about 17 years old

| Exercise | Music | Java | Stop after |
|---|---|---|---|
| [1. Four voices, like Bach](../exercises/docs/level-3/1_four_voices/four_voices.md) | Four-part harmony, and its rules | `record`, searching, dynamic programming | Step 4 |
| [2. Why do some chords clash?](../exercises/docs/level-3/2_why_clash/why_clash.md) | Consonance and dissonance, overtones | `record`, going through pairs, charts | Step 3 |
| [3. Sad in tiny steps](../exercises/docs/level-3/3_tiny_steps/tiny_steps.md) | Chords that slide in half steps, music and feelings | A method as a parameter, an experiment, recursion with a memory | Step 3 |
| [4. The song machine](../exercises/docs/level-3/4_song_machine/song_machine.md) | Melodies, upbeats, songs with a plan | Maps with lists as keys, records, chance, learning from examples | Step 3 |

**Do these first:** it helps to do

- Four chords before all the others, except From a whisper to a storm and Cherry blossoms. For the exercises in which students program, its extra page helps too
- The chord that wants to go home before A walk over Euler's map, One pattern, a whole piece, Can dice write a waltz? and Four voices, like Bach

Two hands that disagree, Why 12 keys? and Why do some chords clash? also fit in a maths or a physics lesson.

## Do it for real

| Exercise | What you do | What you need |
|---|---|---|
| Four chords | Play the four chords again and again, and let the class find songs that fit. Then put in one stranger. Who raises a hand? | A piano or a guitar, or the program |
| Bright or dark? | Play ten chords for the class. Everybody writes down what they hear. Compare the results with luck | The program, paper |
| Three violins, one melody | Sing Frère Jacques in three groups. Then let the second group start one beat after the first one | Nothing |
| Two hands that disagree | Half of the class claps 2, the other half claps 3. Then everybody tries both, with two hands on the table | Nothing |
| Twelve bars | Let the program play the band. In turns, everybody sings or plays a question, the same question again, and an answer | The program. If you have them: instruments with the notes C, E♭, F, G and B♭ |
| From a whisper to a storm | Everybody taps the rhythm *daaa da da daaa daaa* on the table, very softly. Every four times, one more group joins, and it gets a bit louder. Then stop all together | Tables |
| Cherry blossoms | Put five bells or five tones of a xylophone on a table: E, F, A, B and C. In pairs, students make two bars that the others can sing back. Then the class chooses a plan, such as A A B A | A xylophone, bells or a piano |
| The chord that wants to go home | Sing a song together, and stop one note too early | Nothing |
| A walk over Euler's map | Draw the map on the floor. Three students stand on the notes of a chord. For the next chord, only one may move | Chalk, a large floor |
| Why 12 keys? | Look inside a piano, and measure two strings that are an octave apart. Is one twice as long? Why not exactly? | A piano |
| One pattern, a whole piece | Five students each get one note. They play or sing in the order of the pattern, and change their notes when you say so | Five instruments, five bells, or a piano |
| How far can you get with four notes? | Clap the motif. Then let four groups throw it to each other, in the order of the text picture in step 5 | Nothing |
| Can dice write a waltz? | Throw real dice, sixteen times, and look up the bars in the table. Then play your waltz with the program | Two dice |
| Sad in tiny steps | Do the experiment of step 3 with the whole class. Everybody writes down a number for each version, before anybody talks | Paper, and the program of one student |
| The song machine | Everybody writes one note on a piece of paper, and only sees the note before it. Then sing the result. Do it again, and now everybody sees the last three notes | Paper, and a piano or a xylophone |
| Four voices, like Bach | Sing the four voices of the best row, with one group for each color | The program, and four groups that dare |
| Why do some chords clash? | Sing one long note together. Then let half of the class slide up very slowly | Nothing |

**Take care:** not everybody wants to sing for others, so let students choose. Some students hear the difference between major and minor badly, or not at all. That's no mistake, and it says nothing about how well they can program. And keep the sound low, above all with headphones.

## Questions to discuss

**What do you hear?**

- **Four chords, step 3:** compare the numbers of the whole class. Is a gray chord always a bad one?
- **Bright or dark?, step 6:** the scale says happy, and the speed says sad. Which one wins? Does everybody agree?
- **Three violins, one melody, step 6:** all notes of your part fit. So why does one part sound better than another one?
- **The chord that wants to go home, step 6:** for the model, Am is just as much home as C. What do your ears know that the model doesn't?
- **Twelve bars, step 4:** the note that rubs is one of the best. When is a note wrong?
- **From a whisper to a storm, step 3:** compare the numbers of the whole class. Which change makes the storm weaker for most of you? And what does the waiting do?
- **Cherry blossoms, step 3:** which version is still the same song? So what makes a song that song? And does somebody hear another mood than *dark* or *bright*?
- **Why do some chords clash?, step 1:** C and E sound nice, and two octaves lower they growl. What does that tell you about "nice" chords?
- **The song machine, the last question:** who made the new song: the people of the old songs, the machine, or the person who wrote the program?

**Can you put music in numbers?**

- **Two hands that disagree, step 5:** the program counts steps. Is that the same as how hard it is to tap? How would you measure that?
- **One pattern, a whole piece, step 5:** the chart shows two peaks. Do you hear them too, if you don't look at the chart?
- **How far can you get with four notes?, step 3:** the program finds what we told it to find. Which rule would you choose for the motif, and how many do you find then?
- **Can dice write a waltz?, step 5:** who made the waltz: the dice, the player, or the person who wrote the 176 bars?
- **Sad in tiny steps, step 3:** can you test a feeling? How many listeners do you need, and what must stay the same?
- **The chord that wants to go home, step 4:** why 1 point for a tritone, and not 2? How would you find out which one is better?
- **Four voices, like Bach, step 5:** the best row has the smallest number. Is it also the most beautiful one? What would you count?
- **Bright or dark?, step 3:** somebody has 7 of 10 right. Would you believe that they hear it? What would you do to be more sure?

**Are you born with it, or do you learn it?**

- **Four chords, How sure is this?:** the Tsimane' like harsh chords just as much as smooth ones. What does that say about our own taste?
- **Bright or dark?, How sure is this?:** children of 5 use only the speed, and older children also use major and minor. How could you find out if they learned it or just grew older?

**When are you really sure?**

- **Why 12 keys?, step 3:** the program tried 400 fifths, and none of them fits. Why isn't that a proof? And why is the step with odd and even numbers a proof?
- **Four voices, like Bach, step 4:** the program never looked at most of the rows. How can you still be sure that it found the best one?

## Solutions and tests

The complete programs are on the branch `solutions`: [see the solutions](https://github.com/jquanta/jquanta-music/tree/solutions/exercises/src/main/java/jquanta/music/exercises), in a folder for each level, [see their tests](https://github.com/jquanta/jquanta-music/tree/solutions/exercises/src/test/java/jquanta/music/exercises), or [download everything](https://github.com/jquanta/jquanta-music/archive/refs/heads/solutions.zip) to run them yourself.

There are no tests for students, because they choose their own names for methods. The tests of the solutions only fit our own programs.
