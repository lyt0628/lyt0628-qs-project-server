package icu.lyt0628.qs.core.domain.item;

import icu.lyt0628.qs.model.item.ItemType;
import icu.lyt0628.qs.model.item.WeaponType;
import lombok.Getter;

import java.util.Map;
import java.util.Objects;

public abstract class WeaponBase implements Weapon {
    @Getter
    private final String id;
    private WeaponModel model;

    public WeaponBase(String id, WeaponModel model) {
        this.id = id;
        setModel(model);
    }

    /**
     * 更换物理模型。当武器升级什么的时候使用。
     * TODO 这个 model 要提取到 接口，完成 mvc 模式。
     */
    public void setModel(WeaponModel model) {
        if (model == null) {
            throw new IllegalArgumentException();
        }
        if (this.model == null) {
            this.model = model;
            return;
        }
        // 一个武器模型，从头到尾，id和 classId 不能发生改变
        if (!Objects.equals(this.model.classId(), model.classId())) {
            throw new IllegalArgumentException("WeaponAdapter");
        }
        this.model = model;
    }

    @Override
    public void upgrade(int exp, WeaponLevelCfg levelCfg) {
        // 1. 累加经验
        int totalExp = this.getExp() + exp;
        int currentLevel = this.getLevel();
        int remainingExp = totalExp;
        int newLevel = currentLevel;
        Map<Integer, WeaponLevel> levelMap = levelCfg.levelMap();
        // 2. 获取当前等级配置
        WeaponLevel currentLevelConfig = levelMap.get(currentLevel);
        if (currentLevelConfig == null) {
            // 当前等级无配置，说明已满级或数据错误，无法升级
            return;
        }

        // 3. 循环升级：经验足够则提升等级
        while (remainingExp >= currentLevelConfig.exp()) {
            remainingExp -= currentLevelConfig.exp();
            newLevel++;
            // 获取下一级配置
            WeaponLevel nextLevelConfig = levelMap.get(newLevel);
            if (nextLevelConfig == null) {
                // 达到最高级，剩余经验丢弃
                remainingExp = 0;
                break;
            }
            currentLevelConfig = nextLevelConfig;
        }

        // 4. 如果等级发生变化，构造新的武器模型
        if (newLevel != currentLevel) {
            // 获取新等级的配置
            WeaponLevel newLevelConfig = levelMap.get(newLevel);
            if (newLevelConfig == null) {
                // 理论上不应该为 null，但若为 null 则取上一级配置
                newLevelConfig = levelMap.get(newLevel - 1);
            }
            // 创建新的模型（等级、经验、属性均更新）
            WeaponModel newModel = new WeaponModel(
                    this.getClassId(),
                    getWeaponType(),
                    newLevelConfig.attackPower(),
                    newLevelConfig.attackPercent(),
                    newLevelConfig.magicPower(),
                    newLevelConfig.magicPercent(),
                    newLevelConfig.criticalRate(),
                    newLevel, remainingExp
            );
            // 替换模型
            this.setModel(newModel);
        } else {
            // 等级未变，仅更新当前模型的经验值
            // 由于 WeaponModel 可能是不可变的，需要重新构造一个模型（经验变化）
            WeaponModel currentModel = this.model;
            WeaponModel updatedModel = new WeaponModel(
                    currentModel.classId(),
                    getWeaponType(),
                    currentModel.attackPower(),
                    currentModel.attackPercent(),
                    currentModel.magicPower(),
                    currentModel.magicPercent(),
                    currentModel.criticalRate(),
                    currentModel.level(),
                    remainingExp
            );
            this.setModel(updatedModel);
        }
    }

    @Override
    public WeaponType getWeaponType() {
        // TODO 空检查
        return model.type();
    }


    @Override
    public String getClassId() {
        return model.classId();
    }


    @Override
    public ItemType getItemType() {
        return ItemType.WEAPON;
    }

    @Override
    public int getLevel() {
        if (this.model == null) {
            return 1; // TODO 实际上需要报错的
        }
        return this.model.level();
    }

    @Override
    public int getExp() {
        if (this.model == null) {
            return 0;
        }
        return this.model.exp();
    }

    @Override
    public float getAttackPower() {
        if (this.model == null) {
            return 0;
        }
        return this.model.attackPower();
    }

    @Override
    public float getAttackPercent() {
        if (this.model == null) {
            return 0;
        }
        return this.model.attackPercent();
    }

    @Override
    public float getMagicPower() {
        if (this.model == null) {
            return 0;
        }
        return this.model.magicPower();
    }

    @Override
    public float getMagicPercent() {
        if (this.model == null) {
            return 0;
        }
        return this.model.magicPercent();
    }


    @Override
    public float getCriticalRate() {
        if (this.model == null) {
            return 0;
        }
        return this.model.criticalRate();
    }

    @Override
    public void dispose() {

    }
}
