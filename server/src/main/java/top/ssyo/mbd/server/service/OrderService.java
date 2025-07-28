package top.ssyo.mbd.server.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.base.Strings;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.AntPathMatcher;
import top.ssyo.mbd.common.coverter.ProtoConverter;
import top.ssyo.mbd.common.helper.PaginationHelper;
import top.ssyo.mbd.common.model.Page;
import top.ssyo.mbd.grpc.v1.*;
import top.ssyo.mbd.server.component.IdEncryptor;
import top.ssyo.mbd.server.entity.Order;
import top.ssyo.mbd.server.entity.User;
import top.ssyo.mbd.server.mapper.OrderMapper;

@GrpcService
public class OrderService extends OrderServiceGrpc.OrderServiceImplBase {
  private static final AntPathMatcher MATCHER = new AntPathMatcher();

  private static final String USER_ORDER_PATTERN = "users/{user_id}/orders/{order_id}";
  private static final String ORDER_PATTERN = "orders/{order_id}";

  private static final String USER_ORDERS_COLLECTION_PATTERN = "users/{user}";
  private static final String ALL_ORDERS_COLLECTION_PARENT = "orders";

  private OrderMapper orderMapper;
  private IdEncryptor idEncryptor;

  @Override
  public void getOrder(
      GetOrderRequest request, StreamObserver<top.ssyo.mbd.grpc.v1.Order> responseObserver) {
    String resourceName = request.getName();
    if (Strings.isNullOrEmpty(resourceName)) {
      responseObserver.onError(
          Status.INVALID_ARGUMENT
              .withDescription("Resource name is required.")
              .asRuntimeException());
      return;
    }
    Order order = getOrderFromResourceName(resourceName);

    if (order == null) {
      responseObserver.onError(
          Status.NOT_FOUND
              .withDescription("Order not found with name: " + resourceName)
              .asRuntimeException());
      return;
    }

    responseObserver.onNext(covert("", order)); // 假设 covert 方法能处理 order
    responseObserver.onCompleted();
  }

  @Override
  public void listOrders(
      ListOrdersRequest request, StreamObserver<ListOrdersResponse> responseObserver) {
    ListOrdersResponse.Builder responseBuilder = ListOrdersResponse.newBuilder();

    String parent = request.getParent();

    Integer lastId = null;
    if (!request.getPageToken().isEmpty()) {
      try {
        lastId = idEncryptor.decryptInteger(request.getPageToken());
      } catch (NumberFormatException e) {
        responseObserver.onError(
            Status.INVALID_ARGUMENT.withDescription("Invalid page token").asRuntimeException());
        return;
      }
    }

    BiFunction<Integer, Integer, List<Order>> queryFunction;
    if (MATCHER.match("users/{user}", parent)) {
      Map<String, String> params = MATCHER.extractUriTemplateVariables("users/{user}", parent);
      String user = params.get("user");
      Integer userId = idEncryptor.decryptInteger(user);
      queryFunction =
          (token, limit) -> orderMapper.listOrdersByUserIdAndOrderNo(userId, token, limit);
    } else {
      queryFunction = (token, limit) -> orderMapper.listOrdersByOrderId(token, limit);
    }

    Page<Order, Integer> page =
        PaginationHelper.paginate(lastId, request.getPageSize(), queryFunction, Order::getId);

    responseBuilder.setNextPageToken(
        page.getNextCursor() != null ? idEncryptor.encryptInteger(page.getNextCursor()) : "");
    for (Order record : page.getRecords()) {
      responseBuilder.addOrders(covert(parent, record));
    }

    responseObserver.onNext(responseBuilder.build());
    responseObserver.onCompleted();
  }

  private Order getOrderFromResourceName(String resourceName) {
    Map<String, String> params;

    if (MATCHER.match(USER_ORDER_PATTERN, resourceName)) {
      params = MATCHER.extractUriTemplateVariables(USER_ORDER_PATTERN, resourceName);
      String encryptedUserId = params.get("user_id");
      String encryptedOrderId = params.get("order_id");

      // 解密失败会抛出 IllegalArgumentException，由上层捕获
      Integer userId = idEncryptor.decryptInteger(encryptedUserId);
      Integer orderId = idEncryptor.decryptInteger(encryptedOrderId);

      return orderMapper.selectOne(
          Wrappers.<Order>lambdaQuery().eq(Order::getId, orderId).eq(Order::getUserId, userId));

    } else if (MATCHER.match(ORDER_PATTERN, resourceName)) {
      params = MATCHER.extractUriTemplateVariables(ORDER_PATTERN, resourceName);
      String encryptedOrderId = params.get("order_id");

      Integer orderId = idEncryptor.decryptInteger(encryptedOrderId);

      return orderMapper.selectById(orderId);
    } else {
      // 对于无法识别的路径，直接返回 null，由调用方处理
      return null;
    }
  }

  private top.ssyo.mbd.grpc.v1.Order covert(String parent, Order source) {
    String resourceName;
    if (!parent.isEmpty()) {
      resourceName =
          String.format("%s/orders/%s", parent, idEncryptor.encryptInteger(source.getId()));
    } else {
      resourceName = String.format("orders/%s", idEncryptor.encryptInteger(source.getId()));
    }
    return top.ssyo.mbd.grpc.v1.Order.newBuilder()
        .setName(resourceName)
        .setUser(String.format("users/%s", idEncryptor.encryptInteger(source.getUserId())))
        .setOrderNo(source.getOrderNo())
        .setCreateTime(ProtoConverter.toTimestamp(source.getCreateTime()))
        .setUpdateTime(ProtoConverter.toTimestamp(source.getUpdateTime()))
        .build();
  }

  private User covert(top.ssyo.mbd.grpc.v1.User source) {
    User target = new User();
    target.setUsername(source.getUsername());
    target.setNickname(source.getNickname());
    return target;
  }

  @Autowired
  public void setOrderMapper(OrderMapper orderMapper) {
    this.orderMapper = orderMapper;
  }

  @Autowired
  public void setIdEncryptor(IdEncryptor idEncryptor) {
    this.idEncryptor = idEncryptor;
  }
}
