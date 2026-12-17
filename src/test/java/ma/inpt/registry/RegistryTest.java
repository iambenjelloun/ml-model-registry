package ma.inpt.registry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties="spring.datasource.url=jdbc:h2:mem:registrytest;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class RegistryTest {
 @Autowired MockMvc mvc; @Autowired ObjectMapper json;
 @Test void lifecycle() throws Exception {
 String uid=json.readTree(mvc.perform(post("/users").contentType("application/json").content("{\"firstName\":\"Adam\",\"lastName\":\"Test\",\"email\":\"adam@example.org\"}")).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asText();
 mvc.perform(get("/users")).andExpect(status().isOk()).andExpect(jsonPath("$.data[0].email").doesNotExist());
 mvc.perform(get("/users/"+uid)).andExpect(status().isOk());
 mvc.perform(patch("/users/"+uid).contentType("application/json").content("{\"firstName\":\"Adame\"}")).andExpect(status().isOk());
 mvc.perform(patch("/users/"+uid).contentType("application/json").content("{\"email\":\"x@y.org\"}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value("BODY_NOT_VALID"));
 String mid=json.readTree(mvc.perform(post("/models").contentType("application/json").content("{\"name\":\"Classifier\",\"framework\":\"sklearn\",\"version\":\"1.0.0\",\"owner\":\""+uid+"\",\"tags\":[\"vision\"]}")).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asText();
 mvc.perform(get("/models")).andExpect(status().isOk());
 mvc.perform(get("/models/"+mid)).andExpect(jsonPath("$.owner.id").value(uid));
 mvc.perform(get("/users/"+uid+"/models")).andExpect(jsonPath("$.total").value(1));
 mvc.perform(get("/tags/vision/models")).andExpect(jsonPath("$.total").value(1));
 mvc.perform(get("/tags")).andExpect(jsonPath("$.data[0]").value("vision"));
 mvc.perform(patch("/models/"+mid).contentType("application/json").content("{\"version\":\"2.0.0\"}")).andExpect(status().isOk());
 mvc.perform(patch("/models/"+mid).contentType("application/json").content("{\"owner\":\""+uid+"\"}")).andExpect(status().isBadRequest());
 String payload="{\"author\":\""+uid+"\",\"model\":\""+mid+"\",\"metric\":\"f1\",\"value\":0.9}";
 String eid=json.readTree(mvc.perform(post("/evaluations").contentType("application/json").content(payload)).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asText();
 mvc.perform(post("/evaluations").contentType("application/json").content(payload.replace("0.9","1.9"))).andExpect(status().isBadRequest());
 mvc.perform(get("/evaluations")).andExpect(jsonPath("$.total").value(1));
 mvc.perform(get("/models/"+mid+"/evaluations")).andExpect(jsonPath("$.total").value(1));
 mvc.perform(get("/users/"+uid+"/evaluations")).andExpect(jsonPath("$.total").value(1));
 mvc.perform(delete("/evaluations/"+eid)).andExpect(jsonPath("$.id").value(eid));
 mvc.perform(post("/evaluations").contentType("application/json").content(payload)).andExpect(status().isCreated());
 mvc.perform(delete("/models/"+mid)).andExpect(status().isOk());
 mvc.perform(get("/evaluations")).andExpect(jsonPath("$.total").value(0));
 mvc.perform(delete("/users/"+uid)).andExpect(status().isOk());
 mvc.perform(get("/users/"+uid)).andExpect(status().isNotFound()).andExpect(jsonPath("$.error").value("RESOURCE_NOT_FOUND"));
 mvc.perform(get("/users/bad")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value("PARAMS_NOT_VALID"));
 mvc.perform(get("/users?page=-1")).andExpect(status().isBadRequest());
 mvc.perform(get("/unknown")).andExpect(status().isNotFound()).andExpect(jsonPath("$.error").value("PATH_NOT_FOUND"));
 }
}
