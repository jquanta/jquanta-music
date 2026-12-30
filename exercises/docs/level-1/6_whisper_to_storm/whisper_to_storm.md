# From a whisper to a storm

**It starts with a few low strings, very softly. Two minutes later, a whole orchestra thunders. But the tune is still the same! How does Beethoven do that?**

![A sound wave starts almost flat and grows into a storm. Below it, the tune is the same four times. Four empty boxes ask: what grows?](whisper_to_storm.svg)

- **Level:** 1, from about 13 years old
- **Music:** voices that join one by one, loud and soft, how music gets exciting
- **Java:** almost nothing. You run a program, and change a few words in it
- **You get:** a program that works already, with a map of the whole piece, and a small orchestra for your own storm

On December 8, 1813, there was a concert in Vienna for wounded soldiers. Ludwig van Beethoven conducted his new symphony, his seventh, although he could hardly hear anymore. A **symphony** is a long piece for an orchestra, in a few parts. After the second part, the *Allegretto*, the audience wanted to hear it again. Right away!

Maybe you know it too. In the film *The King's Speech*, you hear it while the king gives his big speech on the radio.

After this page, you can hear how music grows, in this piece and in others. And you can do it yourself.

**Guess first:** You will hear the first two and a half minutes. They start very softly. How long does Beethoven wait before the music gets louder: **about 10 seconds**, **half of the time**, or **almost until the end**?

## Step 1: hear

Run `exercises/src/main/java/jquanta/music/exercises/level1/WhisperToStorm.java`. You hear two and a half minutes of the Allegretto. There is nothing to look at. That's on purpose: close your eyes.

Write down what you think. You will need your paper later.

- What stays the same, from the start to the end?
- What changes? Try to find **four** things.
- When does the storm begin?

Is it hard to find four? Then listen again. That's allowed.

<details>
<summary>Hint</summary>

"It gets louder" is one. For the others, ask: who plays? What do they play? And is it high or low?

</details>

## Step 2: see

Now a tool shows you what your ears missed. In your program, a line that starts with `//` does nothing. So put `//` before the line below *Step 1*, and take it away before `showMap();`. Run it again.

This is a **map** of the piece. Time goes from left to right. What one group of the orchestra plays is called a **voice**, and every voice has its own row. A **bar** is a small piece of music, here 2 beats, and the numbers count the bars. The strips at the bottom show how many notes there are in each bar, and how loud they are.

Look and listen at the same time. Click in the map to jump to another place.

- Which voices play at the start, and who comes last? Does anybody ever stop?
- Where does the number of notes jump up?
- Where does it get louder? And is there a place where it gets *softer*?

<details>
<summary>The answer</summary>

- **Three voices start:** the viola and the cellos. Violin 2 joins in bar 25, violin 1 in bar 49, and the wind instruments in bar 65. Nobody who has started ever stops.
- **In bar 73, the notes jump up.** The first 8 bars have 64 notes together. The 8 bars from bar 73 have 221! Here, the storm begins, after almost two minutes.
- **He waits.** For 48 bars, it stays soft. That's **half of the time**! In bars 17 and 41, it even gets *softer*. Only from bar 49, it gets louder and louder, until bar 73.

The letters *pp* mean very soft, and *ff* very loud. Musicians write them below the notes. They are short for Italian words: *pianissimo* and *fortissimo*.

</details>

But where is the tune? The viola has it first, in bars 1 to 24. It's almost nothing: the first 12 notes are all the same key! Say the rhythm aloud: *daaa da da daaa daaa*.

Follow it with your finger over the map. Where does it go in bar 25? And after that?

Then let the map show it. Take away the `//` before `map.markTune("Viola", 1, 24);` and run it. Everybody who plays that tune turns orange. Were you right? Now switch on *Sort by height*. What do you see?

<details>
<summary>The answer</summary>

![The map of 96 bars, with a row for each of seven voices. The orange tune is in the viola first, and goes up one row every 24 bars, until the wind instruments have it. Below it, the notes get more and more, and the line for loudness goes up from bar 49](whisper_to_storm_map.png)

