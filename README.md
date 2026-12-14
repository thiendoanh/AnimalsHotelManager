# 🐾 PAWSINN — HỆ THỐNG QUẢN LÝ KHÁCH SẠN & SPA THÚ CƯNG (PET HOTEL & SPA)

> **Đồ án môn học:** Lập trình trên Điện thoại Di động (`126LTTD01`)  
> **Trường:** Đại học Đà Nẵng — Trường Đại học Sư phạm Kỹ thuật — Khoa Công nghệ số  
> **Giảng viên hướng dẫn:** ThS. Đỗ Phú Huy  
> **Nhóm thực hiện:** Nhóm 13
> - **Phạm Ngọc Phi** (`2415053122229`)
> - **Lâm Hưng Thiên Doanh** (`2415053122206`)
> - **Nguyễn Đặng Hương Lan** (`2415053122222`)
>
> **Nguyên mẫu thiết kế UI Figma:** [Figma UI PawsInn - Backup Cải tiến](https://www.figma.com/design/fKkJZmoaY6RyknUFw6KRxa/UI-PawsInn---Backup-C%E1%BA%A3i-ti%E1%BA%BFn?node-id=0-1&t=2MrK2lwJOQNiR2dn-0)

---

## 1. TỔNG QUAN & CẤU TRÚC HỆ THỐNG

**PawsInn v2.0.0** là hệ thống quản lý lưu trú, chăm sóc y tế (`Smart Care Passport`) và spa thú cưng theo mô hình POS nội bộ, bao gồm đầy đủ 4 thành phần:

```text
PawsIn/
├── app/                         # [APP ANDROID] Ứng dụng Android Native (Kotlin + XML + ViewBinding)
│   ├── src/main/java/com/ute/pawsin/
│   │   ├── *Activity.kt         # 11 Activities (Splash, Login, Main, CheckIn, RoomDetail, Checkout...)
│   │   ├── ui/                  # 6 Fragments, 7 RecyclerView Adapters, MediaHelper
│   │   ├── domain/              # BookingValidationRules (validate SĐT, cân nặng, trùng lịch, tính tiền)
│   │   ├── model/               # Models & RoomStatus Enum
│   │   └── database/
│   │       ├── room/            # Jetpack RoomDatabase (androidx.room 2.8.5 + KSP 2.3.15)
│   │       │   ├── PawsInnRoomDatabase.kt     # @Database (15 bảng, version 4)
│   │       │   ├── PawsInnConverters.kt       # @TypeConverter (RoomStatus <-> String)
│   │       │   ├── RoomDatabaseSeeder.kt      # Khởi tạo dữ liệu mẫu bằng Room DAO
│   │       │   ├── entities/PawsInnEntities.kt # 15 @Entity chuẩn 3NF + @ForeignKey + @Index
│   │       │   └── dao/PawsInnRoomDaos.kt      # 8 @Dao kiểm tra SQL lúc biên dịch
│   │       ├── daos/            # 7 lớp DAO điều phối (Room, Customer, Pet, Booking, Invoice, Inventory, CareLog)
│   │       └── PawsInnRepository.kt # Giao dịch nguyên tử roomDatabase.runInTransaction & Backup WAL
│   ├── schemas/.../4.json       # Schema JSON do Room KSP sinh tự động (đủ 15 bảng)
│   ├── src/test/                # Bộ kiểm thử JUnit 4 (7/7 PASS)
│   └── keystore/                # Keystore ký bản phát hành Release (.aab / .apk)
├── backend/                     # [ADMIN WEB & REST API] Node.js + Express + SQLite
│   ├── server.js                # REST API Server (cổng 5000)
│   ├── database.js              # Khởi tạo CSDL 15 bảng trên Node.js (node:sqlite)
│   └── public/index.html        # Giao diện Web Admin & API Test Dashboard
├── design/                      # [SQL & THIẾT KẾ HỆ THỐNG]
│   ├── schema.sql               # Script SQL DDL chuẩn 3NF (15 bảng, Foreign Keys, Indexes)
│   ├── database_erd.dbml        # Mô tả ERD định dạng DBML
│   ├── PawsInn_Database_Design.mdj # Tệp mô hình cơ sở dữ liệu StarUML
│   ├── DATABASE_DESIGN_SPEC.md  # Đặc tả chi tiết 15 thực thể & ràng buộc
│   └── report_assets/erd_15_tables.png # Hình sơ đồ ERD 15 bảng
├── build.gradle.kts             # Cấu hình Gradle gốc (AGP 9.3.2, KSP 2.3.15)
├── gradle/libs.versions.toml    # Version Catalog (Room 2.8.5, Material 1.14, Core KTX 1.19)
└── README.md                    # Hướng dẫn cài đặt & vận hành hệ thống
```

---

## 2. YÊU CẦU MÔI TRƯỜNG CÀI ĐẶT

| Thành phần | Yêu cầu tối thiểu | Khuyến nghị |
| :--- | :--- | :--- |
| **Android Studio** | Narwhal / Panda trở lên | Bản mới nhất hỗ trợ AGP 9.x |
| **JDK** | Java 17 (Temurin / JetBrains Runtime) | JDK 17 LTS |
| **Android SDK** | Min SDK 24 (Android 7.0), Target SDK 36, Compile SDK 37 | Cài đặt qua SDK Manager |
| **Node.js (cho Backend/Web Admin)** | Node.js v22+ (hỗ trợ `node:sqlite`) | Node.js v24 LTS |
| **StarUML (xem file `.mdj`)** | StarUML 6.x | Tùy chọn |

---

## 3. HƯỚNG DẪN CÀI ĐẶT & CHẠY ỨNG DỤNG ANDROID (`app/`)

### Cách 1: Mở và chạy trực tiếp bằng Android Studio
1. Giải nén file zip mã nguồn và mở thư mục gốc bằng **Android Studio** (`File -> Open`).
2. Chờ Android Studio tự động tải thư viện qua Gradle Sync (`androidx.room` 2.8.5, `ksp` 2.3.15, Material Components).
3. Kết nối điện thoại Android thật (bật USB Debugging) hoặc mở máy ảo Emulator (API 24+).
4. Nhấn **Run (`Shift + F10`)** để cài đặt và khởi chạy ứng dụng **PawsInn**.

### Cách 2: Biên dịch, chạy Unit Test và xuất file `.aab` / `.apk` qua dòng lệnh (Terminal / PowerShell)
Tại thư mục gốc dự án:

```powershell
# 1. Chạy bộ 7 Unit Test kiểm thử nghiệp vụ & schema Jetpack Room
.\gradlew.bat testDebugUnitTest

# 2. Build bản cài đặt APK Debug
.\gradlew.bat assembleDebug

# 3. Build bản phát hành Release đã ký số (.aab và .apk)
.\gradlew.bat bundleRelease assembleRelease
```

Sản phẩm sau khi build nằm tại:
- **File AAB phát hành Google Play:** `app/build/outputs/bundle/release/app-release.aab`
- **File APK Release:** `app/build/outputs/apk/release/app-release.apk`
- **File APK Debug:** `app/build/outputs/apk/debug/app-debug.apk`
- **Schema Jetpack Room xuất tự động:** `app/schemas/com.ute.pawsin.database.room.PawsInnRoomDatabase/4.json`

---

## 4. HƯỚNG DẪN CÀI ĐẶT & CHẠY MODULE QUẢN TRỊ ADMIN & BACKEND (`backend/`)

Hệ thống cung cấp đồng thời **2 kênh Quản trị Admin**:

### 4.1. Quản trị Admin ngay trong ứng dụng Android (Phân quyền RBAC)
- Đăng nhập bằng tài khoản **`ADMIN_PAWS` / `admin123`**.
- Vào tab **Cài đặt (`Settings`)** để truy cập toàn quyền:
  - **Quản lý Phòng & Đơn giá:** Thêm phòng mới, chỉnh sửa đơn giá/ngày, chuyển phòng sang trạng thái `MAINTENANCE` (bảo trì) hoặc mở lại `AVAILABLE`.
  - **Quản lý Menu Dịch vụ Spa:** Thêm dịch vụ mới, cập nhật đơn giá dịch vụ phát sinh.
  - **Báo cáo Doanh thu & Kho vật tư:** Xem doanh thu thực thu từ bảng `invoices`, nhập/xuất kho có audit log.
  - **Sao lưu Room SQLite:** Thực hiện `PRAGMA wal_checkpoint(FULL)` và xuất file sao lưu `pawsin_room_backup_*.db` trực tiếp trên máy.

### 4.2. Khởi chạy Backend REST API & Web Admin Dashboard (`backend/`)
```powershell
cd backend
npm install
node server.js
```
Sau khi khởi chạy thành công (cổng `5000`):
- **Web Admin & Test Dashboard:** `http://localhost:5000/`
- **Kiểm tra trạng thái API:** `http://localhost:5000/api/health`

---

## 5. HƯỚNG DẪN KHỞI TẠO & XEM CƠ SỞ DỮ LIỆU SQL (`design/` & Room)

- **Trên Android App:** Khi chạy ứng dụng lần đầu, `PawsInnRoomDatabase` tự động khởi tạo tệp `pawsin_room.db` với đầy đủ **15 bảng chuẩn 3NF** và nạp sẵn dữ liệu mẫu thông qua `RoomDatabaseSeeder.seedIfEmpty(db)` trong giao dịch nguyên tử `runInTransaction`.
- **Script SQL thuần (SQLite 3):** Có thể nạp trực tiếp tệp `design/schema.sql` vào **DB Browser for SQLite**, **DBeaver** hoặc **SQLite CLI**:
  ```bash
  sqlite3 pawsin_test.db < design/schema.sql
  ```
- **Xem mô hình ERD / StarUML:**
  - Tệp StarUML: `design/PawsInn_Database_Design.mdj`
  - Hình ảnh ERD 15 bảng: `design/report_assets/erd_15_tables.png`
  - Mã nguồn DBML: `design/database_erd.dbml`

### Danh sách 15 bảng chuẩn 3NF
1. `employees` — Nhân viên & phân quyền RBAC (`ADMIN`, `RECEPTIONIST`, `CAREGIVER`)
2. `shifts` — Ca trực & doanh thu ca
3. `customers` — Khách hàng, hạng thành viên (`VIP Vàng`, `Hội Viên Bạc`, `Mới`), điểm tích lũy
4. `pets` — Hồ sơ thú cưng, cân nặng, thân nhiệt, cảnh báo dị ứng (`allergy_warning`)
5. `pet_health_records` — Sổ tiêm chủng vắc-xin, tẩy giun
6. `rooms` — Danh mục phòng lưu trú (`P101`–`P104`...), đơn giá, 4 trạng thái (`AVAILABLE`, `OCCUPIED`, `CLEANING`, `MAINTENANCE`)
7. `services` — Danh mục dịch vụ Spa & Grooming
8. `bookings` — Lịch đặt phòng & lưu trú (chốt giá lịch sử `room_price_snapshot`)
9. `booking_services` — Dịch vụ phát sinh trong thời gian lưu trú (`PENDING` / `COMPLETED` / `CANCELLED`)
10. `care_plan_items` — Checklist kế hoạch chăm sóc theo giờ (`Smart Care Passport`)
11. `care_logs` — Nhật ký chăm sóc thực tế
12. `invoices` — Hóa đơn thanh toán (`UNIQUE(booking_id)` chống xuất trùng hóa đơn)
13. `inventory_items` — Kho vật tư & ngưỡng cảnh báo tồn tối thiểu
14. `inventory_transactions` — Lịch sử nhập/xuất kho có truy vết nhân viên
15. `room_cleaning_logs` — Biên bản vệ sinh & khử trùng tia UV sau khi trả phòng

---

## 6. TÀI KHOẢN ĐĂNG NHẬP DEMO (3 VAI TRÒ RBAC)

| Vai trò | Tên đăng nhập | Mật khẩu | Quyền hạn chính |
| :--- | :--- | :--- | :--- |
| **Quản trị viên (Admin)** | `ADMIN_PAWS` | `admin123` | Toàn quyền + cấu hình phòng/giá/bảo trì + quản lý dịch vụ Spa + sao lưu Room DB |
| **Lễ tân (Receptionist)** | `NV_HOANGMINH` | `12345678` | Check-in/out, tạo Booking, khách hàng, xem doanh thu, kho (khóa quyền cấu hình Admin) |
| **Chăm sóc / Thú y (Caregiver)** | `NV_THUY` | `thuy123` | Xem phòng, Smart Care Passport, hồ sơ thú cưng, tiêm phòng (khóa doanh thu & cấu hình Admin) |

---

## 7. CHỨC NĂNG NỔI BẬT & LOGIC NGHIỆP VỤ
- **17 màn hình hoàn chỉnh chuẩn Figma** kèm bộ **11 ảnh thực tế** và **7 RecyclerView Adapter**.
- **Smart Care Passport:** Tự động bật banner cảnh báo dị ứng đỏ (vd: *Bé Milo dị ứng thịt bò*) và theo dõi checklist chăm sóc theo giờ.
- **State Machine vòng đời phòng:** `AVAILABLE -> OCCUPIED -> CLEANING -> AVAILABLE` (chỉ mở lại phòng sau khi ghi nhật ký khử trùng `room_cleaning_logs`), kèm trạng thái `MAINTENANCE` chặn đặt mới.
- **Chống trùng lịch kép (Double-Booking Guard):** Kiểm tra giao thoa khoảng ngày cho cả **Phòng** lẫn **Thú cưng**.
- **Idempotency hóa đơn & Chốt dịch vụ Pending:** Chặn thanh toán khi còn dịch vụ `PENDING` chưa xử lý và đảm bảo mỗi booking chỉ có duy nhất 1 hóa đơn (`UNIQUE booking_id`).
- **Tích điểm & chiết khấu tự động:** Giảm giá theo hạng `VIP Vàng` (10%), `Hội Viên Bạc` (5%), cộng điểm thưởng (`10.000đ = 1 điểm`) trong cùng Room Transaction.
