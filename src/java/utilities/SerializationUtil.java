package utilities;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class SerializationUtil {

    private final ObjectMapper mapper;

    public SerializationUtil() {
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
    }

    public ObjectMapper getObjectMapper() {
        return mapper;
    }
}
