package pt.vclubroom.identity.infrastructure.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.serializer.support.SerializationFailedException;
import org.springframework.data.redis.serializer.JdkSerializationRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;

/**
 * E29: sessions are stored in Redis with Java serialization, as before. A value written by an older version that no
 * longer reads back (Spring Security ties its classes' serial version to its own, so a major upgrade changes them) is
 * treated as absent instead of failing the request: that person is simply asked to sign in again, once.
 */
@Configuration(proxyBeanMethods = false)
class TolerantSessionSerializer {

    private static final Logger log = LoggerFactory.getLogger(TolerantSessionSerializer.class);

    /** The bean name Spring Session's Redis repository picks up. */
    @Bean("springSessionDefaultRedisSerializer")
    RedisSerializer<Object> springSessionDefaultRedisSerializer() {
        RedisSerializer<Object> jdk = new JdkSerializationRedisSerializer(TolerantSessionSerializer.class.getClassLoader());
        return new RedisSerializer<>() {
            @Override
            public byte[] serialize(Object value) {
                return jdk.serialize(value);
            }

            @Override
            public Object deserialize(byte[] bytes) {
                try {
                    return jdk.deserialize(bytes);
                } catch (SerializationException | SerializationFailedException e) {
                    log.info("A stored session value no longer reads back (likely written by an older version); dropping it");
                    return null;
                }
            }
        };
    }
}
