package io.github.CaioRibas2003.bk_control;
import io.github.CaioRibas2003.bk_control.Model.*;
import io.github.CaioRibas2003.bk_control.Repository.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import java.time.*;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.*;
@SpringBootTest @AutoConfigureMockMvc
class CountIntegrationTest {
 @Autowired MockMvc mvc;
 @Autowired CountRepository counts;
 @Autowired ProductRepository products;
 @Autowired UserRepository users;
 @Autowired PlatformTransactionManager manager;
 @Autowired JdbcTemplate jdbc;
 Product product; User creator; User other;
 @BeforeEach void setup() {
  creator=makeUser(); other=makeUser();
  product=new Product(); product.setName("Pao de queijo"); product.setBarcode(UUID.randomUUID().toString()); product.setPrice(BigDecimal.TEN); product=products.saveAndFlush(product);
 }
 User makeUser(){User u=new User();u.setName("Colaborador");u.setEmail(UUID.randomUUID()+"@test.com");u.setCpf(UUID.randomUUID().toString().substring(0,11));u.setPassword("hash");u.setRole(UserRole.COLABORADOR);return users.saveAndFlush(u);}
 Count seed(Instant created){return new TransactionTemplate(manager).execute(s->{Count c=new Count(creator,created);c.addItem(new CountItem(product,LocalDate.of(2026,11,1),0,2));return counts.saveAndFlush(c);});}
 String row(Long id,Long productId,String date,int store,int cold){return "{\"id\":"+id+",\"productId\":"+productId+",\"expirationDate\":\""+date+"\",\"storeQuantity\":"+store+",\"coldRoomQuantity\":"+cold+"}";}
 String body(Count c,String rows){return "{\"version\":"+c.getVersion()+",\"items\":["+rows+"]}";}
 long itemId(Count c){return new TransactionTemplate(manager).execute(s->counts.findById(c.getId()).orElseThrow().getItems().getFirst().getId());}
 @Test void createMultipleDatesAndZero() throws Exception {
  mvc.perform(post("/counts").with(user(creator)).contentType("application/json").content("{\"items\":["+row(null,product.getId(),"2026-11-01",0,3)+","+row(null,product.getId(),"2026-11-02",2,0)+"]}"))
   .andExpect(status().isCreated()).andExpect(jsonPath("$.creatorId").value(creator.getId())).andExpect(jsonPath("$.items.length()").value(2)).andExpect(jsonPath("$.editable").value(true));
 }
 @Test void rejectEmptyNegativeIncompleteAndDuplicates() throws Exception {
  for(String json:new String[]{"{\"items\":[]}","{\"items\":["+row(null,product.getId(),"2026-11-01",-1,0)+"]}","{\"items\":[{\"productId\":"+product.getId()+"}]}","{\"items\":["+row(null,product.getId(),"2026-11-01",1,2)+","+row(null,product.getId(),"2026-11-01",1,2)+"]}"}) {
   mvc.perform(post("/counts").with(user(creator)).contentType("application/json").content(json)).andExpect(status().isBadRequest());
  }
 }
 @Test void anotherCollaboratorEditsPreservingOriginAndRejectsStaleVersion() throws Exception {
  Count c=seed(Instant.now().minusSeconds(3600));
  Instant originalCreation=counts.findById(c.getId()).orElseThrow().getCreatedAt();
  String json=body(c,row(itemId(c),product.getId(),"2026-11-03",5,8));
  mvc.perform(put("/counts/"+c.getId()).with(user(other)).contentType("application/json").content(json)).andExpect(status().isOk()).andExpect(jsonPath("$.creatorId").value(creator.getId())).andExpect(jsonPath("$.items[0].storeQuantity").value(5));
  assertThat(counts.findById(c.getId()).orElseThrow().getCreatedAt()).isEqualTo(originalCreation);
  mvc.perform(put("/counts/"+c.getId()).with(user(other)).contentType("application/json").content(json)).andExpect(status().isConflict());
 }
 @Test void expiredCanBeReadButCannotSave() throws Exception {
  Count c=seed(Instant.now().minus(Duration.ofHours(72)));
  mvc.perform(get("/counts/"+c.getId()).with(user(other))).andExpect(status().isOk()).andExpect(jsonPath("$.editable").value(false));
  mvc.perform(put("/counts/"+c.getId()).with(user(other)).contentType("application/json").content(body(c,row(itemId(c),product.getId(),"2026-11-01",9,9)))).andExpect(status().isBadRequest());
  mvc.perform(get("/counts/"+c.getId()).with(user(other))).andExpect(jsonPath("$.items[0].storeQuantity").value(0));
 }
 @Test void rejectForeignUnknownRepeatedIdsAndProductSubstitution() throws Exception {
  Count c=seed(Instant.now()); Count foreign=seed(Instant.now());
  for(String rows:new String[]{row(Long.MAX_VALUE,product.getId(),"2026-11-02",1,1),row(itemId(c),product.getId(),"2026-11-02",1,1)+","+row(itemId(c),product.getId(),"2026-11-03",1,1),row(itemId(foreign),product.getId(),"2026-11-02",1,1),row(itemId(c),999999L,"2026-11-02",1,1)})
   mvc.perform(put("/counts/"+c.getId()).with(user(other)).contentType("application/json").content(body(c,rows))).andExpect(status().isBadRequest());
 }
 @Test void failedNewProductRollsBackExistingChanges() throws Exception {
  Count c=seed(Instant.now());
  mvc.perform(put("/counts/"+c.getId()).with(user(other)).contentType("application/json").content(body(c,row(itemId(c),product.getId(),"2026-11-01",99,99)+","+row(null,999999L,"2026-11-02",0,0)))).andExpect(status().isBadRequest());
  mvc.perform(get("/counts/"+c.getId()).with(user(other))).andExpect(jsonPath("$.items[0].storeQuantity").value(0));
 }
 @Test void inactiveProductHistoryRemainsEditableButCannotBeAdded() throws Exception {
  Count c=seed(Instant.now());product.setActive(false);products.saveAndFlush(product);
  mvc.perform(get("/counts/"+c.getId()).with(user(other))).andExpect(status().isOk()).andExpect(jsonPath("$.items[0].productActive").value(false));
  mvc.perform(put("/counts/"+c.getId()).with(user(other)).contentType("application/json").content(body(c,row(itemId(c),product.getId(),"2026-11-02",5,8)))).andExpect(status().isOk());
  mvc.perform(post("/counts").with(user(creator)).contentType("application/json").content("{\"items\":["+row(null,product.getId(),"2026-11-01",0,3)+"]}")).andExpect(status().isBadRequest());
 }
 @Test void authenticationRequiredAndNoDeleteRoute() throws Exception {
  mvc.perform(get("/counts")).andExpect(status().isUnauthorized());
  Count c=seed(Instant.now());mvc.perform(delete("/counts/"+c.getId()).with(user(other))).andExpect(status().isMethodNotAllowed());
 }

