# Danh sách unit test (Task 13)

> Các kịch bản này đã được cài đặt trong `src/test/java/logic/` (`FoolsMateTest`, `StalemateTest`, `CastlingTest`, `EnPassantTest`, `PromotionTest`, `KingSafetyTest`). Tài liệu giữ lại để đối chiếu.

Đặt trong `src/test/java/logic/` (JUnit 5, `mvn test`). Mọi kịch bản dưới đây **Nhân đã chạy thử và đều đúng**
với engine hiện tại; Trình chỉ cần chuyển thành `assert...`.

Hai cách dựng thế cờ:
- Đi từ đầu ván: `game.makeMove("f2f3")` (ô đi + ô đến, thêm chữ thường khi phong cấp: `"e7e8q"`). Trả `true` nếu đi được.
- Dựng thẳng thế cờ: `Game.fromFen("...")` (FEN có chữ hoa = Trắng, chữ thường = Đen; `w`/`b` là bên đi trước).
- Nhắc: `new Position(...)` hoặc `Position.fromAlgebraic("e2")`; nước hợp lệ của một ô: `game.getLegalMoves(pos)`.

## 1. Fool's mate (chiếu hết nhanh nhất)

Từ ván mới đi: `f2f3`, `e7e5`, `g2g4`, `d8h4`.
- Cả 4 nước đều `makeMove == true`.
- `getStatus() == CHECKMATE`, `getWinner() == BLACK`, `getTurn() == WHITE`.
- `getCheckedKingPosition()` bằng `e1`.
- Đi tiếp `a2a3` → `false`.

## 2. Stalemate (hòa do hết nước đi)

- FEN `7k/5Q2/6K1/8/8/8/8/8 b - - 0 1` → `getStatus() == STALEMATE`, `getWinner() == null`.
- Dạng đi từ thế `7k/8/5Q2/6K1/8/8/8/8 w - - 0 1`: đi `f6f7` → `getStatus() == STALEMATE`.

## 3. Nhập thành bị chặn

Viết helper `canCastle(game, "e1", "g1")` = trong `getLegalMoves(e1)` có `Move` mà `isCastling()` và `getTo()` là ô đó.

| Thế cờ (FEN) | Kỳ vọng |
|---|---|
| `r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1` | **được** cả `e1→g1` và `e1→c1`; sau `makeMove("e1g1")`: Vua ở `g1`, Xe ở `f1`, `h1` trống |
| `4k3/8/8/8/8/8/8/R3KB1R w KQ - 0 1` (Tượng ở f1) | `e1→g1` bị chặn; `e1→c1` vẫn được |
| `4r1k1/8/8/8/8/8/8/R3K2R w KQ - 0 1` (Vua đang bị chiếu bởi xe e8) | cả hai cánh bị chặn, `getStatus() == CHECK` |
| `5r1k/8/8/8/8/8/8/R3K2R w KQ - 0 1` (xe f8 canh f1) | `e1→g1` bị chặn (đi qua ô bị chiếu); `e1→c1` được |
| `6rk/8/8/8/8/8/8/R3K2R w KQ - 0 1` (xe g8 canh g1) | `e1→g1` bị chặn (đến ô bị chiếu); `e1→c1` được |
| `1r5k/8/8/8/8/8/8/R3K2R w KQ - 0 1` (xe b8 canh b1) | `e1→c1` **vẫn được** (chỉ Xe đi qua b1, Vua không) |
| từ `r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1` đi `e1e2, a8a7, e2e1, a7a8` | Vua đã từng đi → cả hai cánh bị chặn |
| từ thế như trên đi `h1g1, a8a7, g1h1, a7a8` | Xe h1 đã từng đi → `e1→g1` bị chặn, `e1→c1` được |

## 4. Bắt tốt qua đường

- Từ ván mới: `e2e4, a7a6, e4e5, d7d5`, rồi `makeMove("e5d6")` → `true`;
  `d5` và `e5` trống, `d6` là Tốt (`PieceType.PAWN`).
- Hết hiệu lực: `e2e4, a7a6, e4e5, d7d5, h2h3, h7h6`, rồi `makeMove("e5d6")` → `false`.
- Undo sau bắt tốt qua đường: `d5` và `e5` lại có Tốt.

## 5. Phong cấp

FEN `8/P6k/8/8/8/8/7K/8 w - - 0 1`:
- `isPromotionMove(a7, a8) == true`; có đúng 4 nước phong (`getLegalMoves(a7)` lọc `isPromotion()`).
- `makeMove(a7, a8, PieceType.KNIGHT)` → ô `a8` là `KNIGHT`; `Undo` → `a7` lại là `PAWN`.
- `makeMove(a7, a8, null)` → mặc định `QUEEN`; `getMoveHistory().get(0).toString()` là `"a7-a8=Q"`.
- Vừa ăn vừa phong: FEN `1n5k/P7/8/8/8/8/7K/8 w - - 0 1`, `makeMove("a7b8r")` → ô `b8` là `ROOK`.

## 6. Nước làm Vua bị chiếu

- Quân bị ghim: FEN `4r1k1/8/8/8/8/8/4B3/4K3 w - - 0 1` → `getLegalMoves(e2)` rỗng; `makeMove("e2d3")` → `false`.
- Vua đi vào ô bị chiếu: FEN `7k/8/8/8/8/8/r7/4K3 w - - 0 1` → nước của Vua e1 chỉ là `e1-d1`, `e1-f1`
  (so `toString()`); `makeMove("e1e2")` → `false`.
- Vua ăn quân không được bảo vệ đang chiếu mình: FEN `4k3/8/8/8/8/8/4q3/4K3 w - - 0 1` →
  `getStatus() == CHECK`, `makeMove("e1e2") == true`.

## 7. Tùy chọn thêm (nếu còn thời gian)

- Đầu hàng: `game.resign(WHITE)` → `RESIGNED`, `getWinner() == BLACK`, sau đó `makeMove("e2e4")` → `false`.
- Hết giờ: `game.timeout(BLACK)` → `TIMEOUT`, `getWinner() == WHITE`.
- Hòa thuận: `game.agreeDraw()` → `DRAW`, `getWinner() == null`.
- Nước sai bị từ chối: `e2e5`, `e7e5` (sai lượt), `"zz"` → `false`; ván mới có 20 nước hợp lệ.
- `Position`: `fromAlgebraic("e2")` ↔ `(6, 4)`, `toAlgebraic`, `equals/hashCode`, `isValid`.
