package Model;

/**
 * Lưu thông tin phiên đăng nhập hiện tại của Sinh viên hoặc Nhân viên KTX.
 */
public class UserSession {
    /** Phân biệt đăng nhập sinh viên bằng mã sinh viên và đăng nhập nhân viên bằng tên tài khoản. */
    public enum AccountType {
        SINH_VIEN,
        NHAN_VIEN
    }

    private final AccountType accountType;
    private final String id;          // MaSV hoặc MaNV
    private final String username;    // MaSV hoặc TenTK
    private final String fullName;
    private final String role;        // "SINHVIEN" hoặc ADMIN / HOSO / THUNGAN / QUANLY
    private final String extraInfo;   // Lớp/Khoa hoặc Chức vụ
    private final String gender;      // Nam / Nữ

    public UserSession(AccountType accountType, String id, String username,
                       String fullName, String role, String extraInfo) {
        this(accountType, id, username, fullName, role, extraInfo, "");
    }

    public UserSession(AccountType accountType, String id, String username,
                       String fullName, String role, String extraInfo, String gender) {
        this.accountType = accountType;
        this.id = id;
        this.username = username;
        this.fullName = fullName;
        this.role = role;
        this.extraInfo = extraInfo;
        this.gender = gender == null ? "" : gender;
    }

    public AccountType getAccountType() { return accountType; }
    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getRole() { return role; }
    public String getExtraInfo() { return extraInfo; }
    public String getGender() { return gender; }
}
