# Making your own music

**You don't have to play an instrument, or read music. There are three ways to make music with Java, and all of them take three steps: create it, add notes or chords, play it.**

| | `SimpleSound` | `ChordAnimation` | `TonnetzAnimation` |
|---|---|---|---|
| **Use it for** | Melodies, and anything else you can think of | Rows of chords | Walking from chord to chord |
| **You give it** | Numbers of piano keys | Chords | Chords |
| **You see** | Nothing | The circle of fifths, and a line for every voice | Euler's map of notes |

## A melody

Every key of the piano has a number. 60 is the C in the middle, and 61 is the next key, a black one.

Make a new class `MelodyExample` in `exercises/src/main/java/jquanta/music/exercises`, copy this into it, and run it:

```java
package jquanta.music.exercises;

import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;

public class MelodyExample {

    public static void main(String[] args) {
        // 1. Create the sound: an instrument, and beats per minute
        SimpleSound sound = new SimpleSound(Instrument.PIANO, 120);

        // 2. Add notes: how many beats, and which key
        int[] melody = {64, 64, 65, 67, 67, 65, 64, 62, 60, 60, 62, 64};
        for (int note : melody) {
            sound.add(1, note);
        }
        sound.add(1.5, 62);
        sound.add(0.5, 60);
        sound.add(2, 60);

        // Chords below it, at the same time
        sound.addAt(0, 4, 48, 52, 55);
        sound.addAt(4, 4, 43, 47, 50);
        sound.addAt(8, 4, 48, 52, 55);
        sound.addAt(12, 2, 43, 47, 50);
        sound.addAt(14, 2, 48, 52, 55);

        // 3. Play it
        sound.play();
    }
}
```

Do you know it? Ludwig van Beethoven wrote this melody for his ninth symphony.

- `add` puts a note **after** everything that is there already.
- `addAt` puts it at a beat that you choose. The music starts at beat 0.
- With **more keys**, such as `add(4, 60, 64, 67)`, they sound together. That's a chord.
- `addRest(2)` adds two beats of silence.
- `play()` waits until the music is over. `start()` doesn't wait, so your program goes on.

**Your turn:** play it in another key. Every note goes up by 2. And what happens if you change every 64 into 63, and every 52 into 51?

<details>
<summary>The answer</summary>

Higher or lower, it's still the same song. But with 63 and 51, it's in minor. A song about joy becomes a sad one! [Bright or dark?](level-1/2_bright_or_dark/bright_or_dark.md) is about that.

</details>

## Chords that you can see

Now you don't need numbers. You say which key you are in, and which chords of that key you want. Call this class `ChordExample`:

```java
package jquanta.music.exercises;

import jquanta.common.sound.Instrument;
import jquanta.music.Chord;
import jquanta.music.PitchClass;
import jquanta.music.Progression;
import jquanta.music.Scale;
import jquanta.music.visuals.ChordAnimation;

public class ChordExample {

    public static void main(String[] args) {
        // 1. Create the animation
        Scale key = Scale.major(PitchClass.F);
        ChordAnimation music = new ChordAnimation("My song", key, 100);
        music.setInstrument(Instrument.GUITAR);

        // 2. Add chords: a whole row, or one at a time
        music.add(4, Progression.of(key, "I vi ii V7"));
        music.add(8, Chord.major(PitchClass.F));

        // 3. Show and play it
        music.show();
    }
}
```

This window opens:

![On the left a wheel with all chords. The chords F, Dm, Gm and C are connected. On the right the notes of each chord, with a line for every voice](making_music_chords.png)

- The Roman numbers count the chords of your key. Capitals are for major, and small letters for minor.
- Do you write a chord that doesn't exist? Then Java tells you what is wrong, and which one you probably mean.
- **Click a chord** on the wheel to hear it.
- Java chooses the notes, so that every voice moves as little as possible. You can also choose them yourself: `music.add(4, chord, notes)`.

