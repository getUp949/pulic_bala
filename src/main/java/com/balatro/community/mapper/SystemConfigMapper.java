package com.balatro.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.balatro.community.entity.SystemConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 系统配置数据访问层
 */
@Mapper
public interface SystemConfigMapper extends BaseMapper<SystemConfig> {
    
    /**
     * 根据配置键查找配置
     */
    @Select("SELECT * FROM system_config WHERE config_key = #{configKey}")
    SystemConfig findByConfigKey(@Param("configKey") String configKey);
    
    /**
     * 检查配置键是否存在
     */
    @Select("SELECT COUNT(*) > 0 FROM system_config WHERE config_key = #{configKey}")
    boolean existsByConfigKey(@Param("configKey") String configKey);
}
