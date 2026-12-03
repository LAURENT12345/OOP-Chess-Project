# Engine, controller và view – API và bản đồ class

Engine nằm trong `model/` và `logic/`, controller trong `controller/` – cả ba **không phụ thuộc JavaFX**. Chỉ `view/` và `Main` dùng JavaFX.

## 1. Quy ước tọa độ

- `Position(row, col)`: `row 0` = hàng 8 (Đen, trên cùng màn hình), `row 7` = hàng 1 (Trắng, dưới cùng);
  `col 0` = cột a, `col 7` = cột h. `"e2"` ↔ `(6, 4)`.
- Trắng đi về phía `row` giảm, Đen đi về phía `row` tăng.
- Vẽ bàn cờ cứ lặp `row` 0→7, `col` 0→7 là đúng chiều nhìn của người cầm Trắng.

## 2. Luồng dùng của Game (GameController đã làm sẵn, đây là để tham khảo)

```java
Game game = new Game();                       // hoặc new Game(whitePlayer, blackPlayer)

// 1. Người chơi click chọn quân ở `from`
List<Move> moves = game.getLegalMoves(from);  // rỗng nếu sai lượt / ô trống / ván đã kết thúc
//    -> highlight m.getTo() cho từng m trong moves

// 2. Click ô đích `to`
if (game.isPromotionMove(from, to)) {
    PieceType choice = /* popup chọn QUEEN/ROOK/BISHOP/KNIGHT */;
    game.makeMove(from, to, choice);
} else {
    game.makeMove(from, to, null);            // true nếu đi được
}

// 3. Cập nhật giao diện
game.getBoard().getPiece(row, col);           // quân ở ô (null nếu trống)
game.getTurn();                               // Color đang đến lượt
game.getStatus();                             // ONGOING, CHECK, CHECKMATE, STALEMATE, DRAW, RESIGNED, TIMEOUT
game.getWinner();                             // Color thắng, null nếu hòa / chưa xong
game.getCheckedKingPosition();                // ô Vua đang bị chiếu (để tô đỏ), null nếu không
game.getLastMove();                           // để highlight nước vừa đi
game.getMoveHistory();                        // List<Move>; m.toString() = "e2-e4", "e4xd5", "O-O", "e7-e8=Q"
```

Nhập thành: người dùng click Vua rồi click ô `g1`/`c1` (`g8`/`c8`) – engine tự di chuyển Xe.
Bắt tốt qua đường: click ô chéo phía sau Tốt vừa đi 2 ô – engine tự bỏ quân bị ăn.

## 3. Các nút chức năng

| Nút | Gọi |
|---|---|
| Ván mới | `game = new Game(...)` |
| Undo / Redo | `game.undo()` / `game.redo()`; bật/tắt nút theo `game.canUndo()` / `game.canRedo()` |
| Đầu hàng | `game.resign(Color nguoiDauHang)` |
| Hết giờ | `game.timeout(Color nguoiHetGio)` |
| Đề nghị hòa | UI hỏi đối thủ; nếu chấp nhận gọi `game.agreeDraw()` |

Sau khi ván kết thúc do đầu hàng / hết giờ / hòa thuận, `undo()`/`redo()` trả `false` (tạo ván mới).
Nếu kết thúc do chiếu hết / hòa theo luật thì vẫn Undo được (mở lại ván).

Với chế độ chơi bot, sau Undo nên gọi `undo()` hai lần (nước của bot + nước của người).

## 4. Lưu / tải ván

`GameStorage.save/load` (đã dùng trong `GameController.save/load`) ghi file text gồm tên người chơi, giờ còn lại,
kết quả (nếu đầu hàng/hết giờ/hòa) và danh sách nước đi. Tải lại bằng cách đi lại từng nước nên file hỏng bị phát hiện.
Các cách thô hơn:

1. **Lưu danh sách nước**: ghi `move.toCoordinate()` từng nước (`e2e4`, `e7e8q`), mỗi nước một dòng.
   Tải: `Game g = new Game(); for (String s : lines) g.makeMove(s);` (trả `false` nếu file hỏng).
