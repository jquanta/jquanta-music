# From a whisper to a storm

**It starts with a few low strings, very softly. Two minutes later, a whole orchestra thunders. But the tune is still the same! How does Beethoven do that?**

![Five rows: wind instruments, violin 1, violin 2, viola and cellos. The tune starts low in the viola, and goes up one row in every round, until the wind instruments have it. The others keep playing below it. A wedge at the bottom shows that it gets louder](whisper_to_storm.svg)

- **Level:** 1, from about 13 years old
- **Music:** a rhythm, voices that join one by one, loud and soft
- **Java:** arrays, loops, methods that use each other, counting, a chart
- **You get:** a file with the tune and the notes of the orchestra, and five methods to finish

On December 8, 1813, there was a concert in Vienna for wounded soldiers. Ludwig van Beethoven conducted his new symphony, his seventh, although he could hardly hear anymore. A **symphony** is a long piece for an orchestra, in a few parts. After the second part, the *Allegretto*, the audience wanted to hear it again. Right away!

Maybe you know it too. In the film *The King's Speech*, you hear it while the king gives his big speech on the radio.

Guess first, and write it down. How many times as many notes does the orchestra play in the storm as at the start?

## Step 1: long, short, short, long, long

The whole piece is made of one small rhythm. Say it aloud: *daaa da da daaa daaa*. A long note lasts 1 beat, and a short one half a beat.

Work in `exercises/src/main/java/jquanta/music/exercises/level1/WhisperToStorm.java`. The five lengths are in `BEATS`. Finish `addRhythm`. It gets five keys, and a key of 0 means: silence. The number `higher` moves every key up, but you only need that in step 3.

Then play the rhythm four times on one low key, 52. That's an E.

```java
int[] low = {52, 52, 52, 52, 52};
SimpleSound sound = new SimpleSound(Instrument.STRINGS, 76);
for (int i = 0; i < 4; i++) {
    addRhythm(sound, 4 * i, low, 0);
}
sound.play();
```

<details>
<summary>Hint</summary>

`sound.addAt(beat, beats, key)` adds one note: at which beat it starts, how long it lasts, and which key it is.

Keep the beat in a variable. After every note, add the length of that note, also when it's a silent one.

</details>

<details>
<summary>The answer</summary>

```java
static void addRhythm(SimpleSound sound, double start,
        int[] keys, int higher) {
    double beat = start;
    for (int i = 0; i < keys.length; i++) {
        if (keys[i] != 0) {
            sound.addAt(beat, BEATS[i], keys[i] + higher);
        }
        beat += BEATS[i];
    }
}
```

It sounds like people who walk slowly, all together.

</details>

## Step 2: the tune

The tune is in `TUNE`: eight times five keys. So you need your rhythm eight times. Finish `addTune`, and play it.

Now look at the keys. How many notes does the tune have, and how many *different* keys? What do you see at the start?

<details>
<summary>Hint</summary>

One rhythm lasts 4 beats. So row `i` of the tune starts at `start + 4 * i`.

</details>

<details>
<summary>The answer</summary>

```java
static void addTune(SimpleSound sound, double start, int higher) {
    for (int i = 0; i < TUNE.length; i++) {
        addRhythm(sound, start + 4 * i, TUNE[i], higher);
    }
}
```

And in `main`:

```java
SimpleSound tune = new SimpleSound(Instrument.STRINGS, 76);
addTune(tune, 0, 0);
tune.play();
```

There are 38 notes, on only **6 different keys**. And the first **12 notes** are all the same key! You could play this tune with one hand, without moving it. As a melody, it's almost nothing.

</details>

## Step 3: higher in every round

Beethoven plays this tune in four rounds. In every round, another group of the orchestra has it, and it's higher.

Do that too. Twelve keys higher is the same note, one **octave** higher. So start round 1 with 0, round 2 with 12, and round 3 with 24. In round 4, play it with 0, 12, 24 and 36, all at the same time.

Is it a storm already? What's still missing?

<details>
<summary>The answer</summary>

```java
SimpleSound rounds = new SimpleSound(Instrument.STRINGS, 76);
addTune(rounds, 0, 0);
addTune(rounds, 32, 12);
addTune(rounds, 64, 24);
for (int higher = 0; higher <= 36; higher += 12) {
    addTune(rounds, 96, higher);
}
rounds.play();
```

Round 4 is bigger, but it's not a storm. Everybody plays the same, and nobody plays anything else.

</details>

## Step 4: the others don't stop

This is Beethoven's trick. When violin 2 takes the tune, the viola doesn't stop. It gets something new to play! And so it goes on. So every round has more voices than the one before it.

`ALLEGRETTO` has the real notes: 96 bars, for seven voices. A **bar** is a small piece of music, here 2 beats. What one group plays is called a **voice**. `addVoice` is ready: it adds everything that one voice plays.

Build it up. Voice 4 is the viola, 5 and 6 are the cellos. Listen to them first. Then add 3 (violin 2), 2 (violin 1), and 1 and 0 (the wind instruments), one by one.

