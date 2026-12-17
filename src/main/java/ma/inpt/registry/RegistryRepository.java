package ma.inpt.registry;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
@Repository
class RegistryRepository {
 enum Kind { USER("registry_users"), MODEL("ml_models"), EVAL("evaluations"); final String table; Kind(String t){table=t;} }
 private final JdbcTemplate db; private final ObjectMapper json;
 RegistryRepository(JdbcTemplate db,ObjectMapper json){this.db=db;this.json=json;}
 private Map<String,Object> decode(String s){try{return json.readValue(s,new TypeReference<Map<String,Object>>(){});}catch(Exception e){throw new IllegalStateException(e);}}
 private String encode(Map<String,Object> m){try{return json.writeValueAsString(m);}catch(Exception e){throw new IllegalStateException(e);}}
 List<Map<String,Object>> all(Kind k){return db.query("SELECT payload FROM "+k.table,(rs,n)->decode(rs.getString(1)));}
 Map<String,Object> get(Kind k,String id){var rows=db.query("SELECT payload FROM "+k.table+" WHERE id=?",(rs,n)->decode(rs.getString(1)),id);if(rows.isEmpty())throw ApiError.missing(k+" not found");return rows.getFirst();}
 void insert(Kind k,Map<String,Object> m){switch(k){case USER -> db.update("INSERT INTO registry_users(id,payload) VALUES (?,?)",m.get("id"),encode(m));case MODEL -> db.update("INSERT INTO ml_models(id,owner_id,payload) VALUES (?,?,?)",m.get("id"),m.get("owner"),encode(m));case EVAL -> db.update("INSERT INTO evaluations(id,author_id,model_id,payload) VALUES (?,?,?,?)",m.get("id"),m.get("author"),m.get("model"),encode(m));}}
 void update(Kind k,Map<String,Object> m){db.update("UPDATE "+k.table+" SET payload=? WHERE id=?",encode(m),m.get("id"));}
 void delete(Kind k,String id){db.update("DELETE FROM "+k.table+" WHERE id=?",id);}
}
