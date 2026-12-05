# OOP-Project – Cờ vua (Java + JavaFX)

## Cách chạy

Cần **JDK 21** trở lên (có `javac`). Chế độ terminal không cần Maven và không cần mạng; `-Gui`/`-Test` dùng Maven (`mvnw`, lần đầu cần mạng).

Trong PowerShell, tại thư mục dự án:

```powershell
.\play.ps1          # chơi trên terminal (mặc định)
.\play.ps1 -Gui     # giao diện JavaFX
.\play.ps1 -Test    # chạy unit test
```

Nếu PowerShell chặn chạy script, chạy một lần: `Set-ExecutionPolicy -Scope Process Bypass`.

Trên Linux/macOS: `./mvnw -q compile && java -cp target/classes ConsoleMain`.

## Chơi trên terminal

Gõ nước đi dạng `e2e4` (hoặc `e2 e4`); phong cấp thêm chữ, ví dụ `e7e8q`.
Các lệnh khác: `e2` (xem nước hợp lệ), `undo`, `redo`, `draw`, `resign`, `history`, `new`, `save`, `load`, `view`, `help`, `quit`.
Quân cờ hiện bằng ký tự ♔♕♖♗♘♙; nếu terminal hiện ô vuông, gõ `view` để đổi kiểu (nền tối / nền sáng / chữ cái K Q R B N P).

Tài liệu kỹ thuật: [docs/ENGINE_API.md](docs/ENGINE_API.md).
