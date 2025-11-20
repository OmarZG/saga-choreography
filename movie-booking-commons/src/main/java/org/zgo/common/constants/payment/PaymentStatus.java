package org.zgo.common.constants.payment;

import org.zgo.common.constants.shared.SharedStatus;

public enum PaymentStatus {
  PENDING(SharedStatus.PENDING),
  APPROVED(SharedStatus.APPROVED),
  REJECTED(SharedStatus.REJECTED),
  FAILED(SharedStatus.FAILED),
  REFUNDED(SharedStatus.REFUNDED);

  private final SharedStatus sharedStatus;

  PaymentStatus(SharedStatus sharedStatus) {
    this.sharedStatus = sharedStatus;
  }

  public SharedStatus getSharedStatus() {
    return sharedStatus;
  }

  public String getValue() {
    return sharedStatus.name();
  }
}