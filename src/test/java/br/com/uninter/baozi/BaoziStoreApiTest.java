package br.com.uninter.baozi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// Requer o MySQL em execucao: docker compose up -d
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BaoziStoreApiTest {

    private static final String CLIENTE = """
            {"nome":"Marcos5200962","clienteDesde":"2026-11-30"}""";
    private static final String PRODUTO = """
            {"nome":"Baozi","preco":6.50,"estoque":true}""";
    private static final String PEDIDO = """
            {"clienteId":%d,"produtoId":%d,"quantidade":%d}""";

    @Autowired
    private MockMvc mvc;

    @Test
    void criaConsultaListaEApagaAsTresEntidades() throws Exception {
        long clienteId = criar("/clientes", CLIENTE);
        long produtoId = criar("/produtos", PRODUTO);
        long pedidoId = criar("/pedidos", PEDIDO.formatted(clienteId, produtoId, 3));

        mvc.perform(get("/clientes/{id}", clienteId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Marcos5200962"))
                .andExpect(jsonPath("$.clienteDesde").value("2026-11-30"));
        mvc.perform(get("/produtos/{id}", produtoId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.preco").value(6.50))
                .andExpect(jsonPath("$.estoque").value(true));
        mvc.perform(get("/pedidos/{id}", pedidoId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(clienteId))
                .andExpect(jsonPath("$.produtoId").value(produtoId))
                .andExpect(jsonPath("$.quantidade").value(3));

        for (String lista : new String[] {"/clientes", "/produtos", "/pedidos"}) {
            mvc.perform(get(lista)).andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").exists());
        }

        // cliente e produto com pedido nao podem ser apagados
        mvc.perform(delete("/clientes/{id}", clienteId)).andExpect(status().isConflict());
        mvc.perform(delete("/produtos/{id}", produtoId)).andExpect(status().isConflict());

        apagar("/pedidos/{id}", pedidoId);
        apagar("/produtos/{id}", produtoId);
        apagar("/clientes/{id}", clienteId);
    }

    @Test
    void rejeitaDadosInvalidos() throws Exception {
        recusar("/clientes", """
                {"nome":" ","clienteDesde":"2026-11-30"}""");
        recusar("/produtos", """
                {"nome":"Baozi","preco":-1,"estoque":true}""");
        recusar("/pedidos", PEDIDO.formatted(999999, 999999, 1));

        long clienteId = criar("/clientes", CLIENTE);
        long produtoId = criar("/produtos", PRODUTO);
        recusar("/pedidos", PEDIDO.formatted(clienteId, produtoId, 0));
        recusar("/pedidos", PEDIDO.formatted(clienteId, 999999, 1));
        recusar("/pedidos", PEDIDO.formatted(999999, produtoId, 1));
    }

    @Test
    void ignoraIdEnviadoNaCriacao() throws Exception {
        long primeiro = criar("/clientes", CLIENTE);
        long segundo = criar("/clientes", """
                {"id":%d,"nome":"Outro","clienteDesde":"2026-11-30"}""".formatted(primeiro));

        mvc.perform(get("/clientes/{id}", primeiro))
                .andExpect(jsonPath("$.nome").value("Marcos5200962"));
        mvc.perform(get("/clientes/{id}", segundo)).andExpect(jsonPath("$.nome").value("Outro"));
    }

    private long criar(String url, String json) throws Exception {
        String corpo = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(corpo, "$.id")).longValue();
    }

    private void recusar(String url, String json) throws Exception {
        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    private void apagar(String url, long id) throws Exception {
        mvc.perform(delete(url, id)).andExpect(status().isNoContent());
        mvc.perform(get(url, id)).andExpect(status().isNotFound());
        mvc.perform(delete(url, id)).andExpect(status().isNotFound());
    }
}
