# Lịch Việt Nam 🇻🇳

<p align="center">
  <img src="logo.png" alt="Logo Lịch Việt Nam" width="200"/>
</p>

<p align="center">
  <strong>Ứng dụng lịch Việt Nam đầy đủ tính năng với hỗ trợ âm lịch và ngày lễ</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-API%2028+-3DDC84?style=flat&logo=android&logoColor=white" alt="Android API"/>
  <img src="https://img.shields.io/badge/Kotlin-2.2.0-7F52FF?style=flat&logo=kotlin&logoColor=white" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Jetpack%20Compose-2025.07.00-4285F4?style=flat&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose"/>
  <img src="https://img.shields.io/badge/License-MIT-green.svg" alt="License"/>
</p>

## 📖 Mô tả

Lịch Việt Nam là một ứng dụng lịch hiện đại được thiết kế đặc biệt cho người Việt Nam. Ứng dụng kết hợp hoàn hảo giữa dương lịch và âm lịch, cùng với hệ thống ngày lễ đầy đủ và các widget tiện ích cho màn hình chính.

## ✨ Tính năng chính

### 📅 Giao diện lịch đa dạng
- **Xem theo tuần**: Hiển thị 7 ngày trong tuần với chi tiết đầy đủ
- **Xem theo tháng**: Tổng quan toàn bộ tháng với ngày âm lịch
- **Xem theo năm**: Lướt qua 12 tháng trong năm một cách nhanh chóng

### 🌙 Hỗ trợ âm lịch
- Chuyển đổi tự động giữa dương lịch và âm lịch
- Hiển thị ngày âm lịch cho từng ngày dương lịch
- Hỗ trợ tháng nhuận âm lịch
- Tên tháng âm lịch truyền thống (Giêng, Hai, Ba, ..., Chạp)
- Thông tin Can Chi (Giáp, Ất, Bính, Đinh, Mậu, Kỷ, Canh, Tân, Nhâm, Quý)
- Thông tin 12 con giáp (Tý, Sửu, Dần, Mão, Thìn, Tỵ, Ngọ, Mùi, Thân, Dậu, Tuất, Hợi)

### 🎉 Ngày lễ và sự kiện
- **Ngày lễ dương lịch**: Tết Dương lịch, Ngày Giải phóng miền Nam, Ngày Quốc tế Lao động, Ngày Thương binh Liệt sĩ, Ngày Quốc khánh, Ngày Phụ nữ Việt Nam, Ngày Nhà giáo Việt Nam, Ngày thành lập Quân đội Nhân dân Việt Nam
- **Ngày lễ âm lịch**: Tết Nguyên đán, Giỗ Tổ Hùng Vương, Tết Trung thu, Tết Hàn thực
- **Cập nhật tự động**: Hệ thống cập nhật ngày lễ từ xa mà không cần cập nhật ứng dụng
- **Mã màu**: Mỗi loại ngày lễ có màu sắc riêng để dễ phân biệt

### 📱 Widget màn hình chính
- **Widget Tháng**: Hiển thị toàn bộ tháng hiện tại
- **Widget Tuần**: Hiển thị tuần hiện tại
- **Widget Ngày**: Hiển thị ngày hiện tại với thông tin âm lịch
- **Widget Âm lịch**: Hiển thị ngày âm lịch hiện tại

### ⚙️ Cài đặt tùy chỉnh
- **Chế độ giao diện**: Sáng, Tối, hoặc Theo hệ thống
- **Định dạng ngày**: Nhiều tùy chọn hiển thị ngày tháng năm (DD/MM/YYYY, DD-MM-YYYY, v.v.)
- **Ngày đầu tuần**: Chọn Chủ Nhật hoặc Thứ Hai làm ngày đầu tuần
- **Số 0 đằng trước**: Tùy chọn hiển thị "07/2025" hoặc "7/2025"
- **Định dạng tháng-năm**: Tùy chỉnh cách hiển thị tháng và năm
- **Đa ngôn ngữ**: Chủ yếu hỗ trợ Tiếng Việt với một số chuỗi tiếng Anh

