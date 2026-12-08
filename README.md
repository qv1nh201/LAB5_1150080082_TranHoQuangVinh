# LAB 4: Trao đổi khóa Diffie–Hellman và TCP Socket (`LAB4_DHSocket`)

Dự án thực hành học phần **An toàn và Bảo mật Thông tin**, triển khai giao thức trao đổi khóa **Diffie–Hellman (2048-bit)** kết hợp mã hóa đối xứng (**DES-CBC** và **AES-GCM**), truyền thông bảo mật qua **TCP Socket** (CLI & Java Swing) và ghi nhật ký sự kiện vào **Microsoft SQL Server**.

---

## 1. Tính năng chính

* **Bài 4.1 – Diffie–Hellman & DESCS:**
  * `frm_Alice` & `frm_Bob`: Tạo cặp khóa DH 2048-bit (dùng chung tham số $p, g$), trao đổi khóa công khai qua thư mục cục bộ `data_lab4/` (`A.pub`, `B.pub`), tính bí mật chung, so sánh dấu vân tay **SHA-256** (chống MITM) và dẫn xuất khóa **DES 8 byte** (`A.txt`, `B.txt`).
  * `frm_DESCS`: Mã hóa/giải mã văn bản tiếng Việt (UTF-8) bằng **DES/CBC/PKCS5Padding** sử dụng khóa chung của Alice/Bob; hỗ trợ lưu và mở bản mã `.txt`.
* **Bài 4.2 – Diffie–Hellman qua TCP Socket (AES-GCM):**
  * Giao thức bắt tay DH tự động khi kết nối TCP (cổng mặc định `12345`), dẫn xuất khóa phiên **AES-128** và mã hóa toàn bộ thông điệp bằng **AES/GCM/NoPadding**.
  * Hỗ trợ cả chế độ dòng lệnh (`socket_Server`, `socket_Client`) và giao diện Swing đa luồng (`frm_socket_Server` dùng `ServerWorker`, `frm_socket_Client`).
* **Lưu lịch sử thao tác trên SQL Server:**
  * `frm_KetNoiSQL`: Cấu hình và kiểm tra kết nối JDBC tới SQL Server (mật khẩu chỉ lưu trong bộ nhớ khi chạy).
  * `frm_LichSu`: Hiển thị 50 sự kiện gần nhất từ bảng `dbo.EventHistory` (chỉ lưu tác nhân, thao tác, trạng thái `SUCCESS`/`FAIL`; **không** lưu bản rõ, khóa riêng hay bí mật chung).

---

## 2. Yêu cầu môi trường

* **JDK:** Java 17 trở lên
* **Build Tool:** Apache Maven (tự động tải `com.microsoft.sqlserver:mssql-jdbc:12.8.1.jre11`)
* **IDE:** Apache NetBeans (hoặc IntelliJ IDEA / VS Code)
* **CSDL:** Microsoft SQL Server (bật **Mixed Mode Authentication** và **TCP/IP** trên cổng `14333`) + SSMS

---

## 3. Cấu trúc thư mục

```text
LAB4_DHSocket/
├── pom.xml
├── data_lab4/                  # Tự động tạo khi chạy (lưu A.pub, B.pub, A.txt, B.txt)
└── src/main/java/week_04/
    ├── CryptoUtil.java         # DH 2048-bit, SHA-256, DES-CBC, AES-GCM
    ├── LocalExchange.java      # Đọc/ghi khóa công khai và khóa DES trong data_lab4/
    ├── FileTextIO.java         # Hộp thoại mở/lưu tệp .txt (UTF-8)
    ├── DbConfig.java           # Quản lý kết nối JDBC SQL Server
    ├── HistoryDao.java         # Truy vấn INSERT/SELECT bảng dbo.EventHistory
    ├── SocketProtocol.java     # Giao thức bắt tay DH + kênh truyền AES-GCM
    ├── ServerWorker.java       # Luồng nền cho TCP Socket Server (Swing)
    ├── socket_Server.java      # TCP Server chế độ dòng lệnh (CLI)
    ├── socket_Client.java      # TCP Client chế độ dòng lệnh (CLI)
    ├── frm_Menu.java           # Cửa sổ chính (Main Class)
    ├── frm_Alice.java          # Giao diện Alice (DH)
    ├── frm_Bob.java            # Giao diện Bob (DH)
    ├── frm_DESCS.java          # Giao diện mã hóa/giải mã DES
    ├── frm_socket_Server.java  # Giao diện TCP Socket Server
    ├── frm_socket_Client.java  # Giao diện TCP Socket Client
    ├── frm_KetNoiSQL.java      # Giao diện cấu hình kết nối SQL Server
    └── frm_LichSu.java         # Giao diện xem bảng dbo.EventHistory
```

---

## 4. Hướng dẫn cài đặt và chạy

### Bước 1: Khởi tạo SQL Server
1. Mở **SSMS** bằng Windows Authentication.
2. Chạy script tạo database `LAB4_DHSocket` và bảng `dbo.EventHistory`.
3. Chạy script tạo tài khoản `lab4_user` (mật khẩu mặc định: `LabUser@2026`) và cấp quyền `SELECT, INSERT` trên `dbo.EventHistory`.
4. Kiểm tra đăng nhập vào `127.0.0.1,14333` bằng `lab4_user` (tích chọn *Trust server certificate*).

### Bước 2: Build và chạy chương trình
1. Mở project `LAB4_DHSocket` trong NetBeans.
2. Nhấp phải project chọn **Clean and Build** (`Shift + F11`) để tải thư viện `mssql-jdbc`.
3. Bấm **Run Project** (`F6`) để mở cửa sổ chính `frm_Menu`.

---

## 5. Trình tự kiểm thử (Test)

1. **Kết nối SQL Server:** Mở **Kết nối SQL Server** → nhập mật khẩu `LabUser@2026` → bấm **Test Connection**.
2. **Bài 4.1 (Alice – Bob – DESCS):**
   * Mở cùng lúc `4.1 Alice` và `4.1 Bob`.
   * Thực hiện theo thứ tự: **Alice's Key Generate** → **Bob's Key Generate** → **Bob's Key Display** (Alice) & **Alice's Key Display** (Bob) → **Make Secret Key** (kiểm tra Vân tay SHA-256 giống nhau) → **Encrypt Secret Key** (kiểm tra Khóa DES HEX giống nhau).
   * Mở `4.1 DESCS` → **Open Alice's Key** → nhập Plaintext → **Encrypt** → xóa Plaintext → **Open Bob's Key** → **Decrypt** (khôi phục đúng bản rõ).
3. **Bài 4.2 (TCP Socket):**
   * Mở `4.2 Socket Server` → bấm **Start** (chọn *Allow access* nếu Windows Firewall hỏi).
   * Mở `4.2 Socket Client` → bấm **Connect** (kiểm tra vân tay khóa AES khớp với Server) → nhập thông điệp tiếng Việt có dấu → **Send to Server**.
4. **Kiểm tra lịch sử:** Bấm **Xem lịch sử** trên `frm_Menu` hoặc chạy câu lệnh `SELECT TOP (20) * FROM dbo.EventHistory ORDER BY id DESC;` trong SSMS.

---

## 6. Lưu ý bảo mật
* Khóa riêng (Private Key) của Alice và Bob **chỉ tồn tại trong RAM**, tuyệt đối không ghi ra đĩa.
* Mật khẩu SQL Server được đọc dưới dạng `char[]` từ `JPasswordField` và không lưu cứng trong mã nguồn.
* Bảng `dbo.EventHistory` chỉ lưu metadata sự kiện thao tác, không lưu thông điệp hay khóa mã hóa.