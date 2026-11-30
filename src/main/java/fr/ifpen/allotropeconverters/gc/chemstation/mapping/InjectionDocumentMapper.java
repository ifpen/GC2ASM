package fr.ifpen.allotropeconverters.gc.chemstation.mapping;

import fr.ifpen.allotropeconverters.allotrope_models.gc.GcInjectionDocument;
import fr.ifpen.allotropeconverters.allotrope_models.MicrolitersQuantityValue;
import fr.ifpen.allotropeconverters.gc.chemstation.chfile.ChFile;
import fr.ifpen.allotropeconverters.gc.chemstation.domain.Volume;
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

    public GcInjectionDocument toInjectionDocument(ResultXmlReader.ResultData resultData) {
        GcInjectionDocument injection = new GcInjectionDocument();

        injection.setInjectionIdentifier(resultData.injectionIdentifier());
        injection.setInjectionTime(resultData.injectionDateTime());

        MicrolitersQuantityValue volumeSetting = new MicrolitersQuantityValue();
        volumeSetting.setUnit(MicrolitersQuantityValue.UnitEnum.Micro_L);
        volumeSetting.setValue(Volume.fromText(resultData.injectionVolumeText()).microliters());

        injection.setInjectionVolumeSetting(volumeSetting);
        return injection;
    }

    public GcInjectionDocument toInjectionDocument(ChFile chFile){
        GcInjectionDocument injectionDocument = new GcInjectionDocument();
        MicrolitersQuantityValue injectionVolumeSetting = new MicrolitersQuantityValue();
        injectionVolumeSetting.setValue(Double.NaN);
        injectionVolumeSetting.setUnit(MicrolitersQuantityValue.UnitEnum.Micro_L);
        injectionDocument.setInjectionVolumeSetting(injectionVolumeSetting);
        injectionDocument.setInjectionIdentifier("");

        injectionDocument.setInjectionTime(getInjectionDateInstant(chFile.getInjectionDateTime()));

        return injectionDocument;
    }

    private OffsetDateTime getInjectionDateInstant(String injectionDateString) {
        LocalDateTime injectionDate = new ChemstationDateResolver(this.dateTimeFormatters).getLocalDateTime(injectionDateString);
        if (injectionDate == null) {
            throw new IllegalArgumentException("Injection date has an unknown format. Original string is: '" + injectionDateString + "'");
        }
        return injectionDate.atZone(timeZone).toOffsetDateTime();
    }
}
