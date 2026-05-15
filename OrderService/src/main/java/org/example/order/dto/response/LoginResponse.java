package org.example.order.dto.response;

import lombok.Builder;
import lombok.Getter;
<<<<<<<< HEAD:src/main/java/org/example/order/dto/response/LoginResponse.java
import org.example.order.entity.Role;
========
>>>>>>>> origin/main:Prototype/src/main/java/org/example/ash/dto/response/LoginResponse.java

@Getter
@Builder
public class LoginResponse {
    private final String token;
    private final String tokenType = "Bearer";
    private final String username;
<<<<<<<< HEAD:src/main/java/org/example/order/dto/response/LoginResponse.java
    private final Role role;
========
>>>>>>>> origin/main:Prototype/src/main/java/org/example/ash/dto/response/LoginResponse.java
}
