package top.kzre.negame.abstraction.util.progress;


import lombok.Getter;
import lombok.ToString;
import lombok.Value;

/**
 * 全局进度事件（聚合了所有任务进度的通知）。
 * 由加载调度器生成，推送给客户端用于展示加载界面。
 */
@Value
@Getter
@ToString
public class ProgressEvent {

    // ======================== getter（只读） ========================
    EventType type;
    /**
     * 当前总体进度 0.0 ~ 1.0，-1 表示未知
     */
    float progress;
    /**
     * 触发进度变化的任务 ID（UPDATED / TRACKED 时有效）
     */
    String taskId;
    /**
     * 可直接展示的描述文本
     */
    String message;
    /**
     * 异常对象，ERROR / FAILED 时可能携带
     */
    Throwable error;
    // 包级私有构造函数，供静态工厂方法使用
    ProgressEvent(EventType type, float progress, String taskId, String message, Throwable error) {
        this.type = type;
        this.progress = progress;
        this.taskId = taskId;
        this.message = message;
        this.error = error;
    }

    /**
     * 创建进度更新事件。
     *
     * @param taskId   当前正在执行的任务 ID
     * @param progress 全局总体进度 0.0 ~ 1.0（调度器计算得出）
     * @param message  进度描述，如 "已加载 30%"
     */
    public static ProgressEvent updated(String taskId, float progress, String message) {
        return new ProgressEvent(EventType.UPDATED, progress, taskId, message, null);
    }

    // ======================== 静态工厂方法 ========================

    /**
     * 创建全局完成事件。
     *
     * @param message 完成提示，如 "进入世界准备就绪"
     */
    public static ProgressEvent completed(String message) {
        return new ProgressEvent(EventType.COMPLETED, 1.0f, null, message, null);
    }

    /**
     * 创建全局完成事件（无额外消息）。
     */
    public static ProgressEvent completed() {
        return completed("全部完成");
    }

    /**
     * 创建全局失败事件（无异常对象）。
     *
     * @param message 失败描述
     */
    public static ProgressEvent failed(String message) {
        return new ProgressEvent(EventType.FAILED, -1f, null, message, null);
    }

    /**
     * 创建全局失败事件（携带异常）。
     *
     * @param message 失败描述
     * @param error   导致失败的异常
     */
    public static ProgressEvent failed(String message, Throwable error) {
        return new ProgressEvent(EventType.FAILED, -1f, null, message, error);
    }

    /**
     * 创建运行时错误事件（未捕获异常导致流程中断）。
     *
     * @param error 未捕获的异常
     */
    public static ProgressEvent error(Throwable error) {
        return new ProgressEvent(EventType.ERROR, -1f, null,
                error != null ? error.getMessage() : "未知错误", error);
    }

    /**
     * 创建运行时错误事件（自定义描述）。
     *
     * @param message 错误描述
     * @param error   异常对象
     */
    public static ProgressEvent error(String message, Throwable error) {
        return new ProgressEvent(EventType.ERROR, -1f, null, message, error);
    }

    /**
     * 创建非必需任务剔除事件（该任务失败但被跳过，不影响整体流程）。
     *
     * @param taskId  被剔除的任务 ID
     * @param message 剔除原因或提示
     */
    public static ProgressEvent tracked(String taskId, String message) {
        return new ProgressEvent(EventType.TRACKED, 1.0f, taskId, message, null);
    }

    public enum EventType {
        /**
         * 所有必需任务成功完成
         */
        COMPLETED,
        /**
         * 至少有一个必需任务失败，流程终止
         */
        FAILED,
        /**
         * 发生未捕获的运行时异常，流程中断
         */
        ERROR,
        /**
         * 某个任务的进度更新（携带全局进度百分比）
         */
        UPDATED,
        /**
         * 非必需任务失败，该任务被移除但不影响整体流程
         */
        TRACKED,
    }

}