## 🛠️ Công nghệ sử dụng

### Frontend
- **Jetpack Compose 2025.07.00**: UI framework hiện đại của Android
- **Material Design 3**: Thiết kế giao diện theo chuẩn Google
- **Navigation Compose 2.9.3**: Điều hướng trong ứng dụng

### Backend & Data
- **Kotlin Coroutines**: Xử lý bất đồng bộ
- **DataStore 1.1.7**: Lưu trữ cài đặt người dùng
- **JSON (kotlinx-serialization 1.9.0)**: Định dạng dữ liệu ngày lễ
- **OkHttp 5.1.0**: Tải dữ liệu từ server

### Architecture
- **MVVM Pattern**: Kiến trúc Model-View-ViewModel
- **Repository Pattern**: Quản lý dữ liệu tập trung
- **Dependency Injection**: Quản lý dependencies

### Widget & Services
- **Glance 1.1.1**: Framework tạo widget hiện đại cho Android
- **WorkManager 2.10.3**: Cập nhật dữ liệu và widget định kỳ
- **kotlinx-datetime 0.7.1**: Thư viện xử lý ngày tháng hiện đại

### Lunar Calendar
- **@nghiavuive/lunar_date_vi 2.0.1**: Thư viện chuyển đổi âm lịch Việt Nam
- **LunarCalendarConverter**: Module tự phát triển cho tính toán âm lịch

## 📋 Yêu cầu hệ thống

- **Android**: 9.0 (API level 28) trở lên
- **Target SDK**: API 36
- **RAM**: Tối thiểu 2GB
- **Dung lượng**: Khoảng 10MB
- **Quyền**: Internet (để cập nhật ngày lễ)

## 🚀 Cài đặt

### Từ Source Code

1. **Clone repository**:
```bash
git clone https://github.com/LichViet/Android.git lich-viet-android
cd lich-viet-android.
```

2. **Mở project** bằng Android Studio

3. **Sync Gradle** và đợi tải dependencies

4. **Build và chạy** trên thiết bị hoặc emulator

### Build APK

```bash
./gradlew assembleRelease
```

APK sẽ được tạo tại: `app/build/outputs/apk/release/`

## 📚 Hướng dẫn sử dụng

### Điều hướng cơ bản
- **Vuốt trái/phải**: Chuyển tháng/tuần
- **Nhấn "Hôm nay"**: Quay về ngày hiện tại
- **Tab dưới cùng**: Chuyển giữa Tuần/Tháng/Năm

### Thêm Widget
1. Nhấn giữ màn hình chính
2. Chọn "Widget"
3. Tìm "Lịch Việt Nam"
4. Kéo widget mong muốn vào màn hình

### Cài đặt ứng dụng
1. Mở ứng dụng
2. Nhấn biểu tượng "Cài đặt" ở góc trên cùng
3. Tùy chỉnh các tùy chọn:
   - **Giao diện**: Chọn chế độ sáng/tối/theo hệ thống
   - **Định dạng ngày**: Tùy chỉnh cách hiển thị ngày tháng
   - **Ngày đầu tuần**: Chọn Chủ Nhật hoặc Thứ Hai
   - **Số 0 đằng trước**: Bật/tắt hiển thị số 0

## 🎨 Giao diện

### Màn hình chính
- **Header**: Tháng/năm hiện tại với nút điều hướng
- **Nội dung**: Lịch với ngày âm lịch và ngày lễ
- **Bottom bar**: Tab chuyển view

### Màn hình cài đặt
- **Giao diện**: Chuyển đổi giữa chế độ sáng, tối, hoặc theo hệ thống
- **Định dạng ngày**: Nhiều tùy chọn hiển thị ngày tháng năm
- **Ngày đầu tuần**: Chọn Chủ Nhật hoặc Thứ Hai
- **Số 0 đằng trước**: Tùy chỉnh hiển thị số 0 trong ngày/tháng

## 📅 Cập nhật ngày lễ

### Tự động
Ứng dụng tự động kiểm tra cập nhật ngày lễ mỗi 7 ngày một lần.

