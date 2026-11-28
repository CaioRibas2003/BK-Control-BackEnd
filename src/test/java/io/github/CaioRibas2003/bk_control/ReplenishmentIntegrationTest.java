package io.github.CaioRibas2003.bk_control;
import io.github.CaioRibas2003.bk_control.Model.*;
import io.github.CaioRibas2003.bk_control.Repository.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import java.math.BigDecimal;
import java.util.UUID;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.*;
@SpringBootTest @AutoConfigureMockMvc
class ReplenishmentIntegrationTest {
 @Autowired MockMvc mvc;
 @Autowired ProductRepository products;
 @Autowired UserRepository users;
 @Autowired JdbcTemplate jdbc;
 User creator,other; Product first,second;
 @BeforeEach void setup(){creator=makeUser(UserRole.COLABORADOR);other=makeUser(UserRole.ADMINISTRADOR);first=product();second=product();}
 User makeUser(UserRole role){var u=new User();u.setName("Equipe");u.setEmail(UUID.randomUUID()+"@test.com");u.setCpf(UUID.randomUUID().toString().substring(0,11));u.setPassword("hash");u.setRole(role);return users.saveAndFlush(u);}
 Product product(){var p=new Product();p.setName("Pao");p.setBarcode(UUID.randomUUID().toString());p.setPrice(BigDecimal.TEN);return products.saveAndFlush(p);}
 String row(Long id,long product,String qty){return "{\"id\":"+id+",\"productId\":"+product+",\"quantity\":"+qty+"}";}
 String body(long version,String rows){return "{\"version\":"+version+",\"observation\":\"Vitrine\",\"items\":["+rows+"]}";}
 long create() throws Exception {
  String json=mvc.perform(post("/replenishments").with(user(creator)).contentType("application/json").content("{\"items\":["+row(null,first.getId(),"null")+"]}"))
   .andExpect(status().isCreated()).andExpect(jsonPath("$.creatorId").value(creator.getId())).andExpect(jsonPath("$.version").value(0)).andExpect(jsonPath("$.items[0].replenished").value(false)).andReturn().getResponse().getContentAsString();
  return Long.parseLong(json.replaceFirst(".*?\"id\":([0-9]+).*", "$1"));
 }
 long item(long id){return jdbc.queryForObject("select id from replenishment_items where replenishment_id=? order by id limit 1",Long.class,id);}
 void mark(long id,long item,long version,boolean value,int expected) throws Exception {
  mvc.perform(patch("/replenishments/"+id+"/items/"+item).with(user(other)).contentType("application/json").content("{\"version\":"+version+",\"replenished\":"+value+"}"))
   .andExpect(status().is(expected));
 }
 @Test void sharedLifecyclePreservesMarksAndRemovesOrphans() throws Exception {
  long id=create(),item=item(id);
  mvc.perform(get("/replenishments").with(user(other))).andExpect(status().isOk()).andExpect(jsonPath("$[?(@.id == "+id+")]" ).exists());
  mark(id,item,0,true,200);
  mvc.perform(put("/replenishments/"+id).with(user(other)).contentType("application/json").content(body(1,row(item,first.getId(),"1.25")+","+row(null,second.getId(),"null"))))
   .andExpect(status().isOk()).andExpect(jsonPath("$.version").value(2)).andExpect(jsonPath("$.creatorId").value(creator.getId())).andExpect(jsonPath("$.items[0].replenished").value(true)).andExpect(jsonPath("$.items[1].replenished").value(false));
  long newItem=jdbc.queryForObject("select id from replenishment_items where replenishment_id=? and product_id=?",Long.class,id,second.getId());
  mvc.perform(put("/replenishments/"+id).with(user(creator)).contentType("application/json").content(body(2,row(newItem,second.getId(),"0.5"))))
   .andExpect(status().isOk()).andExpect(jsonPath("$.version").value(3));
  assertThat(jdbc.queryForObject("select count(*) from replenishment_items where id=?",Integer.class,item)).isZero();
  mark(id,newItem,3,true,200);mark(id,newItem,4,false,200);
  mvc.perform(delete("/replenishments/"+id+"?version=4").with(user(other))).andExpect(status().isConflict());
  mvc.perform(delete("/replenishments/"+id+"?version=5").with(user(other))).andExpect(status().isNoContent());
  mvc.perform(get("/replenishments/"+id).with(user(creator))).andExpect(status().isNotFound());
  mvc.perform(get("/replenishments").with(user(other))).andExpect(jsonPath("$[?(@.id == "+id+")]").doesNotExist());
  mvc.perform(delete("/replenishments/"+id+"?version=6").with(user(other))).andExpect(status().isNotFound());
  mark(id,newItem,6,true,404);
  // Exclusao logica: lista e itens continuam no banco, apenas inativos.
  assertThat(jdbc.queryForObject("select active from replenishments where id=?",Boolean.class,id)).isFalse();
  assertThat(jdbc.queryForObject("select deleted_at from replenishments where id=?",java.sql.Timestamp.class,id)).isNotNull();
  assertThat(jdbc.queryForObject("select count(*) from replenishment_items where replenishment_id=?",Integer.class,id)).isEqualTo(1);
  assertThat(products.findById(first.getId()).orElseThrow().getPrice()).isEqualByComparingTo(BigDecimal.TEN);
 }
 @Test void staleAndInvalidMutationsLeaveAggregateIntact() throws Exception {
  long id=create(),item=item(id),foreign=create(),foreignItem=item(foreign);
  mark(id,item,0,true,200);mark(id,item,0,false,409);mark(id,foreignItem,1,false,400);
  for(String rows:new String[]{"",row(foreignItem,first.getId(),"1"),row(item,second.getId(),"1"),row(item,first.getId(),"2")+","+row(null,Long.MAX_VALUE,"3"),row(null,Long.MAX_VALUE,"1")}){
   mvc.perform(put("/replenishments/"+id).with(user(other)).contentType("application/json").content(body(1,rows))).andExpect(status().isBadRequest());
  }
  mvc.perform(put("/replenishments/"+id).with(user(other)).contentType("application/json").content(body(0,row(item,first.getId(),"2")))).andExpect(status().isConflict());
  mvc.perform(get("/replenishments/"+id).with(user(other))).andExpect(jsonPath("$.version").value(1)).andExpect(jsonPath("$.items.length()").value(1)).andExpect(jsonPath("$.items[0].replenished").value(true)).andExpect(jsonPath("$.items[0].quantity").isEmpty());
 }
 @Test void invalidCreationAndAccess() throws Exception {
  for(String rows:new String[]{"","null",row(null,first.getId(),"0"),row(null,first.getId(),"-1"),row(null,first.getId(),"\"NaN\""),row(null,first.getId(),"1e309"),row(99L,first.getId(),"1"),row(null,first.getId(),"1")+","+row(null,first.getId(),"2")}){
   mvc.perform(post("/replenishments").with(user(creator)).contentType("application/json").content("{\"items\":["+rows+"]}")).andExpect(status().isBadRequest());
  }
  mvc.perform(get("/replenishments")).andExpect(status().isUnauthorized());
  mvc.perform(get("/replenishments").with(user("outsider").roles("OTHER"))).andExpect(status().isForbidden());
 }
 @Test void inactiveProductCannotBeAddedButHistoryRemains() throws Exception {
  long id=create(),item=item(id);
  first.setActive(false);products.saveAndFlush(first);
  mvc.perform(post("/replenishments").with(user(creator)).contentType("application/json").content("{\"items\":["+row(null,first.getId(),"1")+"]}")).andExpect(status().isBadRequest());
  mvc.perform(get("/replenishments/"+id).with(user(other))).andExpect(status().isOk()).andExpect(jsonPath("$.items[0].productActive").value(false));
  mvc.perform(put("/replenishments/"+id).with(user(other)).contentType("application/json").content(body(0,row(item,first.getId(),"2")))).andExpect(status().isOk()).andExpect(jsonPath("$.items[0].quantity").value(2.0));
  second.setActive(false);products.saveAndFlush(second);
  mvc.perform(put("/replenishments/"+id).with(user(other)).contentType("application/json").content(body(1,row(item,first.getId(),"2")+","+row(null,second.getId(),"1")))).andExpect(status().isBadRequest());
  mvc.perform(get("/replenishments/"+id).with(user(other))).andExpect(jsonPath("$.items.length()").value(1));
 }
 @Test void simultaneousWritersOnlyOneSucceeds() throws Exception {
  long id=create(),item=item(id);
  var start=new java.util.concurrent.CountDownLatch(1);
  try(var executor=java.util.concurrent.Executors.newFixedThreadPool(2)) {
   java.util.concurrent.Callable<Integer> writer=()->{
    start.await();
    return mvc.perform(patch("/replenishments/"+id+"/items/"+item).with(user(other)).contentType("application/json")
      .content("{\"version\":0,\"replenished\":true}")).andReturn().getResponse().getStatus();
   };
   var a=executor.submit(writer);var b=executor.submit(writer);start.countDown();
   assertThat(java.util.List.of(a.get(15,java.util.concurrent.TimeUnit.SECONDS),b.get(15,java.util.concurrent.TimeUnit.SECONDS)))
     .containsExactlyInAnyOrder(200,409);
  }
  mvc.perform(get("/replenishments/"+id).with(user(creator))).andExpect(jsonPath("$.version").value(1)).andExpect(jsonPath("$.items[0].replenished").value(true));
 }
}
