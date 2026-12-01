# GC2ASM

Converts gas chromatography data from Agilent ChemStation into Allotrope Simple Model (ASM) documents for the gas chromatography technique.

## Language

### ChemStation side

**Signal**:
One detector's recording for the injection, as ChemStation names it (`TCD2 B, Back Signal`), read from its signal file and its integration results in Result.xml. Each Signal becomes one Measurement.
_Avoid_: Channel (Empower's word), trace

**Signal unit**:
The unit ChemStation reports a signal in, possibly scaled, as in `25 µV` (values are then counts of 25 µV) or `pA`. Never written to the ASM Document: values are converted from it to the ASM unit.
_Avoid_: YUnits, raw unit

### ASM side

**ASM Document**:
The JSON produced from one ChemStation acquisition (a result folder or a single signal file), valid against the ASM gas chromatography schema.
_Avoid_: Allotrope file, export

**Measurement**:
The part of an ASM Document holding one detector signal's data for the injection: its Chromatogram and its peaks.
_Avoid_: Measurement document (in prose)

**Chromatogram**:
One detector signal over retention time, written in its Measurement as the chromatogram data cube, in the ASM unit.
_Avoid_: Datacube, trace, signal (for the written data)

**ASM unit**:
The unit the ASM schema imposes on a Measurement's Chromatogram and peaks for what its detector measures: `pA` for an electric current, `mV` for a voltage. A signal in any other kind of unit is refused rather than written in a false unit.
_Avoid_: Target unit, standard unit
