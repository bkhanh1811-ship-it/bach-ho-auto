# Bật GitHub Actions (làm một lần)

Ứng dụng Muse trên GitHub không có quyền ghi vào `.github/workflows/`,
nên hai file workflow được để sẵn tại thư mục này. Chủ kho cần tạo đúng
hai file sau trên nhánh `main` với nội dung y hệt:

- `.github/workflows/ci.yml` — chép từ `docs/github-workflows/ci.yml`
- `.github/workflows/release.yml` — chép từ `docs/github-workflows/release.yml`

Cách nhanh nhất trên web GitHub: mở file mẫu, bấm nút chép nội dung,
rồi **Add file → Create new file**, gõ đường dẫn
`.github/workflows/release.yml`, dán nội dung và commit. Làm tương tự
với `ci.yml`.

Ngay khi `release.yml` được commit lên `main`, GitHub Actions tự chạy
kiểm thử, biên dịch APK và đăng Release `v2.0.0` kèm `SHA256SUMS`.

## Lite và workflow đang chạy

Từ bản Lite, mã nguồn có hai flavor (`full` và `lite`). Workflow đang chạy
trên GitHub vẫn là bản cũ (gọi `:app:assembleDebug`, đăng
`app-debug.apk` + mọi file trong `out/`), và nó **vẫn đóng gói đủ cả hai
bản** nhờ task `collectEditionApks` trong `app/build.gradle.kts`: bản đầy đủ
được chép về đường dẫn cũ, APK Lite được đặt sẵn vào `out/` để Release đăng
kèm. Không bắt buộc sửa workflow.

Hai file mẫu trong thư mục này là bản sạch hơn (build/test riêng từng
flavor, ghi chú Release nhắc cả Lite). Khi nào tiện, chép đè chúng lên
`.github/workflows/ci.yml` và `.github/workflows/release.yml` trên web
GitHub như hướng dẫn ở trên; sau đó task `collectEditionApks` chỉ còn là
tiện ích khi build tay.
