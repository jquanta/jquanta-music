# How far can you get with four notes?

**Beethoven's Fifth Symphony begins with the best-known four notes in the world. How can they be enough for a whole orchestra?**

![Three short blocks of the same height, and then a long one that is lower. After that the same again, but everything is a bit lower](four_notes.svg)

- **Level:** 2, from about 15 years old
- **Music:** a motif, rhythm, and voices that take turns
- **Java:** lists of records, finding a pattern, counting, a chart
- **You get:** the first 21 bars as a list of notes, and four methods to finish

On December 22, 1808, it was cold in a theater in Vienna. Ludwig van Beethoven conducted a concert of four hours, with a new symphony: his fifth. A **symphony** is a long piece for an orchestra. This one begins with three short notes and a long one. You know them. Say it aloud: *da da da DAAA*.

A small idea like that, which comes back again and again, is called a **motif**.

**Guess first:** The opening lasts 21 bars, and the strings play 113 notes in it. How many of them belong to this motif: **about 1 in 4**, **about half**, or **almost 4 of every 5**?

## Step 1: three short, one long

Work in `exercises/src/main/java/jquanta/music/exercises/level2/FourNotes.java`. Finish `addMotif`. A short note lasts half a beat. And the first one doesn't start on the beat, but half a beat later: this famous piece begins with silence!

Then play the first five bars in `main`. Key 67 is a G, and 63 is an E flat.

```java
SimpleSound sound = new SimpleSound(Instrument.STRINGS, 216);
addMotif(sound, 0, 67, 63, 4);
addMotif(sound, 6, 65, 62, 6);
sound.play();
```

Now change things. First give all notes another key, but keep the rhythm. Then keep the keys, but make all four notes equally long. When do you still know it?

<details>
<summary>Hint</summary>

If the motif starts at `beat`, the short notes start at `beat + 0.5`, `beat + 1` and `beat + 1.5`. The long one starts at `beat + 2`.

`sound.addAt(start, beats, key)` adds one note.

</details>

<details>
<summary>The answer</summary>

```java
static void addMotif(SimpleSound sound, double beat,
        int shortKey, int longKey, double longBeats) {
    for (int i = 1; i <= 3; i++) {
        sound.addAt(beat + i * 0.5, 0.5, shortKey);
    }
    sound.addAt(beat + 2, longBeats, longKey);
}
```

Most people still know it with other keys, even if you only clap it. But with four equal notes, it's gone. The **rhythm** makes this motif.

</details>

## Step 2: one voice alone

