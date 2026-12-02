package fr.ifpen.allotropeconverters.gc.chemstation.mapping;

import fr.ifpen.allotropeconverters.allotrope_models.ErrorAggregateDocument;
import fr.ifpen.allotropeconverters.allotrope_models.ErrorDocument;
import fr.ifpen.allotropeconverters.allotrope_models.gc.GcInjectionDocument;
import fr.ifpen.allotropeconverters.allotrope_models.MicrolitersQuantityValue;
import fr.ifpen.allotropeconverters.allotrope_models.gc.GcMeasurementDocument;
import fr.ifpen.allotropeconverters.gc.chemstation.chfile.ChFile;
import fr.ifpen.allotropeconverters.gc.chemstation.domain.InjectionVolume;
import fr.ifpen.allotropeconverters.gc.chemstation.infra.ResultXmlReader;
import fr.ifpen.allotropeconverters.gc.chemstation.utils.ChemstationDateResolver;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static fr.ifpen.allotropeconverters.gc.chemstation.utils.ChemstationDateResolver.DEFAULT_DATE_TIME_FORMATTERS;

public class InjectionDocumentMapper {

    private static final ZoneId DEFAULT_ZONE_ID = ZoneOffset.UTC;

    /** Written where the injection volume is unknown, since the ASM schema requires one: see docs/adr/0001-placeholder-with-error-document.md. */
    static final double PLACEHOLDER_MICROLITERS = 0.0;
    static final String INJECTION_VOLUME_SETTING = "injection volume setting";

    private final ZoneId timeZone;
    private final List<DateTimeFormatter> dateTimeFormatters;

    public InjectionDocumentMapper() {
        this(DEFAULT_ZONE_ID);
    }

    public InjectionDocumentMapper(ZoneId timeZone) {
        this(timeZone, DEFAULT_DATE_TIME_FORMATTERS);
    }

    public InjectionDocumentMapper(ZoneId timeZone, List<DateTimeFormatter> defaultDateTimeFormatters) {
        this.timeZone = timeZone;
        this.dateTimeFormatters = defaultDateTimeFormatters;
    }

    /** Sets the measurement's injection document from Result.xml. */
    public void setInjection(GcMeasurementDocument measurement, ResultXmlReader.ResultData resultData) {
        GcInjectionDocument injection = new GcInjectionDocument();

        injection.setInjectionIdentifier(resultData.injectionIdentifier());
        injection.setInjectionTime(resultData.injectionDateTime());

        measurement.setInjectionDocument(injection);
        setVolume(measurement, InjectionVolume.fromResultXml(resultData.injectionVolumeText()));
    }

    /** Sets the measurement's injection document from a single signal file. */
    public void setInjection(GcMeasurementDocument measurement, ChFile chFile) {
        GcInjectionDocument injectionDocument = new GcInjectionDocument();
        injectionDocument.setInjectionIdentifier("");

        injectionDocument.setInjectionTime(getInjectionDateInstant(chFile.getInjectionDateTime()));

        measurement.setInjectionDocument(injectionDocument);
        setVolume(measurement, InjectionVolume.ofSignalFile());
    }

    /** A known volume is written as is; an unknown one as the placeholder, with an error document naming it. */
    private static void setVolume(GcMeasurementDocument measurement, InjectionVolume volume) {
        MicrolitersQuantityValue volumeSetting = new MicrolitersQuantityValue();
        volumeSetting.setUnit(MicrolitersQuantityValue.UnitEnum.Micro_L);
        if (volume instanceof InjectionVolume.Known known) {
            volumeSetting.setValue(known.microliters());
        } else if (volume instanceof InjectionVolume.Unknown unknown) {
            volumeSetting.setValue(PLACEHOLDER_MICROLITERS);
            addError(measurement, unknown.reason(), INJECTION_VOLUME_SETTING);
        }
        measurement.getInjectionDocument().setInjectionVolumeSetting(volumeSetting);
    }

    private static void addError(GcMeasurementDocument measurement, String error, String feature) {
        if (measurement.getErrorAggregateDocument() == null) {
            measurement.setErrorAggregateDocument(new ErrorAggregateDocument());
        }
        measurement.getErrorAggregateDocument().addErrorDocumentItem(new ErrorDocument().error(error).errorFeature(feature));
    }

    private OffsetDateTime getInjectionDateInstant(String injectionDateString) {
        LocalDateTime injectionDate = new ChemstationDateResolver(this.dateTimeFormatters).getLocalDateTime(injectionDateString);
        if (injectionDate == null) {
            throw new IllegalArgumentException("Injection date has an unknown format. Original string is: '" + injectionDateString + "'");
        }
        return injectionDate.atZone(timeZone).toOffsetDateTime();
    }
}
