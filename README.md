# JQuanta Music

**Music that you can play with, in Java.** Find out why some chords sound good together, and hear it right away. Part of [Learn and play with science, in Java](https://jquanta.dev/).

| Exercise | Level | The question |
|---|---|---|
| [Four chords](exercises/docs/level-1/1_four_chords/four_chords.md) | 1 | Many pop songs use the same four chords. Why do they sound so good together? The program works already, and you change it |
| [Bright or dark?](exercises/docs/level-1/2_bright_or_dark/bright_or_dark.md) | 1 | Only one key is different. Why does one chord sound bright, and the other one dark? |
| [Three violins, one melody](exercises/docs/level-1/3_three_violins/three_violins.md) | 1 | How can three violins play the same melody at different times, and still fit? |
| [Two hands that disagree](exercises/docs/level-1/4_two_hands/two_hands.md) | 1 | Three taps with one hand, two with the other. Each hand is easy, so why is it so hard together? |
| [Twelve bars](exercises/docs/level-1/5_twelve_bars/twelve_bars.md) | 1 | Somebody says "a blues in C", and the whole band starts. How does everybody know what to play? |
| [From a whisper to a storm](exercises/docs/level-1/6_whisper_to_storm/whisper_to_storm.md) | 1 | The tune stays the same, but it grows from a few soft strings to a whole orchestra. How does Beethoven do that? |
| [Cherry blossoms](exercises/docs/level-1/7_cherry_blossoms/cherry_blossoms.md) | 1 | A song from Japan has only five different notes. How can that be a whole melody? |
| [The chord that wants to go home](exercises/docs/level-2/1_going_home/going_home.md) | 2 | How can a chord make you wait for the end? |
| [A walk over Euler's map](exercises/docs/level-2/2_eulers_map/eulers_map.md) | 2 | How do you go to another key, without a bump? |
| [Why 12 keys?](exercises/docs/level-2/3_twelve_keys/twelve_keys.md) | 2 | Why do the notes start again after 12 keys, and not after 10 or 20? |
| [One pattern, a whole piece](exercises/docs/level-2/4_one_pattern/one_pattern.md) | 2 | One of Bach's best-known pieces is made of one simple pattern. How can that be enough? |
| [How far can you get with four notes?](exercises/docs/level-2/5_four_notes/four_notes.md) | 2 | Beethoven's Fifth begins with three short notes and a long one. How can they be enough for a whole orchestra? |
| [Can dice write a waltz?](exercises/docs/level-2/6_dice_waltz/dice_waltz.md) | 2 | Sixteen throws with two dice, and you have a waltz. How can luck sound like real music? |
| [Four voices, like Bach](exercises/docs/level-3/1_four_voices/four_voices.md) | 3 | Can Java write music for four singers, as smoothly as possible? |
| [Why do some chords clash?](exercises/docs/level-3/2_why_clash/why_clash.md) | 3 | Can you calculate which notes melt together, and which ones fight? |
| [Sad in tiny steps](exercises/docs/level-3/3_tiny_steps/tiny_steps.md) | 3 | The melody of this piece by Chopin hardly moves. So why does it sound so sad? |
| [The song machine](exercises/docs/level-3/4_song_machine/song_machine.md) | 3 | Can a computer invent a folk song? |

- **Start:** open `exercises/src/main/java/jquanta/music/exercises/level1/FourChords.java`. You need Java 25 or newer, and your sound on.
- **To check that everything works:** `./mvnw test` in a terminal, or `.\mvnw test` on Windows. You need only Java: it gets Maven for you.
- **Your own music:** [Making your own music](exercises/docs/making_music.md) has small, complete examples.
- **See the pictures move:** run [`ChordAnimationExample`](exercises/src/main/java/jquanta/music/exercises/examples/ChordAnimationExample.java), [`TonnetzAnimationExample`](exercises/src/main/java/jquanta/music/exercises/examples/TonnetzAnimationExample.java) or [`PieceSheetExample`](exercises/src/main/java/jquanta/music/exercises/examples/PieceSheetExample.java).
- **Whole pieces:** [Add a piece](docs/add_a_piece.md) shows how to add your own, as one text file.
- **What you learn:** [to hear more](docs/learning.md) in every piece of music. You listen, look, change something, and make your own.
- **At school:** [For teachers](docs/for_teachers.md) helps you choose an exercise.
- **Library:** the folder `lib` knows notes, scales, chords, whole pieces and how voices move. The folder `visuals` draws them while they play.
- **Sound:** [JQuanta Common](https://github.com/jquanta/jquanta-common) plays the notes, with what is in Java already.
- **Solution:** on the branch `solutions`, with its tests.
- **After changing the text:** `sh exercises/docs/make-html.sh` makes the pages again.

Free to use, change and share under the [BSD 3-Clause license](LICENSE).
