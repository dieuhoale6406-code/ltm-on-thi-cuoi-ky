# Nguồn tài liệu và phần tôi tự bổ sung

**Mọi source Java trong repo là bản tôi biên soạn/viết lại để ôn, không phải code nguyên văn của thầy và không phải đáp án chính thức.** Có chủ đề bám tài liệu lớp/đề cũ; cách tổ chức lớp, thư viện, giao thức bổ sung và giá trị cấu hình có thể do tôi chọn. Nhãn “học chính/bổ trợ” là đề xuất ôn tập của tôi, không phải cam kết đề thi.

## Nguồn được cung cấp và giới hạn đối chiếu

- Lời dặn bạn chép trong chat: TCP/UDP cơ bản; request qua Controller/Model có xử lý lâu; thiết kế ↔ code module. Lời dặn bổ sung: BO mở Thread, TCP Client chuyển việc tới Worker, vẽ luồng và deployment.
- Các file buổi 3–11 trong workspace: DateTime, truyền file, Caro/phòng, màn hình TCP, gửi/nhận UDP và chia ảnh. Dùng để đối chiếu chủ đề; không suy ra mọi dòng trong file đều là nguyên văn thầy.
- Thư mục đề 2021–2025: lời giải trong repo do tôi viết theo yêu cầu đề, không chép lời giải của sinh viên thành đáp án thầy.
- Bộ “5 đề luyện cuối kỳ LTM điền code Java”: tự ghi đề thi thử viết tay. Phần đánh giá và đối chiếu trong repo là của tôi; không xác nhận đây là đề thi thật.
- Google Sheet là tài liệu tham khảo đã được cung cấp trước đó; không dựa vào tên một buổi để gán toàn bộ protocol/code biên soạn là code thầy.

Các trang `on-luyen.html`, `duc-lo.html`, script trong `tools/`, lịch học và bảng tra cứu đều do tôi tạo để hỗ trợ ôn. Chúng không phải công cụ hay đề do thầy cung cấp.

## Những gì cần thuộc trước

TCP02 → TCP04 → UDP01–02 → MVC08/CODE_GIAY → luồng và deployment. Sau đó học module file/Caro/màn hình theo yêu cầu đề. Không cần thuộc HTML, parser HTTP, Maven, Tomcat, UUID, pool hoặc thuật toán toán học P3 để hiểu luồng cốt lõi.

## Bảng nguồn theo phần

