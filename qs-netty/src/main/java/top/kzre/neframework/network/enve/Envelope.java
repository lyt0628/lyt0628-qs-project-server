package top.kzre.neframework.network.enve;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 自定义二进制信封，替代 Proto 的 Envelope。
 * 固定头部 7 字节，大端字节序。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Envelope {
    private int totalLength;      // 整个包长（2 字节，实际范围 0-65535）
    private int messageType;      // 消息类型 ID
    private byte flags;           // bit7=1 表示存在路由键
    private int sequence;         // 请求序列号
    private byte[] routeKey;      // 可选路由键
    private byte[] payload;       // 业务数据体


    public boolean hasRouteKey() {
        return (flags & 0x80) != 0;
    }

}