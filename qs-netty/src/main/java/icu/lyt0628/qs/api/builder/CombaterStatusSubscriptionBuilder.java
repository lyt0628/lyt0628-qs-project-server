package icu.lyt0628.qs.api.builder;

import icu.lyt0628.qs.api.dto.CombaterStatusReqDto;
import icu.lyt0628.qs.api.dto.CombaterStatusRespDto;
import icu.lyt0628.qs.constant.MessagePaths;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.proto.msg.v1.CombaterStatusSync;
import lombok.Setter;
import org.apache.logging.log4j.util.Strings;
import org.springframework.stereotype.Component;

/**
 * 战斗者状态同步流
 */
@Component
@Setter
public class CombaterStatusSubscriptionBuilder
    extends AbstractSubscriptionBuilder<CombaterStatusReqDto, CombaterStatusRespDto>{

    /**
     * 战斗者的实体id
     */
    private String entityId;

    @Override
    protected String doBuildPath(String parentPath) {
        if(Strings.isBlank(entityId)){
            throw new IllegalArgumentException("entityRid cannot be blank");
        }
        return MessagePaths.MESSAGE_COMBATER_STATUS_PREFIX + "." + entityId;
    }

    @Override
    protected CombaterStatusReqDto extractReq(GameReq domain) {
        /// 我们让客户端完成准备后向服务器发一声 Hello 作为客户端实体组件准备好的信号
        return new CombaterStatusReqDto();
    }

    @Override
    protected GameResp.Builder doBuildResp(GameResp.Builder builder, CombaterStatusRespDto domain) {
        builder.setCombaterStatusSync(CombaterStatusSync.newBuilder()
                        .setHealth(domain.health())
                        .setMana(domain.mana())
                        .setAttackPower(domain.attackPower())
                        .setMagicPower(domain.magicPower())
                        .setDefence(domain.defence())
                        .setMagicDefence(domain.magicDefence())
                        .setMaxHealth(domain.maxHealth())
                        .setMaxMana(domain.maxMana())
                .build());
        return builder;
    }
}
