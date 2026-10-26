package cc.ddrpa.chaparral.desensitizer;

import cc.ddrpa.chaparral.annotation.Sensitive;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static cc.ddrpa.chaparral.enums.DesensitizeStrategy.IP;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 用例中的地址使用 RFC 5737、RFC 3849 文档地址段。
 */
class IpAddressDesensitizeTest {

    private static final ObjectMapper mapper = new ObjectMapper();

    @Test
    void should_desensitize_ipv4() throws JsonProcessingException {
        assertMasked("192.0.2.1", "192.0.*.*");
        assertMasked("198.51.100.14", "198.51.*.*");
        assertMasked("203.0.113.255", "203.0.*.*");
        assertMasked("0.0.0.0", "0.0.*.*");
        assertMasked("192.000.2.1", "192.000.*.*");
        assertMasked("[192.0.2.1]", "192.0.*.*");
        assertMasked("  192.0.2.10  ", "192.0.*.*");
    }

    @Test
    void should_desensitize_ipv6() throws JsonProcessingException {
        assertMasked("2001:db8:85a3:8d3:1319:8a2e:370:7344", "2001:db8:85a3:8d3:*:*:*:*");
        assertMasked("2001:0db8:85a3:0000:0000:8a2e:0370:7334", "2001:0db8:85a3:0000:*:*:*:*");
        assertMasked("2001:DB8:85A3::1", "2001:DB8:85A3:0:*:*:*:*");
        assertMasked("2001:db8::1", "2001:db8:0:0:*:*:*:*");
        assertMasked("2001:db8::", "2001:db8:0:0:*:*:*:*");
        assertMasked("2001:db8::8a2e:370:7334", "2001:db8:0:0:*:*:*:*");
        assertMasked("::1", "0:0:0:0:*:*:*:*");
        assertMasked("::", "0:0:0:0:*:*:*:*");
        assertMasked("::ffff:192.0.2.1", "0:0:0:0:*:*:*:*");
        assertMasked("0:0:0:0:0:ffff:192.0.2.1", "0:0:0:0:*:*:*:*");
        assertMasked("[2001:db8::1]", "2001:db8:0:0:*:*:*:*");
        assertMasked("fe80::1%eth0", "fe80:0:0:0:*:*:*:*");
        assertMasked("[fe80::1%eth0]", "fe80:0:0:0:*:*:*:*");
    }

    @Test
    void should_handle_invalid_blank_and_null_value() throws JsonProcessingException {
        assertMasked("192.0.2", "");
        assertMasked("192.0.2.1.2", "");
        assertMasked("192.0.256.1", "");
        assertMasked("192.0.2.1:80", "");
        assertMasked("2001:db8:::1", "");
        assertMasked("2001::db8::1", "");
        assertMasked("1:2:3:4:5:6:7:8::", "");
        assertMasked("gggg::1", "");
        assertMasked("not-an-ip", "");
        assertMasked("  ", "");
        assertEquals(
                "{\"ip\":null}",
                mapper.writeValueAsString(new IpAddress(null)));
    }

    private static void assertMasked(String ip, String expected) throws JsonProcessingException {
        assertEquals(
                "{\"ip\":\"" + expected + "\"}",
                mapper.writeValueAsString(new IpAddress(ip)));
    }

    static class IpAddress {
        @Sensitive(strategy = IP)
        public String ip;

        public IpAddress(String ip) {
            this.ip = ip;
        }
    }
}
