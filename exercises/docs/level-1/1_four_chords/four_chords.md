# Four chords

**Many pop songs use the same four chords, again and again. Why do these four sound so good together?**

![Four piano keyboards. On each one, three keys are down: the four chords of many pop songs](four_chords.svg)

- **Level:** 1, from about 13 years old
- **Music:** scales and chords
- **Java:** lists, loops, and your own type with `record`
- **You get:** an empty file

*Let It Be* by the Beatles starts with these four chords. *With or Without You* by U2 repeats them for almost the whole song. There are many more, in all kinds of styles.

A chord is a few notes that sound together. On a piano, you can choose from thousands of chords. So why these four?

You don't have to play an instrument, or read music. Your program plays everything. Turn your sound on!

Guess first, and write it down. Your computer chooses four chords at random. How often do they fit together as well as these four: about 1 in 2 times, 1 in 5, or 1 in 25?

## Step 1: every key has a number

For a computer, a note is just a number. The next key on the piano has the next number, white or black.

![A part of a piano keyboard. Every key has a number, from 60 to 84. The white and black keys are numbered together](keys.svg)

Work in `exercises/src/main/java/jquanta/music/exercises/level1/FourChords.java`. Put this in `main`, and run it:

```java
SimpleSound sound = new SimpleSound(Instrument.PIANO, 120);
sound.add(1, 60);
sound.add(1, 64);
sound.add(2, 67);
sound.play();
```

It needs two lines at the top of your file, below `package`:

```java
import jquanta.common.sound.Instrument;
import jquanta.common.sound.SimpleSound;
```

The 120 is the speed: 120 beats per minute. In `add`, the first number says how many beats a note lasts, and the second one which key it is.

Now play all keys from 60 to 72, with a loop. Does it sound like a song?

<details>
<summary>The answer</summary>

```java
for (int note = 60; note <= 72; note++) {
    sound.add(1, note);
}
```

It sounds more like climbing the stairs. You use all 12 different keys, and none of them is special. Most songs don't do that. They choose a few.

</details>

Listen to 60 and 72 again. They sound almost like the same note, only higher. That's why both have the same name: C. After 12 keys, the names start again.

## Step 2: choose seven

Most pop songs use mainly 7 of the 12 keys. Such a group is called a **scale**. The best known one is the *major scale*. You find it by walking over the keys, with these steps:

**2, 2, 1, 2, 2, 2, 1**

Start at 60. The first step is 2, so the next note is 62. After all seven steps, where are you?

Write a method `scale`, that gets the first note and gives you a list. Go around twice, so you get 14 notes. You need the higher ones in the next step. Then play the first 8.

<details>
<summary>Hint</summary>

Put the steps in an array: `int[] steps = {2, 2, 1, 2, 2, 2, 1};`. Add the note to your list first, and then take the step.

</details>

<details>
<summary>The answer</summary>

```java
static List<Integer> scale(int start) {
    int[] steps = {2, 2, 1, 2, 2, 2, 1};
    List<Integer> scale = new ArrayList<>();
    int note = start;
    for (int octave = 0; octave < 2; octave++) {
        for (int step : steps) {
            scale.add(note);
            note = note + step;
        }
    }
    return scale;
}
```

You get 60, 62, 64, 65, 67, 69, 71, and then 72. So you are at the next C. Look at the picture again: these are exactly the white keys!

</details>

Start at 62 instead. Now you need some black keys as well, but you hear the same kind of scale. So it's not about the keys. It's about the *steps*.

## Step 3: take one, skip one

With a scale, you can make chords. The recipe is easy: take a note of the scale, skip one, take one, skip one, take one.

Make a type for a chord with three notes. In music, that's called a *triad*:

```java
record Triad(int low, int middle, int high) { }
```

Write a method `chord`, that gets your scale and a number from 1 to 7. Chord 1 starts at the first note of the scale, chord 2 at the second one, and so on. Then play all seven. To let three notes sound together, give all of them to `add`:

