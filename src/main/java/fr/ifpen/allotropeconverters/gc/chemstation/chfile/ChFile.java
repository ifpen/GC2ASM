package fr.ifpen.allotropeconverters.gc.chemstation.chfile;

import fr.ifpen.allotropeconverters.gc.chemstation.domain.SignalUnit;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.List;

import static fr.ifpen.allotropeconverters.gc.chemstation.chfile.ReadHelpers.readMetadataTime;
import static fr.ifpen.allotropeconverters.gc.chemstation.chfile.ReadHelpers.readStringAtPosition;

/**
 * ChFile is an abstract class that serves as the base class for extracting and processing
 * chromatographic data from binary .ch files. The .ch files typically store metadata and
 * data points related to chromatographic experiments, which this class facilitates reading,
 * parsing, and converting to the ASM unit of their Signal unit (picoampere for an FID, millivolt for a TCD).
 * <p>
 * This class manages:
 * - Metadata reading, including start time, end time, units, detector details, operator information, method,
 *   sample name, and injection date/time, among others.
 * - Conversion of the values to the ASM unit, see {@link #toAsm(double)}.
 * <p>
 * Subclasses of ChFile must implement specific parsing logic for different .ch file variants through the
 * `parseData` method.
 */
public abstract class ChFile {

    protected final int dataStart; // Has no use for now
    protected final int startTimePosition;
    protected final int endTimePosition;
    protected final int unitsPosition;
    protected final int yOffsetPosition;
    protected final int yScalingPosition;
    protected final int detectorPosition;
    protected final int operatorPosition;
    protected final int methodPosition;
    protected final int sampleNamePosition;
    protected final int injectionDateTimePosition;

    protected List<Double> values;
    protected Float startTime;
    protected Float endTime;
    protected SignalUnit signalUnit;
    protected Double yScaling;
    protected Double yOffset;
    protected String detector;
    protected String operator;
    protected String method;
    protected String sampleName;
    protected String injectionDateTime;

    protected ChFile(RandomAccessFile input, int dataStart, int startTimePosition, int endTimePosition, int unitsPosition,
                     int yOffsetPosition, int yScalingPosition, int detectorPosition, int operatorPosition, int methodPosition,
                     int sampleNamePosition, int injectionDateTimePosition) throws IOException {
        this.dataStart = dataStart;
        this.startTimePosition = startTimePosition;
        this.endTimePosition = endTimePosition;
        this.unitsPosition = unitsPosition;
        this.yOffsetPosition = yOffsetPosition;
        this.yScalingPosition = yScalingPosition;
        this.detectorPosition = detectorPosition;
        this.operatorPosition = operatorPosition;
        this.methodPosition = methodPosition;
        this.sampleNamePosition = sampleNamePosition;
        this.injectionDateTimePosition = injectionDateTimePosition;

        readMetadata(input);
        parseData(input);
    }

    protected abstract void parseData(RandomAccessFile input) throws IOException;

    /**
     * Returns the values found in the .ch file, in the ASM unit of its Signal unit.
     */
    public List<Double> getValues() {
        return values;
    }

    public Float getStartTime() {
        return startTime;
    }

    public Float getEndTime() {
        return endTime;
    }

    public String getDetector() {
        return detector;
    }

    /**
     * Names the detector when the header doesn't (some v181 files leave it empty).
     */
    void nameDetectorIfMissing(String name) {
        if (detector == null || detector.isBlank()) {
            detector = name;
        }
    }

    public String getOperator() {
        return operator;
    }

    public String getMethod() {
        return method;
    }

    public String getSampleName() {
        return sampleName;
    }

    public String getInjectionDateTime() {
        return injectionDateTime;
    }

    /**
     * The unit the file reports its signal in, and the ASM unit {@link #getValues()} are in.
     */
    public SignalUnit getSignalUnit() {
        return signalUnit;
    }

    /**
     * Converts a value as stored in the file to the ASM unit: the stored value times {@code yScaling} counts the Signal
     * unit (for {@code 25 µV}, counts of 25 µV).
     */
    protected double toAsm(double stored) {
        return signalUnit.toAsm(stored * yScaling);
    }

    private void readMetadata(RandomAccessFile input) throws IOException {
        startTime = readMetadataTime(input, startTimePosition);
        endTime = readMetadataTime(input, endTimePosition);


        input.seek(yOffsetPosition);
        yOffset = input.readDouble();
        if (yOffset != 0) {
            // No file with an offset has been seen, nor any parser that reads it: its unit (scaled or not, µV or mV) is unknown.
            throw new IllegalArgumentException("Unsupported signal offset: " + yOffset
                    + " (only files without one are known); please open an issue at https://github.com/ifpen/GC2ASM/issues with this file");
        }

        input.seek(yScalingPosition);
        yScaling = input.readDouble();

        signalUnit = SignalUnit.parse(tryReadUnit(input, 10));

        detector = readStringAtPosition(input, detectorPosition, true);

        operator = readStringAtPosition(input, operatorPosition, true);
        method = readStringAtPosition(input, methodPosition, true);
        sampleName = readStringAtPosition(input, sampleNamePosition, true);
        injectionDateTime = readStringAtPosition(input, injectionDateTimePosition, true);
    }

    /**
     * Looks for the unit in up to {@code maxSlots} 16-byte slots from {@code unitsPosition}, and returns the first that
     * is not empty, or an empty string if none is.
     */
    private String tryReadUnit(RandomAccessFile input, int maxSlots) {
        for (long slot = 0; slot < maxSlots; slot++) {
            try {
                String readUnit = readStringAtPosition(input, unitsPosition + (slot * 16), true);
                if (!readUnit.isEmpty()) {
                    return readUnit;
                }
            } catch (IOException e) {
                // Not a readable string: try the next slot.
            }
        }
        return "";
    }
}
