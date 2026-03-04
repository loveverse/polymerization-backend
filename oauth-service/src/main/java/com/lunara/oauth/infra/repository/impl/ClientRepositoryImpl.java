package com.lunara.oauth.infra.repository.impl;

import com.lunara.mybatis.base.impl.BaseRepositoryImpl;
import com.lunara.oauth.domain.entity.Client;
import com.lunara.oauth.domain.repository.ClientRepository;
import com.lunara.oauth.domain.vo.ClientRoleDetails;
import com.lunara.oauth.infra.mapper.ClientPlusMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 客户端资源库实现
 *
 * @author bojiangzhou 2018/12/04
 */
@Component
public class ClientRepositoryImpl extends BaseRepositoryImpl<Client> implements ClientRepository {

    @Autowired
    private ClientPlusMapper clientPlusMapper;

    @Override
    public Client selectClient(String clientName) {
        return clientPlusMapper.selectClientWithUserAndRole(clientName);
    }

    @Override
    public List<ClientRoleDetails> selectRoleDetails(Long clientId) {
        return clientPlusMapper.selectRoleDetails(clientId);
    }

}
