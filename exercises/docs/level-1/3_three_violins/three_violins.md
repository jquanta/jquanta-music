# Three violins, one melody

**Three violins play exactly the same melody. But the second one starts later, and the third one later still. Why isn't it a mess?**

![Four rows. The bass plays the same block seven times. Each violin plays the parts 1, 2, 3 and 4, and starts one block later than the violin above it](three_violins.svg)

- **Level:** 1, from about 13 years old
- **Music:** a canon, a bass that repeats, and notes that fit in a chord
- **Java:** arrays, loops, counting, a chart
- **You get:** a file with the notes, and three methods to finish

Maybe you have sung *Frère Jacques* in groups at school. One group starts, and the next group starts the same song a bit later. That's called a **canon**.

More than 300 years ago, the German composer Johann Pachelbel wrote a canon for three violins. Today, it's one of the best-known pieces in the world. He never knew that. His canon was printed for the first time in 1919, more than 200 years after he died.

**Guess first:** The second violin starts 8 beats after the first one. What if it starts only 1 beat later? Do **almost all** notes still fit, **about half** of them, or **almost none**?

## Step 1: eight low notes

Below the violins, there is a low instrument, such as a cello. This is called the **bass**. It has only eight notes, and plays them again and again, 28 times.

Work in `exercises/src/main/java/jquanta/music/exercises/level1/ThreeViolins.java`. The notes are in [`BASS`](https://github.com/jquanta/jquanta-music/blob/master/exercises/src/main/java/jquanta/music/exercises/level1/ThreeViolins.java#L11). Every number is a key on the piano, and every note lasts one beat. Put this in `main`, and run it:

```java
SimpleSound sound = new SimpleSound(Instrument.STRINGS, 60);
for (int i = 0; i < 8; i++) {
    sound.addAt(i, 1, BASS[i]);
}
sound.play();
```

`addAt` needs three things: at which beat the note starts, how many beats it lasts, and which key it is.

Now let the bass play **7 times**, so for 56 beats. Change only the loop.

<details>
<summary>Hint</summary>

`i` goes from 0 to 55, but `BASS` has only the places 0 to 7. After 7, you want 0 again. The operator `%` gives what is left after dividing: `8 % 8` is 0, and `9 % 8` is 1.

</details>

<details>
<summary>The answer</summary>

```java
for (int i = 0; i < 7 * 8; i++) {
    sound.addAt(i, 1, BASS[i % 8]);
}
```

You may know these notes already. Many people hear them at weddings.

</details>

## Step 2: one violin

The start of the melody is in [`MELODY`](https://github.com/jquanta/jquanta-music/blob/master/exercises/src/main/java/jquanta/music/exercises/level1/ThreeViolins.java#L14-L19). It has four parts, and each part lasts 8 beats. The first two parts have 8 notes. The last two have 16 notes in the same time, so they are twice as fast.

Finish `addViolin`. It gets the sound and the beat where the violin starts, and adds all four parts. Then let one violin start at beat 8, together with your bass.

<details>
<summary>Hint</summary>

How long is one note? `8.0 / part.length` works for both kinds of parts. Write `8.0` and not `8`, because in Java `8 / 16` is 0.

Part 0 starts at `start`, part 1 starts at `start + 8`, and so on.

</details>

<details>
<summary>The answer</summary>

```java
static void addViolin(SimpleSound sound, double start) {
    for (int p = 0; p < MELODY.length; p++) {
        int[] part = MELODY[p];
        double beats = 8.0 / part.length;
        for (int i = 0; i < part.length; i++) {
            double beat = start + 8 * p + i * beats;
            sound.addAt(beat, beats, part[i]);
        }
    }
}
```

And in `main`, above `play()`: `addViolin(sound, 8);`

</details>

## Step 3: three violins

Now the trick. The second violin starts 8 beats after the first one, and the third one 8 beats after the second. You need only two more lines.

How many numbers are in `BASS` and `MELODY` together? And how many notes do you hear?

<details>
<summary>The answer</summary>

```java
addViolin(sound, 8);
addViolin(sound, 16);
addViolin(sound, 24);
sound.play();
```

The lists have 8 + 48 = **56** numbers. You hear 56 notes of the bass, and 3 × 48 = 144 notes of the violins. That's **200** notes together. Pachelbel didn't have to write the second and the third violin at all: "do the same, but later" is enough.

</details>

This is how the first 32 beats look on paper. Every part of the melody has its own color:

![Sheet music for three violins and a bass. The first violin begins in bar 3, the second one in bar 5 with the same orange notes, and the third one in bar 7. The bass plays the same eight notes four times](three_violins_score.png)

A **bar** is the piece between two lines from top to bottom, here 4 beats. In bar 7, all three violins play, and each one has another color.

Do you want to hear it on real violins? These links go to YouTube:

- [Played on old instruments](https://www.youtube.com/watch?v=JvNQLJ1_HQ0), by the group Voices of Music
- [With a score that moves along](https://www.youtube.com/watch?v=T3uh75-OXQo), so you can see the violins follow each other

## Step 4: why does it fit?

At the same moment, three violins play three different parts of the melody. Why does that sound good?

Each note of the bass has a **chord**: three notes that sound good together, just like in [Four chords](../1_four_chords/four_chords.md). They are in [`CHORDS`](https://github.com/jquanta/jquanta-music/blob/master/exercises/src/main/java/jquanta/music/exercises/level1/ThreeViolins.java#L22-L25). The first one has the keys 62, 66 and 69. So on the first beat of the bass, a violin fits if it plays one of these notes. A higher or lower octave is fine too.

Finish `fits`. Then count for each of the four parts: how many notes fit in the chord of their beat?

<details>
<summary>Hint</summary>

The same note in another octave is 12 keys away, or 24. So `key % 12` is the same for both. For example, 62 and 74 both give 2.

In a part with 16 notes, there are two notes in every beat. Note `i` starts at beat `i * 8.0 / part.length`. With `(int)` in front, you get the number of the beat.

</details>

<details>
<summary>The answer</summary>

```java
static boolean fits(int key, int[] chord) {
    for (int note : chord) {
        if (note % 12 == key % 12) {
            return true;
        }
    }
    return false;
}
```

And in `main`:

```java
for (int[] part : MELODY) {
    int count = 0;
    for (int i = 0; i < part.length; i++) {
        int beat = (int) (i * 8.0 / part.length);
        if (fits(part[i], CHORDS[beat])) {
            count++;
        }
    }
    System.out.println(count + " of " + part.length);
}
```

| Part | Notes that fit |
|---|---|
| 1 | 8 of 8 |
| 2 | 8 of 8 |
| 3 | 13 of 16 |
| 4 | 15 of 16 |

So **44 of the 48** notes fit. That's the secret! All parts are made for the same eight chords. When a violin starts 8 beats later, the bass is back at its first note, and everything fits again.

The other 4 notes are short, and they are on their way to the next note. Your ear doesn't mind.

</details>

## Step 5: what if you start too early?

Now test your guess. Let the violins start at beats 1, 2 and 3, instead of 8, 16 and 24. How does it sound?

Then count again. Finish `howManyFit`: how many of the 48 notes fit, if the violin starts `late` beats after the bass? Try every number from 0 to 16, and make a chart.

<details>
<summary>Hint</summary>

Put your loops from step 4 in the method. Only the beat changes: it is `late` higher. After beat 7, the chords start again at 0, so use `% 8` once more.

This is the chart:

```java
SimpleChart chart = new SimpleChart("When may the violin start?");
chart.setXAxis("Beats after the bass");
chart.setYAxis("Notes that fit, of 48");
for (int late = 0; late <= 16; late++) {
    chart.addPoint("Notes that fit", late, howManyFit(late));
}
chart.show();
```

</details>

<details>
<summary>The answer</summary>

```java
static int howManyFit(int late) {
    int count = 0;
    for (int[] part : MELODY) {
        for (int i = 0; i < part.length; i++) {
            int beat = (int) (late + i * 8.0 / part.length);
            if (fits(part[i], CHORDS[beat % 8])) {
                count++;
            }
        }
    }
    return count;
}
```

![A line with three peaks of 44, at 0, 8 and 16 beats. In between it is much lower, and at 1 beat it is only 6](three_violins_chart.png)

With 1 beat, only 6 of the 48 notes fit. That's **almost none**. With 8 beats, 44 notes fit, and with 16 beats it's 44 again. Nothing in between is as good. The canon isn't magic: it works because the violin waits for exactly one round of the bass.

</details>

## Step 6: your own part

Write a part of 8 notes that fits, and play it with Pachelbel. That's easier than you think: for each beat, choose one of the three notes of the chord.

Let the program choose by chance first. Then make a better one yourself. How many of these parts are there?

<details>
<summary>The answer</summary>

```java
Random random = new Random();
int[] own = new int[8];
for (int beat = 0; beat < 8; beat++) {
    own[beat] = CHORDS[beat][random.nextInt(3)];
}
```

It needs `import java.util.Random;` at the top.

For every beat, you can choose from 3 notes. That makes 3 × 3 × 3 × 3 × 3 × 3 × 3 × 3 = **6,561** parts, and all of them fit.

But not all of them are beautiful. By chance, the melody jumps up and down. Look at the first part of Pachelbel: the next note is never more than 2 keys away. It fits, *and* you can sing it.

</details>

So how can three violins play the same melody at different times, and still fit?

<details>
<summary>The answer</summary>

- **The bass repeats.** After 8 beats, the same eight chords start again.
- **Every part fits on these chords.** So any part goes together with any other part.
- **The violins wait for exactly 8 beats.** With 1 beat less or more, almost no notes fit.

</details>

## How sure is this?

- **Exact:** how many notes fit, for each part and for each moment to start.
- **From real sources:** the notes. We compared the start of a printed book of 1929 with a copy that somebody else typed, and they are the same.
- **From real sources:** nobody knows when he wrote it. Pachelbel lived from 1653 to 1706, and his own paper is lost. The oldest copy that we have is from about 1840.
- **Our choice:** all notes in a part are equally long. At the very end of part 4, Pachelbel makes one note a little longer, and the last one shorter.

**Left out:**

- The rest of the piece. It has 57 bars of 4 beats, and we only use the first four parts of the melody.
- What your ears say. "It fits in the chord" is a simple rule. A note that doesn't fit can be the most beautiful one, if it comes at the right moment.

So the difference between 44 and 6 is real. But 44 of 48 doesn't mean that the other 4 notes are mistakes.

## Extra challenges

**Mix them.** Play the four parts in another order. Does it still fit? How many orders are there?

<details>
<summary>The answer</summary>

It still fits, because every part has the same chords. There are 4 × 3 × 2 × 1 = 24 orders. But Pachelbel starts slowly, and becomes faster. That's more exciting.

</details>

**Side by side.** While the second violin plays part 1, the first one plays part 2. How many keys are they apart, for each note?

<details>
<summary>The answer</summary>

4, 3, 3, 4, 4, 3, 4 and 9 keys. Two notes that are 3 or 4 keys apart sound sweet together. So the first two violins make a duet, and both of them only follow the same melody.

</details>

**Frère Jacques.** Take the song from [Bright or dark?](../2_bright_or_dark/bright_or_dark.md), and make a canon of it. How many beats must the second voice wait?

<details>
<summary>The answer</summary>

8 beats. Each line is 4 beats long and comes twice. So after 8 beats, the first voice begins a new line. You can do it with four voices.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The notes:** an old edition of [the canon by Max Seiffert, on IMSLP](https://imslp.org/wiki/Canon_and_Gigue_in_D_major,_P.37_(Pachelbel,_Johann)), a library of free scores, and the score of [Mutopia](https://www.mutopiaproject.org/cgibin/make-table.cgi?searchingfor=pachelbel+canon).
- **The story:** Wikipedia, [Pachelbel's Canon](https://en.wikipedia.org/wiki/Pachelbel%27s_Canon).

**Next:** [Two hands that disagree](../4_two_hands/two_hands.md)
