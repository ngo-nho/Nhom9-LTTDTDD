# Bàn giao module Driver FoodGo

Module Driver trong package `com.ute.foodgo.driver` đã có giao diện và luồng demo local bằng Kotlin, XML và ViewBinding. Branch làm việc là `android_app_duyen`. Dữ liệu hiện lưu trên thiết bị, chưa nối nghiệp vụ Supabase, Maps hoặc các actor khác.

Tài liệu dành cho thành viên clone code và lead ghép ứng dụng. Không thay launcher chung để chạy demo Driver; dùng cấu hình chạy riêng trong Android Studio.

## Các phần đã thực hiện

Đã review 18 ảnh giao diện Driver, đối chiếu project và thống nhất luồng đơn lẻ, chuyến ghép, nhãn không lấy nhựa, tiền thu hộ và thu nhập trước khi triển khai. Các màn chính trong ZIP cùng các màn bổ sung đã duyệt được liệt kê dưới đây.

| Màn hình | Thành phần và hành vi hiện có |
| --- | --- |
| Trang chủ | Nghỉ/trực tuyến, có đề nghị/rỗng/tải/lỗi, card đơn lẻ và ghép, thống kê, đồng hồ 25/45 giây, khối tiếp tục chuyến |
| Nhận chuyến | Popup thông tin quán, từng đơn, tiền thu, thu nhập; nhận/từ chối cả chuyến, Back chỉ đóng, xử lý hết hạn |
| Đơn giao | Bản đồ mô phỏng; đến quán, xác nhận lấy đủ từng đơn, giao từng điểm; trạng thái rỗng; gọi/nhắn tin qua ứng dụng ngoài |
| Báo sự cố | Bottom sheet chọn đơn/cả chuyến, lý do theo bước, mô tả khác; lưu báo cáo chờ xử lý, chặn trùng và chặn chọn đơn đã giao |
| Tổng kết | Tự mở sau đơn cuối, kết quả từng đơn, tổng tiền mặt đã thu và thu nhập; mở lại không ghi nhận thêm tiền |
| Thu nhập | Lọc ngày/tuần/tháng, biểu đồ 7 ngày gần nhất, số chuyến/số đơn, tối đa 10 chuyến gần đây; mở chi tiết |
| Tài khoản | Hồ sơ mẫu, số chuyến, phương tiện, liên kết lịch sử/liên hệ; popup đăng xuất mô phỏng, chặn khi có chuyến |
| Thông báo | Đề nghị, chuyến đang chạy, hoàn thành và thông báo hủy mẫu; đọc từng mục/đọc tất cả, lưu trạng thái đọc, rỗng |
| Lịch sử | Tất cả/Hoàn thành/Đang giao, gom theo lượt chuyến, phân biệt đơn lẻ/ghép, tải thêm từng 20 chuyến, giữ bộ lọc/vị trí cuộn |
| Chi tiết lịch sử | Đủ khách/món/địa chỉ cho nền mẫu; lưu snapshot chuyến giao mới; xem tiến độ, thời gian và tiền; chỉ chuyến hiện tại có nút tiếp tục |
| Phương tiện | Chỉ xem xe máy Honda Wave Alpha, biển số mẫu 43A-123.45; Back/navbar và mở liên hệ quản trị |
| Liên hệ quản trị | Sheet số điện thoại/email; khóa kênh chưa cấu hình hoặc sai định dạng; mở trình gọi/soạn email khi có thông tin hợp lệ |

Các popup, bottom sheet và trạng thái thuộc màn cha, không phải Activity riêng. Có 8 Activity Driver: Trang chủ, Đơn giao, Thu nhập, Tài khoản, Thông báo, Lịch sử, Chi tiết lịch sử và Phương tiện.

## Nghiệp vụ demo đã chốt

- Mỗi tài xế thực hiện một chuyến tại một thời điểm. Chuyến có một hoặc hai đơn; hai đơn ghép cùng quán.
- Nhận/từ chối áp dụng cho cả chuyến. Thứ tự giao điểm 1 rồi điểm 2 do dữ liệu mẫu cung cấp.
- Lấy đủ hàng của từng đơn trước khi bắt đầu giao. Nhãn không lấy dụng cụ nhựa gắn riêng từng đơn ở bước lấy hàng.
- Trạng thái, xác nhận tiền và kết quả từng đơn độc lập. Giao xong điểm 1 không đóng chuyến có điểm 2 chưa xong.
- Đơn tiền mặt yêu cầu xác nhận đã thu trước khi xác nhận giao. Đơn trả trước không yêu cầu thu tiền.
- Thu nhập demo là 15.000đ/đơn lẻ hỏa tốc và 6.000đ/đơn ghép giao thành công; đây chưa phải chính sách thật.
- Phí khách trả trong mẫu là 20.000đ hỏa tốc và 8.000đ/đơn tiết kiệm. Khoản này khác thu nhập tài xế.
- Gửi báo cáo không tự hủy đơn, đóng chuyến, hoàn tiền hoặc thay đổi thu nhập. Báo cáo chỉ lưu local và chờ xử lý.
- Đăng xuất mẫu chỉ tắt nhận đề nghị và về Trang chủ. Không gọi Supabase sign-out, không xóa lịch sử hay mở MainActivity.
- Driver không quản lý Eco Points/voucher. Quy tắc +50 điểm Eco và đổi voucher thuộc phần Customer/hệ thống.

