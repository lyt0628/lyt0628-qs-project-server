package icu.lyt0628.qs.core.domain.util;


import icu.lyt0628.negame.core.combat.CombatDataModel;
import icu.lyt0628.physics.api.TransformImpl;
import icu.lyt0628.physics.api.collision.shape.MeshModel;
import icu.lyt0628.physics.api.collision.shape.MeshModelImpl;
import icu.lyt0628.physics.api.math.Matrix4x4;
import icu.lyt0628.physics.api.math.Quaternion;
import icu.lyt0628.physics.api.math.Vector3;
import icu.lyt0628.qs.core.domain.PickableItem;
import icu.lyt0628.qs.core.domain.agent.GenericAgentBehaviour;
import icu.lyt0628.qs.core.domain.combat.CombaterBehaviour;
import icu.lyt0628.qs.jfbx.FBXDataType;
import icu.lyt0628.qs.jfbx.FBXFile;
import icu.lyt0628.qs.jfbx.FBXNode;
import icu.lyt0628.qs.jfbx.FBXProperty;
import icu.lyt0628.qs.model.prefab.*;
import icu.lyt0628.qs.model.prefab.CapsuleCollider;
import icu.lyt0628.qs.model.prefab.MeshHolder;
import icu.lyt0628.qs.model.prefab.Terrain;
import icu.lyt0628.qs.model.util.Pair;
import icu.lyt0628.qs.util.ModelUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import top.kzre.neframework.engine.*;
import top.kzre.neframework.engine.MeshCollider;
import top.kzre.neframework.engine.Transform;
import top.kzre.neframework.resource.ResourceManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * 实例化预制体的工具类
 */
@Slf4j
@Component
public class PrefabUtils {
    private final ApplicationContext applicationContext;

