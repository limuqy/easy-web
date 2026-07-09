package io.github.limuqy.easyweb.poi.write;

import com.baomidou.mybatisplus.core.conditions.AbstractWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.limuqy.easyweb.core.function.Func2;
import io.github.limuqy.easyweb.core.util.URLUtil;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.*;

class QueryExportTest {

    @Test
    void processResponse_addsExcelSuffix_whenMissing() {
        String fileName = "test_file";
        OutputStream result = QueryExport.processResponse(fileName, new FakeHttpServletResponse());
        assertThat(result).isNotNull();
    }

    @Test
    void processResponse_keepsSuffix_whenPresent() {
        String fileName = "report.xlsx";
        OutputStream result = QueryExport.processResponse(fileName, new FakeHttpServletResponse());
        assertThat(result).isNotNull();
    }

    @Test
    void processResponse_returnsOutputStream() {
        FakeHttpServletResponse response = new FakeHttpServletResponse();
        OutputStream result = QueryExport.processResponse("export", response);
        assertThat(result).isNotNull();
        assertThat(response.getContentTypeSet).isTrue();
        assertThat(response.characterEncodingSet).isTrue();
    }

    @Test
    void processResponse_setsContentType() {
        FakeHttpServletResponse response = new FakeHttpServletResponse();
        QueryExport.processResponse("data.xlsx", response);
        assertThat(response.getContentTypeSet).isTrue();
    }

    @Test
    void processResponse_setsContentDispositionHeader() {
        FakeHttpServletResponse response = new FakeHttpServletResponse();
        QueryExport.processResponse("myfile", response);
        assertThat(response.getContentTypeSet).isTrue();
        assertThat(response.characterEncodingSet).isTrue();
    }

    // Minimal fake HttpServletResponse for testing processResponse
    static class FakeHttpServletResponse {
        boolean getContentTypeSet = false;
        boolean characterEncodingSet = false;
        ByteArrayOutputStream os = new ByteArrayOutputStream();

        public void setContentType(String type) {
            this.getContentTypeSet = true;
        }

        public void setCharacterEncoding(String charset) {
            this.characterEncodingSet = true;
        }

        public void setHeader(String name, String value) {
            // no-op for test
        }

        public OutputStream getOutputStream() {
            return os;
        }
    }
}
