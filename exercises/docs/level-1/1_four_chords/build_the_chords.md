# Build the four chords yourself

**You know that the four chords of all those songs are one family. Can you make that family yourself, from nothing but numbers?**

![Four piano keyboards. On each one, three keys are down: the four chords of many pop songs](build_the_chords.svg)

- **Level:** 1, from about 13 years old, if you like to program
- **Music:** the major scale, and chords of three notes
- **Java:** lists, loops, your own type with `record`, counting 100,000 tries
- **You get:** an empty file

This is an extra path. First do [Four chords](four_chords.md): there, you listen to the chords, look at them and change them. Here, you build them from the first key on.

**Guess first:** Your computer chooses four chords by chance. How often do they all fit in one family: about **1 in 2** times, **1 in 5** times, or **1 in 25** times? Did you see the answer on the first page already? Then check here if we were right.

## Step 1: every key has a number

For a computer, a note is just a number. The next key on the piano has the next number, white or black.

![A part of a piano keyboard. Every key has a number, from 60 to 84. The white and black keys are numbered together](keys.svg)

Work in `exercises/src/main/java/jquanta/music/exercises/level1/BuildTheChords.java`. Put this in `main`, and run it:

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

The steps of the scale are not all the same: some are 2, and some are 1. That's why you get different chords. A major and a minor chord differ in only one note, by only one key. You have heard that on the first page: C and Am, bright and dark.

</details>

## Step 5: the four chords

Now play chord **1, 5, 6** and **4**, in this order. Give each one 4 beats. Then repeat them a few times. Do you recognize row B?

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

These are C, G, Am and F, or **I V vi IV**. Now you know where the numbers on the wheel come from. Capitals are for major, and small letters for minor.

</details>

Start your scale at 62 or 65, and run it again. It's higher, but it's still the same music. On the first page, you had to look for D, A, Bm and G. Here, you only change one number.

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

Only about 3,760 of the 100,000. That's less than 4 in 100, or about **1 in 27**. So **1 in 25** was the best guess.

You can also find it without chance. There are 24 × 24 × 24 × 24 = 331,776 ways to choose four chords. Let four loops go through all of them: 12,480 fit in one scale.

</details>

## Step 7: does the library agree?

On the first page, the wheel knew which chords are blue. Does it get the same ones as you? The library has a type for a scale and one for a chord. Add `import jquanta.music.*;` and try this:

```java
Scale key = Scale.major(PitchClass.C);
System.out.println(key.chords());
System.out.println(Progression.of(key, "I V vi IV"));
System.out.println(key.chord(6).notes(4));
```

Compare the last line with your own chord 6.

<details>
<summary>The answer</summary>

It prints:

```
[C, Dm, Em, F, G, Am, Bdim]
I V vi IV in C major
[A4, C5, E5]
```

Bdim is the B° on the wheel, a *diminished* chord. A4 is key 69, C5 is 72, and E5 is 76. That's your chord 6! The library makes its chords just like you did: take one, skip one.

But it knows more than you do. Try `Progression.of(key, "I II V")`. What does it say?

</details>

So what makes four chords one family?

<details>
<summary>The answer</summary>

One list of seven steps: 2, 2, 1, 2, 2, 2, 1. From that list come the scale, the seven chords, and which of them are major or minor. Four random chords hardly ever come from the same list.

</details>

## How sure is this?

- **Exact:** the four chords fit in one scale. Your program checks every note. The four loops are exact too: 12,480 of the 331,776 rows fit.
- **By chance:** your experiment. With 100,000 tries, you get another number every time, but always close to 3,760.
- **Our choice:** the rules for the random chords. We only use major and minor chords, all 24 have the same chance, and a chord may come twice. With other rules, you get another number than 1 in 27.

**Left out:**

- If it sounds good. The program only checks if the notes fit. That a row is beautiful is something that people decide.

## Extra challenges

**Random, but from one family.** Choose four random chords out of the numbers 1 to 6. Let your program play ten of these rows. Which one do you like most?

<details>
<summary>The answer</summary>

No answer is wrong here. But print the numbers of each row, so you can find your best one again.

</details>

**Another scale.** Start the steps at another place: 2, 1, 2, 2, 1, 2, 2. That's a *minor* scale. Which chords are major now?

<details>
<summary>The answer</summary>

Chords 3, 6 and 7. If you start at 69, you get only white keys again. It's the same family, but it starts at Am.

</details>

**Your own song.** Make a row of four chords that you like. Then add a melody: `sound.addAt(0, 1, 76)` plays a note at beat 0, together with what is there already.

<details>
<summary>The answer</summary>

A melody note that is also in the chord always fits. If it's not in the chord, it wants to move on. Both are useful.

</details>

**Another instrument.** Try `Instrument.GUITAR` or `Instrument.STRINGS`. What changes, and what stays the same?

<details>
<summary>The answer</summary>

The notes are the same, so the family is the same too. But a note on a guitar starts strong and then dies away. Strings can hold a note for all four beats. So long chords can sound full with strings, and quick notes are clear on a guitar.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

**Next:** [Bright or dark?](../2_bright_or_dark/bright_or_dark.md)
