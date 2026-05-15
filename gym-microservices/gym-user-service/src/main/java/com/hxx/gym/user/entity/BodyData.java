package com.hxx.gym.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("body_data")
public class BodyData {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Double weight;
    private Double height;
    private Double bodyFatRate;
    private Double muscleMass;
    private Date createTime;
    private Date updateTime;
}