| Phần | Cơ sở / nội dung do tôi chọn | Cách ưu tiên |
|---|---|---|
| [00_nen_tang](00_nen_tang/TCP_UDP_va_client_server.md) | Tổng hợp kiến thức để đọc code TCP/UDP/MVC; ví dụ HTTP thô do tôi thêm. | Đọc khi chưa hiểu thuật ngữ; HttpRaw không phải bài bắt buộc. |
| [01_tcp/01_datetime](01_tcp/01_datetime/README.md) | Bản viết lại theo ý tưởng DateTime trong code buổi 3 được cung cấp. | Khung TCP cơ bản; cách đóng socket/cổng demo là lựa chọn biên soạn. |
| [01_tcp/02_gui_chuoi_nhan_ket_qua](01_tcp/02_gui_chuoi_nhan_ket_qua/README.md) | Ví dụ in hoa tôi biên soạn từ khung TCP gửi/nhận. | Học chính: readUTF → xử lý → writeUTF. |
| [01_tcp/03_trao_doi_nhieu_luot](01_tcp/03_trao_doi_nhieu_luot/README.md) | Ví dụ nhiều lượt/QUIT tôi biên soạn; không khẳng định nguyên văn code thầy. | Học vòng lặp; QUIT và timeout minh họa không tự có trong TCP. |
| [01_tcp/04_nhieu_client](01_tcp/04_nhieu_client/README.md) | Ví dụ Thread cho nhiều Client tôi biên soạn theo dạng bài nhiều Client. | Học main accept và Handler.run; các log theo dõi là minh họa. |
| [01_tcp/05_truyen_file/ban_do_dai](01_tcp/05_truyen_file/ban_do_dai/README.md) | Bản mở rộng tôi thêm: gửi long độ dài rồi nhận đủ N byte. | Bổ trợ cho file lớn; long8byte, không trộn với bản int/readFully ở thư mục cha. |
| [01_tcp/05_truyen_file](01_tcp/05_truyen_file/README.md) | Chủ đề từ buổi4, source đổi theo yêu cầu write/readFully của bạn. | Bản chính int độ dài + byte[]; file nhỏ/RAM, framing/args/try do tôi chọn. Không gửi byte -1. |
| [01_tcp/06_timeout_ngat_ket_noi](01_tcp/06_timeout_ngat_ket_noi/README.md) | Ví dụ tôi thêm để minh họa timeout và phản hồi chậm; đề livestream có yêu cầu timeout. | HELLO/OK/DENY, sleep và mốc 1s/3s/10s là cấu hình của ví dụ, không phải protocol TCP mặc định. |
| [01_tcp/07_chat_hai_chieu](01_tcp/07_chat_hai_chieu/README.md) | Ví dụ tôi thêm theo yêu cầu chat hai chiều của bạn. | Hai luồng gửi/nhận độc lập; System.exit chỉ dùng để kết thúc demo console một kết nối. |
| [01_tcp](01_tcp/README.md) | Các khung ôn TCP do tôi biên soạn; DateTime/file có cơ sở từ buổi 3/4, các biến thể ghi riêng bên dưới. | Không coi toàn bộ ví dụ là bài thầy giao. |
| [02_udp/01_gui_nhan_co_ban](02_udp/01_gui_nhan_co_ban/README.md) | Bản viết lại theo khung gửi/nhận ở file buổi 9 được cung cấp. | Học chính. |
| [02_udp/02_request_response](02_udp/02_request_response/README.md) | Bản viết lại nhánh in hoa/phản hồi trong file buổi 9 được cung cấp. | Học chính; UTF-8 và timeout 2s là lựa chọn của ví dụ. |
| [02_udp/03_nhieu_client_va_trang_thai](02_udp/03_nhieu_client_va_trang_thai/README.md) | Ví dụ nhiều Client do tôi thêm; có bản một Thread và bản mỗi gói một Thread theo yêu cầu của bạn. | Chung Client/giao thức; sleep1s chỉ giả lập việc lâu. Không nhầm mỗi gói một Thread với một Thread cố định cho mỗi Client. |
| [02_udp/04_timeout_gui_lai](02_udp/04_timeout_gui_lai/README.md) | Ví dụ thử gửi lại do tôi thêm, không phải yêu cầu chung của thầy. | Bổ trợ: tối đa 3 lần gửi; không dùng UUID/cache. |
| [02_udp/05_danh_so_chia_ghep_goi](02_udp/05_danh_so_chia_ghep_goi/README.md) | Ý tưởng chia ảnh có trong buổi 11; demo một frame và header 20 byte do tôi chọn. | Khi ôn ảnh UDP; khác header 16 byte trong đề luyện 02. |
| [02_udp/06_chuyen_TCP_sang_UDP_va_nguoc_lai](02_udp/06_chuyen_TCP_sang_UDP_va_nguoc_lai/README.md) | Bảng so sánh do tôi tổng hợp. | Không có bộ code mới phải thuộc. |
| [02_udp](02_udp/README.md) | Bản ôn do tôi biên soạn, đối chiếu khung buổi 9 và chia ảnh buổi 11. | Ưu tiên 01–02; các biến thể không mặc định là phạm vi thi. |
| [04_ung_dung_trong_buoi_hoc/01_caro_hai_nguoi_va_nguoi_xem](04_ung_dung_trong_buoi_hoc/01_caro_hai_nguoi_va_nguoi_xem/README.md) | Chủ đề Caro/người xem có trong buổi 5–6; source console/GUI, lệnh UTF ROLE/BOARD/MOVE và luật 5 quân ở đây do tôi viết lại. | Học module kiểm tra nước đi và broadcast; không học thuộc toàn GUI. Protocol khác bộ 5 đề dùng hai int tọa độ. |
| [04_ung_dung_trong_buoi_hoc/02_tao_tham_gia_phong](04_ung_dung_trong_buoi_hoc/02_tao_tham_gia_phong/README.md) | Chủ đề phòng có trong buổi 6; CREATE/JOIN/WATCH, Map phòng và giới hạn 100 phòng là thiết kế minh họa của tôi. | Chỉ ôn khi đề có phòng; không bắt buộc cho TCP cơ bản. |
| [04_ung_dung_trong_buoi_hoc/03_chia_se_man_hinh_TCP](04_ung_dung_trong_buoi_hoc/03_chia_se_man_hinh_TCP/README.md) | Chủ đề chụp/cache ảnh từ buổi 7–8; handshake/blacklist theo dạng đề 12/2024 và 12/2025. | Source viết lại; framing length+JPEG, khoảng chụp 100ms, giới hạn byte và Swing là lựa chọn triển khai. |
| [04_ung_dung_trong_buoi_hoc/04_chia_se_man_hinh_UDP](04_ung_dung_trong_buoi_hoc/04_chia_se_man_hinh_UDP/README.md) | Chia ảnh từ buổi 11 và xin phép xem theo đề 05/2024. | Source viết lại; header 20 byte, IP+cổng, TTL30s, cap1000, resize640x360 và deadline do tôi bổ sung. Không phải nguyên văn đề/thầy. |
| [04_ung_dung_trong_buoi_hoc/05_cache_nen_anh_dieu_chinh_toc_do](04_ung_dung_trong_buoi_hoc/05_cache_nen_anh_dieu_chinh_toc_do/README.md) | Cache/chụp chung liên quan buổi 7–8; AdaptiveDemo và số băng thông/fps do tôi tự giả định. | Bổ trợ, không có thuật toán tự đo mạng. |
| [04_ung_dung_trong_buoi_hoc](04_ung_dung_trong_buoi_hoc/README.md) | Các chủ đề có trong tài liệu lớp; mọi source ở đây là bản tôi viết lại, không phải bản sao code thầy. | Học bản ngắn trước GUI; xem từng bài để phân biệt protocol do bản ôn chọn. |
| [05_he_thong_MVC/08_mvc_tcp_worker](05_he_thong_MVC/08_mvc_tcp_worker/README.md) | Bám hai lời dặn MVC–BO mở Thread–TCP Worker bạn cung cấp; toàn bộ source và bài n² do tôi biên soạn. | Học chính: CODE_GIAY. UUID, RAM, giới hạn4/100, chọn worker luân phiên, JDK HTTP và HTML do tôi thêm; không phải yêu cầu mặc định. |
| [05_he_thong_MVC/03_hang_doi_worker_jobId](05_he_thong_MVC/03_hang_doi_worker_jobId/README.md) | Ví dụ pool/queue cùng máy do tôi bổ sung để minh họa quản lý tải. | Bổ trợ: không phải TCP Worker máy con. Số 2 worker/10 chỗ/200 job là giả định. |
| [05_he_thong_MVC/04_kiem_tra_tien_do_lay_ket_qua](05_he_thong_MVC/04_kiem_tra_tien_do_lay_ket_qua/README.md) | Demo HTTP polling do tôi bổ sung, dùng JobService của mục 03. | Bổ trợ; không phải hệ thống MVC thứ hai bắt buộc phải thuộc. |
| [05_he_thong_MVC/05_session_phan_quyen_ket_qua](05_he_thong_MVC/05_session_phan_quyen_ket_qua/README.md) | Hướng dẫn session/owner tôi biên soạn cho trường hợp đề có nhiều người dùng. | Chỉ bổ sung khi đề yêu cầu tài khoản/quyền; không mặc định cần login trong mọi bài MVC. |
| [05_he_thong_MVC/06_nhieu_request_dong_thoi](05_he_thong_MVC/06_nhieu_request_dong_thoi/README.md) | Phân tích đồng thời do tôi biên soạn để giải thích dữ liệu dùng chung. | Hiểu lỗi biến result chung; các giới hạn tải là lựa chọn demo. |
| [05_he_thong_MVC/07_mau_tra_loi_ngan_kem_code](05_he_thong_MVC/07_mau_tra_loi_ngan_kem_code/README.md) | Mẫu trả lời do tôi biên soạn theo lời dặn, không phải đáp án chính thức. | Cùng luồng bài 08; không bắt buộc queue/DB trong mọi bài. |
| [05_he_thong_MVC/web-servlet](05_he_thong_MVC/web-servlet/README.md) | Dự án Servlet/JSP và login alice/bob do tôi tự thêm để đối chiếu API. | Bổ trợ; không cần cài Tomcat, Maven hay học thuộc dự án này trong một ngày. |
| [05_he_thong_MVC](05_he_thong_MVC/README.md) | Lý thuyết bám lời dặn bạn chép; source, n², giao thức và demo web do tôi biên soạn. | Học một mạch bài 08. Bộ 5 đề có protocol id/inputKey khác, theo đúng đề khi làm. |
| [06_thiet_ke_va_code_module](06_thiet_ke_va_code_module/README.md) | Dạng thiết kế ↔ code có trong lời dặn; các ví dụ chuyển file, upload, đặt hàng và checklist do tôi tự chọn. | Học cách chia module; không coi upload/đặt hàng là đề thầy đã xác nhận. |
| [07_giai_de_cu/2021](07_giai_de_cu/2021/README.md) | Lời giải tôi viết theo yêu cầu ngày+7 và câu hệ thống trong tài liệu đề 2021 bạn cung cấp. | Không phải source/đáp án chính thức; port, thư viện ngày và thông báo log do tôi chọn. |
| [07_giai_de_cu/2022](07_giai_de_cu/2022/README.md) | Lời giải tôi viết theo yêu cầu ngày/tháng/năm nguyên tố trong đề 2022 bạn cung cấp. | Ngay binh thuong và Khong dung dinh dang là chuỗi tôi thêm cho nhánh đề không quy định; không phải nguyên văn đề. |
| [07_giai_de_cu/2023](07_giai_de_cu/2023/README.md) | Lời giải tôi viết theo bài số học trong đề 2023; thuật toán và kiểm tra do tôi chọn. | P3: không học thuộc ngày cuối. BAD_INPUT/NO_SOLUTION/SEARCH_TIMEOUT là mở rộng do tôi thêm, không phải protocol nguyên văn đề. |
| [07_giai_de_cu/2024](07_giai_de_cu/2024/README.md) | Lời giải viết lại theo dạng livestream UDP tháng5/TCP tháng12 trong đề 2024. | Source chia sẻ với các ví dụ màn hình; header/cache/TTL và cấu hình không phải nguyên văn đề. |
| [07_giai_de_cu/2025](07_giai_de_cu/2025/README.md) | Lời giải viết lại theo đề đoán chuỗi tháng5/livestream tháng12 năm2025. | Gợi ý tìm từng ký tự bằng String/lo/hi là cách giải tôi chọn; không phải code thầy. Đã bỏ BigInteger ở Client đoán chuỗi để dễ học. Không lược thuật toán rồi gọi là đã giải đầy đủ yêu cầu gợi ý tự động. |
| [07_giai_de_cu](07_giai_de_cu/README.md) | Phân loại và lời giải do tôi viết theo các tệp đề bạn cung cấp, không phải đáp án chính thức. | Hình thức thi theo hướng dẫn từng tệp; bộ 5 đề ghi đề luyện viết tay, không xác nhận là đề thi thật. |
| [08_luyen_code_giay](08_luyen_code_giay/README.md) | Toàn bộ câu luyện, đề thử1/2, điểm, thời gian và đáp án ở phần này do tôi biên soạn. | Không nhầm với bộ 5 đề Word bạn cung cấp hay đề thi chính thức. |
| [09_tra_cuu_nhanh](09_tra_cuu_nhanh/ON_LAI_TRUOC_KHI_THI.md) | Các khung, bảng chọn mẫu và checklist do tôi tổng hợp từ bài ôn. | Tài liệu nhắc ý, không phải nguyên văn lời thầy. |

