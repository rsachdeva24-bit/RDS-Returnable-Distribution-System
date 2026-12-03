package com.returnableassets.repository;

import com.returnableassets.domain.*;
import com.returnableassets.domain.Enums.*;
import jakarta.transaction.Transactional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/** Small, non-destructive data set for a local demonstration. Disabled unless explicitly enabled. */
@Component
@ConditionalOnProperty(name="app.demo-data.generate", havingValue="true")
public class DemoOperationsGenerator {
  public static final String MARKER = "DEMO-SAMPLE-2026-V2";
  private final ApplicationService service;
  private final UserRepository users;
  private final AssetRepository assets;
  private final PartnerRepository partners;
  private final MovementRepository movements;
  private final DispatchRepository dispatches;

  public DemoOperationsGenerator(ApplicationService service, UserRepository users, AssetRepository assets,
      PartnerRepository partners, MovementRepository movements, DispatchRepository dispatches) {
    this.service = service; this.users = users; this.assets = assets; this.partners = partners;
    this.movements = movements; this.dispatches = dispatches;
  }

  @Bean @Order(2)
  CommandLineRunner loadSampleData() { return args -> generate(); }

  @Transactional
  public synchronized void generate() {
    if (movements.findAll().stream().anyMatch(m -> MARKER.equals(m.reason))) return;
    User admin = users.findByEmail("admin@acme.demo").orElseThrow(() -> new IllegalStateException("Demo administrator is required"));
    User employee = users.findByEmail("employee@acme.demo").orElse(admin);
    List<AssetType> catalog = new ArrayList<>();
    for (AssetSeed seed : List.of(
        new AssetSeed("Industrial Gas Cylinders", 3000), new AssetSeed("Plastic Beverage Crates", 500),
        new AssetSeed("Wooden Pallets", 900), new AssetSeed("Reusable Shipping Containers", 4500),
        new AssetSeed("Industrial Storage Bins", 750), new AssetSeed("Metal Transport Racks", 2100),
        new AssetSeed("Returnable Chemical Drums", 1800), new AssetSeed("Insulated Delivery Boxes", 1200))) {
      AssetType asset = findAsset(seed.name());
      if (asset == null) asset = service.addAsset(new ApplicationService.AssetInput(seed.name(), "Sample operational asset", "units", BigDecimal.valueOf(seed.value())), admin);
      service.adjust(asset.id, 300, MARKER, admin);
      catalog.add(asset);
    }
    List<Partner> network = new ArrayList<>();
    for (PartnerSeed seed : List.of(
        new PartnerSeed("Atlas Beverage Distribution", PartnerType.DISTRIBUTOR), new PartnerSeed("Crestline Industrial Supply", PartnerType.CUSTOMER),
        new PartnerSeed("Harborline Logistics", PartnerType.DISTRIBUTOR))) {
      Partner partner = findPartner(seed.name());
      if (partner == null) partner = service.addPartner(new ApplicationService.PartnerInput(seed.name(), seed.type(), "Operations Desk", "+91-555-0100", "operations@example.demo", "Demo Industrial Estate"), employee);
      network.add(partner);
    }
    LocalDate today = LocalDate.now();
    List<Dispatch> created = new ArrayList<>();
    for (int index = 0; index < 18; index++) {
      AssetType asset = catalog.get(index % catalog.size());
      Partner partner = network.get(index % network.size());
      int quantity = 30 + (index % 3) * 10;
      LocalDate sent = today.minusDays(80 - index * 4L);
      LocalDate due = index >= 12 && index < 15 ? sent.plusDays(14) : today.plusDays(7 + index);
      ApplicationService.DispatchView view = service.dispatch(new ApplicationService.DispatchInput(asset.id, partner.id, quantity, sent, due, MARKER), employee);
      Dispatch dispatch = dispatches.findById(view.id()).orElseThrow();
      created.add(dispatch);
      settle(dispatch, quantity, sent, index, employee, admin);
    }
    service.monitor();
    for (int index = 12; index <= 14; index++) {
      Dispatch dispatch = created.get(index);
      if (service.outstanding(dispatch) > 0) service.followUp(dispatch.id, new ApplicationService.FollowUpInput(MARKER + " recovery contact recorded"), employee);
    }
    InventoryMovement marker = new InventoryMovement();
    marker.assetType = catalog.getFirst(); marker.movementType = Movement.STOCK_ADDITION; marker.quantity = 0;
    marker.relatedReference = MARKER; marker.performedBy = admin; marker.reason = MARKER; movements.save(marker);
  }

  private void settle(Dispatch dispatch, int quantity, LocalDate sent, int index, User employee, User admin) {
    if (index < 3) service.recordReturn(dispatch.id, new ApplicationService.ReturnInput(sent.plusDays(3), quantity, 0, MARKER), employee);
    else if (index < 6) service.recordReturn(dispatch.id, new ApplicationService.ReturnInput(sent.plusDays(4), quantity / 2, 5, MARKER), employee);
    else if (index < 8) { int usable = quantity / 2; service.recordReturn(dispatch.id, new ApplicationService.ReturnInput(sent.plusDays(5), usable, 0, MARKER), employee); service.writeOff(dispatch.id, new ApplicationService.WriteOffInput(quantity - usable, MARKER + " approved loss"), admin); }
    else if (index < 12) service.recordReturn(dispatch.id, new ApplicationService.ReturnInput(sent.plusDays(4), quantity / 2, 0, MARKER), employee);
  }
  private AssetType findAsset(String name) { for (AssetType asset : assets.findAll()) if (asset.name.equals(name)) return asset; return null; }
  private Partner findPartner(String name) { for (Partner partner : partners.findAll()) if (partner.name.equals(name)) return partner; return null; }
  private record AssetSeed(String name, int value) { }
  private record PartnerSeed(String name, PartnerType type) { }
}
