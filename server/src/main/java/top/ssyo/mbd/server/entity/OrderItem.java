package top.ssyo.mbd.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName(autoResultMap = true)
public class OrderItem extends  BaseEntity {

  @TableId(value = "id", type = IdType.AUTO)
  private Integer id;
}
