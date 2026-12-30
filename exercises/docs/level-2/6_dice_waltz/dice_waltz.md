# Can dice write a waltz?

**Throw two dice sixteen times, and you have a waltz that probably nobody ever heard before. How can luck sound like real music?**

![Two dice show three and four. Together that is seven, and the table says: play bar 104. Below is a row of 16 boxes with the numbers of the bars. The first one is 104, and the others have a question mark](dice_waltz.svg)

- **Level:** 2, from about 15 years old
- **Music:** a waltz, and chords that you don't see
- **Java:** a table with two dimensions, chance, big numbers, an experiment and a chart
- **You get:** the table and all 176 bars, and four methods to finish

In the 1790s, you could buy a game in Berlin: a sheet with 176 short pieces of music, and a table with numbers. Everybody could write waltzes with it, even if you knew nothing about music. You only needed two dice. A **waltz** is a dance that goes *one two three, one two three*. Such a group of three beats is one **bar**.

This is how it works. A waltz has 16 bars. For each bar, you throw two dice and add them up. The table tells you which of the 176 bars you play. That's all!

**Guess first:** One waltz lasts 16 seconds. How long do you need to hear every waltz that the dice can make, day and night: **about a year**, **about 100 years**, or **longer than the universe exists**?

## Step 1: throw the dice

Work in `exercises/src/main/java/jquanta/music/exercises/level2/DiceWaltz.java`. Finish `throwDice`. It throws two dice and adds them up, so it gives a number from 2 to 12.

Then throw them 36,000 times in `main`, and count how often you get each number. Which one comes most?

<details>
<summary>Hint</summary>

`random.nextInt(6)` gives a number from 0 to 5. So one die is `random.nextInt(6) + 1`.

`random.nextInt(11) + 2` also gives 2 to 12. But try it, and look at the counts. Is that the same as two dice?

</details>

<details>
<summary>The answer</summary>

```java
static int throwDice(Random random) {
    return random.nextInt(6) + 1 + random.nextInt(6) + 1;
}
```

And in `main`:

```java
Random random = new Random();
int[] counts = new int[13];
for (int i = 0; i < 36_000; i++) {
    counts[throwDice(random)]++;
}
for (int dice = 2; dice <= 12; dice++) {
    System.out.println(dice + ": " + counts[dice]);
}
```

You get a 2 about 1,000 times, and a 7 about 6,000 times. There is only one way to make 2: 1 + 1. But there are six ways to make 7: 1 + 6, 2 + 5, 3 + 4, 4 + 3, 5 + 2 and 6 + 1.

With `nextInt(11)`, every number comes equally often. Those are not two dice!

</details>

## Step 2: sixteen throws, one waltz

