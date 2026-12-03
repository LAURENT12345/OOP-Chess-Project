package view;

import controller.GameController;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import model.Move;
import model.Piece;
import model.Position;

/**
 * Vẽ bàn cờ 8x8 và quân cờ bằng Canvas, đồng thời chuyển click chuột thành {@link Position}
 * để gửi cho {@link GameController}.
 * <p>
 * Hiệu ứng: ô được chọn, nước đi vừa rồi, chấm gợi ý nước hợp lệ (vòng tròn nếu là nước ăn quân),
 * Vua đang bị chiếu phát sáng đỏ.
 */
public class BoardPanel extends Pane {
    private final GameController controller;
    private final Canvas canvas = new Canvas();

    public BoardPanel(GameController controller) {
        this.controller = controller;
        getChildren().add(canvas);
        setMinSize(320, 320);
        canvas.setOnMouseClicked(e -> {
            Position pos = toPosition(e.getX(), e.getY());
            if (pos != null) {
                controller.onSquareClicked(pos);
            }
        });
    }

    @Override
    protected void layoutChildren() {
        double size = Math.floor(Math.min(getWidth(), getHeight()));
        canvas.setWidth(size);
        canvas.setHeight(size);
        canvas.relocate((getWidth() - size) / 2, (getHeight() - size) / 2);
        redraw();
    }

    @Override
    protected double computePrefWidth(double height) {
        return 640;
    }

    @Override
    protected double computePrefHeight(double width) {
        return 640;
    }

    /** Ô ứng với toạ độ pixel trong canvas, hoặc null nếu nằm ngoài bàn. */
    private Position toPosition(double x, double y) {
        double square = canvas.getWidth() / Position.SIZE;
        if (square <= 0) {
            return null;
        }
        int col = (int) (x / square);
        int row = (int) (y / square);
        if (!Position.isInside(row, col)) {
            return null;
        }
        return controller.isFlipped()
                ? new Position(Position.SIZE - 1 - row, Position.SIZE - 1 - col)
                : new Position(row, col);
    }

    /** Vẽ lại toàn bộ bàn cờ theo trạng thái hiện tại của controller. */
    public void redraw() {
        if (controller.getGame() == null || canvas.getWidth() <= 0) {
            return;
        }
        GraphicsContext g = canvas.getGraphicsContext2D();
        double sq = canvas.getWidth() / Position.SIZE;
        boolean flipped = controller.isFlipped();
        Move last = controller.getGame().getLastMove();
        Position checkedKing = controller.getGame().getCheckedKingPosition();

        g.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        for (int r = 0; r < Position.SIZE; r++) {
            for (int c = 0; c < Position.SIZE; c++) {
                Position pos = new Position(r, c);
                int dr = flipped ? Position.SIZE - 1 - r : r;
                int dc = flipped ? Position.SIZE - 1 - c : c;
                double x = dc * sq;
                double y = dr * sq;
                boolean light = (r + c) % 2 == 0;

                g.setFill(light ? Theme.LIGHT_SQUARE : Theme.DARK_SQUARE);
                g.fillRect(x, y, sq, sq);

                if (last != null && (pos.equals(last.getFrom()) || pos.equals(last.getTo()))) {
                    g.setFill(Theme.LAST_MOVE);
                    g.fillRect(x, y, sq, sq);
                }
                if (pos.equals(controller.getSelected())) {
                    g.setFill(Theme.SELECTED);
                    g.fillRect(x, y, sq, sq);
                }
                if (pos.equals(checkedKing)) {
                    drawCheckGlow(g, x, y, sq);
                }
                drawCoordinates(g, r, c, dr, dc, x, y, sq, light);

                Piece piece = controller.getGame().getBoard().getPiece(pos);
                if (piece != null) {
                    drawPiece(g, piece, x, y, sq);
                }
                drawMoveHint(g, pos, piece != null, x, y, sq);
            }
        }
    }

    private void drawCheckGlow(GraphicsContext g, double x, double y, double sq) {
        RadialGradient glow = new RadialGradient(0, 0, x + sq / 2, y + sq / 2, sq * 0.62, false,
                CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#FF2A2A", 0.95)),
                new Stop(0.55, Color.web("#E02020", 0.55)),
                new Stop(1.0, Color.web("#E02020", 0.0)));
        g.setFill(glow);
        g.fillRect(x, y, sq, sq);
    }

    /** Chữ cái cột ở hàng dưới cùng và số hàng ở cột trái cùng (theo hướng nhìn của người chơi). */
    private void drawCoordinates(GraphicsContext g, int r, int c, int dr, int dc,
                                 double x, double y, double sq, boolean light) {
        g.setFont(Font.font(null, FontWeight.BOLD, sq * 0.17));
        g.setFill(light ? Theme.COORD_ON_LIGHT : Theme.COORD_ON_DARK);
        g.setTextBaseline(VPos.TOP);
        if (dc == 0) {
            g.setTextAlign(TextAlignment.LEFT);
            g.fillText(String.valueOf(Position.SIZE - r), x + sq * 0.06, y + sq * 0.04);
        }
        if (dr == Position.SIZE - 1) {
            g.setTextAlign(TextAlignment.RIGHT);
            g.setTextBaseline(VPos.BOTTOM);
            g.fillText(String.valueOf((char) ('a' + c)), x + sq * 0.94, y + sq * 0.97);
        }
    }

    private void drawPiece(GraphicsContext g, Piece piece, double x, double y, double sq) {
        boolean white = piece.getColor() == model.Color.WHITE;
        g.setFont(Theme.pieceFont(sq * 0.80));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        double cx = x + sq / 2;
        double cy = y + sq / 2 + sq * 0.04;
        String glyph = Theme.glyph(piece.getType());

        g.setStroke(white ? Theme.WHITE_PIECE_STROKE : Theme.BLACK_PIECE_STROKE);
        g.setLineWidth(Math.max(1.5, sq * 0.045));
        g.strokeText(glyph, cx, cy);
        g.setFill(white ? Theme.WHITE_PIECE_FILL : Theme.BLACK_PIECE_FILL);
        g.fillText(glyph, cx, cy);
    }

    /** Chấm nhỏ trên ô trống, vòng tròn quanh quân bị ăn, cho các ô đích của quân đang chọn. */
    private void drawMoveHint(GraphicsContext g, Position pos, boolean occupied, double x, double y, double sq) {
        boolean target = false;
        boolean capture = false;
        for (Move m : controller.getSelectedMoves()) {
            if (m.getTo().equals(pos)) {
                target = true;
                capture = m.isCapture();
                break;
            }
        }
        if (!target) {
            return;
        }
        g.setFill(Theme.MOVE_HINT);
        g.setStroke(Theme.MOVE_HINT);
        if (capture || occupied) {
            g.setLineWidth(sq * 0.09);
            g.strokeOval(x + sq * 0.07, y + sq * 0.07, sq * 0.86, sq * 0.86);
        } else {
            double d = sq * 0.30;
            g.fillOval(x + (sq - d) / 2, y + (sq - d) / 2, d, d);
        }
    }
}
