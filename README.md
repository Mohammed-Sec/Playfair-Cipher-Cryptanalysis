# Playfair Cipher & Automated Cryptanalysis Suite

A Java implementation of the classical **Playfair Cipher** paired with a multi-mode cryptanalysis engine capable of recovering unknown keywords from ciphertext using heuristic search and dictionary-based fitness scoring.

## Supported Modes

The CLI tool (`JavaApplication4.java`) provides five operational modes:

1. **Standard Encryption (`Mode 1`):** Encrypts arbitrary plaintext using a 5x5 Playfair key matrix, automatically merging `J` into `I`, separating duplicate adjacent letters within digraphs using `X`, and padding odd-length messages.
2. **Known-Key Decryption (`Mode 2`):** Reverses Playfair row, column, and rectangle transformations using a supplied keyword.
3. **Ciphertext-Only Cryptanalysis — Known Key Length (`Mode 3`):** Recovers an unknown keyword of length $N$ across up to $100{,}000{,}000$ iterations using heuristic search and English dictionary scoring.
4. **Known-Plaintext Attack (`Mode 4`):** Automatically sweeps key lengths (`3` to `5`) and matches candidate decryptions against a known plaintext fragment to recover the exact keyword.
5. **Ciphertext-Only Cryptanalysis — Unknown Key Length (`Mode 5`):** Performs an automated key-length sweep (`3` to `6` characters) to crack intercepted ciphertext without prior knowledge of the key or its length.

## Cryptanalysis Architecture

- **5x5 Key Square Generation (`generateGrid`):** Strips non-alphabetic characters, normalizes `J -> I`, removes duplicate letters from the keyword, and populates the remaining grid cells with the standard 25-letter Playfair alphabet.
- **Hybrid Simulated Annealing & Hill Climbing (`hillclimbing` / `hillclimbingKnownPlain`):**
  - Generates neighbor candidate keys via `mutateKeyword()` using a 50/50 split between **transposition (swapping two characters)** and **single-character substitution**.
  - Greedily accepts higher-scoring keys while probabilistically accepting lower-scoring states via Boltzmann acceptance ($P = e^{\Delta S / T}$) under a geometric cooling schedule ($T \leftarrow T \times 0.999$), preventing the search from getting trapped in local maxima.
- **Exhaustive Permutation Refinement (`tryPermutationsForEnglish` / `checkAllPermutations`):** Once a candidate key crosses a confidence threshold (`score > 300` in ciphertext-only mode, or `>= 4` matching characters in known-plaintext mode), the engine evaluates all $N!$ character permutations to lock onto the exact keyword spelling.
- **Cubic-Weighted Dictionary Scoring (`scoreText`):** Evaluates candidate plaintexts against an embedded ~500-word English lexicon, awarding $\text{length}^3 \times 10$ points per matched word (plus a `10,000`-point exact-match bonus) so multi-letter words heavily outweigh accidental two-letter digraph coincidences.

## How to Compile & Run

Because the source file declares `package javaapplication4;`, compile with `-d .` so Java generates the matching package directory automatically:

```bash
javac -d . JavaApplication4.java
java javaapplication4.JavaApplication4
