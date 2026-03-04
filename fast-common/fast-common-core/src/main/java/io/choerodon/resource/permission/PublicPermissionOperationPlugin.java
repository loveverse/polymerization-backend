package io.choerodon.resource.permission;

import com.lunara.core.swagger.annotation.Permission;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class PublicPermissionOperationPlugin {

    private final Set<PublicPermission> publicPermissions = new HashSet<>();

    @Resource
    private ServerProperties serverProperties;

    public void customize(Operation operation, String path, PathItem.HttpMethod method) {
        String contextPath = serverProperties.getServlet().getContextPath();
        if (contextPath == null) {
            contextPath = StringUtils.EMPTY;
        }

        // 假设通过某种方式获取 Permission 注解信息
        Permission permission = getPermissionFromContext(path, method);
        if (permission != null && (permission.permissionPublic() || permission.permissionSign())) {
            publicPermissions.add(new PublicPermission(contextPath + path, HttpMethod.valueOf(method.name())));
        }
    }

    private Permission getPermissionFromContext(String path, PathItem.HttpMethod method) {
        // 实现注解查找逻辑（需根据实际框架调整）
        return null;
    }

    public Set<PublicPermission> getPublicPaths() {
        return publicPermissions;
    }
}
   