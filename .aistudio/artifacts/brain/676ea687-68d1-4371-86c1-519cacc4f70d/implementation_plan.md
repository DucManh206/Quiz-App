# Quiz Categories, Tạo Chủ Đề Cá Nhân & Nâng Cấp Giao Diện Quiz Arena

Bổ sung bảng Room SQLite mới cho **Danh mục câu hỏi (Quiz Categories)** cùng kho dữ liệu **CRUD dùng chung**, mở rộng **khả năng tạo chủ đề (và thêm câu hỏi)** cho cả Người chơi lẫn Quản trị viên, đồng thời nâng cấp toàn diện giao diện Trang chủ trở nên sinh động, giàu chiều sâu và cuốn hút hơn theo chuẩn Material Design 3.

## Xác nhận & Quyết định quan trọng

> [!IMPORTANT]
> Bản kế hoạch này đã cập nhật theo góp ý mới nhất của bạn: **bổ sung tính năng tạo chủ đề trực tiếp cho Người chơi** và **nâng cấp giao diện cuốn hút hơn**, đồng thời giữ nguyên toàn bộ 3 quyết định đã xác nhận trước đó.

- **Quan hệ dữ liệu**: Danh mục (`quiz_categories`) là **nhóm cha phân loại các chủ đề** (`topics`), hỗ trợ cả Danh mục hệ thống (Admin) và Danh mục cá nhân (Người chơi).
- **Quyền tạo & quản lý của Người chơi**: Người chơi có thể lọc chủ đề theo danh mục, tự tạo/sửa/xóa **Danh mục cá nhân**, đồng thời **tạo chủ đề mới** (chọn danh mục, biểu tượng và thêm câu hỏi trắc nghiệm riêng) cũng như sửa/xóa chủ đề do chính mình tạo.
- **Thông tin hiển thị của Danh mục & Chủ đề**: Tên, mô tả ngắn, biểu tượng vector đặc trưng và bảng màu nhấn hài hòa Light/Dark Mode.
- **Nâng cấp cơ sở dữ liệu an toàn**: Di trú Room Database từ phiên bản `1` lên `2` (`Migration`), giữ nguyên toàn bộ tài khoản, câu hỏi và lịch sử làm bài hiện có, tự động bổ sung 3 danh mục mẫu gắn với 6 chủ đề sẵn có.

---

## 1. Tổng quan & Giá trị cốt lõi

- **Trải nghiệm mới mang lại**:
  - **Phân tầng kiến thức rõ ràng**: 6 chủ đề sẵn có được gom vào các Danh mục trực quan (*Khoa học & Tự nhiên*, *Công nghệ & Tổng hợp*, *Lịch sử & Xã hội*).
  - **Sáng tạo bộ đề cá nhân**: Người chơi không chỉ chơi đề có sẵn mà còn có thể bấm **"+ Tạo chủ đề"** ngay trên Trang chủ để tự tạo bộ câu hỏi ôn tập riêng (ví dụ: *Từ vựng tiếng Anh*, *Ôn thi giữa kỳ*), gán vào danh mục yêu thích và vào chơi ngay lập tức.
  - **Quản trị tập trung bằng CRUD dùng chung**: Mọi thao tác Tạo / Sửa / Xóa cho Danh mục, Chủ đề, Câu hỏi, Người dùng đều đi qua chung một chuẩn `CrudRepository` và hộp thoại xác nhận thống nhất.
- **Đối tượng sử dụng**:
  - **Người chơi**: Khám phá đề theo danh mục màu sắc trực quan, tự xây bộ chủ đề ôn thi cá nhân và theo dõi tiến độ chinh phục từng chủ đề.
  - **Quản trị viên (Admin)**: Quản lý danh mục hệ thống, gán chủ đề vào danh mục và giám sát toàn bộ nội dung trong cùng giao diện quản trị 4 tab gọn gàng.

---

## 2. Trải nghiệm người dùng & Thiết kế giao diện cuốn hút hơn

### Luồng tương tác chính

