package cc.ddrpa.chaparral;

import cc.ddrpa.chaparral.annotation.Sensitive;
import cc.ddrpa.chaparral.desensitizer.DesensitizerFactory;
import cc.ddrpa.chaparral.desensitizer.IDesensitizer;
import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.BeanProperty;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.ser.std.StdSerializer;

import java.util.Objects;

import static cc.ddrpa.chaparral.Constant.DEFAULT_MASK;

public class DesensitizeSerializer extends StdSerializer<Object> {
    private IDesensitizer desensitizer;

    public DesensitizeSerializer() {
        super(Object.class);
    }

    protected DesensitizeSerializer(Class<Object> t) {
        super(t);
    }

    protected DesensitizeSerializer(JavaType type) {
        super(type);
    }

    protected DesensitizeSerializer(Class<?> t, boolean dummy) {
        super(t, dummy);
    }

    protected DesensitizeSerializer(StdSerializer<?> src) {
        super(src);
    }

    public IDesensitizer getDesensitizer() {
        return desensitizer;
    }

    public void setDesensitizer(IDesensitizer desensitizer) {
        this.desensitizer = desensitizer;
    }

    @Override
    public void serialize(Object value, JsonGenerator gen, SerializationContext provider) throws JacksonException {
        IDesensitizer desensitizer = getDesensitizer();
        if (Objects.nonNull(desensitizer)) {
            try {
                Object masked = desensitizer.desensitize(value);
                if (masked == null) {
                    gen.writeNull();
                } else {
                    gen.writePOJO(masked);
                }
            } catch (Exception e) {
                gen.writeString(DEFAULT_MASK);
            }
        } else if (value instanceof String) {
            gen.writeString(DEFAULT_MASK);
        } else {
            gen.writePOJO(value);
        }
    }

    @Override
    public ValueSerializer<?> createContextual(SerializationContext prov, BeanProperty property) {
        if (Objects.nonNull(property)) {
            Sensitive annotation = property.getAnnotation(Sensitive.class);
            if (Objects.nonNull(annotation)) {
                DesensitizeSerializer serializer = new DesensitizeSerializer(Object.class);
                serializer.setDesensitizer(DesensitizerFactory.getDesensitizer(annotation.strategy(), annotation.using()));
                return serializer;
            }
        }
        return prov.findNullValueSerializer(property);
    }
}