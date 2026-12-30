# The song machine

**Can a computer invent a folk song?**

![Eight small cards with old songs, and an arrow from them to a box called Song machine. An arrow goes from the box to a row of notes. The last note is a question mark](song_machine.svg)

- **Level:** 3, from about 17 years old
- **Music:** melodies, how songs move, songs with a plan
- **Java:** maps with lists as keys, records, chance, a program that learns from examples
- **You get:** eight songs, an almost empty file, and fewer hints

Nobody knows who made most folk songs. People heard them, sang them, changed them a little, and gave them to their children. So maybe there is something in them that you can learn just by listening.

Let's find out with a machine that knows nothing about music. It only looks at old songs, and counts: which note comes after which? Then it makes a new song, note by note, by chance.

**Guess first:** The machine looks back at the last notes before it chooses the next one. When does it make the best *new* songs: if it remembers **only the last note**, **a few notes**, or **the last eight notes**?

## Step 1: the songs

Work in `exercises/src/main/java/jquanta/music/exercises/level3/SongMachine.java`. The songs are already there, as [`SONGS`](https://github.com/jquanta/jquanta-music/blob/master/exercises/src/main/java/jquanta/music/exercises/level3/SongMachine.java#L13-L15). There are eight of them, such as *Twinkle, Twinkle, Little Star*, *Frère Jacques* and *Auld Lang Syne*.

They are in different keys, and then you can't compare them. Move every song so that its home note becomes 60, the C in the middle of the piano. If a rest comes after a note, count it as a part of that note.

How many notes are there together? How many different piano keys do they use? And which three keys are used the most?

<details>
<summary>Hint</summary>

`song.key().tonic().semitonesAboveC()` tells you how far the home note is above C. That's how far the whole song has to go down.

A record is useful here:

```java
record Sung(int key, double beats) {
}
```

</details>

<details>
<summary>The answer</summary>

There are **394** notes, but only **12** different keys, from 52 to 72. The three that are used the most are 60, 64 and 62: C, E and D. Together, they are 240 of the 394 notes.

*Twinkle* now begins with 60, 60, 67, 67, 69, 69, 67. Seven of the eight songs end on 60, the home note. Only our version of *Lightly Row* doesn't.

</details>

## Step 2: what comes next?

Take all places in the songs where the key is 60. Which key comes after it, and how often? The song can also end there, so count that too.

Then do the same for every other key. Which kind of `Map` do you need?

<details>
<summary>The answer</summary>

| After 60 comes | How often |
|---|---|
| 60, the same key | 34 |
| 62 | 22 |
| 64 | 13 |
| 57 | 9 |
| the end of the song | 7 |
| 59 | 4 |
| 67 | 4 |
| 55 | 3 |
| 69 | 1 |

Most of the time, a song stays on the same key or goes to one nearby. Big jumps are rare. You can see that without knowing anything about music.

</details>

## Step 3: a machine without a memory

Now turn it around. Start with a key that is the first note of one of the songs. Choose the next key by chance, but fair: after 60, the key 62 has a chance of 22 in 97. Go on until the machine chooses the end.

Play what you get, with half a beat for every note. Do this a few times. What do you think of it?

<details>
<summary>Hint</summary>

You don't have to calculate any chances. For every key, keep a list of *everything* that came after it, also if it's the same key again and again. After 60, the number 62 is in that list 22 times. Take a random one from the list, and the chances are right.

Use a number that isn't a piano key for the end of a song, such as 0.

</details>

<details>
<summary>The answer</summary>

Every step sounds normal, because it comes from a real song. But the melody goes nowhere. It wanders around, and then it suddenly stops. Sometimes that's after a few notes, and sometimes after hundreds.

The machine only knows the last note. It's like somebody who talks and has already forgotten how the sentence began.

</details>

## Step 4: a memory

Give your machine a memory. Now it looks at the last *two* notes: what came after 60 and then 62? Write it so that you can choose how many notes it looks back, from 1 to 8.

Listen to melodies with 2, 4 and 8 notes. And calculate two things for each number:

1. In how many of all places in the songs does the machine have a choice? If only one key ever came next, it has none.
2. How large is the chance that it sings one of the eight old songs, from the first note to the last?

What do you think the second one is for eight notes? Then make a chart.

<details>
<summary>Hint</summary>

Use a `List<Integer>` as the key of your map: the last few notes. At the beginning of a song the list is shorter, and for the first note it's empty. So the machine learns how a song begins, without any extra work.

For the chance of one old song, go through its notes. At each one, take the part of the list that is the right note. Multiply all those parts.

</details>

<details>
<summary>The answer</summary>

```java
static Map<List<Integer>, List<Integer>> learn(
        List<List<Integer>> songs, int back) {
    Map<List<Integer>, List<Integer>> learned = new HashMap<>();
    for (List<Integer> song : songs) {
        for (int i = 0; i <= song.size(); i++) {
            int next = i < song.size() ? song.get(i) : END;
            List<Integer> before = last(song.subList(0, i), back);
            learned.computeIfAbsent(before, k -> new ArrayList<>())
                    .add(next);
        }
    }
    return learned;
}
```

![A chart with two lines. The first one, how often the machine can choose, goes down from 100% to 9%. The second one, the chance of an old song, stays at 0% up to four notes, and then goes up to 39%](song_machine_chart.png)

| It looks back | It can choose | It sings an old song |
|---|---|---|
| 1 note | 100% | 0% |
| 2 notes | 91% | 0% |
| 3 notes | 71% | 0% |
| 4 notes | 40% | 0% |
| 5 notes | 25% | 1% |
| 6 notes | 16% | 10% |
| 7 notes | 11% | 31% |
| 8 notes | 9% | 39% |

With a short memory, it's new but it wanders. With a long memory, it sounds like a real song, because it *is* one! The machine doesn't get better at inventing. It gets better at copying.

The best place is somewhere in the middle: **a few notes**. And that isn't perfect either. With more songs, you could look back further before it starts to copy.

</details>

## Step 5: rhythm, and a strict judge

Until now, all notes were equally long. Let the machine learn the length as well: what comes next is a key *and* its number of beats.

There is a problem. A song has strong and weak beats, and a long note in the wrong place sounds strange. So the machine also has to know *where* it is. Take the last two keys, and the place in a group of 2 beats: from 0 up to 2.

Then add a judge. It throws away every song, unless it has exactly 32 beats and ends on 60. How many songs does the machine have to invent before the judge likes one?

<details>
<summary>Hint</summary>

What the machine knows can be a record, and a record can be the key of a map:

```java
record Situation(List<Integer> lastKeys, double place) {
}
```

Some songs begin with an upbeat: a few notes before the first bar. `song.upbeat()` tells you how many beats. Such a song starts at a beat that is *less* than 0. In Java, `-1.0 % 2` is `-1.0`, so add 2 and use `%` again.

</details>

<details>
<summary>The answer</summary>

```java
static List<Sung> goodSong(Random random) {
    var learned = learnRhythm(2);
    while (true) {
        Piece any = SONGS.get(random.nextInt(SONGS.size()));
        List<Sung> song = inventWithRhythm(
                learned, 2, any.upbeat(), random);
        if (beats(song) == 32
                && song.getLast().key() == HOME) {
            return song;
        }
    }
}
```

The judge likes about **9 songs in 1,000**. For you that's a lot of bad songs, but Java finds a good one in the blink of an eye.

Now the rhythm fits the beat, and every song comes home at the end. Two simple rules did that. The machine still doesn't know what it's doing.

</details>

So can a computer invent a folk song?

<details>
<summary>The answer</summary>

It can make a melody that nobody has sung before, and parts of it sound like a folk song. But look at who did what:

- **The songs** came from people. Without them, the machine has nothing to say.
- **The machine** put small pieces of them in a new order, by chance.
- **You** chose how far it looks back, you made the rules for the judge, and you decide which song is worth keeping.

And it misses something. A real song has a plan. *Twinkle* goes away, and comes back to its first line. Our machine never knows that it's in the middle of a song. You can help it with that in the extra challenges.

Is that inventing? People don't agree about it, also not about much larger machines. What do you think?

</details>

## They did this in 1957

At Harvard University, four researchers gave a computer 37 old church songs. They looked at groups of up to eight notes, just like you. The computer started about 6,000 songs, and more than 600 passed the rules.

They found what you found. With short groups, the songs had strange jumps. With groups of eight notes, a few of the new songs were *exactly* old ones. Many others were the first half of one song with the second half of another.

One of the four was Fred Brooks. Later he led the work on one of the most famous computers of IBM, the System/360.

In the same year came the *Illiac Suite*, for four string players. Many people call it the first piece that was composed by a computer. Its last part uses a machine like yours. [Listen to it](https://www.youtube.com/watch?v=QyqiSbbwHIs). This link goes to YouTube.

Such a machine is called a **Markov chain**, after the Russian mathematician Andrey Markov. He used it for the letters in a poem.

## And a chatbot?

It works with words too. In 1948, Claude Shannon chose English words, each one by chance after the word before it. He got: "The head and in frontal attack on an English writer that the character of this point is therefore another method for the letters". Every two words fit, and the whole means nothing.

A chatbot also writes step by step: it calculates what could come next, and picks something. In that way, it's a very distant cousin of your machine. But it has no list with counts. It learned billions of numbers from its examples, and it looks back thousands of words. So it can also go on after a sentence that nobody ever wrote before.

One problem is the same. In 2020, researchers showed that such a program sometimes repeats parts of its examples word for word.

## How sure is this?

- **Exact:** all counts and chances, for these eight songs. With other songs, you get other numbers.
- **By chance:** the songs that the machine invents. The 9 in 1,000 of step 5 is counted from many tries.
- **From real sources:** the notes. We typed the songs from old song books, and compared each one with a second source. Folk songs have many versions: one book has a longer note, or a small extra note. The year in our files is the year of the book. The songs are older than that.
- **Our choice:** the rules of the judge, and that "the best" is new and still sounds like a song. Do you want to test that? Let people listen to one of your songs and to an old song that they don't know. Which one was made by a machine? If they are right about half of the time, they are only guessing.

**Left out:**

- Many songs. Eight are few. The researchers in 1957 had 37.
- The words, the chords, and the plan of a song.

So the numbers are sure, but they belong to a very small machine. What sounds good is your opinion.

## Extra challenges

**A song with a plan.** In *Au clair de la lune*, the first line comes back: it goes A, A, B, A. Let your machine invent two lines of 8 beats, and put them in that order. What does it do to the song?

<details>
<summary>The answer</summary>

The second time, you know the line already. The third time, it feels like coming back. Repeating is no work at all for the machine, and most of the eight songs do it too.

</details>

**Not an old song?** With a memory of eight notes, the machine sings an old song in 39% of the cases. So what does it do in the other 61%? Look at the places where it can still choose.

<details>
<summary>The answer</summary>

If it has seen eight notes, there are only 7 places where it can still choose. Each time, it's between two or three places in the *same* song. So it sings an old song after all, but it skips a part or sings a part again, like somebody who forgot which verse it was.

</details>

**More songs.** Give the machine one more song, such as *Sakura* from [Cherry blossoms](../../level-1/7_cherry_blossoms/cherry_blossoms.md): `Pieces.get("folk/traditional/sakura")`. Or type a song that you like, if it's old enough. [Add a piece](../../../../docs/add_a_piece.md) shows how. Which of the numbers change?

<details>
<summary>The answer</summary>

With *Sakura*, there are 444 notes and not 394, and 16 different keys and not 12. But with a memory of eight notes, the chance of an old song only goes from 39% to 37%. One more song hardly helps. You need many more before a long memory works.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The songs:** The Golden Book of Favorite Songs, 1923, on [archive.org](https://archive.org/details/goldenbookoffavo00beat_0). Also Twice 55 Community Songs, 1919, The Song Play Book, 1917, and *Chansons et rondes enfantines* by J.-B. Weckerlin, 1885. We compared them with each other, with Songs That Every Child Should Know, 1906, and with Wikipedia.
- **The church songs:** F. P. Brooks and others, [An Experiment in Musical Composition](https://doi.org/10.1109/TEC.1957.5222016), 1957.
- **The four string players:** Wikipedia, [Illiac Suite](https://en.wikipedia.org/wiki/Illiac_Suite).
- **Markov and his poem:** Wikipedia, [Markov chain](https://en.wikipedia.org/wiki/Markov_chain).
- **The English words:** C. E. Shannon, [A Mathematical Theory of Communication](https://en.wikipedia.org/wiki/A_Mathematical_Theory_of_Communication), 1948.
- **Word for word:** Nicholas Carlini and others, [Extracting Training Data from Large Language Models](https://arxiv.org/abs/2012.07805), 2020.

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.