1. **Trang chủ Người chơi (Lột xác trực quan)**:
   - **Hero Banner đa tầng + Thanh thành tích nhanh**: Banner thử thách kiến thức có lớp phủ gradient indigo–teal giàu chiều sâu, đi kèm 3 thẻ chỉ số mini ngay bên dưới (*Lượt chơi*, *Điểm TB*, *Điểm cao nhất*) tạo cảm giác gamification rõ rệt.
   - **Dải thẻ Danh mục trực quan (Visual Category Carousel)**: Thay thế hàng chip chữ đơn giản bằng dải thẻ danh mục bo tròn cuộn ngang có nền chuyển sắc dịu theo màu nhấn riêng, biểu tượng vector trong huy hiệu tròn, số chủ đề và hiệu ứng bật sáng viền sắc nét khi đang chọn. Kèm nút **"Quản lý danh mục"** mở Bottom Sheet *"Danh mục của tôi"*.
   - **Tạo chủ đề mới cho Người chơi**: Thanh hành động nhanh nổi bật với 2 nút hài hòa: **"+ Tạo chủ đề"** (Primary/Tonal nổi bật) và **"Lịch sử làm bài"**. Khi tạo chủ đề xong, người chơi có thể bấm ngay **"+ Thêm câu hỏi"** trên thẻ chủ đề của mình để nhập câu hỏi 4 đáp án A–D và bắt đầu chơi.
   - **Thẻ Chủ đề giàu cảm giác chạm (Tactile Topic Cards)**: Hiển thị viền nhấn màu đặc trưng ở cạnh trái, nhãn tên danh mục nhỏ, huy hiệu *"Của bạn"* (với chủ đề tự tạo kèm nút Sửa/Xóa nhanh và nút thêm câu hỏi), huy hiệu cúp điểm cao nhất cùng **thanh tiến độ chinh phục mini** (ví dụ: 80% màu xanh lá).
2. **Bottom Sheet Tạo / Sửa có Xem trước trực tiếp (Live Preview)**:
   - Trong cả **Tạo/Sửa Danh mục** và **Tạo/Sửa Chủ đề** (dựng trên `CrudEditorSheetScaffold`), phần đầu sheet hiển thị **thẻ xem trước trực tiếp** cập nhật tức thì khi người dùng gõ tên, chọn màu nhấn hoặc chọn biểu tượng — giúp việc sáng tạo nội dung trở nên thú vị và trực quan.
3. **Phân hệ Quản trị viên (Admin)**:
   - Tại tab **Chủ đề** (giữ nguyên thanh `NavigationBar` 4 tab), bổ sung thanh chuyển nhanh 2 chế độ **Danh mục** và **Chủ đề**.
   - Chế độ **Danh mục**: Tìm kiếm, xem thẻ danh mục hệ thống (biểu tượng, màu nhấn, mô tả, số chủ đề), nút `FAB` **"+ Thêm danh mục"**, và cụm nút `CrudItemActionButtons` (Sửa/Xóa).
   - Chế độ **Chủ đề**: Thêm bộ lọc theo danh mục và chọn **"Thuộc danh mục"** + **biểu tượng** ngay trong Bottom Sheet Thêm/Sửa chủ đề.

### Ngôn ngữ thị giác, Màu sắc & Chuyển động

- **Phong cách**: Gamified Education hiện đại theo chuẩn Material Design 3 — giữ nguyên bảng màu cốt lõi **Indigo `#4B3FC7` / Teal `#006B61`** (Light Mode nền `#F6F6FC`) và **`#C7BFFF` / `#6DDAC9`** (Dark Mode nền `#11101C`), tăng độ phân tách bề mặt bằng viền mảnh (`outlineVariant`), nền chuyển sắc nhẹ và huy hiệu nổi khối.
- **Bộ màu & Biểu tượng mở rộng**: 6 tông màu nhấn đồng bộ Light/Dark (`indigo`, `teal`, `cobalt`, `amber`, `crimson`, `forest`) kết hợp 8 biểu tượng vector Material Rounded cho cả Danh mục lẫn Chủ đề.
- **Chuyển động & Phản hồi**:
  - Chuyển màu nền/viền mượt bằng `animateColorAsState` khi chọn thẻ danh mục.
  - Phản hồi chạm ripple chuẩn Material 3, nhãn lỗi validate inline qua `CrudValidationBanner`, hộp thoại xóa hợp nhất qua `CrudDeleteConfirmDialog` và thông báo tức thì qua `Snackbar`.

