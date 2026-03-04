package com.lunara.oauth.domain.service.impl;

import com.lunara.oauth.domain.entity.Language;
import com.lunara.oauth.domain.service.LanguageService;
import com.lunara.oauth.infra.mapper.LanguageMapper;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @author qingsheng.chen@hand-china.com
 */
public class LanguageServiceImpl implements LanguageService {
    private static List<Language> languages;

    @Resource
    private LanguageMapper languageMapper;

    @Override
    public List<Language> listLanguage() {
        if (languages == null) {
            languages = languageMapper.selectAll();
        }
        return languages;
    }
}
