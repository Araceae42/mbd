package top.ssyo.mbd.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.List;

@TableName("`sequence`")
public class Sequence extends BaseEntity {

  @TableId(type = IdType.INPUT, value = "`name`")
  private String name;

  @TableField("`value`")
  private Long value;

  @TableField("`min`")
  private Long min;

  @TableField("`max`")
  private Long max;

  @TableField("`step`")
  private Long step;

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public Long getValue() {
    return value;
  }

  public void setValue(Long value) {
    this.value = value;
  }

  public Long getMin() {
    return min;
  }

  public void setMin(Long min) {
    this.min = min;
  }

  public Long getMax() {
    return max;
  }

  public void setMax(Long max) {
    this.max = max;
  }

  public Long getStep() {
    return step;
  }

  public void setStep(Long step) {
    this.step = step;
  }
}
