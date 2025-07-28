package top.ssyo.mbd.common.coverter;

import com.google.protobuf.Timestamp;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class ProtoConverter {
  private ProtoConverter() {}

  private static final ZoneId BJS_ZONE = ZoneId.of("Asia/Shanghai");

  public static Timestamp toTimestamp(LocalDateTime localDateTime) {
    if (localDateTime == null) {
      return null;
    }
    return Timestamp.newBuilder()
        .setSeconds(localDateTime.toEpochSecond(BJS_ZONE.getRules().getOffset(localDateTime)))
        .setNanos(localDateTime.getNano())
        .build();
  }

  public static LocalDateTime fromTimestamp(Timestamp timestamp) {
    if (timestamp == null || timestamp.getSeconds() == 0) {
      return null;
    }
    Instant instant = Instant.ofEpochSecond(timestamp.getSeconds(), timestamp.getNanos());
    return LocalDateTime.ofInstant(instant, BJS_ZONE);
  }
}
