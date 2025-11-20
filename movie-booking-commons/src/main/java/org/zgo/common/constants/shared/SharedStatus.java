package org.zgo.common.constants.shared;

public enum SharedStatus {
  PENDING,
  CONFIRMED,
  CANCELLED,
  FAILED,
  APPROVED,
  REJECTED,
  AVAILABLE,
  RESERVED,
  REFUNDED;

  public static SharedStatus fromString(String status) {
    try {
      return SharedStatus.valueOf(status);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Invalid status: " + status);
    }
  }
}