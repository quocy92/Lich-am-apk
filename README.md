# Lịch Việt – Android

Ứng dụng lịch âm dương Việt Nam cho Android, giao diện hiện đại. Dự án dùng Kotlin + Android WebView; phần lịch được kế thừa từ các tài nguyên JavaScript có trong APK `lichviet.apk` do người dùng cung cấp.

## Chức năng hiện có

- Trang hôm nay: ngày dương, âm lịch, Can Chi và thông tin trong ngày.
- Lịch tháng, chuyển tháng, chọn ngày.
- Ngày lễ dương lịch và các ngày lễ âm lịch được khai báo trong mã nguồn.
- Ngày hoàng đạo/hắc đạo, 12 trực, xem ngày theo tuổi.
- Giao diện sáng/tối theo hệ thống.
- Mục thời tiết có sẵn trong giao diện gốc; khả năng lấy dữ liệu phụ thuộc dịch vụ và quyền mạng.

> Lưu ý: Các đánh giá ngày tốt/xấu là nội dung tham khảo theo lịch vạn niên dân gian, không phải dự báo hay tư vấn khoa học.

## Yêu cầu

- Android Studio bản hỗ trợ Android Gradle Plugin 8.7.3
- JDK 17
- Android SDK 35

## Chạy dự án

1. Giải nén mã nguồn.
2. Mở thư mục `LichViet-Android` bằng Android Studio.
3. Chờ Gradle Sync hoàn tất.
4. Chọn thiết bị Android hoặc emulator.
5. Nhấn **Run**.

## Build APK

Trong Android Studio: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

Hoặc dùng terminal có Gradle:

```bash
gradle assembleDebug
```

APK debug nằm tại:

`app/build/outputs/apk/debug/app-debug.apk`

## Đưa lên GitHub

Tạo repository mới, ví dụ `lich-viet-android`, sau đó chạy:

```bash
git init
git add .
git commit -m "Initial Lich Viet Android project"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/lich-viet-android.git
git push -u origin main
```

## Build APK tự động bằng GitHub Actions

Workflow `.github/workflows/android.yml` sẽ build APK debug khi push lên nhánh `main` hoặc khi chạy thủ công. Tải APK ở phần **Actions → workflow run → Artifacts**.

## Cấu trúc

```text
LichViet-Android/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/vn/lichviet/app/MainActivity.kt
│       ├── res/values/styles.xml
│       └── assets/
│           ├── index.html
│           ├── app.js
│           ├── lunar.js
│           ├── style.css
│           └── modern.css
├── .github/workflows/android.yml
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Ghi chú kỹ thuật

- Thuật toán âm lịch `lunar.js` được giữ từ APK nguồn để duy trì cách tính lịch gốc.
- Ứng dụng chạy nội dung cục bộ trong WebView; không cần máy chủ riêng cho phần lịch.
- Đây là bản nền tảng đầu tiên. Các tính năng Android native như widget màn hình chính, đồng bộ lịch hệ thống, thông báo và vị trí nền cần được bổ sung riêng nếu muốn có đầy đủ như ứng dụng APK ban đầu.
- Trước khi phát hành công khai, cần rà soát quyền sử dụng đối với tên, biểu tượng, nội dung và mã nguồn được trích xuất từ APK.
