package com.portfolio.reporting.util;

import static org.assertj.core.api.Assertions.assertThat;

import com.portfolio.reporting.util.ReturnCodeTracker.Status;
import org.junit.jupiter.api.Test;

class ReturnCodeTrackerTest {

    @Test
    void retainsHighestCode() {
        ReturnCodeTracker t = new ReturnCodeTracker();
        t.record(ReturnCodeTracker.RC_SUCCESS);
        t.record(ReturnCodeTracker.RC_WARNING);
        t.record(ReturnCodeTracker.RC_SUCCESS);
        assertThat(t.getCurrentCode()).isEqualTo(ReturnCodeTracker.RC_SUCCESS);
        assertThat(t.getHighestCode()).isEqualTo(ReturnCodeTracker.RC_WARNING);
        assertThat(t.status()).isEqualTo(Status.WARNING);
    }

    @Test
    void statusBucketsMatchCobolSemantics() {
        assertThat(Status.fromCode(0)).isEqualTo(Status.SUCCESS);
        assertThat(Status.fromCode(4)).isEqualTo(Status.WARNING);
        assertThat(Status.fromCode(8)).isEqualTo(Status.ERROR);
        assertThat(Status.fromCode(12)).isEqualTo(Status.SEVERE);
        assertThat(Status.fromCode(16)).isEqualTo(Status.TERMINAL);
        assertThat(Status.fromCode(99)).isEqualTo(Status.TERMINAL);
    }
}
