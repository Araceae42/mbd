package top.ssyo.mbd.server.component.generator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OrderNoGenerator {
  private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

  public String next() {
    return DTF.format(LocalDateTime.now());
  }
}
