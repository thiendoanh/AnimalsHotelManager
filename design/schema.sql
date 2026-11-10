-- =============================================================================
-- PAWSINN PET HOTEL & SPA MANAGEMENT SYSTEM
-- RELATIONAL DATABASE SCHEMA DEFINITION (SQL DDL)
-- Version: 2.0.0
-- Normalization: 3NF (Third Normal Form)
-- Compatible with: SQLite 3.x / PostgreSQL / MySQL 8.x
-- Author: Nhom 13 - UTE Da Nang
-- =============================================================================

PRAGMA foreign_keys = ON;

-- -----------------------------------------------------------------------------
-- 1. TABLE: employees (Nhân viên & Phân quyền)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS employees (
    employee_id INTEGER PRIMARY KEY AUTOINCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL CHECK(role IN ('ADMIN', 'RECEPTIONIST', 'CAREGIVER', 'MANAGER')),
    is_active INTEGER DEFAULT 1
);

-- -----------------------------------------------------------------------------
-- 2. TABLE: shifts (Ca trực & Doanh thu ca)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS shifts (
    shift_id INTEGER PRIMARY KEY AUTOINCREMENT,
    employee_id INTEGER NOT NULL REFERENCES employees(employee_id) ON DELETE RESTRICT,
    shift_name VARCHAR(100) NOT NULL,
    branch_name VARCHAR(150) NOT NULL,
    started_at VARCHAR(50) NOT NULL,
    ended_at VARCHAR(50),
    total_revenue BIGINT DEFAULT 0
);

-- -----------------------------------------------------------------------------
-- 3. TABLE: customers (Khách hàng & Hạng thành viên)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customers (
    customer_id INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) UNIQUE NOT NULL,
    address TEXT,
    membership_tier VARCHAR(30) DEFAULT 'Mới' CHECK(membership_tier IN ('Mới', 'Hội Viên Bạc', 'VIP Vàng', 'Kim Cương')),
    loyalty_points INTEGER DEFAULT 0,
    total_bookings INTEGER DEFAULT 0,
    notes TEXT,
    created_at VARCHAR(50) NOT NULL
);

-- -----------------------------------------------------------------------------
-- 4. TABLE: pets (Hồ sơ thú cưng lưu trú)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pets (
    pet_id INTEGER PRIMARY KEY AUTOINCREMENT,
    customer_id INTEGER NOT NULL REFERENCES customers(customer_id) ON DELETE CASCADE,
    pet_name VARCHAR(100) NOT NULL,
    species VARCHAR(30) NOT NULL CHECK(species IN ('Chó', 'Mèo', 'Khác')),
    breed VARCHAR(100),
    age VARCHAR(30),
    weight_kg DECIMAL(5,2) DEFAULT 0.0,
    status VARCHAR(50) DEFAULT 'Ngoại trú',
    current_room_code VARCHAR(20),
    health_notes TEXT,
    allergy_warning TEXT,
    diet_notes TEXT,
    vaccination_status VARCHAR(50) DEFAULT 'Đủ',
    temperature VARCHAR(20) DEFAULT '38.5°C',
    deworming_date VARCHAR(30),
    doctor_name VARCHAR(100) DEFAULT 'Dr. Lê Văn An'
);

-- -----------------------------------------------------------------------------
-- 5. TABLE: pet_health_records (Sổ tiêm phòng & Y tế thú cưng)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS pet_health_records (
    record_id INTEGER PRIMARY KEY AUTOINCREMENT,
    pet_id INTEGER NOT NULL REFERENCES pets(pet_id) ON DELETE CASCADE,
    record_type VARCHAR(50) NOT NULL CHECK(record_type IN ('VACCINE', 'DEWORM', 'CHECKUP', 'SURGERY')),
    title VARCHAR(150) NOT NULL,
    detail TEXT,
    recorded_date VARCHAR(50) NOT NULL,
    expiration_date VARCHAR(50),
    doctor_name VARCHAR(100),
    is_valid INTEGER DEFAULT 1
);