    public PrefabUtils(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    /**
     * 从模型中获取的层次中间无法运用预制体
     * 1. 把层次导数数据库，记录引用具体模型位置
     * 2. 记录的层次往mesh加载后的内部添加组件（对）
     *
     * @param go
     * @param meshHolder
     */
    private static Mono<Void> handleMeshHolder(GameObject go, MeshHolder meshHolder) {
//        boolean nodeOnly = meshHolder.isNodeOnly(); // 只加载节点，不加载网格
        return ResourceManager.load(meshHolder.getKey(), FBXFile.class)
                .doOnNext(fbxFile -> {
                    // 解析fbx文件, 加载层级和网格 TODO 这样就实现了真正的不穿模了, 动画放后面, 先去做业务,ui和内容,内容全部放到lua脚本实现
                    doHandleMeshHolder(fbxFile, go);
                }).then();
    }

    /// FBX 文件
    private static void doHandleMeshHolder(FBXFile fbxFile, GameObject rootGameObject) {
        GameWorld world = rootGameObject.getWorld();
        Matrix4x4 axisConversionMatrix = getAxisConversionMatrix(fbxFile);
        // 可选：打印坐标轴信息
        System.out.println("Axis conversion quaternion: " + axisConversionMatrix);


        // 获取 Objects 和 Connections 节点
        FBXNode objectsNode = fbxFile.getRootNode().getChildByName("Objects");
        FBXNode connectionsNode = fbxFile.getRootNode().getChildByName("Connections");

        // 1. 收集所有 Model 节点及其属性
        List<FBXNode> modelNodes = objectsNode.getChildrenByName("Model");
        Map<Long, FBXNode> modelIdToNode = new HashMap<>();
        Map<Long, String> modelIdToName = new HashMap<>();
        Map<Long, TransformImpl> modelIdToTransform = new HashMap<>();

        for (FBXNode modelNode : modelNodes) {
            if (modelNode.getPropertyCount() >= 2) {
                long id = (Long) modelNode.getProperties().get(0).getData();
                String nameWithPrefix = (String) modelNode.getProperties().get(1).getData();
                String name = nameWithPrefix.contains("::") ?
                        nameWithPrefix.substring(nameWithPrefix.indexOf("::") + 2) : nameWithPrefix;

                modelIdToNode.put(id, modelNode);
                modelIdToName.put(id, name);

                // 提取原始变换（extractTransformFromModel 已做 cm→m 单位转换）
                TransformImpl transform = extractTransformFromModel(modelNode);

                // ----- 坐标系转换：FBX 坐标系 → Unity 坐标系 -----
                Vector3 pos = transform.getPosition();
                Quaternion rot = transform.getRotation();
                Vector3 scale = transform.getScale();

                // 位置旋转
                pos = axisConversionMatrix.transform(pos);
                // 旋转相似变换：R * q * R^{-1}
                var axisConversionQuat = axisConversionMatrix.toQuaternion();
                rot = axisConversionQuat.mul(rot).mul(axisConversionQuat.conjugate());
                // 缩放向量旋转
                scale = axisConversionQuat.rotate(scale);

                transform = new TransformImpl(pos, rot, scale);
                // ----------------------------------------------

                modelIdToTransform.put(id, transform);
            }
        }

        // 2. 解析父子关系（Connections）
        Map<Long, List<Long>> parentToChildren = new HashMap<>();
        if (connectionsNode != null) {
            for (FBXNode connection : connectionsNode.getChildren()) {
                if (connection.getName().equals("C") && connection.getPropertyCount() >= 3) {
                    String childRef = connection.getProperties().get(1).getData().toString();
                    String parentRef = connection.getProperties().get(2).getData().toString();

                    Long childId = parseIdFromRef(childRef);
                    Long parentId = parseIdFromRef(parentRef);

                    if (childId != null && parentId != null &&
                            modelIdToNode.containsKey(childId) && modelIdToNode.containsKey(parentId)) {
                        parentToChildren.computeIfAbsent(parentId, k -> new ArrayList<>()).add(childId);
                    }
                }
            }
        }

        // 3. 收集几何体与模型的关联（Geometry -> Model）
        List<FBXNode> geometryNodes = objectsNode.getChildrenByName("Geometry");
        Map<Long, Long> geometryToModel = new HashMap<>(); // geometry id -> model id
        if (connectionsNode != null) {
            for (FBXNode connection : connectionsNode.getChildren()) {
                if (connection.getName().equals("C") && connection.getPropertyCount() >= 3) {
                    String childRef = connection.getProperties().get(1).getData().toString();
                    String parentRef = connection.getProperties().get(2).getData().toString();

                    Long childId = parseIdFromRef(childRef);
                    Long parentId = parseIdFromRef(parentRef);

                    if (childId != null && parentId != null &&
                            geometryIdExists(geometryNodes, childId) && modelIdToNode.containsKey(parentId)) {
                        geometryToModel.put(childId, parentId);
                    }
                }
            }
        }

        // 5. 创建 GameObject（只保留需要的节点）
        Map<Long, GameObject> idToGameObject = new HashMap<>();
        for (Map.Entry<Long, FBXNode> entry : modelIdToNode.entrySet()) {
            long id = entry.getKey();

            String name = modelIdToName.get(id);
            TransformImpl transformData = modelIdToTransform.get(id);

            GameObject gameObject = new GameObjectImpl(name, new Transform(), world);
            if (transformData != null) {
                gameObject.getTransform().setPosition(transformData.getPosition());
                gameObject.getTransform().setRotation(transformData.getRotation());
                gameObject.getTransform().setScale(transformData.getScale());
            }
            idToGameObject.put(id, gameObject);
        }

        // 6. 建立父子关系（仅对已创建的 GameObject）
        for (Map.Entry<Long, List<Long>> entry : parentToChildren.entrySet()) {
            Long parentId = entry.getKey();
            // 如果父节点没有被创建，则跳过（子节点将成为孤立节点，后续会被挂到 Root 下）
            if (!idToGameObject.containsKey(parentId)) continue;

            GameObject parentGo = idToGameObject.get(parentId);
            for (Long childId : entry.getValue()) {
                GameObject childGo = idToGameObject.get(childId);
                if (childGo != null) {
                    childGo.getTransform().setParent(parentGo.getTransform());
                }
            }
        }

        // 7. 为有关联几何体的 GameObject 添加 MeshHolder 组件
        for (Map.Entry<Long, Long> entry : geometryToModel.entrySet()) {
            Long geometryId = entry.getKey();
            Long modelId = entry.getValue();
            GameObject targetGo = idToGameObject.get(modelId);
            if (targetGo != null) {
                FBXNode geometryNode = findGeometryNodeById(geometryNodes, geometryId);
                if (geometryNode != null) {
                    MeshModel mesh = extractMeshFromGeometry(geometryNode);
                    top.kzre.neframework.engine.MeshHolder meshHolder = new top.kzre.neframework.engine.MeshHolder(mesh);
                    targetGo.addComponent(meshHolder);
                }
            }
        }

        // 8. 创建根 GameObject "Root"，将所有没有父节点的 GameObject 挂载到它下面
        for (GameObject go : idToGameObject.values()) {
            if (go.getTransform().getParent() == null) {
                go.getTransform().setParent(rootGameObject.getTransform());
            }
        }

        // 可选：打印层次结构（调试用）
//        printGameObjectHierarchy(rootGameObject.getTransform(), 0);
    }

    // 提取变换数据（原样保留，内部已做 cm→m 单位转换）
    private static TransformImpl extractTransformFromModel(FBXNode modelNode) {
        Vector3 position = Vector3.zero;
        Quaternion rotation = Quaternion.identity;
        Vector3 scale = Vector3.one;

        // 辅助：从 FBXProperty 中提取 Vector3 数值
        Function<FBXProperty, Vector3> extractVector3 = prop -> {
            Object data = prop.getData();
            if (data instanceof double[] arr) {
                if (arr.length >= 3) {
                    return new Vector3((float) arr[0], (float) arr[1], (float) arr[2]);
                }
            } else if (data instanceof List<?> list) {
                if (list.size() >= 3 && list.get(0) instanceof Number) {
                    return new Vector3(
                            ((Number) list.get(0)).floatValue(),
                            ((Number) list.get(1)).floatValue(),
                            ((Number) list.get(2)).floatValue()
                    );
                }
            } else if (data instanceof String str) {
                // 处理可能以逗号分隔的字符串
                String[] parts = str.split(",");
                if (parts.length >= 3) {
                    try {
                        return new Vector3(
                                Float.parseFloat(parts[0].trim()),
                                Float.parseFloat(parts[1].trim()),
                                Float.parseFloat(parts[2].trim())
                        );
                    } catch (NumberFormatException e) {
                        // ignore
                    }
                }
            }
            return null;
        };

        // 1. 尝试直接子节点（标准 FBX 7.x 以前）
        FBXNode transNode = modelNode.getChildByName("Lcl Translation");
        if (transNode != null && !transNode.getProperties().isEmpty()) {
            Vector3 v = extractVector3.apply(transNode.getProperties().getFirst());
            if (v != null) position = v;
        }

        FBXNode rotNode = modelNode.getChildByName("Lcl Rotation");
        if (rotNode != null && !rotNode.getProperties().isEmpty()) {
            Vector3 v = extractVector3.apply(rotNode.getProperties().getFirst());
            if (v != null) rotation = Quaternion.euler(v.getX(), v.getY(), v.getZ());
        }

        FBXNode scaleNode = modelNode.getChildByName("Lcl Scaling");
        if (scaleNode != null && !scaleNode.getProperties().isEmpty()) {
            Vector3 v = extractVector3.apply(scaleNode.getProperties().getFirst());
            if (v != null) scale = v;
        }

        // 2. 尝试 Properties70（FBX 7.x 及更高）
        FBXNode properties70 = modelNode.getChildByName("Properties70");
        if (properties70 != null) {
            for (FBXNode propNode : properties70.getChildren()) {
                if (!propNode.getName().equals("P")) continue;
                List<FBXProperty> props = propNode.getProperties();
                if (props.size() < 4) continue;
                String propName = props.get(0).getData().toString();
                String propType = props.get(1).getData().toString();
                if (("Lcl Translation".equals(propName) || "Translation".equals(propName))) {
                    if ("Lcl Translation".equals(propType)) {
                        Double x = (Double) props.get(4).getData();
                        Double y = (Double) props.get(5).getData();
                        Double z = (Double) props.get(6).getData();
                        position = new Vector3(x.floatValue(), y.floatValue(), z.floatValue());
                    } else {
                        throw new NotImplementedException("Unsupported data type for lcl translation: " + propType);
                    }
                } else if (("Lcl Rotation".equals(propName) || "Rotation".equals(propName))) {
                    if (props.size() >= 5) {
                        Double x = (Double) props.get(4).getData();
                        Double y = (Double) props.get(5).getData();
                        Double z = (Double) props.get(6).getData();

                        rotation = Quaternion.euler(x.floatValue(), y.floatValue(), z.floatValue());
                        Vector3 a = rotation.getEulerAngle();
                        var b = new Vector3(x.floatValue(), y.floatValue(), z.floatValue());
                    }
                } else if (("Lcl Scaling".equals(propName) || "Scaling".equals(propName))) {
                    if (props.size() >= 5) {
                        Double x = (Double) props.get(4).getData();
                        Double y = (Double) props.get(5).getData();
                        Double z = (Double) props.get(6).getData();
                        scale = new Vector3(x.floatValue(), y.floatValue(), z.floatValue());
                    }
                }
            }
        }

        // 3. 如果还没有，尝试从模型的属性列表中查找（某些导出格式）
        if (position.equals(Vector3.zero) && rotation.equals(Quaternion.identity) && scale.equals(Vector3.one)) {
            List<FBXProperty> props = modelNode.getProperties();
            for (int i = 0; i < props.size() - 1; i++) {
                FBXProperty nameProp = props.get(i);
                if (nameProp.getDataType() == FBXDataType.STRING) {
                    String name = (String) nameProp.getData();
                    if ("Lcl Translation".equals(name) || "Translation".equals(name)) {
                        Vector3 v = extractVector3.apply(props.get(i + 1));
                        if (v != null) position = v;
                    } else if ("Lcl Rotation".equals(name) || "Rotation".equals(name)) {
                        Vector3 v = extractVector3.apply(props.get(i + 1));
                        if (v != null) rotation = Quaternion.euler(v.getX(), v.getY(), v.getZ());
                    } else if ("Lcl Scaling".equals(name) || "Scaling".equals(name)) {
                        Vector3 v = extractVector3.apply(props.get(i + 1));
                        if (v != null) scale = v;
                    }
                }
            }
        }

        // 单位转换：厘米 → 米
        position = position.scale(0.01f);

        // 调试输出（可选）
        if (position.equals(Vector3.zero) && rotation.equals(Quaternion.identity) && scale.equals(Vector3.one)) {
            System.out.println("WARNING: Could not extract transform for model: " + modelNode);
        }

        return new TransformImpl(position, rotation, scale);
    }

    // 解析引用 ID
    private static Long parseIdFromRef(String ref) {
        try {
            return Long.parseLong(ref);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // 检查 geometry ID 是否存在
    private static boolean geometryIdExists(List<FBXNode> geometryNodes, Long id) {
        for (FBXNode node : geometryNodes) {
            if (node.getPropertyCount() > 0 && node.getProperties().getFirst().getData() instanceof Long) {
                long nodeId = (Long) node.getProperties().getFirst().getData();
                if (nodeId == id) return true;
            }
        }
        return false;
    }

    // 根据 ID 查找几何体节点
    private static FBXNode findGeometryNodeById(List<FBXNode> geometryNodes, Long id) {
        for (FBXNode node : geometryNodes) {
            if (node.getPropertyCount() > 0 && node.getProperties().getFirst().getData() instanceof Long) {
                long nodeId = (Long) node.getProperties().getFirst().getData();
                if (nodeId == id) return node;
            }
        }
        return null;
    }

    // 从 Geometry 节点提取 Mesh 数据
    private static MeshModel extractMeshFromGeometry(FBXNode geometryNode) {
        MeshModelImpl mesh = new MeshModelImpl();

        // 提取顶点
        FBXNode verticesNode = geometryNode.getChildByName("Vertices");
        if (verticesNode != null && !verticesNode.getProperties().isEmpty()) {
            FBXProperty prop = verticesNode.getProperties().getFirst();
            if (prop.getDataType() == FBXDataType.DOUBLE_ARRAY) {
                double[] vertices = (double[]) prop.getData();
                Vector3[] positions = new Vector3[vertices.length / 3];
                for (int i = 0; i < vertices.length / 3; i++) {
                    positions[i] = new Vector3(
                            (float) vertices[i * 3],
                            (float) vertices[i * 3 + 1],
                            (float) vertices[i * 3 + 2]
                    );
                }
                mesh.setVertices(positions);
            }
        }

        // 提取索引
        FBXNode polygonVertexIndexNode = geometryNode.getChildByName("PolygonVertexIndex");
        if (polygonVertexIndexNode != null && !polygonVertexIndexNode.getProperties().isEmpty()) {
            FBXProperty prop = polygonVertexIndexNode.getProperties().get(0);
            if (prop.getDataType() == FBXDataType.INT_ARRAY) {
                int[] indices = (int[]) prop.getData();
                List<Integer> triangleIndices = new ArrayList<>();
                int i = 0;
                while (i < indices.length) {
                    int a = indices[i++];
                    int b = indices[i++];
                    int c = indices[i++];
                    if (a < 0) a = -a - 1;
                    if (b < 0) b = -b - 1;
                    if (c < 0) c = -c - 1;
                    triangleIndices.add(a);
                    triangleIndices.add(b);
                    triangleIndices.add(c);
                    // 简单跳过多边形多余顶点（实际应三角剖分）
                    while (i < indices.length && indices[i - 1] >= 0) {
                        i++;
                    }
                }
                int[] triangles = triangleIndices.stream().mapToInt(Integer::intValue).toArray();
                mesh.setIndices(triangles);
            }
        }

        return mesh;
    }

    // 递归打印 GameObject 层次（调试用）
    private static void printGameObjectHierarchy(Transform transform, int depth) {
        String sb = "  ".repeat(Math.max(0, depth)) + transform.getGameObject().getName();
        System.out.println(sb + transform);
        for (Transform child : transform.getChildren()) {
            printGameObjectHierarchy(child, depth + 1);
        }
    }

    /**
     * 从 FBX 文件的 GlobalSettings 节点中读取坐标轴定义，并返回从 FBX 坐标系到 Unity 坐标系的转换四元数。
     * 支持所有 FBX 导出格式（3ds Max、Maya、Blender、Mixamo 等）
     * 最终输出 = Unity 标准坐标系：Y 向上，Z 向前，左手坐标系
     */
    private static Matrix4x4 getAxisConversionMatrix(FBXFile fbxFile) {
        FBXNode root = fbxFile.getRootNode();
        FBXNode globalSettings = root.getChildByName("GlobalSettings");

        int upAxis = 1; // y
        int upAxisSign = 1;
        int frontAxis = 2; // z
        int frontAxisSign = 1;
        int coordAxis = 0; // x
        int coordAxisSign = 1;

        if (globalSettings != null) {
            FBXNode properties70 = globalSettings.getChildByName("Properties70");
            if (properties70 != null) {
                for (FBXNode propNode : properties70.getChildren()) {
                    if (!propNode.getName().equals("P")) continue;
                    List<FBXProperty> props = propNode.getProperties();
                    if (props.size() < 5) continue;

                    String propName = props.get(0).getData().toString();
                    switch (propName) {
                        case "UpAxis" -> upAxis = (int) props.get(4).getData();
                        case "FrontAxis" -> frontAxis = (int) props.get(4).getData();
                        case "CoordAxis" -> coordAxis = (int) props.get(4).getData();
                        case "UpAxisSign" -> upAxisSign = (int) props.get(4).getData();
                        case "FrontAxisSign" -> frontAxisSign = (int) props.get(4).getData();
                        case "CoordAxisSign" -> coordAxisSign = (int) props.get(4).getData();
                    }
                }
            }
        }

        // 获取 FBX 坐标系的三个基向量（带符号）
        Vector3 fbxX = getAxisVector(coordAxis).scale(coordAxisSign);
        Vector3 fbxY = getAxisVector(upAxis).scale(upAxisSign);
        Vector3 fbxZ = getAxisVector(frontAxis).scale(frontAxisSign);

        // 归一化（确保单位向量）
        fbxX = fbxX.normalized();
        fbxY = fbxY.normalized();
        fbxZ = fbxZ.normalized();

        // 构建旋转矩阵：将 FBX 坐标系下的点转换到 Unity 坐标系
        // 矩阵的列就是 FBX 基向量在 Unity 中的坐标
        float[][] m = new float[4][4];
        m[0][0] = fbxX.getX();
        m[1][0] = fbxX.getY();
        m[2][0] = fbxX.getZ();
        m[3][0] = 0;
        m[0][1] = fbxY.getX();
        m[1][1] = fbxY.getY();
        m[2][1] = fbxY.getZ();
        m[3][1] = 0;
        m[0][2] = fbxZ.getX();
        m[1][2] = fbxZ.getY();
        m[2][2] = fbxZ.getZ();
        m[3][2] = 0;
        m[0][3] = 0;
        m[1][3] = 0;
        m[2][3] = 0;
        m[3][3] = 1;

        Vector3 cross = fbxX.cross(fbxY);
        float dotWithZ = cross.dot(fbxZ);
        if (Math.abs(dotWithZ - 1.0) < 1e-6) {
            // 右手手性，就取反X列(任何一列,但unity取x)。因为Unity是左手座标系
            m[0][0] = -m[0][0];
            m[1][0] = -m[1][0];
            m[2][0] = -m[2][0];
            m[3][0] = -m[3][0];
            System.out.println("FBX is right-handed");
        } else if (Math.abs(dotWithZ + 1.0) < 1e-6) {
            System.out.println("FBX is left-handed");
        }

        return new Matrix4x4(m);
    }

    /**
     * 根据轴名称（如 "Y", "Z"）返回单位向量。
     */
    private static Vector3 getAxisVector(int axis) {
        return switch (axis) {
            case 0 -> new Vector3(1, 0, 0); // x
            case 1 -> new Vector3(0, 1, 0); // y
            case 2 -> new Vector3(0, 0, 1); // z
            default -> {
                System.out.println("Unknown axis: " + axis + ", assuming Y");
                yield new Vector3(0, 1, 0);
            }
        };
    }

    /**
     * 实例化预制体
     */
    public Mono<GameObject> instantiate(Prefab prefab, GameWorld world) {
        return Mono.defer(() -> {
            GameObject go = world.createGameObject();
            return applyPrefab(go, prefab)
                    .thenMany(Flux.fromIterable(prefab.getChildren())
                            .map(childPrefab -> Pair.of(childPrefab, go)))
                    .expand(pair -> {
                        GameObject parentGo = pair.getSecond();

                        Prefab childPrefab = pair.getFirst();
                        GameObject childGo = world.createGameObject();

                        childGo.getTransform().setParent(parentGo.getTransform());
                        return applyPrefab(childGo, childPrefab)
                                .thenMany(Flux.fromIterable(childPrefab.getChildren())
                                        .map(grandChildPrefab -> Pair.of(grandChildPrefab, go)));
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
                        case MESH_HOLDER -> {
                            MeshHolder meshHolder = (MeshHolder) behaviourModel;
                            return handleMeshHolder(go, meshHolder);
                        }
                        case MESH_COLLIDER -> {
                            MeshCollider c = applicationContext.getBean(MeshCollider.class);
                            go.addComponent(c);
                        }
                        case MOVE_SYNCHRONIZER -> { // 移动同步组件
                            MoveSyncSender moveSyncSender = applicationContext.getBean(MoveSyncSender.class);
                            go.addComponent(moveSyncSender);
                        }
//                        case SAMURAI_AGENT_CONTROLLER -> {
//                            SamuraiAgentController agentController = applicationContext.getBean(SamuraiAgentController.class);
//                            go.addComponent(agentController);
//                        }
                        case KINEMATIC_CHARACTER_CONTROLLER -> {
                            KinematicCharacterController kinematicCharacterController = applicationContext.getBean(KinematicCharacterController.class);
                            go.addComponent(kinematicCharacterController);
                        }
                        case COMBATER -> {
                            Combater c = (Combater) behaviourModel;
                            handleCombater(go, c);
                        }
                        case GENERIC_AGENT -> {
                            GenericAgentBehaviour agent = new GenericAgentBehaviour();
                            go.addComponent(agent);
                        }
                        case PICKABLE_ITEM -> {
                            icu.lyt0628.qs.model.prefab.PickableItem item = (icu.lyt0628.qs.model.prefab.PickableItem) behaviourModel;
                            PickableItem pickableItem = new PickableItem();
                            pickableItem.setItemId(item.getItemId());
                            pickableItem.setItemClassId(item.getItemClassId());
                            pickableItem.setItemType(item.getItemType());
                            go.addComponent(pickableItem);
                        }
                        case TERRAIN -> {
                            Terrain terrain = (Terrain) behaviourModel;

//                            return resourceManager.load(terrain.getHeightMap(), Image.class)
//                                    .doOnNext(image->{
//                                        float[] mapData = new float[image.pixels().length];
//                                        for (int i = 0; i < image.pixels().length; i++) {
//                                            mapData[i] = image.pixels()[i].r(); // 每个通道都一样，任意取一个就好
//                                        }
//
//                                        HeightMapImpl heightMap = new HeightMapImpl(image.width(), mapData);
//                                        TerrainDataImpl terrainData = new TerrainDataImpl(heightMap, terrain.getTerrainWidth(), terrain.getTerrainLength(), terrain.getTerrainHeight(), terrain.getMeshResolution());
//
//                                        icu.lyt0628.qs.core.Terrain terrainComp = applicationContext.getBean(icu.lyt0628.qs.core.Terrain.class);
//                                        terrainComp.setTerrainData(terrainData);
//                                        go.addComponent(terrainComp);
//
//                                    });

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
        CombaterBehaviour combaterHolder = new CombaterBehaviour(new CombatDataModel(c.getHealth(), c.getMana(), c.getAttackPower(), c.getMagicPower(),
                c.getDefence(), c.getMagicDefence(), 0f));
        go.addComponent(combaterHolder);
    }

    private void handleCapsuleCollider(GameObject go, CapsuleCollider c) {
        var capsuleCollider = applicationContext.getBean(top.kzre.neframework.engine.CapsuleCollider.class);
        capsuleCollider.setHeight(c.getHeight());
        capsuleCollider.setRadius(c.getRadius());
        capsuleCollider.setCenter(ModelUtils.convert(c.getCenter()));
        go.addComponent(capsuleCollider);
    }
}
