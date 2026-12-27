package ui;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** CSV UTF-8, hỗ trợ dấu phẩy, dấu nháy và xuống dòng trong ô. */
final class StudentCsv {
    // Thứ tự các cột dùng chung khi xuất tệp, đọc tệp và hiển thị bảng xem.
    static final String[] HEADER = {"Mã SV","Họ tên","Giới tính","Điện thoại","Email","Lớp","Khoa","Ưu tiên","Giảm (%)"};

    /** Ghi CSV UTF-8 vào tệp tạm trước khi thay tệp đích, tránh ghi dở tệp đích nếu việc ghi bị lỗi. */
    static void write(Path path, List<String[]> rows) throws IOException {
        Path temp = Files.createTempFile(path.toAbsolutePath().getParent(), "students-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                // Dấu BOM giúp phần mềm bảng tính nhận mã hóa UTF-8.
                writer.write('\uFEFF');
                writeRow(writer, HEADER);
                for (String[] row : rows) writeRow(writer, row);
            }
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    /** Bao mỗi ô bằng dấu nháy kép và ghi hai dấu nháy cho mỗi dấu nháy có trong dữ liệu. */
    private static void writeRow(Writer writer, String[] row) throws IOException {
        for (int i = 0; i < row.length; i++) {
            if (i > 0) writer.write(',');
            writer.write("\"");
            writer.write(row[i].replace("\"", "\"\""));
            writer.write("\"");
        }
        writer.write("\r\n");
    }

    /** Đọc CSV UTF-8, kiểm tra tiêu đề, số cột, mã sinh viên và tỷ lệ miễn giảm trước khi trả dữ liệu. */
    static List<String[]> read(Path path) throws IOException {
        List<String[]> records = new ArrayList<>();
        // Gom từng ô vào bản ghi hiện tại. Một ô có thể chứa ký tự xuống dòng.
        List<String> row = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        // Phân biệt đang đọc nội dung trong dấu nháy và vừa đọc dấu nháy đóng.
        boolean quoted = false;
        boolean closed = false;
        try (PushbackReader reader = new PushbackReader(Files.newBufferedReader(path, StandardCharsets.UTF_8), 1)) {
            int ch = reader.read();
            if (ch != '\uFEFF' && ch != -1) reader.unread(ch);
            // Chỉ coi dấu phẩy hoặc xuống dòng là dấu phân cách khi ở ngoài dấu nháy.
            while ((ch = reader.read()) != -1) {
                if (quoted) {
                    if (ch == '"') {
                        int next = reader.read();
                        if (next == '"') cell.append('"');
                        else {
                            quoted = false;
                            closed = true;
                            if (next != -1) reader.unread(next);
                        }
                    } else cell.append((char) ch);
                } else if (ch == ',' || ch == '\n' || ch == '\r') {
                    row.add(cell.toString());
                    cell.setLength(0);
                    closed = false;
                    if (ch != ',') {
                        if (ch == '\r') {
                            int next = reader.read();
                            if (next != '\n' && next != -1) reader.unread(next);
                        }
                        records.add(row.toArray(String[]::new));
                        row.clear();
                    }
                } else if (ch == '"' && cell.isEmpty() && !closed) {
                    quoted = true;
                } else {
                    if (closed || ch == '"') throw new IOException("Dấu nháy CSV không hợp lệ.");
                    cell.append((char) ch);
                }
            }
        }
        if (quoted) throw new IOException("Thiếu dấu nháy đóng trong CSV.");
        // Giữ lại bản ghi cuối nếu tệp kết thúc mà không có dấu xuống dòng.
        if (closed || !cell.isEmpty() || !row.isEmpty()) {
            row.add(cell.toString());
            records.add(row.toArray(String[]::new));
        }
        if (records.isEmpty() || !Arrays.equals(records.remove(0), HEADER))
            throw new IOException("Tiêu đề CSV phải khớp tệp xuất danh sách sinh viên.");
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < records.size(); i++) {
            String[] values = records.get(i);
            if (values.length != HEADER.length || values[0].isBlank() || values[1].isBlank())
                throw new IOException("Bản ghi " + (i + 1) + " thiếu cột, mã hoặc họ tên.");
            if (!ids.add(values[0].trim().toLowerCase(Locale.ROOT)))
                throw new IOException("Trùng mã sinh viên: " + values[0]);
            try {
                var discount = new java.math.BigDecimal(values[8]);
                if (discount.signum() < 0 || discount.compareTo(java.math.BigDecimal.valueOf(100)) > 0)
                    throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                throw new IOException("Mức giảm không hợp lệ ở bản ghi " + (i + 1));
            }
        }
        return records;
    }
}
