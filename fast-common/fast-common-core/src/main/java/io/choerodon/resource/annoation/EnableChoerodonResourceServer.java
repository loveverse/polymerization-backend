package io.choerodon.resource.annoation;

import io.choerodon.resource.config.ChoerodonResourceServerConfiguration;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * @author dongfan117@gmail.com
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import({ChoerodonResourceServerConfiguration.class})
public @interface EnableChoerodonResourceServer {
}
