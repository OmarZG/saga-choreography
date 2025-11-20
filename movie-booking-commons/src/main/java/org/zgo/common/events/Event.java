package org.zgo.common.events;

public interface Event {
  default String getKey() {
    return null;
  }
}