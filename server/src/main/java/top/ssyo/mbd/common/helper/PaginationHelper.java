package top.ssyo.mbd.common.helper;

import top.ssyo.mbd.common.model.Page;

import java.util.Collections;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

/** 通用分页逻辑辅助类 */
public class PaginationHelper {

  private static final int DEFAULT_PAGE_SIZE = 50;
  private static final int MAX_PAGE_SIZE = 1000;

  private PaginationHelper() {}

  public static <T, C> Page<T, C> paginate(
      C cursor,
      int pageSize,
      BiFunction<C, Integer, List<T>> queryFunction,
      Function<T, C> cursorExtractor) {

    // 1. 验证并设置合理的页面大小
    if (pageSize <= 0) {
      pageSize = DEFAULT_PAGE_SIZE; // 默认值
    } else if (pageSize > MAX_PAGE_SIZE) {
      pageSize = MAX_PAGE_SIZE; // 上限
    }

    // 2. 多取一个：执行 pageSize + 1 的查询，以判断是否有下一页
    List<T> records = queryFunction.apply(cursor, pageSize + 1);

    // 3. 如果查询结果为空，直接返回一个空的分页对象
    if (records == null || records.isEmpty()) {
      Page<T, C> emptyPage = new Page<>(Collections.emptyList(), null);
      emptyPage.setNextCursor(null); // 明确设置为 null
      return emptyPage;
    }

    // 4. 判断是否有下一页并生成最终结果
    boolean hasNext = records.size() > pageSize;
    List<T> currentPageRecords;
    C nextCursor = null;

    if (hasNext) {
      // 如果有多余的数据，说明有下一页
      // 当前页的数据是查询结果的前 pageSize 条
      currentPageRecords = records.subList(0, pageSize);
      // 下一页的游标是当前页最后一条记录的 ID
      T lastRecordOnPage = currentPageRecords.get(pageSize - 1);
      nextCursor = cursorExtractor.apply(lastRecordOnPage);
    } else {
      // 如果数据不多于 pageSize，说明这是最后一页
      currentPageRecords = records;
      // 没有下一页，nextCursor 保持为 null
    }

    // 5. 组装 Page 对象并返回
    Page<T, C> page = new Page<>(currentPageRecords, null);
    page.setNextCursor(nextCursor);
    return page;
  }
}
