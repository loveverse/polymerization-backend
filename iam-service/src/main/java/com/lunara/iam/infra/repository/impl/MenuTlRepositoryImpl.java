package com.lunara.iam.infra.repository.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.lunara.iam.domain.entity.MenuTl;
import com.lunara.iam.domain.repository.MenuTlRepository;
import com.lunara.iam.infra.mapper.MenuTlMapper;

/**
 *
 * @author allen 2018/7/5
 */
@Repository
public class MenuTlRepositoryImpl implements MenuTlRepository {
    @Autowired
    private MenuTlMapper menuTlMapper;

    @Override
    public int insert(MenuTl menuTl) {
        return menuTlMapper.insert(menuTl);
    }

    @Override
    public int deleteByMenuId(Long menuId) {
        return menuTlMapper.deleteByMenuId(menuId);
    }
}
