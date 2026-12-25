package cc.ddrpa.chaparral.howto;

import cc.ddrpa.chaparral.Constant;
import cc.ddrpa.chaparral.annotation.Sensitive;
import cc.ddrpa.chaparral.desensitizer.IDesensitizer;
import cc.ddrpa.chaparral.enums.DesensitizeStrategy;
import cc.ddrpa.chaparral.howto.entity.Address;
import cc.ddrpa.chaparral.howto.entity.SystemUser;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HowToUseShowcaseTests {
    private static final JsonMapper mapper = JsonMapper.builder().build();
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
    void test() {
        String json = mapper.writeValueAsString(user);
        JsonNode root = mapper.readTree(json);
        assertEquals("张*三", root.get("realName").asString());
        assertEquals("3****************3", root.get("idCard").asString());
        assertEquals("622307******9940", root.get("bankAccount").asString());
        assertEquals("n***y@ddrpa.cc", root.get("email").asString());
        assertEquals("188****9941", root.get("mobile").asString());
        JsonNode address = root.get("address");
        assertEquals("浙江省", address.get("province").asString());
        assertEquals("杭州市", address.get("city").asString());
        assertEquals("西湖区桃源岭*号", address.get("detail").asString());
        assertEquals("310001", address.get("zipCode").asString());
        assertTrue(root.get("fieldShouldBeNullingOut").isNull());
    }

    @Test
    void should_fallback_to_default_mask_when_desensitizer_throws() {
        String json = mapper.writeValueAsString(new BrokenBean("secret"));
        JsonNode root = mapper.readTree(json);
        assertEquals(Constant.DEFAULT_MASK, root.get("value").asString());
    }

    public static class ThrowingDesensitizer implements IDesensitizer<String> {
        @Override
        public Object desensitize(String value) {
            throw new IllegalStateException("boom");
        }
    }

    static class BrokenBean {
        @Sensitive(strategy = DesensitizeStrategy.CUSTOM, using = ThrowingDesensitizer.class)
        public String value;

        BrokenBean(String value) {
            this.value = value;
        }
    }
}