package icu.lyt0628.qs.model.player;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Map;

/**
 * 玩家在商人的购买记录
 * 用于跟踪每个商品已购买次数，实现限购。
 */
@Document
@Data
public class PlayerMerchantState {
    @Id
    private String id;

    /**
     * 玩家ID
     */

    private String playerId;

    /**
     * 商人角色ID (挂载Merchant组件的实体ID)
     */
    private String merchantId;

    /**
     * 商品购买次数映射
     * key: itemClassId, value: 已购买次数
     */

    private Map<String, Integer> purchaseCounts;
}