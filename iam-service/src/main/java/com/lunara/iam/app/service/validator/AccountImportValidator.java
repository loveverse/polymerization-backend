package com.lunara.iam.app.service.validator;

import org.apache.commons.lang.StringUtils;
import com.lunara.boot.imported.app.service.ValidatorHandler;
import com.lunara.boot.imported.infra.validator.annotation.ImportValidator;
import com.lunara.boot.imported.infra.validator.annotation.ImportValidators;
import com.lunara.core.util.ValidUtils;
import com.lunara.iam.domain.entity.MemberRole;
import com.lunara.iam.domain.entity.User;
import com.lunara.iam.domain.entity.UserAuthImport;
import com.lunara.iam.domain.repository.UserRepository;
import com.lunara.iam.domain.service.UserRoleImportService;
import com.lunara.iam.infra.constant.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;


/**
 * @author jianbo.li@hand-china.com 2018/10/16
 */
@ImportValidators({
        @ImportValidator(templateCode = Constants.ImportTemplateCode.CREATE_TEMP),
        @ImportValidator(templateCode = Constants.ImportTemplateCode.ROLE_TEMP),
        @ImportValidator(templateCode = Constants.ImportTemplateCode.AUTH_TEMP)}
)
public class AccountImportValidator extends ValidatorHandler {
    private static final Logger logger = LoggerFactory.getLogger(AccountImportValidator.class);
    @Autowired
    private jakarta.validation.Validator validator;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserRoleImportService userRoleImportService;

    @Override
    public boolean validate(String data) {
        Object object = JSON.parseObject(data, new TypeReference<Object>() {
        });
        try {
            ValidUtils.valid(validator, object);
            if (object instanceof MemberRole) {
                MemberRole memberRole = (MemberRole) object;
                userRoleImportService.checkAndInitMemberRole(memberRole);
                return userRoleImportService.memberRoleNotExists(memberRole);
            } else if (object instanceof User) {
                User user = (User) object;
                userRoleImportService.assignRole(user);
                String userType = StringUtils.defaultIfBlank(user.getUserType(), User.DEFAULT_USER_TYPE);
                return userRepository.existsUser(user.getLoginName(), user.getEmail(), user.getPhone(), userType);
            } else if (object instanceof UserAuthImport) {
                UserAuthImport userAuthImport = (UserAuthImport) object;
                userRoleImportService.checkAndInitUserAuthority(userAuthImport);
            }
        } catch (Exception e) {
            logger.warn("校验不成功： {}", e.getMessage(), e);
            return false;
        }
        return true;
    }
}