2. **Lưu thế cờ**: `game.toFen()` ↔ `Game.fromFen(fen)` (không giữ lịch sử Undo).

## 5. Bot

`game.getAllLegalMoves()` trả mọi nước hợp lệ của bên đang đến lượt.
- Random: chọn ngẫu nhiên một phần tử.
- Greedy: chọn nước có `m.getCaptured() != null` với `m.getCaptured().getType().getValue()` lớn nhất
  (cộng thêm giá trị của quân phong nếu muốn); không có nước ăn quân thì chọn ngẫu nhiên.
- Đi nước chọn được bằng `game.makeMove(move)`.

## 6. Observer

`Game` là Subject: `game.addObserver(GameObserver)`; mọi nước đi, Undo, Redo và kết thúc ván (đầu hàng, hết giờ, hòa)
đều gọi `onGameChanged(game)`. `GameController` là Observer của `Game`, nó báo giao diện vẽ lại qua `UiBridge.refresh()`.

## 7. Bản đồ class (cho class diagram / report)

### `model/`
| Class | Vai trò |
|---|---|
| `Position`, `Color`, `PieceType`, `Player` | Tọa độ, màu, loại quân (có giá trị điểm), người chơi (tên, màu, giờ còn lại) |
| `MoveHistory` | Danh sách nước đã đi, có `toDisplayLines()` cho bảng nước đi và `toCoordinateString()` để lưu file |
| `Piece` (abstract) | `color`, `type`, `hasMoved`; `getPseudoLegalMoves(board, from)`; `copy()` |
| `King`, `Queen`, `Rook`, `Bishop`, `Knight`, `Pawn` | Cách đi của từng quân (Vua có hình dạng nhập thành, Tốt có đi 2 ô / ăn chéo / bắt tốt qua đường / phong cấp) |
| `PieceFactory` | **Factory pattern**: `create(PieceType, Color)`; dùng ở `Board.setupInitialPosition`, `Board.applyMove` (phong cấp), `Piece.copy` |
| `Move` | Một nước đi: `from`, `to`, `piece`, `captured`, `promotion`, `castling`, `enPassant` |
| `Board` | Lưới 8x8 + `enPassantTarget`; `applyMove` / `undoMove`; `copy()` |

### `logic/`
| Class | Vai trò |
|---|---|
| `Rules` | Phát hiện chiếu (`isSquareAttacked`, `isInCheck`), sinh nước hợp lệ (`getLegalMoves`), hết nước đi |
| `Game` | Lượt đi, trạng thái, đi quân, Undo/Redo, đầu hàng/hết giờ/hòa, FEN |
| `GameStatus` | `ONGOING`, `CHECK`, `CHECKMATE`, `STALEMATE`, `DRAW`, `RESIGNED`, `TIMEOUT` |
| `Command`, `MoveCommand`, `CommandManager` | **Command pattern** |
| `GameObserver` | **Observer pattern** (Game là Subject) |
| `BotStrategy`, `RandomBot`, `GreedyBot` | **Strategy pattern**: cách máy chọn nước đi |
| `GameClock` | Đồng hồ: trừ giờ bên đang đến lượt, dừng khi hết ván, báo thua khi hết giờ |
| `GameStorage` | Lưu / tải ván ra file text |

### `controller/`
| Class | Vai trò |
|---|---|
| `GameController` | Bắt click (chọn quân, hiện nước hợp lệ, đi), điều khiển bot, đồng hồ, các nút, lưu/tải. Không dùng JavaFX |
| `UiBridge` | Những việc controller nhờ giao diện làm (vẽ lại, popup, hẹn giờ) |
| `GameMode`, `GameSettings` | Chế độ chơi (2 người / máy ngẫu nhiên / máy tham ăn) và thiết lập ván |

