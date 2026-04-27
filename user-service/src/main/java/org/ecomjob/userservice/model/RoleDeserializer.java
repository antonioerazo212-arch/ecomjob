package org.ecomjob.userservice.model;


import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;

public class RoleDeserializer extends JsonDeserializer<Role> {
    @Override
    public Role deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String roleName;
        if (p.currentToken().isScalarValue()) {
            roleName = p.getValueAsString();
        } else {
            JsonNode node = p.getCodec().readTree(p);
            JsonNode nameNode = node.get("name");
            roleName = nameNode != null ? nameNode.asText(null) : null;
        }
        if (roleName == null || roleName.isBlank()) {
            throw ctxt.weirdStringException(null, Role.class, "Role name is required");
        }
        return new Role(RoleName.valueOf(roleName));
    }


}
