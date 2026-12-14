# TÀI LIỆU THIẾT KẾ CƠ SỞ DỮ LIỆU & THỰC THỂ (DATABASE SPECIFICATION)
## HỆ THỐNG QUẢN LÝ KHÁCH SẠN & SPA THÚ CƯNG PAWSINN
- **Đơn vị thực hiện**: Nhóm 13 - Trường Đại học Sư phạm Kỹ thuật - ĐH Đà Nẵng
- **Phiên bản thiết kế**: 2.0.0
- **Chuẩn hóa**: Đạt chuẩn 3NF (Third Normal Form)
- **Tập tin StarUML (.mdj)**: `design/PawsInn_Database_Design.mdj`
- **Tập tin SQL DDL**: `design/schema.sql`
- **Tập tin DBML (dbdiagram.io)**: `design/database_erd.dbml`

---

## 1. SƠ ĐỒ THỰC THỂ QUAN HỆ (ERD - MERMAID)

```mermaid
erDiagram
    employees ||--o{ shifts : "handles_shift"
    employees ||--o{ care_logs : "records"
    employees ||--o{ inventory_transactions : "conducts"
    employees ||--o{ room_cleaning_logs : "cleans"

    customers ||--o{ pets : "owns"
    customers ||--o{ bookings : "books"

    pets ||--o{ pet_health_records : "has_health_records"
    pets ||--o{ bookings : "stays_in"

    rooms ||--o{ bookings : "allocated_to"
    rooms ||--o{ room_cleaning_logs : "cleaned_in"

    bookings ||--o{ booking_services : "includes"
    services ||--o{ booking_services : "ordered_in"

    bookings ||--o{ care_plan_items : "has_plan"
    bookings ||--o{ care_logs : "has_logs"
    care_plan_items ||--o{ care_logs : "tracks"

    bookings ||--|| invoices : "billed_by"

    inventory_items ||--o{ inventory_transactions : "transacted"

    employees {
        int employee_id PK
        string username UK
        string password_hash
        string display_name
        string role
        int is_active
    }

    shifts {
        int shift_id PK
        int employee_id FK
        string shift_name
        string branch_name
        datetime started_at
        datetime ended_at
        bigint total_revenue
    }

    customers {
        int customer_id PK
        string full_name
        string phone UK
        string address
        string membership_tier
        int loyalty_points
        int total_bookings
        text notes
        datetime created_at
    }

    pets {
        int pet_id PK
        int customer_id FK
        string pet_name
        string species
        string breed
        string age
        decimal weight_kg
        string status
        string current_room_code
        text health_notes
        text allergy_warning
        text diet_notes
        string vaccination_status
        string temperature
        string deworming_date
        string doctor_name
    }

    pet_health_records {
        int record_id PK
        int pet_id FK
        string record_type
        string title
        text detail
        date recorded_date
        date expiration_date
        string doctor_name
        int is_valid
    }

    rooms {
        int room_id PK
        string room_code UK
        string room_type
        bigint price_per_day
        string status
        string current_customer_name
        string current_pet_name
        text notice
        string floor
        int is_active
    }

    services {
        int service_id PK
        string service_name UK
        string category
        bigint unit_price
        text description
        int is_active
    }

    bookings {
        string booking_id PK
        int customer_id FK
        string customer_name
        string customer_phone
        int pet_id FK
        string pet_name
        int room_id FK
        string room_code
        string check_in_date
        string check_out_date
        int days_count
        int nights_count
        bigint room_price_snapshot
        bigint room_total
        bigint service_total
        bigint grand_total
        string status
        datetime created_at
    }

    booking_services {
        int booking_service_id PK
        string booking_id FK
        int service_id FK
        string service_name
        int quantity
        bigint unit_price_snapshot
        bigint total_price
        string status
    }

    care_plan_items {
        int care_plan_item_id PK
        string booking_id FK
        string title
        text note
        string scheduled_time
        string status
        string performed_by
    }

    care_logs {
        int log_id PK
        string booking_id FK
        int employee_id FK
        int care_plan_item_id FK
        string title
        text description
        string time
        int is_completed
        datetime recorded_at
    }

    invoices {
        int invoice_id PK
        string booking_id UK,FK
        string invoice_code UK
        string customer_name
        string pet_name
        string room_code
        int billed_days
        bigint room_total
        bigint service_total
        bigint discount_amount
        bigint grand_total
        string payment_method
        string issued_by
        datetime paid_at
    }

    inventory_items {
        int item_id PK
        string item_name
        string category
        string spec
        bigint price
        int stock
        string unit
        int min_threshold
        int is_warning
        text warning_text
    }

    inventory_transactions {
        int transaction_id PK
        int item_id FK
        int employee_id FK
        string transaction_type
        int quantity
        text reason
        datetime recorded_at
    }

    room_cleaning_logs {
        int cleaning_id PK
        int room_id FK
        string room_code
        int employee_id FK
        string employee_name
        datetime started_at
        datetime finished_at
        text notes
    }
```