### `view/` (JavaFX)
| Class | Vai trò |
|---|---|
| `Main` (thư mục gốc `src/main/java`) | Điểm khởi động; chạy bằng `mvn javafx:run` |
| `MainFrame` | Cửa sổ chính, cài `UiBridge`, chuyển menu ↔ ván cờ, đồng hồ thời gian thực, hộp thoại chọn file |
| `MenuView` | Màn hình menu |
| `GameView` | Bàn cờ + panel bên phải |
| `BoardPanel` | Vẽ bàn 8x8, quân cờ, highlight ô chọn / nước vừa đi / nước hợp lệ, Vua bị chiếu |
| `InfoPanel`, `PlayerCard`, `MoveListPanel` | Panel thông tin: người chơi + đồng hồ, trạng thái, danh sách nước đi, các nút |
| `OverlayLayer` | Popup: phong cấp, kết thúc ván, đề nghị hòa, xác nhận |
| `Theme`, `style.css` | Bảng màu, font, giao diện |
| `ConsoleView` + `ConsoleMain` | Bản chơi trên terminal (không cần JavaFX): in bàn cờ bằng chữ, đọc lệnh `e2e4`, `undo`, `save`... Chạy bằng `.\play.ps1` |

### Command pattern nằm ở đâu
- `logic/Command.java` – interface `execute()` / `undo()`.
- `logic/MoveCommand.java` – *ConcreteCommand*: một nước đi; lưu `movedBefore` và `previousEnPassant` để Undo chính xác
  (quân bị ăn nằm trong `Move`).
- `logic/CommandManager.java` – *Invoker*: hai ngăn xếp `undoStack` / `redoStack`.
- `logic/Game.java` – *Client/Receiver*: `makeMove` tạo `MoveCommand` và đưa cho `CommandManager`; `undo()` / `redo()` ủy quyền.

## 8. Luật cờ đã cài (cho Report)

- Nước đi cơ bản của 6 quân (Vua, Hậu, Xe, Tượng, Mã, Tốt), ăn quân, quân đi dài bị cản.
- Tốt: đi 1 ô, đi 2 ô từ hàng xuất phát, ăn chéo.
- **Chiếu**: không được đi nước làm Vua mình bị chiếu (kể cả quân bị ghim), Vua không được đi vào ô bị chiếu.
- **Chiếu hết** và **hết nước đi không bị chiếu (stalemate = hòa)**.
- **Nhập thành** cả hai cánh; bị chặn khi: Vua hoặc Xe đã đi, có quân cản giữa Vua và Xe, Vua đang bị chiếu,
  Vua đi qua hoặc đến ô bị chiếu.
- **Bắt tốt qua đường** (chỉ ngay lượt sau khi đối phương đi Tốt 2 ô).
- **Phong cấp** thành Hậu / Xe / Tượng / Mã (mặc định Hậu), kể cả vừa ăn vừa phong.
- Hòa khi **stalemate** hoặc hai bên **đồng ý hòa**.
- Thua khi **đầu hàng** hoặc **hết giờ**.
- *Không cài* (ngoài phạm vi luật cơ bản): luật 50 nước, lặp thế 3 lần, hòa do không đủ quân.

## 8b. Bốn design pattern trong code

| Pattern | Vị trí |
|---|---|
| Factory | `model/PieceFactory.java` (dùng ở `Board.setupInitialPosition`, `Board.applyMove` khi phong cấp, `Piece.copy`) |
| Command | `logic/Command.java`, `MoveCommand.java`, `CommandManager.java`; `Game.makeMove/undo/redo` |
| Observer | `logic/GameObserver.java`; `Game.addObserver/notifyObservers`; `GameController implements GameObserver` |
| Strategy | `logic/BotStrategy.java`, `RandomBot.java`, `GreedyBot.java`; `GameMode.createBot`, `GameController` chỉ biết `BotStrategy` |

## 9. Cách chạy và kiểm chứng

- Chạy game: `mvn javafx:run` (cần JDK 21).
- `mvn test` chạy:
- `PerftTest`: đếm số thế cờ ở độ sâu 1–4 của 6 thế cờ chuẩn quốc tế, khớp 100% số liệu tham chiếu
  (đủ để tin sinh nước đi đúng cả nhập thành, bắt tốt qua đường, phong cấp, ghim quân).
- `CommandUndoTest`: sau mọi nước đi + Undo, thế cờ (kể cả quyền nhập thành, ô bắt tốt qua đường)
  trở về y hệt; Redo đưa về đúng thế sau nước đi.
