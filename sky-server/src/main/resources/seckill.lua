-- 秒杀Lua脚本
local stockKey = KEYS[1]
local orderKey = KEYS[2]
local userId = ARGV[1]

-- 1. 判断库存是否充足
local stock = redis.call('get', stockKey)
if stock == nil or tonumber(stock) <= 0 then
    return 1
end

-- 2. 判断用户是否下过单
if redis.call('sismember', orderKey, userId) == 1 then
    return 2
end

-- 3. 预减库存
redis.call('decr', stockKey)

-- 4. 保存用户
redis.call('sadd', orderKey, userId)

return 0