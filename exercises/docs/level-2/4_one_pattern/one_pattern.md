# One pattern, a whole piece

**One of Bach's best-known pieces is made of one simple pattern. How can that be enough for a whole piece?**

![On the left five notes, from low to high. On the right, the same five notes one after the other: 1, 2, 3, 4, 5, 3, 4, 5, and then the same again](one_pattern.svg)

- **Level:** 2, from about 15 years old
- **Music:** broken chords, and tension in a whole piece
- **Java:** arrays, loops, comparing pairs, a chart
- **You get:** a file with the notes of the piece, and three methods to finish

In 1722, Johann Sebastian Bach finished a book with 24 preludes, one for every key. A **prelude** is a piece that comes before another one. The first prelude, in C, is the best known. Many people who learn the piano play it.

It has no melody that you can sing. It has no words, and almost no surprises in the rhythm. For 32 bars, the hands do exactly the same thing. (A **bar** is a small piece of the music, here four beats.) So why doesn't it get boring?

**Guess first:** Some chords feel like rest. Other chords are tense: you want the music to go on. Where in the 32 bars are the most tense chords: **at the start**, **in the middle**, or **in the last third**?

## Step 1: five notes become eight

Bach needs only five notes for a bar. Call them 1 to 5, from low to high. He plays them in this order: **1 2 3 4 5 3 4 5**. Then he plays the same eight notes again, and the bar is full.

This is what the first four bars look like for a pianist:

![Sheet music of the first four bars, on two staffs](one_pattern_score.png)

Work in `exercises/src/main/java/jquanta/music/exercises/level2/OnePattern.java`. Finish the method `pattern`: it gets five notes, and gives back eight. Then play the first bar in `main`. The notes are in `BARS[0]`, and every note takes 0.25 beats:

```java
SimpleSound sound = new SimpleSound(Instrument.PIANO, 66);
for (int note : pattern(BARS[0])) {
    sound.add(0.25, note);
}
sound.play();
```

<details>
<summary>Hint</summary>

In Java, you count from 0. So note 1 is `five[0]`, and note 5 is `five[4]`.

</details>

<details>
<summary>The answer</summary>

```java
static int[] pattern(int[] five) {
    return new int[] {five[0], five[1], five[2], five[3], five[4],
            five[2], five[3], five[4]};
}
```

You hear the chord C, but not all notes at once. Musicians call this a **broken chord**.

</details>

## Step 2: the whole piece

Finish `addBar`: it adds the pattern to the sound, two times. Then go through all 32 bars, and listen. It takes about two minutes.

At the end, you miss something. The last three bars don't have the pattern, so they are in the file as well: [`BAR_33`](https://github.com/jquanta/jquanta-music/blob/master/exercises/src/main/java/jquanta/music/exercises/level2/OnePattern.java#L25), [`BAR_34`](https://github.com/jquanta/jquanta-music/blob/master/exercises/src/main/java/jquanta/music/exercises/level2/OnePattern.java#L26) and [`LAST_CHORD`](https://github.com/jquanta/jquanta-music/blob/master/exercises/src/main/java/jquanta/music/exercises/level2/OnePattern.java#L27). Add them too.

