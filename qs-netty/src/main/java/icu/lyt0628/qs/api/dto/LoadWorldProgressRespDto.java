package icu.lyt0628.qs.api.dto;

/**
 * @param message  消息
 * @param progress 大世界加载进度， 取值范围为 0,1
 */
public record LoadWorldProgressRespDto(String message, float progress,
                                       LoadWorldState state) {

}
