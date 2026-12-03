package com.sysprotect.receitasmedicas.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:security_filter_chain_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop",

        // Health indicators externos não devem depender de serviços locais.
        "management.health.db.enabled=false",
        "management.health.rabbit.enabled=false",

        "jwt.secret=Docker-K8S-Debian#2027!Ganhar)Muito_$$$!!!Loester-Lindo-TKD@@"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Testes de integração do SecurityFilterChain")
class SecurityFilterChainIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Exige autenticação nos endpoints privados")
    void exigeAutenticacaoNosEndpointsPrivados() throws Exception {
        // Arrange
        String endpointPrivado = "/api/v1/rota-inexistente";

        // Act & Assert
        mockMvc.perform(get(endpointPrivado))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Permite endpoints públicos de autenticação sem token")
    void permiteRotaPublicaDeAutenticacao() throws Exception {
        // Arrange
        String endpointPublico = "/api/v1/auth/rota-inexistente";

        // Act & Assert
        mockMvc.perform(get(endpointPublico))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value("Not Found"))
                .andExpect(jsonPath("$.mensagem").isNotEmpty())
                .andExpect(jsonPath("$.dataHora").isNotEmpty());
    }

    @Test
    @DisplayName("Permite login público e retorna 401 para credenciais inválidas")
    void loginPublicoRejeitaCredenciaisInvalidas() throws Exception {
        // Arrange
        String corpoLogin = """
                {"username":"admin","password":"senha-incorreta"}
                """;

        // Act & Assert
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoLogin))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.erro").value("Unauthorized"))
                .andExpect(jsonPath("$.mensagem").isNotEmpty())
                .andExpect(jsonPath("$.dataHora").isNotEmpty());
    }

    @Test
    @DisplayName("Permite refresh público e retorna 401 para refresh token inválido")
    void refreshPublicoRejeitaTokenInvalido() throws Exception {
        // Arrange
        String corpoRefresh = """
                {"refreshToken":"refresh-token-invalido"}
                """;

        // Act & Assert
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpoRefresh))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.erro").value("Unauthorized"));
    }

    @Test
    @DisplayName("Exige role ADMIN para endpoints administrativos")
    void exigeRoleAdmin() throws Exception {
        // Arrange
        String endpointAdmin = "/admin/rota-inexistente";

        // Act & Assert
        mockMvc.perform(get(endpointAdmin).with(user("usuario").roles("USER")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get(endpointAdmin).with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Permite requisições preflight CORS de origem configurada")
    void permitePreflightCors() throws Exception {
        // Arrange
        String origem = "http://localhost:4200";

        // Act & Assert
        mockMvc.perform(options("/api/v1/rota-inexistente")
                        .header("Origin", origem)
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", origem));
    }

    @Test
    @DisplayName("Permite acesso público ao health com status UP")
    void permiteHealthPublico() throws Exception {
        // Arrange
        String endpointHealth = "/actuator/health";

        // Act & Assert
        mockMvc.perform(get(endpointHealth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.groups").isArray());
    }

    @Test
    @DisplayName("Permite acesso público ao health liveness")
    void permiteHealthLivenessPublico() throws Exception {
        // Arrange
        String endpointHealth = "/actuator/health/liveness";

        // Act & Assert
        mockMvc.perform(get(endpointHealth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("Permite acesso público ao health readiness")
    void permiteHealthReadinessPublico() throws Exception {
        // Arrange
        String endpointHealth = "/actuator/health/readiness";

        // Act & Assert
        mockMvc.perform(get(endpointHealth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("Desabilita CSRF para requisições da API")
    void desabilitaCsrfNaApi() throws Exception {
        // Arrange
        String endpointPublico = "/api/v1/auth/rota-inexistente";

        // Act & Assert
        mockMvc.perform(post(endpointPublico))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Mantém cabeçalho de frame e não cria sessão HTTP")
    void usaCabecalhoSeguroESessaoStateless() throws Exception {
        // Arrange
        String endpointPrivado = "/api/v1/rota-inexistente";

        // Act
        MvcResult result = mockMvc.perform(get(endpointPrivado))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("X-Frame-Options", "SAMEORIGIN"))
                .andReturn();

        // Assert
        MockHttpServletRequest request = result.getRequest();

        assertThat(request.getSession(false)).isNull();
    }
}