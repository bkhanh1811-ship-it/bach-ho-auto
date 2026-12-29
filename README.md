# Bạch Hổ Auto

Ứng dụng **thay thế Android Auto gốc** cho điện thoại Android nội địa Trung Quốc
(REDMI K80 Pro) dùng trên **VinFast VF3**: cắm cáp USB vào xe, màn hình xe hiện
giao diện chọn ứng dụng, chia đôi hai ứng dụng cùng lúc như bản đồ và YouTube.

Bạch Hổ Auto dựa trên [AARE](https://github.com/prototux/AARE) của prototux,
phát hành theo giấy phép **GPL-3.0** (xem [LICENSE](LICENSE) và
[README-AARE.md](README-AARE.md) để biết toàn bộ tính năng của dự án gốc).
Không cần Google Play Services, không tài khoản, không thu thập dữ liệu.

## Tính năng

- Thay thế phía điện thoại của Android Auto qua USB (và không dây nếu xe hỗ trợ),
  không cần Android Auto gốc nên chạy được trên ROM nội địa Trung Quốc.
- Màn hình chọn mọi ứng dụng; ứng dụng điện thoại thường chạy trên màn xe qua
  Shizuku (không root), chế độ hành khách gỡ giới hạn khi lái.
- **Chia đôi màn hình** hai ứng dụng, kéo thanh chia tới tỉ lệ
  70:30, 60:40, 55:45, 50:50 (và ngược lại), nút **đổi bên** trái/phải ngay
  trên thanh chia. Chia màn hình bật sẵn mặc định.
- Giao diện tiếng Việt, cấu hình hướng tới VF3 + K80 Pro.
- **Chế độ ngân hàng** trong trang Giới thiệu: mở nhanh Shizuku để dừng và
  Tùy chọn nhà phát triển để tắt gỡ lỗi không dây trước khi dùng app ngân hàng.
- Tải chứng chỉ Android Auto của Google bằng một chạm để màn xe nguyên bản
  chấp nhận kết nối (theo cơ chế của AARE).

## Tải và cài đặt

1. Tải `bach-ho-auto-2.0.0.apk` ở mục **Releases** của kho này, cài lên K80 Pro
   (cho phép cài ứng dụng từ trình duyệt/tệp). APK ký bằng khóa debug nên cài
   bản mới đè bản cũ có thể phải gỡ bản cũ trước.
2. Cài **Shizuku** (CH Play hoặc GitHub của Shizuku), bật Tùy chọn nhà phát
   triển + Gỡ lỗi không dây, khởi động Shizuku bằng mã ghép nối, cấp quyền cho
   Bạch Hổ Auto. Sau mỗi lần khởi động lại điện thoại phải khởi động Shizuku lại.
3. Mở Bạch Hổ Auto, làm theo các bước thiết lập, cấp quyền thông báo, vị trí,
   micro, danh bạ theo nhu cầu. Bật **chứng chỉ Android Auto** trong cài đặt
   nếu màn xe từ chối kết nối.
4. Đỗ xe an toàn, cắm cáp USB tốt vào VF3, chọn Android Auto trên màn xe.
   Lần đầu có thể phải xác nhận ghép nối trên điện thoại và màn xe.
5. Trên màn xe: mở ứng dụng bản đồ, nhấn giữ biểu tượng ứng dụng thứ hai trên
   thanh dưới để mở cạnh bên (chia màn hình), kéo thanh chia để đổi tỉ lệ,
   bấm nút đổi bên ở giữa thanh chia để hoán đổi trái/phải.

## Cảnh báo

- **Không xem video hay thao tác màn hình khi đang lái xe.** Chỉ dùng khi đỗ
  xe hoặc để hành khách thao tác.
- VF3 chưa nằm trong danh sách xe đã thử của AARE (78 xe: 32 chạy tốt, 24 chạy
  có lỗi, 22 chưa chạy). Hãy thử khi đỗ xe và báo lỗi kèm ảnh màn hình/log.
- Quyền ADB/Shizuku là quyền nhạy cảm: chỉ cấp cho ứng dụng này, không chia sẻ
  mã ghép gỡ lỗi với người lạ. Trước khi dùng ứng dụng ngân hàng, hãy dừng
  Shizuku và tắt gỡ lỗi không dây/USB (mục Chế độ ngân hàng trong ứng dụng).
- Netflix và ứng dụng ngân hàng hiển thị đen màn hình trên xe do chống sao chép.

## Biên dịch từ mã nguồn

Cần JDK 17–21, Android SDK 37 và Gradle 9.9.3:

```sh
gradle :app:assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

Kho này không chứa file nhị phân (ảnh chụp màn hình, font DSEG7, gradle-wrapper.jar
của dự án gốc) nên dùng Gradle cài sẵn thay cho `./gradlew`, và đồng hồ đoạn dùng
font monospace. GitHub Actions tự biên dịch, chạy kiểm thử và đăng APK ở Releases
mỗi lần đẩy lên nhánh `main`.

## Giấy phép và ghi nguồn

GPL-3.0. Mã nguồn gốc: [prototux/AARE](https://github.com/prototux/AARE).
Bạch Hổ Auto là bản fork Việt hóa, thêm tỉ lệ chia màn hình 70:30/60:40/55:45,
nút đổi bên, mặc định bật chia màn hình và chế độ ngân hàng.
