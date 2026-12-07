# Dữ liệu mẫu Driver để demo giao diện

Đây là bộ mẫu của Driver, đề xuất cho nhóm đối chiếu; chưa mặc định Customer/Owner/Admin đã dùng cùng dữ liệu. Không cần database. Mến nối đăng nhập vào `com.ute.foodgo.driver.TrangChuActivity`, không truyền `kich_ban` khi muốn giữ tiến độ local.

## Ba đơn chuẩn

| Mã đơn | Quán | Khách | Món | Tiền món | Phí giao | Thanh toán | Thu hộ | Thu nhập demo | Không nhựa |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| FG1019 | Quán Ăn Ngon | Võ Thị Lan | Phở Bò Gân 55.000 + Chả Giò 25.000 | 80.000 | 20.000 | Tiền mặt | 100.000 | 15.000 | Có |
| FG1020 | Pizza Fresh | Võ Thị Lan | Pizza hải sản | 80.000 | 8.000 | Tiền mặt | 88.000 | 6.000 | Có |
| FG1021 | Pizza Fresh | Nguyễn Văn Minh | Pizza phô mai | 60.000 | 8.000 | Trả trước | 0 | 6.000 | Không |

FG1019 là chuyến đơn; FG1020 → FG1021 là một chuyến ghép cùng quán, nhận cả chuyến. Địa chỉ và món nằm tại `DuLieuDonMau.kt`; không dùng thông tin liên hệ mẫu để gọi/gửi thật. Thu nhập chỉ tính sau khi giao thành công, không cộng tiền thu hộ vào thu nhập.

## Dữ liệu các màn

- Trang chủ, popup và Đơn giao lấy cùng model đề nghị; đồng hồ hết hạn vẫn giữ 25/45 giây.
- Lịch sử/Thu nhập có nền 31 ngày, gồm đơn lẻ và ghép; Hôm nay có 8 chuyến, 11 đơn, thu nhập 111.000đ trước các lần giao thử.
- Mỗi đơn lịch sử nền có khách, địa chỉ và món phù hợp tiền thu hộ. Các mã FG8xxx trở lên là đơn nền, không phải ba đề nghị mới ở trên.
- Giao thử lưu snapshot riêng theo mã lượt chuyến. Mở lịch sử chuyến trước sau khi nhận chuyến mới vẫn giữ đúng khách/món/địa chỉ. Dữ liệu cũ chưa có snapshot vẫn báo thiếu rõ ràng.
- Thông báo hoàn thành mẫu liên kết tới một chuyến nền có thật trong lịch sử, thay thông báo FG1018 không có chi tiết.
- Hồ sơ, phương tiện, bản đồ vẫn là mẫu; Liên hệ quản trị chưa có số/email thật, Đổi mật khẩu chờ Auth chung. Không thêm kênh hỗ trợ giả.

## Cách kiểm tra

1. Run Specified Activity `com.ute.foodgo.driver.TrangChuActivity`, Launch Flags `--es kich_ban co_don --ez thong_bao_trong false`.
2. Mở Thu nhập/Lịch sử → chi tiết một chuyến đơn và một chuyến ghép: kiểm tra đủ khách, món, địa chỉ và tổng tiền đúng danh sách.
3. Mở chuông → thông báo hoàn thành mẫu → chi tiết đúng mã đơn và tiền, Back quay về Thông báo.
4. Nhận/giao FG1019, tổng kết thu hộ 100.000đ, thu nhập 15.000đ. Nếu còn hạn FG1020/1021, nhận chuyến ghép rồi kiểm tra lại lịch sử chuyến đơn; dữ liệu không đổi. Nếu đề nghị đã hết hạn, KHÔNG reset giữa phép thử lưu dữ liệu: đóng/mở app không truyền kịch bản để kiểm tra snapshot đã lưu.
5. Reset bằng `co_don` để thử riêng chuyến ghép: giao điểm 1 thu 88.000đ, thu nhập 6.000đ; giao điểm 2 không thu thêm, tổng thu nhập 12.000đ.
6. Không Stop/Run có `kich_ban` giữa luồng cần giữ dữ liệu: cờ debug reset kho mẫu. Không có cờ thì dùng tiếp trạng thái đã lưu.

Chưa có tự đồng bộ giữa các actor, backend, GPS hay thuật toán ghép. Nhóm có thể dùng bảng trên làm kịch bản đối chiếu trước khi thiết kế schema chung cho đợt dữ liệu thật.
