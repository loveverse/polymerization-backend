package com.lunara.oauth.api.controller.v1;

import io.choerodon.core.exception.CommonException;
import io.swagger.annotations.ApiParam;
import org.apache.commons.lang3.StringUtils;
import com.lunara.core.base.BaseConstants;
import com.lunara.core.base.BaseController;
import com.lunara.core.captcha.CaptchaImageHelper;
import com.lunara.core.captcha.CaptchaResult;
import com.lunara.core.exception.MessageException;
import com.lunara.core.message.MessageAccessor;
import com.lunara.core.user.UserType;
import com.lunara.core.util.CheckStrength;
import com.lunara.core.util.Regexs;
import com.lunara.core.util.Results;
import com.lunara.oauth.api.dto.Result;
import com.lunara.oauth.domain.entity.User;
import com.lunara.oauth.domain.repository.UserRepository;
import com.lunara.oauth.domain.service.PasswordService;
import com.lunara.oauth.domain.service.UserCaptchaService;
import com.lunara.oauth.domain.vo.MobileCaptchaVerifyVO;
import com.lunara.oauth.infra.constant.Constants;
import com.lunara.oauth.infra.encrypt.EncryptClient;
import com.lunara.oauth.security.constant.SecurityAttributes;
import com.lunara.oauth.security.util.LoginUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * 修改密码
 *
 * @author bojiangzhou 2019/03/04
 */
