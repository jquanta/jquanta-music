# Twelve bars

**Somebody says: "A blues in C!" And the whole band starts, without any sheet music. How does everybody know what to play?**

![Three rows of four boxes. The first row is 1, 1, 1, 1. The second row is 4, 4, 1, 1. The third row is 5, 4, 1, 5](twelve_bars.svg)

- **Level:** 1, from about 13 years old
- **Music:** the blues, a bass, long and short notes, making up a solo
- **Java:** arrays, loops, `%`, counting, random numbers, a chart
- **You get:** a file with the bass, and three methods to finish

The **blues** was made by African Americans in the south of the United States, in the second half of the 19th century. Later, rock and roll grew out of it. "Johnny B. Goode" by Chuck Berry is a blues too.

Many of these songs share one plan. It takes twelve **bars**, and then it starts again. A bar is a short piece of music, here 4 beats. You'll build a small band that knows the plan. Then you'll play a solo with it.

**Guess first:** You play a solo on keys that you choose by chance, from all 12. The band goes on, and its chord changes all the time. How many of your notes fit in the chord of that moment: about **1 in 10**, **1 in 3**, or **2 in 3**?

## Step 1: a chord with four notes

Work in `exercises/src/main/java/jquanta/music/exercises/level1/TwelveBars.java`.

The blues has only three chords. We call them 1, 4 and 5, because they start on note 1, 4 and 5 of the scale:

| Chord | Lowest key |
|---|---|
| 1 | 48, that's `HOME` |
| 4 | 53, that's 5 keys higher |
| 5 | 55, that's 7 keys higher |

Each chord has the same form. Start at the lowest key, and count up **4**, **7** and **10** keys. So chord 1 is 48, 52, 55, 58.

Finish `chord`. Then play the three chords, one after the other. Leave out the highest note of each chord, and listen again. What does that note do?

<details>
<summary>Hint</summary>

First find the lowest key, with `if`. Then make the array:

```java
return new int[] {low, low + 4, low + 7, low + 10};
```

You can give an array to `add` as well: `sound.add(4, chord(1));`

</details>

<details>
<summary>The answer</summary>

```java
static int[] chord(int number) {
    int low = HOME;
    if (number == 4) {
        low = HOME + 5;
    } else if (number == 5) {
        low = HOME + 7;
    }
    return new int[] {low, low + 4, low + 7, low + 10};
}
```

With three notes, it's a normal major chord. The fourth note makes it rougher, and less finished. In a lot of other music, such a chord wants to go on to another one. In the blues, even the chord at home has this note!

Musicians call these chords C7, F7 and G7.

</details>

## Step 2: the plan

This is the plan, with one chord for each bar. Every bar has 4 beats.

```java
static final int[] PLAN =
        {1, 1, 1, 1, 4, 4, 1, 1, 5, 4, 1, 5};
```

Play it with 120 beats per minute. How many seconds does one round take? And how does it feel at the end: is it finished?

<details>
<summary>The answer</summary>

```java
SimpleSound band = new SimpleSound(Instrument.PIANO, 120);
for (int bar = 0; bar < PLAN.length; bar++) {
    band.addAt(4 * bar, 4, chord(PLAN[bar]));
}
band.play();
```

12 bars of 4 beats are 48 beats. With 120 beats per minute, that takes **24 seconds**.

It's not finished. The last chord is a 5, and that one pulls you back to the 1 at the start. So the band can go round and round. In the very last round, play a 1 in bar 12, and it's done. [The chord that wants to go home](../../level-2/1_going_home/going_home.md) is about this pull.

</details>

## Step 3: a bass that walks

In each bar, the bass plays eight notes. It walks up through the chord, and down again. In `WALK`, you find how far each note is above the lowest key of the chord:

```text
0  4  7  9  10  9  7  4
```

Let the bass play an octave below the chord, so 12 keys lower. The walk stays the same for each chord. Only the start moves.

First give each note half a beat. Then try something else. Cut the beat into *three*. The first note gets two parts, and the second note gets one: **long**, short, **long**, short. Finish `addLongShort` for that. What changes?

<details>
<summary>Hint</summary>

There are 4 beats in a bar, and 2 notes in each beat. In beat 0, those are `keys[0]` and `keys[1]`. In beat 1, they are `keys[2]` and `keys[3]`.

The long note starts at the beat, and lasts `2.0 / 3`. The short one starts `2.0 / 3` later, and lasts `1.0 / 3`.

</details>

<details>
<summary>The answer</summary>

```java
static void addLongShort(SimpleSound sound, int bar,
        int[] keys) {
    for (int beat = 0; beat < 4; beat++) {
        double start = 4 * bar + beat;
        sound.addAt(start, 2.0 / 3, keys[2 * beat]);
        sound.addAt(start + 2.0 / 3, 1.0 / 3,
                keys[2 * beat + 1]);
    }
}
```

And this is the whole band:

