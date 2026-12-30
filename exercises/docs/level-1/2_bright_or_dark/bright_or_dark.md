# Bright or dark?

**Two chords. Only one key is different, and only by one step. Why does one sound bright, and the other one dark?**

![Two piano keyboards, each with three keys down. The outer two keys are the same. Only the middle one is different](bright_or_dark.svg)

- **Level:** 1, from about 13 years old
- **Music:** major and minor chords and scales
- **Java:** lists, random numbers, your own type with `record`
- **You get:** an empty file

A film shows a house in the evening. With one kind of music, you think: how cozy. With another kind, you think: don't go in!

Musicians have a simple trick for this. They call it **major** and **minor**.

**Guess first:** An old song has 26 notes, and it sounds bright. You want to make it dark. How many of the notes do you have to change: **all 26**, **about half** of them, or **fewer than 10**?

## Step 1: one key

Work in `exercises/src/main/java/jquanta/music/exercises/level1/BrightOrDark.java`. Put this in `main`, and run it:

```java
SimpleSound sound = new SimpleSound(Instrument.PIANO, 60);
sound.add(2, 60, 64, 67);
sound.add(2, 60, 63, 67);
sound.play();
```

It needs `import jquanta.common.sound.*;` at the top of your file, below `package`.

Every number is a key on the piano. The first number in `add` is how many beats it lasts. Listen a few times. Which word fits the first chord, and which one the second? Write down one word for each.

<details>
<summary>The answer</summary>

There is no wrong word. But many people choose *happy*, *bright* or *open* for the first one, and *sad*, *dark* or *serious* for the second one.

The first chord is major. The second one is minor.

</details>

## Step 2: do you really hear it?

You knew which chord was which. Now test yourself without knowing.

What do you think? You hear ten chords, and you say for each one if it is major or minor. How many will you have right? And how many would you have right if you only guess? Write it down.

Let your program play ten chords. Each one starts at a random key from 55 to 66, and is major or minor by chance. Write down what you hear. The program prints the answers when the music stops.

<details>
<summary>Hint</summary>

Keep only the first line of step 1, the one that makes `sound`. For `Random` and `List`, add `import java.util.*;`.

The middle key is 4 above the lowest one for major, and 3 for minor. The highest key is always 7 above the lowest.

`random.nextBoolean()` is `true` in half of the cases. Keep the answers in a list, and print it after `play()`. This method waits until the music is over.

</details>

<details>
<summary>The answer</summary>

```java
Random random = new Random();
List<String> answers = new ArrayList<>();
for (int i = 0; i < 10; i++) {
    int low = 55 + random.nextInt(12);
    boolean major = random.nextBoolean();
    sound.add(2, low, major ? low + 4 : low + 3, low + 7);
    sound.addRest(2);
    answers.add(major ? "bright" : "dark");
}
sound.play();
System.out.println(answers);
```

`major ? low + 4 : low + 3` means: if it is major, take `low + 4`, and if not, `low + 3`.

Was it hard? Try it again. Most people get better quickly.

</details>

## Step 3: or were you lucky?

Say you have 7 right. Do you hear the difference, or was it luck? Somebody who hears nothing can toss a coin, and also has a few right.

Let your program do that. Write a method `rightByLuck`, that tosses ten coins and counts how often the answer is right. Then do it for 100,000 people. How many of them have 9 or 10 right?

<details>
<summary>The answer</summary>

```java
static int rightByLuck(Random random) {
    int right = 0;
    for (int i = 0; i < 10; i++) {
        if (random.nextBoolean()) {
            right++;
        }
    }
    return right;
}
```

About 1,070 of the 100,000. That's only **1 in 93**. So if you have 9 or 10 right, you almost certainly hear it.

With 7 or more, you can't be so sure: about 1 in 6 people who guess have that too. Researchers do the same. They always ask first: could this be luck?

</details>

## Step 4: move the middle

So everything depends on the middle key. It can be in more places. Keep 60 and 67, and let the middle one go from 61 to 66. Which ones do you like?

<details>
<summary>The answer</summary>

| Middle key | Keys above the lowest | What many people hear |
|---|---|---|
| 61 | 1 | a clash |
| 62 | 2 | open, it is waiting for something |
| 63 | 3 | **minor**, dark |
| 64 | 4 | **major**, bright |
| 65 | 5 | open, it is waiting for something |
| 66 | 6 | a clash |

Look at the steps. Major is 4 and then 3. Minor is 3 and then 4. They are each other's mirror image!

</details>

## Step 5: a whole song

A song can be bright or dark too. For that, you change the scale. From each note to the next one, you take these steps:

- **Major:** 2, 2, 1, 2, 2, 2, 1
- **Minor:** 2, 1, 2, 2, 1, 2, 2

You can write a melody with numbers: 1 is the first note of the scale, 2 is the second one, and so on. This is *Frère Jacques*, an old French song:

