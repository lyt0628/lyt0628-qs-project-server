---
--- Created by ASUS.
--- DateTime: 2025/10/10 19:29
---

local character_constants = require "character_states_events"

local EQUIP_FREEZE_TIME = 1.1
local UNEQUIP_FREEZE_TIME = 1.0

local M = {}

local State = {
    UNSPECIFIED = "unspecified",
    EQUIP = "equip",
    UNEQUIP = "unequip",
}

function M:new(sandbox)
    local o = {}
    setmetatable(o, self)
    self.__index = self
    o.sandbox = sandbox

    o._sword_state = State.UNSPECIFIED

    return o
end

function M:update()
    if self._sword_state == State.EQUIP then
        if self.sandbox:getElapsedTime() > EQUIP_FREEZE_TIME then
            slef.sandbox:endControl(character_constants.CHARACTER_STATE_LOCOMOTION)
            self.sandbox:disable()
            self._sword_state = State.UNSPECIFIED
        end
    elseif self._sword_state == State.UNEQUIP then
        if self.sandbox:getElapsedTime() > UNEQUIP_FREEZE_TIME then
            slef.sandbox:endControl(character_constants.CHARACTER_STATE_LOCOMOTION)
            self.sandbox:disable()
            self._sword_state = State.UNSPECIFIED
        end
    end
end

--- 装备武器
function M:action1()
    if not self:isLocomotionGrounded() then
        self.sandbox:getExtendedState():put("ok", false)
        return
    end
    self._sword_state = State.EQUIP
    self.sandbox:beginControl()
    self.sandbox:setMoveDirection(0, 0, 0)
    self.sandbox:enable()
    self.sandbox:resetTimer()
    self.sandbox:getExtendedState():put("ok", true)
end

--- 卸装武器
function M:action2()
    if not self:isLocomotionGrounded() then
        self.sandbox:getExtendedState():put("ok", false)
        return
    end
    self._sword_state = State.UNEQUIP
    self.sandbox:beginControl()
    self.sandbox:setMoveDirection(0, 0, 0)
    self.sandbox:enable()
    self.sandbox:resetTimer()
    self.sandbox:getExtendedState():put("ok", true)
end

function M:isLocomotionGrounded()
    return self.sandbox:getState() == character_constants.CHARACTER_STATE_LOCOMOTION
            and self.sandbox:isGrounded()
            and self.sandbox:isInControl()
end

return M