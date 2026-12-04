package com.returnableassets.repository;
import com.returnableassets.domain.*; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import jakarta.persistence.LockModeType; import java.util.*; import java.time.*;
interface UserRepository extends JpaRepository<User,Long>{ Optional<User> findByEmail(String email); Optional<User> findByEmailIgnoreCase(String email); }
interface AssetRepository extends JpaRepository<AssetType,Long>{ @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select asset from AssetType asset where asset.id=:id") Optional<AssetType> findLockedById(@Param("id") Long id); }
interface PartnerRepository extends JpaRepository<Partner,Long>{ }
interface DispatchRepository extends JpaRepository<Dispatch,Long>{ List<Dispatch> findByExpectedReturnDateBefore(LocalDate d); List<Dispatch> findByNotes(String notes); @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select dispatch from Dispatch dispatch where dispatch.id=:id") Optional<Dispatch> findLockedById(@Param("id") Long id); }
interface ReturnRepository extends JpaRepository<ReturnRecord,Long>{ List<ReturnRecord> findByDispatchId(Long id); }
interface MovementRepository extends JpaRepository<InventoryMovement,Long>{ List<InventoryMovement> findByAssetTypeId(Long id); List<InventoryMovement> findByRelatedReference(String reference); List<InventoryMovement> findByReason(String reason); }
interface RecoveryRepository extends JpaRepository<RecoveryCase,Long>{ Optional<RecoveryCase> findByDispatchId(Long id); List<RecoveryCase> findByCaseStatus(Enums.CaseStatus s); }
interface FollowUpRepository extends JpaRepository<RecoveryFollowUp,Long>{ List<RecoveryFollowUp> findByRecoveryCaseIdOrderByTimestampDesc(Long id); }
interface NotificationRepository extends JpaRepository<Notification,Long>{ boolean existsByDispatchIdAndNotificationType(Long d, Enums.Notice n); List<Notification> findAllByOrderByCreatedAtDesc(); List<Notification> findByDispatchId(Long id); }
interface WriteOffRepository extends JpaRepository<WriteOff,Long>{ List<WriteOff> findByDispatchId(Long id); }
