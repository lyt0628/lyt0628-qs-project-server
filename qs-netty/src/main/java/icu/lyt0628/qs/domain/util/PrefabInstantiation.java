package icu.lyt0628.qs.domain.util;


import icu.lyt0628.image.Image;
import icu.lyt0628.physics.api.math.QuaternionImpl;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.qs.core.Mesh;
import icu.lyt0628.qs.core.resource_manager.ResourceManager;
import icu.lyt0628.qs.core.world.GameWorld;
import icu.lyt0628.qs.core.world.components.GameObject;
import icu.lyt0628.qs.core.world.components.KinematicCharacterController;
import icu.lyt0628.qs.core.world.components.MeshCollider;
import icu.lyt0628.qs.core.world.terrain.model.HeightMapImpl;
import icu.lyt0628.qs.core.world.terrain.model.TerrainDataImpl;
import icu.lyt0628.qs.domain.PickableItem;
import icu.lyt0628.qs.domain.agent.GenericAgent;
import icu.lyt0628.qs.domain.agent.controller.SamuraiAgentController;
import icu.lyt0628.qs.domain.combat.CombaterHolderBehaviour;
import icu.lyt0628.qs.domain.combat.CombaterImpl;
import icu.lyt0628.qs.jfbx.FBXFile;
import icu.lyt0628.qs.model.prefab.*;
import icu.lyt0628.qs.model.util.Pair;
import icu.lyt0628.qs.util.ModelUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * 实例化预制体的工具类
 */
@Slf4j
@Component
public class PrefabInstantiation {
    private final ApplicationContext applicationContext;
    private final ResourceManager resourceManager;


    public PrefabInstantiation(ApplicationContext applicationContext, ResourceManager resourceManager) {
        this.applicationContext = applicationContext;
        this.resourceManager = resourceManager;
    }


    /**
     * 实例化预制体
     */
    public Mono<GameObject> instantiate(Prefab prefab, GameWorld world){
        return Mono.defer(()->{
            GameObject go = world.createGameObject();
            return applyPrefab(go, prefab)
                    .thenMany(Flux.fromIterable(prefab.getChildren())
                            .map(childPrefab->Pair.of(childPrefab, go)))
                    .expand(pair ->{
                        GameObject parentGo = pair.getSecond();

                        Prefab childPrefab = pair.getFirst();
                        GameObject childGo = world.createGameObject();

                        childGo.getTransform().setParent(parentGo.getTransform());
                        return applyPrefab(childGo, childPrefab)
                                .thenMany(Flux.fromIterable(childPrefab.getChildren())
                                        .map(grandChildPrefab->Pair.of(grandChildPrefab, go)));
                    })
                    .then(Mono.just(go));

        });
    }


