package com.balatro.community.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.balatro.community.entity.SystemConfig;
import com.balatro.community.mapper.SystemConfigMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 系统配置服务类
 */
@Service
@Transactional
public class SystemConfigService extends ServiceImpl<SystemConfigMapper, SystemConfig> {
    
    /**
     * 获取配置值
     */
    @Cacheable(value = "system_config", key = "#configKey")
    public String getConfigValue(String configKey) {
        SystemConfig config = baseMapper.findByConfigKey(configKey);
        return config != null ? config.getConfigValue() : null;
    }
    
    /**
     * 获取配置值（带默认值）
     */
    public String getConfigValue(String configKey, String defaultValue) {
        String value = getConfigValue(configKey);
        return value != null ? value : defaultValue;
    }
    
    /**
     * 设置配置值
     */
    @CacheEvict(value = "system_config", key = "#configKey")
    public void setConfigValue(String configKey, String configValue) {
        SystemConfig existingConfig = baseMapper.findByConfigKey(configKey);
        
        if (existingConfig != null) {
            existingConfig.setConfigValue(configValue);
            updateById(existingConfig);
        } else {
            SystemConfig config = new SystemConfig(configKey, configValue, null);
            save(config);
        }
    }
    
    /**
     * 设置配置值（带描述）
     */
    @CacheEvict(value = "system_config", key = "#configKey")
    public void setConfigValue(String configKey, String configValue, String description) {
        SystemConfig existingConfig = baseMapper.findByConfigKey(configKey);
        
        if (existingConfig != null) {
            existingConfig.setConfigValue(configValue);
            existingConfig.setDescription(description);
            updateById(existingConfig);
        } else {
            SystemConfig config = new SystemConfig(configKey, configValue, description);
            save(config);
        }
    }
    
    /**
     * 获取所有配置
     */
    public List<SystemConfig> getAllConfigs() {
        return list();
    }
    
    /**
     * 删除配置
     */
    @CacheEvict(value = "system_config", key = "#configKey")
    public void deleteConfig(String configKey) {
        SystemConfig config = baseMapper.findByConfigKey(configKey);
        if (config != null) {
            removeById(config.getId());
        }
    }
    
    /**
     * 检查配置是否存在
     */
    public boolean configExists(String configKey) {
        return baseMapper.existsByConfigKey(configKey);
    }
    
    /**
     * 获取AI助手相关配置
     */
    public boolean isAiAssistantEnabled() {
        return "true".equalsIgnoreCase(getConfigValue("ai_assistant_enabled", "false"));
    }
    
    public String getAiAssistantModel() {
        return getConfigValue("ai_assistant_model", "gpt-3.5-turbo");
    }
    
    public String getAiAssistantApiKey() {
        return getConfigValue("ai_assistant_api_key", "");
    }
    
    public void setAiAssistantEnabled(boolean enabled) {
        setConfigValue("ai_assistant_enabled", String.valueOf(enabled), "AI助手是否启用");
    }
    
    public void setAiAssistantModel(String model) {
        setConfigValue("ai_assistant_model", model, "AI助手模型");
    }
    
    public void setAiAssistantApiKey(String apiKey) {
        setConfigValue("ai_assistant_api_key", apiKey, "AI助手API密钥");
    }
}


