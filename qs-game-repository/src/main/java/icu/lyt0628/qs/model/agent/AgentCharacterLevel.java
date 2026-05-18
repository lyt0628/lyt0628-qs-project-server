package icu.lyt0628.qs.model.agent;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class AgentCharacterLevel {
    private String script;
    private Map<String, String> actions = new HashMap<>();

}
