--- rx_value.lua
--- 响应式值、计算属性、副作用、响应式对象

local M = {}

-- ========== 全局依赖管理 ==========
local activeEffect = nil
local effectStack = {}
local nextId = 0
local function getNextId()
    nextId = nextId + 1
    return nextId
end

-- ========== Ref 实现 ==========
local Ref = {}
Ref.__index = Ref

function Ref:get()
    if activeEffect then
        activeEffect:addDep(self)
    end
    return self._value
end

function Ref:set(newValue)
    if self._value == newValue then
        return
    end
    self._value = newValue
    if self._deps then
        local depsCopy = {}
        for i, dep in ipairs(self._deps) do
            depsCopy[i] = dep
        end
        for _, dep in ipairs(depsCopy) do
            dep:run()
        end
    end
end

function Ref:addDep(effect)
    if not self._deps then
        self._deps = {}
    end
    for _, e in ipairs(self._deps) do
        if e == effect then
            return
        end
    end
    table.insert(self._deps, effect)
end

function M.ref(initialValue)
    local self = setmetatable({}, Ref)
    self._value = initialValue
    self._id = getNextId()
    return self
end

function M.isRef(val)
    return getmetatable(val) == Ref
end

function M.unwrap(val)
    if M.isRef(val) then
        return val:get()
    end
    return val
end

-- ========== 计算属性 Computed ==========
local ComputedRef = {}
ComputedRef.__index = ComputedRef

function ComputedRef:get()
    if activeEffect then
        activeEffect:addDep(self)
    end
    if not self._dirty then
        return self._cachedValue
    end
    local prevEffect = activeEffect
    activeEffect = nil
    self._cachedValue = self._getter()
    self._dirty = false
    activeEffect = prevEffect
    return self._cachedValue
end

function ComputedRef:notifyDirty()
    if self._dirty then
        return
    end
    self._dirty = true
    if self._deps then
        local depsCopy = {}
        for i, dep in ipairs(self._deps) do
            depsCopy[i] = dep
        end
        for _, dep in ipairs(depsCopy) do
            dep:run()
        end
    end
end

function ComputedRef:addDep(effect)
    if not self._deps then
        self._deps = {}
    end
    for _, e in ipairs(self._deps) do
        if e == effect then
            return
        end
    end
    table.insert(self._deps, effect)
end

function M.computed(getter)
    local self = setmetatable({}, ComputedRef)
    self._getter = getter
    self._dirty = true
    self._cachedValue = nil
    self._id = getNextId()

    local function setupDeps()
        local prevEffect = activeEffect
        local effectObj = {
            run = function()
                self:notifyDirty()
            end,
            addDep = function(_, dep)
                dep:addDep(effectObj)
            end
        }
        activeEffect = effectObj
        self._getter()
        activeEffect = prevEffect
    end
    self._setupDeps = setupDeps
    return self
end

local originalComputedGet = ComputedRef.get
ComputedRef.get = function(self)
    if self._setupDeps then
        self._setupDeps()
        self._setupDeps = nil
    end
    return originalComputedGet(self)
end

-- ========== Effect 副作用 ==========
local Effect = {}
Effect.__index = Effect

function Effect:run()
    if self._running then
        return
    end
    self._running = true

    if self._deps then
        for _, dep in ipairs(self._deps) do
            if dep and dep._deps then
                for i, e in ipairs(dep._deps) do
                    if e == self then
                        table.remove(dep._deps, i)
                        break
                    end
                end
            end
        end
        self._deps = {}
    end

    local prevEffect = activeEffect
    activeEffect = self
    table.insert(effectStack, self)

    local success, err = pcall(self._fn)
    if not success then
        print("[rx_value] Effect error:", err)
    end

    table.remove(effectStack)
    activeEffect = prevEffect
    self._running = false
end

function Effect:addDep(dep)
    if not self._deps then
        self._deps = {}
    end
    for _, d in ipairs(self._deps) do
        if d == dep then
            return
        end
    end
    table.insert(self._deps, dep)
    dep:addDep(self)
end