```java
SimpleSound orchestra = new SimpleSound(Instrument.STRINGS, 76);
addVoice(orchestra, ALLEGRETTO.voices().get(4));
addVoice(orchestra, ALLEGRETTO.voices().get(5));
addVoice(orchestra, ALLEGRETTO.voices().get(6));
orchestra.play();
```

All 96 bars last two and a half minutes. Do you want to stop earlier? Then stop your program.

Now count. Cut the piece into 12 parts of 8 bars. Finish `count`: how many notes does one voice start in one part? Then make a chart of all voices together. Was your guess right?

<details>
<summary>Hint</summary>

A voice has a list: `voice.notes()`. Each one is a `TimedNotes`: a few notes at one moment, or a rest. `addVoice` shows how to go through it.

8 bars are 16 beats. So `(int) (moment.start() / 16)` is the number of the part, from 0 to 11. And `moment.notes().size()` is how many notes there are at that moment.

This is the chart:

```java
SimpleChart chart = new SimpleChart("More and more notes");
chart.setXAxis("The first of 8 bars");
chart.setYAxis("Notes in these 8 bars");
for (int part = 0; part < 12; part++) {
    int all = 0;
    for (Voice voice : ALLEGRETTO.voices()) {
        all += count(voice, part);
    }
    chart.addPoint("All voices together", 8 * part + 1, all);
}
chart.show();
```

</details>

<details>
<summary>The answer</summary>

```java
static int count(Voice voice, int part) {
    int count = 0;
    for (TimedNotes moment : voice.notes()) {
        if (!moment.isRest()
                && (int) (moment.start() / 16) == part) {
            count += moment.notes().size();
        }
    }
    return count;
}
```

![The line starts around 60 notes. It goes up to about 80 in bar 25, to about 105 in bar 49 and 138 in bar 65, and then jumps to 221 in bar 73](whisper_to_storm_notes.png)

The first 8 bars have 64 notes. From bar 73, 8 bars have 221. That's **3.5 times as many**.

You can also make a picture with only text. Every sign is 8 bars: a `#` if this voice plays, and a dot if it is silent.

```text
........####  High winds
........####  Low winds
......######  Violin 1
...#########  Violin 2
############  Viola
############  Cello 1
############  Cello 2
```

Nobody who has started ever stops again.

</details>

This is what it looks like on paper, when the storm begins. The tune is orange:

![Sheet music of bars 71 to 74, for seven voices. In the first two bars, violin 1 has the tune. Then the wind instruments take it, in four octaves, and the others play fast notes, with the letters ff below every line](whisper_to_storm_score.png)

First, violin 1 has it. Then the wind instruments take over, in four octaves at once, just like your round 4.

## Step 5: loud and soft

Something is still missing. In your program, the first note is just as loud as the last one!

The method `setLoudness` changes that, for all notes that you add after it. It needs a number from 1 to 127. Musicians use letters:

| Letters | What it is | Number in Java |
|---|---|---|
| *pp* | Very soft, a whisper | 33 |
| *p* | Soft | 49 |
| *mf* | Not soft, and not very loud | 80 |
| *f* | Loud | 96 |
| *ff* | Very loud, a storm | 112 |

Finish `loudness`. It gets the number of a bar. Start with 33 in bar 1, and go up along a straight line to 112 in bar 73. After that, it stays 112.

Then use it in `addVoice`, just before `addAt`. The number of the bar is `(int) (moment.start() / 2) + 1`. Play it again, with all voices.

<details>
<summary>Hint</summary>

From bar 1 to bar 73 there are 72 steps. In that time, it goes up by 112 - 33 = 79. So after `bar - 1` steps, it has gone up by `79 * (bar - 1) / 72`.

</details>

<details>
<summary>The answer</summary>

```java
static int loudness(int bar) {
    if (bar >= 73) {
        return 112;
    }
    return 33 + 79 * (bar - 1) / 72;
}
```

And in `addVoice`, above `sound.addAt`:

```java
int bar = (int) (moment.start() / 2) + 1;
sound.setLoudness(loudness(bar));
```

Now it's a storm!

</details>

Is that what Beethoven did, a straight line? He wrote the letters in his score. `PieceSound` follows them, and `PieceSheet` shows them below the notes while it plays:

```java
PieceSound.of(ALLEGRETTO, Instrument.STRINGS).play();
PieceSheet.of(ALLEGRETTO).show();
```

Listen, and look for the letters. Where does it get louder? And is there a place where it gets *softer*?

<details>
<summary>The answer</summary>

![Two lines. Ours goes up straight from bar 1 to bar 73. The one of Beethoven stays low until bar 49, with two steps down at bars 17 and 41. Then it goes up fast, to the same height in bar 73, and from bar 89 it goes down again](whisper_to_storm_loudness.png)

- **He waits.** For 48 bars, so half of the time, it stays soft.
- **He even goes back.** Bars 17 to 24 are the same as the 8 bars before them, but softer. It's like an echo. In round 2, he does it again.
- **Then he goes up fast**, in only 24 bars. And after the storm, it dies away.