---

## 2. TỪ ĐIỂN DỮ LIỆU CHI TIẾT (DATA DICTIONARY)

### 2.1. Phân hệ Nhân sự & Phân quyền
#### 1. `employees` (Bảng Nhân viên)
| Tên thuộc tính | Kiểu dữ liệu | Khóa | Ràng buộc | Diễn giải |
|---|---|---|---|---|
| `employee_id` | INTEGER | **PK** | AUTOINCREMENT | Mã định danh duy nhất của nhân viên |
| `username` | VARCHAR(50) | - | UNIQUE, NOT NULL | Tên tài khoản đăng nhập (VD: NV_HOANGMINH) |
| `password_hash` | VARCHAR(255) | - | NOT NULL | Mật khẩu xác thực (Mã PIN hoặc mật khẩu băm) |
| `display_name` | VARCHAR(100) | - | NOT NULL | Họ và tên hiển thị (VD: Hoàng Minh) |
| `role` | VARCHAR(30) | - | NOT NULL | Vai trò: `ADMIN`, `RECEPTIONIST`, `CAREGIVER`, `MANAGER` |
| `is_active` | INTEGER | - | DEFAULT 1 | Trạng thái tài khoản (1: Hoạt động, 0: Đã khóa) |

#### 2. `shifts` (Bảng Ca trực)
| Tên thuộc tính | Kiểu dữ liệu | Khóa | Ràng buộc | Diễn giải |
|---|---|---|---|---|
| `shift_id` | INTEGER | **PK** | AUTOINCREMENT | Mã ca trực |
| `employee_id` | INTEGER | **FK** | NOT NULL, REF employees | Nhân viên phụ trách ca trực |
| `shift_name` | VARCHAR(100) | - | NOT NULL | Tên ca: Ca Sáng (07:00-15:00) / Ca Tối (15:00-22:00) |
| `branch_name` | VARCHAR(150) | - | NOT NULL | Tên chi nhánh (VD: PawsInn Quận 1 – Thảo Điền) |
| `started_at` | DATETIME | - | NOT NULL | Thời gian bắt đầu ca |
| `ended_at` | DATETIME | - | NULLABLE | Thời gian kết thúc bàn giao ca |
| `total_revenue` | BIGINT | - | DEFAULT 0 | Tổng doanh thu phát sinh trong ca |

---

