package org.clean.system.workflow.mapper;

import com.mybatisflex.core.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.clean.system.workflow.entity.WfInstance;

@Mapper
public interface WfInstanceMapper extends BaseMapper<WfInstance> {
}