| Play twice | Beats |
|---|---|
| 1 2 3 1 | 1 for each |
| 3 4 5 | 1, 1, and 2 for the last one |
| 5 6 5 4 3 1 | half a beat for the first four, 1 for the last two |

Make a type for a note of the melody:

```java
record Tone(int number, double beats) { }
```

Then write a method that makes a scale, and one that plays the melody in that scale. Play the song in major, and in minor.

<details>
<summary>Hint</summary>

Put the steps of the scale in an array, and give it to your method: `static List<Integer> scale(int start, int[] steps)`.

A list starts counting at 0. So note 1 of the scale is at place 0.

</details>

<details>
<summary>The answer</summary>

```java
static List<Integer> scale(int start, int[] steps) {
    List<Integer> scale = new ArrayList<>();
    int note = start;
    scale.add(note);
    for (int step : steps) {
        note = note + step;
        scale.add(note);
    }
    return scale;
}

static SimpleSound song(List<Integer> scale, double speed) {
    SimpleSound sound = new SimpleSound(Instrument.PIANO, speed);
    for (Tone tone : SONG) {
        sound.add(tone.beats(), scale.get(tone.number() - 1));
    }
    return sound;
}
```

`SONG` is the list with all 26 notes: `new Tone(1, 1), new Tone(2, 1), new Tone(3, 1)`, and so on.

</details>

The melody is the same, and so is the rhythm. But it feels like another song! How many of the 26 notes are different? Let your program count them.

<details>
<summary>The answer</summary>

Only **8** of the 26, so **fewer than 10**. Note 3 and note 6 of the scale are one key lower. Note 7 is lower too, but it's not in this song.

The composer Gustav Mahler used this song in minor in his first symphony. There it sounds like a slow, sad march.

</details>

## Step 6: is it only the notes?

Play the song in four ways: major and fast, major and slow, minor and fast, minor and slow. Use a speed of 160 for fast, and 70 for slow.

Don't tell anybody what you are testing. Let two other people listen, and ask after each one: happy or sad? What matters more, the scale or the speed?

<details>
<summary>The answer</summary>

Both matter. Most people find *major and fast* happy, and *minor and slow* sad. The other two are harder, because the scale says one thing and the speed says the other.

</details>

So why does one sound bright, and the other one dark?

<details>
<summary>The answer</summary>

- **What is different:** the middle key of the chord, and by only one step.
- **Why it feels different:** we partly learn that. Since you were a baby, you have heard minor with sad words and in dark scenes, and major with parties. Nobody knows for sure if there is another reason too.
- **It never works alone:** the speed, how loud it is, and the instrument matter too.

</details>

## How sure is this?

- **Exact:** one key is different in the chord, and 8 of the 26 notes are different in the song. The chances with the coins are exact too: 1 in 93 people has 9 or 10 right by luck.
- **From real sources:** children learn it. Researchers in Canada let children listen to music. Children of 5 only used the speed to say if it was happy or sad. Children from 6 to 8 also used major and minor.
- **From real sources:** maybe not everybody hears it. Researchers asked 170 people in Papua New Guinea which rows of chords made them happier. In every group, that was major more often, except in one: the group that knew the least Western music. The researchers write that they can't be sure if it is the same for all people.
- **Our choice:** the song, and the speeds 70 and 160.

**Left out:**

- Happy songs in minor. A lot of dance music is in minor.
- Loudness, high and low notes, and the instrument. They change the feeling too.

So you can trust what you count. What people feel is something that you can only ask, and not everybody will say the same.

## Extra challenges

**The end of the song.** The last line of Frère Jacques is 1, 5, 1, but this 5 is an octave lower: 12 keys down. Play it twice.

<details>
<summary>The answer</summary>

Take the note of the scale and subtract 12: `scale.get(4) - 12`. In major and in minor, these three notes are the same. So if you hear only this line, you can't tell if the song is bright or dark!

</details>

**A bright end.** Play four minor chords, but make the last one major. What happens?

<details>
<summary>The answer</summary>

It's as if somebody opens the curtains. In old church music, this happens so often that it has a name: a Picardy third.

</details>

**Your own scale.** Make another row of seven steps that are 12 keys together, such as 1, 2, 2, 2, 1, 2, 2. Play the song in it. Which word fits?

<details>
<summary>The answer</summary>

The row 1, 2, 2, 2, 1, 2, 2 is called Phrygian. You can hear it in flamenco. The first step is only one key. Many people find it even darker than minor.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The children:** Simone Dalla Bella and others, [A developmental study of the affective value of tempo and mode in music](https://doi.org/10.1016/s0010-0277(00)00136-0), 2001.
- **Papua New Guinea:** Eline Smit and others, [Emotional responses in Papua New Guinea show negligible evidence for a universal effect of major versus minor music](https://doi.org/10.1371/journal.pone.0269597), 2022.
- **The song:** Wikipedia tells you about [Frère Jacques](https://en.wikipedia.org/wiki/Fr%C3%A8re_Jacques), and how Mahler used it.

**Next:** [Three violins, one melody](../3_three_violins/three_violins.md)
