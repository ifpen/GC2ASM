# GC2ASM

Converts gas chromatography data from Agilent ChemStation into Allotrope Simple Model (ASM) documents for the gas chromatography technique.

## Language

**ASM Document**:
The JSON produced from one ChemStation acquisition (a result folder or a single signal file), valid against the ASM gas chromatography schema.
_Avoid_: Allotrope file, export

**Measurement**:
The part of an ASM Document holding one detector signal's data for the injection: its Chromatogram and its peaks.
_Avoid_: Measurement document (in prose)

**Chromatogram**:
One detector signal over retention time, written in its Measurement as the chromatogram data cube.
_Avoid_: Datacube, trace, signal (for the written data)
