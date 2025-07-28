package top.ssyo.mbd.server.component.generator;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import javax.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import top.ssyo.mbd.server.entity.Sequence;
import top.ssyo.mbd.server.mapper.SequenceMapper;

@Component
public class OrderSequenceProvider {
  private static final Logger LOGGER = LoggerFactory.getLogger(OrderSequenceProvider.class);

  private static final String NAME = "ORDER_NO";

  private final Lock lock = new ReentrantLock();

  private final int retryTimes = 5;

  private SequenceMapper sequenceMapper;

  private volatile SequenceRange sequenceRange;

  @PostConstruct
  public void init() {
    // 直接调用获取号段的逻辑进行初始化，保持逻辑统一
    // 如果初始化失败，应用启动会失败，这是一种“快速失败”策略，通常是合理的。
    try {
      updateRangeFromServer();
    } catch (Exception e) {
      // 记录严重日志，并重新抛出，让Spring知道Bean初始化失败
      LOGGER.error("OrderNoGenerator initialization failed!", e);
      throw new SequenceException("Failed to initialize OrderNoGenerator", e);
    }
  }

  /**
   * 获取下一个序列号
   *
   * @return 序列号
   * @throws SequenceException 如果在多次重试后仍然无法获取新的号段
   */
  public Long next() {
    // 大多数情况下，只会执行这行代码
    long value = sequenceRange.getAndIncrement();
    if (value != -1) {
      return value;
    }

    // 号段已用完，需要获取新号段
    lock.lock();
    try {
      // 双重检查，可能其他线程已经获取了新号段
      value = sequenceRange.getAndIncrement();
      if (value != -1) {
        return value;
      }

      // 确实需要获取新号段
      updateRangeFromServer();

      // 从新的号段中获取值
      value = sequenceRange.getAndIncrement();
      if (value == -1) {
        // 如果新号段仍然无法提供值（例如step=1），则说明有问题
        throw new SequenceException(
            "[" + NAME + "] failed to get value from new range, check step configuration.");
      }
      return value;
    } finally {
      lock.unlock();
    }
  }

  /** 从数据库获取并更新号段 */
  private void updateRangeFromServer() {
    for (int i = 0; i < retryTimes; i++) {
      Sequence sequence = sequenceMapper.selectById(NAME);
      if (sequence == null) {
        throw new SequenceException("[" + NAME + "] sequence not found in database!");
      }

      long newValue = sequence.getValue() + sequence.getStep();
      if (newValue > sequence.getMax()) { // 检查是否超过最大值
        newValue = sequence.getMin() + sequence.getStep(); // 从最小值重新开始
      }

      int rows =
          sequenceMapper.update(
              Wrappers.lambdaUpdate(Sequence.class)
                  .set(Sequence::getValue, newValue)
                  .eq(Sequence::getName, sequence.getName())
                  .eq(Sequence::getValue, sequence.getValue()) // 乐观锁
              );

      if (rows > 0) {
        // 成功获取新号段
        long currentVal =
            (newValue == sequence.getMin() + sequence.getStep())
                ? sequence.getMin()
                : sequence.getValue();
        sequenceRange = new SequenceRange(currentVal, newValue - 1);
        return;
      }
    }
    throw new SequenceException(
        "[" + NAME + "] failed to update sequence value after " + retryTimes + " retries.");
  }

  @Autowired
  public void setSequenceMapper(SequenceMapper sequenceMapper) {
    this.sequenceMapper = sequenceMapper;
  }
}
