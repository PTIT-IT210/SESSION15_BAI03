Phần A - Báo cáo phân tích và thiết kế (Nộp file PDF/Word)
- Phân tích (I/O): Định nghĩa rõ các tham số đầu vào (Input) từ URL (Query Parameters) mà 
Controller cần nhận và các dữ liệu (Output) cần đóng gói vào Model để truyền xuống 
View (JSP/Thymeleaf)

- Đề xuất giải pháp: Trình bày ngắn gọn bạn sẽ dùng interface/class nào của Spring Data 
JPA (Page, Pageable, Sort) để giải quyết yêu cầu phân trang và sắp xếp

- Thiết kế luồng xử lý: Vẽ lưu đồ hoặc viết tuần tự các bước xử lý đi từ: Trình duyệt 
(chứa URL) -> Controller (Nhận tham số) -> Service (Xử lý bẫy lỗi logic) -> Repository 
(Truy vấn DB) -> Controller (Gắn vào Model) -> Giao diện View


---
- Phân tích IO:
    + Input từ URL: page (trang hiện tại) và status (trạng thái đơn hàng) và sortBy (sắp xếp theo)
    + Out put từ controller: Page<Order> (ds đươn hàng theo trang), sortBy, statusFilter

- Giải pháp:
    + class JpaRepository, Pageable, PageRequest

- Luồng:
  Browser (URL with params)
  |
  v
  Controller (parse params)
  |
  v
  Service Layer (validate & create Pageable)
  |
  v
  Repository (query DB with Pageable & Sort)
  |
  v
  Service (check page boundaries)
  |
  v

  v  Controller (add data to Model)
  |
  View (JSP/Thymeleaf render)

