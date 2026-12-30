# Why do some chords clash?

**Some notes melt together. Others fight. Can you calculate which ones, before you hear them?**

![Two waves. The first one, of two notes that fit together, has a short pattern that repeats. The second one, of two notes that are close to each other, gets louder and softer all the time](why_clash.svg)

- **Level:** 3, from about 17 years old
- **Music:** consonance and dissonance, overtones
- **Java:** records, streams or loops over pairs, charts
- **You get:** an empty file, and fewer hints

Press two keys on a piano that are next to each other. It sounds harsh. Leave six keys between them, and it sounds calm. People have wondered about this for more than 2000 years. The ancient Greeks found simple fractions in it. Euler tried to catch it in a formula.

In 1965, two Dutch researchers, Reinier Plomp and Willem Levelt, asked people to listen. They found an answer in the ear itself.

**Guess first:** C and E sound nice together in the middle of the piano. How do they sound two octaves lower: **just as nice**, **a bit softer and warmer**, or **much rougher**?

## Step 1: listen

Work in `exercises/src/main/java/jquanta/music/exercises/level3/WhyClash.java`. Play these four pairs: 60 with 67, 60 with 61, 60 with 64, and 36 with 40.

<details>
<summary>The answer</summary>

The second one is harsh. But the last one is the surprise. It's the same step as the third one, 4 keys, only lower. It sounds like a growl!

So the *step* is not the whole story. It also matters how low you are.

</details>

## Step 2: two pure tones

A pure tone is the simplest sound there is, like a soft whistle. If two of them are almost the same, you hear one tone that goes louder and softer. A bit further apart, that gets too fast to follow, and it sounds rough. Even further apart, you hear two separate tones, and the roughness is gone.

Plomp and Levelt measured this. William Sethares made a formula that comes close to their curve. For two tones of *f* and *g* hertz, where *f* is the lowest:

- x = 0.24 × (*g* − *f*) / (0.0207 × *f* + 18.96)
- roughness = 5 × strength × (e^(−3.51 x) − e^(−5.75 x))

The *strength* is that of the weakest tone. Take 1 for now. The roughness has no unit: you can only compare numbers.

Make a type for a tone, and write this method. Then make a chart: one tone stays at 261.63 Hz, the C in the middle of the piano, and the other one goes up from there, to 200 Hz higher. Where is it the roughest? How many piano keys is that?

<details>
<summary>The answer</summary>

![A curve that rises quickly to a top at about 22 hertz, and then slowly goes down to almost zero](why_clash_pure.png)

The top is at a difference of about **22 Hz**, or 1.4 piano keys. After that, the curve goes down, and it never comes up again.

Strange: 2 times as fast, 3/2 times as fast, there is nothing special about them here. For pure tones, simple fractions don't matter!

</details>

## Step 3: a string is a whole choir

A string doesn't make one pure tone. It makes a whole ladder: 1, 2, 3, 4, 5, 6 times as fast, and more. You hear them as one note. The higher ones are called **overtones**.

Now take two strings. All tones of both strings are in your ear together, so add up the roughness of *every pair*. Use 6 tones for each string, and make each one 0.88 times as strong as the one below it.

Keep one string at 261.63 Hz. Let the other one go from 1 to 2.1 times as fast, in steps of 0.001. Make a chart. Before you run it: will there be anything special at 3/2?

<details>
<summary>Hint</summary>

Put all 12 tones in one list. Two loops go through the pairs. Let the second loop start one place after the first one, so that no pair counts twice.

</details>

<details>
<summary>The answer</summary>

![A curve with high hills, and sharp valleys at 1.2, 1.25, 1.33, 1.5, 1.67 and 2 times as fast](why_clash_strings.png)

There they are! The curve has deep valleys, and they are at the simple fractions:

| Times as fast | Fraction | Name |
|---|---|---|
| 1.200 | 6/5 | minor third |
| 1.250 | 5/4 | major third |
| 1.333 | 4/3 | fourth |
| 1.500 | 3/2 | fifth |
| 1.667 | 5/3 | major sixth |
| 2.000 | 2/1 | octave |

At 3/2, the third tone of the first string and the second tone of the other one are *exactly* the same. Two tones that are the same can't be rough. Go a little up or down, and they start to fight.

You never put a fraction in your program. The fractions came out by themselves. The Greeks were right, but the reason is in the overtones.

There is also a small dip near 1.75. There, no strong tones meet. It's just a quiet place between two hills.

</details>

## Step 4: on the piano

A piano key with number *n* has a frequency of 440 × 2^((*n* − 69) / 12). Calculate the roughness of key 60 with each key up to 72. Don't count what a string does on its own: subtract that.

Then do the same for key 36, two octaves lower.

<details>
<summary>The answer</summary>

