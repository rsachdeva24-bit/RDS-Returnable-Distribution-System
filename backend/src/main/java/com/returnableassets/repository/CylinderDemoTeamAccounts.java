package com.returnableassets.repository;

import com.returnableassets.domain.Enums.Role;
import com.returnableassets.domain.User;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Explicit, idempotent local-demo account provisioning. Never runs outside cylinder-demo. */
@Component
@Profile("cylinder-demo")
@ConditionalOnProperty(name="app.cylinder-demo.team-accounts.initialize", havingValue="true")
public class CylinderDemoTeamAccounts {
  private final UserRepository users;
  private final PasswordEncoder passwords;
  private final DataSource dataSource;
  private final String databaseName;
  private final String divyanshPassword;
  private final String raghavPassword;
  private final String shauryaPassword;

  CylinderDemoTeamAccounts(UserRepository users, PasswordEncoder passwords, DataSource dataSource,
      @Value("${app.cylinder-demo.database-name:rds_cylinder_demo}") String databaseName,
      @Value("${RDS_DIVYANSH_PASSWORD:}") String divyanshPassword,
      @Value("${RDS_RAGHAV_PASSWORD:}") String raghavPassword,
      @Value("${RDS_SHAURYA_PASSWORD:}") String shauryaPassword) {
    this.users = users;
    this.passwords = passwords;
    this.dataSource = dataSource;
    this.databaseName = databaseName;
    this.divyanshPassword = divyanshPassword;
    this.raghavPassword = raghavPassword;
    this.shauryaPassword = shauryaPassword;
  }

  @Bean
  @Order(3)
  CommandLineRunner initializeCylinderDemoTeamAccounts() {
    return args -> initialize();
  }

  void initialize() {
    verifyTargetDatabase();
    List<Account> accounts = List.of(
        new Account("Divyansh Tripathi", "divyansh.tripathi@rds.demo", requiredPassword("RDS_DIVYANSH_PASSWORD", divyanshPassword)),
        new Account("Raghav Sachdeva", "raghav.sachdeva@rds.demo", requiredPassword("RDS_RAGHAV_PASSWORD", raghavPassword)),
        new Account("Shaurya Sharma", "shaurya.sharma@rds.demo", requiredPassword("RDS_SHAURYA_PASSWORD", shauryaPassword)));
    for (Account account : accounts) {
      List<User> matchingNames = users.findAll().stream()
          .filter(user -> normalize(user.fullName).equals(normalize(account.name)))
          .toList();
      if (!matchingNames.isEmpty()) {
        if (matchingNames.size() > 1) {
          throw new IllegalStateException("Cylinder demo team account has duplicate normalized usernames: " + account.name);
        }
        User existing = matchingNames.getFirst();
        if (!existing.email.equalsIgnoreCase(account.email) || existing.role != Role.ADMIN) {
          throw new IllegalStateException("Cylinder demo team account conflicts with existing user: " + account.name);
        }
        continue;
      }
      users.findByEmailIgnoreCase(account.email).ifPresent(existing -> {
        throw new IllegalStateException("Cylinder demo team email conflicts with existing user: " + account.email);
      });
      User user = new User();
      user.fullName = account.name;
      user.email = account.email;
      user.role = Role.ADMIN;
      user.passwordHash = passwords.encode(account.password);
      users.save(user);
    }
  }

  private void verifyTargetDatabase() {
    try (var connection = dataSource.getConnection()) {
      String url = connection.getMetaData().getURL().toLowerCase(Locale.ROOT);
      if (!url.contains(databaseName.toLowerCase(Locale.ROOT))) {
        throw new IllegalStateException("Cylinder demo team-account initialization refused: database URL does not identify " + databaseName);
      }
    } catch (SQLException exception) {
      throw new IllegalStateException("Cylinder demo team-account database identity could not be verified", exception);
    }
  }

  static String normalize(String value) {
    return value == null ? "" : value.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
  }

  private static String requiredPassword(String environmentVariable, String password) {
    if (password == null || password.isBlank()) {
      throw new IllegalStateException("Cylinder demo team-account initialization requires environment variable " + environmentVariable);
    }
    return password;
  }

  private record Account(String name, String email, String password) { }
}
