package icu.lyt0628.qs.api.util;


import icu.lyt0628.physics.api.math.*;
import icu.lyt0628.qs.api.dto.GenericCharacterAction;
import icu.lyt0628.qs.api.dto.GenericCharacterControllerAction;
import icu.lyt0628.qs.domain.item.UseWeaponSkillStage;
import icu.lyt0628.qs.model.item.WeaponImplementType;
import icu.lyt0628.qs.model.story.StoryPointType;
import icu.lyt0628.qs.model.util.Pair;
import icu.lyt0628.qs.proto.model.character.v1.GenericCharacterViewAction;
import icu.lyt0628.qs.proto.model.item.v1.WeaponType;
import icu.lyt0628.qs.proto.model.physics.v1.Vector2;
import icu.lyt0628.qs.proto.model.story.v1.StoryPoint;
import icu.lyt0628.qs.proto.model.v1.ContextBinding;
import icu.lyt0628.qs.proto.model.v1.EntityBinding;
import icu.lyt0628.qs.proto.model.v1.StrPair;
import icu.lyt0628.qs.proto.model.v1.Transform;
import org.apache.commons.lang3.NotImplementedException;

/**
 * DTOConvertor 用于 physics 里面那些实现不确定的类型
 */
public class DtoUtils {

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
        return WeaponType.WEAPON_TYPE_UNSPECIFIED;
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
}
