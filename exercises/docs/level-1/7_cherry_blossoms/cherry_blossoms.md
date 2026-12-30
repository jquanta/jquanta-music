# Cherry blossoms

**People in Japan have sung this song for more than a hundred years. It has only five different notes! How can that be a whole melody?**

![A twig with fourteen cherry blossoms, some high and some low, some big and some small. Below it, a piano with five pink keys](cherry_blossoms.svg)

- **Level:** 1, from about 13 years old
- **Music:** what makes a melody: which notes, how long, and in which order
- **Java:** almost nothing. You run a program, and change a few words in it
- **You get:** a program that works already, a machine that changes a tune, and a tune of your own

*Sakura* is the Japanese word for cherry blossoms. In spring, the trees are full of them, and soon after, they are gone. Nobody knows who made the song. It's one of the first pieces that you learn on the **koto**, a wooden instrument as long as a grown-up, with 13 strings.

After this page, you can hear what holds a melody together, in this song and in others. And you can make one yourself.

**Guess first:** If a part of a song comes back, you have to learn it only once. How much of this song does a singer have to learn: **all of it**, **a bit more than half**, or **less than a quarter**?

## Step 1: hear

Run `exercises/src/main/java/jquanta/music/exercises/level1/CherryBlossoms.java`. You hear a singer and a koto, for almost a minute. We don't have a voice or a koto, so a guitar plays both. There is nothing to look at. That's on purpose: close your eyes.

Write down what you think. You will need your paper later.

- Sing the first six notes. What do you notice?
- One part comes back right away. Can you raise a hand when it starts again?
- After about 40 seconds, the singer stops, and the koto goes on alone. Did the song sound finished there?

<details>
<summary>Hint</summary>

The first six notes are two times "sa-ku-ra". The part that comes back begins just as low as the first note, climbs a little, and then goes down, far down. In the second round, the koto plays it much higher.

</details>

## Step 2: see

Now a tool shows you what your ears missed. In your program, a line that starts with `//` does nothing. So put `//` before `play(SAKURA);`, and take it away before `showMap();`. Run it again.

This is a **map** of what the singer sings. Time goes from left to right, and high notes are at the top. A long stripe is a long note. A **bar** is a small piece of music, here 4 beats, and the numbers count the bars.

- On how many different heights do you see notes?
- Which part looks the same twice? In which bars?
- Look at the long notes only. Which height has just **one** long note, and where is it?

<details>
<summary>The answer</summary>

![The map of 14 bars, with stripes on seven heights. Bars 3 to 6 are orange, and bars 7 to 10 are orange too and look the same](cherry_blossoms_map.png)

- **Seven heights, but five names.** From low to high, they are B, C, E, F, A, B and C. The two at the top are the same as the two at the bottom, one **octave** higher. That's 12 keys on the piano. So there are five different notes: E, F, A, B and C.
- **Bars 3 to 6 come back in bars 7 to 10.** Let the map show it: take away the `//` before `map.markTune("Voice", 3, 6);`.
- **The E.** There are ten long notes, and nine of them are a B or an F. A long E comes only once: it's the very last note of the singer.

</details>

Now give every part a letter. The first two bars are **A**. The orange part is **B**, and when it comes back, it's B again. Which letters come after that? Write down the whole **plan**.

<details>
<summary>The answer</summary>

**A B B A C.** In bars 11 and 12, the beginning comes back. Only the last two bars are new. So the singer has to learn 8 bars, and sings 14. That's **a bit more than half**.

</details>

One more thing to see. Look at the five notes on a piano:

![Eight white keys, from E to E, with the black keys between them. The keys E, F, A, B and C are pink. E and F are next to each other, and B and C too](cherry_blossoms_keys.svg)

Two pairs are real neighbors: E and F, and B and C. There is no other key between them, not even a black one. Between the pairs, there are big gaps. Remember this for the next step.

## Step 3: change

A melody is a few notes, how long they are, and their order. Which one makes it *Sakura*? You can find out. Change one thing, and listen if it's still the same song.