## Chạy sau khi clone

1. Clone branch `android_app_duyen` của repo FoodGo, mở project bằng Android Studio. Không cần đổi sang branch của actor khác để chạy UI Driver.
2. Cài SDK tương ứng project: compile/target 37, min SDK 24. Chọn Gradle JDK phù hợp với wrapper 9.6.0; môi trường bàn giao dùng JBR đi kèm Android Studio. Không tự hạ phiên bản Gradle/dependency để né lỗi máy.
3. Để Android Studio tạo `local.properties` cho SDK của máy mình. Không copy đường dẫn SDK của người khác. File này không nằm trong Git.
4. Chọn build variant debug. Driver demo không truy cập Supabase nên không cần điền key thật để chạy UI.
5. Vào Run → Edit Configurations → Android App → app. Đặt Launch thành **Specified Activity**, chọn `com.ute.foodgo.driver.TrangChuActivity`.
6. Launch Flags ban đầu: `--es kich_ban co_don --ez thong_bao_trong false`.
7. Chọn emulator, ví dụ Pixel 6 API 35, Stop rồi Run. Bấm xem/nhận chuyến trước khi đề nghị hết hạn.

Nếu vẫn hiện Hello World, cấu hình đang mở Default Activity (`MainActivity`). Chuyển sang Specified Activity như trên, không sửa MainActivity hoặc đổi launcher trong Manifest chỉ để test Driver.

Chỉ bản debug cho phép mở trực tiếp TrangChuActivity từ bên ngoài qua `app/src/debug/AndroidManifest.xml`. Bản chính khai báo các Activity Driver là internal; chưa thay luồng đăng nhập chung.

### Kịch bản Launch Flags

| Giá trị `kich_ban` | Kết quả |
| --- | --- |
| `dang_nghi` | Tắt nhận đề nghị |
| `co_don` | Trực tuyến, đề nghị đơn lẻ và chuyến ghép |
| `trong` | Trực tuyến, không có đề nghị |
| `loi` | Hiện lỗi tải mẫu; Thử lại để tải lại |
| `dang_tai` | Giữ trạng thái tải mẫu; đổi toggle để thoát kịch bản |
| `dang_giao` | Chuyến ghép đang giao điểm 2, điểm 1 đã giao |

Ví dụ: `--es kich_ban dang_giao`.

Các kịch bản chỉ dành cho debug. Mỗi lần tạo Activity mới với kịch bản này có thể xóa và tạo lại dữ liệu chuyến/thu nhập mẫu. Khi kiểm tra luồng liên tục hoặc kiểm tra tiền không tăng lặp, chuyển màn trong ứng dụng, không Stop/Run lại giữa luồng.

Không truyền `kich_ban` nếu muốn dùng tiếp dữ liệu local đã lưu. Xoay màn hình không tạo lại kịch bản. Đề nghị hết hạn không được gia hạn bằng cách đóng/mở popup hoặc tắt/bật toggle.

Để kiểm tra thông báo rỗng, thêm `--ez thong_bao_trong true`, Stop/Run rồi mở chuông. Đổi thành `false` và Stop/Run để trở lại. Cờ này lưu riêng trên máy, không tự tắt khi đổi kịch bản chuyến.

## Checklist kiểm tra giao diện và tương tác

### Luồng đơn lẻ

1. Run `co_don`, mở card đơn lẻ, thử Quay lại: không nhận/từ chối chuyến.
2. Mở lại và nhận khi còn hạn; Trang chủ hiện khối tiếp tục, không cho nhận thêm chuyến.
3. Đơn giao → Đã đến quán → đánh dấu nhận đủ hàng → Đã lấy hàng.
4. Kiểm tra nhãn không lấy nhựa tại bước lấy hàng. Ở bước giao, xác nhận đã thu 100.000đ rồi giao thành công.
5. Popup tổng kết hiện tiền mặt 100.000đ và thu nhập 15.000đ. Đóng/mở lại không tăng tiền hoặc số chuyến.
6. Từ lịch sử, thu nhập hoặc thông báo hoàn thành vừa tạo, mở đúng chi tiết cùng lượt chuyến.

