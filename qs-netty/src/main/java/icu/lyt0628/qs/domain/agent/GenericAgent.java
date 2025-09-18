package icu.lyt0628.qs.domain.agent;

import icu.lyt0628.qs.client.util.ClientWorldHolder;
import icu.lyt0628.qs.common.ecs.Entity;
import icu.lyt0628.qs.core.world.GameWorld;
import icu.lyt0628.qs.core.world.components.ObjectBehaviourBase;
import icu.lyt0628.qs.domain.GameEntity;
import icu.lyt0628.qs.domain.agent.sensor.AgentSensor;
import icu.lyt0628.qs.domain.agent.sensor.UnitSensor;
import icu.lyt0628.qs.domain.util.ClientHolder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class GenericAgent extends ObjectBehaviourBase
    implements Agent {
    @Getter
    private final AgentBrain brain = new AgentBrainImpl();
    private GameWorld world;
    @Getter
    private AgentContext context;

    @Getter
    @Setter
    private AgentSensor visionSensor;

    public GenericAgent() {
        this.visionSensor = new UnitSensor();
    }


    @Override
    public void start() {
        ClientHolder clientHolder = getGameObject().getComponent(ClientHolder.class);
        Entity client = clientHolder.getClient();
        ClientWorldHolder worldHolder = client.getComponent(ClientWorldHolder.class);
        world = worldHolder.getWorld();
    }

    @Override
    public void update() {
        if(world == null){
            return;
        }
        GameEntity[] enemies = visionSensor.detect();

        // 构建上下文
        context = new AgentContextImpl(world.getDeltaTime(), enemies);
        // 决定行为
        AgentAction action = brain.decide(context);

        // 执行行为
        action.update(context);
    }
}