### 2.2. Phân hệ Khách hàng & Thú cưng
#### 3. `customers` (Bảng Khách hàng)
| Tên thuộc tính | Kiểu dữ liệu | Khóa | Ràng buộc | Diễn giải |
|---|---|---|---|---|
| `customer_id` | INTEGER | **PK** | AUTOINCREMENT | Mã định danh khách hàng |
| `full_name` | VARCHAR(100) | - | NOT NULL | Họ tên chủ nuôi (VD: Mai Phương, Trần Tuấn) |
| `phone` | VARCHAR(20) | - | UNIQUE, NOT NULL | Số điện thoại liên hệ duy nhất |
| `address` | TEXT | - | NULLABLE | Địa chỉ nhà khách hàng |
| `membership_tier`| VARCHAR(30) | - | DEFAULT 'Mới' | Hạng thẻ: `Mới`, `Hội Viên Bạc`, `VIP Vàng`, `Kim Cương` |
| `loyalty_points` | INTEGER | - | DEFAULT 0 | Điểm tích lũy thành viên (⭐) |
| `total_bookings` | INTEGER | - | DEFAULT 0 | Tổng số lần đã gửi thú cưng |
| `notes` | TEXT | - | NULLABLE | Ghi chú đặc biệt về khách |
| `created_at` | DATETIME | - | NOT NULL | Ngày tham gia hệ thống |

#### 4. `pets` (Bảng Thú cưng)
| Tên thuộc tính | Kiểu dữ liệu | Khóa | Ràng buộc | Diễn giải |
|---|---|---|---|---|
| `pet_id` | INTEGER | **PK** | AUTOINCREMENT | Mã thú cưng |
| `customer_id` | INTEGER | **FK** | CASCADE | Thuộc sở hữu của khách hàng nào |
| `pet_name` | VARCHAR(100) | - | NOT NULL | Tên thú cưng (Milo, Mimi, Bé Bơ...) |
| `species` | VARCHAR(30) | - | NOT NULL | Loài: `Chó`, `Mèo`, `Khác` |
| `breed` | VARCHAR(100) | - | NULLABLE | Giống loài (Corgi mix, Mèo ALN, Poodle...) |
| `age` | VARCHAR(30) | - | NULLABLE | Độ tuổi (1 tuổi, 2 tuổi...) |
| `weight_kg` | DECIMAL(5,2)| - | DEFAULT 0.0 | Cân nặng hiện tại (kg) |
| `status` | VARCHAR(50) | - | DEFAULT 'Ngoại trú' | Trạng thái: `Đang lưu trú`, `Ngoại trú`, `Đặt trước` |
| `current_room_code`| VARCHAR(20)| - | NULLABLE | Mã phòng đang ở (P101, P102, P103, P104) |
| `health_notes` | TEXT | - | NULLABLE | Ghi chú tổng quát sức khỏe |
| `allergy_warning`| TEXT | - | NULLABLE | **Cảnh báo dị ứng nghiêm trọng (VD: Thịt bò)** |
| `diet_notes` | TEXT | - | NULLABLE | Chế độ ăn uống (Khẩu phần, loại hạt, pate...) |
| `vaccination_status`| VARCHAR(50)| - | DEFAULT 'Đủ' | Tình trạng tiêm phòng vắc-xin |
| `temperature` | VARCHAR(20) | - | DEFAULT '38.5°C' | Thân nhiệt đo gần nhất |
| `deworming_date` | VARCHAR(30) | - | NULLABLE | Lần tẩy giun gần nhất |
| `doctor_name` | VARCHAR(100) | - | DEFAULT 'Dr. Lê Văn An' | Bác sĩ thú y phụ trách |

#### 5. `pet_health_records` (Sổ Tiêm Chủng & Bệnh án)
| Tên thuộc tính | Kiểu dữ liệu | Khóa | Ràng buộc | Diễn giải |
|---|---|---|---|---|
| `record_id` | INTEGER | **PK** | AUTOINCREMENT | Mã hồ sơ tiêm chủng/khám bệnh |
| `pet_id` | INTEGER | **FK** | CASCADE | Mã thú cưng được tiêm |
| `record_type` | VARCHAR(50) | - | NOT NULL | Phân loại: `VACCINE`, `DEWORM`, `CHECKUP` |
| `title` | VARCHAR(150) | - | NOT NULL | Tên vắc-xin / bệnh án (VD: Vắc xin Dại Rabies) |
| `detail` | TEXT | - | NULLABLE | Liều lượng, ngày tiêm và hạn tái chủng |
| `recorded_date` | DATE | - | NOT NULL | Ngày thực hiện |
| `expiration_date`| DATE | - | NULLABLE | Ngày hết hiệu lực mũi tiêm |
| `doctor_name` | VARCHAR(100) | - | NULLABLE | Bác sĩ thực hiện tiêm |
| `is_valid` | INTEGER | - | DEFAULT 1 | 1: Còn hiệu lực, 0: Quá hạn tiêm nhắc |

