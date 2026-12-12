package com.college.stock.util;

import com.college.stock.enums.RequestStatus;
import com.college.stock.exception.InvalidRequestStateException;
import java.util.*;

public final class RequestStateMachine {
    private static final Map<RequestStatus, Set<RequestStatus>> ALLOWED = new EnumMap<>(RequestStatus.class);

    static {
        ALLOWED.put(RequestStatus.PENDING_IETW,
                EnumSet.of(RequestStatus.CONSOLIDATED_BY_IETW, RequestStatus.CONSOLIDATED));
        ALLOWED.put(RequestStatus.CONSOLIDATED_BY_IETW, EnumSet.of(RequestStatus.APPROVED_BY_GSSSR,
                RequestStatus.PARTIALLY_APPROVED_BY_GSSSR, RequestStatus.REJECTED_BY_GSSSR));
        ALLOWED.put(RequestStatus.CONSOLIDATED, EnumSet.of(RequestStatus.PENDING_IETW, RequestStatus.ISSUED));
        ALLOWED.put(RequestStatus.APPROVED_BY_GSSSR, EnumSet.of(RequestStatus.ISSUED, RequestStatus.PARTIALLY_ISSUED));
        ALLOWED.put(RequestStatus.PARTIALLY_APPROVED_BY_GSSSR,
                EnumSet.of(RequestStatus.ISSUED, RequestStatus.PARTIALLY_ISSUED));
        ALLOWED.put(RequestStatus.REJECTED_BY_GSSSR, EnumSet.noneOf(RequestStatus.class));
        ALLOWED.put(RequestStatus.ISSUED, EnumSet.noneOf(RequestStatus.class));
        ALLOWED.put(RequestStatus.PARTIALLY_ISSUED, EnumSet.of(RequestStatus.ISSUED));
    }

    public static void validate(RequestStatus from, RequestStatus to) {
        if (!ALLOWED.getOrDefault(from, EnumSet.noneOf(RequestStatus.class)).contains(to)) {
            throw new InvalidRequestStateException(from + " → " + to + " is not allowed");
        }
    }
}