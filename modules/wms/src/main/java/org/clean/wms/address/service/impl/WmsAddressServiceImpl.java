package org.clean.wms.address.service.impl;

import com.mybatisflex.core.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import org.clean.wms.address.dto.WmsAddressSaveDTO;
import org.clean.wms.address.entity.WmsAddress;
import org.clean.wms.address.mapper.WmsAddressMapper;
import org.clean.wms.address.service.WmsAddressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.clean.wms.address.entity.table.WmsAddressTableDef.WMS_ADDRESS;

@Service
@RequiredArgsConstructor
public class WmsAddressServiceImpl implements WmsAddressService {

    private final WmsAddressMapper addressMapper;

    @Override
    public List<WmsAddress> list(Long userId) {
        QueryWrapper qw = QueryWrapper.create()
                .where(WMS_ADDRESS.USER_ID.eq(userId))
                .orderBy(WMS_ADDRESS.IS_DEFAULT.desc())
                .orderBy(WMS_ADDRESS.CREATE_TIME.desc());
        return addressMapper.selectListByQuery(qw);
    }

    @Override
    public WmsAddress getDefault(Long userId) {
        QueryWrapper qw = QueryWrapper.create()
                .where(WMS_ADDRESS.USER_ID.eq(userId))
                .and(WMS_ADDRESS.IS_DEFAULT.eq(true));
        return addressMapper.selectOneByQuery(qw);
    }

    @Override
    public WmsAddress getById(Long userId, Long id) {
        WmsAddress address = addressMapper.selectOneById(id);
        if (address != null && address.getUserId().equals(userId)) {
            return address;
        }
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(Long userId, WmsAddressSaveDTO dto) {
        WmsAddress address = new WmsAddress();
        address.setUserId(userId);
        address.setName(dto.getName());
        address.setPhone(dto.getPhone());
        address.setProvince(dto.getProvince());
        address.setCity(dto.getCity());
        address.setDistrict(dto.getDistrict());
        address.setDetail(dto.getDetail());
        address.setIsDefault(dto.getIsDefault() != null ? dto.getIsDefault() : false);
        address.setCreateTime(LocalDateTime.now());

        if (Boolean.TRUE.equals(address.getIsDefault())) {
            clearDefault(userId);
        }

        if (dto.getId() != null) {
            WmsAddress exist = addressMapper.selectOneById(dto.getId());
            if (exist != null && exist.getUserId().equals(userId)) {
                address.setId(dto.getId());
                address.setUpdateTime(LocalDateTime.now());
                addressMapper.update(address);
                return;
            }
        }

        addressMapper.insert(address);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long userId, Long id) {
        WmsAddress address = addressMapper.selectOneById(id);
        if (address != null && address.getUserId().equals(userId)) {
            addressMapper.deleteById(id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long userId, Long id) {
        WmsAddress address = addressMapper.selectOneById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            return;
        }

        clearDefault(userId);

        address.setIsDefault(true);
        address.setUpdateTime(LocalDateTime.now());
        addressMapper.update(address);
    }

    private void clearDefault(Long userId) {
        QueryWrapper qw = QueryWrapper.create()
                .where(WMS_ADDRESS.USER_ID.eq(userId))
                .and(WMS_ADDRESS.IS_DEFAULT.eq(true));
        List<WmsAddress> defaults = addressMapper.selectListByQuery(qw);
        for (WmsAddress addr : defaults) {
            addr.setIsDefault(false);
            addr.setUpdateTime(LocalDateTime.now());
            addressMapper.update(addr);
        }
    }
}