---

### 2.3. Phân hệ Khách sạn & Dịch vụ Spa
#### 6. `rooms` (Bảng Danh mục Phòng)
| Tên thuộc tính | Kiểu dữ liệu | Khóa | Ràng buộc | Diễn giải |
|---|---|---|---|---|
| `room_id` | INTEGER | **PK** | AUTOINCREMENT | Mã định danh phòng |
| `room_code` | VARCHAR(20) | - | UNIQUE, NOT NULL | Ký hiệu phòng (P101, P102, P103, P104) |
| `room_type` | VARCHAR(100) | - | NOT NULL | Loại phòng: Phòng Deluxe Cat, Standard Dog... |
| `price_per_day` | BIGINT | - | NOT NULL | Đơn giá lưu trú 1 ngày (VNĐ) |
| `status` | VARCHAR(30) | - | DEFAULT 'AVAILABLE'| `AVAILABLE`, `OCCUPIED`, `CLEANING`, `MAINTENANCE` |
| `current_customer_name`| VARCHAR(100)| -| NULLABLE | Tên khách hàng hiện đang lưu trú |
| `current_pet_name` | VARCHAR(100)| -| NULLABLE | Tên thú cưng đang ở trong phòng |
| `notice` | TEXT | - | NULLABLE | Trạng thái hiển thị (Đã khử trùng, Trả 17:00...) |
| `floor` | VARCHAR(50) | - | DEFAULT 'Tầng 1' | Tầng / Phân khu vực |
| `is_active` | INTEGER | - | DEFAULT 1 | Trạng thái hoạt động |

#### 7. `services` (Bảng Dịch vụ Spa)
| Tên thuộc tính | Kiểu dữ liệu | Khóa | Ràng buộc | Diễn giải |
|---|---|---|---|---|
| `service_id` | INTEGER | **PK** | AUTOINCREMENT | Mã dịch vụ |
| `service_name` | VARCHAR(150) | - | UNIQUE, NOT NULL | Tên dịch vụ: Tắm sấy & Spa grooming, Snack... |
| `category` | VARCHAR(50) | - | NOT NULL | Danh mục: `Spa & Grooming`, `Thức ăn`, `Vật tư` |
| `unit_price` | BIGINT | - | NOT NULL | Đơn giá dịch vụ (VNĐ) |
| `description` | TEXT | - | NULLABLE | Mô tả chi tiết quy trình thực hiện |
| `is_active` | INTEGER | - | DEFAULT 1 | Đang kinh doanh |

---

