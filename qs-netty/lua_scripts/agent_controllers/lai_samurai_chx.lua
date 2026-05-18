--- lai 作为前缀， 表示 Lua 编写的 AI，
--- 后面加上 控制对象预制体的名称，无需前缀
--- 然后是状态说明，比如攻击风格之类的

local WEAPON_ID = "68e4bc3e3b96855433ec00fc"


local M = {}

function M:init()
    --local weapon_future = sandbox:createWeapon(WEAPON_ID)
    --return weapon_future
end

function M:start()
    --sandbox:equipWeapon(WEAPON_ID)
end

function M:update()
    --local direction_to_player = sandbox:direction2Player()
    --local distance_to_player = direction_to_player:magnitude()
    ----log.info("distance_to_player" .. distance_to_player)
    --if distance_to_player < 3 then
    --    sandbox:addGenericCharacterMoveAction(0, 0)
    --else
    --    sandbox:addGenericCharacterMoveAction(direction_to_player:getX() * 0.7, direction_to_player:getZ() * 0.7)
    --end
end

return M