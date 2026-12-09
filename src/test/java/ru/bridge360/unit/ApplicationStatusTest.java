package ru.bridge360.unit;

import org.junit.jupiter.api.Test;
import ru.bridge360.domain.ApplicationStatus;

import static org.assertj.core.api.Assertions.assertThat;

public class ApplicationStatusTest {

    @Test
    void testProposedCanTransitionToAccepted() {
        assertThat(ApplicationStatus.PROPOSED.canTransitionTo(ApplicationStatus.ACCEPTED)).isTrue();
    }

    @Test
    void testProposedCanTransitionToRejected() {
        assertThat(ApplicationStatus.PROPOSED.canTransitionTo(ApplicationStatus.REJECTED)).isTrue();
    }

    @Test
    void testProposedCannotTransitionToOfferConfirmed() {
        assertThat(ApplicationStatus.PROPOSED.canTransitionTo(ApplicationStatus.OFFER_CONFIRMED)).isFalse();
    }

    @Test
    void testAcceptedCanTransitionToOfferConfirmed() {
        assertThat(ApplicationStatus.ACCEPTED.canTransitionTo(ApplicationStatus.OFFER_CONFIRMED)).isTrue();
    }

    @Test
    void testAcceptedCannotTransitionToRejected() {
        assertThat(ApplicationStatus.ACCEPTED.canTransitionTo(ApplicationStatus.REJECTED)).isFalse();
    }

    @Test
    void testOfferConfirmedCanTransitionToStarted() {
        assertThat(ApplicationStatus.OFFER_CONFIRMED.canTransitionTo(ApplicationStatus.STARTED)).isTrue();
    }

    @Test
    void testRejectedCannotTransitionFurther() {
        assertThat(ApplicationStatus.REJECTED.canTransitionTo(ApplicationStatus.ACCEPTED)).isFalse();
    }

    @Test
    void testStartedCannotTransitionFurther() {
        assertThat(ApplicationStatus.STARTED.canTransitionTo(ApplicationStatus.PROPOSED)).isFalse();
    }
}