```java
static void addBand(SimpleSound sound) {
    for (int bar = 0; bar < PLAN.length; bar++) {
        int[] chord = chord(PLAN[bar]);
        sound.addAt(4 * bar, 4, chord);
        int[] bass = new int[WALK.length];
        for (int i = 0; i < WALK.length; i++) {
            bass[i] = chord[0] - 12 + WALK[i];
        }
        addLongShort(sound, bar, bass);
    }
}
```

With equal notes, it runs like a machine. With long and short notes, it begins to bounce. This is called a **shuffle**. The notes are the same, only the time is different.

There are no drums in our band. So be the drummer: clap on beat 2 and 4 of each bar.

</details>

## Step 4: which notes fit?

Now you want to play a solo. The band has three chords, and they have different notes. Which keys are good?

Finish `fits`. A key fits if it's one of the notes of the chord. The octave doesn't matter, so 72 fits in chord 1, because 48 is in it.

Then try three groups of keys. For each group, count how many fit in chord 1, 4 and 5. The numbers count from `HOME`:

- all keys: 0 to 11
- the major scale: 0, 2, 4, 5, 7, 9, 11
- only five keys: 0, 3, 5, 7, 10

Imagine that you choose a note by chance, again and again, in all twelve bars. What percentage fits?

<details>
<summary>Hint</summary>

Two keys are the same note if `key % 12` is the same.

For the percentage, go through all bars of `PLAN`. In each bar, count the notes of your group that fit. Then divide by all notes that you tried: 12 bars times the size of the group.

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

```java
static long percentage(int[] notes) {
    int count = 0;
    for (int number : PLAN) {
        for (int note : notes) {
            if (fits(HOME + note, chord(number))) {
                count++;
            }
        }
    }
    return Math.round(100.0 * count
            / (PLAN.length * notes.length));
}
```

| Group | Chord 1 | Chord 4 | Chord 5 | One round |
|---|---|---|---|---|
| All 12 keys | 4 | 4 | 4 | 33% |
| The major scale, 7 keys | 3 | 3 | 4 | 45% |
| Five keys | 3 | 3 | 2 | **57%** |

With all keys, **1 in 3** fits. With the five keys, it's more than half, even if you don't think at all. And there are only five keys to remember, for all three chords. This group is called the **minor pentatonic scale**. *Penta* is Greek for five.

</details>

Look at the five keys again. The second one is 3, so that's key 75. Chord 1 has 76, right next to it. They should clash! Play them together. Is it wrong?

<details>
<summary>The answer</summary>

```java
SimpleSound blue = new SimpleSound(Instrument.PIANO, 60);
blue.add(4, 48, 52, 55, 58, 75);
blue.play();
```

It rubs. But this rub is a large part of the sound of the blues. It's called a **blue note**: a note that is a bit lower than you expect.

Blues singers often sing it *between* two keys. A guitar player can pull the string to get there. A piano can't, so it plays the lower key, or both.

</details>

## Step 5: ask, ask again, answer

Chance alone makes no good solo. You need one more part of the plan. In many blues songs, the text goes like this:

1. The singer sings a line.
2. The singer sings the same line **again**.
3. Then comes a **new** line, that answers the first one.

Each line takes four bars, so it's a row in the picture at the top. The singer doesn't fill all four bars. In the rest, the band answers.

Do the same with your solo. Use these keys: 72, 75, 77, 79, 82 and 84. Choose eight notes for one bar, with `addLongShort`, and then one long note of 3 beats. That's your question. Play it in bar 1, and again in bar 5. For bar 9, make an answer that ends at home, on 72 or 84.

The question is the same both times. Does it also *sound* the same?

<details>
<summary>Hint</summary>

You can choose the notes yourself, or let the computer do it. Small steps sound more like singing. So let each note be the same as the one before it, or its neighbor in the row:

```java
static final int[] SOLO = {72, 75, 77, 79, 82, 84};

static int[] phrase(Random random) {
    int[] keys = new int[9];
    int place = random.nextInt(SOLO.length);
    for (int i = 0; i < keys.length; i++) {
        keys[i] = SOLO[place];
        place += random.nextInt(3) - 1;
        place = Math.clamp(place, 0, SOLO.length - 1);
    }
    return keys;
}
```

`random.nextInt(3) - 1` is -1, 0 or 1. And `Math.clamp` keeps the place inside the row.

In Java, the first bar is bar 0. So play the three lines in the bars 0, 4 and 8.

</details>

<details>
<summary>The answer</summary>

```java
static void addPhrase(SimpleSound sound, int bar,
        int[] keys) {
    addLongShort(sound, bar, keys);
    sound.addAt(4 * bar + 4, 3, keys[8]);
}
```

```java
Random random = new Random();
int[] question = phrase(random);
int[] answer = phrase(random);
while (answer[8] != 72 && answer[8] != 84) {
    answer = phrase(random);
}

SimpleSound blues = new SimpleSound(Instrument.PIANO, 120);
addBand(blues);
addPhrase(blues, 0, question);
addPhrase(blues, 4, question);
addPhrase(blues, 8, answer);
blues.play();
```

