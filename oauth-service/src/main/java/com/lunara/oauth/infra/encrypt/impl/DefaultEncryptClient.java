package com.lunara.oauth.infra.encrypt.impl;

import com.lunara.core.util.EncryptionUtils;
import com.lunara.oauth.infra.encrypt.EncryptClient;
import com.lunara.oauth.infra.encrypt.EncryptRepository;
import jakarta.validation.constraints.NotEmpty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import jakarta.annotation.Nonnull;

/**
 * 加密工具客户端
 *
 * @author bojiangzhou 2019/12/05
 */
@Component
public class DefaultEncryptClient implements EncryptClient {

    private final EncryptRepository encryptRepository;

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultEncryptClient.class);

    public DefaultEncryptClient(EncryptRepository encryptRepository) {
        this.encryptRepository = encryptRepository;
    }

    @Nonnull
    @Override
    public String getPublicKey() {
        return encryptRepository.getPublicKey();
    }

    @Nonnull
    @Override
    public String getPrivateKey() {
        return encryptRepository.getPrivateKey();
    }

    @Nonnull
    @Override
    public String encrypt(@NotEmpty String content) {
        try {
            return EncryptionUtils.RSA.encrypt(content, EncryptionUtils.RSA.getPublicKey(getPublicKey()));
        } catch (Exception e) {
            LOGGER.warn("encrypt content error, will return content directly! ex={}, content={}", e.getMessage(), content);
            return content;
        }
    }

    @Nonnull
    @Override
    public String decrypt(@NotEmpty String content) {
        try {
            return EncryptionUtils.RSA.decrypt(content, EncryptionUtils.RSA.getPrivateKey(getPrivateKey()));
        } catch (Exception e) {
            LOGGER.warn("decrypt content error, will return content directly! ex={}, content={}", e.getMessage(), content);
            return content;
        }
    }
}
