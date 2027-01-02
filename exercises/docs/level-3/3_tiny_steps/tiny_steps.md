# Sad in tiny steps

**The melody of this piece by Chopin hardly moves. So why does it sound so sad?**

![Four lines from left to right, over ten bars. The melody at the top stays almost flat. The three lines of the left hand below it go down like a staircase, one small step at a time](tiny_steps.svg)

- **Level:** 3, from about 17 years old
- **Music:** chords that slide, half steps, an experiment about feelings
- **Java:** lists of lists, a method as a parameter, recursion with a memory (dynamic programming), chance
- **You get:** the whole piece, an almost empty file, and fewer hints

Frédéric Chopin wrote 24 short pieces for piano, called **preludes**. They came out in 1839. Number 4 fits on one page. It's one of his easiest pieces to play, and one of the most famous. Chopin asked for it to be played at his own funeral.

Listen to it first. These links go to YouTube:

- [Eric Lu plays it](https://www.youtube.com/watch?v=90wBhBZjAUQ) at the Chopin Competition of 2015
- [Rousseau plays it](https://www.youtube.com/watch?v=CU9RgI9j7Do), and you see which keys go down

**Guess first:** Researchers let people listen to 200 short examples, and changed six things in them. Which two mattered most for a sad sound: **low and soft**, **slow and low**, or **slow and in minor**?

## Step 1: the melody

Work in `exercises/src/main/java/jquanta/music/exercises/level3/TinySteps.java`. The piece is already there, as [`PRELUDE`](https://github.com/jquanta/jquanta-music/blob/master/lib/src/main/resources/jquanta/music/pieces/classical/chopin/prelude_e_minor.abc). It has two voices, the right hand with the melody and the left hand with the chords. One bar has 2 beats, and `PRELUDE.bar(voice, 1)` gives you what one voice plays in bar 1.

How many beats does each piano key sound in the melody, in bars 1 to 4?

<details>
<summary>The answer</summary>

| Key | Note | Beats |
|---|---|---|
| 71 | B | 6 |
| 72 | C | 1.5 |
| 70 | B♭ | 0.5 |

Three keys, and they are all next to each other. In the first *eight* bars, it's only five keys: 68 to 72.

A melody that stays in one place for so long would be boring on its own. Something else must be going on.

</details>

## Step 2: the left hand

The left hand plays the same chord again and again, and then changes it a little. This is how the first five bars look for a pianist:

![Sheet music of a short bar and the first five bars. The melody at the top has two notes in every bar. Below it, the left hand repeats chords of three notes, and most of the time only one note of the chord changes](tiny_steps_score.png)

For the whole piece, use `PieceSheet.of(PRELUDE).show()`. [`PieceSheet`](https://github.com/jquanta/jquanta-music/blob/master/visuals/src/main/java/jquanta/music/visuals/PieceSheet.java) is in `jquanta.music.visuals`.

Make a list of all chords in bars 1 to 12. Leave out a chord if it's the same as the one before.

Every chord has three voices: low, middle and high. How many keys does each voice move, from one chord to the next? Up or down?

Then make a chart with four lines: the melody and the three voices of the left hand.

<details>
<summary>Hint</summary>

[`TimedNotes`](https://github.com/jquanta/jquanta-music/blob/master/lib/src/main/java/jquanta/music/pieces/TimedNotes.java) has a `start()` and an `end()`, in beats. The piece begins with a short bar, so bar 1 starts at `PRELUDE.upbeat()`. For a flat line, add two points for every note: one at its start and one at its end.

</details>

<details>
<summary>The answer</summary>

![A chart with four lines over 12 bars. The melody stays near key 70 for eight bars. The three voices of the left hand go down in small steps, and then go back and forth between two chords](tiny_steps_chart.png)

There are 23 chords, so 22 changes. Look at them one by one:

- In 16 of the 22 changes, **only one voice moves**. The other two stay where they are.
- A voice moves **1 key** most of the time: 25 times out of 28. The other three times, it's 2 keys.
- The first 18 changes **only go down**. Nobody goes up, not even once, until bar 10.

It's like a slow slide. One finger goes a tiny bit down, then another one, and then the next one. You never know which voice will be next. In the end, the chord is 7 or 8 keys lower, and you hardly noticed it.

Such a step to the very next key is called a **half step**.

</details>

## Step 3: an experiment

Is it the slide that makes it sad? You can't calculate a feeling. But you can do an experiment: change *one* thing, and keep the rest the same.

Make four versions of bars 1 to 12, all with Chopin's melody:

1. As Chopin wrote it, with 25 beats per minute.
2. The left hand never moves. It plays the first chord all the time.
3. The left hand slides *up*. Every step down becomes a step up.
4. As Chopin wrote it, but four times as fast.

Try to write *one* method that can play all four of them. Then let a few people listen. Don't tell them what you changed, and give everybody another order. Which one is the saddest? And which one isn't sad at all?

<details>
<summary>Hint</summary>

Only two things are different: the speed, and what happens to a chord before it sounds. Give your method a function that gets a chord and returns another one:

```java
interface Change {
    List<Integer> of(List<Integer> chord);
}
```

For the first version it's `chord -> chord`.

To slide up, take the first key of a voice. If a voice is 3 keys below its first key, it has to be 3 keys above it.

</details>

<details>
<summary>The answer</summary>

```java
static SimpleSound version(Change change, double beatsPerMinute) {
    SimpleSound sound =
            new SimpleSound(Instrument.PIANO, beatsPerMinute);
    addMelody(sound);
    for (int bar = 1; bar <= 12; bar++) {
        for (TimedNotes moment : PRELUDE.bar(LEFT_HAND, bar)) {
            if (!moment.isRest()) {
                List<Integer> chord = change.of(keys(moment));
                sound.addAt(moment.start(), moment.beats(),
                        array(chord));
            }
        }
    }
    return sound;
}
```

And the four versions:

```java
version(chord -> chord, 25).play();
version(chord -> FIRST, 25).play();
version(TinySteps::up, 25).play();
version(chord -> chord, 100).play();
```

Which one is the saddest? That's *your* result, and we don't know it. With only a few people, you can't be sure of much either.

But researchers did bigger experiments of this kind. In 2013, 46 people listened to 200 examples in which six things were changed. For a sad sound, two things mattered most: **slow and in minor**. Chopin's prelude has both.

And the slide? Composers have used a line that goes down in half steps for hundreds of years, when somebody was in deep sorrow. It's called a **lament**. A famous one is [Dido's Lament](https://en.wikipedia.org/wiki/Dido%27s_Lament) by Henry Purcell.

</details>

## Step 4: how many slides are there?

Chopin starts at the keys 55, 59 and 64. At the end of the slide, in bar 10, he is at 47, 51 and 57. So the three voices go down 8, 8 and 7 keys. Together that's 23 steps.

Now make it a puzzle. In every step, *one* voice goes *one* key down. How many different routes are there from the first chord to the last one? What do you think?

Test your method with a small puzzle: from 48, 52, 58 to 47, 51, 57. There are 6 routes.

<details>
<summary>Hint</summary>

Use recursion. The number of routes from a chord is the sum of the numbers of routes from the next chords. From the last chord there is 1 route: you are there.

This is correct, but slow. Do you see why? You come at the same chord in many ways, and each time you count everything again. Keep every answer in a `Map`, and look there first.

</details>

<details>
<summary>The answer</summary>

```java
static long routes(List<Integer> chord,
        Map<List<Integer>, Long> known) {
    if (chord.equals(LAST)) {
        return 1;
    }
    if (known.containsKey(chord)) {
        return known.get(chord);
    }
    long routes = 0;
    for (int voice = 0; voice < 3; voice++) {
        if (chord.get(voice) > LAST.get(voice)) {
            routes += routes(lower(chord, voice), known);
        }
    }
    known.put(chord, routes);
    return routes;
}
```

There are **3,155,170,590** routes. That's more than 3 billion! But there are only 9 × 9 × 8 = 648 chords that you can meet on the way. So with a memory, your program has to think only 648 times.

Chopin found one way through this, on paper and at the piano. He sometimes took two or three steps at once, so he needed only 18 changes.

</details>

## Step 5: your own slide

Let Java choose a route, and play it below Chopin's melody. You have 24 chords, and bars 1 to 12 have 24 beats. So every chord gets exactly 1 beat: four short notes of 0.25 beat.

One more rule. Two keys that are next to each other sound harsh together. So keep the voices at least 2 keys apart, like Chopin did. How many routes are left? Change your method of step 4.

Listen to a few of them. Is one of them as good as Chopin's?

<details>
<summary>Hint</summary>

For the count, one extra `if` at the beginning is enough: from a chord that isn't allowed, there are 0 routes.

For the slide, start with the first chord. Take a random voice. Can it still go down, and is the new chord allowed? Then add it to your list. If not, try another voice.

</details>

<details>
<summary>The answer</summary>

With the rule, there are **1,889,551,292** routes left. A simple way to find one:

```java
List<List<Integer>> route = new ArrayList<>(List.of(FIRST));
while (!route.getLast().equals(LAST)) {
    List<Integer> chord = route.getLast();
    int voice = random.nextInt(3);
    List<Integer> next = lower(chord, voice);
    if (chord.get(voice) > LAST.get(voice)
            && next.get(1) - next.get(0) >= 2
            && next.get(2) - next.get(1) >= 2) {
        route.add(next);
    }
}
```

They all slide down in tiny steps, so they all have a bit of Chopin's mood. But Java doesn't listen to the melody. It doesn't know when a chord should wait, or when it should hurry. Chopin did.

</details>

So why does it sound so sad?

<details>
<summary>The answer</summary>

Probably not for one reason, but for a few together:

- **It's slow, and in minor.** In experiments, these matter most.
- **It only goes down.** Again and again, one voice sinks by one key, and nothing comes back up. Composers have used that for sorrow for a very long time.
- **The melody can't get away.** It stays on the same few keys, while everything below it sinks.

The first reason was tested with many listeners. The other two are ideas. Your experiment of step 3 is a small test of the second one.

</details>

## How sure is this?

- **Exact:** how the voices move, and the number of routes.
- **By chance:** the slides of step 5. Every run gives another one.
- **From real sources:** the notes. We compared two scores with the first German print of 1839. In two places, one of the scores was different, and we followed the print.
- **From real sources:** that minor sounds sad is partly learned. In 2022, researchers asked people in Papua New Guinea which music made them happier, major or minor. In the group that knew the least Western music, they found no clear difference.
- **Our choice:** the speed. Chopin only wrote *Largo*, which means very slow. With our 25 beats per minute, the whole piece takes a bit more than two minutes, just like when Eric Lu plays it.

**Left out:**

- Three small decorations, in bars 11, 16 and 19.
- The pianist. A pianist doesn't play like a machine: they wait, and they hurry.
- The difference between *sounding* sad and *being* sad. Many people like sad music. You can hear that something sounds sad, and enjoy it.

So how the chords slide is sure. That the slide makes it sad is only an idea, with a small test of your own.

## Extra challenges

**Fair luck.** The simple way of step 5 is not fair: some routes come much more often than others. Take the puzzle of step 4, without the rule. What is the chance that first the low voice goes all the way down, then the middle one, and then the high one? How large should it be? Can you make a method in which every route has the same chance?

<details>
<summary>The answer</summary>

If you always take one of the voices that can still move, the chance is 1/3 for each of the first 8 steps, and 1/2 for each of the next 8. Then only one voice is left. That's 1 in 1,679,616, and it should be 1 in 3,155,170,590. So this route comes almost 1,900 times too often!

The fair way: before each step, count the routes behind every choice. If 60% of the routes begin with the low voice, take it with a chance of 60%.

</details>

**Your own lament.** Take a bass that goes down in half steps: 55, 54, 53, 52, 51, 50. Find a chord above each key, in which three other voices move as little as possible.

<details>
<summary>The answer</summary>

There are many good answers. This is a very lazy one: in the whole row, the three voices move only 4 keys together.

| Bass | The other three | Chord |
|---|---|---|
| 55 | 57, 61, 64 | A7 |
| 54 | 57, 61, 64 | F♯m7 |
| 53 | 57, 60, 65 | F |
| 52 | 57, 60, 64 | Am |
| 51 | 57, 60, 65 | F7 |
| 50 | 57, 60, 65 | Dm7 |

Play it slowly. It works just like Chopin's left hand: one voice sinks, and the others almost stand still.

</details>

**The second half.** From bar 13, the melody starts again. Compare bars 13 to 16 with bars 1 to 4. What did Chopin change?

<details>
<summary>The answer</summary>

The melody is the same for three bars, but the left hand slides faster. In bar 14 it is already where it was in bar 3, and in bar 15 where it was in bar 4.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The piece:** Wikipedia, [Prelude, Op. 28, No. 4](https://en.wikipedia.org/wiki/Prelude,_Op._28,_No._4_(Chopin)) and [Preludes](https://en.wikipedia.org/wiki/Preludes_(Chopin)).
- **The notes:** the first German print, on [IMSLP](https://imslp.org/wiki/Preludes,_Op.28_(Chopin,_Fr%C3%A9d%C3%A9ric)), a library of free scores, and the scores of [Mutopia](https://www.mutopiaproject.org) and the Humdrum project.
- **What sounds sad:** Tuomas Eerola and others, [Emotional expression in music](https://doi.org/10.3389/fpsyg.2013.00487), 2013.
- **The line that goes down:** Wikipedia, [Lament bass](https://en.wikipedia.org/wiki/Lament_bass).
- **Papua New Guinea:** Eline Smit and others, [Emotional responses in Papua New Guinea](https://doi.org/10.1371/journal.pone.0269597), 2022.

**Next:** [The song machine](../4_song_machine/song_machine.md)
