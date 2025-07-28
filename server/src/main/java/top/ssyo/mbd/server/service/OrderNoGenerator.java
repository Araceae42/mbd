package top.ssyo.mbd.server.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;
import top.ssyo.mbd.server.component.generator.OrderSequenceProvider;

@Component
public class OrderNoGenerator {

  private final OrderSequenceProvider sequenceProvider;
  private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyMMdd");

  // 使用构造器注入，这是推荐的最佳实践
  public OrderNoGenerator(OrderSequenceProvider sequenceProvider) {
    this.sequenceProvider = sequenceProvider;
  }

  public String generate() {
    // 1. 获取日期部分
    String datePart = LocalDate.now().format(DATE_FORMATTER);

    // 2. 从序列提供者获取16位序列号部分
    long seq = sequenceProvider.next();
    // 将 long 类型的数字格式化为16位，不足的前面补0
    String sequencePart = String.format("%016d", seq);

    // 3. 获取2位预留位 (可以来自配置、或根据业务逻辑生成)
    String reservedPart = "00"; // 示例

    // 4. 获取6位控制位 (可以是随机数、校验码等)
    String controlPart = "123456"; // 示例

    // 5. 拼接所有部分
    return datePart + sequencePart + reservedPart + controlPart;
  }
}
