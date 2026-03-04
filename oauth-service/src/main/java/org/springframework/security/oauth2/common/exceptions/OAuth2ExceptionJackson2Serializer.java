package org.springframework.security.oauth2.common.exceptions;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import com.lunara.core.message.MessageAccessor;
import com.lunara.oauth.security.exception.CustomAuthenticationException;
import com.lunara.oauth.security.exception.ErrorWithTimesException;
import com.lunara.oauth.security.util.LoginUtil;
import org.springframework.security.oauth2.core.OAuth2AuthorizationException;
import org.springframework.web.util.HtmlUtils;

import java.io.IOException;
import java.io.Serial;

/**
 * OAuth2 异常序列化器
 * 替代旧版基于 spring-security-oauth2 的 OAuth2Exception 序列化
 * 新版基于 Spring Security 5.x+ 的 OAuth2AuthorizationException
 *
 * @author bojiangzhou 2019/06/02
 * @updated 迁移至 Spring Security 5.x+
 */
public class OAuth2ExceptionJackson2Serializer extends StdSerializer<OAuth2AuthorizationException> {

    @Serial
    private static final long serialVersionUID = -2984969822506915347L;

    public OAuth2ExceptionJackson2Serializer() {
        super(OAuth2AuthorizationException.class);
    }

    @Override
    public void serialize(OAuth2AuthorizationException value, JsonGenerator jgen, SerializerProvider provider)
            throws IOException {
        jgen.writeStartObject();

        String errorCode = value.getError().getErrorCode();
        jgen.writeStringField("error", errorCode);

        String errorMessage = value.getMessage();
        if (errorMessage != null) {
            errorMessage = HtmlUtils.htmlEscape(errorMessage);
        }
        jgen.writeStringField("error_description", errorMessage);
        jgen.writeBooleanField("success", false);
        jgen.writeStringField("code", errorMessage);

        // 错误次数（CustomAuthenticationException 扩展）
        Object[] parameters = null;
        if (value.getCause() instanceof CustomAuthenticationException ex) {
            parameters = ex.getParameters();
        }

        // 登录错误次数和剩余次数（ErrorWithTimesException 扩展）
        if (value.getCause() instanceof ErrorWithTimesException ex) {
            jgen.writeStringField("errorTimes", String.valueOf(ex.getErrorTimes()));
            jgen.writeStringField("surplusTimes", String.valueOf(ex.getSurplusTimes()));
        }

        jgen.writeStringField("message",
                MessageAccessor.getMessage(errorMessage, parameters, LoginUtil.getLanguageLocale()).desc());

        jgen.writeEndObject();
    }
}