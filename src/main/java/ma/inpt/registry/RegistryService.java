package ma.inpt.registry;
import java.util.*;
import java.time.Instant;
import java.util.function.Predicate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static ma.inpt.registry.RegistryRepository.Kind.*;
import static ma.inpt.registry.Validation.*;
@Service
@Transactional
class RegistryService {
 private final RegistryRepository repo;
 RegistryService(RegistryRepository repo){this.repo=repo;}
 private static Map<String,Object> pick(Map<String,Object> m,String... fields){Map<String,Object> out=new LinkedHashMap<>();for(String f:fields)out.put(f,m.get(f));return out;}
 private static Map<String,Object> copy(Map<String,Object> m){if(m==null)throw ApiError.body("Object required");return new LinkedHashMap<>(m);}
 private static void generate(Map<String,Object> m,String date){m.put("id",UUID.randomUUID().toString());m.put(date,Instant.now().toString());}
 private static void defaults(Map<String,Object> m,String... keys){for(String k:keys)m.putIfAbsent(k,null);}
 private Map<String,Object> userPreview(String id){return pick(repo.get(USER,id),"id","title","firstName","lastName","picture");}
 private Map<String,Object> modelView(Map<String,Object> m,boolean preview){var out=copy(m);out.put("owner",userPreview((String)m.get("owner")));if(preview){out.remove("artifactUrl");if(out.get("description") instanceof String s&&s.length()>50)out.put("description",s.substring(0,50));}return out;}
 private Map<String,Object> evalView(Map<String,Object> m){var out=copy(m);out.put("author",userPreview((String)m.get("author")));return out;}
 private static Map<String,Object> page(List<?> rows,int page,int limit){if(page<0||limit<1||limit>100)throw ApiError.params("page >= 0; 1 <= limit <= 100");long offset=(long)page*limit;int start=(int)Math.min(offset,rows.size());int end=Math.min(start+limit,rows.size());return Map.of("data",rows.subList(start,end),"total",rows.size(),"page",page,"limit",limit);}
 private List<Map<String,Object>> sorted(RegistryRepository.Kind kind,String date,Predicate<Map<String,Object>> filter){return repo.all(kind).stream().filter(filter).sorted(Comparator.<Map<String,Object>,Instant>comparing(m->Instant.parse((String)m.get(date))).reversed().thenComparing(m->(String)m.get("id"))).toList();}
 private Map<String,Object> get(RegistryRepository.Kind k,String id){id(id,false);return repo.get(k,id.toLowerCase(Locale.ROOT));}
 private String ref(RegistryRepository.Kind k,String id){id(id,true);String normalized=id.toLowerCase(Locale.ROOT);try{repo.get(k,normalized);}catch(ApiError e){throw ApiError.body("Reference does not exist: "+k);}return normalized;}
 Map<String,Object> users(int p,int l){return page(sorted(USER,"registerDate",m->true).stream().map(m->pick(m,"id","title","firstName","lastName","picture")).toList(),p,l);}
 Map<String,Object> user(String id){return get(USER,id);}
 Map<String,Object> createUser(Map<String,Object> body){keys(body,"title","firstName","lastName","email","organization","dateOfBirth","phone","picture","location");userValidate(body);var m=copy(body);m.putIfAbsent("title","");defaults(m,"organization","dateOfBirth","phone","picture","location");generate(m,"registerDate");repo.insert(USER,m);return m;}
 private void userValidate(Map<String,Object> body){Validation.user(body);}
 private Map<String,Object> nonNull(Map<String,Object> m){var r=copy(m);r.values().removeIf(Objects::isNull);return r;}
 Map<String,Object> updateUser(String id,Map<String,Object> body){keys(body,"title","firstName","lastName","organization","dateOfBirth","phone","picture","location");var m=get(USER,id);var validate=nonNull(m);validate.putAll(body);userValidate(validate);m.putAll(body);repo.update(USER,m);return m;}
 Map<String,Object> deleteUser(String id){String uid=(String)get(USER,id).get("id");for(var e:repo.all(EVAL))if(uid.equals(e.get("author")))repo.delete(EVAL,(String)e.get("id"));for(var m:repo.all(MODEL))if(uid.equals(m.get("owner")))deleteModel((String)m.get("id"));repo.delete(USER,uid);return Map.of("id",uid);}
 Map<String,Object> models(int p,int l,String owner,String tag){String uid=owner==null?null:(String)get(USER,owner).get("id");if(tag!=null&&tag.isBlank())throw ApiError.params("Invalid tag");return page(sorted(MODEL,"publishDate",m->(uid==null||uid.equals(m.get("owner")))&&(tag==null||((List<?>)m.get("tags")).contains(tag))).stream().map(m->modelView(m,true)).toList(),p,l);}
 Map<String,Object> model(String id){return modelView(get(MODEL,id),false);}
 Map<String,Object> createModel(Map<String,Object> body){keys(body,"name","description","framework","version","artifactUrl","downloads","tags","owner");Validation.model(body);var m=copy(body);m.put("owner",ref(USER,(String)m.get("owner")));m.put("downloads",0);m.putIfAbsent("tags",List.of());defaults(m,"description","artifactUrl");generate(m,"publishDate");repo.insert(MODEL,m);return modelView(m,false);}
 Map<String,Object> updateModel(String id,Map<String,Object> body){keys(body,"name","description","framework","version","artifactUrl","downloads","tags");var m=get(MODEL,id);var validate=nonNull(m);validate.putAll(body);Validation.model(validate);m.putAll(body);repo.update(MODEL,m);return modelView(m,false);}
 Map<String,Object> deleteModel(String id){String mid=(String)get(MODEL,id).get("id");for(var e:repo.all(EVAL))if(mid.equals(e.get("model")))repo.delete(EVAL,(String)e.get("id"));repo.delete(MODEL,mid);return Map.of("id",mid);}
 Map<String,Object> evaluations(int p,int l,String author,String model){String uid=author==null?null:(String)get(USER,author).get("id");String mid=model==null?null:(String)get(MODEL,model).get("id");return page(sorted(EVAL,"publishDate",m->(uid==null||uid.equals(m.get("author")))&&(mid==null||mid.equals(m.get("model")))).stream().map(this::evalView).toList(),p,l);}
 Map<String,Object> createEvaluation(Map<String,Object> body){keys(body,"metric","value","datasetName","comment","author","model");Validation.evaluation(body);var m=copy(body);m.put("author",ref(USER,(String)m.get("author")));m.put("model",ref(MODEL,(String)m.get("model")));defaults(m,"datasetName","comment");generate(m,"publishDate");repo.insert(EVAL,m);return evalView(m);}
 Map<String,Object> deleteEvaluation(String id){String eid=(String)get(EVAL,id).get("id");repo.delete(EVAL,eid);return Map.of("id",eid);}
 Map<String,Object> tags(int p,int l){TreeSet<String> tags=new TreeSet<>();for(var m:repo.all(MODEL))for(Object t:(List<?>)m.get("tags"))tags.add((String)t);return page(new ArrayList<>(tags),p,l);}
}