## Biến thể UDP bổ sung theo yêu cầu ôn hai đề2025

[Đoán chuỗi UDP](07_giai_de_cu/2025/doan_chuoi_udp/README.md) và [livestream UDP](07_giai_de_cu/2025/livestream_udp/README.md) là source tôi chuyển từ TCP theo yêu cầu của bạn. Hai đề gốc chỉ đòi mô tả chuyển UDP, không cần code. Client đoán chuỗi TCP/UDP có bản nhập tay cơ bản và ClientGoiY riêng; các giới hạn/thuật toán bổ sung được ghi ngay README bài.

## Quy ước dễ bị nhầm với yêu cầu đề

- HELLO/OK/DENY, QUIT, cổng và timeout chỉ là quy ước nếu bài/đề quy định; TCP/UDP không tự hiểu các chuỗi đó.
- MVC08 hiện dùng **long → long**; lỗi thì đóng socket và BO ghi FAILED. Đã bỏ cờ boolean thành công của phiên bản trước. Bài n² là ví dụ, không phải thuật toán đề bắt buộc.
- Bộ 5 đề MVC dùng UTF id + UTF inputKey, trả UTF id + UTF resultKey. Khi làm bộ đó phải theo đúng đề, không thay bằng long → long của ví dụ n².
- Header UDP20 byte trong source repo khác header16 byte đề luyện02 và metadata riêng buổi11. Không gửi/nhận lẫn các định dạng.
- Queue/pool, DB, owner, giới hạn4/100/200 và băng thông giả định là phần mở rộng theo tình huống, không phải mọi bài đều phải có.
- Đề2022 chỉ định chuỗi nhánh “ngày tuyệt vời”; hai chuỗi phản hồi còn lại là quy ước tôi thêm. Đề2023 có các trạng thái BAD_INPUT/NO_SOLUTION/SEARCH_TIMEOUT do tôi thêm để mô tả thất bại, không phải giao thức nguyên văn đề.
- Console Caro dùng UTF “MOVE x y”, bộ 5 đề dùng hai int tọa độ; giữ đúng cặp giao thức của từng bài.