function M.watchEffect(fn)
    local effect = setmetatable({}, Effect)
    effect._fn = fn
    effect._running = false
    effect._deps = nil
    effect:run()
    return function()
        if effect._deps then
            for _, dep in ipairs(effect._deps) do
                if dep and dep._deps then
                    for i, e in ipairs(dep._deps) do
                        if e == effect then
                            table.remove(dep._deps, i)
                            break
                        end
                    end
                end
            end
            effect._deps = nil
        end
    end
end

function M.watch(source, callback, options)
    local getter
    if type(source) == "function" then
        getter = source
    elseif M.isRef(source) then
        getter = function()
            return source:get()
        end
    elseif type(source) == "table" then
        getter = function()
            local res = {}
            for i, s in ipairs(source) do
                res[i] = M.isRef(s) and s:get() or s
            end
            return res
        end
    else
        error("watch source must be a Ref, a function, or an array of Refs")
    end

    local oldValue
    local firstRun = true
    return M.watchEffect(function()
        local newValue = getter()
        if firstRun then
            oldValue = newValue
            firstRun = false
            if options and options.immediate then
                callback(newValue, nil)
            end
        else
            local changed = false
            if type(newValue) == "table" and type(oldValue) == "table" then
                if #newValue ~= #oldValue then
                    changed = true
                else
                    for i, v in ipairs(newValue) do
                        if v ~= oldValue[i] then
                            changed = true
                            break
                        end
                    end
                end
            else
                changed = newValue ~= oldValue
            end
            if changed then
                callback(newValue, oldValue)
                oldValue = newValue
            end
        end
    end)
end

-- ========== Reactive (深层响应式对象，深度预创建子代理) ==========
local reactiveCache = setmetatable({}, { __mode = "k" })

local function isPlainTable(v)
    return type(v) == "table" and getmetatable(v) == nil
end

local function createReactive(target, onChange)
    if type(target) ~= "table" then
        return target
    end
    if getmetatable(target) and getmetatable(target).__isReactive then
        return target
    end
    if reactiveCache[target] then
        return reactiveCache[target]
    end

    local refs = {}
    local proxy = {}

    -- 预创建嵌套子代理
    for key, value in pairs(target) do
        if isPlainTable(value) then
            local subProxy = createReactive(value, onChange)
            refs[key] = subProxy
        end
    end

    local mt = {
        __isReactive = true,
        __index = function(_, key)
            local val = refs[key]
            if val ~= nil then
                if M.isRef(val) then
                    return val:get()
                else
                    return val
                end
            end
            local rawVal = target[key]
            if rawVal == nil then
                return nil
            end
            if isPlainTable(rawVal) then
                local subProxy = createReactive(rawVal, onChange)
                refs[key] = subProxy
                return subProxy
            else
                local r = M.ref(rawVal)
                refs[key] = r
                if onChange then
                    M.watchEffect(function()
                        r:get()
                        onChange()
                    end)
                end
                return r:get()
            end
        end,
        __newindex = function(_, key, value)
            local existing = refs[key]
            local newVal = value
            if isPlainTable(value) then
                newVal = createReactive(value, onChange)
            end
            if existing then
                if M.isRef(existing) then
                    existing:set(newVal)
                else
                    refs[key] = newVal
                    target[key] = value
                    if onChange then
                        onChange()
                    end
                end
            else
                local r = M.ref(newVal)
                refs[key] = r
                target[key] = value
                if onChange then
                    M.watchEffect(function()
                        r:get()
                        onChange()
                    end)
                end
                if onChange then
                    onChange()
                end
            end
        end,
        __pairs = function()
            return function(t, key)
                local nextKey = next(target, key)
                if nextKey ~= nil then
                    return nextKey, t[nextKey]
                end
                return nil
            end
        end,
        __len = function()
            return #target
        end,
    }
    setmetatable(proxy, mt)
    reactiveCache[target] = proxy
    return proxy
end

function M.reactive(tbl, onChange)
    if type(tbl) ~= "table" then
        error("reactive expects a table")
    end
    return createReactive(tbl, onChange)
end

function M.isReactive(val)
    local mt = getmetatable(val)
    return mt and mt.__isReactive == true
end

return M