-- -----------------------------------------------------------------------------
-- 6. TABLE: rooms (Danh mục phòng khách sạn thú cưng)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS rooms (
    room_id INTEGER PRIMARY KEY AUTOINCREMENT,
    room_code VARCHAR(20) UNIQUE NOT NULL,
    room_type VARCHAR(100) NOT NULL,
    price_per_day BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE' CHECK(status IN ('AVAILABLE', 'OCCUPIED', 'CLEANING', 'MAINTENANCE')),
    current_customer_name VARCHAR(100),
    current_pet_name VARCHAR(100),
    notice TEXT,
    floor VARCHAR(50) DEFAULT 'Tầng 1 (Khu VIP)',
    is_active INTEGER DEFAULT 1
);

-- -----------------------------------------------------------------------------
-- 7. TABLE: services (Menu dịch vụ Spa & Tiện ích)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS services (
    service_id INTEGER PRIMARY KEY AUTOINCREMENT,
    service_name VARCHAR(150) UNIQUE NOT NULL,
    category VARCHAR(50) NOT NULL,
    unit_price BIGINT NOT NULL,
    description TEXT,
    is_active INTEGER DEFAULT 1
);

-- -----------------------------------------------------------------------------
-- 8. TABLE: bookings (Hợp đồng / Lịch hẹn lưu trú)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS bookings (
    booking_id VARCHAR(50) PRIMARY KEY,
    customer_id INTEGER REFERENCES customers(customer_id) ON DELETE SET NULL,
    customer_name VARCHAR(100) NOT NULL,
    customer_phone VARCHAR(20),
    pet_id INTEGER REFERENCES pets(pet_id) ON DELETE SET NULL,
    pet_name VARCHAR(100) NOT NULL,
    room_id INTEGER REFERENCES rooms(room_id) ON DELETE SET NULL,
    room_code VARCHAR(20) NOT NULL,
    check_in_date VARCHAR(50) NOT NULL,
    check_out_date VARCHAR(50) NOT NULL,
    days_count INTEGER DEFAULT 1,
    nights_count INTEGER DEFAULT 1,
    room_price_snapshot BIGINT NOT NULL,
    room_total BIGINT NOT NULL,
    service_total BIGINT DEFAULT 0,
    grand_total BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'RESERVED' CHECK(status IN ('RESERVED', 'CHECKED_IN', 'CHECKED_OUT', 'CANCELLED')),
    created_at VARCHAR(50) NOT NULL
);

-- -----------------------------------------------------------------------------
-- 9. TABLE: booking_services (Chi tiết dịch vụ đính kèm đặt phòng)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS booking_services (
    booking_service_id INTEGER PRIMARY KEY AUTOINCREMENT,
    booking_id VARCHAR(50) NOT NULL REFERENCES bookings(booking_id) ON DELETE CASCADE,
    service_id INTEGER REFERENCES services(service_id) ON DELETE SET NULL,
    service_name VARCHAR(150) NOT NULL,
    quantity INTEGER DEFAULT 1,
    unit_price_snapshot BIGINT NOT NULL,
    total_price BIGINT NOT NULL,
    status VARCHAR(30) DEFAULT 'COMPLETED'
);

-- -----------------------------------------------------------------------------
-- 10. TABLE: care_plan_items (Kế hoạch chăm sóc trong ngày - Smart Care Passport)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS care_plan_items (
    care_plan_item_id INTEGER PRIMARY KEY AUTOINCREMENT,
    booking_id VARCHAR(50) NOT NULL REFERENCES bookings(booking_id) ON DELETE CASCADE,
    title VARCHAR(150) NOT NULL,
    note TEXT,
    scheduled_time VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING' CHECK(status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED')),
    performed_by VARCHAR(100)
);

-- -----------------------------------------------------------------------------
-- 11. TABLE: care_logs (Nhật ký thực hiện chăm sóc & y tế)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS care_logs (
    log_id INTEGER PRIMARY KEY AUTOINCREMENT,
    booking_id VARCHAR(50) REFERENCES bookings(booking_id) ON DELETE CASCADE,
    employee_id INTEGER REFERENCES employees(employee_id) ON DELETE SET NULL,
    care_plan_item_id INTEGER REFERENCES care_plan_items(care_plan_item_id) ON DELETE SET NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    time VARCHAR(30) NOT NULL,
    is_completed INTEGER DEFAULT 1,
    recorded_at VARCHAR(50) NOT NULL
);