### Luồng ghép hai đơn

1. Run `co_don`, chọn chuyến ghép, nhận cả hai đơn. Xác nhận nhận đủ hàng từng đơn rồi bắt đầu giao.
2. Điểm 1 là đơn tiền mặt: xác nhận thu 88.000đ, giao điểm 1. Chuyến vẫn hoạt động, tiến độ 1/2, thu nhập ghi nhận 6.000đ.
3. Điểm 2 đã trả trước: không yêu cầu thu tiền; xác nhận giao điểm 2. Chuyến hoàn thành 2/2, tiền mặt cả chuyến 88.000đ, thu nhập 12.000đ.
4. Trước khi giao điểm 2 không hiện tổng kết hoàn tất. Sau khi xong, lịch sử chỉ có một hàng cho lượt chuyến ghép.

Nền mẫu mới ở Hôm nay là 111.000đ, 8 chuyến, 11 đơn, thay số 320k hardcode trước đây để khớp mức thu nhập demo. Nếu chạy sạch bằng `co_don`: đơn lẻ hoàn tất cho 126.000đ/9 chuyến/12 đơn; chuyến ghép sau điểm 1 cho 117.000đ/8 chuyến/12 đơn và sau điểm 2 cho 123.000đ/9 chuyến/13 đơn. Chọn Hôm nay trước khi đối chiếu vì bộ lọc được lưu qua chuyển tab.

Biểu đồ luôn là 7 ngày gần nhất; bộ lọc ngày/tuần/tháng áp dụng cho tổng và danh sách trong kỳ. Lịch sử nền là dữ liệu minh họa được dựng theo ngày hiện tại, không phải lịch sử thật từ server. Số 126 chuyến ở hồ sơ là nền mẫu tích lũy, khác thống kê Hôm nay và danh sách nền 31 ngày.

### Sự cố và trạng thái ngoại lệ

- Hết thời hạn rồi nhận: báo không còn khả dụng, không tạo chuyến. Thông báo đề nghị cũ cũng phải kiểm tra lại thời hạn.
- Tắt nhận đề nghị khi đang giao: giữ chuyến và đúng tiến độ; chỉ ngừng nhận đề nghị mới.
- Báo sự cố: thử từng đơn/cả chuyến, lý do khác để trống, nội dung hợp lệ, gửi trùng, Quay lại/Back, xoay màn hình.
- Đơn đã giao không chọn được trong báo cáo. Gửi thành công hiện chờ xử lý, không làm mất hàng/tiền/đơn còn lại.
- Chưa có chuyến → Đơn giao hiện rỗng. Lịch sử lọc Đang giao cũng hiện rỗng khi không có chuyến hoạt động.
- Chi tiết cũ thiếu khách/địa chỉ/món ghi Chưa có thông tin; không lấy dữ liệu của chuyến khác để điền.
- Chạm thông báo hủy mẫu chỉ giải thích thiếu lịch sử; không hủy chuyến hiện tại.
- Mở thông báo hoàn thành vừa tạo → Chi tiết → Back về Thông báo → Back về màn nguồn. Chuông từ chi tiết mở qua thông báo quay lại danh sách cũ.
- Chọn bộ lọc Thu nhập/Lịch sử, chuyển màn hoặc xoay; kiểm tra lựa chọn và dữ liệu vẫn đúng, không cộng thu nhập lặp.

### Phương tiện và liên hệ quản trị

- Tài khoản → Phương tiện: đúng xe/biển số mẫu, không có nút sửa. Back về Tài khoản; navbar đi đúng màn.
- Mở Liên hệ từ cả Tài khoản và Phương tiện: cùng sheet, Back/vuốt/Đóng không đổi chuyến hoặc thu nhập.
- Hiện chưa có số/email quản trị được nhóm cung cấp: ghi Chưa cập nhật, khóa hai nút. Không dùng số giả để gọi thử.
- Khi nhóm duyệt thông tin thật, điền `SO_DIEN_THOAI` và `EMAIL` trong `CauHinhLienHeQuanTri.kt`. Giá trị rỗng hoặc sai định dạng giữ kênh bị khóa.
- Với thông tin hợp lệ, nút chỉ mở trình gọi điện hoặc soạn email; người dùng tự xác nhận gọi/gửi. Thiết bị thiếu ứng dụng tương ứng phải có thông báo, không crash.
- Đổi mật khẩu vẫn chờ chức năng đăng nhập chung của lead. Đăng xuất mẫu khi không có chuyến đưa về Trang chủ đang nghỉ; đang có chuyến phải bị chặn.

