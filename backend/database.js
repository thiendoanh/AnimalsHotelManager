const { DatabaseSync } = require('node:sqlite');
const path = require('node:path');

const dbPath = path.join(__dirname, 'pawsin.db');
const db = new DatabaseSync(dbPath);

// Enable foreign keys
db.exec('PRAGMA foreign_keys = ON;');

function initDatabase() {
  // 1. Employees
  db.exec(`
    CREATE TABLE IF NOT EXISTS employees (
      employee_id INTEGER PRIMARY KEY AUTOINCREMENT,
      username TEXT UNIQUE NOT NULL,
      password_hash TEXT NOT NULL,
      display_name TEXT NOT NULL,
      role TEXT NOT NULL,
      is_active INTEGER DEFAULT 1
    );
  `);

  // 2. Shifts
  db.exec(`
    CREATE TABLE IF NOT EXISTS shifts (
      shift_id INTEGER PRIMARY KEY AUTOINCREMENT,
      employee_id INTEGER REFERENCES employees(employee_id),
      shift_name TEXT NOT NULL,
      branch_name TEXT NOT NULL,
      started_at TEXT NOT NULL,
      ended_at TEXT,
      total_revenue INTEGER DEFAULT 0
    );
  `);

  // 3. Customers
  db.exec(`
    CREATE TABLE IF NOT EXISTS customers (
      customer_id INTEGER PRIMARY KEY AUTOINCREMENT,
      full_name TEXT NOT NULL,
      phone TEXT UNIQUE NOT NULL,
      address TEXT,
      membership_tier TEXT DEFAULT 'Mới',
      loyalty_points INTEGER DEFAULT 0,
      total_bookings INTEGER DEFAULT 0,
      notes TEXT,
      created_at TEXT NOT NULL
    );
  `);

  // 4. Pets
  db.exec(`
    CREATE TABLE IF NOT EXISTS pets (
      pet_id INTEGER PRIMARY KEY AUTOINCREMENT,
      customer_id INTEGER NOT NULL REFERENCES customers(customer_id) ON DELETE CASCADE,
      pet_name TEXT NOT NULL,
      species TEXT NOT NULL,
      breed TEXT,
      age TEXT,
      weight_kg REAL DEFAULT 0.0,
      status TEXT DEFAULT 'Ngoại trú',
      current_room_code TEXT,
      health_notes TEXT,
      allergy_warning TEXT,
      diet_notes TEXT,
      vaccination_status TEXT DEFAULT 'Đủ',
      temperature TEXT DEFAULT '38.5°C',
      deworming_date TEXT,
      doctor_name TEXT DEFAULT 'Dr. Lê Văn An'
    );
  `);

  // 5. Pet Health Records
  db.exec(`
    CREATE TABLE IF NOT EXISTS pet_health_records (
      record_id INTEGER PRIMARY KEY AUTOINCREMENT,
      pet_id INTEGER NOT NULL REFERENCES pets(pet_id) ON DELETE CASCADE,
      record_type TEXT NOT NULL,
      title TEXT NOT NULL,
      detail TEXT,
      recorded_date TEXT NOT NULL,
      expiration_date TEXT,
      doctor_name TEXT,
      is_valid INTEGER DEFAULT 1
    );
  `);

  // 6. Rooms
  db.exec(`
    CREATE TABLE IF NOT EXISTS rooms (
      room_id INTEGER PRIMARY KEY AUTOINCREMENT,
      room_code TEXT UNIQUE NOT NULL,
      room_type TEXT NOT NULL,
      price_per_day INTEGER NOT NULL,
      status TEXT NOT NULL DEFAULT 'AVAILABLE',
      current_customer_name TEXT,
      current_pet_name TEXT,
      notice TEXT,
      floor TEXT DEFAULT 'Tầng 1 (Khu VIP)',
      is_active INTEGER DEFAULT 1
    );
  `);

  // 7. Services
  db.exec(`
    CREATE TABLE IF NOT EXISTS services (
      service_id INTEGER PRIMARY KEY AUTOINCREMENT,
      service_name TEXT UNIQUE NOT NULL,
      category TEXT NOT NULL,
      unit_price INTEGER NOT NULL,
      description TEXT,
      is_active INTEGER DEFAULT 1
    );
  `);

  // 8. Bookings
  db.exec(`
    CREATE TABLE IF NOT EXISTS bookings (
      booking_id TEXT PRIMARY KEY,
      customer_id INTEGER REFERENCES customers(customer_id),
      customer_name TEXT NOT NULL,
      customer_phone TEXT,
      pet_id INTEGER REFERENCES pets(pet_id),
      pet_name TEXT NOT NULL,
      room_id INTEGER REFERENCES rooms(room_id),
      room_code TEXT NOT NULL,
      check_in_date TEXT NOT NULL,
      check_out_date TEXT NOT NULL,
      days_count INTEGER DEFAULT 1,
      nights_count INTEGER DEFAULT 1,
      room_price_snapshot INTEGER NOT NULL,
      room_total INTEGER NOT NULL,
      service_total INTEGER DEFAULT 0,
      grand_total INTEGER NOT NULL,
      status TEXT NOT NULL DEFAULT 'RESERVED',
      created_at TEXT NOT NULL
    );
  `);

  // 9. Booking Services
  db.exec(`
    CREATE TABLE IF NOT EXISTS booking_services (
      booking_service_id INTEGER PRIMARY KEY AUTOINCREMENT,
      booking_id TEXT NOT NULL REFERENCES bookings(booking_id) ON DELETE CASCADE,
      service_id INTEGER REFERENCES services(service_id),
      service_name TEXT NOT NULL,
      quantity INTEGER DEFAULT 1,
      unit_price_snapshot INTEGER NOT NULL,
      total_price INTEGER NOT NULL,
      status TEXT DEFAULT 'COMPLETED'
    );
  `);

  // 10. Care Plan Items
  db.exec(`
    CREATE TABLE IF NOT EXISTS care_plan_items (
      care_plan_item_id INTEGER PRIMARY KEY AUTOINCREMENT,
      booking_id TEXT NOT NULL REFERENCES bookings(booking_id) ON DELETE CASCADE,
      title TEXT NOT NULL,
      note TEXT,
      scheduled_time TEXT NOT NULL,
      status TEXT NOT NULL DEFAULT 'PENDING',
      performed_by TEXT
    );
  `);

  // 11. Care Logs
  db.exec(`
    CREATE TABLE IF NOT EXISTS care_logs (
      log_id INTEGER PRIMARY KEY AUTOINCREMENT,
      booking_id TEXT REFERENCES bookings(booking_id),
      employee_id INTEGER REFERENCES employees(employee_id),
      care_plan_item_id INTEGER REFERENCES care_plan_items(care_plan_item_id),
      title TEXT NOT NULL,
      description TEXT,
      time TEXT NOT NULL,
      is_completed INTEGER DEFAULT 1,
      recorded_at TEXT NOT NULL
    );
  `);

  // 12. Invoices (UNIQUE booking_id)
  db.exec(`
    CREATE TABLE IF NOT EXISTS invoices (
      invoice_id INTEGER PRIMARY KEY AUTOINCREMENT,
      booking_id TEXT UNIQUE NOT NULL REFERENCES bookings(booking_id),
      invoice_code TEXT UNIQUE NOT NULL,
      customer_name TEXT NOT NULL,
      pet_name TEXT NOT NULL,
      room_code TEXT NOT NULL,
      billed_days INTEGER DEFAULT 1,
      room_total INTEGER NOT NULL,
      service_total INTEGER DEFAULT 0,
      discount_amount INTEGER DEFAULT 0,
      grand_total INTEGER NOT NULL,
      payment_method TEXT NOT NULL,
      issued_by TEXT NOT NULL,
      paid_at TEXT NOT NULL
    );
  `);

  // 13. Inventory Items
  db.exec(`
    CREATE TABLE IF NOT EXISTS inventory_items (
      item_id INTEGER PRIMARY KEY AUTOINCREMENT,
      item_name TEXT NOT NULL,
      category TEXT NOT NULL,
      spec TEXT,
      price INTEGER DEFAULT 0,
      stock INTEGER NOT NULL,
      unit TEXT NOT NULL,
      min_threshold INTEGER DEFAULT 5,
      is_warning INTEGER DEFAULT 0,
      warning_text TEXT
    );
  `);

  // 14. Inventory Transactions
  db.exec(`
    CREATE TABLE IF NOT EXISTS inventory_transactions (
      transaction_id INTEGER PRIMARY KEY AUTOINCREMENT,
      item_id INTEGER NOT NULL REFERENCES inventory_items(item_id),
      employee_id INTEGER REFERENCES employees(employee_id),
      transaction_type TEXT NOT NULL,
      quantity INTEGER NOT NULL,
      reason TEXT,
      recorded_at TEXT NOT NULL
    );
  `);

  // 15. Room Cleaning Logs
  db.exec(`
    CREATE TABLE IF NOT EXISTS room_cleaning_logs (
      cleaning_id INTEGER PRIMARY KEY AUTOINCREMENT,
      room_id INTEGER NOT NULL REFERENCES rooms(room_id),
      room_code TEXT NOT NULL,
      employee_id INTEGER REFERENCES employees(employee_id),
      employee_name TEXT,
      started_at TEXT NOT NULL,
      finished_at TEXT,
      notes TEXT
    );
  `);

  seedInitialData();
}

