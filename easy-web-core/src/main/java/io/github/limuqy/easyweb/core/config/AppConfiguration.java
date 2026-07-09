package io.github.limuqy.easyweb.core.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.github.limuqy.easyweb.core.thread.DefaultEasyThreadFactory;
import io.github.limuqy.easyweb.core.thread.EasyThreadFactory;
import io.github.limuqy.easyweb.core.util.ThreadUtil;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

@Configuration
public class AppConfiguration {

    private final EasyWebProperties easyWebProperties;

    public AppConfiguration(EasyWebProperties easyWebProperties) {
        this.easyWebProperties = easyWebProperties;
    }

    @PostConstruct
    public void init() {
        if (easyWebProperties.getRowId() != null) {
            easyWebProperties.getRowId().validate();
        }
    }

    @Bean
    @ConditionalOnMissingBean
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        // 如果开启了国际化所有的时间都要以时间戳的格式进行处理
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, true);
        // 空对象不报错
        objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        // 字段值为null不返回
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        return objectMapper;
    }

    @Bean
    @ConditionalOnMissingBean(EasyThreadFactory.class)
    public EasyThreadFactory easyThreadFactory() {
        DefaultEasyThreadFactory factory = new DefaultEasyThreadFactory();
        ThreadUtil.setFactory(factory);
        return factory;
    }

}
