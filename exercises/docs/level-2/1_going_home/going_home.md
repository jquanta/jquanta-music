# The chord that wants to go home

**Stop a song one chord too early, and everybody waits for the end. How can a chord make you wait?**

![Four notes of the chord G7, with arrows to the chord C. G stays, B and F are only one key away, and D is two keys away](going_home.svg)

- **Level:** 2, from about 15 years old
- **Music:** the chord V7, tension
- **Java:** the types of a library, streams, giving a method to another method
- **You get:** a file with four methods. One is ready, and you finish the other three

Sing "Happy birthday to..." and stop. It almost hurts. Everybody in the room knows that there must be one more note.

Composers do this on purpose. They build tension, and let it go. Often they use one special chord for that: **V7**, the "five seven".

**Guess first:** The chord V has three notes. V7 is the same chord with **one** note more. What does that one note do: **almost nothing**, does it make you wait **a bit more**, or **much more**?

## Step 1: one chord too few

Work in `exercises/src/main/java/jquanta/music/exercises/level2/GoingHome.java`. Put this in `main`, and run it:

```java
SimpleSound sound = new SimpleSound(Instrument.PIANO, 80);
sound.add(2, 48, 64, 67, 72);
sound.add(2, 41, 65, 69, 72);
sound.add(4, 43, 62, 65, 71);
sound.play();
```

These are the chords C, F and G7. Sing the note that should come now. Then add the last chord: `sound.add(4, 48, 60, 64, 72);`. Was it your note?

<details>
<summary>The answer</summary>

Most people sing a C. This music is in the key of C, so the chord C is its **home**. The first chord told your ears where home is. The last one brings you back.

Musicians count the chords of a scale. Home is I, G is V, and G7 is V7: the chord G with one note more.

</details>

## Step 2: how far is it to home?

The library knows the notes of every chord. `G7.notes()` gives you G, B, D and F. And `HOME.notes()` gives you C, E and G.

The method `distance` is ready. It tells you how many keys you go from one note to another, up or down. Now finish `distanceToHome`: how far is a note from the *closest* note of the chord C? Then print it for the four notes of G7.

<details>
<summary>Hint</summary>

Go through `HOME.notes()`, calculate every distance, and keep the smallest one. A stream can do that: `mapToInt(...)`, and then `min().orElseThrow()`.

</details>

<details>
<summary>The answer</summary>

```java
static int distanceToHome(PitchClass note) {
    return HOME.notes().stream()
            .mapToInt(home -> distance(note, home))
            .min().orElseThrow();
}
```

| Note of G7 | Closest note of C | Keys |
|---|---|---|
| G | G | 0, it is home already |
| B | C | 1 |
| D | C or E | 2 |
| F | E | 1 |

B and F are *almost* home. They are one key away, and you can't be closer without being there. The B has its own name in music: the **leading note**, because it leads you home.

</details>

## Step 3: a hidden pair

Play only the B and the F together: `sound.add(4, 65, 71);`. They are 6 keys apart, exactly half an octave. This pair is called a **tritone**.

Finish `hasTritone`: does a chord have two notes that are 6 keys apart? Then try it on the seven chords of the scale, `KEY.chords()`, and on G7. Which ones have it?

<details>
<summary>The answer</summary>

```java
static boolean hasTritone(Chord chord) {
    for (PitchClass one : chord.notes()) {
        for (PitchClass other : chord.notes()) {
            if (distance(one, other) == 6) {
                return true;
            }
        }
    }
    return false;
}
```

Only **Bdim** and **G7**. In the whole scale of C, there is only one such pair: F and B.

Now look at where these two want to go. B goes up to C, and F goes down to E. They move in opposite directions, and both arrive in the chord C. It's like a door that closes from two sides.

</details>

## Step 4: put a number on it

Let's make a model. How strongly does a chord pull you home? Our idea is very simple:

- 1 point for every note that is exactly one key away from home
- 1 point more if the chord has a tritone

Finish the method `pull`. But first, give every chord a number yourself, only by listening: C, Dm, Em, F, G, Am, Bdim and G7.

<details>
<summary>The answer</summary>

```java
static int pull(Chord chord) {
    int almostHome = (int) chord.notes().stream()
            .filter(note -> distanceToHome(note) == 1).count();
    return almostHome + (hasTritone(chord) ? 1 : 0);
}
```

| Chord | Pull |
|---|---|
| C, Am | 0 |
| Dm, Em, F, G | 1 |
| Bdim, G7 | 3 |

