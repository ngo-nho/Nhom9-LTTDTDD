# Checklist test thủ công FoodGo – 3 actor

Ngày bàn giao: 14/12/2026. Đọc [kết quả kiểm tra đã chạy](KIEM_THU_2026_12_14.md) trước khi đánh dấu Pass. Tài liệu này mô tả **kết quả mong đợi**, không khẳng định cả 6 ca đã pass giao diện.

## Chuẩn bị

1. Sau khi PR được merge, mỗi người cập nhật `origin/dev` vào nhánh cá nhân rồi build/cài lại app. Trước khi cập nhật, lưu/commit riêng phần đang sửa trên máy mình. Không chép `local.properties` của máy khác.
2. Cấu hình SDK và Supabase theo [hướng dẫn nhóm](supabase/HUONG_DAN_SUPABASE_NHOM.md). Các máy phải cùng trỏ tới một project Supabase. Không chạy lại seed/reset database dùng chung chỉ để test.
3. Ưu tiên 3 điện thoại hoặc chia thiết bị cho 3 thành viên: Khách / Chủ quán / Tài xế. Máy 16 GB RAM đã gặp ANR khi chạy 3 AVD cùng lúc; lỗi System UI/Launcher không phải bằng chứng app đã pass/fail.
4. Đăng nhập tài khoản mẫu dưới đây. Chủ quán phải đổi qua lại được Quán Ăn Ngon và Pizza Fresh. Tài xế bật Online và hoàn tất chuyến cũ trước khi nhận chuyến mới.
5. Dùng địa chỉ giao `45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng`. Nếu dùng emulator, đặt GPS quanh `16.0609, 108.2188` (lệnh emulator: kinh độ trước, vĩ độ sau). Cho phép vị trí khi kiểm tra GPS.
6. Ghi số dư Eco của khách, thu nhập/số chuyến của tài xế **trước mỗi ca**. Ghi đúng mã nhóm/mã đơn mới tạo; không thao tác vào đơn cũ của người khác. Các mã bắt đầu `TEST` là dữ liệu kiểm thử tích hợp trước đó.

| Actor | Email mẫu | Mật khẩu mẫu |
|---|---|---|
| Khách | `khach1@foodgo.vn` | `123456` |
| Chủ quán (quản lý 2 quán) | `chuquan@foodgo.vn` | `123456` |
| Tài xế | `taixe@foodgo.vn` | `123456` |

Đây là tài khoản demo của nhóm. Nếu nhóm đã đổi mật khẩu, dùng thông tin nhóm cung cấp.

Trên Windows có thể build bằng `./build-local.ps1`. Script dùng thư mục tạm ngắn để tránh lỗi Java/Gradle loopback đã gặp. `./start-emulator-local.ps1 -Avd Pixel_6 -Port 5554` là helper khởi động 1 AVD, chờ boot và đặt GPS Đà Nẵng; helper này chưa được chạy xác nhận đầy đủ. Android Studio Device Manager vẫn là cách mở máy ảo thông thường.

## TC1 – Đơn ghép hai quán, tiền mặt (COD)

**Thao tác**

1. Khách: Quán Ăn Ngon → thêm 1 Cơm Tấm Sườn Nướng (45.000đ).
2. Bấm `FoodGoMore + / Ghép thêm quán` → Pizza Fresh → thêm 1 Pizza Hải Sản (80.000đ).
3. Mở Giỏ hàng tổng hợp → bật Không lấy dụng cụ nhựa → Tiếp tục → chọn giao ghép thường và Tiền mặt (COD) → Đặt hàng.
4. Chủ quán: ở Quán Ăn Ngon, nhận đúng đơn mới → Đang chuẩn bị → Báo sẵn sàng giao. **Chưa báo sẵn sàng Pizza Fresh:** tài xế chưa được thấy nhóm này thành chuyến khả dụng.
5. Đổi sang Pizza Fresh → nhận đơn → Báo sẵn sàng giao.
6. Tài xế: nhận cả chuyến → Đã đến quán → cuộn xuống checklist → tick lấy đủ Quán Ăn Ngon, rồi Pizza Fresh → Bắt đầu giao.
7. Tại bước giao, thử bấm giao khi chưa xác nhận thu tiền; sau đó tick đã thu đủ tiền và xác nhận giao thành công một lần.
8. Cả 3 actor mở lại lịch sử/thông báo; tài xế mở Thu nhập. Đóng/mở tổng kết để kiểm tra không cộng tiền lặp.

**Kết quả mong đợi**

