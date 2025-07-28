package top.ssyo.mbd.common.model;

import java.util.List;

public class Page<T, C> {
  /** 当前页的数据列表 */
  private List<T> records;

  /** 用于获取下一页的令牌 */
  private C nextCursor;

  public Page() {}

  public Page(List<T> records, C nextCursor) {
    this.records = records;
    this.nextCursor = nextCursor;
  }

  public List<T> getRecords() {
    return records;
  }

  public void setRecords(List<T> records) {
    this.records = records;
  }

  public C getNextCursor() {
    return nextCursor;
  }

  public void setNextCursor(C nextCursor) {
    this.nextCursor = nextCursor;
  }
}
