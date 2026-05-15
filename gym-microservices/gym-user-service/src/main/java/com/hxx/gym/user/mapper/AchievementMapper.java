package com.hxx.gym.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hxx.gym.user.entity.Achievement;
import com.hxx.gym.user.entity.UserAchievement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Delete;

import java.util.List;

@Mapper
public interface AchievementMapper extends BaseMapper<Achievement> {

    @Select("SELECT * FROM achievement ORDER BY id")
    List<Achievement> getAllAchievements();

    @Select("SELECT * FROM achievement WHERE id = #{id}")
    Achievement getAchievementById(@Param("id") Long id);

    @Insert("INSERT INTO achievement (achievement_name, description, type, `condition`, icon, create_time, update_time) " +
            "VALUES (#{achievementName}, #{description}, #{type}, #{condition}, #{icon}, #{createTime}, #{updateTime})")
    void insertAchievement(Achievement achievement);

    @Update("UPDATE achievement SET achievement_name=#{achievementName}, description=#{description}, " +
            "type=#{type}, `condition`=#{condition}, icon=#{icon}, update_time=#{updateTime} WHERE id=#{id}")
    void updateAchievement(Achievement achievement);

    @Delete("DELETE FROM achievement WHERE id = #{id}")
    void deleteAchievement(@Param("id") Long id);

    @Select("SELECT ua.*, a.achievement_name, a.description, a.type, a.`condition`, a.icon " +
            "FROM user_achievement ua JOIN achievement a ON ua.achievement_id = a.id WHERE ua.user_id = #{userId}")
    List<UserAchievement> getUserAchievements(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM user_achievement WHERE user_id = #{userId} AND achievement_id = #{achievementId}")
    int hasUnlockedAchievement(@Param("userId") Long userId, @Param("achievementId") Long achievementId);

    @Insert("INSERT INTO user_achievement (user_id, achievement_id, unlock_time, create_time, update_time) " +
            "VALUES (#{userId}, #{achievementId}, #{unlockTime}, #{createTime}, #{updateTime})")
    void insertUserAchievement(UserAchievement userAchievement);
}
