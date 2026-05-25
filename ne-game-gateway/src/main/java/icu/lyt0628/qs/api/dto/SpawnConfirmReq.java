package icu.lyt0628.qs.api.dto;

/**
 * 客户端向服务器确认 Spawn 任务已经完成
 * Req 只是指明数据的方向而已
 *
 * @param entryId 被成功 Spawn 的实体Id
 */
public record SpawnConfirmReq(String entryId) {
}
