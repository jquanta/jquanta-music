# A walk over Euler's map

**Some songs jump to another key, and you hear a bump. Others slide there, and you hardly notice. How do you find a smooth way?**

![A part of Euler's map. The dots are notes, and the triangles are chords. The triangle of C has three neighbors: Cm, Em and Am](eulers_map.svg)

- **Level:** 2, from about 15 years old
- **Music:** changing key, Euler's map of notes
- **Java:** lists, `Map`, `Queue`, finding the shortest way
- **You get:** a file with a list of all chords, and four methods to finish

Leonhard Euler was one of the greatest mathematicians ever. He also loved music. In 1739, he drew a small map of notes. Notes that sound good together are next to each other. Musicians still use his idea today.

With a map, you can plan a trip. And that's just what you need here.

**Guess first:** There are 24 major and minor chords. On Euler's map, you walk from a chord to its neighbor, and then to the next one. How many steps away is the farthest chord: **3 steps**, **5 steps**, or **11 steps**?

## Step 1: hear the bump

Work in `exercises/src/main/java/jquanta/music/exercises/level2/EulersMap.java`. Put this in `main`, and run it:

```java
Progression row = Progression.of(Scale.major(C), "I IV V I");
ChordAnimation music =
        new ChordAnimation("The bump", Scale.major(C), 100);
music.add(2, row);
music.add(2, row.in(Scale.major(F_SHARP)));
music.show();
```

The second half is the same music, but 6 keys higher. The method `in` does that. Where do you hear the bump? And what do you see on the wheel?

<details>
<summary>The answer</summary>

It is between chord 4 and chord 5. On the wheel, the line jumps from one side to the other.

Many pop songs do this on purpose, for example just before the last chorus. The bump wakes you up. But what if you don't want it?

</details>

## Step 2: which keys are close?

A key is a scale of seven notes. If two keys share many notes, your ears need to get used to only a few new ones.

Finish `sharedNotes`. Then compare C major with all 12 major scales. The list `KEYS` has the 12 notes.

<details>
<summary>Hint</summary>

Two notes can have different names, but the same key on the piano, such as F♯ and G♭. So don't use `equals`. Use `one.soundsLike(other)`.

</details>

<details>
<summary>The answer</summary>

```java
static int sharedNotes(Scale one, Scale other) {
    return (int) one.notes().stream()
            .filter(note -> other.notes().stream()
                    .anyMatch(note::soundsLike))
            .count();
}
```

| Major scale of | Notes in common with C |
|---|---|
| C | 7 |
| G, F | 6 |
| D, B♭ | 5 |
| A, E♭ | 4 |
| E, A♭ | 3 |
| B, C♯, F♯ | 2 |

G and F are the closest. On the wheel, they are the neighbors of C! One key further on the piano, C♯, is one of the farthest in music.

</details>

## Step 3: build a bridge

Now look for chords that are in *both* keys. Finish `sharedChords`, and try C major with G major.

Then make a bridge: start in C, go to a chord that is in both keys, and go on in G. End with the V7 and the I of G. That is how your ears learn where the new home is. You can use `music` from step 1. Take out its two old lines with `add`.

<details>
<summary>The answer</summary>

```java
static List<Chord> sharedChords(Scale one, Scale other) {
    return CHORDS.stream()
            .filter(chord -> isIn(chord, one) && isIn(chord, other))
            .toList();
}
```

The method `isIn` is there already. C and G share four chords: C, Em, G and Am.

```java
music.add(3, Progression.of(Scale.major(C), "I IV vi"));
music.add(3, Progression.of(Scale.major(G), "V7 I"));
```

You hear C, F, Am, D7, G. The Am is the bridge. When it starts, you think it is chord vi of C. When it's over, you notice that it was chord ii of G. There is no bump at all.

</details>

Now try it from C to F♯. What goes wrong?

<details>
<summary>The answer</summary>

There is no bridge: C and F♯ don't share a single major or minor chord. You have to go there in several steps. For that, you need a map.

</details>

## Step 4: open the map

```java
TonnetzAnimation map = new TonnetzAnimation("Euler's map", 80);
map.add(3, Chord.major(C));
map.show();
```

Musicians call the map the *Tonnetz*, which is German for a net of tones.

Every dot is a note, and every triangle is a chord. Major chords point up, and minor chords point down. **Click the triangles.** Walk around for a while! First only to neighbors with a common side, and then try some big jumps.

What do two neighbors have in common? Finish `neighbors`: a method that finds the neighbors of a chord *without* the map, only from its notes.

<details>
<summary>The answer</summary>

Two triangles with a common side share two dots. So the chords share **two of their three notes**. Only one voice has to move.

```java
static List<Chord> neighbors(Chord chord) {
    return CHORDS.stream()
            .filter(other -> chord.notes().stream()
                    .filter(other::hasSoundOf).count() == 2)
            .toList();
}
```

Every chord has exactly three neighbors, just as a triangle has three sides. For C, they are Cm, Em and Am. The third voice moves only one or two keys.

</details>

## Step 5: find the shortest way

Now let Java find the shortest way from any chord to any other one. Finish `walk`.

Think of a drop of ink that falls on C. First it reaches everything that is one step away. Then everything that is two steps away. When it reaches the chord that you are looking for, you have found the shortest way.

<details>
<summary>Hint: how do you remember what comes next?</summary>

Use a `Queue`, a row of chords that are waiting. Take the first one with `remove()`. Add its neighbors at the end with `add()`, but only the ones that you haven't seen before.

</details>

<details>
<summary>Hint: how do you find the way back?</summary>

Keep a `Map<Chord, Chord>`, that remembers for every chord where you came from. When you arrive, follow it back to the start, and turn the list around with `Collections.reverse`.

</details>

<details>
<summary>The answer</summary>

```java
static List<Chord> walk(Chord from, Chord to) {
    Map<Chord, Chord> cameFrom = new HashMap<>();
    cameFrom.put(from, from);
    Queue<Chord> next = new ArrayDeque<>(List.of(from));
    while (!cameFrom.containsKey(to)) {
        Chord now = next.remove();
        for (Chord neighbor : neighbors(now)) {
            if (!cameFrom.containsKey(neighbor)) {
                cameFrom.put(neighbor, now);
                next.add(neighbor);
            }
        }
    }
    List<Chord> walk = new ArrayList<>(List.of(to));
    while (!walk.getLast().equals(from)) {
        walk.add(cameFrom.get(walk.getLast()));
    }
    Collections.reverse(walk);
    return walk;
}
```

This is called *breadth-first search*. Navigation apps use smarter versions of it.

</details>

## Step 6: go to the other side

Find the shortest walk from C to F♯, and play it on the map. At the end, add the V7 and the I of the new key, so your ears settle there:

```java
map.add(3, new Chord(C_SHARP, ChordQuality.DOMINANT_SEVENTH));
map.add(6, Chord.major(F_SHARP));
```

Is the bump gone?

<details>
<summary>The answer</summary>

![Euler's map with a line from C over Cm, E♭ and E♭m to F♯. Each step goes to the next triangle](eulers_map_walk.png)

You need **4 steps**: C, Cm, E♭, E♭m, F♯. Your program may find another walk that is just as short, such as C, Am, A, F♯m, F♯.

Every step is small, and still you end up in a completely different place. Film music uses walks like this a lot, because they sound mysterious: you never know in which key you are.

And the farthest chord? That is B♭m, **5 steps** away. All other chords are closer:

| Steps from C | How many chords |
|---|---|
| 1 | 3 |
| 2 | 6 |
| 3 | 8 |
| 4 | 5 |
| 5 | 1 |

</details>

So how do you change key smoothly?

<details>
<summary>The answer</summary>

- **To a close key:** use a chord that is in both keys as a bridge.
- **To a far key:** walk over the map, and let only one voice move at a time.
- **At the end:** play the V7 and the I of the new key. That tells your ears that this is home now.

</details>

## How sure is this?

- **Exact:** the notes and chords that two keys share, and the shortest walks. You can prove them.
- **From real sources:** the map. Euler drew only a few notes. In the 19th century, others made it bigger, and used it for chords. The triangles in our picture are a modern version.
- **Our choice:** two notes have one name if they are the same key on the piano. In our map, A♭ and G♯ are the same dot. For Euler, they were not the same. You find out why in the next exercise.

**Left out:**

- Your ears. If a change *sounds* smooth is up to the listener.
- Everything else that helps. A melody that goes on, a steady rhythm, and time to get used to the new key all make a change smoother.

So the map shows you a short way for sure. If it's also a beautiful way, you have to hear.

## Extra challenges

**The big round.** Start at C, and take these two steps again and again: down to the minor chord with two notes in common (C to Am), and then to the major chord with two notes in common (Am to F). So C, Am, F, Dm, B♭, and so on. When are you back? How many chords did you see?

<details>
<summary>The answer</summary>

You see all 24 chords exactly once, and then you are back at C.

</details>

**Off the edge.** On the map, you find every note many times. If you cut out one part with every note once, and glue the sides where the same notes meet, which shape do you get?

<details>
<summary>The answer</summary>

A ring, like a donut or a tire. If you walk off on the right, you come back on the left, and it's the same from top to bottom.

</details>

**Your own trip.** Choose a far key. Make one version with a bump, and one with a walk. Let a friend say in which one the key changes. Can they hear when?

<details>
<summary>The answer</summary>

With the bump, there is one clear moment: the first chord of the new key. In a walk such as C, Cm, E♭, E♭m, F♯, every chord has two notes from the chord before it. So there is no single moment that you can point at. Ask two friends. If they choose different moments, your walk is smooth.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **Euler's map:** Wikipedia shows [his own drawing](https://en.wikipedia.org/wiki/Tonnetz) from 1739, and what others did with it.
- **Changing key:** Wikipedia has many examples of [modulation](https://en.wikipedia.org/wiki/Modulation_(music)), as musicians call it.

**Next:** [Why 12 keys?](../3_twelve_keys/twelve_keys.md)
