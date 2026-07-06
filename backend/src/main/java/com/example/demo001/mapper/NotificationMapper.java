package com.example.demo001.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo001.entity.Notification;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {
}