- Giỏ có 2 món / 2 quán; tiền món 125.000đ, phí ghép 18.000đ, tiết kiệm 12.000đ, tổng COD **143.000đ**.
- Nhận cả chuyến, lấy lần lượt 2 quán và giao cùng một khách. Có checklist riêng từng quán; tick quán đầu thì nhãn tiến độ đổi `1/2` và quán cần lấy tiếp chuyển sang Pizza Fresh; tick đủ hiện `2/2`.
- Bản đồ có các điểm lấy và giao; tuyến đi qua 2 quán. Chỉ đường trỏ tới quán chưa lấy tiếp theo. Không gọi/nhắn tin thật tới số demo.
- Chưa lấy đủ hai quán thì chưa bắt đầu giao; chưa xác nhận COD thì chưa giao thành công.
- Chỉ 1 lần thu tổng **143.000đ**; cả 2 đơn `HOAN_THANH`, cùng 1 chuyến; thu nhập tài xế tăng **18.000đ**, số chuyến tăng 1.
- Theo code/schema hiện tại: +50 Eco **mỗi đơn xanh**, nhóm 2 đơn là +100; đối chiếu số dư trước/sau và kiểm tra không cộng lặp. Nếu nhóm muốn +50 cho cả nhóm, ghi lại yêu cầu này để thống nhất nghiệp vụ.

## TC2 – Đơn ghép hai quán, trả trước

**Thao tác:** lặp TC1 nhưng chọn `Ví / Chuyển khoản` tại Xác nhận. Chủ quán nhận/sẵn sàng cả 2 quán, tài xế lấy đủ rồi giao.

**Kết quả mong đợi**

- Tổng đơn vẫn 143.000đ với bộ món/phí TC1; app ghi nhận phương thức trả trước và `da_thanh_toan=true`.
- Tài xế thấy khách đã trả trước, **Cần thu 0đ**, không có checkbox bắt thu COD; lấy đủ hàng rồi giao được ngay.
- Hai đơn cùng hoàn thành; thu nhập tăng 18.000đ, tiền mặt thu hộ tăng **0đ**. Thông báo/lịch sử đúng phương thức thanh toán.
- Ca này xác nhận cách app xử lý cờ thanh toán; chưa chứng minh đã thu tiền qua cổng thanh toán/ngân hàng thật.

## TC3 – Đơn lẻ không chờ ghép

**Thao tác**

1. Tạo giỏ mới chỉ 1 Cơm Tấm ở Quán Ăn Ngon. Không bấm ghép thêm quán.
2. Chọn giao tiêu chuẩn, COD; đặt đơn. Chủ quán nhận và báo sẵn sàng.
3. Tài xế đang Online: giữ màn Trang chủ mở, ghi thời gian từ lúc quán sẵn sàng đến lúc thấy thẻ đơn; nhận/lấy/giao hết chuyến.
4. Có thể lặp bằng một đơn mới với lựa chọn hỏa tốc để kiểm tra giá 20.000đ.

**Kết quả mong đợi**

- Tiêu chuẩn: 45.000 + 15.000 = **60.000đ** COD; hỏa tốc: 45.000 + 20.000 = **65.000đ**.
- Chỉ một đơn, một quán, một điểm giao. Không bắt chờ một khách/quán khác để ghép. Mục tiêu thẻ mới xuất hiện trong **≤7 giây** khi mạng ổn định.
- Tiền thu hộ đúng tổng đơn. Đối chiếu thu nhập hiển thị lúc nhận với tổng kết và Thu nhập sau giao; không cộng tiền thu hộ vào thu nhập.

## TC4 – Một quán từ chối trong nhóm hai quán

**Thao tác**

1. Khách tạo nhóm hai quán như TC1, COD. Ghi 2 mã đơn.
2. Quán Ăn Ngon từ chối đúng đơn, nhập lý do `Món tạm hết`.
3. Pizza Fresh nhận đơn còn lại → Báo sẵn sàng.
4. Khách xem trạng thái từng quán/thông báo. Tài xế nhận đơn Pizza Fresh, lấy và giao xong.

**Kết quả mong đợi**

- Đơn Quán Ăn Ngon bị hủy/từ chối và khách nhận đúng lý do; Pizza Fresh tiếp tục giao được, không bị kẹt chờ quán đã hủy.
- Tài xế thấy **đơn lẻ** của Pizza Fresh, chỉ lấy 1 quán. Không tạo chuyến chứa đơn đã hủy.
- Theo cách chia phí hiện tại: Pizza 80.000đ + phần phí ghép đã chốt 9.000đ = **89.000đ** COD; không thu tiền của quán từ chối và không tự tăng phí khách lên 15.000đ.
- Bản sửa chuẩn hóa **thu nhập tài xế của chuyến đơn còn lại về 15.000đ**, khớp RPC live. Đối chiếu cả thẻ nhận chuyến, tổng kết và Thu nhập. Đây là phần sửa cần nhóm xác nhận lại sau cập nhật.
- Đơn bị hủy không cộng thu nhập/Eco giao thành công. Ca trả trước bị từ chối chưa kiểm chứng luồng hoàn tiền thực tế.

