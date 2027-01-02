# Four voices, like Bach

**Johann Sebastian Bach could take a simple melody and write three more voices below it, so that every singer has something nice to sing. Can Java do that too?**

![Four colored lines, one for each voice. They move over twelve chords in small steps, and never cross](four_voices.svg)

- **Level:** 3, from about 17 years old
- **Music:** four-part harmony, voice leading
- **Java:** records, searching, and keeping the best answers so far (dynamic programming)
- **You get:** an empty file, and fewer hints

Bach lived in Germany from 1685 to 1750. For many years, his choirs sang in church almost every week. About 400 of his short pieces for four voices still exist. Often the melody was an old church song that everybody knew. The art was in the other voices.

Music students all over the world still learn from these pieces. And they learn rules from them.

## The rules

Our row is `Progression.of(Scale.major(C), "I vi IV ii V7 I IV V7 vi ii V7 I")`. There are four voices, and each one has a lowest and a highest key:

| Voice | From | To |
|---|---|---|
| Bass | 40 | 60 |
| Tenor | 48 | 67 |
| Alto | 55 | 74 |
| Soprano | 60 | 79 |

**In one chord:**

1. From bass to soprano, every voice is higher than the one before.
2. Tenor and alto are at most 12 keys apart, and so are alto and soprano.
3. The bass sings the root, the note that the chord is named after.
4. No note of the chord is missing.

**From one chord to the next:**

5. If two voices are a fifth or an octave apart, they don't move to another fifth or octave. (Count without whole octaves: 7 keys and 19 keys are both a fifth.) If they do, they sound like one voice, and you lose the other.
6. A voice that sings a B goes one key up to C, if the next chord has a C.

**And of course:** the voices move as little as possible. Add up how many keys all four voices move. Less is better.

**Guess first:** You have a row of 12 chords. Java may choose the notes for all four voices. How many different ways are there: **thousands**, **millions**, or **more than a million million**?

## Step 1: one chord

Work in `exercises/src/main/java/jquanta/music/exercises/level3/FourVoices.java`. Make a type for four notes, and find all ways to sing one chord. How many are there for C? And for G7?

<details>
<summary>The answer</summary>

There are **22** ways for C, and **13** for G7. G7 has four different notes, so every voice has to take another one. That leaves less choice.

The other ones are 23 for Am, 24 for F, and 14 for Dm.

</details>

How many rows of 12 chords can you make with these? For now, forget rules 5 and 6.

<details>
<summary>The answer</summary>

Multiply all 12 numbers: 1,397,115,549,333,504. That is **more than a million million**. It's even more than 1,000 times as many! If your computer checks a million rows per second, it needs 44 years.

</details>

## Step 2: from one chord to the next

Write a method that checks if one chord may follow another, with rules 5 and 6. Test it with cases that you make up yourself, a good one and a bad one for each rule.

<details>
<summary>Hint</summary>

For rule 5, look at every pair of voices: there are 6. Take the distance `% 12` before and after. It's wrong if both are 0, or both are 7, and the voices really move. If they stay on the same notes, nothing is wrong.

</details>

## Step 3: always the smallest step

Start with the lowest way to sing C: 48, 52, 55, 60. Then go to the next chord, and always choose the allowed one that is the closest. How many keys do the voices move in the whole row?

<details>
<summary>The answer</summary>

**108** keys. If your answer is a little different, there may have been two chords that were equally close. It matters which one you take.

Listen to it. Is it smooth everywhere?

</details>

## Step 4: look further

The smallest step now can bring you to a bad place later. So the best row is not always made of the smallest steps. But you can't try all rows either.

Here is the idea that saves you. Say you know the best way to *reach* each of the 14 ways to sing Dm. Then you can forget how you got there: for the rest of the row, only the place where you are matters. So for every way to sing a chord, you keep only the best row that ends there.

Write it. What is the best row from the same start? And what if you may choose the start as well?

<details>
<summary>Hint</summary>

Make a type with three things: the four notes, how many keys the voices have moved up to here, and the one before it. In the end, take the best of the last chord, and follow the links back.

</details>

<details>
<summary>The answer</summary>

