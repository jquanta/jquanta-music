# Two hands that disagree

**Tap 3 times with one hand, and 2 times with the other one, in the same time. Each hand is easy. Why is it so hard together?**

![Two rows of the same length. The right hand has three equal blocks, and the left hand has two. They only start together at the left](two_hands.svg)

- **Level:** 1, from about 13 years old
- **Music:** rhythm, two speeds at the same time
- **Java:** loops, text, `%`, whole numbers and numbers with a point, a chart
- **You get:** a file with two keys, and three methods to finish

Try it right now, on the table. Your left hand taps 2 times, and in the same time, your right hand taps 3 times. Both start together, and all taps of one hand are equally far apart.

Did it work? If not, you are not the only one. Often, one hand follows the other one, or they both stop. Musicians call this **3 against 2**. Pianists practice it a lot. And in much of the music of West Africa, it's one of the most important rhythms.

Your computer has no trouble with it at all. So let it teach you.

**Guess first:** What is harder to tap: **4 against 8**, or **4 against 5**?

## Step 1: one hand

Work in `exercises/src/main/java/jquanta/music/exercises/level1/TwoHands.java`. There are two keys: a high one for the `RIGHT` hand, and a low one for the `LEFT` hand.

Let one **round** last 1 beat. In that beat, a hand plays 2 notes, or 3, or any other number. Then the next round starts.

Finish `addHand`. It gets the sound, the key, how many notes there are in a round, and how many rounds you want. Test it with only the right hand:

```java
SimpleSound sound = new SimpleSound(Instrument.PIANO, 30);
addHand(sound, RIGHT, 3, 4);
sound.play();
```

With 30 beats per minute, every round lasts 2 seconds. Tap along with the right hand. Then try 2 notes with the left hand.

<details>
<summary>Hint</summary>

`sound.addAt(1.5, 0.5, 76)` plays the key 76. It starts at beat 1.5, and lasts half a beat.

With 3 notes in a round, each note lasts 1/3 of a beat. The notes start at 0, 1/3, 2/3, 1, and so on.

Do all notes of a round come at the same time? Then you have used `1 / 3`. For Java, that's 0! With whole numbers, it throws away everything behind the point. Write `1.0 / 3`.

</details>

<details>
<summary>The answer</summary>

```java
static void addHand(SimpleSound sound, int key,
        int notes, int rounds) {
    double beats = 1.0 / notes;
    for (int i = 0; i < rounds * notes; i++) {
        sound.addAt(i * beats, beats, key);
    }
}
```

</details>

## Step 2: both hands

Now add both hands to the same sound, with 3 notes for the right hand and 2 for the left. How does it sound? Can you still hear two hands?

<details>
<summary>The answer</summary>

```java
SimpleSound sound = new SimpleSound(Instrument.PIANO, 30);
addHand(sound, RIGHT, 3, 4);
addHand(sound, LEFT, 2, 4);
sound.play();
```

You can listen to the high key only, or to the low key only. But if you listen to everything, you hear something new.

</details>

## Step 3: draw it

Let your program draw one round. Cut it into a few equal steps, and print an `x` if there is a note, and a `.` if there is nothing. With 4 steps, 2 notes look like this:

```text
x.x.
```

Finish `row`. It gets the number of notes and the number of steps, and gives you the text. Then draw 3 notes and 2 notes below each other. How many steps do you need, so that *both* rows fit?

<details>
<summary>Hint</summary>

With 2 notes in 4 steps, there is a note every 4 / 2 = 2 steps. So there is an `x` at the steps 0 and 2. Use `step % 2 == 0`: what is left after dividing by 2 must be 0.

It only fits if you can divide the number of steps by the number of notes.

</details>

<details>
<summary>The answer</summary>

```java
static String row(int notes, int steps) {
    String row = "";
    for (int step = 0; step < steps; step++) {
        row += step % (steps / notes) == 0 ? "x" : ".";
    }
    return row;
}
```

You need **6 steps**. That's the smallest number that you can divide by 3 *and* by 2.

