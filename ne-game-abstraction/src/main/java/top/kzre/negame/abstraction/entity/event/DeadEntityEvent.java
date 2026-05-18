package top.kzre.negame.abstraction.entity.event;

import lombok.Value;

/**
 * 死亡实体消息，死亡的实体将在清空前不生成
 */
public record DeadEntityEvent(String[] deadEntities) {
}
