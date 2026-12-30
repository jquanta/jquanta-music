# Four chords

**Many pop songs use the same four chords, again and again. Why do these four sound so good together?**

![Four puzzle pieces that fit together. Each one has three notes on it. Below them lie three loose pieces that have another shape](four_chords.svg)

- **Level:** 1, from about 13 years old
- **Music:** chords, and why some of them belong together
- **Java:** almost nothing. You run a program, and change a few words in it
- **You get:** a program that works already, with two rows of chords, a wheel with 36 chords, and a song that is still boring

*Let It Be* by the Beatles starts with these four chords. *With or Without You* by U2 repeats them for almost the whole song. There are many more, in all kinds of styles.

A **chord** is a few notes that sound together. On a piano, you can choose from thousands of chords. So why these four?

You don't have to play an instrument, or read music. After this page, you can hear if chords belong together, and you can make a row of your own.

**Guess first:** What makes these four sound good together? Is it because they are **exactly these four chords**, because of **their order**, or because they **share a small group of notes**?

## Step 1: hear

Run `exercises/src/main/java/jquanta/music/exercises/level1/FourChords.java`. Is that new for you? [Getting started](https://jquanta.dev/docs/getting_started.html) shows you how. Turn your sound on!

You hear two rows of four chords, first A and then B. Each row comes twice. One of them is in many songs. For the other one, a computer chose four chords at random. There is nothing to look at. That's on purpose: close your eyes.

Write down what you think. You will need your paper later.

- Which row is in many songs?
- How do you hear that? Try to find words for the *other* row too.
- In row B, one chord is of another kind than the other three. Which one?

Is it hard to say? Then listen again. That's allowed. And try to sing along: with which row is that easier?

<details>
<summary>Hint</summary>

For the last question, listen for one chord that sounds a bit darker.

</details>

## Step 2: see

Now a tool shows you what your ears missed. In your program, a line that starts with `//` does nothing. So put `//` before the four lines below *Step 1*, and take it away before the two lines below *Step 2*. Run it again.

You get a window for each row. They don't play at the same time: the second one waits for the first one.

- **On the left is a wheel** with 36 chords. The letter is the name of a chord. The orange chord sounds now, and the red line shows the way.
- **On the right are the notes.** Time goes from left to right, and the piano stands on its side. Every color is one **voice**, as if four people sing together.

Look and listen at the same time. *Play again* starts a row once more.

- How does the red line go in row A? And in row B?
- Some chords on the wheel are blue. How many of them does each row use?
- Look at the piano. Which row uses black keys?
- Which voices move more smoothly, those of row A or of row B?

<details>
<summary>The answer</summary>

![Row A: D, F sharp, C, A. On the wheel, the red line jumps from one side to the other. Only C is blue. On the right, there are notes on black keys](four_chords_random.png)

![Row B: C, G, Am, F. On the wheel, the red line stays at the top, and all four chords are blue. On the right, all notes are on white keys](four_chords_wheel.png)

- **Row B is the one of all those songs.** Its chords are neighbors on the wheel. In row A, the line jumps from one side to the other.
- **All four chords of row B are blue.** Of row A, only C is.
- **Row B has only white keys.** Row A also needs three of the black ones.
- **Smooth steps don't make the difference.** Java chooses the notes, so that everybody moves as little as possible. From the first chord to the fourth, the upper three voices move 11 keys together in row A, and 9 in row B. That's almost the same!

</details>

So what are those blue chords? Take the seven white keys: C, D, E, F, G, A and B. Such a group of notes is called a **scale**. The blue chords are all the simple chords that you can make with *only these seven notes*. There are seven of them. Here, we call them a **family**.

Now look at the names. Am has a small *m*, and C, G and F don't. That *m* means **minor**. Many people say that a minor chord sounds darker. The other three are **major**.

Look at your paper again. Was Am your darker chord? And which words did you write for row A?

## Step 3: change

Row B has a few things that row A doesn't have: this order, this family, these notes. But which one makes it fit? You can find out. Change one thing, and listen if the four still belong together.

Put `//` before the lines of step 2, and take it away before `row("C G Am F").show();`. You only change the text between the quotes. Run it after every change.

Make this table on paper. Before you listen, write down your guess. Then give the row a number from 1 (four pieces of four songs) to 10 (they belong together).

| What you change | The row | My guess | My number |
|---|---|---|---|
| Nothing | `C G Am F` | | |
| Start somewhere else | `Am F C G` | | |
| Another one of the family | `C G Em F` | | |
| One key: A instead of Am | `C G A F` | | |
| A stranger from the other side | `C G F# F` | | |
| Everything 2 keys higher | `D A Bm G` | | |

Always start from `C G Am F` again. Otherwise, you don't know what did it.

And use your mouse: **click a chord** on the wheel, and you hear it. Click a few blue ones, one after another. Then click a gray one.

<details>
<summary>Is there an answer?</summary>

There is no right number. But you can say what is still there in every row:

- **Start somewhere else:** the same four chords, and the same circle. Many songs start here.
- **Another one of the family:** all four are still blue, and all notes are on white keys.
- **One key:** A and Am are the same chord, except for one note, and that one moves by only one key. But now it's a black key, and the chord is gray.
- **A stranger:** F♯ is right across from C on the wheel. All three of its notes are black keys.
- **Everything 2 keys higher:** three of the four are gray! But does it sound wrong?

Compare your numbers with somebody else. Where they differ, listen again together. What did the other one hear that you didn't?

</details>

The last one is strange. D, A, Bm and G are gray for the most part, and they still belong together. Do you know why? Look at the wheel: how do these four lie?

<details>
<summary>The answer</summary>

They are neighbors too, just like C, G, Am and F. Only the whole group has moved. It's another family!

Change `FAMILY` in your program: write `PitchClass.D` instead of `PitchClass.C`. Now the family of D is blue, and all four fit again.

So these chords aren't special because they are C, G, Am and F. They are special because of how they fit *together*. A singer with a high voice can ask for the same song in another family. Musicians call that another **key**.

That's what the Roman numbers on the wheel are for. They say which place a chord has in its family. In every family, these four are **I V vi IV**: number 1, 5, 6 and 4. The small letters are for minor.

</details>

## Step 4: make

Now you. Put `//` before the line of step 3, take it away before `mySong().show();`, and look for `mySong` at the bottom of the file. Is `FAMILY` still D? Then make it C again.

Run it. You hear the same chord sixteen times. It fits, but it's a bit boring! Change the text `"C C C C"` into a row of your own.

Before you start, choose:

- **How do you begin?** Click a few chords on the wheel, and take one that you like.
- **How do you end?** Your row comes four times. Does the last chord lead back to the first one?
- **Who belongs to it?** Only the family? Or do you invite one stranger, on purpose?

You can also choose how it sounds:

- **Another speed:** the 100 is the number of beats per minute. Try 70 or 140.
- **Another instrument:** `Instrument.GUITAR` or `Instrument.STRINGS`.
- **One note after another:** write this instead of the line with `song.add`, and put `import jquanta.music.Arpeggio;` at the top of your file:

  ```java
  song.addArpeggio(4, Chord.named(name),
          Arpeggio.UP_AND_DOWN);
  ```

Then let somebody listen who doesn't know your plan. Let them raise a hand when they hear a stranger. Is it where you put it? And if there is no stranger, does the hand stay down?

<details>
<summary>Hint</summary>

Start with only blue chords. That always gives you a row from one family. Then change one chord, and listen what it does.

No idea for a stranger? Take a blue chord with an *m*, and leave out the *m*.

</details>

<details>
<summary>One way to do it</summary>

```java
String chords = "Am F C E";
```

![The wheel with Am, F, C and E. The first three are blue neighbors. For E, the red line goes to a gray chord on the right](four_chords_mine.png)

We start with the dark one, and keep the stranger for the end. The family has Em, but we took E. Only one note is different: a G♯, a black key. Listen how it leads back to Am. Why that works, you find out in [The chord that wants to go home](../../level-2/1_going_home/going_home.md).

Yours can be very different. If your listener raised a hand at the right chord, it works.

</details>

One more thing. Choose a song that you like, and search for its name with the word *chords*. Type its chords in `row`. How many are blue? If most of them are gray, look where they lie on the wheel, and change `FAMILY`. Is there a stranger, and do you hear it in the song?

Does Java not know a chord, such as *G/B*? Then leave out the slash and what comes after it.

So why do these four sound good together?

<details>
<summary>The answer</summary>

- **They share a small group of notes.** They are one family: all their notes come from the same seven. Together they use all seven, and no others. On the wheel, they are neighbors.
- **They are not all the same.** Three are major, and one is minor.
- **You know them.** You have probably heard them in a lot of songs.

It's *not* because they are exactly C, G, Am and F: in another family, it works just as well. And their order isn't the only good one.

Was your guess right?

</details>

## How sure is this?

- **Exact:** which notes are in each chord, and which chords are in one family. If a computer chooses four chords by chance, they fit in one family only about 1 in 27 times. You can count that yourself in [Build the four chords yourself](build_the_chords.md).
- **From real sources:** two researchers looked at 100 famous rock songs, from the 1950s to the 1990s. About 79 of every 100 chords started at note 1, 4, 5 or 6 of the scale. So these four chords really are popular, but not always in this order.
- **From real sources:** a part of our taste is learned. Researchers played chords to the Tsimane', a people in the Amazon rainforest who hardly heard any Western music. They liked chords that sound harsh to many of us just as much as the smooth ones.
- **Our choice:** row A. We took a random row that doesn't fit in one family. Another random row can sound better, or worse.

**Left out:**

- Chords with more than three different notes. Many songs use them.
- Other scales. There is wonderful music with other scales, with more notes, or without any chords.

So you can be sure that the four chords use the same seven notes. That they are beautiful is not a fact. People decide that.

## Extra challenges

**Dice.** Write the numbers 1 to 6 next to C, Dm, Em, F, G and Am. Throw a die four times, and play that row. Does it sound good? What does that tell you about the four chords?

<details>
<summary>The answer</summary>

All of them are from one family, whatever you throw. So the family does a large part of the work.

There are 6 × 6 × 6 × 6 = 1,296 rows that you can throw, and C, G, Am, F is only one of them. It's a good one, but not the only good one.

</details>

**All dark.** Make a row with only minor chords from the family. Does it still sound like a pop song?

<details>
<summary>The answer</summary>

There are three: Dm, Em and Am. Then change one of your four chords into a major one from the family, and listen again. Where does it help most: at the start, in the middle or at the end? Only your ears can tell.

</details>

**A song has two parts.** Make a second row for the chorus. How do you let people hear that something new begins?

<details>
<summary>The answer</summary>

You can start with another chord, use the stranger only there, or take another instrument. Change one thing first. Often, that is enough.

</details>

**Build it yourself.** Do you like to program? In [Build the four chords yourself](build_the_chords.md), you start with the keys of a piano, and make the scale and the chords with your own code.

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The songs:** Wikipedia has [a long list of songs](https://en.wikipedia.org/wiki/I%E2%80%93V%E2%80%93vi%E2%80%93IV_progression) with these four chords.
- **The 100 rock songs:** Trevor de Clercq and David Temperley, [A corpus analysis of rock harmony](https://doi.org/10.1017/S026114301000067X), 2011.
- **The Tsimane':** Josh McDermott and others, [Indifference to dissonance in native Amazonians](https://pubmed.ncbi.nlm.nih.gov/27409816/), 2016.

**Next:** [Bright or dark?](../2_bright_or_dark/bright_or_dark.md)
