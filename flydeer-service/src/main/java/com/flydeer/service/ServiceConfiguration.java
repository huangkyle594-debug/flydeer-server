package com.flydeer.service;

import com.aliyun.auth.credentials.Credential;
import com.aliyun.auth.credentials.provider.StaticCredentialProvider;
import com.aliyun.sdk.service.dypnsapi20170525.AsyncClient;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.flydeer.repository.RepositoryApplication;
import com.flydeer.service.sms.config.AliyunSmsConfig;
import com.flydeer.service.sms.config.HuaweiSmsConfig;
import com.flydeer.service.sms.config.TencentSmsConfig;
import com.huaweicloud.sdk.core.http.HttpConfig;
import com.huaweicloud.sdk.core.region.Region;
import com.huaweicloud.sdk.smsapi.v1.SMSApiClient;
import com.huaweicloud.sdk.smsapi.v1.SMSApiCredentials;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.sms.v20210111.SmsClient;
import darabonba.core.client.ClientOverrideConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.TimeZone;

@Configuration
@EnableAsync
@EnableTransactionManagement
@ConfigurationPropertiesScan(basePackageClasses = {ServiceConfiguration.class, RepositoryApplication.class})
public class ServiceConfiguration {

    @Bean("oauthRestClient")
    public RestClient restClient() {
        // GitHub 等站点在 JDK HttpClient + HTTP/2 下偶发 EOF；强制 HTTP/1.1 更稳
        HttpClient httpClient = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(10))
            .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(30));
        return RestClient.builder().requestFactory(requestFactory).build();
    }

    @Bean
    public AsyncClient aliyunAsyncClient(AliyunSmsConfig aliyunSmsConfig) {
        StaticCredentialProvider provider = StaticCredentialProvider.create(Credential.builder()
            .accessKeyId(aliyunSmsConfig.getAccessKeyId())
            .accessKeySecret(aliyunSmsConfig.getAccessKeySecret())
            .build());
        return AsyncClient.builder()
            .region(aliyunSmsConfig.getRegion())
            .credentialsProvider(provider)
            .overrideConfiguration(
                ClientOverrideConfiguration.create().setEndpointOverride(aliyunSmsConfig.getEndpoint()))
            .build();
    }

    @Bean
    public SmsClient tencentSmsClient(TencentSmsConfig tencentSmsConfig) {
        com.tencentcloudapi.common.Credential credential = new com.tencentcloudapi.common.Credential(
            tencentSmsConfig.getSecretId(), tencentSmsConfig.getSecretKey());
        HttpProfile httpProfile = new HttpProfile();
        httpProfile.setEndpoint(tencentSmsConfig.getEndpoint());
        ClientProfile clientProfile = new ClientProfile();
        clientProfile.setHttpProfile(httpProfile);
        return new SmsClient(credential, tencentSmsConfig.getRegion(), clientProfile);
    }

    @Bean
    public SMSApiClient huaweiSmsClient(HuaweiSmsConfig huaweiSmsConfig) {
        SMSApiCredentials credentials = new SMSApiCredentials()
            .withAk(huaweiSmsConfig.getAppKey())
            .withSk(huaweiSmsConfig.getAppSecret());
        return SMSApiClient.newBuilder()
            .withHttpConfig(HttpConfig.getDefaultHttpConfig())
            .withCredential(credentials)
            .withRegion(new Region(huaweiSmsConfig.getRegion(), huaweiSmsConfig.getEndpoint()))
            .build();
    }

    @Bean
    @Primary
    @ConditionalOnMissingBean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        JavaTimeModule module = new JavaTimeModule();
        module.addSerializer(LocalDateTime.class,
            new JsonSerializer<>() {
                @Override
                public void serialize(LocalDateTime value, JsonGenerator gen,
                                      SerializerProvider provider) throws IOException {
                    long timestamp = value.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
                    gen.writeNumber(timestamp);
                }
            }
        );
        module.addDeserializer(LocalDateTime.class,
            new JsonDeserializer<>() {
                @Override
                public LocalDateTime deserialize(JsonParser p, DeserializationContext ctxt)
                    throws IOException {
                    long timestamp = p.getValueAsLong();
                    return LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp),
                        ZoneId.systemDefault());
                }
            }
        );
        module.addSerializer(Instant.class,
            new JsonSerializer<>() {
                @Override
                public void serialize(Instant value, JsonGenerator gen,
                                      SerializerProvider provider) throws IOException {
                    gen.writeNumber(value.toEpochMilli());
                }
            }
        );
        module.addDeserializer(Instant.class,
            new JsonDeserializer<>() {
                @Override
                public Instant deserialize(JsonParser p, DeserializationContext ctxt)
                    throws IOException {
                    return Instant.ofEpochMilli(p.getValueAsLong());
                }
            }
        );
        mapper.registerModule(module);
        mapper.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
        mapper.setDefaultPropertyInclusion(JsonInclude.Include.NON_NULL);
        mapper.enable(SerializationFeature.WRITE_ENUMS_USING_TO_STRING);
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        return mapper;
    }
}