Look at G and G7. One extra note, the F, and the pull goes from 1 to 3! So in our model, that one note makes you wait **much more**.

</details>

## Step 5: see the tension

[`ChordAnimation`](https://github.com/jquanta/jquanta-music/blob/master/visuals/src/main/java/jquanta/music/visuals/ChordAnimation.java) can draw your model below the notes, while the music plays. You give it your method:

```java
ChordAnimation music = new ChordAnimation("Going home", KEY, 80);
music.add(4, Progression.of(KEY, "I vi IV V7 I"));
music.setTension(GoingHome::pull);
music.show();
```

`GoingHome::pull` means: this is the method, call it when you need it. Sketch the line on paper before you run this. Does the music feel like your line?

<details>
<summary>The answer</summary>

![On the left the circle of fifths, on the right the notes. Below the notes is a line. It is flat at first, goes up at F, is highest at G7, and drops to zero at C](going_home_tension.png)

The line goes up in two steps, and then falls down at once. Many pieces of music end like this. In the picture, look at the notes B and F just before the last chord: both move to a neighbor.

In the picture, we chose the notes ourselves, so that the F really goes down to E. You can do that too: `music.add(4, G7, notes)`, with a list such as `List.of(G.inOctave(2), D.inOctave(4), F.inOctave(4), B.inOctave(4))`.

</details>

## Step 6: a surprise

Everybody expects C after G7. What if something else comes? Try all chords of the scale after `I IV V7`. Which one is a surprise, but still sounds good?

<details>
<summary>The answer</summary>

Many composers choose **vi**, here Am. Its notes are A, C and E. So the B still goes to C, and the F still goes to E. Both are happy. But below them, the lowest voice goes to A and not to C. You arrive at the right house, and a stranger opens the door.

In your model, Am has a pull of 0, just like C. Your model can't see the difference between the two. Your ears can!

Musicians call this a deceptive cadence. It's a great way to make a song longer.

</details>

So how can a chord make you wait?

<details>
<summary>The answer</summary>

- **It is almost home.** Two of its four notes are only one key away.
- **It has a tense pair in it.** These two notes are 6 keys apart, and they want to go in opposite directions.
- **You know what comes.** You have heard V7 and then I thousands of times. So your brain has already filled in the next chord.

</details>

## How sure is this?

- **Exact:** how many keys the notes are apart, and which chords have a tritone.
- **Our choice:** the *pull*. It's our own model, and a very small one. Why one point for a tritone, and not two? We just chose that. Our model also says that Bdim pulls as much as G7. Do you hear that too?
- **From real sources:** researchers have a better model. Fred Lerdahl and Carol Krumhansl made one with four parts, and compared it with what people heard. It worked well for very different music.

**Left out:**

- The lowest note, the chord before, and how long you wait. They change the tension too.
- What you are used to. In the blues, a chord like G7 can be home itself, and nobody waits for anything. So the notes are not the whole story.

So don't trust the numbers too much. You can trust the order for easy cases: G7 pulls harder than G, and C doesn't pull at all.

## Extra challenges

**Another one with the same pair.** There are 12 chords like G7, one for each key. Which other one has both the F and the B? What does your model say about it? Play it before C.

<details>
<summary>The answer</summary>

D♭7. All four notes are one key from home, so its pull is 5. In jazz, musicians often play it in the place of G7.

</details>

**Another home.** Make Am your home. Which chord does the work of G7 now?

<details>
<summary>The answer</summary>

E7. It has the G♯, one key below the A, and it also has a pull of 3. There is no G♯ in the scale of A minor. Composers add it just for this.

</details>

**Your own model.** Change the rules until the numbers are close to what you wrote down in step 4. Then try it on another row of chords. Does it still work?

<details>
<summary>The answer</summary>

If you keep changing the rules for one row, they will fit that row perfectly. The real test is a row that you haven't used yet.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The better model:** Fred Lerdahl and Carol Krumhansl, [Modeling tonal tension](https://doi.org/10.1525/mp.2007.24.4.329), 2007.
- **The chord:** Wikipedia tells you more about the [dominant seventh chord](https://en.wikipedia.org/wiki/Dominant_seventh_chord), and about the [tritone substitution](https://en.wikipedia.org/wiki/Tritone_substitution) with D♭7.

**Next:** [A walk over Euler's map](../2_eulers_map/eulers_map.md)
