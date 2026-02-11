local key = KEYS[1]

local max_requests = tonumber(ARGV[1])
local window_seconds = tonumber(ARGV[2])
local now = tonumber(ARGV[3])

local window_start = now - window_seconds

redis.call("ZREMRANGEBYSCORE", key, 0, window_start)

local current_count = redis.call("ZCARD", key)

if current_count >= max_requests then
    return 0
end

redis.call("ZADD", key, now, now .. "-" .. math.random())

redis.call("EXPIRE", key, window_seconds)

return 1