package org.zgo.common.constants.seat;

import org.zgo.common.constants.shared.SharedStatus;

public enum SeatStatus {
  AVAILABLE(SharedStatus.AVAILABLE),
  RESERVED(SharedStatus.RESERVED),
  REJECTED(SharedStatus.REJECTED);

  private final SharedStatus sharedStatus;

  SeatStatus() {
    this.sharedStatus = null;
  }

  SeatStatus(SharedStatus sharedStatus) {
    this.sharedStatus = sharedStatus;
  }

  public SharedStatus getSharedStatus() {
    return sharedStatus;
  }

  public String getValue() {
    return sharedStatus != null ? sharedStatus.name() : this.name();
  }
}