```java
sound.add(2, chord.low(), chord.middle(), chord.high());
```

<details>
<summary>Hint</summary>

A list starts counting at 0. So chord 1 has the notes at places 0, 2 and 4.

</details>

<details>
<summary>The answer</summary>

```java
static Triad chord(List<Integer> scale, int number) {
    int first = number - 1;
    return new Triad(scale.get(first), scale.get(first + 2),
            scale.get(first + 4));
}
```

Chord 1 has the notes 60, 64 and 67.

</details>

## Step 4: not all the same

You made all seven chords with the same recipe. But they don't sound the same. Listen to chord 1, and then to chord 6. What is the difference?

Let your program find it. For each chord, print how many keys you go up from low to middle, and from middle to high.

<details>
<summary>The answer</summary>

| Chord | Low to middle | Middle to high | It's called |
|---|---|---|---|
| 1 | 4 | 3 | major |
| 2 | 3 | 4 | minor |
| 3 | 3 | 4 | minor |
| 4 | 4 | 3 | major |
| 5 | 4 | 3 | major |
| 6 | 3 | 4 | minor |
| 7 | 3 | 3 | diminished |

The steps of the scale are not all the same: some are 2, and some are 1. That's why you get different chords. A major and a minor chord differ in only one note, by only one key. But many people say that major sounds brighter, and minor darker.

</details>

## Step 5: the four chords

Now play chord **1, 5, 6** and **4**, in this order. Give each one 4 beats. Then repeat them a few times. Do you know a song that fits? Sing along!

<details>
<summary>The answer</summary>

```java
for (int time = 0; time < 4; time++) {
    for (int number : new int[] {1, 5, 6, 4}) {
        Triad chord = chord(scale, number);
        sound.add(4, chord.low(), chord.middle(), chord.high());
    }
}
```

Musicians write these numbers in the Roman way: **I V vi IV**. Capitals are for major, and small letters for minor.

</details>

Start your scale at 62 or 65, and run it again. It's higher, but it's still the same music. That's why musicians like the numbers: a singer with a low voice can sing the same song.

## Step 6: just any four chords

Are these four really special? Compare them with four random ones.

Choose one of the 12 keys, from 60 to 71, and then major or minor. So there are 24 chords. Take four of them, and play them. Do it a few times. What do you hear?

<details>
<summary>Hint</summary>

The high note is always 7 keys above the low one. Only the middle one is different:

```java
static Triad randomChord(Random random) {
    int low = 60 + random.nextInt(12);
    int middle = random.nextBoolean() ? low + 4 : low + 3;
    return new Triad(low, middle, low + 7);
}
```

</details>

Most of the time, it sounds like four pieces of four different songs. Your four chords come from *one* scale. How often does that happen by accident?

Write a method that checks if four chords fit in one major scale. Try all 12 scales. Then let your program choose four chords 100,000 times, and count.

<details>
<summary>Hint: is a note in the scale?</summary>

A scale repeats after 12 keys, so you only need what is left after dividing by 12. Here `start` is 0 for the scale of C, 1 for the next key, and so on, up to 11.

```java
static boolean isInScale(int note, int start) {
    int distance = (note - start) % 12;
    return List.of(0, 2, 4, 5, 7, 9, 11).contains(distance);
}
```

These seven numbers are your steps again, added up: 0, 0 + 2, 2 + 2, 4 + 1, and so on.

</details>

<details>
<summary>The answer</summary>

Only about 3,760 of the 100,000. That's less than 4 in 100, or about **1 in 27**.

You can also find it without luck. There are 24 × 24 × 24 × 24 = 331,776 ways to choose four chords. Let four loops go through all of them: 12,480 fit in one scale.

</details>

## Step 7: see it

The library has all of this too, and it can draw it. Try this:

