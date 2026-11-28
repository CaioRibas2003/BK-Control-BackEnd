package io.github.CaioRibas2003.bk_control.Security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityAuthorizationTest {
    @Autowired MockMvc mockMvc;

    @Test
    void recursoProtegidoSemTokenRetorna401() throws Exception {
        mockMvc.perform(get("/products")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "COLABORADOR")
    void colaboradorNaoAcessaUsuarios() throws Exception {
        mockMvc.perform(get("/users")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void administradorAcessaUsuarios() throws Exception {
        mockMvc.perform(get("/users")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "COLABORADOR")
    void colaboradorConsultaProdutosAtivos() throws Exception {
        mockMvc.perform(get("/products")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "COLABORADOR")
    void colaboradorNaoGerenciaProdutos() throws Exception {
        mockMvc.perform(get("/products/inactive")).andExpect(status().isForbidden());
        mockMvc.perform(post("/products").contentType("application/json").content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/products/1").contentType("application/json").content("{}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/products/1/reactivate")).andExpect(status().isForbidden());
        mockMvc.perform(delete("/products/1")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMINISTRADOR")
    void administradorGerenciaProdutos() throws Exception {
        mockMvc.perform(get("/products/inactive")).andExpect(status().isOk());
        mockMvc.perform(post("/products").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
    }
}
