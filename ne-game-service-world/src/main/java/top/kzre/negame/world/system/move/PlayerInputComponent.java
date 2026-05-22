package top.kzre.negame.world.system.move;

import top.kzre.negame.world.ecs.EcsComponent;

/**
 * 玩家移动输入缓存，由网络层写入，由 MoveSystem 消费。
 */
public class PlayerInputComponent implements EcsComponent {
    private float directionX;
    private float directionY;
    private float directionZ;
    private boolean jump;
    private long sequence; // 输入序列号，用于丢弃旧包

    public float getDirectionX() { return directionX; }
    public float getDirectionY() { return directionY; }
    public float getDirectionZ() { return directionZ; }

    public void setDirection(float x, float y, float z) {
        this.directionX = x;
        this.directionY = y;
        this.directionZ = z;
    }

    public boolean isJump() { return jump; }
    public void setJump(boolean jump) { this.jump = jump; }

    public long getSequence() { return sequence; }
    public void setSequence(long sequence) { this.sequence = sequence; }
}