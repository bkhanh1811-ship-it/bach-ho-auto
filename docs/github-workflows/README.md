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
