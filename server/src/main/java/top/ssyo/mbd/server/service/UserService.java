package top.ssyo.mbd.server.service;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;
import top.ssyo.mbd.common.coverter.ProtoConverter;
import top.ssyo.mbd.server.component.IdEncryptor;
import top.ssyo.mbd.common.helper.PaginationHelper;
import top.ssyo.mbd.common.model.Page;
import top.ssyo.mbd.grpc.v1.*;
import top.ssyo.mbd.server.mapper.UserMapper;
import top.ssyo.mbd.server.entity.User;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@GrpcService
public class UserService extends UserServiceGrpc.UserServiceImplBase {
  private static final Pattern USER_RESOURCE_PATTERN = Pattern.compile("^users/(.+)$");

  private UserMapper userMapper;
  private IdEncryptor idEncryptor;

  @Override
  public void getUser(
      GetUserRequest request, StreamObserver<top.ssyo.mbd.grpc.v1.User> responseObserver) {

    String userIdStr = parseUserId(request.getName());
    if (userIdStr == null) {
      responseObserver.onError(
          Status.INVALID_ARGUMENT
              .withDescription("Invalid parent resource name format. Expected 'users/{user_id}'.")
              .asRuntimeException());
      return;
    }
    Integer userId = Integer.parseInt(userIdStr);
    responseObserver.onNext(covert(userMapper.selectById(userId)));
    responseObserver.onCompleted();
  }

  @Override
  public void listUsers(
      ListUsersRequest request, StreamObserver<ListUsersResponse> responseObserver) {
    ListUsersResponse.Builder responseBuilder = ListUsersResponse.newBuilder();

    Integer lastId = null;
    if (!request.getPageToken().isEmpty()) {
      try {
        lastId = Integer.parseInt(idEncryptor.decrypt(request.getPageToken()));
      } catch (IllegalArgumentException e) {
        // 如果token格式不正确，可以返回一个错误
        responseObserver.onError(
            Status.INVALID_ARGUMENT.withDescription("Invalid page token").asRuntimeException());
        return;
      }
    }

    Page<User, Integer> page =
        PaginationHelper.paginate(
            lastId,
            request.getPageSize(),
            (toke, limit) -> userMapper.listUsers(toke, limit),
            User::getId);

    responseBuilder.setNextPageToken(
        page.getNextCursor() != null ? idEncryptor.encryptInteger(page.getNextCursor()) : null);
    for (User record : page.getRecords()) {
      responseBuilder.addUsers(covert(record));
    }

    responseObserver.onNext(responseBuilder.build());
    responseObserver.onCompleted();
  }

  @Override
  public void createUser(
      CreateUserRequest request, StreamObserver<top.ssyo.mbd.grpc.v1.User> responseObserver) {

    User user = covert(request.getUser());
    user.setPassword(request.getPassword());

    userMapper.insert(user);

    responseObserver.onNext(covert(user));
    responseObserver.onCompleted();
  }

  private top.ssyo.mbd.grpc.v1.User covert(User source) {
    return top.ssyo.mbd.grpc.v1.User.newBuilder()
        .setName("users/" + idEncryptor.encrypt(String.valueOf(source.getId())))
        .setUsername(source.getUsername())
        .setNickname(source.getNickname())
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

  // 健壮的 User ID 解析方法
  private String parseUserId(String parent) {
    Matcher matcher = USER_RESOURCE_PATTERN.matcher(parent);
    if (!matcher.matches()) {
      return null;
    }
    return matcher.group(1);
  }

  @Autowired
  public void setUserMapper(UserMapper userMapper) {
    this.userMapper = userMapper;
  }

  @Autowired
  public void setIdEncryptor(IdEncryptor idEncryptor) {
    this.idEncryptor = idEncryptor;
  }
}
