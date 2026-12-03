package pt.vclubroom.identity.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.serializer.RedisSerializer;

/** E29: an unreadable stored session value reads as absent; readable ones round-trip as before. */
class TolerantSessionSerializerTests {

    private final RedisSerializer<Object> serializer = new TolerantSessionSerializer().springSessionDefaultRedisSerializer();

    @Test
    void valuesRoundTripAndUnreadableOnesReadAsAbsent() {
        assertThat(serializer.deserialize(serializer.serialize(List.of("a", "b")))).isEqualTo(List.of("a", "b"));
        assertThat(serializer.deserialize(new byte[] {(byte) 0xAC, (byte) 0xED, 0, 5, 1, 2, 3})).isNull();   // a broken stream
    }
}
