--- 武器 Katana 的技能行为脚本， 环境准备得和 客户端的要差不多
--- l Lua 的终端资源以 l 开头
--- 在完成服务器动画后，如何把我们的伤害检测碰撞体挂载上去呢，
--- 基本上都是基于 humanoid 骨骼放置的，为目标骨骼打上 tag ，是比较好的做法
--- 一些在客户端已经实现的概念看来也需要在服务器实现一遍了 比如说挂载点。但是不必向客户端一样有完整的cine，服务器的动画只需要片段播放，不需要过渡。不需要编排


local CHARACTER_STATE_LOCOMOTION = "STATE_LOCOMOTION"
local KATANA_L1_FREEZE_TIME = 2

local elapsed_time = 0
local timer_up = false

local function beginTimer()
    timer_up = true
end

local function clearTimer()
    timer_up = false
    elasped_time = 0
end

function action1()
--    重置玩家速度
end

function action2()

end


--- katana 轻攻击技能
--- @return number 0 表示失败调用, 1 表示成功调用
function action3()
    --log.info("Lua module update!!!", S_GetDeltaTime())
    if self:isInControl() then

    else
        self:beginControl()
        self:setMoveDirection(0, 0, 0)
        beginTimer()
        self:enable()
    end

    return CODE_SUCCESS
end
function action4()
    return CODE_SUCCESS
end

function action5()
    return CODE_SUCCESS
end

function action6()
    log.info("LightAttack Commited!!!!!!!!!")

    local targets = self:getExtendedState():get("targets")

    S_Attack(self:getEntityId(), targets)
    --local targets = state:Get("targets")
    -- 先简化成给自己伤害
    -- 给目标伤害的逻辑， 把 数值参数 传递给 CombatSystem 计算伤害，由CombatSystem 负责通知伤害和死亡
    return CODE_SUCCESS
end

-- 像是受击反应，如何如何的，也是细节行为，应当在脚本中设置
function onModuleUpdate()
        if timer_up then
            elapsed_time = elapsed_time + S_GetDeltaTime()

            if elapsed_time > KATANA_L1_FREEZE_TIME then
                elapsed_time = 0
                self:endControl(CHARACTER_STATE_LOCOMOTION) -- 结束控制
                clearTimer()
                self:disable() -- 禁用 Update 生命周期
            end
        end
end