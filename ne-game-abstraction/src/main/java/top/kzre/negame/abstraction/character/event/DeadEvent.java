package top.kzre.negame.abstraction.character.event;

import icu.lyt0628.negame.core.character.DeadReason;
import lombok.Value;

/**
 * 死亡事件，当死亡被确实检测时候发送
 */
public record DeadEvent(
        String entityId,
        String sourceId,
        DeadReason reason
) {
}
