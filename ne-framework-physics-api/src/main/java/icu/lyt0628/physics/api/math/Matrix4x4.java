package icu.lyt0628.physics.api.math;

import java.util.Arrays;

/**
 * 4x4 矩阵（行优先存储）
 * 支持仿射变换（平移、旋转、缩放）以及透视投影。
 */
public final class Matrix4x4 {
    // 行优先存储：m[0]~m[3] 为第 0 行，m[4]~m[7] 为第 1 行，依此类推
    private final float[] m = new float[16];

    // 构造函数
    public Matrix4x4() {
        setIdentity();
    }

    public Matrix4x4(float[] values) {
        if (values.length != 16) {
            throw new IllegalArgumentException("需要 16 个元素");
        }
        System.arraycopy(values, 0, m, 0, 16);
    }

    public Matrix4x4(float[][] rows) {
        if (rows.length != 4 || rows[0].length != 4) {
            throw new IllegalArgumentException("需要 4x4 数组");
        }
        for (int i = 0; i < 4; i++) {
            System.arraycopy(rows[i], 0, m, i * 4, 4);
        }
    }

    public Matrix4x4(Matrix4x4 other) {
        System.arraycopy(other.m, 0, this.m, 0, 16);
    }

    private static float determinant4x4(float[][] A) {
        float det = 0.0f;
        for (int i = 0; i < 4; i++) {
            float sign = (i % 2 == 0) ? 1.0f : -1.0f;
            det += sign * A[0][i] * determinant3x3(minor(A, 0, i));
        }
        return det;
    }

    private static float determinant3x3(float[][] B) {
        return B[0][0] * (B[1][1] * B[2][2] - B[1][2] * B[2][1])
                - B[0][1] * (B[1][0] * B[2][2] - B[1][2] * B[2][0])
                + B[0][2] * (B[1][0] * B[2][1] - B[1][1] * B[2][0]);
    }

    private static float[][] minor(float[][] A, int row, int col) {
        float[][] minor = new float[3][3];
        for (int i = 0, mi = 0; i < 4; i++) {
            if (i == row) continue;
            for (int j = 0, mj = 0; j < 4; j++) {
                if (j == col) continue;
                minor[mi][mj] = A[i][j];
                mj++;
            }
            mi++;
        }
        return minor;
    }

    // 从四元数构造旋转矩阵（假设四元数已归一化）
    public static Matrix4x4 fromQuaternion(Quaternion q) {
        float xx = q.getX() * q.getX();
        float yy = q.getY() * q.getY();
        float zz = q.getZ() * q.getZ();
        float xy = q.getX() * q.getY();
        float xz = q.getX() * q.getZ();
        float yz = q.getY() * q.getZ();
        float wx = q.getW() * q.getX();
        float wy = q.getW() * q.getY();
        float wz = q.getW() * q.getZ();

        float[][] m = {
                {1 - 2 * (yy + zz), 2 * (xy - wz), 2 * (xz + wy), 0},
                {2 * (xy + wz), 1 - 2 * (xx + zz), 2 * (yz - wx), 0},
                {2 * (xz - wy), 2 * (yz + wx), 1 - 2 * (xx + yy), 0},
                {0, 0, 0, 1}
        };
        return new Matrix4x4(m);
    }

    // 从平移、旋转、缩放构造仿射矩阵
    public static Matrix4x4 TRS(Vector3 translation, Quaternion rotation, Vector3 scale) {
        Matrix4x4 rotMat = fromQuaternion(rotation);
        Matrix4x4 scaleMat = new Matrix4x4();
        scaleMat.set(0, 0, scale.getX());
        scaleMat.set(1, 1, scale.getY());
        scaleMat.set(2, 2, scale.getZ());

        Matrix4x4 trs = rotMat.mul(scaleMat);
        trs.set(0, 3, translation.getX());
        trs.set(1, 3, translation.getY());
        trs.set(2, 3, translation.getZ());
        return trs;
    }

