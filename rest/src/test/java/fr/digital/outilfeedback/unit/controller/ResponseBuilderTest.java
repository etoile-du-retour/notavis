package fr.digital.outilfeedback.unit.controller;

import fr.digital.outilfeedback.controller.ResponseBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitaires pour {@link ResponseBuilder}.
 *
 * <p>Vérifie, pour chaque méthode de fabrique, le statut HTTP et le contenu du corps
 * (clés {@code success} et {@code message}, plus les champs supplémentaires éventuels).</p>
 */
@DisplayName("ResponseBuilder")
class ResponseBuilderTest {

    @Nested
    @DisplayName("ok(String)")
    class OkSimple {

        @Test
        @DisplayName("doit retourner 200 avec success=true et le message")
        void doitRetourner200AvecSucces() {
            ResponseEntity<Map<String, Object>> response = ResponseBuilder.ok("Opération réussie");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody())
                    .containsOnly(
                            Map.entry("success", true),
                            Map.entry("message", "Opération réussie"));
        }

        @Test
        @DisplayName("doit accepter un message null")
        void doitAccepterMessageNull() {
            ResponseEntity<Map<String, Object>> response = ResponseBuilder.ok(null);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody())
                    .containsEntry("success", true)
                    .containsEntry("message", null);
        }
    }

    @Nested
    @DisplayName("error(HttpStatus, String)")
    class Error {

        @Test
        @DisplayName("doit retourner le statut fourni avec success=false et le message")
        void doitRetournerStatutAvecEchec() {
            ResponseEntity<Map<String, Object>> response =
                    ResponseBuilder.error(HttpStatus.BAD_REQUEST, "Données invalides");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody())
                    .containsOnly(
                            Map.entry("success", false),
                            Map.entry("message", "Données invalides"));
        }

        @ParameterizedTest(name = "{0}")
        @EnumSource(value = HttpStatus.class, names = {"UNAUTHORIZED", "FORBIDDEN", "NOT_FOUND", "INTERNAL_SERVER_ERROR"})
        @DisplayName("doit conserver le statut d'erreur fourni")
        void doitConserverLeStatut(HttpStatus status) {
            ResponseEntity<Map<String, Object>> response = ResponseBuilder.error(status, "Erreur");

            assertThat(response.getStatusCode()).isEqualTo(status);
            assertThat(response.getBody()).containsEntry("success", false);
        }
    }

    @Nested
    @DisplayName("build(HttpStatus, boolean, String)")
    class Build {

        @Test
        @DisplayName("doit utiliser exactement le statut, le flag et le message fournis")
        void doitUtiliserLesValeursFournies() {
            ResponseEntity<Map<String, Object>> response =
                    ResponseBuilder.build(HttpStatus.CREATED, true, "Créé");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            assertThat(response.getBody())
                    .containsOnly(
                            Map.entry("success", true),
                            Map.entry("message", "Créé"));
        }

        @Test
        @DisplayName("doit permettre un succès false avec un statut 2xx")
        void doitPermettreEchecAvecStatut2xx() {
            ResponseEntity<Map<String, Object>> response =
                    ResponseBuilder.build(HttpStatus.ACCEPTED, false, "En attente");

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
            assertThat(response.getBody()).containsEntry("success", false);
        }

        @Test
        @DisplayName("doit créer un corps distinct à chaque appel")
        void doitCreerUnCorpsDistinct() {
            Map<String, Object> premier = ResponseBuilder.build(HttpStatus.OK, true, "A").getBody();
            Map<String, Object> second = ResponseBuilder.build(HttpStatus.OK, true, "B").getBody();

            assertThat(premier).isNotSameAs(second);
            assertThat(premier).containsEntry("message", "A");
            assertThat(second).containsEntry("message", "B");
        }
    }

    @Nested
    @DisplayName("ok(String, Map)")
    class OkAvecExtras {

        @Test
        @DisplayName("doit retourner 200 avec success, message et les champs supplémentaires")
        void doitFusionnerLesChamps() {
            ResponseEntity<Map<String, Object>> response = ResponseBuilder.ok(
                    "Code modifié",
                    Map.of("redirectTo", "/feedback-dev/dashboard", "userId", 42));

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody())
                    .containsOnly(
                            Map.entry("success", true),
                            Map.entry("message", "Code modifié"),
                            Map.entry("redirectTo", "/feedback-dev/dashboard"),
                            Map.entry("userId", 42));
        }

        @Test
        @DisplayName("doit se comporter comme ok(String) si la map est vide")
        void doitAccepterMapVide() {
            ResponseEntity<Map<String, Object>> response = ResponseBuilder.ok("Rien à ajouter", Map.of());

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody())
                    .containsOnly(
                            Map.entry("success", true),
                            Map.entry("message", "Rien à ajouter"));
        }

        @Test
        @DisplayName("ne doit pas modifier la map de champs supplémentaires fournie")
        void neDoitPasModifierLesExtras() {
            Map<String, Object> extras = new java.util.HashMap<>(Map.of("cle", "valeur"));

            ResponseBuilder.ok("Message", extras);

            assertThat(extras).containsOnly(Map.entry("cle", "valeur"));
        }
    }

    @Nested
    @DisplayName("Classe utilitaire")
    class ClasseUtilitaire {

        @Test
        @DisplayName("doit être finale et n'avoir qu'un constructeur privé")
        void doitAvoirUnConstructeurPrive() throws Exception {
            assertThat(Modifier.isFinal(ResponseBuilder.class.getModifiers())).isTrue();

            Constructor<?>[] constructeurs = ResponseBuilder.class.getDeclaredConstructors();
            assertThat(constructeurs).hasSize(1);
            assertThat(Modifier.isPrivate(constructeurs[0].getModifiers())).isTrue();

            constructeurs[0].setAccessible(true);
            assertThat(constructeurs[0].newInstance()).isInstanceOf(ResponseBuilder.class);
        }
    }
}
