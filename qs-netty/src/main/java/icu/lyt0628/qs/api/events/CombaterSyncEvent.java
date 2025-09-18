package icu.lyt0628.qs.api.events;

import icu.lyt0628.qs.api.dto.CombaterSyncAckDto;
import icu.lyt0628.qs.api.dto.CombaterSyncEventDto;
import icu.lyt0628.qs.api.event_ack.GameEvent;
import icu.lyt0628.qs.api.event_ack.GameEventMessageConvertor;
import icu.lyt0628.qs.constant.MessagePaths;
import icu.lyt0628.qs.domain.combat.Combater;
import icu.lyt0628.qs.proto.GameReq;
import icu.lyt0628.qs.proto.GameResp;
import icu.lyt0628.qs.proto.msg.v1.SC_CombaterSync;
import lombok.Getter;

@Getter
public class CombaterSyncEvent implements GameEvent<CombaterSyncEventDto, CombaterSyncAckDto> {

    private final CombaterSyncEventDto data;

    private static final CombaterSyncEventMessageConvertor convertor = new CombaterSyncEventMessageConvertor();

    private CombaterSyncEvent(CombaterSyncEventDto data) {
        this.data = data;
    }

    public static CombaterSyncEvent create(String entityId, Combater combater){
        CombaterSyncEventDto data = new CombaterSyncEventDto();
        data.setEntityId(entityId);
        data.setHealth(combater.health());
        data.setMana(combater.mana());
        data.setAttackPower(combater.attackPower());
        data.setMagicPower(combater.magicPower());
        data.setDefence(combater.defence());
        data.setMagicDefence(combater.magicDefence());
        data.setMaxHealth(combater.maxHealth());
        data.setMaxMana(combater.maxMana());

        return new CombaterSyncEvent(data);
    }


    @Override
    public GameEventMessageConvertor<CombaterSyncEventDto, CombaterSyncAckDto> getConvertor() {
        return convertor;
    }


    @Override
    public String getPath() {
        return MessagePaths.SC_COMBATER_SYNC;
    }

    @Override
    public boolean hasResponse() {
        return false;
    }

    private static class CombaterSyncEventMessageConvertor implements GameEventMessageConvertor<CombaterSyncEventDto, CombaterSyncAckDto> {

        @Override
        public CombaterSyncAckDto convert(GameReq gameReq) {
            return new CombaterSyncAckDto();
        }

        @Override
        public GameResp.Builder convert(GameResp.Builder builder, CombaterSyncEventDto domain) {
            builder.setScCombaterSync(SC_CombaterSync.newBuilder()
                            .setEntityId(domain.getEntityId())
                            .setHealth(domain.getHealth())
                            .setMagicDefence(domain.getMana())
                            .setAttackPower(domain.getAttackPower())
                            .setMagicPower(domain.getMagicPower())
                            .setDefence(domain.getDefence())
                            .setMagicDefence(domain.getMagicDefence())
                            .setMaxHealth(domain.getMaxHealth())
                            .setMaxMana(domain.getMaxMana())
                    .build());
            return builder;
        }
    }
}
