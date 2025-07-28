package top.ssyo.mbd.server.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;

import org.apache.ibatis.annotations.Param;
import top.ssyo.mbd.server.entity.Order;

public interface OrderMapper extends BaseMapper<Order> {

  List<Order> listOrdersByOrderId(@Param("lastId") Integer lastId, @Param("size") Integer size);

  List<Order> listOrdersByUserIdAndOrderNo(
      @Param("userId") Integer userId,
      @Param("lastOrderId") Integer lastOrderId,
      @Param("size") Integer size);
}
