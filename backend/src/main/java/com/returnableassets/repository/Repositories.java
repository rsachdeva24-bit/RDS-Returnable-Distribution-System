package com.returnableassets.repository;
import com.returnableassets.domain.*; import org.springframework.data.jpa.repository.*; import java.util.*; import java.time.*;
interface UserRepository extends JpaRepository<User,Long>{ Optional<User> findByEmail(String email); }
interface AssetRepository extends JpaRepository<AssetType,Long>{ }
interface PartnerRepository extends JpaRepository<Partner,Long>{ }
interface DispatchRepository extends JpaRepository<Dispatch,Long>{ List<Dispatch> findByExpectedReturnDateBefore(LocalDate d); }
interface ReturnRepository extends JpaRepository<ReturnRecord,Long>{ List<ReturnRecord> findByDispatchId(Long id); }
interface MovementRepository extends JpaRepository<InventoryMovement,Long>{ List<InventoryMovement> findByAssetTypeId(Long id); }
interface RecoveryRepository extends JpaRepository<RecoveryCase,Long>{ Optional<RecoveryCase> findByDispatchId(Long id); List<RecoveryCase> findByCaseStatus(Enums.CaseStatus s); }
interface FollowUpRepository extends JpaRepository<RecoveryFollowUp,Long>{ List<RecoveryFollowUp> findByRecoveryCaseIdOrderByTimestampDesc(Long id); }
interface NotificationRepository extends JpaRepository<Notification,Long>{ boolean existsByDispatchIdAndNotificationType(Long d, Enums.Notice n); List<Notification> findAllByOrderByCreatedAtDesc(); }
interface WriteOffRepository extends JpaRepository<WriteOff,Long>{ List<WriteOff> findByDispatchId(Long id); }