## More chords

`Chord.major` and `Chord.minor` make the two chords that you hear most. For all other chords, say which kind you want. This is a row of chords that many songs use: Am, Dm, G, C, F, Bm7♭5, Esus4, E. Put it above the `main` of `ChordExample`, and import `java.util.List`:

```java
static final List<Chord> WELL_KNOWN = List.of(
        Chord.minor(PitchClass.A),
        Chord.minor(PitchClass.D),
        Chord.major(PitchClass.G),
        Chord.major(PitchClass.C),
        Chord.major(PitchClass.F),
        new Chord(PitchClass.B, ChordQuality.HALF_DIMINISHED_SEVENTH),
        new Chord(PitchClass.E, ChordQuality.SUSPENDED_FOURTH),
        Chord.major(PitchClass.E));
```

And these lines go in the `main`. Import `ChordQuality` and `Direction` from `jquanta.music` too:

```java
Scale key = Scale.minor(PitchClass.A);
ChordAnimation music = new ChordAnimation("Going down", key, 80);
music.setDirection(Direction.DOWN);
for (Chord chord : WELL_KNOWN) {
    music.add(2, chord);
}
music.show();
```

- **Which way?** With `Direction.DOWN`, no voice above the lowest one goes up, so you hear and see the music go down. `Direction.UP` is the other way. Without this line, every voice takes the closest note.
- **Which chords are there?** These are all kinds, with the notes that they have on a C:

| You see | You write | The notes on a C |
|---|---|---|
| C | `MAJOR` | C E G |
| Cm | `MINOR` | C E♭ G |
| Cdim | `DIMINISHED` | C E♭ G♭ |
| Caug | `AUGMENTED` | C E G♯ |
| Csus2 | `SUSPENDED_SECOND` | C D G |
| Csus4 | `SUSPENDED_FOURTH` | C F G |
| C5 | `POWER` | C G |
| C6 | `MAJOR_SIXTH` | C E G A |
| Cm6 | `MINOR_SIXTH` | C E♭ G A |
| C6/9 | `SIXTH_NINTH` | C E G A D |
| Cadd9 | `ADDED_NINTH` | C E G D |
| Cm(add9) | `MINOR_ADDED_NINTH` | C E♭ G D |
| C7 | `DOMINANT_SEVENTH` | C E G B♭ |
| Cmaj7 | `MAJOR_SEVENTH` | C E G B |
| Cm7 | `MINOR_SEVENTH` | C E♭ G B♭ |
| Cm7♭5 | `HALF_DIMINISHED_SEVENTH` | C E♭ G♭ B♭ |
| Cdim7 | `DIMINISHED_SEVENTH` | C E♭ G♭ B♭♭ |
| Cm(maj7) | `MINOR_MAJOR_SEVENTH` | C E♭ G B |
| Cmaj7♯5 | `AUGMENTED_MAJOR_SEVENTH` | C E G♯ B |
| C7♯5 | `AUGMENTED_SEVENTH` | C E G♯ B♭ |
| C7♭5 | `DOMINANT_SEVENTH_FLAT_FIFTH` | C E G♭ B♭ |
| C7sus4 | `DOMINANT_SEVENTH_SUSPENDED_FOURTH` | C F G B♭ |
| C9 | `DOMINANT_NINTH` | C E G B♭ D |
| Cmaj9 | `MAJOR_NINTH` | C E G B D |
| Cm9 | `MINOR_NINTH` | C E♭ G B♭ D |
| C7♭9 | `DOMINANT_SEVENTH_FLAT_NINTH` | C E G B♭ D♭ |
| C7♯9 | `DOMINANT_SEVENTH_SHARP_NINTH` | C E G B♭ D♯ |
| C11 | `DOMINANT_ELEVENTH` | C E G B♭ D F |
| Cmaj11 | `MAJOR_ELEVENTH` | C E G B D F |
| Cm11 | `MINOR_ELEVENTH` | C E♭ G B♭ D F |
| Cmaj7♯11 | `MAJOR_SEVENTH_SHARP_ELEVENTH` | C E G B F♯ |
| C13 | `DOMINANT_THIRTEENTH` | C E G B♭ D F A |
| Cmaj13 | `MAJOR_THIRTEENTH` | C E G B D F A |
| Cm13 | `MINOR_THIRTEENTH` | C E♭ G B♭ D F A |

