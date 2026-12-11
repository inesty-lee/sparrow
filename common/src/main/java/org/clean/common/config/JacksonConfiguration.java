package org.clean.common.config;

import cn.hutool.core.date.DatePattern;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.fasterxml.jackson.datatype.jsr310.deser.InstantDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.InstantSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.math.BigInteger;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.TimeZone;

@Configuration(proxyBeanMethods = false)
@ConditionalOnClass(ObjectMapper.class)
@AutoConfigureBefore(JacksonAutoConfiguration.class)
public class JacksonConfiguration {

	/**
	 * 自定义 ObjectMapper，解决：
	 * 1. Long 类型精度丢失问题
	 * 2. 日期时间格式化
	 */
	@Bean
	@Primary
	public ObjectMapper objectMapper() {
		ObjectMapper om = new ObjectMapper();
		
		// 0. 忽略未知字段（前端传了 DTO 没有的字段不报错）
		om.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		
		// 1. 设置时区和日期格式
		om.setTimeZone(TimeZone.getDefault());
		om.setDateFormat(new SimpleDateFormat(DatePattern.NORM_DATETIME_PATTERN));
		
		// 3. 注册自定义模块：解决 Long 精度丢失和 LocalDateTime 序列化
		SimpleModule simpleModule = new SimpleModule();
		
		// Long 类型转字符串（解决前端精度丢失）
		simpleModule.addSerializer(Long.class, ToStringSerializer.instance);
		simpleModule.addSerializer(Long.TYPE, ToStringSerializer.instance);
		simpleModule.addSerializer(BigInteger.class, ToStringSerializer.instance);
		
		// LocalDateTime 序列化和反序列化
		DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(DatePattern.NORM_DATETIME_PATTERN);
		simpleModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(dateTimeFormatter));
		simpleModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(dateTimeFormatter));
		
		// LocalDate 序列化和反序列化
		DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern(DatePattern.NORM_DATE_PATTERN);
		simpleModule.addSerializer(LocalDate.class, new LocalDateSerializer(dateFormatter));
		simpleModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(dateFormatter));
		
		// LocalTime 序列化和反序列化
		DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern(DatePattern.NORM_TIME_PATTERN);
		simpleModule.addSerializer(LocalTime.class, new LocalTimeSerializer(timeFormatter));
		simpleModule.addDeserializer(LocalTime.class, new LocalTimeDeserializer(timeFormatter));
		
		// Instant 序列化和反序列化
		simpleModule.addSerializer(Instant.class, InstantSerializer.INSTANCE);
		simpleModule.addDeserializer(Instant.class, InstantDeserializer.INSTANT);
		
		om.registerModule(simpleModule);
		
		return om;
	}
}
