package fr.episen.gymway.bffpro.ws;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CoachSessionRegistryTest {

    private final CoachSessionRegistry registry = new CoachSessionRegistry();

    @Test
    void envoieAToutesLesConnexionsDuCoachEtALuiSeulement() {
        FakeWebSocketSession onglet1 = new FakeWebSocketSession("s1", "coach-A");
        FakeWebSocketSession onglet2 = new FakeWebSocketSession("s2", "coach-A");
        FakeWebSocketSession autreCoach = new FakeWebSocketSession("s3", "coach-B");
        registry.add("coach-A", onglet1);
        registry.add("coach-A", onglet2);
        registry.add("coach-B", autreCoach);

        int sent = registry.sendTo("coach-A", "{\"kind\":\"NEW_BOOKING\"}");

        assertThat(sent).isEqualTo(2);
        assertThat(onglet1.sent()).containsExactly("{\"kind\":\"NEW_BOOKING\"}");
        assertThat(onglet2.sent()).containsExactly("{\"kind\":\"NEW_BOOKING\"}");
        assertThat(autreCoach.sent()).isEmpty();
    }

    @Test
    void plusRienApresDeconnexion() {
        FakeWebSocketSession session = new FakeWebSocketSession("s1", "coach-A");
        registry.add("coach-A", session);
        registry.remove("coach-A", session);

        assertThat(registry.sendTo("coach-A", "{}")).isZero();
        assertThat(registry.connectionCount("coach-A")).isZero();
        assertThat(session.sent()).isEmpty();
    }

    @Test
    void coachInconnu() {
        assertThat(registry.sendTo("personne", "{}")).isZero();
    }
}
