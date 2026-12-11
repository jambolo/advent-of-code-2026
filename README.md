# Advent Of Code 2026

My solutions for Advent of Code 2026 implemented with Kotlin. I have never used Kotlin before, and my opinions here will probably reflect that.

## Day 1

Simple. It's weird that `Map` is read-only and the mutable map is `MutableMap`.

| Part |  Answer  |
|-----:|---------:|
|    1 | 50516100 |
|    2 | 65444400 |

## Day 2

Clock math. It's annoying that a constant variable is declared with `val` and a mutable variable is declared with `var`.

| Part | Answer |
|-----:|-------:|
|    1 |   3865 |
|    2 |   6271 |

## Day 3

Straightforward. I was worried about performance, so I started out computing the actual bounds for the first corner. But, then I decided to first try using naive bounds and just checking if the other corners were valid. The naive bounds turned out to be fast enough.

The syntax `for (i in start until end)` is annoying because the precedence is not obvious.

| Part | Answer |
|-----:|-------:|
|    1 |    322 |
|    2 |   1281 |

## Day 4

Straightforward. I was concerned about O(n²) performance, but it was not a problem. I was surprised to find out that a FFT solution would be O(n log n)

| Part | Answer |
|-----:|-------:|
|    1 |   7823 |
|    2 |   1803 |

## Day 5

I simplified the solution in Part 1 by adding a NOP operation so that the length of every sequence is exactly 3, instead of up to 3. The trick to part 2 is to do a breadth-first search.

I am happy to discover that Kotlin has transform functions and iterator adapters like other modern languages.

| Part |  Answer  |
|-----:|---------:|
|    1 |    19096 |
|    2 | 40829482 |

## Day 6

I enjoyed that puzzle. I came up with an easy way to build the grid very quickly. I ended up spending most of my time figuring out the transformation math.

I'm not a fan of the `to` operator for the `Pair` type. Kotlin is a clunky language.

| Part | Answer |
|-----:|-------:|
|    1 |   1282 |
|    2 |  42,37 |

## Day 7

Part 1 was trivial.

There are languages that will compile this puzzle's input directly (with some syntax manipulation) and produce the output. Any LLM can do it, too.

Sealed classes are interesting.

Part 2 is killing me. I thought that just adding the inverse relationships (turning it into a directed graph) would be sufficient, but apparently it is not.

Ok, I had AI tell me what I was missing, and it confirmed my fear that the location of a node can be deduced from the relationships of nodes that cannot be located. In other words, the solution is found by solving a linear system.

I had Claude write the system solver for me because there appears to be no appropriate library for this case in kotlin. So, I consider part 2 to be a fail on my part.

| Part |   Answer    |
|-----:|------------:|
|    1 | 17147,16737 |
|    2 | 17124,14708 |

## Day 8

Part 1 is easy if you know about triangle numbers. The key insight needed for part 2 is that you don't need the entire buffer. You only need the start and the end.

| Part |      Answer      |
|-----:|-----------------:|
|    1 | kpsjpdjmkpdqvmkp |
|    2 | vmmjdpsjqvpkmjds |

## Day 9

Not difficult, but so much coding for part 1, and part 2 needs even more!

| Part |   Answer   |
|-----:|-----------:|
|    1 | 7966856582 |
|    2 | 8632973240 |

## Day 11

Usually, I don't like the CPU puzzles because of all the implementation that is necessary just to get a result. But, this one only has two instructions, so it's not that bad ... yet. I was happy that I figured out how to invert the program and I thought that was enough, but of course it wasn't going to be that simple. Ranges were the obvious and correct solution, though it made the implementation more complicated than I preferred.

After working with Kotlin a bunch now, my opinion is moving toward dislike.

| Part |      Answer     |
|-----:|----------------:|
|    1 |         6239292 |
|    2 | 188454573667360 |
