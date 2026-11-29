
package com.shopledger.auth.dto;

import com.shopledger.user.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserInfoResponse {

    private Long userId;
    private String fullName;
    private String email;
    private UserRole role;
    private String shopCode;
    private String shopName;
}