How many numbers are in [`BARS`](https://github.com/jquanta/jquanta-music/blob/master/exercises/src/main/java/jquanta/music/exercises/level2/OnePattern.java#L13-L22)? And how many notes do you hear?

<details>
<summary>The answer</summary>

```java
static void addBar(SimpleSound sound, int[] five) {
    for (int half = 0; half < 2; half++) {
        for (int note : pattern(five)) {
            sound.add(0.25, note);
        }
    }
}
```

And in `main`:

```java
SimpleSound sound = new SimpleSound(Instrument.PIANO, 66);
for (int[] five : BARS) {
    addBar(sound, five);
}
for (int note : BAR_33) {
    sound.add(0.25, note);
}
for (int note : BAR_34) {
    sound.add(0.25, note);
}
sound.add(4, LAST_CHORD);
sound.play();
```

32 × 5 = 160 numbers become 32 × 16 = 512 notes. Your method knows the pattern, so the list only has to tell what *changes*.

</details>

A pianist does one thing more: the two lowest notes sound on, until the pattern starts again. Can you do that too? With `sound.addAt(start, beats, note)`, a note can start while another one still sounds.

<details>
<summary>The answer</summary>

```java
static void addBar(SimpleSound sound, int[] five) {
    int[] notes = pattern(five);
    for (int half = 0; half < 2; half++) {
        double start = sound.beats();
        for (int i = 0; i < notes.length; i++) {
            double beats = i < 2 ? 2 - 0.25 * i : 0.25;
            sound.addAt(start + 0.25 * i, beats, notes[i]);
        }
    }
}
```

The first note sounds for 2 beats, and the second one for 1.75. It sounds much warmer.

</details>

Do you want to follow the notes on paper? The library has the whole piece as well. This shows it as sheet music, and the notes that you hear turn red:

```java
PieceSheet.of(Pieces.get("classical/bach/prelude_in_c")).show();
```

It needs `import jquanta.music.pieces.Pieces;` and `import jquanta.music.visuals.PieceSheet;` at the top.

## Step 3: take the pattern away

What is left without the pattern? Play the five notes of every bar together, for one beat: `sound.add(1, five)`. That's 32 chords, in half a minute.

Do you still know the piece? And close your eyes: where do you feel rest, and where do you want the music to go on?

<details>
<summary>The answer</summary>

It's still the same piece, only in a hurry. So the pattern is not the story. The **chords** are the story, and the pattern gives you time to hear them.

Most people feel rest at the start and at the end. In between, there is more and more tension, above all after the middle. In the next step, you find out if a program can see that too.

</details>

## Step 4: measure the tension

Let's make a model again, and a very simple one. Take two different notes of a bar. Move them by octaves, until they are as close as possible. They **clash** if they are:

- **1 or 2 keys apart:** they are neighbors, such as B and C, or C and D
- **6 keys apart:** the tense pair from [The chord that wants to go home](../1_going_home/going_home.md), such as B and F

The method `distance` is ready. Finish `clashes`: how many pairs of notes clash? The same note in two octaves counts only once. Then print the number for all 32 bars. Which bars have no clash at all? And which ones have the most?

<details>
<summary>Hint</summary>

`note % 12` is the same for every C, and `distinct()` throws away the doubles:

```java
int[] notes = Arrays.stream(five).map(note -> note % 12)
        .distinct().toArray();
```

For the pairs, you need two loops. The second one starts one place after the first one, so that no pair counts twice.

</details>

<details>
<summary>The answer</summary>

```java
static int clashes(int[] five) {
    int[] notes = Arrays.stream(five).map(note -> note % 12)
            .distinct().toArray();
    int pairs = 0;
    for (int i = 0; i < notes.length; i++) {
        for (int j = i + 1; j < notes.length; j++) {
            int distance = distance(notes[i], notes[j]);
            if (distance == 1 || distance == 2 || distance == 6) {
                pairs++;
            }
        }
    }
    return pairs;
}
```

| Clashes | Bars |
|---|---|
| 0 | 1, 4, 5, 7, 11, 13, 15, 19, 25, 29 |
| 4 | 23, 28 |

The most tense bars are 23 and 28, both **in the last third**. All other bars have 1 or 2.

Look at the first four: 0, 1, 2, 0. That's a small wave: rest, tension, more tension, and rest again.

Now play bar 23 as one chord: `sound.add(4, 44, 53, 59, 60, 62)`. That's quite harsh, for a piece that sounds so sweet!

</details>

## Step 5: see the whole journey

Make a chart of the clashes, with the number of the bar on the horizontal axis. Then make a second chart, of the lowest note of every bar. What does Bach do with the tension? And where does the lowest note go?

```java
SimpleChart tension = new SimpleChart("Tension in the Prelude");
tension.setXAxis("Bar");
tension.setYAxis("Pairs that clash");
for (int i = 0; i < BARS.length; i++) {
    tension.addPoint("Clashes", i + 1, clashes(BARS[i]));
}
tension.show();
```

<details>
<summary>The answer</summary>

![A line that goes up and down between 0 and 2, and has two peaks of 4, at bars 23 and 28](one_pattern_tension.png)

The music breathes: tension comes, and goes away again. In the first 19 bars, you never wait long for a rest. But after bar 19, there is no rest for five bars, and bar 23 has the first peak of 4. Bar 25 gives you a short rest, and then comes the second peak.

![A line that goes down in steps from 60 to 36, with a long flat part at 43](one_pattern_bass.png)

The lowest note walks down, mostly in small steps. After 19 bars, it is one octave lower. At bar 32, it is two octaves lower, and that is where the piece ends.

But from bar 24 to bar 31, it doesn't move. For eight bars, Bach plays the same low G, while the chords above it change. Musicians call this a **pedal point**. The G wants to go to C, and Bach lets you wait for it.

</details>

## Step 6: your own prelude

Choose four chords that you like, with five notes each, from low to high. Give them to `addBar`. The four chords of a pop song work too.

And listen to the last three bars of Bach once more. Why do you think he stops with his pattern there?

<details>
<summary>The answer</summary>

This is C, G, Am and F, with a chord to end:

```java
int[][] own = {{48, 55, 60, 64, 67}, {43, 55, 59, 62, 67},
        {45, 52, 60, 64, 69}, {41, 53, 57, 60, 65}};
SimpleSound song = new SimpleSound(Instrument.PIANO, 66);
for (int[] five : own) {
    addBar(song, five);
}
song.add(4, 48, 55, 60, 64, 72);
song.play();
```

Nobody knows what Bach thought. But try it without his last bars: the music just stops. After 32 equal bars, a change is a clear sign. Something new happens, so this must be the end.

</details>

So how can one pattern be enough for a whole piece?

<details>
<summary>The answer</summary>

- **The pattern stays the same, and the chords change.** You stop listening to the pattern, and you hear the chords.
- **Tension comes and goes.** In small waves at first, and later in large ones.
- **There is a direction.** The lowest note goes down for two octaves, waits for eight bars, and comes home.

</details>

## How sure is this?

- **Exact:** the clashes in every bar, and the lowest notes.
- **From real sources:** the notes. We compared two copies of the piece, typed by different people, and all 35 bars are the same.
- **Our choice:** what a clash is. We tried a few rules on this piece, and chose a simple one that shows the journey well. So it may fit by luck. Does it also work for another piece? You have to try that to know it.
- **Our choice:** the speed. Pianists play this piece at very different speeds.

**Left out:**

- How far apart the notes are. Two notes next to each other clash much more than two notes with octaves between them. For our model, that's the same.
- The order. Our model says that bar 7 has no tension. But a chord also gets tension from what you heard before it.

So believe the two high peaks. Don't make too much of the difference between a bar with 1 clash and a bar with 2.

## Extra challenges

**Copy and paste.** Bach used one part of his piece twice, but lower. Let the program find it: which bars are the same as an earlier one, if you move every note by the same number of keys?

<details>
<summary>The answer</summary>

Bars 7 to 11 come back as bars 15 to 19, and every note is 7 keys lower. Bar 19 is also the same as bar 1, one octave lower. So after 19 bars, you are home again, but deeper.

</details>

**The missing key.** In bar 22, the lowest note is F♯. In bar 23, it is A♭. In between is one key that Bach doesn't play. Some old books have an extra bar there, with a G. Write a bar like that, and listen. Which one do you like better?

<details>
<summary>The answer</summary>

The extra bar has the chord Cm with a G below it, for example `{43, 51, 55, 60, 63}`. The step from F♯ to G to A♭ is smoother. But a student of Bach copied the piece in 1725, and his copy doesn't have it. So it is probably not by Bach.

</details>

**Your own pattern.** Keep the notes of Bach, and change only the order in `pattern`. Is it still his piece?

<details>
<summary>The answer</summary>

There is no wrong answer. If you play it for somebody who knows the piece, you will find out.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The notes:** the scores of [Mutopia](https://www.mutopiaproject.org/cgibin/make-table.cgi?searchingfor=BWV+846) and of the [Humdrum project](https://github.com/humdrum-tools/bach-wtc), after an old printed edition of all works of Bach.
- **The book of 1722:** Wikipedia, [The Well-Tempered Clavier](https://en.wikipedia.org/wiki/The_Well-Tempered_Clavier).
- **The extra bar:** Wikipedia, [Prelude and Fugue in C major, BWV 846](https://en.wikipedia.org/wiki/Prelude_and_Fugue_in_C_major,_BWV_846).

**Next:** [How far can you get with four notes?](../5_four_notes/four_notes.md)