Some of them have more notes than the four voices of `ChordAnimation`. Then Java does what musicians do too: it leaves out the notes that you miss the least, such as the fifth.

**A chord with another low note**, such as C/E, is the chord of C with an E below it. For that, choose the notes yourself: `music.add(4, chord, notes)`.

## One note at a time

Piano players often break a chord: the left hand holds a low note, and the right hand plays the chord one note at a time. That is an *arpeggio*. It works for `ChordAnimation` and `TonnetzAnimation`. Write this instead of `music.add(2, chord)`, and import `Arpeggio`:

```java
music.addArpeggio(4, chord, Arpeggio.UP_AND_DOWN);
```

- **Which way?** Choose `UP`, `DOWN`, `UP_AND_DOWN` or `DOWN_AND_UP`. For the chord Am, `UP_AND_DOWN` is A C E A E C A. The low note starts alone, and these seven notes follow it.
- **Do you want to choose the notes yourself?** Say what each hand plays. Here, the left hand holds two A's, and the right hand has four notes of the chord, from A4 up. Import `Note` too:

```java
Chord chord = Chord.minor(PitchClass.A);
List<Note> left = List.of(PitchClass.A.inOctave(2),
        PitchClass.A.inOctave(3));
List<Note> right = chord.notesFrom(PitchClass.A.inOctave(4), 4);
music.addArpeggio(4, chord, left, right, Arpeggio.UP_AND_DOWN);
```

## The sharps and flats of every key

On paper, a key has its sharps or flats at the start of every line. Musicians call them the *key signature*. This line puts them around the wheel. Write it above `music.show()`:

```java
music.addKeySignatures();
```

![The wheel with all chords, and around it a ring with twelve short staves. At the top, C has no sharps or flats. To the right, every key has one sharp more. To the left, every key has one flat more](making_music_keys.png)

- **Start at the top.** C has no sharps or flats. Every step clockwise is one sharp more, and every step the other way is one flat more. At the bottom they meet: a key with six sharps has the same notes on the piano as one with six flats.
- **Major and minor share them.** F and Dm are in the same slice, so F major and D minor both have one flat.
- **Your own key** is blue.

## See the sheet music too

Put this line above `music.show()`:

```java
music.addScore();
```

A second window opens below the first one, with the same music on paper. The notes that sound are red in both windows, so you can learn to read them while you listen. It works for `TonnetzAnimation` too. That one has no key yet, so you say which one it is: `map.addScore(Scale.minor(PitchClass.A))`.

## A walk over the map

`TonnetzAnimation` works the same, but you don't need a key. Put these lines in the `main` of `ChordExample`, and import `jquanta.music.visuals.TonnetzAnimation`:

```java
TonnetzAnimation map = new TonnetzAnimation("My walk", 80);
map.add(2, Chord.major(PitchClass.C));
map.add(2, Chord.minor(PitchClass.E));
map.add(2, Chord.major(PitchClass.G));
map.show();
```

