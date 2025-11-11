package com.sky.config;


import com.sky.properties.AliOssProperties;
import com.sky.utils.AliOssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Slf4j
@Configuration
@Component
public class OssConfiguration {

    /**
     * 创建阿里云文件上传客户端
     * @return
     */
    @Bean
    @ConditionalOnMissingBean
    public AliOssUtil AliOssUtil(AliOssProperties aliOssProperties) {
        log.info("开始创建阿里云文件上传客户端");
        return new AliOssUtil(aliOssProperties.getEndpoint(), aliOssProperties.getAccessKeyId(), aliOssProperties.getAccessKeySecret(), aliOssProperties.getBucketName());
    }
}
