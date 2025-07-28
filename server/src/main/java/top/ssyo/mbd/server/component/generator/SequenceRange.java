package top.ssyo.mbd.server.component.generator;

import java.util.concurrent.atomic.AtomicLong;

public class SequenceRange {
  private final long min;
  private final long max;
  private final AtomicLong value;

  private volatile boolean over;

  public SequenceRange(long min, long max) {
    this.min = min;
    this.max = max;
    this.value = new AtomicLong(min);
  }

  public long getAndIncrement() {
    long current = value.getAndIncrement();
    if (current > max) {
      over = true;
      return -1;
    }
    return current;
  }
}