## Phạm vi rà và cách đọc source

Rà source Java, các bản CODE_TAY/CODE_GIAY, README theo bài và câu luyện HTML. Giữ phần kiểm tra độ dài, đóng tài nguyên, khóa bàn cờ, phân biệt frame và thứ tự trạng thái khi cần để code đúng. Phần GUI, pool/session và toán2023 còn dài vì là module riêng; đã ghi bổ trợ, không yêu cầu học thuộc nguyên dự án.

Không chạy/biên dịch trong lần rà này. Các file bạn đang chỉnh được giữ nguyên; nhãn nguồn chung vẫn áp dụng cho phần biên soạn có sẵn trong đó. Không đụng tới source gốc ngoài repo.

## Rút source2025 theo mẫu bạn gửi

Hai bài TCP dùng Thread ngay trong main, dis/dos, try(s); livestream GUI chỉ JFrame/JPanel, capture cài ngay trong Server.java. Client.java đoán chuỗi là bản mạng cơ bản chưa có gợi ý; ClientGoiY.java mới bao gồm phần gợi ý của đề để đạt điểm tối đa. Không bỏ yêu cầu này khi rút gọn. Các CODE_TAY đồng bộ bản cơ bản.

## Đề ngắn khuyết module MVC

[luyen-dien-module.html](05_he_thong_MVC/luyen-dien-module.html) gồm5 đề do tôi soạn theo3 ý thầy bạn cung cấp. Cố định một bài long→long, cho sẵn Job/Model/khung để chỉ điền một module. Không phải đề chính thức; không có compiler/chấm tự động toàn module. DAO/account/queue là tình huống theo đề, không tự coi bản RAM đã đáp ứng chúng.

