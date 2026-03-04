package com.lunara.oauth.security.login;

import com.lunara.core.valid.ValidGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import java.util.List;

/**
 * @author root
 * @since 2025/12/26 9:13
 */
@Data
@Schema(description = "用户登录信息")
public class UserInfoBO {
    @Schema(description = "用户id", example = "1")
    private Long id;

    @Schema(description = "用户名", maxLength = 64, example = "admin")
    private String username;

    @Schema(description = "昵称", maxLength = 64)
    private String nickname;

    @Schema(description = "密码", maxLength = 64)
    private String password;

    @Schema(description = "性别：U-未知，M-男，W-女", maxLength = 1, example = "U")
    private String gender;

    @Schema(description = "头像地址")
    private String avatar;

    @Schema(description = "状态：0-停用，1-正常", maxLength = 1, example = "1")
    private Integer status;

    @Schema(description = "手机号", maxLength = 32)
    private String phoneNumber;

    @Schema(description = "邮箱", maxLength = 64)
    private String email;

}
