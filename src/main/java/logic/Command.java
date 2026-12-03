package logic;

/**
 * Command pattern: đóng gói một hành động có thể hoàn tác (Undo) và làm lại (Redo).
 */
public interface Command {
    /** Thực hiện hành động. */
    void execute();

    /** Hoàn tác hành động, đưa trạng thái về đúng như trước khi {@link #execute()}. */
    void undo();
}
