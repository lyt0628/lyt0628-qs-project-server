package top.kzre.negame.net.character;

import icu.lyt0628.qs.core.client.ChannelRequestSenderHolder;
import icu.lyt0628.qs.proto.model.character.v2.DeadReason;
import icu.lyt0628.qs.proto.msg.character.v2.CharacterDieEvent;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.network.ChannelRequestSender;
import top.kzre.neframework.network.DefaultRequest;
import top.kzre.negame.abstraction.character.DeadEventBus;
import top.kzre.negame.abstraction.character.event.DeadEvent;

@Service
public class DeadEventSender {
    public static final String DEAD_EVENT_PATH = "character/dead_event";

    private final DeadEventBus deadEventBus;
    private final DefaultRequest<CharacterDieEvent> request = new DefaultRequest<>(DEAD_EVENT_PATH, false);

    public DeadEventSender(DeadEventBus deadEventBus) {
        this.deadEventBus = deadEventBus;
    }

    @PostConstruct
    public void init() {
        deadEventBus.deadEvents().subscribe(deadEventContextEvent -> {
            Entity client = deadEventContextEvent.getContext();
            DeadEvent event = deadEventContextEvent.getEvent();

            // 从实体获取网络发送器
            ChannelRequestSender sender = client.requireComponent(ChannelRequestSenderHolder.class).getSender();
            // 构建 Protobuf 消息并赋值给请求
            request.setData(buildProtoEvent(event));
            sender.request(request).subscribe();        // 发送（同步完成）
        });
    }

    private CharacterDieEvent buildProtoEvent(DeadEvent deadEvent) {
        return CharacterDieEvent.newBuilder()
                .setEntityId(deadEvent.entityId())
                .setSourceEntityId(deadEvent.sourceId())
                .setReason(toProtoReason(deadEvent.reason()))
                .build();
    }

    private DeadReason toProtoReason(icu.lyt0628.negame.core.character.DeadReason reason) {
        return switch (reason) {
            case KILLED -> DeadReason.DEAD_REASON_KILLED;
            case FALL -> DeadReason.DEAD_REASON_FALL;
        };
    }
}