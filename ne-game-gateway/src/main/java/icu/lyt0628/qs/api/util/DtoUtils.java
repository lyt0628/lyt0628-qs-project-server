package icu.lyt0628.qs.api.util;


import icu.lyt0628.physics.api.math.*;
import icu.lyt0628.qs.api.dto.GenericCharacterAction;
import icu.lyt0628.qs.api.dto.GenericCharacterControllerAction;
import icu.lyt0628.qs.core.domain.item.UseWeaponSkillStage;
import icu.lyt0628.qs.model.item.WeaponImplementType;
import icu.lyt0628.qs.model.quest.QuestCategory;
import icu.lyt0628.qs.model.story.StoryPointType;
import icu.lyt0628.qs.model.util.Pair;
import icu.lyt0628.qs.proto.model.character.v1.GenericCharacterViewAction;
import icu.lyt0628.qs.proto.model.item.v1.*;
import icu.lyt0628.qs.proto.model.physics.v1.Vector2;
import icu.lyt0628.qs.proto.model.player.v1.QuestState;
import icu.lyt0628.qs.proto.model.story.v1.StoryPoint;
import icu.lyt0628.qs.proto.model.v1.StrPair;
import icu.lyt0628.qs.proto.model.v1.Transform;
import org.apache.commons.lang3.NotImplementedException;

/**
 * DTOConvertor 用于 physics 里面那些实现不确定的类型
 */
public class DtoUtils {



    public static ItemType convert(icu.lyt0628.qs.model.item.ItemType type){
        if(type == icu.lyt0628.qs.model.item.ItemType.WEAPON){
            return ItemType.ITEM_TYPE_WEAPON;
        }else if(type == icu.lyt0628.qs.model.item.ItemType.PROP){
            return ItemType.ITEM_TYPE_PROP;
        } else if (type == icu.lyt0628.qs.model.item.ItemType.ARMOR) {
            return ItemType.ITEM_TYPE_ARMOR;
        } else {
            throw new NotImplementedException();
        }
    }

    public static GenericCharacterAction convert(icu.lyt0628.qs.proto.model.character.v1.GenericCharacterAction action){
        if(action == icu.lyt0628.qs.proto.model.character.v1.GenericCharacterAction.GENERIC_CHARACTER_ACTION_LIGHT_ATTACK){
            return GenericCharacterAction.USE_WEAPON_LIGHT_ATTACK;
        }else {
            throw new NotImplementedException();
        }
    }

    public static StrPair convert(Pair<String, String> p){
        return StrPair.newBuilder()
                .setFirst(p.getFirst())
                .setSecond(p.getSecond())
                .build();
    }

    // TODO
    public static WeaponType convert(icu.lyt0628.qs.model.item.WeaponType type){
        if(type == icu.lyt0628.qs.model.item.WeaponType.SWORD){
            return WeaponType.WEAPON_TYPE_SWORD;
        }else {
            return WeaponType.WEAPON_TYPE_UNSPECIFIED;
        }

    }

    public static PropImplementType convert(icu.lyt0628.qs.model.item.PropImplementType implementType){
        if(implementType == icu.lyt0628.qs.model.item.PropImplementType.HP_EFFECT_PROP){
            return PropImplementType.PROP_IMPLEMENT_TYPE_HP_EFFECT_PROP;
        }else if (implementType == icu.lyt0628.qs.model.item.PropImplementType.SIMPLE_MODULE_PROP){
            return PropImplementType.PROP_IMPLEMENT_TYPE_SIMPLE_MODULE_PROP;
        }
        throw new NotImplementedException();
    }

    public static icu.lyt0628.qs.proto.model.item.v1.WeaponImplementType convert(WeaponImplementType implementType){
        if(implementType == WeaponImplementType.SIMPLE_MODULE_WEAPON){
            return icu.lyt0628.qs.proto.model.item.v1.WeaponImplementType.WEAPON_IMPLEMENT_TYPE_SIMPLE_MODULE_WEAPON;
        }
        throw new NotImplementedException();
    }

    public static StoryPoint.StoryPointType convert(StoryPointType type){
        if(type == StoryPointType.PERFORMANCE){
            return StoryPoint.StoryPointType.STORY_POINT_TYPE_PERFORMANCE;
        } else if (type == StoryPointType.UNTIL_DEFEAT) {
            return StoryPoint.StoryPointType.STORY_POINT_TYPE_UNTIL_DEFEAT;
        } else if (type == StoryPointType.UNTIL_POSITION) {
            return StoryPoint.StoryPointType.STORY_POINT_TYPE_UNTIL_POSITION;
        }
        throw new NotImplementedException();
    }

