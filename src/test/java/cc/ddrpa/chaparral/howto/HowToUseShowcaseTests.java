package cc.ddrpa.chaparral.howto;

import cc.ddrpa.chaparral.howto.entity.Address;
import cc.ddrpa.chaparral.howto.entity.SystemUser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HowToUseShowcaseTests {
    private static final ObjectMapper mapper = new ObjectMapper();
    private static final Integer THE_ANSWER_TO_LIFE_THE_UNIVERSE_AND_EVERYTHING = 42;
    private static final SystemUser user = new SystemUser()
            .setRealName("张三")
            .setIdCard("330106190103070133")
            .setBankAccount("6223071354746919940")
            .setEmail("no_reply@ddrpa.cc")
            .setMobile("18824769941")
            .setAddress(new Address("浙江省", "杭州市", "西湖区桃源岭1号", "310001"))
            .setFieldShouldBeNullingOut(THE_ANSWER_TO_LIFE_THE_UNIVERSE_AND_EVERYTHING);


    @Test
    void test() throws JsonProcessingException {
        String json = mapper.writeValueAsString(user);
        JsonNode root = mapper.readTree(json);
        assertEquals("张*三", root.get("realName").asText());
        assertEquals("3****************3", root.get("idCard").asText());
        assertEquals("622307******9940", root.get("bankAccount").asText());
        assertEquals("n***y@ddrpa.cc", root.get("email").asText());
        assertEquals("188****9941", root.get("mobile").asText());
        JsonNode address = root.get("address");
        assertEquals("浙江省", address.get("province").asText());
        assertEquals("杭州市", address.get("city").asText());
        assertEquals("西湖区桃源岭*号", address.get("detail").asText());
        assertEquals("310001", address.get("zipCode").asText());
        assertTrue(root.get("fieldShouldBeNullingOut").isNull());
    }
}