### Thủ công
Có thể cập nhật file `holidays.json` và đẩy lên server để cập nhật toàn bộ người dùng.

## 🔧 Development

### Cấu trúc project
```
lich-viet-android/
├── app/
│   ├── src/main/java/me/lich/viet/
│   │   ├── base/           # Base classes
│   │   ├── data/           # Data layer & models
│   │   ├── navigation/     # Navigation logic
│   │   ├── screens/        # UI screens (Calendar, Settings)
│   │   ├── ui/             # UI components & theme
│   │   ├── utils/          # Utility classes
│   │   ├── viewmodel/      # ViewModels
│   │   └── widget/         # Home screen widgets
│   ├── assets/holidays/    # Holiday data
│   └── res/                # Resources
└── buildSrc/               # Build configuration
```

### Key classes
- `CalendarViewModel`: Quản lý state của lịch
- `LunarCalendarConverter`: Chuyển đổi âm/dương lịch
- `HolidayDataLoader`: Tải dữ liệu ngày lễ từ JSON
- `VietnameseHolidays`: Quản lý cache và truy xuất ngày lễ
- `CalendarScreen`: Màn hình lịch chính
- `SettingsDataStore`: Quản lý cài đặt người dùng
- `DateWidget`, `WeekWidget`, `MonthWidget`, `LunarDateWidget`: Các widget màn hình chính

### Testing
```bash
# Unit tests
./gradlew testDebugUnitTest

# Instrumentation tests  
./gradlew connectedAndroidTest
```

## 🤝 Đóng góp

Chúng tôi hoan nghênh mọi đóng góp! Vui lòng:

1. **Fork** repository
2. **Tạo branch** cho feature: `git checkout -b feature/amazing-feature`
3. **Commit** thay đổi: `git commit -m 'Add amazing feature'`
4. **Push** lên branch: `git push origin feature/amazing-feature`
5. **Tạo Pull Request`

### Quy tắc đóng góp
- Code phải tuân theo Kotlin coding conventions
- Cập nhật documentation khi cần
- Commit message bằng tiếng Anh

## 🐛 Báo lỗi

Nếu bạn phát hiện lỗi, vui lòng tạo issue mới với:
- **Mô tả lỗi**: Chi tiết về lỗi gặp phải
- **Các bước tái hiện**: Cách tái hiện lỗi
- **Thiết bị**: Model và version Android
- **Screenshots**: Nếu có thể

## 📝 Changelog

### v1.0.0 (2025-01-24)
- ✅ Ra mắt ứng dụng với đầy đủ tính năng cơ bản
- ✅ Hỗ trợ âm lịch và dương lịch với thông tin Can Chi
- ✅ 4 loại widget màn hình chính (Tháng, Tuần, Ngày, Âm lịch)
- ✅ Đa ngôn ngữ (Việt/Anh)
- ✅ Hệ thống ngày lễ đầy đủ
- ✅ Theme tối/sáng/theo hệ thống
- ✅ Cài đặt tùy chỉnh đa dạng

## 🔮 Roadmap

### v1.1.0
- [ ] Cập nhật ngày lễ từ máy chủ từ xa

## 📞 Liên hệ

- **Email**: mr.thinhbuzz@gmail.com
- **GitHub**: [@thinhbuzz](https://github.com/thinhbuzz)

## 📄 License

Dự án này được phân phối dưới giấy phép MIT. Xem [LICENSE](LICENSE) để biết thêm chi tiết.

---

<p align="center">
  <strong>Made with ❤️ for Vietnamese community</strong><br>
  <em>Tạo bởi cộng đồng, vì cộng đồng người Việt</em>
</p>

## 🙏 Lời cảm ơn

- Cộng đồng Android Developers Việt Nam
- [@nghiavuive/lunar_date_vi](https://github.com/NghiaCaNgao/LunarDate) - Thư viện âm lịch
- Tất cả contributors đã đóng góp
- Người dùng đã tin tưởng và sử dụng ứng dụng

---

*Nếu ứng dụng hữu ích, đừng quên cho chúng tôi một ⭐ trên GitHub!*
