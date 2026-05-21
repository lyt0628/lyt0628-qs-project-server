--- 轻量级状态机，支持状态(State)、事件(Event)、转换(Transition)、守卫(Guard)以及转换前后回调
--- 生命周期：new -> setContext -> registerState -> addTransition -> start(initialState) -> sendEvent/update -> stop/reset

local StateMachine = {}
StateMachine.__index = StateMachine

function StateMachine:new()
    local sm = {
        _states = {},           -- 状态名 -> { enter, update, exit }
        _transitions = {},      -- 源状态 -> { 事件名 -> { target, guard, onBefore, onAfter } }
        _current = nil,         -- 当前状态名
        _context = nil,         -- 上下文对象
        _isActive = false,      -- 状态机是否已启动
        _initialState = nil,    -- 记录初始状态，用于 reset
    }
    setmetatable(sm, self)
    return sm
end

function StateMachine:setContext(context)
    self._context = context
end

--- 注册一个状态
--- @param name string 状态名称
--- @param callbacks table { enter = function(ctx), update = function(ctx, dt), exit = function(ctx) }
function StateMachine:registerState(name, callbacks)
    self._states[name] = callbacks or {}
end

--- 添加一个转换（由事件触发）
--- @param from string 源状态名
--- @param to string 目标状态名
--- @param event string 触发事件名
--- @param options table|nil 可选配置 { guard = function(ctx), onBefore = function(ctx, event), onAfter = function(ctx, event, fromState) }
function StateMachine:addTransition(from, to, event, options)
    if not self._transitions[from] then
        self._transitions[from] = {}
    end
    self._transitions[from][event] = {
        target = to,
        guard = options and options.guard,
        onBefore = options and options.onBefore,
        onAfter = options and options.onAfter,
    }
end

--- 启动状态机，进入指定的初始状态
function StateMachine:start(initialState)
    if self._isActive then
        return
    end
    self._initialState = initialState
    self._isActive = true
    self:changeState(initialState)
end

--- 停止状态机，退出当前状态但不进入新状态，状态机变为未激活
function StateMachine:stop()
    if not self._isActive then
        return
    end
    self:_exitCurrentState()
    self._isActive = false
    self._current = nil
end

--- 重置状态机到初始状态（若已停止则重新启动，若已启动则先退出当前状态再进入初始状态）
function StateMachine:reset()
    if not self._initialState then
        return
    end
    if self._isActive then
        self:_exitCurrentState()
    end
    self._isActive = true
    self:changeState(self._initialState)
end

--- 发送事件，若状态机未激活则忽略
function StateMachine:sendEvent(event)
    if not self._isActive or not self._current then
        return false
    end
    local transMap = self._transitions[self._current]
    if not transMap then
        return false
    end
    local trans = transMap[event]
    if not trans then
        return false
    end
    local guard = trans.guard
    if guard and not guard(self._context) then
        return false
    end

    -- 转换前回调
    if trans.onBefore then
        trans.onBefore(self._context, event)
    end

    local fromState = self._current
    self:changeState(trans.target)

    -- 转换后回调
    if trans.onAfter then
        trans.onAfter(self._context, event, fromState)
    end

    return true
end

--- 内部方法：退出当前状态（不改变 _current 和 _isActive）
function StateMachine:_exitCurrentState()
    local oldState = self._current
    if oldState then
        local oldCallbacks = self._states[oldState]
        if oldCallbacks and oldCallbacks.exit then
            oldCallbacks.exit(self._context)
        end
    end
end

--- 内部方法：切换到新状态（会调用 exit/enter）
function StateMachine:changeState(newState)
    if self._current == newState then
        return
    end
    self:_exitCurrentState()
    self._current = newState
    local newCallbacks = self._states[newState]
    if newCallbacks and newCallbacks.enter then
        newCallbacks.enter(self._context)
    end
end

--- 每帧更新（仅当状态机激活时有效）
function StateMachine:update(deltaTime)
    if not self._isActive or not self._current then
        return
    end
    local callbacks = self._states[self._current]
    if callbacks and callbacks.update then
        callbacks.update(self._context, deltaTime)
    end
end

--- 获取当前状态名
function StateMachine:getState()
    return self._current
end

--- 状态机是否处于激活状态
function StateMachine:isActive()
    return self._isActive
end

return StateMachine
