package org.zgo.common.constants.booking;

import org.zgo.common.constants.shared.SharedStatus;

public enum BookingStatus {
  PENDING(SharedStatus.PENDING),
  CONFIRMED(SharedStatus.CONFIRMED),
  CANCELLED(SharedStatus.CANCELLED),
  FAILED(SharedStatus.FAILED);

  private final SharedStatus sharedStatus;

  BookingStatus(SharedStatus sharedStatus) {
    this.sharedStatus = sharedStatus;
  }

  public SharedStatus getSharedStatus() {
    return sharedStatus;
  }

  public String getValue() {
    return sharedStatus.name();
  }
}