    // 创建平移矩阵
    public static Matrix4x4 translation(Vector3 t) {
        Matrix4x4 m = new Matrix4x4();
        m.set(0, 3, t.getX());
        m.set(1, 3, t.getY());
        m.set(2, 3, t.getZ());
        return m;
    }

    // 创建缩放矩阵
    public static Matrix4x4 scale(Vector3 s) {
        Matrix4x4 m = new Matrix4x4();
        m.set(0, 0, s.getX());
        m.set(1, 1, s.getY());
        m.set(2, 2, s.getZ());
        return m;
    }

    // 绕 X 轴旋转（角度制）
    public static Matrix4x4 rotationX(float angleDeg) {
        float rad = (float) Math.toRadians(angleDeg);
        float c = (float) Math.cos(rad), s = (float) Math.sin(rad);
        Matrix4x4 m = new Matrix4x4();
        m.set(1, 1, c);
        m.set(1, 2, -s);
        m.set(2, 1, s);
        m.set(2, 2, c);
        return m;
    }

    // 绕 Y 轴旋转
    public static Matrix4x4 rotationY(float angleDeg) {
        float rad = (float) Math.toRadians(angleDeg);
        float c = (float) Math.cos(rad), s = (float) Math.sin(rad);
        Matrix4x4 m = new Matrix4x4();
        m.set(0, 0, c);
        m.set(0, 2, s);
        m.set(2, 0, -s);
        m.set(2, 2, c);
        return m;
    }

    // 绕 Z 轴旋转
    public static Matrix4x4 rotationZ(float angleDeg) {
        float rad = (float) Math.toRadians(angleDeg);
        float c = (float) Math.cos(rad), s = (float) Math.sin(rad);
        Matrix4x4 m = new Matrix4x4();
        m.set(0, 0, c);
        m.set(0, 1, -s);
        m.set(1, 0, s);
        m.set(1, 1, c);
        return m;
    }

    // 设置为单位矩阵
    public void setIdentity() {
        Arrays.fill(m, 0.0f);
        for (int i = 0; i < 4; i++) {
            m[i * 4 + i] = 1.0f;
        }
    }

    // 获取指定元素
    public float get(int row, int col) {
        return m[row * 4 + col];
    }

    public void set(int row, int col, float value) {
        m[row * 4 + col] = value;
    }

    // 获取行向量（4 元素数组）
    public float[] getRow(int row) {
        float[] r = new float[4];
        System.arraycopy(m, row * 4, r, 0, 4);
        return r;
    }

    // 获取列向量（4 元素数组）
    public float[] getColumn(int col) {
        return new float[]{m[col], m[4 + col], m[8 + col], m[12 + col]};
    }

