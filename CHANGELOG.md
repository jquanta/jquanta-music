# What changed

Every version of JQuanta Music, newest first. The version on top, with "Not released yet", is the one that is being made: add a line there for every change that you notice when you use it. Start a version with one sentence that sums it up: the page Development shows it on the line of that version.

## 0.1.0

Not released yet.

The first version: scales, chords, and the wheel that shows them while they play.

### The exercises

- [Four chords](exercises/docs/level-1/1_four_chords/four_chords.md): why do the four chords of many pop songs sound so good together?

### The library

- Notes, scales, chords and rows of chords, that know their names and their sounds. `VoiceLeading` finds the smallest steps from one chord to the next.
- `ChordAnimation` plays chords, and shows them on the circle of fifths and as lines, one for every voice. `setTension` adds a curve below them, with your own idea of tension.
- `TonnetzAnimation` plays chords, and shows how they walk over Euler's map of notes. Click a triangle to hear its chord.

### Uses

- Java 25, and JQuanta Common 0.4.0 for the sound.