The tune climbs up like stairs: viola, violin 2, violin 1, wind instruments. And the group that gives the tune away gets something new to play. Look at the blue notes: first long ones, and then more and more short ones.

![The same notes, sorted from low to high. The orange tune goes up in three steps, and in the last round it is there four times, one above the other](whisper_to_storm_height.png)

Sorted by height, you see something else. In every round, the tune is higher: exactly one **octave**, which is twelve keys. In the last round, it sounds in four octaves at the same time.

</details>

Look at your paper again. Which of the four things did you hear, and which did you only see?

## Step 3: change

Four things grow: **how many voices, how many notes, how high, and how loud**. But which one makes the storm? You can find out. Take one thing away, and listen if the storm is still there.

Make this table on paper. Before you listen, write down what you think. Then start a bit before the storm, at bar 57, and give the storm a number from 1 (a nice breeze) to 10 (hide under the table).

| Version | What you do | I think | My number |
|---|---|---|---|
| The real one | Nothing | | |
| Just as loud all the time | Switch off *Loud and soft* | | |
| Only the tune | Choose *Only the orange notes* | | |
| No tune | Choose *Without the orange notes* | | |
| No wind instruments | Click *High winds* and *Low winds* | | |
| No waiting | Jump to bar 73 right away | | |

Change only **one** thing at a time, and put it back before the next one. Otherwise, you don't know what did it.

<details>
<summary>Is there an answer?</summary>

There is no right number. But you can say what is still there in every version:

- **Just as loud all the time:** the voices, the notes and the height still grow. So if you still hear a storm, it's not only about loud.
- **Only the tune:** it gets higher and louder. But there's nobody around it.
- **No tune:** most of the short, fast notes are still there. But what do you hold on to?
- **No wind instruments:** you miss the last ones who join, and with them the tune.
- **No waiting:** all the notes of the storm are there. Only the two minutes before it are missing.

Compare your numbers with somebody else. Where they differ, listen again together. What did the other one hear that you didn't?

</details>

## Step 4: make

Now you. Put `//` before `showMap();` and take it away before `new PieceMap(myStorm()).show();`. Run it.

You hear four chords, five times. All five voices play all the time, and always just as loud. It's not a storm, and not a whisper either. It's a bit boring! Make it grow.

You only change the text between the quotes. Every sign is one **round** of four chords:

| Sign | What the voice does |
|---|---|
| `.` | Nothing |
| `x` | Plays the rhythm |
| `-` | Plays one long note for each chord |
| `*` | Plays fast notes, up and down |

So this viola waits for one round, plays the rhythm twice, and then goes fast:

```java
storm.addVoice("Viola",    ".xx**");
```

And in `setLoudness`, every round has its own letters: `"pp"`, `"p"`, `"mp"`, `"mf"`, `"f"` or `"ff"`.

Before you start, choose:

- What do your listeners hear first?
- What do you keep for the end?
- How long do they have to wait?

Look at your map after every change. Then let somebody listen who doesn't know your plan. Let them raise a hand when the storm begins. Is it where you wanted it?

<details>
<summary>Hint</summary>

Give every voice another start. Look at the stairs of Beethoven. Then let a voice that has played for a while do something new.

Longer music? Give all voices one more sign, and add one more loudness.

</details>

<details>
<summary>One way to do it</summary>

```java
storm.setLoudness("p", "pp", "p", "f", "ff");
storm.addVoice("Cello",    "xxxxx");
storm.addVoice("Viola",    ".xx**");
storm.addVoice("Violin 2", "..-**");
storm.addVoice("Violin 1", "...x*");
storm.addVoice("Flute",    "....x");
```

![The map of this piece. The five voices join one by one, like stairs. The bars for the number of notes grow with every round, and the loudness first goes down a bit, and then up](whisper_to_storm_mine.png)

We took the wait from Beethoven: in round 2, it gets softer first. And the flute only comes in the last round. Yours can be very different. If your listener raised a hand, it works.

</details>

One more thing. Choose a song that you like and that gets bigger and bigger. Listen to it once more. Which of the four things does it use? And does it wait?

