# Test 1: Client muốn nhận dlieu dạng JSON
## Headers: Thêm cặp Key: Value là Accept : application/json
## GET: http://localhost:8080/api/items/1

# Test 2: Client muốn nhận dlieu dạng XML
## Headers: Sửa lại thành Accept : application/xml
## GET: http://localhost:8080/api/items/1

# Test 3: Kiểm tra xử lý mã lỗi 404 Not Found
## Headers: Accept : application/json
## GET: http://localhost:8080/api/items/100


# BÀI TẬP 3: VẬN DỤNG CHUYÊN SÂU - TỐI ƯU VÀ KIỂM SOÁT API QUẢN LÝ KHO HÀNG

## Phần 1 - Phân tích logic

### 1. Vai trò của HTTP Status Codes trong việc xây dựng Robust API
HTTP Status Codes đóng vai trò là ngôn ngữ giao tiếp tiêu chuẩn giữa Server và Client. Một API vững chắc (Robust API) bắt buộc phải sử dụng chính xác các mã này vì:
* **Chuẩn hóa giao tiếp:** Giúp hệ thống Client ngay lập tức hiểu được kết quả của request (Thành công, Lỗi Client, hay Lỗi Server) mà không cần phải đọc và phân tích cú pháp (parse) nội dung của Body Response.
* **Tự động hóa xử lý lỗi:** Các thư viện kết nối ở Client (như Axios, Retrofit, Fetch API) đều có cơ chế bắt lỗi tự động dựa trên Status Code. Nếu mã thuộc nhóm `4xx` hoặc `5xx`, Client sẽ tự động nhảy vào khối lệnh `catch` để xử lý tập trung.

### 2. Tác hại của việc trả về `null` thay vì `ResponseEntity` với `HttpStatus.NOT_FOUND`
Khi Server trả về `null` hoặc chuỗi trống `{}` đi kèm với mã trạng thái thành công `200 OK`:
* **Đánh lừa Client:** Client nhận được mã `200 OK` nên sẽ mặc định hiểu rằng request thành công và tiếp tục truyền dữ liệu này vào các hàm xử lý hiển thị giao diện.
* **Gây lỗi sập ứng dụng (NullPointerException):** Khi Client cố gắng truy cập vào các thuộc tính của đối tượng (ví dụ: `item.getName()`), do giá trị nhận về là `null` nên ứng dụng Client sẽ bị crash ngay lập tức.
* **Phức tạp hóa logic:** Client buộc phải viết thêm các câu lệnh điều kiện `if (data != null)` một cách thủ công ở khắp mọi nơi để phòng ngừa lỗi, làm code Frontend/Mobile trở nên rác và khó bảo trì.

### 3. Tại sao Jackson Dataformat XML là cần thiết cho Content Negotiation?
* **Cơ chế mặc định:** Mặc định, Spring Boot sử dụng thư viện `Jackson` và chỉ cấu hình sẵn bộ chuyển đổi dữ liệu `MappingJackson2HttpMessageConverter` để chuyển đổi Object Java sang định dạng **JSON**.
* **Vai trò của dependency XML:** Khi Client gửi request kèm header `Accept: application/xml`, Spring Boot cần một bộ chuyển đổi tương ứng (`MappingJackson2XmlHttpMessageConverter`) để chuyển cấu trúc Object Java sang định dạng dữ liệu **XML**. Thư viện `jackson-dataformat-xml` cung cấp chính xác bộ chuyển đổi này và bổ sung các cơ chế định danh thẻ (Tag) XML để Spring Boot thực hiện quá trình Content Negotiation một cách tự động.
