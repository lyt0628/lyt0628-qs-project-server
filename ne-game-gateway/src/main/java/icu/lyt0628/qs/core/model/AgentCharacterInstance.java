package icu.lyt0628.qs.core.model;

import java.util.Map;

/**
 * 聚合的模型类带后置Instance
 *
 * @param characterId
 * @param level
 * @param script
 * @param actions
 */
public record AgentCharacterInstance(
        String characterId,
        int level,
        String script,
        Map<String, String> actions
) {
}
