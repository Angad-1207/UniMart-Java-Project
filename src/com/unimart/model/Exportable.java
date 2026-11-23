package com.unimart.model;

import java.io.IOException;

/**
 * Interface for classes that can export their data to CSV files.
 * Implemented by ReportService.
 * Covers: Lectures 9–10 — Interfaces.
 */
public interface Exportable {

    void exportToCSV(String filePath) throws IOException;
}
