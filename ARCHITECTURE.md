# Kiến trúc (Milestone 1)
- Kotlin + Jetpack Compose, MVVM đơn giản (AppViewModel giữ GameState bất biến, mỗi thay đổi được lưu ngay).
- model/: dữ liệu, quy tắc tuổi, thuật toán bố cục cây (thuần Kotlin, có test).
- data/FamilyStore: JSON có phiên bản (save_v1), ghi file tạm rồi đổi tên. Sẽ thay bằng Room + đồng bộ Firestore ở Milestone 4.
- ui/screens: Login, Create, Tree (Canvas + zoom/pan + hit-test), Profile.
- Kinh tế do server quyết định ở Milestone 4–5; hiện tiền/kim cương chỉ là số hiển thị local.
