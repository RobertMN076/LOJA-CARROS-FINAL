package br.org.edu.ifrn.carros;
import br.org.edu.ifrn.carros.model.*;
import br.org.edu.ifrn.carros.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.http.MediaType;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
@org.springframework.test.context.TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:loja_test;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.rabbitmq.dynamic=false",
    "spring.rabbitmq.listener.simple.auto-startup=false",
    "spring.rabbitmq.listener.direct.auto-startup=false",
    "app.audit.enabled=false",
    "app.jwt.secret=dGVzdGUtc2VtYW5hLTMtY2hhdmUtZGVtby1zZW1wcmUtbG9uZ2E=",
    "app.imagens.diretorio=target/test-images",
    "spring.rabbitmq.host=localhost",
    "spring.rabbitmq.username=guest",
    "spring.rabbitmq.password=guest"
})
class TestDriveIntegrationTest {
    @Autowired MockMvc mvc; @Autowired ObjectMapper json; @Autowired TestDriveRepository agenda;
    @Autowired CarroRepository carros; @Autowired UsuarioRepository usuarios; @Autowired PasswordEncoder encoder;
    @Autowired JdbcTemplate jdbc; @Autowired Clock clock;
    Long carro, outroCarro, clienteId; String cliente, outro, admin; LocalDate data; LocalDateTime horario;
    @BeforeEach void preparar() throws Exception {
        agenda.deleteAll();carros.deleteAll();usuarios.deleteAll();
        clienteId=TestFixtures.usuario(usuarios,encoder,"Cliente A","a@test.local").getId();
        TestFixtures.usuario(usuarios,encoder,"Cliente B","b@test.local");TestFixtures.admin(usuarios,encoder,jdbc,"admin@test.local");
        carro=TestFixtures.carro(carros,"Corolla").getId();outroCarro=TestFixtures.carro(carros,"Yaris").getId();
        cliente=login("a@test.local");outro=login("b@test.local");admin=login("admin@test.local");
        data=LocalDate.now(clock).plusDays(2);if(data.getDayOfWeek()==DayOfWeek.SUNDAY)data=data.plusDays(1);horario=data.atTime(14,0);
    }
    String login(String email)throws Exception{
        var result=mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(Map.of("email",email,"senha",TestFixtures.SENHA))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.token",not(emptyString()))).andReturn();return "Bearer "+json.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }
    MvcResult reservar(String token,Long id,LocalDateTime inicio)throws Exception{
        return mvc.perform(post("/test-drives").header("Authorization",token).contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(Map.of("carroId",id,"dataHora",inicio.toString())))).andReturn();
    }
    long id(MvcResult r)throws Exception{assertEquals(201,r.getResponse().getStatus(),r.getResponse().getContentAsString());return json.readTree(r.getResponse().getContentAsString()).get("id").asLong();}
    List<String> livres()throws Exception{
        var r=mvc.perform(get("/test-drives/disponibilidade").param("carroId",carro.toString()).param("data",data.toString()).header("Authorization",cliente)).andExpect(status().isOk()).andReturn();
        return json.readValue(r.getResponse().getContentAsString(),new com.fasterxml.jackson.core.type.TypeReference<List<String>>() {});
    }
    boolean livre(String hora)throws Exception{return livres().stream().anyMatch(h->h.startsWith(hora));}
    @Test @DisplayName("Login real com JWT e acesso autenticado") void loginJwt()throws Exception{mvc.perform(get("/test-drives/meus").header("Authorization",cliente)).andExpect(status().isOk()).andExpect(content().json("[]"));}
    @Test void semToken()throws Exception{mvc.perform(get("/test-drives/meus")).andExpect(status().isUnauthorized());}
    @Test void clienteNaoAcessaAdmin()throws Exception{mvc.perform(get("/test-drives").header("Authorization",cliente)).andExpect(status().isForbidden());mvc.perform(get("/adm/carros").header("Authorization",cliente)).andExpect(status().isForbidden());}
    @Test void sobreposicaoMesmoCarroEOutroCarroLivre()throws Exception{
        id(reservar(cliente,carro,horario));assertFalse(livre("14:00"));assertEquals(409,reservar(outro,carro,horario.plusMinutes(15)).getResponse().getStatus());assertEquals(409,reservar(cliente,carro,horario).getResponse().getStatus());
        id(reservar(outro,outroCarro,horario));id(reservar(outro,carro,horario.plusMinutes(30)));assertEquals(3,agenda.count());
    }
    @Test void cancelamentoLiberaHorario()throws Exception{long id=id(reservar(cliente,carro,horario));mvc.perform(patch("/test-drives/{id}/cancelar",id).header("Authorization",cliente)).andExpect(status().isOk()).andExpect(jsonPath("$.situacao").value("CANCELADO"));assertTrue(livre("14:00"));id(reservar(outro,carro,horario));assertEquals(2,agenda.count());}
    @Test void privacidadeEConsultaAdmin()throws Exception{long id=id(reservar(cliente,carro,horario));mvc.perform(get("/test-drives/meus").header("Authorization",outro)).andExpect(content().json("[]"));mvc.perform(get("/test-drives/{id}",id).header("Authorization",outro)).andExpect(status().isNotFound());mvc.perform(get("/test-drives/{id}",id).header("Authorization",cliente)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value((int)id));mvc.perform(patch("/test-drives/{id}/cancelar",id).header("Authorization",outro)).andExpect(status().isNotFound());mvc.perform(get("/test-drives").header("Authorization",admin).param("carroId",carro.toString()).param("data",data.toString())).andExpect(status().isOk()).andExpect(jsonPath("$[0].cliente").value("Cliente A")).andExpect(jsonPath("$[0].usuarioId").value(clienteId.intValue()));mvc.perform(patch("/test-drives/{id}/cancelar",id).header("Authorization",admin)).andExpect(status().isOk());}
    @Test void dataInvalidaEVendido()throws Exception{assertEquals(400,reservar(cliente,carro,horario.minusYears(2)).getResponse().getStatus());assertEquals(400,reservar(cliente,carro,horario.withHour(19)).getResponse().getStatus());jdbc.update("update carro set situacao='VENDIDO' where id=?",carro);assertEquals(409,reservar(cliente,carro,horario).getResponse().getStatus());assertEquals(0,agenda.count());}
    @Test @DisplayName("Duas requisições simultâneas: somente uma pode confirmar") void concorrencia()throws Exception{
        ExecutorService pool=Executors.newFixedThreadPool(2);CountDownLatch prontos=new CountDownLatch(2), iniciar=new CountDownLatch(1);
        try{Callable<Integer> a=()->{prontos.countDown();iniciar.await();return reservar(cliente,carro,horario).getResponse().getStatus();};Callable<Integer> b=()->{prontos.countDown();iniciar.await();return reservar(outro,carro,horario).getResponse().getStatus();};var f1=pool.submit(a);var f2=pool.submit(b);assertTrue(prontos.await(5,TimeUnit.SECONDS));iniciar.countDown();var resultados=new ArrayList<>(List.of(f1.get(15,TimeUnit.SECONDS),f2.get(15,TimeUnit.SECONDS)));Collections.sort(resultados);assertEquals(List.of(201,409),resultados);assertEquals(1,agenda.count());}finally{iniciar.countDown();pool.shutdownNow();}
    }
    @Test void cadastroVeiculoComFoto()throws Exception{
        byte[] png=Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jqWQAAAAASUVORK5CYII=");
        String dados="""
            {"marca":"Honda","modelo":"Civic","anoFabricacao":2024,"anoModelo":2025,"cor":"Prata","quilometragem":10,"combustivel":"Flex","transmissao":"Automático","preco":90000,"descricao":"Teste","situacao":"DISPONIVEL"}
            """;
        var resultado=mvc.perform(multipart("/carros").file(new MockMultipartFile("dados","dados.json","application/json",dados.getBytes(java.nio.charset.StandardCharsets.UTF_8))).file(new MockMultipartFile("foto","foto.png","image/png",png)).header("Authorization",admin)).andExpect(status().isCreated()).andExpect(jsonPath("$.modelo").value("Civic")).andReturn();long id=json.readTree(resultado.getResponse().getContentAsString()).get("id").asLong();mvc.perform(get("/carros/{id}/foto",id)).andExpect(status().isOk()).andExpect(content().bytes(png));assertTrue(carros.findById(id).isPresent());
    }
    @Test void pedidoSemCampos()throws Exception{mvc.perform(post("/test-drives").header("Authorization",cliente).contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isBadRequest());}
    @Test void cadastroPublicoNaoPromoveAdministradorNemExpoeSenha() throws Exception {
        mvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("nome", "Novo cliente", "email", "novo@test.local",
                        "senha", TestFixtures.SENHA, "perfil", "ADMIN"))))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.perfil").value("CLIENTE"))
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
        mvc.perform(get("/usuarios").header("Authorization", login("novo@test.local")))
                .andExpect(status().isForbidden());
    }
    @Test void tokenInvalidoEOperacoesAdministrativas() throws Exception {
        mvc.perform(get("/usuarios").header("Authorization", "Bearer token-invalido"))
                .andExpect(status().isUnauthorized());
        mvc.perform(delete("/carros/{id}", carro).header("Authorization", cliente))
                .andExpect(status().isForbidden());
        mvc.perform(get("/usuarios").header("Authorization", admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].senhaHash").doesNotExist());
        mvc.perform(get("/carros")).andExpect(status().isOk());
    }
    @Test void rejeitaSenhaQueExcedeLimiteBcryptEmBytes() throws Exception {
        String longa = "á".repeat(40);
        mvc.perform(post("/usuarios").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("nome", "Cliente", "email", "longa@test.local", "senha", longa))))
                .andExpect(status().isBadRequest());
        assertFalse(usuarios.existsByEmailIgnoreCase("longa@test.local"));
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("email", "a@test.local", "senha", longa))))
                .andExpect(status().isUnauthorized());
    }
}