function seedInitialData() {
  const empCheck = db.prepare('SELECT COUNT(*) as count FROM employees').get();
  if (empCheck.count === 0) {
    console.log('Seeding initial data for PawsInn Backend...');

    // Employees
    const insertEmp = db.prepare(`
      INSERT INTO employees (username, password_hash, display_name, role, is_active)
      VALUES (?, ?, ?, ?, 1)
    `);
    insertEmp.run('NV_HOANGMINH', '12345678', 'Hoàng Minh', 'RECEPTIONIST');
    insertEmp.run('ADMIN_PAWS', 'admin123', 'Quản Trị Viên', 'ADMIN');
    insertEmp.run('NV_THUY', 'thuy123', 'Thú Y / Chăm Sóc', 'CAREGIVER');

    // Shifts
    db.prepare(`
      INSERT INTO shifts (employee_id, shift_name, branch_name, started_at, total_revenue)
      VALUES (1, 'Ca Sáng (07:00 - 15:00)', 'PawsInn Quận 1 – Cơ sở Thảo Điền', '07:00 11/10/2026', 1850000)
    `).run();

    // Customers
    const insertCust = db.prepare(`
      INSERT INTO customers (full_name, phone, address, membership_tier, loyalty_points, total_bookings, notes, created_at)
      VALUES (?, ?, ?, ?, ?, ?, ?, ?)
    `);
    insertCust.run('Mai Phương', '0912 345 678', 'Thảo Điền, TP. Thủ Đức', 'VIP Vàng', 1250, 8, 'Khách VIP, gửi bé Milo và Mimi thường xuyên', '01/03/2024');
    insertCust.run('Trần Tuấn', '0983 889 122', 'Bình Thạnh, TP.HCM', 'Hội Viên Bạc', 380, 2, 'Chủ bé Bơ Poodle', '15/06/2024');
    insertCust.run('Hoàng Nam', '0903 234 567', 'Quận 1, TP.HCM', 'Mới', 50, 1, 'Khách mới gửi mèo Mun', '10/09/2026');
    insertCust.run('Anh Dũng', '0988 567 890', 'Quận 2, TP.HCM', 'Hội Viên Bạc', 450, 3, 'Đang lưu trú phòng P103', '20/04/2024');
    insertCust.run('Chị Linh', '0909 112 233', 'Vinhomes Central Park, Bình Thạnh', 'VIP Vàng', 890, 5, 'Đang lưu trú phòng P104', '12/05/2024');

    // Pets
    const insertPet = db.prepare(`
      INSERT INTO pets (customer_id, pet_name, species, breed, age, weight_kg, status, current_room_code, allergy_warning, diet_notes, vaccination_status, temperature, deworming_date, doctor_name)
      VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    `);
    insertPet.run(1, 'Milo', 'Chó', 'Golden Retriever / Corgi mix', '2 tuổi', 12.4, 'Đang lưu trú', 'P103',
      'Dị ứng thịt bò (Beef Allergy): Tuyệt đối không cấp thức ăn hạt hoặc snack có thành phần thịt bò. Khi ăn sẽ nổi mẩn ngứa và nôn ói.',
      'Ăn hạt Royal Canin, uống sữa lúc 14h', 'Đủ', '38.6°C', '15/09', 'Dr. Lê Văn An');
    insertPet.run(5, 'Mimi', 'Mèo', 'Mèo Anh Lông Ngắn (ALN)', '1.5 tuổi', 4.0, 'Đang lưu trú', 'P104', null,
      'Pate cá ngừ cao cấp, cắt móng định kỳ', 'Đủ', '38.2°C', '20/08', 'Dr. Lê Văn An');
    insertPet.run(2, 'Bé Bơ', 'Chó', 'Poodle Nâu Đỏ', '1 tuổi', 3.5, 'Đặt trước 14/10', null, null,
      'Ăn hạt mềm cho cún con', 'Đủ', '38.5°C', '01/09', 'Dr. Lê Văn An');

    // Rooms
    const insertRoom = db.prepare(`
      INSERT INTO rooms (room_code, room_type, price_per_day, status, current_customer_name, current_pet_name, notice, floor)
      VALUES (?, ?, ?, ?, ?, ?, ?, ?)
    `);
    insertRoom.run('P101', 'Phòng Deluxe Cat', 200000, 'AVAILABLE', null, null, 'Đã khử trùng & sạch', 'Tầng 1 (Khu VIP)');
    insertRoom.run('P102', 'Phòng Standard Dog', 200000, 'AVAILABLE', null, null, 'Sẵn sàng nhận khách', 'Tầng 1 (Khu VIP)');
    insertRoom.run('P103', 'Phòng Standard Dog', 200000, 'OCCUPIED', 'Anh Dũng', 'Milo', 'Trả phòng: 17:00 hôm nay', 'Tầng 1 (Khu VIP)');
    insertRoom.run('P104', 'Phòng VIP Suite Cat', 250000, 'OCCUPIED', 'Chị Linh', 'Mimi', 'Trả phòng: Ngày mai', 'Tầng 1 (Khu VIP)');

    // Services
    const insertServ = db.prepare(`
      INSERT INTO services (service_name, category, unit_price, description)
      VALUES (?, ?, ?, ?)
    `);
    insertServ.run('Gói Tắm sấy & Spa grooming', 'Spa & Grooming', 200000, 'Vệ sinh trọn gói lông dài, sấy thơm và cắt móng');
    insertServ.run('Snack thưởng & Pate cao cấp', 'Thức ăn hạt', 50000, '2 gói que gặm sạch răng và pate');
    insertServ.run('Spa tắm sấy đón về', 'Spa & Grooming', 150000, 'Thực hiện lúc 15:00 ngày check-out');

    // Booking P103
    const bId = '#BK-20261011-P103';
    db.prepare(`
      INSERT INTO bookings (booking_id, customer_id, customer_name, customer_phone, pet_id, pet_name, room_id, room_code, check_in_date, check_out_date, days_count, nights_count, room_price_snapshot, room_total, service_total, grand_total, status, created_at)
      VALUES (?, 4, 'Anh Dũng', '0988 567 890', 1, 'Milo', 3, 'P103', '11/10/2026 • 10:00', '13/10/2026 • 17:00', 2, 1, 200000, 400000, 250000, 650000, 'CHECKED_IN', '11/10/2026')
    `).run(bId);

    // Care Plan Items
    const insertCarePlan = db.prepare(`
      INSERT INTO care_plan_items (booking_id, title, note, scheduled_time, status, performed_by)
      VALUES (?, ?, ?, ?, ?, ?)
    `);
    insertCarePlan.run(bId, 'Cho ăn hạt Royal Canin: 100 g', 'Bát đầy + nước sạch • 12:00', '12:00', 'COMPLETED', 'Hoàng Minh');
    insertCarePlan.run(bId, 'Dạo sân chơi cỏ nhân tạo: 15p', 'Vận động nhẹ nhàng • Dự kiến 15:00', '15:00', 'IN_PROGRESS', 'Hoàng Minh');
    insertCarePlan.run(bId, 'Uống men tiêu hóa Bio-Clac: 1 gói', 'Trộn cùng thức ăn tối • Dự kiến 18:00', '18:00', 'PENDING', 'Hoàng Minh');

    // Care Logs
    const insertCareLog = db.prepare(`
      INSERT INTO care_logs (booking_id, employee_id, title, description, time, is_completed, recorded_at)
      VALUES (?, 1, ?, ?, ?, 1, '11/10/2026')
    `);
    insertCareLog.run(bId, 'Đã cho ăn hạt Royal Canin', 'Ăn hết 1 bát đầy + uống nước sạch', '12:00');
    insertCareLog.run(bId, 'Đã dạo sân chơi cỏ nhân tạo', 'Vận động 30 phút, tinh thần vui vẻ', '15:00');
    insertCareLog.run(bId, 'Gói Spa sấy lông cao cấp', 'Đã vệ sinh tai, cắt móng & xịt dưỡng thơm', 'Hoàn thành');

    // Inventory
    const insertInv = db.prepare(`
      INSERT INTO inventory_items (item_name, category, spec, price, stock, unit, min_threshold, is_warning, warning_text)
      VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
    `);
    insertInv.run('Thức ăn Royal Canin Maxi', 'Thức ăn hạt', 'Túi 1.5kg • Dành cho Corgi & Golden', 280000, 12, 'túi', 5, 0, null);
    insertInv.run('Sữa tắm thú cưng SOS', 'Spa & Tắm', 'Chai 530ml • Hương hoa thơm lâu', 0, 2, 'chai', 5, 1, 'CẢNH BÁO NHẬP HÀNG! Tồn kho nguy cấp 02 chai');
    insertInv.run('Pate Ciao Cho Mèo Cá Ngừ', 'Snack', 'Gói 60g • Cho mèo Anh lông ngắn', 25000, 24, 'gói', 10, 0, null);
    insertInv.run('Cát vệ sinh đậu nành Tofu', 'Vật tư', 'Bao 6L • Phòng VIP Suite Cat', 110000, 18, 'bao', 5, 0, null);

    console.log('Seeding completed successfully!');
  }

  // Ensure P104 active booking exists if P104 is OCCUPIED
  const p104Room = db.prepare("SELECT * FROM rooms WHERE room_code = 'P104' AND status = 'OCCUPIED'").get();
  const p104Booking = db.prepare("SELECT * FROM bookings WHERE room_code = 'P104' AND status = 'CHECKED_IN'").get();
  if (p104Room && !p104Booking) {
    db.prepare(`
      INSERT OR IGNORE INTO bookings (booking_id, customer_id, customer_name, customer_phone, pet_id, pet_name, room_id, room_code, check_in_date, check_out_date, days_count, nights_count, room_price_snapshot, room_total, service_total, grand_total, status, created_at)
      VALUES ('#BK-20261011-P104', 1, 'Chị Linh', '0909 112 233', 2, 'Mimi', 4, 'P104', '11/10/2026 • 09:00', '14/10/2026 • 12:00', 2, 2, 250000, 500000, 150000, 650000, 'CHECKED_IN', '11/10/2026')
    `).run();
  }
}

initDatabase();

module.exports = db;