    // 矩阵乘法（this * other）
    public Matrix4x4 mul(Matrix4x4 other) {
        float[] res = new float[16];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                float sum = 0.0f;
                for (int k = 0; k < 4; k++) {
                    sum += get(i, k) * other.get(k, j);
                }
                res[i * 4 + j] = sum;
            }
        }
        return new Matrix4x4(res);
    }

    // 向量变换（3D 点，w=1）
    public Vector3 transform(Vector3 v) {
        float x = get(0, 0) * v.getX() + get(0, 1) * v.getY() + get(0, 2) * v.getZ() + get(0, 3);
        float y = get(1, 0) * v.getX() + get(1, 1) * v.getY() + get(1, 2) * v.getZ() + get(1, 3);
        float z = get(2, 0) * v.getX() + get(2, 1) * v.getY() + get(2, 2) * v.getZ() + get(2, 3);
        float w = get(3, 0) * v.getX() + get(3, 1) * v.getY() + get(3, 2) * v.getZ() + get(3, 3);
        if (w != 0.0f && w != 1.0f) {
            x /= w;
            y /= w;
            z /= w;
        }
        return new Vector3(x, y, z);
    }

    // 向量变换（3D 方向向量，忽略平移）
    public Vector3 transformDirection(Vector3 v) {
        float x = get(0, 0) * v.getX() + get(0, 1) * v.getY() + get(0, 2) * v.getZ();
        float y = get(1, 0) * v.getX() + get(1, 1) * v.getY() + get(1, 2) * v.getZ();
        float z = get(2, 0) * v.getX() + get(2, 1) * v.getY() + get(2, 2) * v.getZ();
        return new Vector3(x, y, z);
    }

    // 转置
    public Matrix4x4 transpose() {
        float[] t = new float[16];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                t[j * 4 + i] = get(i, j);
            }
        }
        return new Matrix4x4(t);
    }

    // 行列式
    public float determinant() {
        float[][] A = new float[4][4];
        for (int i = 0; i < 4; i++) {
            System.arraycopy(m, i * 4, A[i], 0, 4);
        }
        return determinant4x4(A);
    }

    // 矩阵求逆（使用伴随矩阵法，适用于通用 4x4）
    public Matrix4x4 inverse() {
        float[][] A = new float[4][4];
        for (int i = 0; i < 4; i++) {
            System.arraycopy(m, i * 4, A[i], 0, 4);
        }

        float det = determinant4x4(A);
        if (Math.abs(det) < 1e-12) {
            throw new ArithmeticException("矩阵不可逆，行列式为 0");
        }

        // 伴随矩阵
        float[][] adj = new float[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                float sign = ((i + j) % 2 == 0) ? 1.0f : -1.0f;
                float[][] minor = minor(A, j, i); // 注意转置
                adj[i][j] = sign * determinant3x3(minor);
            }
        }

        // 逆 = 伴随 / 行列式
        float[][] inv = new float[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                inv[i][j] = adj[i][j] / det;
            }
        }
        return new Matrix4x4(inv);
    }

    // 将矩阵转换为四元数（假设矩阵是纯旋转，无缩放）
    public Quaternion toQuaternion() {
        float trace = get(0, 0) + get(1, 1) + get(2, 2);
        float qw, qx, qy, qz;
        if (trace > 0) {
            float s = 0.5f / (float) Math.sqrt(trace + 1.0f);
            qw = 0.25f / s;
            qx = (get(2, 1) - get(1, 2)) * s;
            qy = (get(0, 2) - get(2, 0)) * s;
            qz = (get(1, 0) - get(0, 1)) * s;
        } else {
            if (get(0, 0) > get(1, 1) && get(0, 0) > get(2, 2)) {
                float s = 2.0f * (float) Math.sqrt(1.0f + get(0, 0) - get(1, 1) - get(2, 2));
                qw = (get(2, 1) - get(1, 2)) / s;
                qx = 0.25f * s;
                qy = (get(0, 1) + get(1, 0)) / s;
                qz = (get(0, 2) + get(2, 0)) / s;
            } else if (get(1, 1) > get(2, 2)) {
                float s = 2.0f * (float) Math.sqrt(1.0f + get(1, 1) - get(0, 0) - get(2, 2));
                qw = (get(0, 2) - get(2, 0)) / s;
                qx = (get(0, 1) + get(1, 0)) / s;
                qy = 0.25f * s;
                qz = (get(1, 2) + get(2, 1)) / s;
            } else {
                float s = 2.0f * (float) Math.sqrt(1.0f + get(2, 2) - get(0, 0) - get(1, 1));
                qw = (get(1, 0) - get(0, 1)) / s;
                qx = (get(0, 2) + get(2, 0)) / s;
                qy = (get(1, 2) + get(2, 1)) / s;
                qz = 0.25f * s;
            }
        }
        Quaternion q = new Quaternion(qx, qy, qz, qw);
        return q.normalized();
    }

    // 打印矩阵（调试用）
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Matrix4x4[\n");
        for (int i = 0; i < 4; i++) {
            sb.append("  ");
            for (int j = 0; j < 4; j++) {
                sb.append(String.format("%8.4f ", get(i, j)));
            }
            sb.append("\n");
        }
        sb.append("]");
        return sb.toString();
    }


}