```text
right  x.x.x.
left   x..x..
```

The right hand plays every 2 steps, and the left hand every 3 steps. They only meet at the start of the round.

</details>

## Step 4: one rhythm

Now write a third row, with an `x` if *at least one* hand plays. How many sounds do you hear in one round? And how many steps are there from each sound to the next one?

<details>
<summary>The answer</summary>

```java
static String both(String right, String left) {
    String row = "";
    for (int step = 0; step < right.length(); step++) {
        boolean sound = right.charAt(step) == 'x'
                || left.charAt(step) == 'x';
        row += sound ? "x" : ".";
    }
    return row;
}
```

```text
right  x.x.x.
left   x..x..
both   x.xxx.
```

There are only **4 sounds**, and the steps are 2, 1, 1, 2. So it's *long, short, short, long*. Read it backwards, and it's the same!

</details>

This is the trick that music teachers use. Don't think of two hands. Think of one rhythm, and say this with it, again and again:

| Say | not | dif- | fi- | cult |
|---|---|---|---|---|
| Hand | both | right | left | right |

Let your program play it slowly, and tap along. Then change `LEFT` to 76, so both hands have the same key. Is it easier now, or harder?

<details>
<summary>The answer</summary>

You are your own experiment, so we can't know. But researchers tried something like this in 1985. People tapped with two hands to two different tones. The closer the tones were together, the easier it became.

So the problem is not only in your hands. It's also in how you hear it. Maybe it goes like this: with two very different tones, you hear two rhythms that disagree. With tones that are almost the same, you hear only one.

</details>

## Step 5: other pairs

Now test your guess. Finish `stepsFor`. It gets the notes of both hands, and finds the smallest number of steps in which both fit.

Try 4 against 8, and 4 against 5. Then make a chart: 4 against 1, 4 against 2, and so on, up to 4 against 12.

<details>
<summary>Hint</summary>

Just try! Start with 1 step, and go on until you can divide by both numbers.

This is the chart:

```java
SimpleChart chart = new SimpleChart("4 notes against ...");
chart.setXAxis("Notes in the other hand");
chart.setYAxis("Steps in one round");
for (int other = 1; other <= 12; other++) {
    chart.addPoint("Steps", other, stepsFor(4, other));
}
chart.show();
```

It needs `import jquanta.common.charts.SimpleChart;` at the top.

</details>

<details>
<summary>The answer</summary>

```java
static int stepsFor(int right, int left) {
    int steps = 1;
    while (steps % right != 0 || steps % left != 0) {
        steps++;
    }
    return steps;
}
```

![A line that jumps up and down. It is low at 4, 8 and 12, and high at 7, 9 and 11](two_hands_chart.png)

| Hands | Steps | Sounds in one round |
|---|---|---|
| 4 against 2 | 4 | 4 |
| 3 against 2 | 6 | 4 |
| 8 against 4 | 8 | 8 |
| 4 against 3 | 12 | 6 |
| 6 against 4 | 12 | 8 |
| 5 against 4 | 20 | 8 |
| 8 against 7 | 56 | 14 |

A big number isn't always hard. 8 against 4 is easy: every note of the slow hand comes together with a note of the fast hand. But 5 against 4 needs 20 steps. After the first note, the hands don't meet until the next round. So for most people, **4 against 5** is harder.

In mathematics, this smallest number is called the **least common multiple**.

</details>

Listen to 6 against 4 as well. Do you know it already?

<details>
<summary>The answer</summary>

It's 3 against 2, played two times in one round: `x.xxx.x.xxx.`

</details>

## Step 6: faster and faster

Play 3 against 2 faster: 60 rounds per minute, then 120, and then 500. That's as fast as `SimpleSound` goes. Use a lot of rounds, such as 40. What happens to your rhythm?

At 500, the right hand plays 25 notes in a second. It's more like a rattle. Now imagine that it goes even faster, with 110 rounds in one *second*. Then the right hand plays 330 times in a second, and the left hand 220 times. How would that sound?

