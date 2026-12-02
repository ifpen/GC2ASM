# GC2ASM

Domain vocabulary lives in `CONTEXT.md`.

## Fixtures set the scope

Code handles what the ChemStation files in `src/test/resources` contain. Each guard, fallback, accepted format or error path exists because a fixture needs it.

- To cover a new case, add the real ChemStation file that shows it to `src/test/resources` first, then write the failing test against it, then the fix. A stub, or a configuration stripped down until a fixture fails, does not show a case.
- A hazard you spot that no fixture shows goes in the issue or PR as a note for the maintainer to decide on, and the code stays as the fixtures need it.
- Guards already in the code stay; removing one is its own decision.

## Output caveats

`docs/output-caveats.md` tells consumers where an ASM Document does not mean what it shows. A change that writes a placeholder, or knowingly leaves the output wrong or incomplete, adds or updates its caveat there; the fix that ends it removes the caveat.
