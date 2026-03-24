package com.vmp.bms.utils;

import com.google.protobuf.Timestamp;
import com.vmp.bms.modules.admin.pojo.ImpActivityBackendConfiguration;
import com.imp.micro.service.admin.AddConfigurationMainReq;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
@Service
public class PojoToGrpcManualConverter {

    public static AddConfigurationMainReq.Builder convert(ImpActivityBackendConfiguration pojo) {
        AddConfigurationMainReq.Builder builder = AddConfigurationMainReq.newBuilder();
        builder.setId(pojo.getId());
        builder.setNo(pojo.getNo());
        if (pojo.getStartTime() != null) {
            Timestamp grpcTimestamp = Timestamp.newBuilder()
                    .setSeconds(pojo.getStartTime().getTime() / 1000)
                    .setNanos((int) ((pojo.getStartTime().getTime() % 1000) * 1000000))
                    .build();
            builder.setStartTime(convertTimestampToString(grpcTimestamp,"yyyy-MM-dd HH:mm:ss"));
        }
        if (pojo.getEndTime() != null) {
            Timestamp grpcTimestamp = Timestamp.newBuilder()
                    .setSeconds(pojo.getEndTime().getTime() / 1000)
                    .setNanos((int) ((pojo.getEndTime().getTime() % 1000) * 1000000))
                    .build();
            builder.setEndTime(convertTimestampToString(grpcTimestamp,"yyyy-MM-dd HH:mm:ss"));
        }
        builder.setTitle(pojo.getName());
        builder.setType((int) pojo.getType());
        builder.setStyle((int) pojo.getStyle());
        builder.setKey(pojo.getKey());
        builder.setSecret(pojo.getSecret());
        builder.setRemark(pojo.getRemark());
        builder.setStatus((int) pojo.getStatus());
        if(!StringTools.isNullOrBlank(pojo.getPrivateAgreement())){
            builder.setPrivateAgreement(pojo.getPrivateAgreement());
        }
        return builder;
    }
    public static String convertTimestampToString(Timestamp timestamp, String pattern) {
        if (timestamp == null) {
            return null;
        }
        Instant instant = Instant.ofEpochSecond(timestamp.getSeconds(), timestamp.getNanos());
        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return localDateTime.format(formatter);
    }
}