## TC5 – Khách hủy khi quán chưa nhận; chặn hủy sau nhận

**Thao tác**

1. Tạo **một nhóm mới**, cả 2 quán còn Chờ xác nhận → Khách vào Theo dõi → Hủy đơn → chọn lý do → xác nhận.
2. Kiểm tra lịch sử khách, thông báo và danh sách đơn từng quán; tài xế không được nhận nhóm đã hủy.
3. Tạo **một đơn lẻ mới** để thử chặn hủy: quán bấm Nhận đơn, khách giữ/mở lại màn Theo dõi và thử hủy.
4. Tạo một nhóm mới khác nếu cần thử nhóm: nhận cả hai quán rồi kiểm tra nút Hủy. Trường hợp mới một quán nhận phải đối chiếu trạng thái riêng từng đơn; ghi rõ nếu nhóm muốn chặn hủy toàn nhóm ngay khi bất kỳ quán nào nhận.

**Kết quả mong đợi**

- Khi cả nhóm chưa nhận: cả 2 đơn thành `DA_HUY`, có lý do/người hủy; chủ quán nhận thông báo khách hủy. Không tự tạo chuyến, cộng thu nhập hay Eco giao thành công.
- Đơn đã nhận không bị khách chuyển sang hủy. Nút ẩn khi không còn đơn chờ; yêu cầu cũ/stale tới repository cũng bị từ chối, dữ liệu đã nhận được giữ nguyên.
- Lỗi mạng phải báo thất bại, không hiển thị đã hủy thành công nếu server chưa cập nhật.

## TC6 – Đồng bộ trạng thái và thông báo, 3 actor cùng mở app

**Thao tác**

1. Mở đồng thời: khách ở Theo dõi/Trang chủ; chủ quán ở Trang chủ/Đơn hàng; tài xế Online ở Trang chủ. Dùng nhóm mới như TC1.
2. Một người ghi thời điểm bấm, người còn lại ghi lúc màn tự đổi. Không bấm Làm mới, chuyển tab hay khởi động lại app giữa phép đo.
3. Ghi lần lượt: đặt đơn → từng quán nhận → từng quán sẵn sàng → tài xế nhận → tick lấy từng quán → bắt đầu giao → hoàn thành.
4. Mở tab Thông báo và đọc một mục; kiểm tra badge chưa đọc giảm. Đối chiếu mã đơn để loại thông báo từ ca cũ.

**Kết quả mong đợi / mốc cần đo**

| Sự kiện | Màn nhận cập nhật | Mục tiêu theo checklist nhóm |
|---|---|---|
| Khách đặt đơn | Đơn mới + chuông chủ quán | ≤5 giây |
| Quán nhận / báo sẵn sàng | Theo dõi từng quán + thông báo khách | ≤4 giây |
| Quán cuối cùng sẵn sàng | 1 thẻ chuyến ghép + thông báo tài xế | ≤7 giây |
| Tài xế nhận/lấy từng quán/bắt đầu giao/hoàn tất | Theo dõi và thông báo tương ứng của khách/chủ quán | Tự cập nhật, đúng thứ tự và mã đơn; ghi số giây thực tế |

Đây là **mục tiêu kiểm thử**, chưa được xác nhận đạt. App hiện dùng polling; thời gian mạng cộng với chu kỳ polling có thể vượt mốc. Ghi Fail + số đo nếu vượt, không đánh dấu Pass chỉ vì cuối cùng dữ liệu xuất hiện.

## Phiếu ghi kết quả của nhóm

| Ca | Người test / thiết bị / commit | Mã nhóm / mã đơn | Thực tế (tiền, trạng thái, số giây) | Pass/Fail | Ảnh/log/lỗi |
|---|---|---|---|---|---|
| TC1 | | | | Chưa test bản mới | |
| TC2 | | | | Chưa test bản mới | |
| TC3 | | | | Chưa test bản mới | |
| TC4 | | | | Chưa test bản mới | |
| TC5 | | | | Chưa test bản mới | |
| TC6 | | | | Chưa test bản mới | |

Khi báo lỗi: ghi actor, commit, mã đơn, bước vừa bấm, kết quả thực tế và mong đợi. Lỗi ADB offline/Android System UI ANR ghi riêng với lỗi app/Supabase timeout. Không gửi key/token hoặc toàn bộ `local.properties` vào issue/chat.