## Cấu trúc để nhóm ghép code

| Vị trí | Vai trò |
| --- | --- |
| `app/src/main/java/com/ute/foodgo/driver` | Toàn bộ Activity, dialog, model và kho mẫu Driver |
| `KhoDuLieuTrangChuMau.kt` | Trạng thái nhận đề nghị, nhận chuyến, từng bước giao, báo cáo, truy vấn lịch sử |
| `KhoLichSuThuNhapMau.kt` | Dòng thu nhập theo đơn, gom theo mã lượt chuyến; nền mẫu và bản ghi giao local |
| `KhoThongBaoMau.kt` | Cache đề nghị, thông báo mẫu và trạng thái đọc local |
| `CauHinhLienHeQuanTri.kt` | Kênh hỗ trợ do nhóm cung cấp, mặc định để trống |
| `app/src/main/res/layout/*tai_xe*` | Layout màn và component dùng lại |
| `app/src/main/res/values/chuoi_*.xml` | Chuỗi giao diện Driver |
| `app/src/main/res/drawable/tai_xe_*` | Icon và nền Driver |
| `Theme.FoodGo.TaiXe` | Theme riêng, dùng chung màu/nút/typography Driver |
| `docs/SUPABASE.md` | Cấu hình SDK Supabase đã có từ trước, không thay thế hướng dẫn demo này |

Giữ package `com.ute.foodgo` và `com.ute.foodgo.driver`, các Activity đã khai báo, resource tiền tố `tai_xe_` và theme Driver khi xử lý xung đột. Kiểm tra trùng tên Activity/resource giữa các branch trước khi ghép; không ghi đè toàn bộ Manifest hoặc thư mục `res` của nhau.

Lead chịu trách nhiệm đăng nhập/đăng ký chung. Sau đăng nhập Driver, điểm vào là `com.ute.foodgo.driver.TrangChuActivity`; luồng Admin/Owner/Customer do người phụ trách tương ứng nối. Hiện MainActivity vẫn là launcher mẫu, không đại diện giao diện Driver bị thiếu.

Ba kho local dùng SharedPreferences trên thiết bị, không nằm trong Git. Reset debug, xóa dữ liệu app hoặc gỡ app có thể làm mất kết quả demo. Mã đơn và mã lượt chuyến khác nhau; dùng `ma_luot_chuyen` để mở đúng lịch sử, không dùng mã đơn để suy đoán chuyến.

## Những phần chưa làm

- Đăng nhập/đăng ký/đổi mật khẩu thật, vai trò tài khoản và đăng xuất Auth: chờ lead tích hợp. Không có bảng tài khoản mới do Driver tự tạo.
- Database, RLS, RPC, lưu dữ liệu Supabase thật, đồng bộ các actor, Realtime và push notification.
- Maps API, GPS, dẫn đường và thuật toán tự ghép/tối ưu tuyến. Bản đồ hiện là Canvas minh họa, khoảng cách/thời gian không phải vị trí thực tế.
- Quy trình duyệt hủy, bàn giao/hoàn hàng, hoàn tiền, hỗ trợ khi giao thất bại và kết thúc chuyến ghép một phần. Hiện chỉ có báo cáo chờ xử lý và tiến độ đang giao 1/2.
- Eco Points/voucher và cộng +50 điểm: thuộc Customer/hệ thống, Driver chỉ hiển thị yêu cầu không lấy nhựa.
- Cập nhật/xác minh phương tiện thật, chỉnh sửa hồ sơ, đánh giá thật; thông tin hỗ trợ chưa được cung cấp.
- Bản ghi local từ phiên bản cũ chưa lưu snapshot có thể thiếu món/khách/địa chỉ; không tự suy đoán thông tin thật cho các bản ghi này. Lịch sử nền mẫu đã có chi tiết, chuyến mới lưu snapshot khi giao.
- Kịch bản đơn lẻ thanh toán trước riêng. Mẫu trả trước hiện nằm ở đơn thứ hai của chuyến ghép.
- Bảo đảm cạnh tranh nhiều tài xế nhận đơn và giao dịch tài chính trên server. Chống lặp local không thay thế giao dịch database khi tích hợp.

## Kết quả kiểm tra bàn giao

