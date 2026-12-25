package cc.ddrpa.chaparral.desensitizer;

import cc.ddrpa.chaparral.annotation.Sensitive;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static cc.ddrpa.chaparral.enums.DesensitizeStrategy.BIRTHDAY;
import static org.junit.jupiter.api.Assertions.assertEquals;

class BirthdayDesensitizeTest {

    private static final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void should_desensitize() {
        assertEquals(
                "{\"birthday\":\"****-10-01\"}",
                mapper.writeValueAsString(new Birthday(LocalDate.of(1949, 10, 1))));
    }

    @Test
    void should_handle_null_value() {
        assertEquals(
                "{\"birthday\":null}",
                mapper.writeValueAsString(new Birthday(null)));
    }

    static class Birthday {
        @Sensitive(strategy = BIRTHDAY)
        public LocalDate birthday;

        public Birthday(LocalDate birthday) {
            this.birthday = birthday;
        }
    }
}