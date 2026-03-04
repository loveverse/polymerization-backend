package com.lunara.platform.vo;

import com.lunara.auth.dto.SysDictItemDTO;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author love
 * @since 2025/5/23 14:14
 */
@Data
public class DictCollectionVO {

    private Map<String, List<SysDictItemDTO>> dictMap;
    private Map<String, Map<String, Object>> dictKeyMap;
}
