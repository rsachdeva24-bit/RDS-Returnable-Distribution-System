package com.returnableassets.repository;

import com.returnableassets.domain.*;
import com.returnableassets.domain.Enums.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import javax.sql.DataSource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** Small, non-destructive data set for a local demonstration. Disabled unless explicitly enabled. */
@Component
@ConditionalOnProperty(name="app.demo-data.generate", havingValue="true")
public class DemoOperationsGenerator {
  public static final String MARKER = "CYLINDER-DEMO-SAMPLE-2026-V4";
  private final ApplicationService service;
  private final UserRepository users;
  private final AssetRepository assets;
  private final PartnerRepository partners;
  private final MovementRepository movements;
  private final DispatchRepository dispatches;
  private final ReturnRepository returns;
  private final WriteOffRepository writeOffs;
  private final RecoveryRepository recoveries;
  private final FollowUpRepository followUps;
  private final NotificationRepository notifications;
  private final DataSource dataSource;
  private final String databaseName;
  private final boolean allowAnyDatabase;
  private final TransactionTemplate transactionTemplate;

  public DemoOperationsGenerator(ApplicationService service, UserRepository users, AssetRepository assets,
      PartnerRepository partners, MovementRepository movements, DispatchRepository dispatches,
      ReturnRepository returns, WriteOffRepository writeOffs, RecoveryRepository recoveries,
      FollowUpRepository followUps, NotificationRepository notifications, DataSource dataSource,
      @Value("${app.cylinder-demo.database-name:rds_cylinder_demo}") String databaseName,
      @Value("${app.cylinder-demo.allow-any-database:false}") boolean allowAnyDatabase, PlatformTransactionManager transactionManager) {
    this.service = service; this.users = users; this.assets = assets; this.partners = partners;
    this.movements = movements; this.dispatches = dispatches; this.returns = returns; this.writeOffs = writeOffs;
    this.recoveries = recoveries; this.followUps = followUps; this.notifications = notifications;
    this.dataSource=dataSource; this.databaseName=databaseName; this.allowAnyDatabase=allowAnyDatabase;
    this.transactionTemplate=new TransactionTemplate(transactionManager);
  }

  @Bean @Order(2)
  CommandLineRunner loadSampleData() { return args -> generate(); }

  /**
   * Runs the entire demo load in one transaction.  This is intentionally a
   * programmatic transaction because the command-line runner invokes this
   * component directly, bypassing Spring's proxy-based @Transactional advice.
   */
  public synchronized void generate() { transactionTemplate.executeWithoutResult(status -> generateData()); }