| Keys apart | From key 60 | From key 36 |
|---|---|---|
| 0 | 0.09 | 2.58 |
| 1 | 3.77 | 5.78 |
| 2 | 2.65 | 6.42 |
| 3 | 2.08 | 5.86 |
| 4 | 1.91 | 5.43 |
| 5 | 1.27 | 5.03 |
| 6 | 1.87 | 5.12 |
| 7 | 0.63 | 3.79 |
| 8 | 1.75 | 4.47 |
| 9 | 1.13 | 3.97 |
| 10 | 1.37 | 4.04 |
| 11 | 1.83 | 3.41 |
| 12 | 0.05 | 1.46 |

The octave is the smoothest, then the fifth. One key apart is the roughest. That's what you heard.

And two octaves lower, everything is **much rougher**. C and E go from 1.91 to 5.43! That's why the left hand of a pianist plays wide chords, and the right hand can play close ones.

</details>

## Step 5: whole chords

Now calculate it for chords. Try major (60, 64, 67), minor (60, 63, 67), augmented (60, 64, 68), diminished (60, 63, 66), the chord C7 (60, 64, 67, 70), and three neighbors (60, 61, 62). Put them in order by ear first.

<details>
<summary>The answer</summary>

| Chord | Roughness |
|---|---|
| Major | 4.27 |
| Minor | 4.41 |
| Augmented | 5.30 |
| Diminished | 5.76 |
| C7 | 8.79 |
| Three neighbors | 10.14 |

Major and minor are the smoothest of these. They are also the chords that most songs use.

But look at the two of them. The difference is tiny. So roughness can't explain why one sounds bright, and the other one dark.

</details>

So why do some chords clash?

<details>
<summary>The answer</summary>

- **Every note is a choir of tones.** If two of these tones are close, but not the same, your ear can't separate them. That sounds rough.
- **With simple fractions, many tones are exactly the same.** So there is less to fight.
- **Low notes are rougher.** There, tones have to be further apart before your ear can separate them.

</details>

## How sure is this?

- **Exact:** the sums, and where the valleys are. For tones that are 1, 2, 3, 4 times as fast, they are at the simple fractions.
- **From real sources:** the roughness. People hear it, and it starts in the ear. Plomp and Levelt measured it, and the formula of Sethares comes close to their curve.
- **From real sources:** maybe it's not only the roughness. In 2010, researchers tested the taste of many people. People who disliked roughness did not dislike clashing chords more than others. But people who liked tones that fit in *one* ladder also liked smooth chords more.
- **From real sources:** a part of it is learned. The Tsimane', a people in the Amazon rainforest, heard the roughness just as well, and they didn't like it. But they liked clashing chords just as much as smooth ones.
- **Our choice:** 6 tones, each 0.88 times as strong as the one before. A real piano is different, and so is a flute.

**Left out:**

- What you are used to, and what came before the chord.
- That a clash is useful. C7 is twice as rough as C, and you hear chords like it in all kinds of songs. Music without any roughness is like food without salt.

So you can calculate how *rough* a chord is. If people *like* it, you can't calculate.

## Extra challenges

**Another instrument.** Give the strings only the tones 1, 3 and 5, a bit like a clarinet. Which valleys disappear?

<details>
<summary>The answer</summary>

Almost all of them: 6/5, 5/4, 4/3, 3/2 and 2. The one at 5/3 stays. There, tone 5 of the first string and tone 3 of the other one are exactly the same. The octave is still very smooth, with 0.03. But it isn't a valley anymore, because the places next to it are smooth too.

</details>

**The smoothest chord.** Take key 60, and two more keys between 60 and 72. There are 55 pairs. Which chord is the smoothest? Do you agree?

<details>
<summary>The answer</summary>

60, 67, 70. It has the smooth fifth, and no two keys that are less than 3 apart. Major comes later. So people don't simply choose the smoothest chords.

</details>

**A new kind of music.** What if the tones of a string were not 1, 2, 3, 4 times as fast, but 1, 2.1, 3.2 and 4.3 times? Where are the valleys now? Would our piano still sound good?

<details>
<summary>The answer</summary>

The valleys move with the tones. There are six now. One is at 2.1: that's the new octave! Two others are at 1.34, which is 4.3/3.2, and at 1.52, which is 3.2/2.1.

Our piano would sound bad. The old octave, 2 times as fast, now has a roughness of 1.38. With four normal tones, it's only 0.02. William Sethares made music with sounds and scales that he designed together like this.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The ear:** Reinier Plomp and Willem Levelt, [Tonal consonance and critical bandwidth](https://doi.org/10.1121/1.1909741), 1965.
- **The formula:** William Sethares, [Local consonance and the relationship between timbre and scale](https://doi.org/10.1121/1.408175), 1993. He also explains [how to program it](https://sethares.engr.wisc.edu/comprog.html).
- **Is it the roughness?** Josh McDermott and others, [Individual differences reveal the basis of consonance](https://pmc.ncbi.nlm.nih.gov/articles/PMC2885564/), 2010.
- **The Tsimane':** Josh McDermott and others, [Indifference to dissonance in native Amazonians](https://pubmed.ncbi.nlm.nih.gov/27409816/), 2016.

**Next:** [Sad in tiny steps](../3_tiny_steps/tiny_steps.md)