---

## 3. Quyết định sản phẩm & Đánh đổi kỹ thuật

- **Quyền sở hữu rõ ràng cho Danh mục và Chủ đề (`ownerUserId`)**:
  - *Giải pháp chọn*: Cả `QuizCategoryEntity` và `TopicEntity` đều có cột `ownerUserId: Long?` (`null` = dữ liệu hệ thống do Admin quản lý; `!= null` = dữ liệu cá nhân của Người chơi đó). Người chơi chỉ thấy dữ liệu hệ thống + dữ liệu của chính mình, và chỉ được Sửa/Xóa (hoặc thêm câu hỏi vào) chủ đề/danh mục do mình tạo.
  - *Lý do*: Đáp ứng nhu cầu sáng tạo chủ đề tự do cho người chơi nhưng vẫn giữ nguyên tính an toàn và phân quyền chặt chẽ giữa Người chơi và Admin.
  - *Phương án đã cân nhắc*: Cho người chơi sửa chung chủ đề của Admin — bị loại vì dễ phá vỡ bộ đề chuẩn.
- **Xóa Danh mục an toàn (`ON DELETE SET NULL`)**:
  - *Giải pháp chọn*: Khi xóa một Danh mục hệ thống, các chủ đề bên trong không bị xóa mà tự chuyển về *"Chưa phân loại"*. Khi xóa Danh mục cá nhân, chỉ gỡ liên kết trong bảng nối `category_topic_refs`.
  - *Lý do*: Bảo vệ toàn vẹn hàng chục câu hỏi và điểm số của người dùng.
- **Dùng chung trình soạn câu hỏi 4 đáp án cho Chủ đề cá nhân**:
  - *Giải pháp chọn*: Tái sử dụng trực tiếp `AdminQuestionEditorDialog` (nâng cấp thành trình soạn câu hỏi dùng chung) cho cả Admin và Người chơi khi họ thêm câu hỏi vào chủ đề do mình tạo.
  - *Lý do*: Tránh trùng lặp mã nguồn, giữ trải nghiệm chọn đáp án đúng bằng `RadioButton` + viền xanh lá nhất quán tuyệt đối.

---

## 4. Kiến trúc kỹ thuật & Chiến lược dữ liệu

### Sơ đồ kiến trúc hệ thống

```
┌─────────────────────────────────────────────────────────────────────────┐
│                       Room SQLite Database (v2)                         │
│  ┌────────────────────┐  1:N (SET_NULL)  ┌───────────────────────────┐  │
│  │  quiz_categories   ├─────────────────►│          topics           │  │
│  │ (id, name, desc,   │                  │ (id, name, iconKey,       │  │
│  │  iconKey, colorKey,│  M:N (CASCADE)   │  categoryId, ownerUserId) │  │
│  │  ownerUserId)      ├──► category_topic_refs ◄──┴────────┬─────────┘  │
│  └─────────┬──────────┘                                    │ 1:N        │
│            │                                               ▼            │
│            │                                          questions         │
└────────────┼───────────────────────────────────────────────┬────────────┘
             │ Flow & suspend CRUD                           │
             ▼                                               ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                    Shared CRUD Repository Layer                         │
│  CrudRepository<T, ID>                                                  │
│    ├── CategoryCrudRepository  (CRUD Danh mục + gán chủ đề cá nhân)     │
│    ├── TopicCrudRepository     (CRUD Chủ đề + gán danh mục & quyền sửa) │
│    ├── QuestionCrudRepository  (CRUD Câu hỏi 4 đáp án dùng chung)       │
│    ├── UserCrudRepository & AttemptCrudRepository                       │
│  Tập trung qua QuizRepository (categories, topics, questions, ...)      │
└────────────┬────────────────────────────────────────────────────────────┘
             │ StateFlow<QuizArenaUiState>
             ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                          QuizArenaViewModel                             │
│  • categoryEditor: CrudEditorMode<QuizCategoryEntity>                   │
│  • topicEditor: CrudEditorMode<TopicEntity> (hỗ trợ cả Player & Admin)  │
│  • questionEditor: dùng chung cho Admin và chủ đề cá nhân của Player    │
│  • pendingDelete: CrudDeleteRequest (hợp nhất DeleteCategory/Topic/...) │
└────────────┬─────────────────────────────┬──────────────────────────────┘
             │                             │
             ▼                             ▼
┌────────────────────────────┐  ┌─────────────────────────────────────────┐
│  Phân hệ Người chơi        │  │  Phân hệ Admin                          │
│  • Hero + 3 thẻ thành tích │  │  • Tab Chủ đề: [Danh mục | Chủ đề]      │
│  • Carousel thẻ Danh mục   │  │  • CRUD Danh mục hệ thống (Live Preview)│
│  • Nút "+ Tạo chủ đề" &    │  │  • Gán Danh mục & Icon cho từng Chủ đề  │
│    "Danh mục của tôi"      │  │  • Hộp thoại xóa chuẩn hợp nhất         │
│  • Thẻ chủ đề có progress  │  └─────────────────────────────────────────┘
│    & thêm câu hỏi cá nhân  │
└────────────────────────────┘
```