Trang MVC có mức cốt lõi2–4 dòng với khung cho sẵn trong bài luyện, không khẳng định đề thật luôn cho khung. Mức cả module giữ để luyện khi phải viết đủ hàm.


## Bộ24 bài MVC khuyết nguyên module

Đã thay bài luyện điền2–4 dòng bằng [24 bài viết trọn module](05_he_thong_MVC/luyen-dien-module.html). Các câu hỏi, checklist và toàn bộ lời giải là phần tôi tự biên soạn, không phải nguyên văn source của thầy.

- Bài01–05 bám ba ý thầy bạn cung cấp; n², Job RAM/UUID, luân phiên và mốc timeout do tôi chọn.
- Bài06 lấy dạng tác vụ lâu của câu hệ thống2021/2023/2024/05-2025 làm bối cảnh, chuyển thành bài mới. Bài07 là biến thể module TCP Client tự soạn.
- Bài08–12 tham khảo UTF id/inputKey/resultKey và tình huống trong bộ5 đề Word; mở rộng thành cả module, không coi là đề thi thật.
- Bài13–24 bám ThucHanh_Code_DeTrong/DE_BAI.md và các module BO/DAO/listener/Servlet/JSP tương ứng. Giữ chữ ký, DTO và key; lời giải sửa lỗi do tôi viết. Không sửa bộ file thực hành gốc, không sao chép nguyên đề/bài làm có tên sinh viên vào repo public.