[`OPENING`](https://github.com/jquanta/jquanta-music/blob/master/lib/src/main/resources/jquanta/music/pieces/classical/beethoven/symphony_5_opening.abc) has the first 21 bars, for four groups of strings: violin 1, violin 2, viola and cello. What one group plays is called a **voice**. `OPENING.voices()` gives you all four.

A voice has a list of [`TimedNotes`](https://github.com/jquanta/jquanta-music/blob/master/lib/src/main/java/jquanta/music/pieces/TimedNotes.java). Each one is a moment: a note, a few notes together, or a rest. You need these methods:

| Method | What it gives |
|---|---|
| `start()` | At which beat it starts |
| `beats()` | How many beats it lasts |
| `isRest()` | Is it silence? |
| `notes()` | The notes. `Note.midi(moment.notes())` gives you the keys |

Finish `addVoice`, and play violin 1 alone. What do you miss? Then add all four voices.

<details>
<summary>The answer</summary>

```java
static void addVoice(SimpleSound sound, Voice voice) {
    for (TimedNotes moment : voice.notes()) {
        if (!moment.isRest()) {
            sound.addAt(moment.start(), moment.beats(),
                    Note.midi(moment.notes()));
        }
    }
}
```

And in `main`:

```java
SimpleSound alone = new SimpleSound(Instrument.STRINGS, 216);
addVoice(alone, OPENING.voices().getFirst());
alone.play();
```

Violin 1 has holes: in bars 6, 7 and 11, it plays nothing at all. But together, you hear one melody that goes on and on. **Nobody in the orchestra plays that melody.** It jumps from one group to the next, and your ears put it together. You can see that on paper:

![Sheet music of the first ten bars. First, all four groups play the same rhythm together, with a fermata in bars 2 and 5. Then violin 2 begins alone in bar 6, the viola follows in bar 7, and violin 1 in bar 8](four_notes_score.png)

In bar 6, violin 2 has the three short notes. In bar 7, it's the viola, and in bar 8 violin 1. The others play a long note, or wait.

</details>

Beethoven wrote a special sign above some of the long notes, a **fermata**. It means: hold this note for longer, as long as you like. [`PieceSound`](https://github.com/jquanta/jquanta-music/blob/master/visuals/src/main/java/jquanta/music/visuals/PieceSound.java) does that for you:

```java
PieceSound.of(OPENING, Instrument.STRINGS).play();
```

In the picture in the answer, you see it in bars 2 and 5: a bow with a dot below it. [`PieceSheet`](https://github.com/jquanta/jquanta-music/blob/master/visuals/src/main/java/jquanta/music/visuals/PieceSheet.java) shows all 21 bars as sheet music, and plays them too. The notes that you hear turn red, and everybody waits at a fermata:

```java
PieceSheet.of(OPENING).show();
```

Do you want to hear a real orchestra? These links go to YouTube:

- [The whole symphony starts here](https://www.youtube.com/watch?v=n3EiRynr1Us), by the Boston Philharmonic
- [With a score that moves along](https://www.youtube.com/watch?v=rRgXUFnfKIY), so you can see who plays

## Step 3: let the program find it

You hear the motif many times. Can a program find it too? In step 1 you heard that the rhythm is what counts. So let's say:

> A motif is three notes of half a beat, and then a note of one beat or more.

Finish `isMotif`. It looks at place `i` in the list and the three places after it. Then count the motifs in each voice.

<details>
<summary>Hint</summary>

First make sure that there are four moments left: if `i + 3` is not a place in the list, the answer is `false`.

A rest also has a number of beats. So look at `isRest()` too.

</details>

<details>
<summary>The answer</summary>

```java
static boolean isMotif(List<TimedNotes> notes, int i) {
    if (i + 3 >= notes.size()) {
        return false;
    }
    for (int j = i; j < i + 3; j++) {
        if (notes.get(j).isRest() || notes.get(j).beats() != 0.5) {
            return false;
        }
    }
    TimedNotes last = notes.get(i + 3);
    return !last.isRest() && last.beats() >= 1;
}
```

And in `main`:

```java
for (Voice voice : OPENING.voices()) {
    int count = 0;
    for (int i = 0; i < voice.notes().size(); i++) {
        if (isMotif(voice.notes(), i)) {
            count++;
        }
    }
    System.out.println(voice.name() + ": " + count);
}
```

| Voice | Motifs |
|---|---|
| Violin 1 | 7 |
| Violin 2 | 6 |
| Viola | 6 |
| Cello | 3 |

That's **22 motifs** in 21 bars.

</details>

## Step 4: test your guess

A motif has 4 notes, and no note is in two motifs. So which part of all notes belongs to one? Count the moments that are not a rest, and compare.

And do the 22 motifs all have the same keys? Print the notes of each one. What stays the same, and what does Beethoven change?

<details>
<summary>The answer</summary>

The voices have 32, 31, 30 and 20 notes, so 113 together. (Three keys at the same moment count as one.) And 22 × 4 = 88 of them are in a motif. That's 78%, so **almost 4 of every 5** notes! The rest are mostly long notes, and the three loud chords at the end.

What stays, and what changes?

- **The rhythm** is always the same. That's how our program found them.
- **The three short notes** are the same key in 15 motifs. In the other 7, the third note goes a step away.
- **The long note** is lower than the note before it in 18 motifs, and higher in 4.
- **The keys** change all the time, and so do the instruments.

So it's never boring, but you always know it again.

</details>

## Step 5: who has it now?

Make a picture with only text. Finish `row`: for every bar, it has a `#` if this voice starts a motif there, and a dot if not. Print the four rows below each other. What do you see after bar 5?

Then make a chart: how many motifs have you heard since the start, after each bar?

<details>
<summary>Hint</summary>

A bar has 2 beats. So `(int) (moment.start() / 2)` is the number of the bar, if you count from 0.

This gives you 21 dots that you can change: `char[] row = ".".repeat(21).toCharArray();`. And `new String(row)` makes a text of it again.

</details>

<details>
<summary>The answer</summary>

```java
static String row(Voice voice) {
    char[] row = ".".repeat(OPENING.bars()).toCharArray();
    for (int i = 0; i < voice.notes().size(); i++) {
        if (isMotif(voice.notes(), i)) {
            double start = voice.notes().get(i).start();
            row[(int) (start / 2)] = '#';
        }
    }
    return new String(row);
}
```

```text
#.#....#...#.#.#.#...  Violin 1
#.#..#...#....#..#...  Violin 2
#.#...#...#...#.#....  Viola
#.#..............#...  Cello
```

In bars 1 and 3, everybody plays it together, as loud as they can. After that they take turns, very softly: violin 2, viola, violin 1, and again violin 2, viola, violin 1. It's like a ball that they throw to each other. In bar 18 it comes back in three voices at once, and the music gets louder.

![The line of all voices together jumps to 8 in the first three bars. After bar 5, it goes up by one in almost every bar, until 22 at bar 18](four_notes_chart.png)

From bar 6 to bar 18, somebody starts the motif in every bar, except in bars 9 and 13. There, the last long note still sounds. So there is almost no rest, and that makes the music so exciting.

</details>

## Step 6: your own piece

Now you. Take only one motif, and make a piece of 10 bars or more. You may change the keys, but not the rhythm. Let every motif start one bar after the one before it, and make the long notes long, so that they sound together.

<details>
<summary>Hint</summary>

Notes that sound at the same time should fit together. So take the keys from one chord for two or three bars, and then from the next chord. For example Am, with the keys 57, 60, 64 and 69.

</details>

<details>
<summary>The answer</summary>

This is one with the chords Am, Dm, E and Am:

```java
int[][] keys = {{57, 52}, {64, 60}, {69, 64}, {65, 62}, {69, 65},
        {74, 69}, {71, 68}, {76, 71}, {80, 76}, {81, 69}};
SimpleSound own = new SimpleSound(Instrument.STRINGS, 200);
for (int bar = 0; bar < keys.length; bar++) {
    addMotif(own, 2 * bar, keys[bar][0], keys[bar][1], 4);
}
own.play();
```

One rhythm and four chords, and it already sounds like a story.

</details>

So how can four notes be enough for a whole orchestra?

<details>
<summary>The answer</summary>

- **The rhythm stays the same.** So you know it again, whatever else happens.
- **Everything else changes.** The keys, the instruments, and loud or soft.
- **The voices take turns.** One small idea goes around, and together it becomes a long melody.

</details>

## How sure is this?

- **Exact:** how many motifs there are in these 21 bars, with our rule.
- **From real sources:** the notes. We compared a copy that somebody typed with a printed book of 1862, bar by bar. In bar 20, the copy had one wrong note, and we followed the book.
- **Our choice:** what a motif is. We only looked at the rhythm. If the three short notes must have the same key too, you find 15 and not 22.

**Left out:**

- The double bass, the clarinets and the other wind instruments. They also play in these bars. They mostly play the same notes as the strings, higher or lower.
- The rest. The whole first part of the symphony has about 500 bars. The motif comes back very often, but we didn't count it there.
- A famous story. Many books say that Beethoven said about the four notes: "This is how fate knocks at the door." But it was his secretary, Anton Schindler, who told that, and he made up many other things. So don't believe it too quickly.

So "almost 4 of every 5" is true for the strings in the opening. For the whole symphony, we don't know.

## Extra challenges

**Is it luck?** Every voice has many short notes. Maybe you find motifs in any order! Put the notes and rests of each voice in an order by chance with `Collections.shuffle`, and count again. Do that 1,000 times.

<details>
<summary>The answer</summary>

No. By chance, about 5 motifs are left, and never as many as 22. Make a copy of the list first: `new ArrayList<>(voice.notes())`, because you can't change the list of a voice.

</details>

**Another piece.** Use your program on `Pieces.get("classical/bach/prelude_in_c")`, the piece from [One pattern, a whole piece](../4_one_pattern/one_pattern.md). How many motifs do you find?

<details>
<summary>The answer</summary>

None. Bach has a pattern too, but with only short notes.

</details>

**A secret letter.** In Morse code, three short signs and a long one are a letter. Which one? In the Second World War, the BBC used this motif on the radio. Why?

<details>
<summary>The answer</summary>

It's the V, and V stands for *victory*. Beethoven couldn't know that: Morse code didn't exist yet.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The notes:** the first printed edition of [all works of Beethoven, on IMSLP](https://imslp.org/wiki/Symphony_No.5,_Op.67_(Beethoven,_Ludwig_van)), a library of free scores, and the scores of [Mutopia](https://www.mutopiaproject.org/cgibin/make-table.cgi?searchingfor=beethoven+op.+67).
- **The first concert, fate and the radio:** Wikipedia, [Symphony No. 5](https://en.wikipedia.org/wiki/Symphony_No._5_(Beethoven)) and [Beethoven concert of 22 December 1808](https://en.wikipedia.org/wiki/Beethoven_concert_of_22_December_1808).

**Next:** [Can dice write a waltz?](../6_dice_waltz/dice_waltz.md)
