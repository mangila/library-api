package com.github.mangila.library.shared;

import java.util.UUID;
import org.jboss.logging.MDC;

public final class MdcManager {

  public static final String CORRELATION_ID_HEADER_KEY = "x-correlation-id";
  private static final String CORRELATION_ID_MDC_KEY = "correlation.id";

  public static String getCorrelationId() {
    return (String) MDC.get(CORRELATION_ID_MDC_KEY);
  }

  public static void removeCorrelationId() {
    MDC.remove(CORRELATION_ID_MDC_KEY);
  }

  public static void setCorrelationId(UUID uuid) {
    MDC.put(CORRELATION_ID_MDC_KEY, uuid.toString());
  }

  private MdcManager() {
    throw new UnsupportedOperationException("Utility class");
  }
}
