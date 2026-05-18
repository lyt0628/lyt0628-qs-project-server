package top.kzre.neframework.envelope.protocol;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 自定义二进制信封，与 C# 端 {@code Kzre.Nefw.Net.EnveChannel.Envelope} 格式完全一致。
 * 固定头部 7 字节（大端），可选路由扩展。
 */

@Setter
@Getter
@ToString
public class Envelope {
    private int totalLength;    // 整个包长（2 字节，unsigned short 范围）
    private int messageType;    // 消息类型 ID（2 字节）
    private byte flags;         // 标志位，bit7=1 表示存在路由键
    private int sequence;       // 请求序列号（2 字节）
    private byte[] routeKey;    // 可选路由键（UTF-8 字节数组）
    private byte[] payload;     // 业务数据体

    public Envelope() {
    }

    /**
     * 快速构建请求/响应信封
     */
    public Envelope(int messageType, byte[] payload) {
        this.messageType = messageType;
        this.payload = payload;
        this.flags = 0;
        this.sequence = 0;
    }

    // Getters & Setters

    /**
     * 是否携带路由键。
     */
    public boolean hasRouteKey() {
        return (flags & 0x80) != 0;
    }


}