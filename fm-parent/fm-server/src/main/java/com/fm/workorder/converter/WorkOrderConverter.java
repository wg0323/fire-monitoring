package com.fm.workorder.converter;

import com.fm.workorder.entity.WorkOrder;
import com.fm.workorder.vo.WorkOrderVO;
import org.springframework.beans.BeanUtils;

/**
 * 工单对象转换。
 */
public final class WorkOrderConverter {

    private WorkOrderConverter() {
    }

    public static WorkOrderVO toVO(WorkOrder order) {
        if (order == null) {
            return null;
        }
        WorkOrderVO vo = new WorkOrderVO();
        BeanUtils.copyProperties(order, vo);
        return vo;
    }
}
