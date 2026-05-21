--- 武器 Katana 的技能行为脚本， 环境准备得和 客户端的要差不多
--- l Lua 的终端资源以 l 开头
--- 在完成服务器动画后，如何把我们的伤害检测碰撞体挂载上去呢，
--- 基本上都是基于 humanoid 骨骼放置的，为目标骨骼打上 tag ，是比较好的做法
--- 一些在客户端已经实现的概念看来也需要在服务器实现一遍了 比如说挂载点。但是不必向客户端一样有完整的cine，服务器的动画只需要片段播放，不需要过渡。不需要编排
local character_constants = require 'character_states_events'
local SwordWeaponModule = require 'sword_weapon_module'

local KATANA_L1_FREEZE_TIME = 2

local M = SwordWeaponModule:new(sandbox)

local State = {
    UNSPECIFIED = 0,
    L1 = 1,
}

local state = State.UNSPECIFIED;

--- katana 轻攻击技能
function M:action3()
    --log.info("Lua module update!!!", S_GetDeltaTime())
    if not sandbox:isInControl() then
        sandbox:beginControl()
        sandbox:setMoveDirection(0, 0, 0)
        sandbox:enable()
        sandbox:resetTimer()
        state = State.L1
    end

end

-- 伤害计算
function M:action6()
    log.info("LightAttack Committed!")
    local targets = sandbox:getExtendedState():get("targets")
    local attackerId = sandbox:getEntityId()

    -- 伤害函数：攻击力
    local damageFunc = ne.combat.damageFuncs.attackPowerPercent(1.2)

    -- 构建攻击上下文（直接使用 AttackContext 构造器）
    local ctx = ne.combat.AttackContext(damageFunc)

    -- 执行攻击
    ne.combat.api.attack(attackerId, targets, ctx)

end

-- 像是受击反应，如何如何的，也是细节行为，应当在脚本中设置
function M:update()
    SwordWeaponModule.update(self)
    if state == State.L1 then
        if sandbox:getElapsedTime() > KATANA_L1_FREEZE_TIME then
            sandbox:endControl(character_constants.CHARACTER_STATE_LOCOMOTION)
            sandbox:disable()
            state = State.UNSPECIFIED
        end
    end

end

return M