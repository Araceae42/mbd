package top.ssyo.mbd.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import top.ssyo.mbd.server.entity.User;

import java.util.List;

public interface UserMapper extends BaseMapper<User> {

  List<User> listUsers(
      @Param("lastSeenId") Integer lastSeenId, @Param("pageSize") Integer pageSize);
}