 Count seedTwoItems(Instant created) {
  return new TransactionTemplate(manager).execute(status -> {
   Count count = new Count(creator, created);
   count.addItem(new CountItem(product, LocalDate.of(2026,11,1),1,2));
   count.addItem(new CountItem(product, LocalDate.of(2026,11,2),3,4));
   return counts.saveAndFlush(count);
  });
 }
 List<Long> itemIds(Count count) {
  return new TransactionTemplate(manager).execute(status -> counts.findById(count.getId())
    .orElseThrow().getItems().stream().map(CountItem::getId).toList());
 }
 int storedItemCount(Long id) {
  return jdbc.queryForObject("select count(*) from count_items where id = ?", Integer.class, id);
 }

 @Test void removeExistingItemPersistsAndIncrementsVersion() throws Exception {
  Count count = seedTwoItems(Instant.now());
  List<Long> ids = itemIds(count);
  Instant originalCreation = counts.findById(count.getId()).orElseThrow().getCreatedAt();
  String payload = body(count,row(ids.get(1),product.getId(),"2026-11-02",3,4));

  mvc.perform(put("/counts/"+count.getId()).with(user(other))
    .contentType("application/json").content(payload))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.items.length()").value(1))
    .andExpect(jsonPath("$.version").value(count.getVersion()+1));
  // Nova requisicao e consulta SQL: nao dependem da colecao em memoria do PUT.
  mvc.perform(get("/counts/"+count.getId()).with(user(creator)))
    .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(1))
    .andExpect(jsonPath("$.items[0].id").value(ids.get(1)))
    .andExpect(jsonPath("$.creatorId").value(creator.getId()));
  assertThat(storedItemCount(ids.get(0))).isZero();
  assertThat(storedItemCount(ids.get(1))).isEqualTo(1);
  assertThat(counts.findById(count.getId()).orElseThrow().getCreatedAt()).isEqualTo(originalCreation);
  assertThat(jdbc.queryForObject("select count(*) from products where id = ?", Integer.class, product.getId())).isEqualTo(1);
  // Mesmo uma remocao sem alteracao de quantidades invalida a versao anterior.
  mvc.perform(put("/counts/"+count.getId()).with(user(other))
    .contentType("application/json").content(payload)).andExpect(status().isConflict());
  assertThat(storedItemCount(ids.get(1))).isEqualTo(1);
 }

 @Test void removeUpdateAndAddItemsInSameEdit() throws Exception {
  Count count = seedTwoItems(Instant.now());
  List<Long> ids = itemIds(count);
  String payload = body(count,row(ids.get(1),product.getId(),"2026-11-02",7,8)
    +","+row(null,product.getId(),"2026-11-03",0,9));
  mvc.perform(put("/counts/"+count.getId()).with(user(other))
    .contentType("application/json").content(payload)).andExpect(status().isOk());
  mvc.perform(get("/counts/"+count.getId()).with(user(other)))
    .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(2))
    .andExpect(jsonPath("$.items[0].id").value(ids.get(1)))
    .andExpect(jsonPath("$.items[0].storeQuantity").value(7))
    .andExpect(jsonPath("$.items[1].expirationDate").value("2026-11-03"))
    .andExpect(jsonPath("$.items[1].coldRoomQuantity").value(9));
  assertThat(storedItemCount(ids.get(0))).isZero();
  assertThat(itemIds(count)).hasSize(2).contains(ids.get(1)).doesNotContain(ids.get(0));
 }

 @Test void allExistingItemsCanBeReplacedWithNewItem() throws Exception {
  Count count = seed(Instant.now());
  Long removedId = itemId(count);
  mvc.perform(put("/counts/"+count.getId()).with(user(other)).contentType("application/json")
    .content(body(count,row(null,product.getId(),"2026-11-01",5,6))))
    .andExpect(status().isOk());
  mvc.perform(get("/counts/"+count.getId()).with(user(other)))
    .andExpect(jsonPath("$.items.length()").value(1))
    .andExpect(jsonPath("$.items[0].storeQuantity").value(5));
  assertThat(storedItemCount(removedId)).isZero();
  assertThat(itemIds(count)).hasSize(1).doesNotContain(removedId);
 }

 @Test void expiredEditCannotRemoveItems() throws Exception {
  Count count = seedTwoItems(Instant.now().minus(Duration.ofHours(72)));
  List<Long> ids = itemIds(count);
  mvc.perform(put("/counts/"+count.getId()).with(user(other)).contentType("application/json")
    .content(body(count,row(ids.get(1),product.getId(),"2026-11-02",3,4))))
    .andExpect(status().isBadRequest());
  assertThat(itemIds(count)).containsExactlyElementsOf(ids);
  assertThat(storedItemCount(ids.get(0))).isEqualTo(1);
 }

 @Test void emptyEditCannotDeleteLastItem() throws Exception {
  Count count = seed(Instant.now());
  Long id = itemId(count);
  mvc.perform(put("/counts/"+count.getId()).with(user(other)).contentType("application/json")
    .content(body(count,""))).andExpect(status().isBadRequest());
  mvc.perform(get("/counts/"+count.getId()).with(user(other)))
    .andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(1));
  assertThat(storedItemCount(id)).isEqualTo(1);
 }

 @Test void failedAdditionRollsBackRemoval() throws Exception {
  Count count = seedTwoItems(Instant.now());
  List<Long> ids = itemIds(count);
  mvc.perform(put("/counts/"+count.getId()).with(user(other)).contentType("application/json")
    .content(body(count,row(ids.get(1),product.getId(),"2026-11-02",99,99)
      +","+row(null,Long.MAX_VALUE,"2026-11-03",0,0))))
    .andExpect(status().isBadRequest());
  mvc.perform(get("/counts/"+count.getId()).with(user(other)))
    .andExpect(jsonPath("$.items.length()").value(2))
    .andExpect(jsonPath("$.items[1].storeQuantity").value(3));
  assertThat(itemIds(count)).containsExactlyElementsOf(ids);
  assertThat(storedItemCount(ids.get(0))).isEqualTo(1);
  assertThat(counts.findById(count.getId()).orElseThrow().getVersion()).isEqualTo(count.getVersion());
 }

 @Test void exactDeadlineIsClosed() { Count c=new Count(creator,Instant.parse("2026-10-20T12:00:00Z")); assertThat(c.canEdit(c.getEditableUntil().minusNanos(1))).isTrue();assertThat(c.canEdit(c.getEditableUntil())).isFalse(); }
}