### 2.4. Phân hệ Hợp đồng Lưu trú, Chăm sóc & Hóa đơn
#### 8. `bookings` (Bảng Đặt phòng / Lưu trú)
| Tên thuộc tính | Kiểu dữ liệu | Khóa | Ràng buộc | Diễn giải |
|---|---|---|---|---|
| `booking_id` | VARCHAR(50) | **PK** | NOT NULL | Mã đặt phòng (VD: #BK-20261011-P103) |
| `customer_id` | INTEGER | **FK** | NULLABLE | Mã khách hàng (nếu là khách quen) |
| `customer_name`| VARCHAR(100) | - | NOT NULL | Tên khách hàng |
| `customer_phone`| VARCHAR(20) | - | NULLABLE | Số điện thoại liên hệ |
| `pet_id` | INTEGER | **FK** | NULLABLE | Mã thú cưng |
| `pet_name` | VARCHAR(100) | - | NOT NULL | Tên thú cưng |
| `room_id` | INTEGER | **FK** | NULLABLE | Mã phòng |
| `room_code` | VARCHAR(20) | - | NOT NULL | Ký hiệu phòng (P101...P104) |
| `check_in_date`| VARCHAR(50) | - | NOT NULL | Ngày giờ nhận phòng |
| `check_out_date`| VARCHAR(50) | - | NOT NULL | Ngày giờ dự kiến trả phòng |
| `days_count` | INTEGER | - | DEFAULT 1 | Số ngày lưu trú tính tiền |
| `nights_count` | INTEGER | - | DEFAULT 1 | Số đêm lưu trú |
| `room_price_snapshot`| BIGINT | - | NOT NULL | Đơn giá phòng tại thời điểm chốt hợp đồng |
| `room_total` | BIGINT | - | NOT NULL | Tổng tiền phòng = Đơn giá × Số ngày |
| `service_total`| BIGINT | - | DEFAULT 0 | Tổng tiền các dịch vụ đi kèm |
| `grand_total` | BIGINT | - | NOT NULL | Tổng tiền đơn = Tiền phòng + Dịch vụ |
| `status` | VARCHAR(30) | - | DEFAULT 'RESERVED'| `RESERVED`, `CHECKED_IN`, `CHECKED_OUT`, `CANCELLED` |
| `created_at` | DATETIME | - | NOT NULL | Thời gian tạo đơn |

#### 9. `booking_services` (Dịch vụ đính kèm Đặt phòng)
| Tên thuộc tính | Kiểu dữ liệu | Khóa | Ràng buộc | Diễn giải |
|---|---|---|---|---|
| `booking_service_id` | INTEGER | **PK** | AUTOINCREMENT | Mã định danh dịch vụ đính kèm |
| `booking_id` | VARCHAR(50) | **FK** | CASCADE | Thuộc đơn đặt phòng nào |
| `service_id` | INTEGER | **FK** | NULLABLE | Mã dịch vụ tham chiếu |
| `service_name` | VARCHAR(150) | - | NOT NULL | Tên dịch vụ |
| `quantity` | INTEGER | - | DEFAULT 1 | Số lượng thực hiện |
| `unit_price_snapshot`| BIGINT | - | NOT NULL | Đơn giá tại thời điểm đặt |
| `total_price` | BIGINT | - | NOT NULL | Tổng tiền = Số lượng × Đơn giá |
| `status` | VARCHAR(30) | - | DEFAULT 'COMPLETED'| Trạng thái thực hiện |

#### 10. `care_plan_items` (Kế hoạch chăm sóc - Smart Care Passport)
| Tên thuộc tính | Kiểu dữ liệu | Khóa | Ràng buộc | Diễn giải |
|---|---|---|---|---|
| `care_plan_item_id` | INTEGER | **PK** | AUTOINCREMENT | Mã đầu việc chăm sóc |
| `booking_id` | VARCHAR(50) | **FK** | CASCADE | Đơn lưu trú của bé |
| `title` | VARCHAR(150) | - | NOT NULL | Tiêu đề việc: Cho ăn 100g, Dạo chơi 15p, Uống thuốc |
| `note` | TEXT | - | NULLABLE | Ghi chú đặc biệt (Trộn pate, chải lông...) |
| `scheduled_time` | VARCHAR(30) | - | NOT NULL | Khung giờ hẹn (VD: 12:00, 15:00, 18:00) |
| `status` | VARCHAR(30) | - | DEFAULT 'PENDING' | `PENDING` (Chưa làm), `IN_PROGRESS` (Đang làm), `COMPLETED` (Đã xong) |
| `performed_by` | VARCHAR(100) | - | NULLABLE | Nhân viên thực hiện |

#### 11. `care_logs` (Nhật ký thực hiện chăm sóc)
| Tên thuộc tính | Kiểu dữ liệu | Khóa | Ràng buộc | Diễn giải |
|---|---|---|---|---|
| `log_id` | INTEGER | **PK** | AUTOINCREMENT | Mã nhật ký |
| `booking_id` | VARCHAR(50) | **FK** | CASCADE | Tham chiếu hợp đồng lưu trú |
| `employee_id` | INTEGER | **FK** | NULLABLE | Nhân viên ghi nhận nhật ký |
| `care_plan_item_id` | INTEGER | **FK** | NULLABLE | Tham chiếu đầu việc trong kế hoạch |
| `title` | VARCHAR(150) | - | NOT NULL | Tiêu đề nhật ký đã thực hiện |
| `description` | TEXT | - | NULLABLE | Mô tả phản ứng của bé (Ăn hết bát, vui vẻ...) |
| `time` | VARCHAR(30) | - | NOT NULL | Giờ thực hiện |
| `is_completed` | INTEGER | - | DEFAULT 1 | 1: Đã hoàn tất thành công |
| `recorded_at` | DATETIME | - | NOT NULL | Thời gian hệ thống ghi nhận |

#### 12. `invoices` (Hóa đơn thanh toán)
| Tên thuộc tính | Kiểu dữ liệu | Khóa | Ràng buộc | Diễn giải |
|---|---|---|---|---|
| `invoice_id` | INTEGER | **PK** | AUTOINCREMENT | Mã định danh hóa đơn nội bộ |
| `booking_id` | VARCHAR(50) | **UK, FK** | UNIQUE, NOT NULL | 1 Booking chỉ có duy nhất 1 hóa đơn chính thức |
| `invoice_code` | VARCHAR(50) | - | UNIQUE, NOT NULL | Mã hóa đơn in xuất (VD: #PAW-20261013-09) |
| `customer_name`| VARCHAR(100) | - | NOT NULL | Họ tên khách thanh toán |
| `pet_name` | VARCHAR(100) | - | NOT NULL | Tên thú cưng |
| `room_code` | VARCHAR(20) | - | NOT NULL | Phòng lưu trú |
| `billed_days` | INTEGER | - | DEFAULT 1 | Số ngày thực tế tính tiền |
| `room_total` | BIGINT | - | NOT NULL | Tiền phòng |
| `service_total`| BIGINT | - | DEFAULT 0 | Tiền dịch vụ spa / snack |
| `discount_amount`| BIGINT | - | DEFAULT 0 | Tiền giảm giá khuyến mãi (nếu có) |
| `grand_total` | BIGINT | - | NOT NULL | Số tiền thực thu cuối cùng |
| `payment_method`| VARCHAR(50) | - | NOT NULL | `VietQR Banking`, `Tiền mặt`, `Thẻ POS` |
| `issued_by` | VARCHAR(100) | - | NOT NULL | Nhân viên thu ngân xuất hóa đơn |
| `paid_at` | DATETIME | - | NOT NULL | Thời điểm hoàn tất giao dịch |

---

### 2.5. Phân hệ Kho Hàng & Khử Trùng Phòng
#### 13. `inventory_items` (Bảng Mặt hàng Tồn kho)
| Tên thuộc tính | Kiểu dữ liệu | Khóa | Ràng buộc | Diễn giải |
|---|---|---|---|---|
| `item_id` | INTEGER | **PK** | AUTOINCREMENT | Mã sản phẩm vật tư |
| `item_name` | VARCHAR(150) | - | NOT NULL | Tên: Thức ăn Royal Canin, Sữa tắm SOS, Cát Tofu |
| `category` | VARCHAR(50) | - | NOT NULL | Danh mục: `Thức ăn hạt`, `Spa & Tắm`, `Snack`, `Vật tư` |
| `spec` | VARCHAR(100) | - | NULLABLE | Quy cách đóng gói (Túi 1.5kg, Chai 530ml...) |
| `price` | BIGINT | - | DEFAULT 0 | Giá bán lẻ / định giá (0 nếu là vật tư nội bộ) |
| `stock` | INTEGER | - | NOT NULL | Số lượng tồn kho thực tế |
| `unit` | VARCHAR(30) | - | NOT NULL | Đơn vị tính: túi, chai, gói, bao |
| `min_threshold` | INTEGER | - | DEFAULT 5 | Ngưỡng an toàn tối thiểu |
| `is_warning` | INTEGER | - | DEFAULT 0 | 1: Bật cờ cảnh báo nguy cấp khi stock <= min_threshold |
| `warning_text` | TEXT | - | NULLABLE | Nội dung cảnh báo nhập hàng khẩn cấp |

#### 14. `inventory_transactions` (Lịch sử Xuất - Nhập kho)
| Tên thuộc tính | Kiểu dữ liệu | Khóa | Ràng buộc | Diễn giải |
|---|---|---|---|---|
| `transaction_id`| INTEGER | **PK** | AUTOINCREMENT | Mã giao dịch kho |
| `item_id` | INTEGER | **FK** | CASCADE | Mã mặt hàng biến động |
| `employee_id` | INTEGER | **FK** | NULLABLE | Nhân viên thực hiện giao dịch |
| `transaction_type`| VARCHAR(30)| - | NOT NULL | `IMPORT` (Nhập kho), `EXPORT` (Xuất kho), `ADJUSTMENT` |
| `quantity` | INTEGER | - | NOT NULL | Số lượng biến động |
| `reason` | TEXT | - | NULLABLE | Lý do: Nhập hàng định kỳ, Xuất sử dụng tại quầy... |
| `recorded_at` | DATETIME | - | NOT NULL | Thời gian giao dịch |

#### 15. `room_cleaning_logs` (Nhật ký Vệ sinh & Khử trùng Phòng)
| Tên thuộc tính | Kiểu dữ liệu | Khóa | Ràng buộc | Diễn giải |
|---|---|---|---|---|
| `cleaning_id` | INTEGER | **PK** | AUTOINCREMENT | Mã đợt vệ sinh |
| `room_id` | INTEGER | **FK** | CASCADE | Mã phòng được dọn |
| `room_code` | VARCHAR(20) | - | NOT NULL | Ký hiệu phòng (P101...P104) |
| `employee_id` | INTEGER | **FK** | NULLABLE | Nhân viên dọn phòng |
| `employee_name`| VARCHAR(100) | - | NULLABLE | Tên nhân viên |
| `started_at` | DATETIME | - | NOT NULL | Giờ bắt đầu dọn |
| `finished_at` | DATETIME | - | NULLABLE | Giờ hoàn tất khử trùng tia UV |
| `notes` | TEXT | - | NULLABLE | Biên bản kiểm tra (Lau sàn sát khuẩn, thay đệm...) |

---

## 3. CHỨNG MINH CƠ SỞ DỮ LIỆU ĐẠT CHUẨN 3NF

1. **Chuẩn 1 (1NF - First Normal Form)**:
   - Tất cả các thuộc tính đều chứa giá trị nguyên tử (Atomic values), không có thuộc tính lặp hay mảng lồng nhau trong các cột quan hệ.
   - Mỗi bảng đều có Khóa chính (`PRIMARY KEY`) phân biệt duy nhất.
2. **Chuẩn 2 (2NF - Second Normal Form)**:
   - Đạt 1NF.
   - Toàn bộ các thuộc tính không khóa đều phụ thuộc hàm toàn phần vào Khóa chính, không có sự phụ thuộc từng phần (Partial Dependency) vào một bộ phận của khóa ghép.
3. **Chuẩn 3 (3NF - Third Normal Form)**:
   - Đạt 2NF.
   - Không tồn tại phụ thuộc bắc cầu (Transitive Dependency) giữa các thuộc tính không khóa.
   - *Ví dụ về Snapshot Price*: `room_price_snapshot` và `unit_price_snapshot` trong `bookings` và `booking_services` được lưu độc lập với `price_per_day` của bảng `rooms` để đảm bảo khi giá phòng thay đổi trong tương lai, lịch sử các hợp đồng cũ không bị tính toán sai lệch doanh thu (chuẩn thiết kế phần mềm tài chính kế toán).
