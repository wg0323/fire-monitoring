package com.fm.device.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fm.device.dto.BuildingSaveDTO;
import com.fm.device.entity.MerchantBuilding;
import com.fm.device.vo.BuildingVO;

import java.util.List;

/**
 * 商户楼宇服务。
 */
public interface MerchantBuildingService extends IService<MerchantBuilding> {

    List<BuildingVO> listByMerchant(Long merchantId);

    Long create(BuildingSaveDTO request);

    void update(BuildingSaveDTO request);

    void delete(Long id);
}
