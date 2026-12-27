package com.iit.gestionstages;

import com.iit.gestionstages.dto.EtudiantForm;
import com.iit.gestionstages.entity.Role;
import com.iit.gestionstages.entity.Utilisateur;
import com.iit.gestionstages.repository.UtilisateurRepository;
import com.iit.gestionstages.security.JwtUtil;
import com.iit.gestionstages.service.EtudiantService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sécurité Stateless de l'API : jetons JWT, sans session. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiJwtTest {

    @Autowired private MockMvc mockMvc;
    @Value("${jwt.secret}") private String secret;
    @Autowired private UtilisateurRepository utilisateurRepository;
    @Autowired private EtudiantService etudiantService;
    @Autowired private PasswordEncoder passwordEncoder;

    @BeforeEach
    void creerComptes() {
        Utilisateur admin = utilisateurRepository.findByUsername("admin-jwt").orElseGet(Utilisateur::new);
        admin.setUsername("admin-jwt");
        admin.setPassword(passwordEncoder.encode("secret-admin"));
        admin.setNom("Ben Salah");
        admin.setPrenom("Amira");
        admin.setEmail("admin-jwt@iit.tn");
        admin.setRole(Role.ADMIN);
        admin.setActif(true);
        utilisateurRepository.save(admin);

        EtudiantForm etudiant = new EtudiantForm();
        etudiant.setMatricule("ETUJWT");
        etudiant.setNom("Test");
        etudiant.setPrenom("Sara");
        etudiant.setEmail("etujwt@iit.tn");
        etudiant.setFiliere("GL");
        etudiant.setNiveau("3ème année");
        etudiant.setMotDePasse("secret-etu");
        etudiantService.creer(etudiant);
    }

    @Test
    void laConnexionDonneUnJetonQuiOuvreLApi() throws Exception {
        String jeton = connexion("admin-jwt", "secret-admin");
        assertThat(jeton.split("\\.")).hasSize(3);

        var reponse = mockMvc.perform(get("/api/tableau").header("Authorization", "Bearer " + jeton))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profil.username").value("admin-jwt"))
                .andReturn();
        assertThat(reponse.getRequest().getSession(false)).as("aucune session créée").isNull();
        assertThat(reponse.getResponse().getCookies()).isEmpty();
    }

    @Test
    void unMauvaisMotDePasseNeDonnePasDeJeton() throws Exception {
        mockMvc.perform(post("/auth/login").param("username", "admin-jwt").param("password", "faux")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/auth/login").param("username", "inconnu").param("password", "faux")).andExpect(status().isUnauthorized());
    }

    @Test
    void lesJetonsAbsentsModifiesOuExpiresSontRefuses() throws Exception {
        String jeton = connexion("admin-jwt", "secret-admin");
        String[] parties = jeton.split("\\.");
        String autreSignature = new JwtUtil("", Duration.ofHours(1)).generateToken("admin-jwt", List.of("ADMIN"));
        String expire = new JwtUtil(secret, Duration.ofMinutes(-1)).generateToken("admin-jwt", List.of("ADMIN"));

        mockMvc.perform(get("/api/tableau")).andExpect(status().isUnauthorized());
        for (String refuse : List.of("abc", "", parties[0] + "." + parties[1] + ".", autreSignature, expire)) {
            mockMvc.perform(get("/api/tableau").header("Authorization", "Bearer " + refuse)).andExpect(status().isUnauthorized());
        }
    }

    @Test
    void lesPermissionsSuiventLeRole() throws Exception {
        String entreprise = """
                {"nom":"Entreprise JWT","secteur":"TIC","adresse":"Rue 1","ville":"Sfax"}
                """;
        mockMvc.perform(post("/api/entreprises").header("Authorization", "Bearer " + connexion("ETUJWT", "secret-etu"))
                .contentType(MediaType.APPLICATION_JSON).content(entreprise)).andExpect(status().isForbidden());

        String admin = "Bearer " + connexion("admin-jwt", "secret-admin");
        String cree = mockMvc.perform(post("/api/entreprises").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(entreprise))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        String id = cree.replaceAll(".*\"id\":(\\d+).*", "$1");
        mockMvc.perform(delete("/api/entreprises/" + id).header("Authorization", admin)).andExpect(status().isNoContent());
    }

    @Test
    void unCompteDesactivePerdSonAccesImmediatement() throws Exception {
        String jeton = connexion("admin-jwt", "secret-admin");
        utilisateurRepository.findByUsername("admin-jwt").orElseThrow().setActif(false);
        mockMvc.perform(get("/api/tableau").header("Authorization", "Bearer " + jeton)).andExpect(status().isUnauthorized());
    }

    @Test
    void laSessionDesPagesDonneUnJetonMaisNOuvrePasLApi() throws Exception {
        mockMvc.perform(get("/auth/jeton")).andExpect(status().isUnauthorized());
        var session = (MockHttpSession) mockMvc.perform(formLogin("/login").user("admin-jwt").password("secret-admin"))
                .andExpect(status().is3xxRedirection()).andReturn().getRequest().getSession(false);

        mockMvc.perform(get("/api/tableau").session(session)).andExpect(status().isUnauthorized());
        String jeton = mockMvc.perform(get("/auth/jeton").session(session)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        mockMvc.perform(get("/api/tableau").header("Authorization", "Bearer " + jeton)).andExpect(status().isOk());

        // À l'inverse, un jeton n'ouvre pas les pages Thymeleaf.
        mockMvc.perform(get("/admin").header("Accept", "text/html").header("Authorization", "Bearer " + jeton)).andExpect(status().is3xxRedirection());
    }

    private String connexion(String username, String password) throws Exception {
        return mockMvc.perform(post("/auth/login").param("username", username).param("password", password))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }
}