Make this table on paper. Before you listen, write down what you think. Then give every version a number from 1 (never heard it before) to 10 (yes, that's *Sakura*!).

| Version | In the code | I think | I hear |
|---|---|---|---|
| The real one | `TUNE` | | 10 |
| Two other notes | `otherNotes` | | |
| All notes just as long | `sameLengths` | | |
| Another order | `mixedUp` | | |
| Backwards | `backwards` | | |

Take away the `//` for only **one** line at a time. Otherwise, you hear them all after each other.

What does every version do?

- **Two other notes:** every F becomes a G, and every C becomes a D. The rest stays the same.
- **All notes just as long:** every note lasts one beat.
- **Another order:** the computer mixes the notes, like cards. The rhythm stays the same. Every time you run it, you get another order.
- **Backwards:** from the last note to the first one.

And one more question: which version has another **mood**, but is still the same song?

<details>
<summary>Is there an answer?</summary>

There is no right number. But you can say what is still there in every version:

- **Two other notes:** the long and short notes, the order and the plan are all still there. Only the two pairs of neighbors are gone: E and G are not close together, and B and D aren't either. Japanese music uses both groups of five notes. Books often call the one with E, F, A, B and C *dark*, and the other one *bright*. Do you hear it like that?
- **All notes just as long:** the tune still goes up and down in the same way. But now you can't hear where a part ends.
- **Another order:** still the same five notes, and just as many of each. In the real tune, only 4 of the 49 moves from one note to the next one skip a height. If you mix it, you get about 24 of them. So the tune jumps around, and no part comes back.
- **Backwards:** the moves are still small, and there's still a part that comes back. But every move that went down now goes up.

Compare your numbers with somebody else. Where they differ, listen again together. What did the other one hear that you didn't?

</details>

## Step 4: make

Now you. Put `//` before the line that you ran last, and take it away before `new PieceMap(myTune()).show();`. Run it.

You hear part A with only the note E, and part B with only the note A. It's not a melody, it's a doorbell! Make it better.

You only change the text between the quotes. Every note is a letter, and `|` stands between two bars. Every bar has 4 beats.

| Sign | What it is |
|---|---|
| `E F A B` | Four notes of one beat |
| `A2` | A long note, of two beats |
| `A/` | A short note, of half a beat |
| `c` | A small letter: one octave higher |
| `B,` | With a comma: one octave lower |
| `z` | Silence, for one beat |

So this is the beginning of *Sakura*, and then a part that goes down:

```java
tune.addPart("A", "A A B2 | A A B2");
tune.addPart("B", "A B/A/ F2 | E C B,2");
```

Before you start, choose:

- Which part do you want people to remember? Give it two bars, not more.
- Which note do you keep for the end?
- What is your plan? `"AAAA"` is boring, and `"ABCDEF"` is hard to remember. What's in between?

Is there a wrong note in it, or a bar that is too long? Then the program tells you in which part.

Look at your map after every change. Then play it for somebody who doesn't know it, two times. Can they sing or hum a bit of it? Then it's a melody!

<details>
<summary>Hint</summary>

Start with two bars that you can sing yourself. Take small steps: from a note to the one next to it. Then one jump. Put a long note at the end of a part, so your singer can breathe.

</details>

<details>
<summary>One way to do it</summary>

```java
tune.addPart("A", "E E/F/ A2 | B A/F/ E2");
tune.addPart("B", "c B A B | A/F/ E C2");
tune.addPart("C", "F E/C/ B,2 | E4");
tune.setPlan("AABAC");
```

![The map of this tune: 10 bars. The first two bars look like a hill, and they come three times](cherry_blossoms_mine.png)

Part A is a small hill: up, and down again. You hear it three times. Part B starts high, so you notice that it's new. And the longest note is the last one. Yours can be very different. If somebody can hum it, it works.

</details>

One more thing. Choose a song that you like, and listen to the melody only. Which part comes back? Write down its plan with letters. And where are the long notes?

So how can five notes be a whole melody?

<details>
<summary>The answer</summary>

- **The notes give the mood.** Two pairs of close neighbors, with big gaps between them. Change two of the five, and it sounds different.
- **Long and short.** On a long note, the tune can rest. So you hear where a part ends.
- **The order.** Mostly small steps, and only a few jumps, so you can sing it.
- **Parts that come back.** You know them already, so you can remember the song.

So a melody isn't about how many notes you have. It's about what you do with them.

</details>

## How sure is this?

- **Exact:** what you count in the notes: five different ones, the long ones, the parts that come back, and the small steps.
- **By chance:** the version with another order. It's new every time. The 24 moves that skip a height are an average.
- **From real sources:** the notes. We took them from a Japanese book of 1888, and compared them with a modern score. Bars 1 to 12 are the same in both. In bars 13 and 14, the rhythm is a bit different, and we followed the old book.
- **From real sources:** the song isn't as old as people often say. It comes from the city, from the time before 1868. The words in the book aren't the same as the ones that most children learn now. Those are from 1941.
- **Our choice:** how fast it goes. The book doesn't say that.
- **Your own ears:** which version is still *Sakura*. You knew the real one already. Somebody who grew up with this song can hear it very differently.

**Left out:**

- Why *dark* and *bright* sound like that. You find these words in books, but you can't measure them. Maybe we learn it from the songs around us. In [Bright or dark?](../2_bright_or_dark/bright_or_dark.md), you do a test about that.
- Why the long E comes last. We only counted. Maybe the maker did it on purpose, and maybe it just felt right.
- The words of the song, the voice, and the sound of a real koto.

So the plan of the song is sure. What makes it *Sakura* for you, only you can say.

## Extra challenges

**The visitor.** The koto has the same five notes. But once, it plays another one! Write `new PieceMap(SAKURA).show();` and listen. Can you find it?

<details>
<summary>The answer</summary>

It's in bar 13, the first note, where the singer is silent. It's a D. In the book, none of the 13 strings is tuned to a D. But a koto player can push a string down with the left hand, and then it sounds higher. So a C can become a D.

</details>

**Only black keys.** Run `play(Remix.otherNotes(TUNE, "E F A B C", "Eb Gb Ab Bb Db"));`. All five notes are black keys now. You have heard this version before. When?

<details>
<summary>The answer</summary>

It's the version with two other notes, one key lower. So if you play only on the black keys of a piano, you always have five notes of the bright kind.

</details>

**Another end.** Can you write *Sakura* with `addPart` and `setPlan`? You have the beginning already. Then change only the last note into an F, and listen. Does the song still sound finished?

<details>
<summary>The answer</summary>

This is *Sakura*. For the other end, make the last `E2` an `F2`.

```java
tune.addPart("A", "A A B2 | A A B2");
tune.addPart("B", "A B c B | A B/A/ F2 | E C E F | E E/C/ B,2");
tune.addPart("C", "z E F2 | B/A/ F E2");
tune.setPlan("ABBAC");
```

Now the last long note is an F, just like in the middle of the song. Do you want one more note after it?

</details>

**The other five notes.** Make your own tune again with `tune.setNotes("E G A B D");`. Does it have another mood?

<details>
<summary>The answer</summary>

They are the same kind as the five notes of the solo in [Twelve bars](../5_twelve_bars/twelve_bars.md): the steps between them are just as big. So your tune can sound a bit like the blues.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The notes:** [Collection of Japanese Koto Music](https://dl.ndl.go.jp/pid/857651/1/22), a book of 1888, in the National Diet Library of Japan. It's the second song.
- **The song, its age and its plan:** Wikipedia, [Sakura Sakura](https://en.wikipedia.org/wiki/Sakura_Sakura).
- **Dark and bright:** Wikipedia, [Yo scale](https://en.wikipedia.org/wiki/Yo_scale).
- **The koto:** Wikipedia, [Koto](https://en.wikipedia.org/wiki/Koto_(instrument)). How you push a string down: [Koto's technique](https://kawai-samisen-koto-en.blogspot.com/2024/02/blog-post.html).

**Next:** [The chord that wants to go home](../../level-2/1_going_home/going_home.md)
