package com.dlm.points.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dlm.points.entity.AttachmentFile;
import com.dlm.points.mapper.AttachmentFileMapper;
import com.dlm.points.service.IAttachmentFileService;
import org.springframework.stereotype.Service;

@Service
public class AttachmentFileServiceImpl extends ServiceImpl<AttachmentFileMapper, AttachmentFile> implements IAttachmentFileService {
}