![The bass goes up and down in every bar, and jumps higher in the bars with chord 4 and 5. High above it are three short lines. The first two are the same](twelve_bars_chart.png)

This is one round. Yours will be different.

The first two lines are exactly the same, but the chord below them changes. In bar 1 there is chord 1, and in bar 5 chord 4. The key 75 rubs in the first one, and fits in the second one. With 79 it's the other way around. So the same question gets a new color, and you only had to invent it once.

</details>

So how does everybody know what to play?

<details>
<summary>The answer</summary>

- **Everybody knows the plan.** The same twelve bars come back again and again. You only have to agree on the home key, the speed and the plan itself.
- **The solo needs few keys.** The same five keys work with all three chords, so you don't have to know what the others will do.
- **There is a place for everyone.** The line takes about two bars, and then there is room for an answer.

The plan doesn't tell you what to play. It tells you where you are. And that's why it leaves you so free.

</details>

## How sure is this?

- **Exact:** the percentages. But "fits in the chord" is not the same as "sounds good". The blue note doesn't fit in chord 1, and it's one of the best.
- **From real sources:** the plan, and the three lines of the text.
- **From real sources:** long is not always twice as long as short. Researchers measured jazz drummers. In slow music, the long note was up to 3.5 times as long. In fast music, both were almost the same.
- **Our choice:** this plan. It's a common one, but there are many. In others, bar 2 has chord 4, or bar 10 has chord 5. Some blues songs have 8 bars or 16. And in "Hound Dog", sung by Big Mama Thornton, some rounds have 13.

**Left out:**

- Drums, and the notes between the keys.
- The most important part. A blues is about life. It's in the voice, the words and the small things that no program knows. So listen to the real ones, at the end of this page.

## Extra challenges

**Another home.** Change `HOME` to 52, and play your solo with it. What else do you have to change? That's what a band does if the singer says: "In E, please!"

<details>
<summary>The answer</summary>

The keys of the solo have to move as well. Write them as `HOME + 24`, `HOME + 27` and so on, and everything moves together.

</details>

**Another plan.** Put chord 4 in bar 2. What does it do with the long wait at the start?

<details>
<summary>The answer</summary>

There is a change right away, so the start feels less long. Musicians call it a *quick change*.

</details>

**By chance.** You choose eight notes for bar 1 by chance. How often do all of them fit in chord 1, with the five keys? And with all twelve? Do it with a calculator, or let the program try it a million times.

<details>
<summary>The answer</summary>

With the five keys, 3 of 5 fit, so it's (3/5)<sup>8</sup>. That's about 1 in 60. With all keys, it's (4/12)<sup>8</sup>, and that's 1 in 6,561.

</details>

**Play along.** Let the band play ten rounds. Then take your own instrument, or sing. On a piano, the five keys are C, E♭, F, G and B♭. Which note is always safe?

<details>
<summary>The answer</summary>

No note fits in all three chords. But two notes are enough: play G in the bars with chord 5, and C in all other bars. Those always fit. Now play them long and short, soft and loud, and leave some silence. Even with two notes, you can say something.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Listen to the real ones

These links go to YouTube.

- [St. Louis Blues](https://www.youtube.com/watch?v=cwRbsULaQIo), sung by Bessie Smith. W. C. Handy wrote it. In the first part, you hear it: a line, the same line again, and an answer. Later comes a part with 16 bars.
- [Johnny B. Goode](https://www.youtube.com/watch?v=Y-9Y4CCIWnM), by Chuck Berry. Count along: when does chord 4 come, and when chord 5?

## Where this comes from

- **The plan, and other plans:** Wikipedia, [Twelve-bar blues](https://en.wikipedia.org/wiki/Twelve-bar_blues).
- **Where the blues comes from, and the lines of the text:** Wikipedia, [Blues](https://en.wikipedia.org/wiki/Blues).
- **The blue note:** Wikipedia, [Blue note](https://en.wikipedia.org/wiki/Blue_note).
- **St. Louis Blues:** Wikipedia, [Saint Louis Blues](https://en.wikipedia.org/wiki/Saint_Louis_Blues_(song)).
- **The song with 13 bars:** Wikipedia, [Hound Dog](https://en.wikipedia.org/wiki/Hound_Dog_(song)).
- **Johnny B. Goode is a blues:** Hello Music Theory, [12-bar blues examples](https://hellomusictheory.com/learn/best-12-bar-blues-examples/).
- **Long and short notes, measured:** Anders Friberg and Andreas Sundström, [Swing ratios and ensemble timing in jazz performance](https://doi.org/10.1525/mp.2002.19.3.333), 2002.

**Next:** [From a whisper to a storm](../6_whisper_to_storm/whisper_to_storm.md)