- From the same start: **98** keys, 10 less than in step 3.
- From the best start, which is 48, 55, 60, 64: **90** keys.

It's ready before you can blink. You never look at more than 24 × 24 steps between two chords. That is a few thousand in total. And you did look at everything that matters: with rules 5 and 6, 4,305,921,680 rows are still allowed, and none of them is better.

This is called **dynamic programming**. The same idea compares DNA, and corrects your spelling.

</details>

## Step 5: listen

Give the notes to [`ChordAnimation`](https://github.com/jquanta/jquanta-music/blob/master/visuals/src/main/java/jquanta/music/visuals/ChordAnimation.java), and let strings play them:

```java
music.setInstrument(Instrument.STRINGS);
music.add(2, chord, notes);
```

Here `notes` is a `List<Note>`. Follow one color with your finger, and sing along. Then follow another one. Would you like to sing the alto?

<details>
<summary>The answer</summary>

The three upper voices move in small steps, or stay where they are. The bass jumps much more. It has to: it always sings the root.

And the alto? It often sings the same note a few times. That is smooth, but a bit boring. Bach found a better balance.

</details>

So can Java write like Bach?

<details>
<summary>The answer</summary>

Java can follow the rules, and it finds the smoothest row of more than 1,000 million million. No human can do that. But the rules only tell you what *not* to do. Bach also gave every voice a little story, and sometimes he broke a rule because it sounded better.

</details>

## How sure is this?

- **Exact:** the best row is really the best one, *for these rules*. You can check that with a short row: try everything, and compare.
- **From real sources:** the rules. But Bach had no list like this. Others wrote rules down by looking at music like his. Books don't agree on every detail.
- **Our choice:** the bass always sings the root. Bach often gives it another note of the chord. That makes the bass much smoother.
- **Our choice:** we count keys, because a computer can count. What do you think we should count?

**Left out:**

- Many other rules, and the notes between the chords. Bach's voices often walk from one chord to the next with an extra note.
- The words of the song. Bach chose his chords for them too.

So the program finds the smoothest row. Smooth is not the same as beautiful.

## Extra challenges

**Under a melody.** Bach often started with a melody. Give the soprano these notes: 67, 69, 69, 69, 71, 72, 72, 71, 72, 69, 71, 72. Let Java find the other three voices.

<details>
<summary>The answer</summary>

The voices move 92 keys. Try your own melody too. It often fails: with these six rules, many melodies have no answer. Which rule is the strictest?

</details>

**Check it.** Take only the first four chords, and start with the lowest way to sing C. Try all rows, and see if you get the same answer as with step 4.

<details>
<summary>The answer</summary>

Yes, both give **21** keys. If you may choose the start as well, there are 170,016 rows for these four chords. Only 16,366 of them follow the rules, and the best one moves 15 keys. For the computer, that's still easy. For 12 chords, it isn't.

</details>

**More freedom for the bass.** Leave out rule 3. How much smoother does it get? And does it still sound like the same chords?

<details>
<summary>The answer</summary>

Much smoother: **44** keys, and not 90. The bass moves only 6 keys in the whole row. In the best row with rule 3, it moves 52. The chords have the same notes, but they feel less firm. Your ears like to hear the root at the bottom, above all in the last chord.

</details>

**A nicer alto.** In the best row, the alto sings the same note as before 5 times. Count 3 extra keys each time that it repeats its note. Which row do you get now?

<details>
<summary>The answer</summary>

One in which the alto repeats its note only 2 times. The voices now move 96 keys, so 6 more. That's the price for a nicer alto. With 1 or 2 extra keys, you still get a row that moves 90 keys.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **Bach's pieces:** Wikipedia has [the whole list](https://en.wikipedia.org/wiki/List_of_chorale_harmonisations_by_Johann_Sebastian_Bach), and tells you which old songs he used.
- **The rules:** Wikipedia explains [voice leading](https://en.wikipedia.org/wiki/Voice_leading), and why [parallel fifths](https://en.wikipedia.org/wiki/Consecutive_fifths) are avoided.

**Next:** [Why do some chords clash?](../2_why_clash/why_clash.md)
