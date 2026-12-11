package com.farevoya.chat.search.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Component
import java.time.Duration

interface SearchSessionStore {
    fun get(key: String): SearchSession?
    fun save(key: String, session: SearchSession, ttl: Duration)
    fun delete(key: String)
}

@Component
class RedisSearchSessionStore(
    private val redis: StringRedisTemplate,
    private val objectMapper: ObjectMapper
) : SearchSessionStore {
    override fun get(key: String): SearchSession? = redis.opsForValue().get(redisKey(key))?.let {
        objectMapper.readValue(it, SearchSession::class.java)
    }

    override fun save(key: String, session: SearchSession, ttl: Duration) {
        redis.opsForValue().set(redisKey(key), objectMapper.writeValueAsString(session), ttl)
    }

    override fun delete(key: String) {
        redis.delete(redisKey(key))
    }

    private fun redisKey(sessionKey: String): String = "farevoya:chat:search-session:$sessionKey"
}