Which one is more exciting, your line or his? Because he waits so long, you don't see the storm coming.

</details>

Do you want to hear a real orchestra? These links go to YouTube:

- [The London Philharmonic Orchestra plays the Allegretto](https://www.youtube.com/watch?v=AjtiL4lmojc)
- [With colored shapes that move along](https://www.youtube.com/watch?v=ffYKCNY6kUk), so you can see who joins

## Step 6: your own storm

Now you. Take the four chords from [Four chords](../1_four_chords/four_chords.md), and the rhythm from step 1. Play the chords five times. Start with only the lowest note, very softly. In every round, add one note, and make it louder.

<details>
<summary>Hint</summary>

You need three loops: one for the rounds, one for the chords, and one for the notes that play already. In round 0, that's only one note, and in round 4 all five.

</details>

<details>
<summary>The answer</summary>

These are the chords Am, F, C and G:

```java
int[][] chords = {{45, 60, 64, 69, 76}, {41, 60, 65, 69, 77},
        {48, 60, 64, 72, 79}, {43, 59, 62, 71, 79}};
SimpleSound own = new SimpleSound(Instrument.STRINGS, 100);
for (int round = 0; round < 5; round++) {
    own.setLoudness(33 + round * 20);
    for (int c = 0; c < 4; c++) {
        for (int voice = 0; voice <= round; voice++) {
            int key = chords[c][voice];
            int[] keys = {key, key, key, key, key};
            addRhythm(own, 16 * round + 4 * c, keys, 0);
        }
    }
}
own.play();
```

Many songs on the radio are built like this too: first one instrument, and then more and more.

</details>

So how can the same tune grow from a whisper to a storm?

<details>
<summary>The answer</summary>

- **More voices.** They join one by one, and nobody stops.
- **More notes.** Who gives the tune away, gets something faster to play.
- **Higher.** In every round, the tune is an octave higher.
- **Louder.** But only after a long wait.

And the tune itself? It stays the same. So you always know where you are, and you can hear everything around it change.

</details>

## How sure is this?

- **The notes are facts.** We compared a copy that somebody typed with a printed book of 1863, note by note. In four places, they were different, and we followed the book.
- **We left something out.** In the storm, two trumpets and the kettledrums play along on some of the beats. The double basses play the same as the lowest cellos, one octave lower. And there are a few tiny, quick notes just before other notes.
- **Our round 4 isn't exactly his.** In bars 81, 82, 89 and 90, the wind instruments leave out the highest octave of the tune.
- **The numbers for loud and soft are ours.** Beethoven only wrote letters. How loud *ff* really is, the players and the conductor decide.
- **One sound for all.** Our program plays everything with strings. In a real orchestra, a flute sounds very different from a cello, and you hear much better who joins.
- **It's only the start.** The whole Allegretto lasts 7 to 10 minutes, and there's a second melody in it, a sweet one. We also skipped the first two bars, with one long chord.

## Extra challenges

- **Who has the rhythm?** Make the text picture again. But write a `T` if a voice starts these 8 bars with the rhythm of the tune. What do you see?
- **Backwards.** Start with the storm, and end with a whisper. Which numbers do you give to `loudness`? Does it still tell a story?
- **Two against three.** From bar 73, violin 2 divides a beat into two, and the viola and the cellos divide it into three. In [Two hands that disagree](../4_two_hands/two_hands.md), you tapped that yourself. Play only voices 3 and 5. Can you hear it?

<details>
<summary>The answers</summary>

- **Who has the rhythm?** It climbs up like stairs:

  ```text
  ........#TTT  High winds
  ........#TTT  Low winds
  ......TTT###  Violin 1
  ...TTT######  Violin 2
  TTT#########  Viola
  TTT#########  Cello 1
  TTT#########  Cello 2
  ```

  In the first round, the cellos have the same rhythm as the viola, but with other keys.
- **Backwards:** use `loudness(97 - bar)` in `addVoice`. The notes still get more and more, while the sound gets softer. It's as if the orchestra walks away.
- **Two against three:** it's hard to hear who does what. It sounds restless, and that's just what a storm needs.

</details>

## Where this comes from

- **The notes:** the first printed edition of [all works of Beethoven, on IMSLP](https://imslp.org/wiki/Symphony_No.7,_Op.92_(Beethoven,_Ludwig_van)), a library of free scores, and the score of [Mutopia](https://www.mutopiaproject.org/cgibin/make-table.cgi?searchingfor=beethoven+op.+92).
- **The first concert, and how long it lasts:** Wikipedia, [Symphony No. 7](https://en.wikipedia.org/wiki/Symphony_No._7_(Beethoven)).
- **The film:** Wikipedia, [The King's Speech (soundtrack)](https://en.wikipedia.org/wiki/The_King%27s_Speech_(soundtrack)).

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

**Next:** [The chord that wants to go home](../../level-2/1_going_home/going_home.md)
