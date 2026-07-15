package org.ecomjob.userservice.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Role granted to a user.")
public enum RoleName {
    ROLE_CUSTOMER,
    ROLE_SELLER,
    ROLE_ADMIN
}
