package icu.lyt0628.physics.jbullet.expriemtal;

import com.bulletphysics.collision.shapes.*;
import com.bulletphysics.dynamics.RigidBody;
import com.bulletphysics.dynamics.RigidBodyConstructionInfo;
import com.bulletphysics.linearmath.Transform;
import com.bulletphysics.util.ObjectArrayList;
import javax.vecmath.Vector3f;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;

public class Terrain {
    // 地形属性
    private int width;
    private int height;
    private float sizeX;
    private float sizeY;
    private float sizeZ;
    private float[][] heightData;

    // 物理属性
    private CollisionShape collisionShape;
    private RigidBody rigidBody;

    public Terrain(int width, int height, float sizeX, float sizeY, float sizeZ) {
        this.width = width;
        this.height = height;
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        this.sizeZ = sizeZ;
        this.heightData = new float[height][width];
    }

    public static Terrain fromHeightmap(DataInputStream dis) throws IOException {
        // 读取元数据
        int width = dis.readInt();
        int height = dis.readInt();
        float sizeX = dis.readFloat();
        float sizeY = dis.readFloat();
        float sizeZ = dis.readFloat();

        Terrain terrain = new Terrain(width, height, sizeX, sizeY, sizeZ);

        // 读取高度数据
        for (int z = 0; z < height; z++) {
            for (int x = 0; x < width; x++) {
                float normalizedHeight = dis.readFloat();
                terrain.heightData[z][x] = normalizedHeight * sizeY;
            }
        }

        return terrain;
    }

    public void generateCollisionShape() {
        // 使用三角网格创建碰撞体
        ObjectArrayList<Vector3f> vertices = new ObjectArrayList<>();
        List<Integer> indices = new ArrayList<>();

        // 计算网格间距
        float stepX = sizeX / (width - 1);
        float stepZ = sizeZ / (height - 1);

        // 生成顶点
        for (int z = 0; z < height; z++) {
            for (int x = 0; x < width; x++) {
                vertices.add(new Vector3f(
                        x * stepX,
                        heightData[z][x],
                        z * stepZ
                ));
            }
        }

        // 生成三角形索引
        for (int z = 0; z < height - 1; z++) {
            for (int x = 0; x < width - 1; x++) {
                int topLeft = z * width + x;
                int topRight = topLeft + 1;
                int bottomLeft = (z + 1) * width + x;
                int bottomRight = bottomLeft + 1;

                // 第一个三角形 (topLeft, bottomLeft, topRight)
                indices.add(topLeft);
                indices.add(bottomLeft);
                indices.add(topRight);

                // 第二个三角形 (topRight, bottomLeft, bottomRight)
                indices.add(topRight);
                indices.add(bottomLeft);
                indices.add(bottomRight);
            }
        }

        // 转换为JBullet需要的格式
        ByteBuffer vertexBuffer = ByteBuffer.allocateDirect(vertices.size() * 3 * 4);
        vertexBuffer.order(ByteOrder.nativeOrder());
        FloatBuffer floatVertexBuffer = vertexBuffer.asFloatBuffer();

        for (Vector3f vertex : vertices) {
            floatVertexBuffer.put(vertex.x);
            floatVertexBuffer.put(vertex.y);
            floatVertexBuffer.put(vertex.z);
        }
        floatVertexBuffer.flip();

        ByteBuffer indexBuffer = ByteBuffer.allocateDirect(indices.size() * 4);
        indexBuffer.order(ByteOrder.nativeOrder());
        indexBuffer.asIntBuffer().put(indices.stream().mapToInt(i -> i).toArray());
        indexBuffer.position(0);

        // 创建三角网格形状
        TriangleIndexVertexArray mesh = new TriangleIndexVertexArray(
                indices.size() / 3,
                indexBuffer,
                4 * 3, // 索引步长
                vertices.size(),
                vertexBuffer,
                4 * 3  // 顶点步长
        );

        // 使用BVH加速结构
        collisionShape = new BvhTriangleMeshShape(mesh, true);
    }

    public RigidBody createRigidBody() {
        if (collisionShape == null) {
            generateCollisionShape();
        }

        Transform transform = new Transform();
        transform.setIdentity();
        transform.origin.set(0, 0, 0);

        // 质量为0表示静态物体
        RigidBodyConstructionInfo rbInfo = new RigidBodyConstructionInfo(
                0, null, collisionShape, new Vector3f(0, 0, 0)
        );

        rigidBody = new RigidBody(rbInfo);
        return rigidBody;
    }

    public float getHeightAt(float worldX, float worldZ) {
        // 转换为地形坐标
        float terrainX = worldX / sizeX * (width - 1);
        float terrainZ = worldZ / sizeZ * (height - 1);

        int x0 = (int)Math.floor(terrainX);
        int z0 = (int)Math.floor(terrainZ);

        if (x0 < 0 || x0 >= width - 1 || z0 < 0 || z0 >= height - 1) {
            return 0; // 超出地形范围
        }

        // 双线性插值
        float xFraction = terrainX - x0;
        float zFraction = terrainZ - z0;

        float h00 = heightData[z0][x0];
        float h10 = heightData[z0][x0 + 1];
        float h01 = heightData[z0 + 1][x0];
        float h11 = heightData[z0 + 1][x0 + 1];

        // 插值计算
        float top = h00 * (1 - xFraction) + h10 * xFraction;
        float bottom = h01 * (1 - xFraction) + h11 * xFraction;

        return top * (1 - zFraction) + bottom * zFraction;
    }

    // Getters
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public float getSizeX() { return sizeX; }
    public float getSizeY() { return sizeY; }
    public float getSizeZ() { return sizeZ; }
    public CollisionShape getCollisionShape() { return collisionShape; }
    public RigidBody getRigidBody() { return rigidBody; }
}