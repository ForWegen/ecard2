package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.entity.DriverEcardInventory;
import com.dlm.points.mapper.DriverEcardInventoryMapper;
import com.dlm.points.service.IDriverEcardInventoryService;
import org.springframework.stereotype.Service;

@Service
public class DriverEcardInventoryServiceImpl extends ServiceImpl<DriverEcardInventoryMapper, DriverEcardInventory> implements IDriverEcardInventoryService {
}
