package top.kzre.negame.abstraction.util.progress;

/**
 * 进度事件
 *
 * @param taskId   进度项id
 * @param message  进度消息，或异常消息
 * @param progress 进度 0-1
 * @param failed   是否失败
 */
public record TaskProgress(
        String taskId,
        String message,
        float progress,
        boolean failed
) {
}