<details>
<summary>The answer</summary>

You don't hear a rhythm anymore. You hear two **tones**! A tone is just something that repeats very fast. Above about 20 times in a second, your ear makes a tone of it.

On the piano, the key 57 vibrates 220 times in a second, and the key 64 almost exactly 330 times. Listen to them together:

```java
SimpleSound fifth = new SimpleSound(Instrument.STRINGS, 60);
fifth.add(3, 57, 64);
fifth.play();
```

So what is hard for your hands is one of the smoothest sounds for your ears. The keys are 7 apart. That's the same step of 7 that goes around the wheel in [Four chords](../1_four_chords/four_chords.md).

| Hands | As tones | It's called |
|---|---|---|
| 2 against 1 | 12 keys apart | octave |
| 3 against 2 | 7 keys apart | fifth |
| 4 against 3 | 5 keys apart | fourth |
| 5 against 4 | 4 keys apart | major third |

</details>

So why is it so hard together?

<details>
<summary>The answer</summary>

- **There is a hidden count.** Both hands only fit in 6 steps. But no hand plays all 6, so nobody tells you where you are.
- **The hands hardly meet.** They are together once in every round. In between, each hand has to go on alone.
- **You hear two things.** When you hear it as *one* rhythm, long, short, short, long, it becomes much easier.

</details>

## How sure is this?

- **Exact:** the steps and the sounds of every pair. You can check them with a pencil.
- **From real sources:** the experiment with two tones, and that you hear a tone from about 20 times in a second.
- **From real sources:** it's not hard for everybody. Arthur Jones studied the music of Africa. He wrote in 1959 that if you grow up with 3 against 2, it's just as normal as tapping together. So a part of "hard" is only "new".
- **Our choice:** we use the number of steps to say how hard a pair is. Fewer steps are often easier, but it's not an exact rule.

**Left out:**

- Your speed, your practice, and the music that you know. They matter a lot.
- The piano is a tiny bit off. The key 64 vibrates 329.6 times in a second, and not 330. [Why 12 keys?](../../level-2/3_twelve_keys/twelve_keys.md) is about that.

So the counting is right for everybody. How hard it is for *you*, only your own hands can tell.

## Extra challenges

**Learn it.** Use your program as a teacher. Start with 20 rounds per minute. Which speed can you reach today? And tomorrow?

<details>
<summary>The answer</summary>

Every person gets another number, so write yours down. This often helps: say the words of step 4 first, without tapping. Then tap with them. Only go faster when it goes well five rounds in a row. Is it a mess again? Then go back to the last speed that worked.

</details>

**Three hands.** Ask a friend, and tap 4 against 5 against 6. How many steps do you need? Then listen to it as tones: the keys 57, 61 and 64.

<details>
<summary>The answer</summary>

60 steps. As a rhythm, it's a mess. But as tones, it's a major chord, the bright one of [Bright or dark?](../2_bright_or_dark/bright_or_dark.md)

</details>

**A rule.** Count for a few pairs how often the hands meet in one round. What do you get if you multiply that by the number of steps?

<details>
<summary>The answer</summary>

You get the two numbers of notes, multiplied. For 6 against 4, the hands meet 2 times, and 2 × 12 = 24 = 6 × 4. So if the hands meet only once, the number of steps is as large as it can be.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **3 against 2, and the words to say with it:** Wikipedia, [Polyrhythm](https://en.wikipedia.org/wiki/Polyrhythm).
- **West Africa, and Arthur Jones:** Wikipedia, [Cross-beat](https://en.wikipedia.org/wiki/Cross-beat).
- **From 20 times in a second, you hear a tone:** Wikipedia, [Hearing range](https://en.wikipedia.org/wiki/Hearing_range).
- **The experiment:** Stuart Klapp and others, [On marching to two different drummers](https://pubmed.ncbi.nlm.nih.gov/2934510/), 1985.

**Next:** [Twelve bars](../5_twelve_bars/twelve_bars.md)