    public static icu.lyt0628.physics.api.math.Vector2 convert(Vector2 v){
        if(v == null){
            return new Vector2Impl();
        }
        return new Vector2Impl(v.getX(), v.getY());
    }

    public static icu.lyt0628.qs.proto.model.physics.v1.Vector3 convert(Vector3 v) {
        if(v == null){
            v = Vector3Impl.zero;
        }

        return icu.lyt0628.qs.proto.model.physics.v1.Vector3.newBuilder()
                .setX(v.getX())
                .setY(v.getY())
                .setZ(v.getZ())
                .build();
    }

    public static icu.lyt0628.qs.proto.model.physics.v1.Vector2 convert(icu.lyt0628.physics.api.math.Vector2 v) {
        if(v == null) {
            v = Vector2Impl.zero;
        }

        return icu.lyt0628.qs.proto.model.physics.v1.Vector2.newBuilder()
                .setX(v.getX())
                .setY(v.getY())
                .build();
    }


    public static icu.lyt0628.qs.proto.model.physics.v1.Quaternion convert(Quaternion q) {
        return icu.lyt0628.qs.proto.model.physics.v1.Quaternion.newBuilder()
                .setX(q.getX())
                .setY(q.getY())
                .setZ(q.getZ())
                .setW(q.getW())
                .build();
    }


    public static Vector3 convert(icu.lyt0628.qs.proto.model.physics.v1.Vector3 v) {
        return new Vector3Impl(v.getX(),v.getY(), v.getZ());
    }

    public static Quaternion convert(icu.lyt0628.qs.proto.model.physics.v1.Quaternion q) {
        return new QuaternionImpl(q.getX(), q.getY(), q.getZ(), q.getW());
    }

    public static UseWeaponSkillStage convert(icu.lyt0628.qs.proto.model.item.v1.UseWeaponSkillStage stage){
        if(stage == icu.lyt0628.qs.proto.model.item.v1.UseWeaponSkillStage.USE_WEAPON_SKILL_STAGE_TRIGGER){
            return UseWeaponSkillStage.TRIGGER;
        }else {
            return UseWeaponSkillStage.COMMIT;
        }
    }

    public static GenericCharacterViewAction convert(icu.lyt0628.qs.api.dto.GenericCharacterViewAction action){
        if(action == icu.lyt0628.qs.api.dto.GenericCharacterViewAction.SET_MOVE_DIRECTION){
            return GenericCharacterViewAction.GENERIC_CHARACTER_VIEW_ACTION_SET_MOVE_DIRECTION;
        }
        else if(action == icu.lyt0628.qs.api.dto.GenericCharacterViewAction.SET_DEAD){
            return GenericCharacterViewAction.GENERIC_CHARACTER_VIEW_ACTION_SET_DEAD;
        }else {
            throw new NotImplementedException();
        }
    }

    public static GenericCharacterControllerAction convert(icu.lyt0628.qs.proto.model.character.v1.GenericCharacterViewAction type){
        if(type == GenericCharacterViewAction.GENERIC_CHARACTER_VIEW_ACTION_SET_MOVE_DIRECTION){
            return GenericCharacterControllerAction.SET_MOVE_DIRECTION;
        } else if (type == GenericCharacterViewAction.GENERIC_CHARACTER_VIEW_ACTION_DODGE) {
            return GenericCharacterControllerAction.DODGE;
        } else if(type == GenericCharacterViewAction.GENERIC_CHARACTER_VIEW_ACTION_USE_WEAPON_SKILL_A){
            return GenericCharacterControllerAction.WEAPON_SKILL_A;
        } else if (type == GenericCharacterViewAction.GENERIC_CHARACTER_VIEW_ACTION_SET_DEAD) {
            return GenericCharacterControllerAction.SET_DEAD;
        } else {
            // TODO 异常处理
            return null;
        }
    }
    public static icu.lyt0628.qs.proto.model.physics.v1.Quaternion convert(icu.lyt0628.qs.model.math.Quaternion q){
        if(q == null){
            return icu.lyt0628.qs.proto.model.physics.v1.Quaternion.newBuilder()
                    .setX(0).setY(0).setZ(0).setW(1)
                    .build();
        }
        return icu.lyt0628.qs.proto.model.physics.v1.Quaternion.newBuilder()
                .setX(q.getX()).setY(q.getY()).setZ(q.getZ()).setW(q.getW())
                .build();
    }

