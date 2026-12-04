package com.returnableassets.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.returnableassets.domain.AssetType;
import com.returnableassets.domain.Enums.Notice;
import com.returnableassets.domain.User;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:movementhistory;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
@Transactional
class InventoryMovementJdbcDaoTest {
    @Autowired InventoryMovementJdbcDao jdbcDao;
    @Autowired ApplicationService service;
    @Autowired AssetRepository assets;
    @Autowired MovementRepository movements;
    @Autowired UserRepository users;
    @Autowired PartnerRepository partners;
    @Autowired NotificationRepository notifications;
    @Autowired MockMvc mvc;

    private AssetType asset;
    private User admin;

    @BeforeEach
    void setUp() {
        admin = users.findByEmail("admin@acme.demo").orElseThrow();
        asset = assets.findAll().getFirst();
        service.adjust(asset.id, 7, "JDBC history test", admin);
    }

    @Test
    void readsOnlyTheRequestedAssetInStableChronologicalOrder() {
        List<InventoryMovementHistory> history = jdbcDao.findByAssetId(asset.id);

        assertFalse(history.isEmpty());
        assertTrue(history.stream().allMatch(row -> row.assetId().equals(asset.id)));
        assertEquals(history.stream().sorted(Comparator
                .comparing(InventoryMovementHistory::timestamp)
                .thenComparing(InventoryMovementHistory::id)).toList(), history);
        assertTrue(history.stream().anyMatch(row -> "STOCK_ADDITION".equals(row.movementType())
                && "JDBC history test".equals(row.reason())));
    }

    @Test
    void returnsEmptyHistoryForAnAssetWithoutMovementsAndDoesNotLeakOtherAssets() {
        AssetType empty = new AssetType();
        empty.name = "Empty JDBC asset " + System.nanoTime();
        empty.unitOfMeasure = "units";
        empty.replacementValue = BigDecimal.ZERO;
        assets.saveAndFlush(empty);

        assertTrue(jdbcDao.findByAssetId(empty.id).isEmpty());
        assertTrue(jdbcDao.findByAssetId(asset.id).stream().noneMatch(row -> row.assetId().equals(empty.id)));
    }

    @Test
    void authenticatedEndpointReturnsHistoryWithoutChangingTheLedger() throws Exception {
        long before = movements.count();
        String token = service.login(new ApplicationService.Login("admin@acme.demo", "Admin@123")).token();

        mvc.perform(get("/api/assets/{id}/movements", asset.id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].assetId").value(asset.id));

        assertEquals(before, movements.count());
    }

    @Test
    void endpointRejectsMissingAuthenticationAndUnknownAssets() throws Exception {
        mvc.perform(get("/api/assets/{id}/movements", asset.id))
                .andExpect(status().isBadRequest());

        String token = service.login(new ApplicationService.Login("admin@acme.demo", "Admin@123")).token();
        mvc.perform(get("/api/assets/{id}/movements", Long.MAX_VALUE)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    @Test
    void parameterizedRoutesBindExplicitPathAndRequestParameterNames() throws Exception {
        String token = service.login(new ApplicationService.Login("admin@acme.demo", "Admin@123")).token();
        long movementsBefore = movements.count();

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/assets/{id}/adjust", asset.id)
                        .header("Authorization", "Bearer " + token)
                        .param("quantity", "2")
                        .param("reason", "binding test"))
                .andExpect(status().isOk());
        assertEquals(movementsBefore + 1, movements.count());

        var dispatch = service.dispatch(new ApplicationService.DispatchInput(asset.id, partners.findAll().getFirst().id,
                4, LocalDate.now().minusDays(3), LocalDate.now().minusDays(1), "binding test"), admin);
        var otherDispatch = service.dispatch(new ApplicationService.DispatchInput(asset.id, partners.findAll().getFirst().id,
                3, LocalDate.now().minusDays(3), LocalDate.now().minusDays(1), "binding test"), admin);
        service.monitor();
        Long notificationId = notifications.findAll().stream()
                .filter(notification -> notification.dispatch.id.equals(dispatch.id()) && notification.notificationType == Notice.OVERDUE)
                .findFirst().orElseThrow().id;
        Long otherNotificationId = notifications.findAll().stream()
                .filter(notification -> notification.dispatch.id.equals(otherDispatch.id()) && notification.notificationType == Notice.OVERDUE)
                .findFirst().orElseThrow().id;

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/notifications/{id}/read", notificationId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        assertTrue(notifications.findById(notificationId).orElseThrow().readAt != null);
        assertTrue(notifications.findById(otherNotificationId).orElseThrow().readAt == null);

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/assets/{id}/movements", asset.id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/dispatches/{id}/returns", dispatch.id())
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("{\"returnDate\":\"" + LocalDate.now() + "\",\"usableQuantity\":1,\"damagedQuantity\":0,\"notes\":\"binding test\"}"))
                .andExpect(status().isOk());
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/dispatches/{id}/follow-ups", dispatch.id())
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("{\"note\":\"binding test\"}"))
                .andExpect(status().isOk());

        var writeOffDispatch = service.dispatch(new ApplicationService.DispatchInput(asset.id, partners.findAll().getFirst().id,
                2, LocalDate.now(), LocalDate.now().plusDays(1), "binding test"), admin);
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/dispatches/{id}/write-off", writeOffDispatch.id())
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content("{\"quantity\":1,\"reason\":\"binding test\"}"))
                .andExpect(status().isOk());
    }
}