```java
Scale key = Scale.major(PitchClass.C);
ChordAnimation music =
        new ChordAnimation("Four chords", key, 100);
music.add(4, Progression.of(key, "I V vi IV"));
music.add(4, Progression.of(key, "I V vi IV"));
music.show();
```

It needs `import jquanta.music.*;` and `import jquanta.music.visuals.ChordAnimation;`.

![On the left a wheel with all chords. A line connects C, G, Am and F, which are next to each other. On the right the notes of each chord, with a line for every voice](four_chords_wheel.png)

The wheel is called the **circle of fifths**. If you go to the right, each chord starts 7 keys higher. The number 7 again! The blue ones are the chords of your scale. On the right, you see the notes. Every color is one voice, as if four people sing together.

Now add random chords instead, such as `music.add(4, Chord.major(PitchClass.F_SHARP));` and `music.add(4, Chord.minor(PitchClass.C));`. What is different on the wheel?

<details>
<summary>The answer</summary>

Your four chords are neighbors. Random chords jump over the whole wheel.

Neighbors have a lot in common. Chord 6 (Am) and chord 4 (F) share two of their three notes. So two voices can stay where they are, and only one has to move. Look for the flat lines on the right!

</details>

So why do these four sound good together?

<details>
<summary>The answer</summary>

- **They belong together.** All their notes come from one scale. Together they use all seven notes, and no others.
- **They are close.** The chords are neighbors on the wheel, so most voices take only small steps.
- **They are not all the same.** Three are major, and one is minor.
- **You know them.** You have heard them so often that your ears expect them.

</details>

## How sure is this?

Your program *proves* that the four chords fit in one scale. It doesn't prove that they are beautiful. That's something that people decide.

- **Which chords are used most?** Two researchers looked at 100 famous rock songs, from the 1950s to the 1990s. About 79 of every 100 chords started at note 1, 4, 5 or 6 of the scale. So these chords really are popular. But they are not always in this order, and it's only one kind of music.
- **Is it in our ears, or do we learn it?** Researchers played chords to the Tsimane', a people in the Amazon rainforest who hardly heard any Western music. They liked chords that sound harsh to us just as much as the smooth ones. So a part of our taste is learned.
- **Do other scales work too?** Yes. There is wonderful music with other scales, with more notes, or without any chords.

## Extra challenges

- **Start somewhere else.** Play 6, 4, 1, 5. These are the same four chords, in the same circle. Does it feel different?
- **Random, but from one scale.** Choose four random chords out of the numbers 1 to 6. Does it sound good? What does that tell you about the four chords?
- **Your own song.** Make a row of four chords that you like. Then add a melody: `sound.addAt(0, 1, 76)` plays a note at beat 0, together with what is there already.
- **Another instrument.** Try `Instrument.GUITAR` or `Instrument.STRINGS`. Which one fits your song?

<details>
<summary>The answers</summary>

- **Start somewhere else:** many people find it a bit darker, because it starts with the minor chord. Many songs do this as well.
- **Random, but from one scale:** most rows sound fine! So the scale does most of the work. The order 1, 5, 6, 4 is a good one, but not the only good one.
- **Your own song:** a melody note that is also in the chord always fits. If it's not, it wants to move on. Both are useful.

</details>

## Where this comes from

- **The songs:** Wikipedia has [a long list of songs](https://en.wikipedia.org/wiki/I%E2%80%93V%E2%80%93vi%E2%80%93IV_progression) with these four chords.
- **The 100 rock songs:** Trevor de Clercq and David Temperley, [A corpus analysis of rock harmony](https://doi.org/10.1017/S026114301000067X), 2011.
- **The Tsimane':** Josh McDermott and others, [Indifference to dissonance in native Amazonians](https://pubmed.ncbi.nlm.nih.gov/27409816/), 2016.

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

**Next:** [Bright or dark?](../2_bright_or_dark/bright_or_dark.md)