### Mô hình dữ liệu & Di trú

- **`QuizCategoryEntity` (`quiz_categories`)**: `id`, `name`, `description`, `iconKey`, `colorKey`, `ownerUserId` (`Long?`), `createdAt`.
- **`CategoryTopicCrossRef` (`category_topic_refs`)**: Khóa chính `(categoryId, topicId)` dùng cho danh mục cá nhân của người chơi để gom nhiều chủ đề mà không ghi đè danh mục hệ thống.
- **Nâng cấp `TopicEntity`**: Thêm `categoryId: Long?` (`ForeignKey` `SET_NULL`) và `ownerUserId: Long?` (`ForeignKey` `CASCADE` tới `users`, `null` là chủ đề hệ thống).
- **Room Migration `v1 → v2`**: Tạo bảng `quiz_categories`, `category_topic_refs`, thêm 2 cột mới vào `topics`, và chạy bước seed danh mục idempotent để gán sẵn 6 chủ đề mặc định vào 3 danh mục mẫu mà không mất dữ liệu cũ.

### Ánh xạ tương tác & Luồng xử lý

- **Lọc theo Danh mục trên Trang chủ**: Chọn thẻ danh mục trong Carousel → cập nhật `selectedHomeCategoryId` → lọc danh sách chủ đề tức thì (kết hợp đồng thời với ô tìm kiếm tên chủ đề) và hiển thị dải mô tả ngắn của danh mục đang chọn.
- **Tạo / Sửa Danh mục (Player & Admin)**: Mở `CategoryEditorSheet` (có thẻ **Live Preview**, chọn 1 trong 6 màu + 8 biểu tượng, chọn danh sách chủ đề nếu là danh mục cá nhân) → `CategoryCrudRepository` kiểm tra hợp lệ & chống trùng tên trong cùng phạm vi → lưu Room → UI tự cập nhật qua `Flow`.
- **Tạo / Sửa Chủ đề & Thêm câu hỏi (Player & Admin)**: Mở `TopicEditorSheet` (có thẻ **Live Preview**, nhập tên, chọn biểu tượng, chọn Danh mục) → `TopicCrudRepository` lưu với `ownerUserId` tương ứng (`null` nếu tạo trong Admin, `currentUser.id` nếu Người chơi tự tạo) → với chủ đề do người chơi tạo, hiển thị ngay nút **"+ Thêm câu hỏi"** và `CrudItemActionButtons` để thêm câu hỏi 4 đáp án và chơi ngay trên màn `QuizDetailScreen` / `QuizPlayScreen`.
- **Xóa an toàn hợp nhất**: Mọi nút xóa Danh mục, Chủ đề, Câu hỏi, Người dùng hay Lịch sử đều đi qua `CrudDeleteRequest` → `CrudDeleteConfirmDialog` → thực thi qua `CrudRepository.deleteById` kèm `Snackbar` phản hồi.
