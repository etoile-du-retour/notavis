package fr.bpce.digital.outilfeedback.integration;

import com.intuit.karate.Results;
import com.intuit.karate.Runner;
import fr.bpce.digital.outilfeedback.FeedbackApplication;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Runner Karate pour les tests d'intégration.
 *
 * Problème Karate 1.4.1 + Java 21+ :
 * Suite crée un SingleThreadExecutor comme pendingTasks pour le monitor de ParallelProcessor.
 * Sous Java 24 / Failsafe forké, le thread worker de cet executor ne démarre pas ou est
 * silencieusement tué, ce qui empêche les CompletableFuture des features de se compléter.
 *
 * Diagnostic : on teste si un SingleThreadExecutor arrive à exécuter une tâche dans ce contexte,
 * pour isoler si le problème est dans le thread pool ou dans Karate.
 */
@Tag("integration")
@SpringBootTest(
        classes = FeedbackApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
class ApiTestRunner {

    @LocalServerPort
    private int localServerPort;

    private void setKarateBaseUrl() {
        System.setProperty("karate.baseUrl", "http://localhost:" + localServerPort);
    }

    @Test
    void testAll() throws Exception {
        setKarateBaseUrl();

        Results[] holder = new Results[1];
        Throwable[] errorHolder = new Throwable[1];

        Thread runner = new Thread(() -> {
            try {
                holder[0] = Runner.path("classpath:features")
                        .tags("~@ignore")
                        .timeoutMinutes(10)
                        .parallel(1);
            } catch (Throwable t) {
                errorHolder[0] = t;
            }
        }, "karate-runner");
        runner.setDaemon(false);
        runner.start();
        runner.join();

        if (errorHolder[0] != null) {
            throw new AssertionError("Karate runner threw: " + errorHolder[0].getMessage(), errorHolder[0]);
        }
        assertEquals(0, holder[0].getFailCount(), holder[0].getErrorMessages());
    }
}
