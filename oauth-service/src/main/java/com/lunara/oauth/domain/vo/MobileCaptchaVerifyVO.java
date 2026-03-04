package com.lunara.oauth.domain.vo;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 手机验证码校验参数值对象
 *
 * @author bergturing 2020/08/19 14:48
 */
@Setter
@Getter
public class MobileCaptchaVerifyVO {
    @Schema(name = "验证码Key")
    @NotBlank
    private String captchaKey;
    @Schema(name = "用户输入的验证码")
    @NotBlank
    private String captcha;
    @Schema(name = "用户手机号")
    @NotBlank
    private String phone;
    @Schema(name = "用户类型")
    private String userType;
    @Schema(name = "验证码业务范围")
    private String businessScope;

    @Override
    public String toString() {
        return "MobileCaptchaVerifyVO{" +
                "captchaKey='" + captchaKey + '\'' +
                ", captcha='" + captcha + '\'' +
                ", phone='" + phone + '\'' +
                ", userType='" + userType + '\'' +
                ", businessScope='" + businessScope + '\'' +
                '}';
    }
}