[`TABLE`](https://github.com/jquanta/jquanta-music/blob/master/exercises/src/main/java/jquanta/music/exercises/level2/DiceWaltz.java#L25-L36) has one row for each throw and one column for each place in the waltz. The first row is for a 2, and the last one for a 12. Finish `compose`: throw the dice for all 16 places, and look up the bars.

Now you need the sound. [`BARS`](https://github.com/jquanta/jquanta-music/blob/master/lib/src/main/resources/jquanta/music/pieces/classical/unknown/dice_waltz.abc) is one long piece with all 176 bars, for the right hand and the left hand. `BARS.bar(hand, 96)` gives you what one hand plays in bar 96. Finish `addBar`, and play your waltz.

Play five of them, or ten. Do they sound good? Do they sound different?

<details>
<summary>Hint</summary>

Row 0 is for a 2. So you need `TABLE[throwDice(random) - 2][place]`, with `place` from 0 to 15.

A bar has 3 beats. In `BARS`, bar 1 starts at beat 0, bar 2 at beat 3, and bar `number` at beat `3 * (number - 1)`. But in your waltz, it must start at beat `start`. So you have to move every note.

</details>

<details>
<summary>The answer</summary>

```java
static int[] compose(Random random) {
    int[] numbers = new int[16];
    for (int place = 0; place < 16; place++) {
        numbers[place] = TABLE[throwDice(random) - 2][place];
    }
    return numbers;
}

static void addBar(SimpleSound sound, double start, int number) {
    double shift = start - 3 * (number - 1);
    for (Voice hand : BARS.voices()) {
        for (TimedNotes moment : BARS.bar(hand, number)) {
            if (!moment.isRest()) {
                sound.addAt(moment.start() + shift, moment.beats(),
                        Note.midi(moment.notes()));
            }
        }
    }
}
```

And in `main`:

```java
int[] waltz = compose(random);
SimpleSound sound = new SimpleSound(Instrument.PIANO, 180);
for (int i = 0; i < 16; i++) {
    addBar(sound, 3 * i, waltz[i]);
}
sound.play();
```

They all sound good, and a bit the same. You hear no mistakes, even though nobody chose these bars.

</details>

Do you want to hear a real piano or a real player? These links go to YouTube:

- [Ten waltzes from this game](https://www.youtube.com/watch?v=WhK7P1rCP10)
- [One more, of less than a minute](https://www.youtube.com/watch?v=Jtpb1DkPx7I)

The videos say that Mozart made it. That's not sure at all, see below.

## Step 3: how many waltzes are there?

For each of the 16 places, there are 11 possible throws. How many waltzes is that? Let your program find out.

One waltz lasts 16 seconds. How many years is that for all of them?

<details>
<summary>Hint</summary>

For two places, you have 11 × 11 = 121 possibilities. For three, 11 × 11 × 11.

An `int` stops at about 2 billion. That isn't enough, so take a `long`.

</details>

<details>
<summary>The answer</summary>

```java
long waltzes = 1;
for (int place = 1; place <= 16; place++) {
    waltzes *= 11;
}
System.out.println(waltzes);
System.out.println(waltzes * 16 / (365 * 24 * 60 * 60));
```

There are 45,949,729,863,572,161 waltzes, so almost 46 quadrillion. You need about **23 billion years** to hear them all. That's **longer than the universe exists**: it's only about 14 billion years old!

So your waltz is probably new. But the game cheats a little: some rows of throws sound the same. For place 8, all eleven bars sound the same, and for place 16, there are only two different ones. So really there are 11 × 11 × … × 11 (14 times) × 2 = 759,499,667,166,482 different waltzes. That's still 385 million years of music.

</details>

## Step 4: find the secret plan

Now the big question: why does it always sound good? There must be a secret in the table.

Look at one column: the eleven bars that you can get at one place. What do they have in common? Perhaps the same **chord**: a few notes that sound good together. Three chords are in `CHORDS`: C (the notes C, E and G), G7 (G, B, D and F) and D7 (D, F♯, A and C).

Finish `fit`. It gets a few bars and a chord, and it counts which part of all notes belongs to the chord. If 9 of the 10 notes do, the answer is 0.9.

Then print for each place which chord fits best. What do you see?

<details>
<summary>Hint</summary>

`chord.hasSoundOf(note.pitchClass())` tells you if a note belongs to the chord.

A moment can have two or three notes. Count each of them.

`(double) inChord / all` divides without losing the part after the point.

</details>

<details>
<summary>The answer</summary>

```java
static double fit(int[] numbers, Chord chord) {
    int all = 0;
    int inChord = 0;
    for (int number : numbers) {
        for (Voice hand : BARS.voices()) {
            for (TimedNotes moment : BARS.bar(hand, number)) {
                for (Note note : moment.notes()) {
                    all++;
                    if (chord.hasSoundOf(note.pitchClass())) {
                        inChord++;
                    }
                }
            }
        }
    }
    return (double) inChord / all;
}
```

And in `main`:

```java
for (int place = 1; place <= 16; place++) {
    int[] numbers = new int[11];
    for (int row = 0; row < 11; row++) {
        numbers[row] = TABLE[row][place - 1];
    }
    Chord best = CHORDS.getFirst();
    for (Chord chord : CHORDS) {
        if (fit(numbers, chord) > fit(numbers, best)) {
            best = chord;
        }
    }
    System.out.println(place + ": " + best + " "
            + Math.round(100 * fit(numbers, best)) + "%");
}
```

| Place | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 |
|---|---|---|---|---|---|---|---|---|
| Chord | C | C | G7 | C | D7 | G7 | D7 | G7 |
| Fits | 94% | 95% | 84% | 92% | 99% | 93% | 70% | 78% |

| Place | 9 | 10 | 11 | 12 | 13 | 14 | 15 | 16 |
|---|---|---|---|---|---|---|---|---|
| Chord | D7 | G7 | C | G7 | C | C | G7 | C |
| Fits | 99% | 99% | 97% | 87% | 96% | 95% | 81% | 100% |

There is the plan! At every place, almost all notes come from **one chord**. So the dice choose the notes, but never the chords. The first half goes away from C to G, and the second half goes back home to C, just like in many songs. That's [the way home](../1_going_home/going_home.md).

At place 7, the plan is less clear: most of those bars move from C to D7.

</details>

## Step 5: throw the table away

Are you sure that the table is the secret? Then test it. Make a waltz of 16 bars from **anywhere**: numbers from 1 to 176, without the table. All of them were made for this game. Listen!

Then make a chart. It has two lines: how well do the 11 bars of each place fit the chord of that place, and how well do all 176 bars fit it?

<details>
<summary>The answer</summary>

```java
int[] anyBars = random.ints(16, 1, 177).toArray();
```

Play it in the same way as in step 2. It still sounds a bit like a waltz, because every bar is nice. But it wanders around, stops in strange places, and it doesn't come home at the end.

![The line for the 11 bars of each place is high: from 70 to 100 percent. The line for all 176 bars is much lower: from 48 to 61 percent](dice_waltz_chart.png)

In a waltz with the table, about 90% of the notes fit the plan. With bars from anywhere, it's only about 55%.

</details>

## Step 6: your own dice game

Now make a small game yourself, with one die and 8 bars:

1. Choose a plan of 8 chords. Begin and end with C.
2. Think of six ways to play a chord of three notes. For example from low to high, or from high to low.
3. For each bar, the die chooses one of the six ways.

How many waltzes does your game have?

<details>
<summary>Hint</summary>

`Progression.of(Scale.major(PitchClass.C), "I vi IV V I IV V I").chords()` gives you 8 chords. `Note.midi(chord.notes(4))` gives you the keys of a chord.

A way to play can be a small array. `{0, 1, 2}` is from low to high, and `{2, 1, 0}` from high to low.

</details>

<details>
<summary>The answer</summary>

```java
int[][] patterns = {{0, 1, 2}, {2, 1, 0}, {0, 2, 1},
        {1, 0, 2}, {2, 0, 1}, {1, 2, 1}};
Progression plan = Progression.of(Scale.major(PitchClass.C),
        "I vi IV V I IV V I");

SimpleSound own = new SimpleSound(Instrument.PIANO, 160);
double beat = 0;
for (Chord chord : plan.chords()) {
    int[] keys = Note.midi(chord.notes(4));
    own.addAt(beat, 3, keys[0] - 12);
    for (int i : patterns[random.nextInt(6)]) {
        own.addAt(beat, 1, keys[i] + 12);
        beat++;
    }
}
own.play();
```

This needs `import jquanta.music.Progression;` and `import jquanta.music.Scale;` at the top.

Six ways for 8 bars: 6 × 6 × … × 6 (8 times) is 1,679,616 waltzes. Not bad for six small rows of numbers!

</details>

So can dice write a waltz?

<details>
<summary>The answer</summary>

No. They only **choose**. A person made the plan with the chords, and wrote bars that fit each place. The dice can't do anything wrong anymore, because all wrong choices are already gone.

Many programs that make music or pictures work a bit like that: chance makes it new, and a plan makes it good.

</details>

## How sure is this?

- **Exact:** the number of waltzes, and how well the notes fit the chords.
- **By chance:** your waltz, and the counts of the dice in step 1. You get others than we do.
- **From real sources:** nobody knows who made the game. It was sold with the name Mozart on it, after Mozart had died. Nobody ever proved that he made it. He did write a sheet with small pieces that you can put together, in 1787, but without a word about dice.
- **From real sources:** there were older games. Johann Philipp Kirnberger, another composer, already printed one in 1757.
- **From real sources:** the notes come from old copies, and those don't always agree. We compared four of them. Often, one copy had a wrong note, and we followed the others. In bars 122 and 138, we still aren't sure about one bass note.
- **Our choice:** the speed, and the names of the chords. The old game doesn't tell you the plan. Another person may give place 7 another name.

**Left out:**

- The trills and the repeats.
- Eleven first endings. Eleven bars have two endings, and we took the second one.

So the plan with the chords is our discovery, not a fact from an old book. But 90% against 55% is too much to be luck.

## Extra challenges

**Only sevens.** 7 comes most often. So the waltz with only sevens has the best chance of all lists of throws. How big is that chance?

<details>
<summary>The answer</summary>

The chance of one 7 is 1 in 6. For sixteen of them, it's 1 in 6 × 6 × … × 6 (16 times), so 1 in 2,821,109,907,456. The best chance of all, and still almost zero!

</details>

**Really different?** The game has 176 bars. How many of them really have different notes?

<details>
<summary>The answer</summary>

137. Make one text of all notes in a bar, put the texts in a `HashSet`, and look at its size.

</details>

**A cheating die.** Change `throwDice` so that it nearly always gives 12. Do the waltzes get worse? Why, or why not?

<details>
<summary>The answer</summary>

No, they stay just as good. The row for 12 follows the same plan as all other rows. But you hear nearly the same waltz every time.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The game:** Wikipedia, [Musikalisches Würfelspiel](https://en.wikipedia.org/wiki/Musikalisches_W%C3%BCrfelspiel). That's German for *musical dice game*.
- **The table and the bars:** an edition by Karl Heinz Taubert of 1956, on [IMSLP](https://imslp.org/wiki/Musikalisches_W%C3%BCrfelspiel%2C_K.516f_(Mozart%2C_Wolfgang_Amadeus)), a library of free scores, and three other copies.

**Next:** [Four voices, like Bach](../../level-3/1_four_voices/four_voices.md)