    public static icu.lyt0628.qs.proto.model.physics.v1.Vector3 convert(icu.lyt0628.qs.model.math.Vector3 v) {
        if(v == null){
            return icu.lyt0628.qs.proto.model.physics.v1.Vector3.newBuilder()
                    .setX(0).setY(0).setZ(0).build();
        }
        return icu.lyt0628.qs.proto.model.physics.v1.Vector3.newBuilder()
                .setX(v.getX()).setY(v.getY()).setZ(v.getZ()).build();
    }

    public static Transform convert(icu.lyt0628.qs.model.math.Transform t){
        if(t == null){
            throw new IllegalArgumentException();
        }

        return Transform.newBuilder()
                .setPosition(convert(t.getPos()))
                .setRotation(convert(t.getRot())).build();
    }

    public static icu.lyt0628.qs.proto.model.quest.v1.QuestType convert(QuestCategory type) {
        if (type == null) return null;
        switch (type) {
            case MAIN: return icu.lyt0628.qs.proto.model.quest.v1.QuestType.MAIN;
            case SIDE: return icu.lyt0628.qs.proto.model.quest.v1.QuestType.SIDE;
            case DAILY: return icu.lyt0628.qs.proto.model.quest.v1.QuestType.DAILY;
            default: throw new IllegalArgumentException("Unknown QuestType: " + type);
        }
    }
    public static icu.lyt0628.qs.proto.model.quest.v1.RewardType convert(icu.lyt0628.qs.model.reward.RewardType type) {
        if (type == null) return null;
        switch (type) {
            case EXP: return icu.lyt0628.qs.proto.model.quest.v1.RewardType.EXP;
            case WEAPON: return icu.lyt0628.qs.proto.model.quest.v1.RewardType.WEAPON;
            case NEW_WEAPON: return icu.lyt0628.qs.proto.model.quest.v1.RewardType.NEW_WEAPON;
            case PROP: return icu.lyt0628.qs.proto.model.quest.v1.RewardType.PROP;
            case EQUIPMENT_MATERIAL: return icu.lyt0628.qs.proto.model.quest.v1.RewardType.EQUIPMENT_MATERIAL;
            case CHARACTER_MATERIAL: return icu.lyt0628.qs.proto.model.quest.v1.RewardType.CHARACTER_MATERIAL;
            default: throw new IllegalArgumentException("Unknown RewardType: " + type);
        }
    }

    public static icu.lyt0628.qs.proto.model.quest.v1.AcceptableQuestImplementType convert(icu.lyt0628.qs.model.quest.AcceptableQuestImplementType implementType) {
        if (implementType == null) return null;
        switch (implementType) {
            case CHAPTER: return icu.lyt0628.qs.proto.model.quest.v1.AcceptableQuestImplementType.CHAPTER;
            case EVENT: return icu.lyt0628.qs.proto.model.quest.v1.AcceptableQuestImplementType.EVENT;
            default: throw new IllegalArgumentException("Unknown AcceptableQuestImplementType: " + implementType);
        }
    }

    public static icu.lyt0628.qs.proto.model.player.v1.QuestState convert(icu.lyt0628.qs.model.quest.QuestState state) {
        if (state == null) return null;
        switch (state) {
            case LOCKED:      return QuestState.QUEST_STATE_LOCKED;
            case NOT_STARTED: return QuestState.QUEST_STATE_NOT_STARTED;
            case ACTIVE:      return QuestState.QUEST_STATE_ACTIVE;
            case COMPLETED:   return QuestState.QUEST_STATE_COMPLETED;
            case CLAIMED:     return QuestState.QUEST_STATE_CLAIMED;
            case FAILED:      return QuestState.QUEST_STATE_FAILED;
            case EXPIRED:     return QuestState.QUEST_STATE_EXPIRED;
            default: throw new IllegalArgumentException("Unknown QuestState: " + state);
        }
    }

    public static ArmorSlot convert(icu.lyt0628.qs.model.item.ArmorSlot slot) {
        if (slot == null) return ArmorSlot.ARMOR_SLOT_UNSPECIFIED;
        return switch (slot) {
            case HEAD -> ArmorSlot.ARMOR_SLOT_HEAD;
            case Chest ->ArmorSlot.ARMOR_SLOT_BODY;
            case LEGS -> ArmorSlot.ARMOR_SLOT_LEG;
            case FEET -> ArmorSlot.ARMOR_SLOT_FOOT;
        };
    }

    public static ArmorType convert(icu.lyt0628.qs.model.item.ArmorType armorType) {
        if(armorType == null) return ArmorType.ARMOR_TYPE_UNSPECIFIED;
        return switch (armorType){
            case HELMET -> ArmorType.ARMOR_TYPE_HELMET;
        };
    }
}
