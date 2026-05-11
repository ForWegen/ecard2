import os

entities = [
    "DriverEcardInventory",
    "DriverEcardInventoryLog",
    "DriverEcardReceiveRecord",
    "DriverPointsAccount",
    "DriverPointsBalance",
    "DriverPointsTransaction",
    "DriverPointsGoods",
    "AttachmentFile",
    "DriverPointsRedemptionOrder",
    "DriverPointsRedemptionOrderItem",
    "DriverPointsFreeze"
]

base_path = "/workspace/points-redemption/src/main/java/com/dlm/points"

def create_mapper(entity):
    content = f"""package com.dlm.points.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dlm.points.entity.{entity};
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface {entity}Mapper extends BaseMapper<{entity}> {{
}}
"""
    with open(f"{base_path}/mapper/{entity}Mapper.java", "w") as f:
        f.write(content)

def create_service(entity):
    content = f"""package com.dlm.points.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dlm.points.entity.{entity};

public interface I{entity}Service extends IService<{entity}> {{
}}
"""
    with open(f"{base_path}/service/I{entity}Service.java", "w") as f:
        f.write(content)

def create_service_impl(entity):
    content = f"""package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.entity.{entity};
import com.dlm.points.mapper.{entity}Mapper;
import com.dlm.points.service.I{entity}Service;
import org.springframework.stereotype.Service;

@Service
public class {entity}ServiceImpl extends ServiceImpl<{entity}Mapper, {entity}> implements I{entity}Service {{
}}
"""
    with open(f"{base_path}/service/impl/{entity}ServiceImpl.java", "w") as f:
        f.write(content)

def create_controller(entity):
    mapping_name = "".join(['-' + c.lower() if c.isupper() else c for c in entity]).lstrip('-')
    content = f"""package com.dlm.points.controller;

import com.dlm.points.service.I{entity}Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/{mapping_name}")
public class {entity}Controller {{

    @Autowired
    private I{entity}Service service;

}}
"""
    with open(f"{base_path}/controller/{entity}Controller.java", "w") as f:
        f.write(content)

for entity in entities:
    create_mapper(entity)
    create_service(entity)
    create_service_impl(entity)
    create_controller(entity)

print("Generation complete.")