Servlet dùng PRG để giảm lặp View; BO đầy đủ bỏ đếm4 việc, vẫn có trần100 bản ghi RAM. Đây là lựa chọn đơn giản hóa demo, không phải yêu cầu thầy hay giới hạn concurrency. Nhóm PDF queue nội bộ không tự đáp ứng tách Worker sang máy con qua TCP.


## UDP2025: code tay cho cả hai bài

Đã rút source đoán chuỗi UDP và livestream UDP, thêm CODE_TAY.md mỗi thư mục. Các bản UDP là lời giải/biến thể tôi biên soạn; hai đề gốc hỏi mô tả chuyển giao thức, không bắt code UDP. Livestream mặc định thu nhỏ160×90 và kiểm tra≤60000byte để gửi một ảnh/một gói; đây là giả định học nhanh do tôi chọn, không phải yêu cầu đề và không phải giải pháp cho ảnh lớn mọi kích thước. Source chia/ghép trước đây giữ riêng ServerChiaGoi/ClientChiaGoi cổng5556; header/TTL/giới hạn của nó cũng do tôi chọn. Không sửa code tay TCP mà bạn đang ghi chú.


## MVC chính hiện tại: BO Thread + queue theo Google Doc

Đã thực sự sửa Job/BO/WebMain/Controller/View và CODE_GIAY, không chỉ nêu hướng rút gọn. Tham khảo mục5/Bài8 của [tài liệu bạn gửi](https://docs.google.com/document/d/10QwtqPrYEiVPdWRRfFoLEU92W5gNnV3vAV3yZgqPITI/edit); source do tôi biên soạn, không sao chép toàn tài liệu.

Bỏ giới hạn100 bản ghi và chọn Worker luân phiên của các bản trước. BO extends Thread, khởi động một lần cho mỗi endpoint; static queue/jobs chia sẻ, submit chỉ enqueue, run lấy Job rồi TCP trực tiếp. Job bỏ thuộc tính worker chỉ để hiển thị; constructor còn Job(long input). Queue không giới hạn và Job RAM là phạm vi demo, chưa xử lý quá tải/DB/owner. Các ghi chú cap100/round-robin bên trên là lịch sử.

Bài02 trong bộ24 nay khuyết nguyên run; bài06 biến thể local cũng dùng run lấy queue. Các bài UTF/PDF giữ yêu cầu riêng; bài11 luân phiên là module biến thể đề hỏi, không còn được thêm vào bản cơ bản.
