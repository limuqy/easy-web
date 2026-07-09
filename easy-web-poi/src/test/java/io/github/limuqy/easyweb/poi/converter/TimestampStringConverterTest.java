package io.github.limuqy.easyweb.poi.converter;

import cn.idev.excel.enums.CellDataTypeEnum;
import cn.idev.excel.metadata.data.WriteCellData;
import org.junit.jupiter.api.Test;

import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.*;

class TimestampStringConverterTest {

    @Test
    void supportJavaTypeKey_returnsTimestamp() {
        TimestampStringConverter converter = new TimestampStringConverter();
        assertThat(converter.supportJavaTypeKey()).isEqualTo(Timestamp.class);
    }

    @Test
    void supportExcelTypeKey_returnsString() {
        TimestampStringConverter converter = new TimestampStringConverter();
        assertThat(converter.supportExcelTypeKey()).isEqualTo(CellDataTypeEnum.STRING);
    }

    @Test
    void convertToExcelData_withTimestamp_returnsWriteCellData() {
        TimestampStringConverter converter = new TimestampStringConverter();
        Timestamp ts = Timestamp.valueOf("2024-01-15 10:30:00");
        WriteCellData<String> result = converter.convertToExcelData(ts, null, null);
        assertThat(result).isNotNull();
        assertThat(result.getType()).isEqualTo(CellDataTypeEnum.STRING);
    }

    @Test
    void convertToExcelData_withCustomFormat_returnsWriteCellData() {
        TimestampStringConverter converter = new TimestampStringConverter(
                DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        Timestamp ts = Timestamp.valueOf("2024-06-01 15:00:00");
        WriteCellData<String> result = converter.convertToExcelData(ts, null, null);
        assertThat(result).isNotNull();
        assertThat(result.getType()).isEqualTo(CellDataTypeEnum.STRING);
    }

    @Test
    void defaultConstructor_setsNoZoneOrFormat() {
        TimestampStringConverter converter = new TimestampStringConverter();
        assertThat(converter.getZoneId()).isNull();
        assertThat(converter.getDateTimeFormatter()).isNull();
    }

    @Test
    void zoneIdConstructor_setsZoneId() {
        TimestampStringConverter converter = new TimestampStringConverter("Asia/Shanghai");
        assertThat(converter.getZoneId()).isEqualTo("Asia/Shanghai");
        assertThat(converter.getDateTimeFormatter()).isNull();
    }

    @Test
    void dateTimeFormatterConstructor_setsFormatter() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        TimestampStringConverter converter = new TimestampStringConverter(fmt);
        assertThat(converter.getDateTimeFormatter()).isEqualTo(fmt);
        assertThat(converter.getZoneId()).isNull();
    }

    @Test
    void getter_setter_zoneId_works() {
        TimestampStringConverter converter = new TimestampStringConverter();
        converter.setZoneId("UTC");
        assertThat(converter.getZoneId()).isEqualTo("UTC");
    }

    @Test
    void getter_setter_dateTimeFormatter_works() {
        TimestampStringConverter converter = new TimestampStringConverter();
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        converter.setDateTimeFormatter(fmt);
        assertThat(converter.getDateTimeFormatter()).isEqualTo(fmt);
    }
}
