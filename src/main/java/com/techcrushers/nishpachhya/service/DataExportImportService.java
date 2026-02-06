package com.techcrushers.nishpachhya.service;

import java.io.InputStream;
import java.io.Writer;
import java.util.List;

public interface DataExportImportService {
    void exportStudents(Writer writer);

    void importStudents(InputStream inputStream);

    void exportUniversities(Writer writer);

    void importUniversities(InputStream inputStream);

    void exportConsultancies(Writer writer);

    void importConsultancies(InputStream inputStream);
}
