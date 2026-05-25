package icu.lyt0628.qs.jfbx;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class FBXLoaderTest {

    /**
     * 先构建模型层次，
     * 再根据目标去获取对应的顶点和网格
     *
     * @throws FBXFormatException
     * @throws IOException
     */
    @Test
    void test2() throws FBXFormatException, IOException {
        FBXFile fbxFile = FBXLoader.loadFBXFile("C:\\QS角色设计\\无标题.fbx");
        FBXNode objectsNode = fbxFile.getRootNode().getChildByName("Objects");
        // 查找所有模型节点
        List<FBXNode> modelNodes = objectsNode.getChildrenByName("Model");
    }

    @Test
    void test() {
        try {
            // 加载FBX文件
            FBXFile fbxFile = FBXLoader.loadFBXFile("C:\\QS角色设计\\无标题.fbx");

            System.out.println("Loaded FBX file: " + fbxFile);
            System.out.println("Version: " + fbxFile.getVersion());

            // 获取Objects节点
            FBXNode objectsNode = fbxFile.getRootNode().getChildByName("Objects");
            if (objectsNode == null) {
                System.err.println("No Objects node found in FBX file");
                return;
            }

            // 查找所有模型节点
            List<FBXNode> modelNodes = objectsNode.getChildrenByName("Model");
            System.out.println("Found " + modelNodes.size() + " model objects");

            // 构建模型ID到名称的映射
            Map<Long, String> modelIdToName = new HashMap<>();
            Map<String, Long> modelNameToId = new HashMap<>();

            for (FBXNode modelNode : modelNodes) {
                if (modelNode.getPropertyCount() >= 2) {
                    // 第一个属性通常是ID，第二个属性是名称
                    try {
                        long id = (Long) modelNode.getProperties().get(0).getData();
                        String nameWithPrefix = (String) modelNode.getProperties().get(1).getData();

                        // 去掉可能的前缀（如"Model::"）
                        String name = nameWithPrefix;
                        if (nameWithPrefix.contains("::")) {
                            name = nameWithPrefix.substring(nameWithPrefix.indexOf("::") + 2);
                        }

                        modelIdToName.put(id, name);
                        modelNameToId.put(name, id);
                        System.out.println("Model ID: " + id + " -> Name: " + name);
                    } catch (Exception e) {
                        System.err.println("Error parsing model properties: " + e.getMessage());
                    }
                }
            }

            // 尝试从Connections节点获取更准确的父子关系
            FBXNode connectionsNode = fbxFile.getRootNode().getChildByName("Connections");
            Map<String, List<String>> connectionMap = new HashMap<>();

            if (connectionsNode != null) {
                System.out.println("\n=== Connections ===");
                for (FBXNode connection : connectionsNode.getChildren()) {
                    if (connection.getName().equals("C") && connection.getPropertyCount() >= 3) {
                        String type = connection.getProperties().get(0).getData().toString();
                        String childRef = connection.getProperties().get(1).getData().toString();
                        String parentRef = connection.getProperties().get(2).getData().toString();

                        // 尝试解析引用
                        String childName = resolveReference(childRef, modelIdToName);
                        String parentName = resolveReference(parentRef, modelIdToName);

                        if (childName != null && parentName != null) {
                            if (!connectionMap.containsKey(parentName)) {
                                connectionMap.put(parentName, new ArrayList<>());
                            }
                            connectionMap.get(parentName).add(childName);
                            System.out.println("Connection: " + parentName + " -> " + childName);
                        }
                    }
                }
            }

            // 打印模型层次结构
            System.out.println("\n=== Model Hierarchy ===");
            printModelHierarchy("Scene", connectionMap, 0);

            // 查找所有几何体节点
            List<FBXNode> geometryNodes = objectsNode.getChildrenByName("Geometry");
            System.out.println("\nFound " + geometryNodes.size() + " geometry objects");

            // 遍历所有几何体
            for (FBXNode geometryNode : geometryNodes) {
                System.out.println("\n=== Geometry Object: " + geometryNode.getName() + " ===");

                // 获取几何体名称
                if (geometryNode.getPropertyCount() >= 2) {
                    try {
                        String geometryName = (String) geometryNode.getProperties().get(1).getData();
                        System.out.println("Geometry name: " + geometryName);
                    } catch (Exception e) {
                        System.err.println("Error parsing geometry name: " + e.getMessage());
                    }
                }

                // 获取顶点数据
                FBXNode verticesNode = geometryNode.getChildByName("Vertices");
                if (verticesNode != null && !verticesNode.getProperties().isEmpty()) {
                    FBXProperty verticesProperty = verticesNode.getProperties().get(0);
                    if (verticesProperty.getDataType() == FBXDataType.DOUBLE_ARRAY) {
                        double[] vertices = (double[]) verticesProperty.getData();
                        System.out.println("Vertices (" + (vertices.length / 3) + "):");
                        for (int i = 0; i < vertices.length && i < 15; i += 3) {
                            System.out.printf("  v%d: (%.4f, %.4f, %.4f)%n",
                                    i / 3, vertices[i], vertices[i + 1], vertices[i + 2]);
                        }
                        if (vertices.length > 15) {
                            System.out.println("  ... (truncated)");
                        }
                    }
                }

                // 获取面索引数据
                FBXNode polygonVertexIndexNode = geometryNode.getChildByName("PolygonVertexIndex");
                if (polygonVertexIndexNode != null && !polygonVertexIndexNode.getProperties().isEmpty()) {
                    FBXProperty polygonVertexIndexProperty = polygonVertexIndexNode.getProperties().get(0);
                    if (polygonVertexIndexProperty.getDataType() == FBXDataType.INT_ARRAY) {
                        int[] polygonVertexIndices = (int[]) polygonVertexIndexProperty.getData();
                        System.out.println("Polygon Vertex Indices (" + polygonVertexIndices.length + "):");

                        // FBX使用负值表示面结束，所以需要特殊处理
                        int faceIndex = 0;
                        int maxFacesToShow = 5;
                        for (int i = 0; i < polygonVertexIndices.length && faceIndex < maxFacesToShow; i++) {
                            int index = polygonVertexIndices[i];
                            if (index < 0) {
                                // 负值表示面结束，转换为正索引并标记面结束
                                System.out.printf("  %d (end of face)%n", -index - 1);
                                faceIndex++;
                            } else {
                                System.out.printf("  %d", index);
                            }
                        }
                        if (polygonVertexIndices.length > maxFacesToShow * 3) {
                            System.out.println("  ... (truncated)");
                        }
                        System.out.println("Total faces: " + countFaces(polygonVertexIndices));
                    }
                }
            }

        } catch (IOException | FBXFormatException e) {
            System.err.println("Failed to load FBX file: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 解析引用（可能是ID或名称）
    private String resolveReference(String ref, Map<Long, String> modelIdToName) {
        try {
            // 尝试解析为ID
            long id = Long.parseLong(ref);
            return modelIdToName.get(id);
        } catch (NumberFormatException e) {
            // 如果不是数字，尝试从字符串中提取名称
            if (ref.contains("::")) {
                return ref.substring(ref.indexOf("::") + 2);
            }
            return ref;
        }
    }

    // 递归打印模型层次结构
    private void printModelHierarchy(String parent, Map<String, List<String>> hierarchy, int depth) {
        if (hierarchy.containsKey(parent)) {
            for (String child : hierarchy.get(parent)) {
                for (int i = 0; i < depth; i++) {
                    System.out.print("  ");
                }
                if (depth == 0) {
                    System.out.println("┌─ " + child);
                } else {
                    System.out.println("└─ " + child);
                }
                printModelHierarchy(child, hierarchy, depth + 1);
            }
        }
    }

    // 计算面数
    private int countFaces(int[] polygonVertexIndices) {
        int faceCount = 0;
        for (int index : polygonVertexIndices) {
            if (index < 0) {
                faceCount++;
            }
        }
        return faceCount;
    }
}