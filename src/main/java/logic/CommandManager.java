package logic;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * Invoker của Command pattern: giữ hai ngăn xếp Undo / Redo.
 */
public class CommandManager {
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    /** Thực hiện lệnh mới; lệnh mới làm mất các lệnh Redo cũ. */
    public void execute(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear();
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /** Hoàn tác lệnh gần nhất. Trả về false nếu không có gì để hoàn tác. */
    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        Command c = undoStack.pop();
        c.undo();
        redoStack.push(c);
        return true;
    }

    /** Làm lại lệnh vừa hoàn tác. Trả về false nếu không có gì để làm lại. */
    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        Command c = redoStack.pop();
        c.execute();
        undoStack.push(c);
        return true;
    }

    /** Các lệnh đã thực hiện, theo thứ tự từ cũ đến mới. */
    public List<Command> getExecuted() {
        List<Command> list = new ArrayList<>(undoStack);
        Collections.reverse(list);
        return list;
    }

    /** Các lệnh đã bị hoàn tác (có thể Redo), theo thứ tự sẽ được làm lại. */
    public List<Command> getUndone() {
        return new ArrayList<>(redoStack);
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }
}
