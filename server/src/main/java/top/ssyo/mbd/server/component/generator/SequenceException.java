package top.ssyo.mbd.server.component.generator;

public class SequenceException extends RuntimeException {

  public SequenceException(String message) {
    super(message);
  }

  public SequenceException(String message, Throwable cause) {
    super(message, cause);
  }
}
