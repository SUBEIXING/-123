package com.hxx.gym.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.user.entity.BodyData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface BodyDataMapper extends BaseMapper<BodyData> {
    List<BodyData> findByUserId(@Param("userId") Long userId);
    BodyData findLatestByUserId(@Param("userId") Long userId);
}
