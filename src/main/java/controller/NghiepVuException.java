package controller;

/**
 * Ngoại lệ nghiệp vụ dùng để báo lỗi vi phạm quy tắc xử lý hoặc dữ liệu đầu vào
 * và trả thông báo thân thiện về cho người dùng.
 */
public class NghiepVuException extends RuntimeException {
    /** Tạo ngoại lệ nghiệp vụ với thông báo lỗi. */
    public NghiepVuException(String message) {
        super(message);
    }

    /** Tạo ngoại lệ nghiệp vụ kèm ngoại lệ gốc gây ra lỗi. */
    public NghiepVuException(String message, Throwable cause) {
        super(message, cause);
    }
}
