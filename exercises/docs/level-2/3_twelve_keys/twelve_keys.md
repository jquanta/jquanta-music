# Why 12 keys?

**After 12 keys on the piano, the names of the notes start again. Why 12, and not 10 or 20?**

![Two bars of almost the same length. The first one has 12 steps of a fifth, and the second one 7 steps of an octave. At the end, the first one is a tiny bit longer](twelve_keys.svg)

- **Level:** 2, from about 15 years old
- **Music:** octaves, fifths, and how you tune a piano
- **Java:** loops, `Math`, comparing numbers, a chart
- **You get:** an empty file

If a string vibrates twice as fast, you hear almost the same note, only higher. That is an **octave**. If it vibrates 3/2 times as fast, you hear a different note, but the two sound beautiful together. That is a **fifth**. People knew this more than 2000 years ago.

So you want a piano with perfect octaves *and* perfect fifths. That can't be hard, can it?

**Guess first:** You go up in pure fifths, from one note to the next. When do you land *exactly* on an octave: **after 12 fifths**, **after many more fifths**, or **never**?

## Step 1: up the stairs

On a piano, a fifth is 7 keys, and an octave is 12 keys. Work in `exercises/src/main/java/jquanta/music/exercises/level2/TwelveKeys.java`.

Start at key 24. Play 12 fifths up, one after the other. Then start at 24 again, and play 7 octaves up. Where do you end?

<details>
<summary>The answer</summary>

```java
SimpleSound sound = new SimpleSound(Instrument.PIANO, 120);
for (int fifths = 0; fifths <= 12; fifths++) {
    sound.add(1, 24 + 7 * fifths);
}
sound.addRest(1);
for (int octaves = 0; octaves <= 7; octaves++) {
    sound.add(1, 24 + 12 * octaves);
}
sound.play();
```

Both end at key 108, because 12 × 7 = 7 × 12 = 84. On the way, the fifths visit all 12 notes. That's the circle of fifths!

</details>

## Step 2: check it with pure notes

Now forget the piano, and calculate how fast the string really vibrates. Each pure fifth is 3/2 times as fast, so 12 of them are 3/2 × 3/2 × 3/2 and so on. Each octave is 2 times as fast. Do 12 fifths and 7 octaves give the same number?

<details>
<summary>The answer</summary>

```java
System.out.println(Math.pow(1.5, 12)); // 129.746337890625
System.out.println(Math.pow(2, 7));    // 128.0
```

It's close, but **not the same**. The fifths go a little too high, by about 1.4%.

So the piano cheats. It says that both are at the same key, but with pure notes they are not.

</details>

## Step 3: will it ever fit?

Maybe 12 is just the wrong number. Is there another number of fifths that does fit a number of octaves *exactly*? Think before you program!

<details>
<summary>Hint</summary>

Say 3/2 × 3/2 × ... is the same as 2 × 2 × ... Bring all twos to one side. What is left on the other side? Is it odd or even?

</details>

<details>
<summary>The answer</summary>

**Never.** On one side you get 3 × 3 × 3 × ..., which is always odd. On the other side you get 2 × 2 × 2 × ..., which is always even. An odd number is never the same as an even one.

So a piano with only pure fifths and octaves would need endlessly many keys. No program can find a better answer, because there isn't one. That's what a proof does for you.

</details>

## Step 4: then as close as possible

If it never fits, we want a small miss. To measure that, musicians use **cents**. An octave is 1200 cents, and one key on the piano is 100. For most people, a difference of 2 cents is too small to hear.

```java
static double cents(double ratio) {
    return 1200 * Math.log(ratio) / Math.log(2);
}
```

Write a method `missAfter`, that tells you how many cents you are from the *closest* octave after a number of fifths. Then go from 1 to 400 fifths. Print a line only if the miss is smaller than all misses before it.

<details>
<summary>Hint</summary>

`Math.round(height / 1200)` tells you which octave is the closest.

</details>

<details>
<summary>The answer</summary>

```java
static double missAfter(int fifths) {
    double height = fifths * cents(1.5);
    return height - 1200 * Math.round(height / 1200);
}
```

| Fifths | Miss in cents |
|---|---|
| 1 | −498.0 |
| 2 | 203.9 |
| 5 | −90.2 |
| **12** | **23.5** |
| 41 | −19.8 |
| 53 | 3.6 |
| 306 | −1.8 |

Do you see what 12 does? The miss gets much smaller. After that, you need 41 fifths to be only a little better.

And 5 is there too! A lot of music all over the world uses five notes in an octave. Play only the black keys of a piano, and you hear such a scale.

</details>

## Step 5: share the miss

