package icu.lyt0628.qs.core.domain.agent;

import icu.lyt0628.qs.core.domain.GameEntity;
import icu.lyt0628.qs.core.domain.agent.sensor.AgentSensor;
import icu.lyt0628.qs.core.domain.agent.sensor.UnitSensor;
import icu.lyt0628.qs.core.domain.util.ClientHolder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import top.kzre.neframework.core.Entity;
import top.kzre.neframework.engine.GameWorld;
import top.kzre.neframework.engine.ObjectBehaviourBase;
import top.kzre.negame.world.component.GameWorldHolder;


@Component
@Scope("prototype")
public class GenericAgentBehaviour extends ObjectBehaviourBase implements GenericAgent {
    @Getter
    private final GenericAgentBrain brain = new GenericAgentBrainImpl();
    private GameWorld world;
    @Getter
    private GenericAgentContext context;

    @Getter
    @Setter
    private AgentSensor visionSensor;

    public GenericAgentBehaviour() {
        this.visionSensor = new UnitSensor();
    }


    @Override
    public void start() {
        ClientHolder clientHolder = getGameObject().requireComponent(ClientHolder.class);
        Entity client = clientHolder.getClient();
        GameWorldHolder worldHolder = client.requireComponent(GameWorldHolder.class);
        world = worldHolder.getWorld();
    }

    @Override
    public void update() {
        if (world == null) {
            return;
        }
        GameEntity[] enemies = visionSensor.detect();

        // 构建上下文
        context = new GenericAgentContextImpl(world.getDeltaTime(), enemies);
        // 决定行为
        GenericAgentAction action = brain.decide(context);

        // 执行行为
        action.update(context);
    }
}
