CREATE DATABASE qlchdt
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE qlchdt;

-- 1. Bảng Nhân viên & Tài khoản (TV 1 dùng đăng nhập + TV 4 làm CRUD)
CREATE TABLE nhanvien (
    ma_nv      VARCHAR(10)  PRIMARY KEY,
    ho_ten     VARCHAR(100) NOT NULL,
    sdt        VARCHAR(15)  NOT NULL,
    vai_tro    VARCHAR(20)  NOT NULL,   -- ADMIN | BAN_HANG | KY_THUAT
    ten_dn     VARCHAR(30)  UNIQUE NOT NULL,
    salt       VARCHAR(32)  NOT NULL,
    mat_khau   CHAR(64)     NOT NULL,   -- SHA-256(salt + mật khẩu)
    trang_thai VARCHAR(30)  NOT NULL DEFAULT 'Đang làm'
);

-- 2. Bảng Nhà cung cấp (TV 1 làm CRUD)
CREATE TABLE nhacungcap (
    ma_ncc     VARCHAR(10)  PRIMARY KEY,
    ten_ncc    VARCHAR(100) NOT NULL,
    sdt        VARCHAR(15)  NOT NULL,
    email      VARCHAR(100),
    dia_chi    VARCHAR(200),
    trang_thai VARCHAR(30)  NOT NULL DEFAULT 'Đang hợp tác'
);

-- 3. Bảng Sản phẩm (TV 2 làm CRUD)
CREATE TABLE sanpham (
    ma_sp        VARCHAR(10)   PRIMARY KEY,
    ten_sp       VARCHAR(150)  NOT NULL,
    danh_muc     VARCHAR(50)   NOT NULL, -- Điện thoại | Phụ kiện
    hang         VARCHAR(50)   NOT NULL,
    gia_ban      DECIMAL(15,0) NOT NULL CHECK (gia_ban > 0),
    so_luong_ton INT           NOT NULL DEFAULT 0 CHECK (so_luong_ton >= 0),
    bao_hanh     VARCHAR(50)   NOT NULL,
    trang_thai   VARCHAR(30)   NOT NULL DEFAULT 'Đang bán'
);

-- 4. Bảng Khách hàng (TV 3 làm CRUD)
CREATE TABLE khachhang (
    ma_kh      VARCHAR(10)  PRIMARY KEY,
    ho_ten     VARCHAR(100) NOT NULL,
    sdt        VARCHAR(15)  NOT NULL,
    email      VARCHAR(100),
    dia_chi    VARCHAR(200),
    trang_thai VARCHAR(30)  NOT NULL DEFAULT 'Hoạt động'
);

-- 5. Bảng Đơn bán (TV 5 làm CRUD + trừ tồn kho)
CREATE TABLE donban (
    ma_db         VARCHAR(10)   PRIMARY KEY,
    ngay_ban      DATE          NOT NULL,
    ma_kh         VARCHAR(10)   NOT NULL,
    ma_sp         VARCHAR(10)   NOT NULL,
    so_luong      INT           NOT NULL CHECK (so_luong > 0),
    don_gia       DECIMAL(15,0) NOT NULL,
    tong_tien     DECIMAL(15,0) NOT NULL,
    pt_thanh_toan VARCHAR(50)   NOT NULL, -- Tiền mặt | Chuyển khoản | Thẻ
    trang_thai    VARCHAR(30)   NOT NULL DEFAULT 'Hoàn tất',
    FOREIGN KEY (ma_kh) REFERENCES khachhang(ma_kh),
    FOREIGN KEY (ma_sp) REFERENCES sanpham(ma_sp)
);

-- === DỮ LIỆU MẪU ===

-- 3 tài khoản test (mật khẩu chung: 123456)
INSERT INTO nhanvien VALUES
('NV01', 'Nguyễn Đức Huy',   '0901111111', 'ADMIN',    'admin',   'salt_admin_01',
    SHA2(CONCAT('salt_admin_01', '123456'), 256), 'Đang làm'),
('NV02', 'Nguyễn Hoàng Việt','0902222222', 'BAN_HANG', 'banhang', 'salt_bh_02',
    SHA2(CONCAT('salt_bh_02', '123456'), 256), 'Đang làm'),
('NV03', 'Nguyễn Văn Hùng',  '0903333333', 'KY_THUAT', 'kythuat', 'salt_kt_03',
    SHA2(CONCAT('salt_kt_03', '123456'), 256), 'Đang làm');

INSERT INTO nhacungcap VALUES
('NCC01', 'Apple Việt Nam',       '0243111111', 'contact@applevn.com',  'Quận 1, TP.HCM',       'Đang hợp tác'),
('NCC02', 'Samsung Vina',         '0243222222', 'sales@samsung.vn',     'Cầu Giấy, Hà Nội',     'Đang hợp tác'),
('NCC03', 'Phân phối Digiworld',  '0243333333', 'info@dgw.com.vn',      'Đống Đa, Hà Nội',      'Đang hợp tác');

INSERT INTO sanpham VALUES
('SP01', 'iPhone 16 Pro Max 256GB',   'Điện thoại', 'Apple',   32990000, 10, '12 tháng', 'Đang bán'),
('SP02', 'Samsung Galaxy S25 Ultra',  'Điện thoại', 'Samsung', 29990000, 8,  '12 tháng', 'Đang bán'),
('SP03', 'Xiaomi 15 256GB',           'Điện thoại', 'Xiaomi',  18990000, 12, '18 tháng', 'Đang bán'),
('SP04', 'AirPods Pro 2 USB-C',       'Phụ kiện',   'Apple',    5490000, 20, '12 tháng', 'Đang bán'),
('SP05', 'Sạc nhanh Anker 45W',       'Phụ kiện',   'Khác',      450000, 35, '6 tháng',  'Đang bán');

INSERT INTO khachhang VALUES
('KH01', 'Trần Minh Tuấn',  '0912345678', 'tuan@gmail.com',  'Thạch Thất, Hà Nội', 'Hoạt động'),
('KH02', 'Lê Thị Mai',      '0987654321', 'mai@gmail.com',   'Nam Từ Liêm, Hà Nội','Hoạt động'),
('KH03', 'Phạm Quốc Bảo',   '0933445566', 'bao@gmail.com',   'Hà Đông, Hà Nội',    'Hoạt động');

INSERT INTO donban VALUES
('DB01', '2026-12-20', 'KH01', 'SP01', 1, 32990000, 32990000, 'Chuyển khoản', 'Hoàn tất'),
('DB02', '2026-12-22', 'KH02', 'SP04', 2,  5490000, 10980000, 'Tiền mặt',     'Hoàn tất');