With 12 pure fifths, you miss by 23.5 cents. If you put all of it in one place, that one fifth sounds terrible. In the past, people really had such a fifth on their instruments. They called it the *wolf*, because it howled.

Today, we share the miss: the step from each key to the next is the same. So every fifth is a tiny bit too small, and none of them howls.

Now you can try every number of keys. Say an octave has `keys` equal steps, of `1200.0 / keys` cents. How far is the best key from a pure fifth? Make a chart for 5 to 55 keys. Do the same for another beautiful step, the **major third**: 5/4 times as fast.

<details>
<summary>Hint</summary>

```java
static double miss(int keys, double ratio) {
    double step = 1200.0 / keys;
    double pure = cents(ratio);
    return step * Math.round(pure / step) - pure;
}
```

For the chart, use `Math.abs`, so that too low and too high both count. `SimpleChart` draws it: `chart.addPoint("Fifth", keys, ...)`.

</details>

<details>
<summary>The answer</summary>

![A chart with the miss for 5 to 55 keys. The line of the fifth is close to zero at 12, 24, 29, 41 and 53 keys](twelve_keys_chart.png)

| Keys | Fifth | Major third |
|---|---|---|
| 10 | 18.0 | −26.3 |
| **12** | **−2.0** | 13.7 |
| 19 | −7.2 | −7.4 |
| 20 | 18.0 | −26.3 |
| 31 | −5.2 | 0.8 |
| 53 | −0.1 | −1.4 |

With 12 keys, the fifth is only 2 cents too small. The first number that does better is **29**.

</details>

So why 12?

<details>
<summary>The answer</summary>

- **It never fits exactly.** So every piano has to cheat.
- **With 12, you cheat very little.** The fifths are almost perfect. With 10 or 20 keys, they are 18 cents wrong, and everybody hears that.
- **It's a small number.** To do better, you need 29 keys in every octave. Try to play that with ten fingers!

</details>

## How sure is this?

- **Exact:** the proof, and all numbers in the tables.
- **From real sources:** other numbers work too. Christiaan Huygens, a Dutch scientist, wrote about 31 keys in 1691. In Amsterdam there is an organ that has them. With 31 keys, the third is almost perfect.
- **Our choice:** we only look at the fifth and the major third. If you find other steps more important, you get other numbers.

**Left out:**

- How it really went. Nobody ever sat down and *chose* 12 with a calculation like this. It grew slowly, because people tuned their instruments by ear.
- The price. The major third is 13.7 cents too high on every piano. Choirs often sing it lower, and that sounds calmer.
- Music that doesn't start with the fifth. Arabic and Turkish music use steps between our keys. The gongs of a gamelan, from Indonesia, have steps that don't fit on a piano at all.
- The sound of pure fifths. `SimpleSound` has 12 equal keys, just like a piano.

So the calculation shows why 12 works so well. It doesn't show that it had to be 12.

## Extra challenges

**Exactly.** How big is the miss after 12 fifths, as a fraction? Use `Fraction` from JQuanta Common.

<details>
<summary>The answer</summary>

531441/524288. The top is 3 to the power 12, and the bottom is 2 to the power 19. It's called the Pythagorean comma.

</details>

**For the third.** Which number of keys, up to 60, has the best major third? And which one is good for both? Decide yourself what "good for both" means.

<details>
<summary>The answer</summary>

59 keys have the best third, but their fifth is bad. If you add up both misses, 53 is the best one up to 60. Do you want fewer than 50 keys? Then 34 and 31 are almost equally good.

</details>

**Your own beautiful step.** The minor third is 6/5 times as fast. Add it to your chart. Does your choice change?

<details>
<summary>The answer</summary>

Not much. Add up the three misses, and look at every number from 12 up that is better than all numbers before it:

| Keys | All three misses |
|---|---|
| 12 | 31.3 |
| 19 | 14.7 |
| 31 | 11.9 |
| 34 | 7.9 |
| 53 | 2.8 |

With 19 keys, the minor third is almost perfect. But 12 is still the best one for a small keyboard.

</details>

Finished, or really stuck? There is a solution as well, on the branch `solutions`. Ask your parent or teacher.

## Where this comes from

- **The miss:** Wikipedia explains the [Pythagorean comma](https://en.wikipedia.org/wiki/Pythagorean_comma), and the [wolf](https://en.wikipedia.org/wiki/Wolf_interval).
- **31 keys:** Wikipedia tells you about [31 equal temperament](https://en.wikipedia.org/wiki/31_equal_temperament), Huygens, and the organ in Amsterdam.

**Next:** [One pattern, a whole piece](../4_one_pattern/one_pattern.md)