Lượt cuối dùng một lệnh Gradle gồm `:app:assembleDebug`, `:app:compileDebugAndroidTestKotlin` và `:app:lintDebug`. Cả ba tác vụ thành công. Lint có 0 lỗi và 52 cảnh báo; các nhóm gồm gợi ý phiên bản thư viện, KTX, chuỗi/plural, accessibility và cấp phát khi vẽ. Không tự nâng dependency hoặc thay Gradle để xử lý các cảnh báo này.

Đã kiểm tra XML, tham chiếu chuỗi, khai báo Activity, diff whitespace và file không được đưa vào Git. Không có thay đổi MainActivity, cấu hình Gradle, client Supabase hoặc module actor khác trong lượt bổ sung Phương tiện/liên hệ.

Các màn trước đã được người phụ trách xác nhận UI trong quá trình làm. Phương tiện và Liên hệ vừa bổ sung cần người phụ trách chạy checklist phía trên trước khi push. Lượt bàn giao này không chạy emulator/ADB, instrumentation runtime hay kiểm tra Supabase thật; biên dịch test không có nghĩa test runtime đã chạy. Bộ test Trang chủ có từ giai đoạn trước, cần chạy lại khi nhóm kiểm thử toàn ứng dụng sau ghép navigation; chưa xác nhận runtime API 24.

Log/report được tạo tại `app/build/reports/lint-results-debug.html`, APK debug tại `app/build/outputs/apk/debug/app-debug.apk`. Đây là output build local, không commit. Clone sang máy khác cần build để tạo lại.

## Checklist trước khi push và ghép branch

1. Xác nhận branch bằng `git branch --show-current`: `android_app_duyen`. Không push nhầm branch của thành viên khác.
2. Xem `git status --short`, `git diff --check` và `git diff --cached --name-only`; chỉ stage file đã được duyệt. Những file `.idea/` untracked từ trước không thuộc thay đổi Driver. Giữ file `.idea/.gitignore` vốn đã có trong repo.
3. Không commit `local.properties`, secret/service-role key, file keystore, APK, thư mục build, Gradle cache hoặc dữ liệu app trên emulator. `local.properties` và APK build đang được ignore.
4. Mỗi màn độc lập theo cặp Start trước code và Finish sau hoàn tất. Riêng Đơn giao đã được người phụ trách cho phép ngoại lệ một commit Finish; popup/sheet không có cặp commit riêng.
5. Chạy kiểm tra build của máy nhóm bằng lệnh dưới đây nếu cần tái xác nhận. Nếu lỗi môi trường, ghi rõ JDK/SDK/mạng; không tự đổi Gradle hoặc Supabase để né lỗi.

```powershell
.\gradlew.bat :app:assembleDebug :app:compileDebugAndroidTestKotlin :app:lintDebug
```

6. Người phụ trách chạy các luồng đơn lẻ/ghép, báo cáo, lịch sử, đăng xuất và hai mục mới trong Android Studio. Kiểm tra Back/navbar, chữ lớn và màn nhỏ; phân biệt lỗi app với kịch bản debug cố tình reset mẫu.
7. Trước khi push, cập nhật thông tin remote bằng `git fetch origin`, kiểm tra commit local/remote và phối hợp với lead nếu remote đã thay đổi. Không force-push hoặc tự merge xung đột chưa xem xét.
8. Khi người phụ trách cho phép push, dùng `git push origin android_app_duyen`. Không cần tạo lại các commit đã có; nhóm ghép code qua quy trình review của mình.

Các commit chức năng trước phần Phương tiện:

| Phần | Start | Finish |
| --- | --- | --- |
| Trang chủ | `b94cc81` | `f1fbdf1` |
| Đơn giao và popup | Ngoại lệ đã duyệt | `cecb13c` |
| Thu nhập | `9c2482a` | `7ff5266` |
| Tài khoản | `6587724` | `a0d73e7` |
| Thông báo | `a20468e` | `b16f934` |
| Lịch sử | `91ef082` | `6409b23` |
| Chi tiết lịch sử | `74218ff` | `288940e` |

Commit `1ac0a67` rà soát navigation demo. Phương tiện có Start `cd4e498`; xem commit `Finish: Phuong Tien Tai Xe` trong `git log` để lấy bản hoàn tất kèm sheet liên hệ và tài liệu này.

## Bổ sung dữ liệu mock

Xem `docs/DU_LIEU_MAU_DRIVER.md` cho ba đơn chuẩn, lịch sử nền đầy đủ, lưu snapshot từng chuyến và cách test. Dữ liệu mẫu này chỉ áp dụng Driver; Mến nối đăng nhập riêng, chưa đồng bộ các actor.