Now the chords are triangles, and you see which ones are neighbors. [A walk over Euler's map](level-2/2_eulers_map/eulers_map.md) explains it.

**A melody on top:** a chord sounds all at once, but `addAt` adds notes at a beat that you choose. Put this before `map.show()`, and import `Note`. On the map, you can follow the big dots:

```java
Note[] melody = {PitchClass.C.inOctave(5), PitchClass.E.inOctave(5),
        PitchClass.B.inOctave(4), PitchClass.G.inOctave(4)};
for (int i = 0; i < melody.length; i++) {
    map.addAt(i, 1, melody[i]);
}
```

## A whole piece

The library has whole pieces too, with all their voices. Put these lines in a `main`, and import `Piece` and `Pieces` from `jquanta.music.pieces`, and `PieceSound` and `PieceSheet` from `jquanta.music.visuals`:

```java
Piece piece = Pieces.get("classical/bach/prelude_in_c");
System.out.println(piece.title() + ", " + piece.bars() + " bars");
PieceSound.of(piece, Instrument.PIANO).play();
PieceSheet.of(piece, 4).show();
```

`PieceSheet` writes it as sheet music. Here you see only the first 4 bars. Without the 4, you see the whole piece.

`Pieces.names()` gives you the list. Every piece is a small text file, so you can also [add a piece](../../docs/add_a_piece.md) yourself.

## Examples that you can run

Do you want to see the pictures first? These three programs are ready. Run them, and change what you like:

| Example | What you see and hear |
|---|---|
| [`ChordAnimationExample`](https://github.com/jquanta/jquanta-music/blob/master/exercises/src/main/java/jquanta/music/exercises/examples/ChordAnimationExample.java) | Nine chords in G, with a curve that shows how tense they are |
| [`TonnetzAnimationExample`](https://github.com/jquanta/jquanta-music/blob/master/exercises/src/main/java/jquanta/music/exercises/examples/TonnetzAnimationExample.java) | A walk around one note on Euler's map. All six chords have a C |
| [`PieceSheetExample`](https://github.com/jquanta/jquanta-music/blob/master/exercises/src/main/java/jquanta/music/exercises/examples/PieceSheetExample.java) | Sheet music that plays: the Allegretto from Beethoven's Seventh. The low strings begin very softly, and in the end the whole orchestra plays |

They are in `exercises/src/main/java/jquanta/music/exercises/examples`.

## It doesn't work!

<details>
<summary>I hear nothing</summary>

Is the sound of your computer on? Does it go to your speakers, and not to headphones that you aren't wearing? Did you call `play()` or `show()` at the end?

</details>

<details>
<summary>All notes sound at the same time</summary>

`sound.add(1, 60, 64, 67)` is one chord. For a melody, use `add` once for every note.

</details>

<details>
<summary>My window opens only after the music</summary>

`play()` waits until the music is over. Put `show()` above it, or use `start()`.

</details>

<details>
<summary>My second window doesn't open</summary>

It waits until the music of the first window is over. Click **Stop** in the first window if you don't want to wait.

</details>

<details>
<summary>I hear the old notes again</summary>

`play()` always starts at beat 0, with everything that you added. For something new, make a new `SimpleSound`.

</details>

## Use it in the exercises

- **`SimpleSound`:** [Build the four chords yourself](level-1/1_four_chords/build_the_chords.md), [Bright or dark?](level-1/2_bright_or_dark/bright_or_dark.md) and [Three violins, one melody](level-1/3_three_violins/three_violins.md), where notes sound at the same time. [Two hands that disagree](level-1/4_two_hands/two_hands.md) is all about rhythm, and in [Twelve bars](level-1/5_twelve_bars/twelve_bars.md) you build a small blues band. In [How far can you get with four notes?](level-2/5_four_notes/four_notes.md), a whole piece comes from a file. And in [Can dice write a waltz?](level-2/6_dice_waltz/dice_waltz.md), the dice choose what you hear
- **`ChordAnimation`:** [Four chords](level-1/1_four_chords/four_chords.md), [The chord that wants to go home](level-2/1_going_home/going_home.md) and [Four voices, like Bach](level-3/1_four_voices/four_voices.md)
- **`TonnetzAnimation`:** [A walk over Euler's map](level-2/2_eulers_map/eulers_map.md)
