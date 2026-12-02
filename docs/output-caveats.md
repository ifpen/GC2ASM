# Output caveats

Where an ASM Document written by GC2ASM does not mean what it shows. Read this before trusting converted values.

## Placeholders and error documents

The ASM schema requires some values that ChemStation does not always give. GC2ASM then writes a **placeholder** so the document stays valid, and adds an `error document` to the same measurement document's `error aggregate document`. Its `error feature` names the field holding the placeholder, and its `error` says why the true value is unknown.

A value is real only if no error document in its measurement document names it. Check the `error aggregate document` before using any of the fields below.

## Injection volume

`injection volume setting` is written as `0 µL`, with an error document whose `error feature` is `injection volume setting`, when the volume is unknown:

- **Single signal file** (`.ch` only): the file does not record the injection volume.
- **Negative `InjVolume` in Result.xml**, such as `-2`: ChemStation writes a negative number when it has no volume to give.
- **No readable `InjVolume` in Result.xml**.

## Single signal file

A document converted from a `.ch` file alone, without its result folder:

- is **not valid** against the ASM schema: its device document list is empty and its measurement document has no `device control aggregate document`;
- has an empty `injection identifier` and an empty `asset management identifier`: the file records neither;
- has an empty peak list: integration results live in Result.xml;
- has no column information, as below.

## Column without acq.txt

Column details come from `acq.txt`. A conversion without one (a single signal file, or a result folder that has no `acq.txt`) writes a chromatography column document holding only `chromatography column serial number` `N/A`, which is not a real serial number.