So how can the same tune grow from a whisper to a storm?

<details>
<summary>The answer</summary>

- **More voices.** They join one by one, and nobody stops.
- **More notes.** The group that gives the tune away gets something faster to play.
- **Higher.** In every round, the tune is an octave higher.
- **Louder.** But only after a long wait.

And the tune itself? It stays the same. So you always know where you are, and you can hear everything around it change.

</details>

Do you want to hear a real orchestra? These links go to YouTube:

- [The London Philharmonic Orchestra plays the Allegretto](https://www.youtube.com/watch?v=AjtiL4lmojc)
- [With colored shapes that move along](https://www.youtube.com/watch?v=ffYKCNY6kUk), another kind of map

## How sure is this?

- **Exact:** how many voices and notes there are in each bar, how high they are, and where Beethoven's letters for soft and loud stand.
- **From real sources:** the notes. We compared a copy that somebody typed with a printed book of 1863, note by note. In four places, they were different, and we followed the book.
- **Our choice:** the numbers behind the letters. How loud *ff* really is, the players and the conductor decide.
- **Our choice:** one sound for all. Our program plays everything with strings. In a real orchestra, a flute sounds very different from a cello, and you hear much better who joins.
- **Your own ears:** what makes it exciting. Somebody else can hear it differently. And after the third time, you know what comes, so you don't listen like the first time anymore.

**Left out:**

- Two trumpets and the kettledrums. In the storm, they play along on some of the beats.
- The double basses. They play the same as the lowest cellos, one octave lower.
- A few tiny, quick notes just before other notes.
- The rest of the Allegretto. It lasts 7 to 10 minutes, and there is a second melody in it, a sweet one. We also skipped the first two bars, with one long chord.

So you can trust the map. Your numbers in step 3 are an experiment with only a few listeners.

## Extra challenges

**Backwards.** Turn your storm around: start with everything, and end with a whisper. Does it still tell a story?

<details>
<summary>The answer</summary>

Read every plan from right to left. It can sound like somebody who walks away, or like a storm that is over. What does your listener think of?

</details>

**Two against three.** In the storm, violin 2 divides a beat into two, and cello 1 divides it into three. In [Two hands that disagree](../4_two_hands/two_hands.md), you tapped that yourself. Add these lines before `map.show();`. Can you hear it?

```java
map.playOnly("Violin 2", "Cello 1");
map.startAtBar(73);
```

<details>
<summary>The answer</summary>

It's hard to hear who does what. It sounds restless, and that's just what a storm needs.

</details>

**Another map.** Make a map of a piece by Bach: write `Pieces.get("classical/bach/prelude_in_c")` instead of [`ALLEGRETTO`](https://github.com/jquanta/jquanta-music/blob/master/lib/src/main/resources/jquanta/music/pieces/classical/beethoven/symphony_7_allegretto.abc), and leave out `markTune`. Which of the four things grow here?

<details>
<summary>The answer</summary>

None of them! Every bar has 16 notes, until the last one. All voices play from the start, and Bach wrote nothing about loud and soft. So does it stay the same all the time? Listen once more. What Bach does change, you find out in [One pattern, a whole piece](../../level-2/4_one_pattern/one_pattern.md).

</details>

**Build it yourself.** Do you like to program? In [Build the storm yourself](build_the_storm.md), you write the methods that play the tune, count the notes and make it louder.

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The notes:** the printed book of 1863, on [IMSLP](https://imslp.org/wiki/Symphony_No.7,_Op.92_(Beethoven,_Ludwig_van)), a library of free scores, and the typed copy of [Mutopia](https://www.mutopiaproject.org/cgibin/make-table.cgi?searchingfor=beethoven+op.+92).
- **The first concert, and how long it lasts:** Wikipedia, [Symphony No. 7](https://en.wikipedia.org/wiki/Symphony_No._7_(Beethoven)).
- **The film:** Wikipedia, [The King's Speech (soundtrack)](https://en.wikipedia.org/wiki/The_King%27s_Speech_(soundtrack)).

**Next:** [Cherry blossoms](../7_cherry_blossoms/cherry_blossoms.md)
