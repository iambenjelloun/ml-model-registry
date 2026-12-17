package ma.inpt.registry;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
@RestController
class RegistryController {
 private final RegistryService s;
 RegistryController(RegistryService s){this.s=s;}
 @GetMapping("/users") Object users(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int limit){return s.users(page,limit);}
 @GetMapping("/users/{id}") Object user(@PathVariable String id){return s.user(id);}
 @PostMapping("/users") @ResponseStatus(HttpStatus.CREATED) Object createUser(@RequestBody Map<String,Object> body){return s.createUser(body);}
 @PatchMapping("/users/{id}") Object updateUser(@PathVariable String id,@RequestBody Map<String,Object> body){return s.updateUser(id,body);}
 @DeleteMapping("/users/{id}") Object deleteUser(@PathVariable String id){return s.deleteUser(id);}
 @GetMapping("/models") Object models(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int limit){return s.models(page,limit,null,null);}
 @GetMapping("/users/{id}/models") Object userModels(@PathVariable String id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int limit){return s.models(page,limit,id,null);}
 @GetMapping("/tags/{tag}/models") Object tagModels(@PathVariable String tag,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int limit){return s.models(page,limit,null,tag);}
 @GetMapping("/models/{id}") Object model(@PathVariable String id){return s.model(id);}
 @PostMapping("/models") @ResponseStatus(HttpStatus.CREATED) Object createModel(@RequestBody Map<String,Object> body){return s.createModel(body);}
 @PatchMapping("/models/{id}") Object updateModel(@PathVariable String id,@RequestBody Map<String,Object> body){return s.updateModel(id,body);}
 @DeleteMapping("/models/{id}") Object deleteModel(@PathVariable String id){return s.deleteModel(id);}
 @GetMapping("/evaluations") Object evaluations(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int limit){return s.evaluations(page,limit,null,null);}
 @GetMapping("/models/{id}/evaluations") Object modelEvaluations(@PathVariable String id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int limit){return s.evaluations(page,limit,null,id);}
 @GetMapping("/users/{id}/evaluations") Object userEvaluations(@PathVariable String id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int limit){return s.evaluations(page,limit,id,null);}
 @PostMapping("/evaluations") @ResponseStatus(HttpStatus.CREATED) Object createEvaluation(@RequestBody Map<String,Object> body){return s.createEvaluation(body);}
 @DeleteMapping("/evaluations/{id}") Object deleteEvaluation(@PathVariable String id){return s.deleteEvaluation(id);}
 @GetMapping("/tags") Object tags(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int limit){return s.tags(page,limit);}
}