@Controller("passwordController.v1")
@RequestMapping("/password")
@ApiIgnore
public class PasswordController extends BaseController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordController.class);

    @Autowired
    private CaptchaImageHelper captchaImageHelper;
    @Autowired
    private UserCaptchaService userCaptchaService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordService passwordService;
    @Autowired
    private EncryptClient encryptClient;

    private static final String ERROR_ACCOUNT = "error.account";
    private static final String ERROR_CAPTCHA = "error.captcha";

    private static final String RESET_ACCOUNT = "RESET_PASSWORD_ACCOUNT";
    private static final String RESET_ACCOUNT_CROWN = "RESET_PASSWORD_CROWN";

    private static final String USER_ORGANIZATION_ID = "organizationId";
    private static final String USER_NAME = "loginName";

    /**
     * 获取图片验证
     */
    @GetMapping("/captcha.jpg")
    public void createCaptcha(HttpServletResponse response) {
        captchaImageHelper.generateAndWriteCaptchaImage(response, Constants.APP_CODE);
    }

    /**
     * 下一步
     */
    @GetMapping("/next")
    @ResponseBody
    public ResponseEntity<Result> validateAccountAndNext(
            HttpServletRequest request,
            HttpSession session,
            @ApiParam("国际冠码，默认+86") @RequestParam(defaultValue = BaseConstants.DEFAULT_CROWN_CODE) String internationalTelCode,
            String account,
            String captcha) {
        session.removeAttribute(RESET_ACCOUNT);
        session.removeAttribute(RESET_ACCOUNT_CROWN);

        if (StringUtils.isBlank(account)) {
            return Results.success(new Result(false, ERROR_ACCOUNT, MessageAccessor.getMessage("hoth.warn.phoneOrEmailNotnull", LoginUtil.getLanguageLocale()).desc()));
        }
        if (StringUtils.isBlank(captcha)) {
            return Results.success(new Result(false, ERROR_CAPTCHA, MessageAccessor.getMessage("hoth.warn.captchaNotnull", LoginUtil.getLanguageLocale()).desc()));
        }
        CaptchaResult captchaResult = captchaImageHelper.checkCaptcha(request, captcha, Constants.APP_CODE);
        if (!captchaResult.isSuccess()) {
            return Results.success(new Result(false, ERROR_CAPTCHA, captchaResult.getMessage()));
        }

        User user = userRepository.selectUserByPhoneOrEmail(account, UserType.ofDefault());
        if (user == null) {
            return Results.success(new Result(false, ERROR_ACCOUNT, MessageAccessor.getMessage("hoth.warn.phoneOrEmailNotFound", LoginUtil.getLanguageLocale()).desc()));
        }
        if (user.getLdap()) {
            return Results.success(new Result(false, ERROR_ACCOUNT, MessageAccessor.getMessage("hoth.warn.ldapCannotChangePassword", LoginUtil.getLanguageLocale()).desc()));
        }
        // 用户名和组织Id 用于获取密码校验规则
        Map<String, Object> map = new HashMap<>();
        map.put(USER_ORGANIZATION_ID, user.getOrganizationId());
        map.put(USER_NAME, account);
        session.setAttribute(RESET_ACCOUNT, account);
        session.setAttribute(RESET_ACCOUNT_CROWN, internationalTelCode);
        Result result = new Result(true);
        result.setData(map);
        return Results.success(result);
    }

    /**
     * 给用户手机/邮箱发送验证码
     */
    @GetMapping("/send-captcha")
    @ResponseBody
    public ResponseEntity<Result> sendUserAccountCaptcha(
            HttpSession session,
            @RequestParam(required = false) String userType,
            @RequestParam(required = false) String businessScope) throws IOException {
        String account = (String) session.getAttribute(RESET_ACCOUNT);
        String internationalTelCode = (String) session.getAttribute(RESET_ACCOUNT_CROWN);
        if (StringUtils.isBlank(account)) {
            return Results.success(new Result(false, MessageAccessor.getMessage("hoth.warn.phoneOrEmailNotnull", LoginUtil.getLanguageLocale()).desc()));
        }

        CaptchaResult captchaResult = null;
        if (Regexs.isEmail(account)) {
            captchaResult = userCaptchaService.sendEmailCaptcha(account, UserType.ofDefault(userType), businessScope);
        } else if (Regexs.isMobile(account)) {
            captchaResult = userCaptchaService.sendPhoneCaptcha(internationalTelCode, account, UserType.ofDefault(userType), businessScope);
        } else {
            return Results.success(new Result(false, MessageAccessor.getMessage("hoth.warn.phoneOrEmailNotInvalid", LoginUtil.getLanguageLocale()).desc()));
        }

        Result result = new Result(captchaResult.isSuccess(), captchaResult.getCode(), captchaResult.getMessage());
        result.setData(captchaResult.getCaptchaKey());

        return Results.success(result);
    }

    /**
     * 修改密码
     */
    @PostMapping("/modify")
    @ResponseBody
    public ResponseEntity<Result> resetPassword(
            HttpSession session, String password, String captchaKey, String captcha,
            @RequestParam(required = false) String userType,
            @RequestParam(required = false) String businessScope) {
        String account = (String) session.getAttribute(RESET_ACCOUNT);
        if (StringUtils.isBlank(account)) {
            return Results.success(new Result(false, MessageAccessor.getMessage("hoth.warn.phoneOrEmailNotnull", LoginUtil.getLanguageLocale()).desc()));
        }

        password = encryptClient.decrypt(password);
        try {
            passwordService.updatePasswordByAccount(account, UserType.ofDefault(userType), businessScope, password, captchaKey, captcha);
        } catch (Exception e) {
            LOGGER.warn("update password error. e={}", e.getMessage());
            if (e instanceof MessageException) {
                return Results.success(new Result(false, ((MessageException) e).getCode(), e.getMessage()));
            } else if (e instanceof CommonException) {
                CommonException commonException = (CommonException) e;
                return Results.success(new Result(false, commonException.getMessage(),
                        MessageAccessor.getMessage(commonException.getCode(), commonException.getParameters(), LoginUtil.getLanguageLocale()).desc()));
            } else {
                return Results.success(new Result(false, e.getMessage(), MessageAccessor.getMessage(e.getMessage(), LoginUtil.getLanguageLocale()).desc()));
            }
        }

        return Results.success(new Result(true));
    }

    /**
     * 强制修改密码
     */
    @PostMapping("/force-modify")
    @ResponseBody
    public ResponseEntity<Result> forceModifyPassword(HttpSession session, String password,
                                                      MobileCaptchaVerifyVO verifyVO) {
        Long userId = (Long) session.getAttribute(SecurityAttributes.SECURITY_LOGIN_USER_ID);

        if (null == userId) {
            // session 内容为空  无法强制修改密码参数
            return Results.success(new Result(false, MessageAccessor.getMessage("hoth.warn.sessionUserNull", LoginUtil.getLanguageLocale()).desc()));
        }
        String phone = (String) session.getAttribute(SecurityAttributes.SECURITY_LOGIN_MOBILE);
        if (StringUtils.isNotBlank(phone)) {
            verifyVO.setPhone(phone);
        }
        password = encryptClient.decrypt(password);
        try {
            passwordService.updatePasswordByUser(userId, UserType.ofDefault(verifyVO.getUserType()), password, verifyVO);
            // 清理数据
            session.removeAttribute(SecurityAttributes.SECURITY_FORCE_CODE_VERIFY);
            session.removeAttribute(SecurityAttributes.SECURITY_LOGIN_MOBILE);
        } catch (Exception e) {
            LOGGER.error("modify password error.", e);
            return Results.success(new Result(false, e.getMessage(), MessageAccessor.getMessage(e.getMessage(), LoginUtil.getLanguageLocale()).desc()));
        }
        return Results.success(new Result(true));
    }

    /**
     * 检测密码强度
     */
    @PostMapping("/check-strength")
    public ResponseEntity<?> checkPasswordStrength(@RequestParam("password") String password) {
        password = encryptClient.decrypt(password);
        Map<String, String> strength = new HashMap<>(1);
        strength.put("level", CheckStrength.getPasswordLevel(password).name());
        return Results.success(strength);
    }

}