    private Mono<GameObject> applyPrefab(GameObject go, Prefab prefab) {

        // TODO 预制体层级，递归下降处理
        return Flux.fromIterable(prefab.getComponents())
                .flatMap(behaviourModel -> {
                    // 应用组件
                    switch (behaviourModel.getType()) {
                        case TRANSFORM -> { // 变换组件
                            // 放弃使用变换组件， 相比变换组件预制体，优先使用实体的变换信息
//                            Transform t = (Transform) behaviourModel;
//                            handleTransform(go, t);
                        }
                        case CAPSULE_COLLIDER -> { // 胶囊体碰撞体组件
                            CapsuleCollider c = (CapsuleCollider) behaviourModel;
                            handleCapsuleCollider(go, c);
                        }
                        // 加载原始的 fbxFile, TODO 我们关注两个信息,对象层级和网格
                        // 对于玩家角色,我们只关心对象层级,用于做动画
                        // 对于场景物体我们关心网格,用来构建碰撞体
                        case MESH_HOLDER -> {
                            MeshHolder meshHolder = (MeshHolder) behaviourModel;
                            String modelName = meshHolder.getModelName();
                            boolean nodeOnly = meshHolder.isNodeOnly();
                            resourceManager.load(meshHolder.getMeshKey(), FBXFile.class)
                                    .doOnNext(fbxFile -> {
                                        // 解析fbx文件, 加载层级和网格 TODO 这样就实现了真正的不穿模了, 动画放后面, 先去做业务,ui和内容,内容全部放到lua脚本实现
                                        Mesh mesh = new Mesh();


                                    });
                        }
                        // TODO MeshModel, 考虑多种存储方案，文件系统，OSS，数据库的 BSON
                        case MESH_COLLIDER -> {
                            MeshCollider c = applicationContext.getBean(MeshCollider.class);
                            go.addComponent(c);
                        }
                        case MOVE_SYNCHRONIZER ->{ // 移动同步组件
                            MoveSyncSender moveSyncSender = applicationContext.getBean(MoveSyncSender.class);
                            go.addComponent(moveSyncSender);
                        }
                        case SAMURAI_AGENT_CONTROLLER -> {
                            SamuraiAgentController agentController = applicationContext.getBean(SamuraiAgentController.class);
                            go.addComponent(agentController);
                        }
                        case KINEMATIC_CHARACTER_CONTROLLER -> {
                            KinematicCharacterController kinematicCharacterController = applicationContext.getBean(KinematicCharacterController.class);
                            go.addComponent(kinematicCharacterController);
                        }
                        case COMBATER -> {
                            Combater c = (Combater) behaviourModel;
                            handleCombater(go, c);
                        }
                        case GENERIC_AGENT -> {
                            GenericAgent agent = new GenericAgent();
                            go.addComponent(agent);
                        }
                        case PICKABLE_ITEM -> {
                            icu.lyt0628.qs.model.prefab.PickableItem item = (icu.lyt0628.qs.model.prefab.PickableItem) behaviourModel;
                            PickableItem pickableItem = new PickableItem(item.getItemId(), item.getItemType());
                            go.addComponent(pickableItem);
                        }
                        case TERRAIN -> {
                            Terrain terrain = (Terrain) behaviourModel;

                            return resourceManager.load(terrain.getHeightMap(), Image.class)
                                    .doOnNext(image->{
                                        float[] mapData = new float[image.pixels().length];
                                        for (int i = 0; i < image.pixels().length; i++) {
                                            mapData[i] = image.pixels()[i].r(); // 每个通道都一样，任意取一个就好
                                        }

                                        HeightMapImpl heightMap = new HeightMapImpl(image.width(), mapData);
                                        TerrainDataImpl terrainData = new TerrainDataImpl(heightMap, terrain.getTerrainWidth(), terrain.getTerrainLength(), terrain.getTerrainHeight(), terrain.getMeshResolution());

                                        icu.lyt0628.qs.core.world.terrain.Terrain terrainComp = applicationContext.getBean(icu.lyt0628.qs.core.world.terrain.Terrain.class);
                                        terrainComp.setTerrainData(terrainData);
                                        go.addComponent(terrainComp);

                                    });

                        }
                        case null, default -> {
                            log.error("unknown component");
                        }
                    }


                    return Mono.empty();
                })
                .then(Mono.just(go));
    }

    private void handleCombater(GameObject go, Combater c) {
        CombaterHolderBehaviour combaterHolder = applicationContext.getBean(CombaterHolderBehaviour.class);
        combaterHolder.setCombater(new CombaterImpl(c.getHealth(), c.getMana(), c.getAttackPower(), c.getMagicPower(),
                c.getDefence(), c.getMagicDefence(),
                c.getHealth(), c.getMana()));
        go.addComponent(combaterHolder);
    }

    private void handleCapsuleCollider(GameObject go, CapsuleCollider c) {
        var capsuleCollider = applicationContext.getBean(icu.lyt0628.qs.core.world.components.CapsuleCollider.class);
        capsuleCollider.setHeight(c.getHeight());
        capsuleCollider.setRadius(c.getRadius());
        capsuleCollider.setCenter(ModelUtils.convert(c.getCenter()));
        go.addComponent(capsuleCollider);
    }


//    private static void handleTransform(GameObject go, Transform t) {
//        icu.lyt0628.qs.core.world.components.Transform trans = go.getTransform();
//        if(t.getPosition() != null){
//            trans.setLocalPosition(ModelUtils.convert(t.getPosition()));
//        }
//        if(t.getRotation() != null){
//            // transform 模型类上的 位置和旋转都是本地坐标
//            Vector3 euler = ModelUtils.convert(t.getRotation());
//            trans.setLocalRotation(QuaternionImpl.euler(euler));
//        }
//
//    }
}
