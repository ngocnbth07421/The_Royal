package util;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Writes a small two-sheet XLSX workbook without adding a runtime library. */
public final class RevenueExcelExporter {
    private RevenueExcelExporter() { }

    public static void export(HttpServletResponse response, Map<String, Object> stats,
                              Map<String, Object> report, String periodLabel, String rangeLabel) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"the-royal-tong-quan-doanh-thu.xlsx\"");
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        List<List<Object>> overview = new ArrayList<>();
        overview.add(List.of("Chỉ số tổng quan", "Giá trị"));
        addMetric(overview, "Tổng doanh thu đã thu", stats.get("revenueCollected"), "VND");
        addMetric(overview, "Giao dịch thanh toán thành công", stats.get("successfulPayments"), "giao dịch");
        addMetric(overview, "Tổng số đơn đặt phòng", stats.get("totalBookings"), "đơn");
        addMetric(overview, "Tổng số phòng", stats.get("totalRooms"), "phòng");
        addMetric(overview, "Tổng khách hàng", stats.get("totalCustomers"), "khách");
        addMetric(overview, "Tổng nhân viên", stats.get("totalStaff"), "nhân viên");
        addMetric(overview, "Tổng danh mục dịch vụ", stats.get("totalServices"), "dịch vụ");
        addMetric(overview, "Lượt sử dụng dịch vụ", stats.get("serviceUses"), "lượt");
        overview.add(List.of("Báo cáo doanh thu", periodLabel + " · " + rangeLabel));
        addMetric(overview, "Doanh thu trong kỳ", report.get("reportRevenueCollected"), "VND");
        addMetric(overview, "Giao dịch trong kỳ", report.get("reportPaymentCount"), "giao dịch");

        List<List<Object>> revenue = new ArrayList<>();
        revenue.add(List.of("Kỳ", "Số giao dịch thành công", "Doanh thu (VND)"));
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = (List<Map<String, Object>>) report.get("revenueRows");
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                Object countObj = row.get("count");
                Object valueObj = row.get("value");

                Number count = countObj instanceof Number
                        ? (Number) countObj : Integer.valueOf(0);

                Number value = valueObj instanceof Number
                        ? (Number) valueObj : BigDecimal.ZERO;

                revenue.add(List.of(
                        String.valueOf(row.getOrDefault("label", "")),
                        count,
                        value
                ));
            }
        }

        try (ZipOutputStream zip = new ZipOutputStream(response.getOutputStream(), StandardCharsets.UTF_8)) {
            entry(zip, "[Content_Types].xml", """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
                      <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
                      <Default Extension="xml" ContentType="application/xml"/>
                      <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
                      <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
                      <Override PartName="/xl/worksheets/sheet2.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
                    </Types>
                    """);
            entry(zip, "_rels/.rels", """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                      <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
                    </Relationships>
                    """);
            entry(zip, "xl/workbook.xml", """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
                      <sheets><sheet name="Tong quan" sheetId="1" r:id="rId1"/><sheet name="Doanh thu" sheetId="2" r:id="rId2"/></sheets>
                    </workbook>
                    """);
            entry(zip, "xl/_rels/workbook.xml.rels", """
                    <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                    <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                      <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
                      <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet2.xml"/>
                    </Relationships>
                    """);
            entry(zip, "xl/worksheets/sheet1.xml", worksheet(overview));
            entry(zip, "xl/worksheets/sheet2.xml", worksheet(revenue));
        }
    }

    private static void addMetric(List<List<Object>> rows, String label, Object value, String unit) {
        Object numeric = value == null ? BigDecimal.ZERO : value;
        rows.add(List.of(label, numeric, unit));
    }

    private static String worksheet(List<List<Object>> rows) {
        StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?><worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetData>");
        for (int r = 0; r < rows.size(); r++) {
            xml.append("<row r=\"").append(r + 1).append("\">");
            List<Object> cells = rows.get(r);
            for (int c = 0; c < cells.size(); c++) {
                Object value = cells.get(c);
                String ref = column(c + 1) + (r + 1);
                if (value instanceof Number) {
                    xml.append("<c r=\"").append(ref).append("\"><v>").append(value).append("</v></c>");
                } else {
                    xml.append("<c r=\"").append(ref).append("\" t=\"inlineStr\"><is><t xml:space=\"preserve\">")
                            .append(escape(value)).append("</t></is></c>");
                }
            }
            xml.append("</row>");
        }
        return xml.append("</sheetData></worksheet>").toString();
    }

    private static String column(int number) {
        StringBuilder name = new StringBuilder();
        while (number > 0) {
            int remainder = (number - 1) % 26;
            name.insert(0, (char) ('A' + remainder));
            number = (number - 1) / 26;
        }
        return name.toString();
    }

    private static String escape(Object value) {
        String text = String.valueOf(value);
        // XML 1.0 does not permit most C0 control characters, even when escaped.
        text = text.replaceAll("[\\u0000-\\u0008\\u000B\\u000C\\u000E-\\u001F]", "");
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }

    private static void entry(ZipOutputStream zip, String name, String content) throws IOException {
        zip.putNextEntry(new ZipEntry(name));
        zip.write(content.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }
}
