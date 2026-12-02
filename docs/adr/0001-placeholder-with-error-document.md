# A required value that is unknown is written as a placeholder with an error document

The ASM gas chromatography schema (REC/2026/09) requires some values that ChemStation does not always give: the first is `injection volume setting`, required in every `injection document` and unknown for a single `.ch` file or a negative `InjVolume`. Its `value` must be a JSON number.

We write a placeholder number (`0` for the injection volume) and add an `error document` to the measurement document's `error aggregate document`, with `error feature` naming the field and `error` saying why it is unknown. The error aggregate document is the schema's own place for a value that could not be obtained, so the document stays valid and a reader that checks it gets the truth.

## Considered options

- **NaN** (what GC2ASM wrote before): Jackson writes `"NaN"`, a string, which the schema rejects and number-typed readers choke on.
- **Leave the field out**: no false value, but the document fails the schema on a missing required property.
- **Refuse to convert**: would end every `.ch`-only conversion, which can never know the volume.
- **Volume supplied by the caller**: true and valid, but asks the caller for something they may not know; can still be added on top of this when a caller needs it.

## Consequences

A reader that ignores error documents takes the placeholder for a real value. The placeholder is chosen to look unlike one (`0 µL` is no injection), and `docs/output-caveats.md` tells consumers to check the error aggregate document. Not a negative number: ChemStation itself uses those as stand-ins (`-2`), which is how one was once written as a real volume.

The next required value found unknown follows the same rule.