-- -----------------------------------------------------------------------------
-- 12. TABLE: invoices (Hóa đơn thanh toán hoàn tất)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS invoices (
    invoice_id INTEGER PRIMARY KEY AUTOINCREMENT,
    booking_id VARCHAR(50) UNIQUE NOT NULL REFERENCES bookings(booking_id) ON DELETE RESTRICT,
    invoice_code VARCHAR(50) UNIQUE NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    pet_name VARCHAR(100) NOT NULL,
    room_code VARCHAR(20) NOT NULL,
    billed_days INTEGER DEFAULT 1,
    room_total BIGINT NOT NULL,
    service_total BIGINT DEFAULT 0,
    discount_amount BIGINT DEFAULT 0,
    grand_total BIGINT NOT NULL,
    payment_method VARCHAR(50) NOT NULL CHECK(payment_method IN ('VietQR Banking', 'Tiền mặt (Tại quầy)', 'Thẻ POS (Quẹt thẻ)', 'Ví Điện Tử')),
    issued_by VARCHAR(100) NOT NULL,
    paid_at VARCHAR(50) NOT NULL
);

-- -----------------------------------------------------------------------------
-- 13. TABLE: inventory_items (Danh mục kho vật tư & thức ăn)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS inventory_items (
    item_id INTEGER PRIMARY KEY AUTOINCREMENT,
    item_name VARCHAR(150) NOT NULL,
    category VARCHAR(50) NOT NULL,
    spec VARCHAR(100),
    price BIGINT DEFAULT 0,
    stock INTEGER NOT NULL,
    unit VARCHAR(30) NOT NULL,
    min_threshold INTEGER DEFAULT 5,
    is_warning INTEGER DEFAULT 0,
    warning_text TEXT
);

-- -----------------------------------------------------------------------------
-- 14. TABLE: inventory_transactions (Nhật ký xuất nhập tồn kho)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS inventory_transactions (
    transaction_id INTEGER PRIMARY KEY AUTOINCREMENT,
    item_id INTEGER NOT NULL REFERENCES inventory_items(item_id) ON DELETE CASCADE,
    employee_id INTEGER REFERENCES employees(employee_id) ON DELETE SET NULL,
    transaction_type VARCHAR(30) NOT NULL CHECK(transaction_type IN ('IMPORT', 'EXPORT', 'ADJUSTMENT')),
    quantity INTEGER NOT NULL,
    reason TEXT,
    recorded_at VARCHAR(50) NOT NULL
);

-- -----------------------------------------------------------------------------
-- 15. TABLE: room_cleaning_logs (Nhật ký dọn dẹp & khử trùng phòng)
-- -----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS room_cleaning_logs (
    cleaning_id INTEGER PRIMARY KEY AUTOINCREMENT,
    room_id INTEGER NOT NULL REFERENCES rooms(room_id) ON DELETE CASCADE,
    room_code VARCHAR(20) NOT NULL,
    employee_id INTEGER REFERENCES employees(employee_id) ON DELETE SET NULL,
    employee_name VARCHAR(100),
    started_at VARCHAR(50) NOT NULL,
    finished_at VARCHAR(50),
    notes TEXT
);

-- =============================================================================
-- INDEXES FOR QUERY OPTIMIZATION
-- =============================================================================
CREATE INDEX IF NOT EXISTS idx_customers_phone ON customers(phone);
CREATE INDEX IF NOT EXISTS idx_pets_customer ON pets(customer_id);
CREATE INDEX IF NOT EXISTS idx_pets_room ON pets(current_room_code);
CREATE INDEX IF NOT EXISTS idx_bookings_dates ON bookings(room_code, check_in_date, check_out_date, status);
CREATE INDEX IF NOT EXISTS idx_invoices_code ON invoices(invoice_code);
CREATE INDEX IF NOT EXISTS idx_inventory_warning ON inventory_items(is_warning);
