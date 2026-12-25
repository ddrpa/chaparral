package cc.ddrpa.chaparral.desensitizer;

import cc.ddrpa.chaparral.annotation.Sensitive;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;

import static cc.ddrpa.chaparral.enums.DesensitizeStrategy.CELL;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 本测试用例中使用的手机号均为虚拟号码，使用在线工具随机生成
 */
class CellPhoneNumberDesensitizeTest {

    private static final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void should_desensitize() {
        String original = "18824769941";
        assertEquals(
                "{\"cell\":\"188****9941\"}",
                mapper.writeValueAsString(new CellNumber(original)));
    }

    @Test
    void should_handle_blank_and_null_value() {
        assertEquals(
                "{\"cell\":\"\"}",
                mapper.writeValueAsString(new CellNumber("  ")));
        assertEquals(
                "{\"cell\":null}",
                mapper.writeValueAsString(new CellNumber(null)));
    }

    static class CellNumber {
        @Sensitive(strategy = CELL)
        public String cell;

        public CellNumber(String cell) {
            this.cell = cell;
        }
    }
}