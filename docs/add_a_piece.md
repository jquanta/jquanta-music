# Add a piece

**Every piece in JQuanta Music is one text file. So you can add your own, and you don't have to change the program.**

The files are written in **abc**, a way to type music that people have used for more than 25 years. The letter `C` is the note C. Many programs and websites can show it as sheet music, so you can check what you typed.

This is a whole file:

```abc
%abc-2.1
X:1
T:Frère Jacques
C:Traditional
%%year 1923
%%genre folk
S:The Golden Book of Favorite Songs, 1923, page 121
Z:Your name
M:4/4
L:1/4
Q:1/4=120
K:G
GABG | GABG | Bcd2 | Bcd2 |
d/e/d/c/ BG | d/e/d/c/ BG | GDG2 | GDG2 |]
```

## Four steps

1. **Choose a piece that you may use.** The composer must have died long enough ago. In many countries, that's 70 years. And type the notes yourself from an old score: somebody's file or a new edition can have rights of its own.
2. **Make a file** in `lib/src/main/resources/jquanta/music/pieces`. Its folders are the genre and the composer, such as `classical/bach/prelude_in_c.abc`. Is it a new genre or composer? Then make a new folder. That's all.
3. **Add its name to `list.txt`**, in the same folder as the genres: `classical/bach/prelude_in_c`.
4. **Run the tests.** They read every file. If a bar has too many beats or too few, they tell you which one.

The tests can't hear a wrong note. So compare your notes with a second score, look and listen:

```java
Piece piece = Pieces.get("classical/bach/prelude_in_c");
PieceSheet.of(piece).show();
PieceSound.of(piece, Instrument.PIANO).play();
```

`PieceSheet` writes your notes as sheet music, so you can put it next to the old score. Every voice has its own staff. Do two voices belong on one staff, such as two voices for the left hand? Then give them the same name up to a comma: `name="Left hand, high notes"` and `name="Left hand, low notes"`. More than two on one staff don't fit.

The line of a voice can also name its clef: `V:3 clef=alto name="Viola"`. You can use `treble`, `alto` and `bass`. Without a clef, `PieceSheet` chooses one: treble for high notes, and bass for low ones.

`Pieces.byComposer()` and `Pieces.byGenre()` give you all pieces in groups.

## On the homepage

The [homepage](../index.html#time) shows the history of music in rows. Every row is one idea that changed what you hear, such as "Question and answer". A piece gets a place there if you can **clearly hear the idea of its row**. It doesn't have to be the first one, or the most famous.

1. Find the row of your piece in `index.html`, below "Music through time". Add a dot to it, with the year of the piece.
2. Copy a card to the period with the same name. The name behind `data-piece` is the one from `list.txt`. Ask one question that people can answer with their ears.
3. Tell why you chose it, at "Why this piece?". But don't give away the answer to your question.
4. A browser can't read abc. So write the notes again for the homepage: `./mvnw -pl lib test -Dtest=MusicPageTest -Dwrite=true`.

If you forget something, the tests tell you.

## The lines at the top

| Line | What it tells | Example |
|---|---|---|
| `T:` | The title | `T:Prelude in C` |
| `C:` | The composer, or `Traditional` | `C:Johann Sebastian Bach` |
| `%%year` | The year when it was finished or first printed. For a folk song or a very old piece, nobody knows that: take the year of a book that has it | `%%year 1722` |
| `%%genre` | The kind of music, the same as the folder | `%%genre classical` |
| `S:` | Where the notes come from | `S:The first edition` |
| `Z:` | Who typed them | `Z:Your name` |
| `M:` | The meter: how many beats are in a bar | `M:3/4` |
| `L:` | How long a note without a number is | `L:1/8` |
| `Q:` | The tempo: here 120 quarter notes in a minute | `Q:1/4=120` |
| `K:` | The key: `K:G` is major, and `K:Em` is minor. This is the last line before the notes | `K:Em` |

All of them are needed. Abc has no line for the year and the genre, so those two are our own. Other programs skip them.

## The notes

| Sign | What it is |
|---|---|
| `C, C c c'` | The same note in four octaves. `C` is the C in the middle of the piano |
| `^F _B =F` | F sharp, B flat, and F without a sharp or flat. The sign counts until the end of the bar |
| `C2 C/ C3/2` | Two times as long, half as long, one and a half times as long |
| `z z2 Z` | A rest, a longer rest, and a rest of a whole bar |
| `[CEG]2` | Three notes together. The length comes after the last bracket |
| `C2- C` | A tie: one long note |
| `(3CDE` | A triplet: three notes in the time of two |
| `\|` and `\|]` | The end of a bar, and the end of the piece |
| `!fermata!C` `!fermata!z` | A note or a rest that is held for longer |
| `!p!C` `!ff!C` | Soft or loud, from this note on: `!pp!`, `!p!`, `!mp!`, `!mf!`, `!f!` and `!ff!`, from very soft to very loud. A voice without a sign is `!mf!` |
| `!<(!C D E !<)!!f!F` | Louder and louder, until the F is loud. The end needs its own letters |
| `!>(!C D E !>)!!p!F` | Softer and softer, in the same way |
| `C \| DEFG \| ABc \|]` | An upbeat: the first bar may be short. Then the last bar may be short too |
| `V:1` or `[V:1]` | What comes next is for voice 1. All voices need the same number of bars |
| `% text` | Something for people. The program skips it |

Our reader knows only this part of abc. For anything else, such as repeats and grace notes, it stops with an error, and tells you the line. That's better than music with the wrong notes. Write a repeat as normal bars.

One thing is stricter than in other programs. Is there a sharp in a bar, and the same letter in another octave? Then that one needs a sign too, because programs don't agree about what it is.

## Where the program is

- `Piece` is the music itself. It doesn't know about abc.
- `AbcReader` makes a `Piece` from the text of a file.
- `Pieces` knows the list, and finds the files.

So if you want to read another kind of file, you write another reader. The rest stays the same.

The rules of abc are on [abcnotation.com](https://abcnotation.com/wiki/abc:standard:v2.1).
