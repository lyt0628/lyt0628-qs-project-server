--- 基于表（table）的轻量级 Lua Set 实现，兼容 XLua
local Set = {}
Set.__index = Set

--- 创建一个新的 Set 实例
--- @param items table|nil 可选的初始元素表
--- @return table 新的 Set 实例
function Set:new(items)
    local s = { _items = {} }
    setmetatable(s, self)
    if items then
        for _, v in ipairs(items) do
            s:add(v)
        end
    end
    return s
end

--- 向集合中添加元素，成功返回 true，若元素已存在返回 false
function Set:add(value)
    if self._items[value] then
        return false
    end
    self._items[value] = true
    return true
end

--- 从集合中移除元素，成功返回 true，若元素不存在返回 false
function Set:remove(value)
    if not self._items[value] then
        return false
    end
    self._items[value] = nil
    return true
end

--- 检查集合是否包含指定元素
function Set:contains(value)
    return self._items[value] == true
end

--- 清空集合
function Set:clear()
    self._items = {}
end

--- 获取集合中元素的数量
function Set:size()
    local count = 0
    for _ in pairs(self._items) do
        count = count + 1
    end
    return count
end

--- 将集合转换为列表（数组）
function Set:to_list()
    local list = {}
    for k in pairs(self._items) do
        table.insert(list, k)
    end
    return list
end

--- 返回当前集合与另一个集合的并集（新集合）
function Set:union(other)
    local result = Set:new()
    for k in pairs(self._items) do
        result:add(k)
    end
    for k in pairs(other._items) do
        result:add(k)
    end
    return result
end

return Set