  private void generateData() {
    verifyTargetDatabase();
    if (movements.findAll().stream().anyMatch(m -> (MARKER+":COMPLETE").equals(m.reason))) return;
    cleanupIncompleteRun();
    User admin = users.findByEmail("admin@acme.demo").orElseThrow(() -> new IllegalStateException("Demo administrator is required"));
    User employee = users.findByEmail("employee@acme.demo").orElse(admin);
    List<AssetType> catalog = new ArrayList<>();
    for (AssetSeed seed : List.of(
        new AssetSeed("Medical Oxygen Cylinder",3000,"Oxygen","Medical use","47 L"),new AssetSeed("Industrial Oxygen Cylinder",2600,"Oxygen","Industrial grade","47 L"),new AssetSeed("Industrial Nitrogen Cylinder",2800,"Nitrogen","Industrial grade","47 L"),new AssetSeed("Argon Welding Cylinder",3400,"Argon","Welding shield gas","47 L"),new AssetSeed("Acetylene Cylinder",4200,"Acetylene","Welding fuel gas","7 m³"),new AssetSeed("Commercial LPG Cylinder — 19 kg",2200,"LPG","Commercial cooking","19 kg"),new AssetSeed("Domestic LPG Cylinder — 14.2 kg",1800,"LPG","Domestic distribution","14.2 kg"),new AssetSeed("Beverage CO₂ Cylinder",2400,"Carbon dioxide","Beverage grade","30 kg"),new AssetSeed("Fire Suppression CO₂ Cylinder",2500,"Carbon dioxide","Fire suppression","22.5 kg"),new AssetSeed("Specialty Helium Cylinder",5200,"Helium","Laboratory use","50 L"),new AssetSeed("Refrigerant Recovery Cylinder",3200,"Refrigerant","Recovery service","30 L"),new AssetSeed("Forklift LPG Cylinder",2700,"LPG","Forklift fuel","18 kg"))) {
      AssetType asset = findAsset(seed.name());
      if (asset == null) asset = service.addAsset(new ApplicationService.AssetInput(seed.name(), "Returnable cylinder", "cylinders", BigDecimal.valueOf(seed.value()),seed.gasType(),seed.specification(),seed.capacity()), admin); else {asset.gasType=seed.gasType();asset.specification=seed.specification();asset.nominalCapacity=seed.capacity();asset.unitOfMeasure="cylinders";assets.save(asset);}
      service.adjust(asset.id, 300, MARKER, admin);
      catalog.add(asset);
    }
    List<Partner> network = new ArrayList<>();
    for (PartnerSeed seed : List.of(
        new PartnerSeed("CityCare Hospital",PartnerType.CUSTOMER,Industry.HEALTHCARE),new PartnerSeed("Metro Kitchens",PartnerType.CUSTOMER,Industry.HOSPITALITY),new PartnerSeed("Harbortek Fabrication",PartnerType.CUSTOMER,Industry.MANUFACTURING),new PartnerSeed("AquaPure Utilities",PartnerType.CUSTOMER,Industry.CHEMICAL_PROCESS),new PartnerSeed("LabCore Research",PartnerType.CUSTOMER,Industry.RESEARCH_LABORATORIES),new PartnerSeed("NorthLine Warehousing",PartnerType.DISTRIBUTOR,Industry.WAREHOUSING_LOGISTICS),new PartnerSeed("SafeShield Fire Systems",PartnerType.CUSTOMER,Industry.FIRE_PROTECTION),new PartnerSeed("ColdGrid Services",PartnerType.CUSTOMER,Industry.HVAC_REFRIGERATION),new PartnerSeed("UrbanFlame LPG Agency",PartnerType.DISTRIBUTOR,Industry.DOMESTIC_LPG),new PartnerSeed("AeroGround Maintenance",PartnerType.CUSTOMER,Industry.AVIATION_AEROSPACE),new PartnerSeed("ChemCore Process Industries",PartnerType.CUSTOMER,Industry.CHEMICAL_PROCESS),new PartnerSeed("NorthStar Beverage Systems",PartnerType.CUSTOMER,Industry.HOSPITALITY))) {
      Partner partner = findPartner(seed.name());
      if (partner == null) partner = service.addPartner(new ApplicationService.PartnerInput(seed.name(), seed.type(), "Operations Desk", "+91-555-0100", "operations@example.demo", "Demo Industrial Estate",seed.industry()), employee); else {partner.industry=seed.industry();partners.save(partner);}
      network.add(partner);
    }
    LocalDate today = LocalDate.now();
    List<Dispatch> created = new ArrayList<>();
    for (int index = 0; index < 36; index++) {
      AssetType asset = catalog.get(index % catalog.size());
      Partner partner = network.get(index % network.size());
      int quantity = 30 + (index % 3) * 10;
      // Keep every dispatch in the past.  The former four-day step eventually
      // produced future dispatch dates while retaining a today-relative due date.
      LocalDate sent = today.minusDays(90 - index * 2L);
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
    marker.relatedReference = MARKER; marker.performedBy = admin; marker.reason = MARKER+":COMPLETE"; movements.save(marker);
  }

  private void settle(Dispatch dispatch, int quantity, LocalDate sent, int index, User employee, User admin) {
    if (index < 3) service.recordReturn(dispatch.id, new ApplicationService.ReturnInput(sent.plusDays(3), quantity, 0, MARKER), employee);
    else if (index < 6) service.recordReturn(dispatch.id, new ApplicationService.ReturnInput(sent.plusDays(4), quantity / 2, 5, MARKER), employee);
    else if (index < 8) { int usable = quantity / 2; service.recordReturn(dispatch.id, new ApplicationService.ReturnInput(sent.plusDays(5), usable, 0, MARKER), employee); service.writeOff(dispatch.id, new ApplicationService.WriteOffInput(quantity - usable, MARKER + " approved loss"), admin); }
    else if (index < 12) service.recordReturn(dispatch.id, new ApplicationService.ReturnInput(sent.plusDays(4), quantity / 2, 0, MARKER), employee);
  }
  private AssetType findAsset(String name) { for (AssetType asset : assets.findAll()) if (asset.name.equals(name)) return asset; return null; }
  private Partner findPartner(String name) { for (Partner partner : partners.findAll()) if (partner.name.equals(name)) return partner; return null; }
  private void verifyTargetDatabase(){try(var connection=dataSource.getConnection()){String url=connection.getMetaData().getURL();if(!allowAnyDatabase&&!url.toLowerCase(Locale.ROOT).contains(databaseName.toLowerCase(Locale.ROOT)))throw new IllegalStateException("Cylinder demo initialization refused: database URL does not identify "+databaseName); }catch(java.sql.SQLException exception){throw new IllegalStateException("Cylinder demo database identity could not be verified",exception);}}
  /**
   * Removes only records that carry this generator's marker.  It is called
   * only after the database identity guard has accepted the isolated cylinder
   * demo database.  Assets and partners are deliberately retained and reused.
   */
  private void cleanupIncompleteRun() {
    for (Dispatch dispatch : dispatches.findByNotes(MARKER)) {
      notifications.deleteAll(notifications.findByDispatchId(dispatch.id));
      recoveries.findByDispatchId(dispatch.id).ifPresent(recovery -> {
        followUps.deleteAll(followUps.findByRecoveryCaseIdOrderByTimestampDesc(recovery.id));
        recoveries.delete(recovery);
      });
      returns.deleteAll(returns.findByDispatchId(dispatch.id));
      writeOffs.deleteAll(writeOffs.findByDispatchId(dispatch.id));
      movements.deleteAll(movements.findByRelatedReference(dispatch.dispatchReference));
      dispatches.delete(dispatch);
    }
    movements.deleteAll(movements.findByReason(MARKER));
  }
  private record AssetSeed(String name, int value,String gasType,String specification,String capacity) { }
  private record PartnerSeed(String name, PartnerType type,Industry industry) { }
}
