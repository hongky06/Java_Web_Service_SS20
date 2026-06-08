# BÁO CÁO TÍCH HỢP HỆ THỐNG BẢO MẬT EMS

## 1. Phân biệt Access Token và Refresh Token
| Tiêu chí | Access Token | Refresh Token |
| :--- | :--- | :--- |
| **Mục đích** | Xác thực người dùng và cấp quyền truy cập ngay lập tức vào các tài nguyên/API bảo mật. | Xin cấp lại một Access Token mới mà không bắt người dùng phải nhập lại mật khẩu. |
| **Vòng đời** | Ngắn (ví dụ: 15 phút) nhằm giảm thiểu thiệt hại nếu bị rò rỉ. | Dài (ví dụ: 7 ngày) giúp duy trì phiên làm việc lâu dài. |
| **Lưu trữ phía Client** | Nên lưu ở **Memory (Biến trong mã JavaScript)** hoặc **HttpOnly Cookie** để tránh tấn công XSS. | Bắt buộc phải lưu trong **HttpOnly Cookie** bảo mật (với cờ Secure, SameSite) để chống đánh cắp qua JS script. |

## 2. Rủi ro rò rỉ và Phương án phòng ngự bằng cờ `revoked`
* **Rủi ro khi bị lộ:**
    * Nếu lộ **Access Token**: Kẻ tấn công có thể giả mạo nhân sự truy cập API nghiệp vụ trong thời gian ngắn (tối đa 15 phút).
    * Nếu lộ **Refresh Token**: Kẻ tấn công có thể liên tục tạo ra các Access Token mới để chiếm quyền điều khiển tài khoản dài hạn.
* **Cơ chế phòng ngự của hệ thống:**
    * Việc áp dụng cờ `revoked = true` và `expired = true` trong bảng `Token` giúp hệ thống phá vỡ tính chất "hoàn toàn không trạng thái" (Pure Stateless) một cách có kiểm soát.
    * Ngay khi nhân viên nhấn **Logout**, hoặc quản trị viên phát hiện bất thường, hệ thống sử dụng **Stream API** quét qua toàn bộ token đang hoạt động của người dùng đó trong DB và lập tức bật cờ `revoked = true`.
    * Tại `JwtAuthenticationFilter`, dù chuỗi JWT kẻ tấn công đang giữ còn hạn (về mặt thời gian mã hóa), hệ thống vẫn đối soát DB, thấy cờ `revoked = true` sẽ ngay lập tức chặn đứng request bằng lỗi `401 Unauthorized`.