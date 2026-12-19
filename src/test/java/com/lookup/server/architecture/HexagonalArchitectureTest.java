package com.lookup.server.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import jakarta.persistence.Entity;
import org.springframework.transaction.annotation.Transactional;

@AnalyzeClasses(
    packages = "com.lookup.server",
    importOptions = ImportOption.DoNotIncludeTests.class
)
class HexagonalArchitectureTest {

  private static final String BASE = "com.lookup.server";
  private static final String DOMAIN = BASE + ".domain..";
  private static final String APPLICATION = BASE + ".application..";
  private static final String SERVICE = BASE + ".application.service..";
  private static final String ADAPTER = BASE + ".adapter..";
  private static final String ADAPTER_IN = BASE + ".adapter.in..";
  private static final String ADAPTER_OUT = BASE + ".adapter.out..";
  private static final String PERSISTENCE = BASE + ".adapter.out.persistence..";

  // 도메인은 순수해야 한다: 다른 계층, Spring, JPA에 의존 금지
  @ArchTest
  static final ArchRule domainShouldBePure = noClasses()
      .that().resideInAPackage(DOMAIN)
      .should().dependOnClassesThat().resideInAnyPackage(
          APPLICATION, ADAPTER, "org.springframework..", "jakarta.persistence..")
      .allowEmptyShould(true);

  // 애플리케이션은 어댑터를 알면 안 된다
  @ArchTest
  static final ArchRule applicationShouldNotDependOnAdapter = noClasses()
      .that().resideInAPackage(APPLICATION)
      .should().dependOnClassesThat().resideInAPackage(ADAPTER)
      .allowEmptyShould(true);

  // 인바운드 어댑터와 아웃바운드 어댑터는 서로 독립
  @ArchTest
  static final ArchRule adapterInShouldNotDependOnAdapterOut = noClasses()
      .that().resideInAPackage(ADAPTER_IN)
      .should().dependOnClassesThat().resideInAPackage(ADAPTER_OUT)
      .allowEmptyShould(true);

  @ArchTest
  static final ArchRule adapterOutShouldNotDependOnAdapterIn = noClasses()
      .that().resideInAPackage(ADAPTER_OUT)
      .should().dependOnClassesThat().resideInAPackage(ADAPTER_IN)
      .allowEmptyShould(true);

  // 인바운드 어댑터는 유스케이스 구현체가 아닌 인바운드 포트만 사용
  @ArchTest
  static final ArchRule adapterInShouldUsePortInOnly = noClasses()
      .that().resideInAPackage(ADAPTER_IN)
      .should().dependOnClassesThat().resideInAPackage(SERVICE)
      .allowEmptyShould(true);

  // JPA 엔티티는 영속성 어댑터에만 존재
  @ArchTest
  static final ArchRule entitiesShouldResideInPersistence = classes()
      .that().areAnnotatedWith(Entity.class)
      .should().resideInAPackage(PERSISTENCE)
      .allowEmptyShould(true);

  // 트랜잭션 경계는 서비스(또는 영속성 어댑터)에서만 선언
  @ArchTest
  static final ArchRule transactionalClassesLocation = classes()
      .that().areAnnotatedWith(Transactional.class)
      .should().resideInAnyPackage(SERVICE, PERSISTENCE)
      .allowEmptyShould(true);

  @ArchTest
  static final ArchRule transactionalMethodsLocation = methods()
      .that().areAnnotatedWith(Transactional.class)
      .should().beDeclaredInClassesThat().resideInAnyPackage(SERVICE, PERSISTENCE)
      .allowEmptyShould(true);
}
